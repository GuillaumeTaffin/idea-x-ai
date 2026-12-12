package dev.cloudgt.ideaxai.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.nio.file.Files
import java.nio.file.Path

interface LivePluginExtension {
    val id: Property<String>
    val entryPoint: Property<String>
    val dependsOnPlugins: ListProperty<String>
}

@DisableCachingByDefault(because = "Writing a few lines is cheaper than a cache lookup")
abstract class LivePluginShim : DefaultTask() {
    @get:Input
    abstract val entryPoint: Property<String>

    @get:Input
    abstract val dependsOnPlugins: ListProperty<String>

    @get:OutputFile
    abstract val script: RegularFileProperty

    @TaskAction
    fun write() {
        val function = entryPoint.get()
        val lines =
            dependsOnPlugins.get().map { "// depends-on-plugin $it" } +
                listOf(
                    "// add-to-classpath \$PLUGIN_PATH/lib/*.jar",
                    "import $function",
                    "",
                    "${function.substringAfterLast('.')}(project, pluginDisposable)",
                )
        script.get().asFile.writeText(lines.joinToString("\n", postfix = "\n"))
    }
}

@DisableCachingByDefault(because = "Links into a directory outside the build")
abstract class LivePluginInstall : DefaultTask() {
    @get:Internal
    abstract val pluginFolder: DirectoryProperty

    @get:Internal
    abstract val livePluginsFolder: Property<String>

    @TaskAction
    fun link() {
        val target = pluginFolder.get().asFile.toPath()
        val folder = Path.of(livePluginsFolder.get())
        val link = folder.resolve(target.fileName)
        Files.createDirectories(folder)
        if (Files.isSymbolicLink(link)) {
            Files.delete(link)
        } else if (Files.exists(link)) {
            throw GradleException("$link exists and is not a symbolic link. Remove it, then run this task again.")
        }
        Files.createSymbolicLink(link, target)
        logger.lifecycle("Linked $link -> $target")
    }
}

fun livePluginsFolder(
    ideVersion: String,
    userHome: String,
    osName: String,
    appData: String?,
): String {
    val ide = "IntelliJIdea" + ideVersion.split('.').take(2).joinToString(".")
    val config =
        when {
            osName.startsWith("Mac") -> "$userHome/Library/Application Support/JetBrains"
            osName.startsWith("Windows") -> "${appData ?: "$userHome/AppData/Roaming"}/JetBrains"
            else -> "$userHome/.config/JetBrains"
        }
    return "$config/$ide/live-plugins"
}
