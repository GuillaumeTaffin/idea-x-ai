import dev.cloudgt.ideaxai.gradle.LivePluginExtension
import dev.cloudgt.ideaxai.gradle.LivePluginInstall
import dev.cloudgt.ideaxai.gradle.LivePluginShim
import dev.cloudgt.ideaxai.gradle.livePluginsFolder

plugins {
    id("ideaxai.ide")
}

val livePlugin = extensions.create<LivePluginExtension>("livePlugin")
livePlugin.id.convention("ideaxai-$name")
livePlugin.dependsOnPlugins.convention(emptyList())

configurations.runtimeClasspath {
    exclude(group = "org.jetbrains.kotlin")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core-jvm")
    exclude(group = "org.jetbrains", module = "annotations")
}

val builtFolder = rootProject.layout.buildDirectory.dir(livePlugin.id.map { "live-plugins/$it" })

val shim =
    tasks.register<LivePluginShim>("livePluginShim") {
        entryPoint = livePlugin.entryPoint
        dependsOnPlugins = livePlugin.dependsOnPlugins
        script = layout.buildDirectory.file("live-plugin-shim/plugin.kts")
    }

val assembleLivePlugin =
    tasks.register<Sync>("assembleLivePlugin") {
        group = "live plugin"
        description = "Builds the folder LivePlugin loads: a plugin.kts shim and the jars it puts on its classpath."
        into(builtFolder)
        from(shim)
        into("lib") {
            from(tasks.jar)
            from(configurations.runtimeClasspath)
        }
    }

tasks.assemble {
    dependsOn(assembleLivePlugin)
}

tasks.register<LivePluginInstall>("installLivePlugin") {
    group = "live plugin"
    description = "Links the built folder into the IDE's live-plugins directory."
    dependsOn(assembleLivePlugin)
    pluginFolder = builtFolder
    livePluginsFolder =
        providers.gradleProperty("livePluginsDir").orElse(
            providers.gradleProperty("ideVersion").map {
                livePluginsFolder(it, System.getProperty("user.home"), System.getProperty("os.name"), System.getenv("APPDATA"))
            },
        )
}
