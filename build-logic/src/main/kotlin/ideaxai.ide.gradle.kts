plugins {
    id("ideaxai.kotlin")
    id("org.jetbrains.intellij.platform.base")
}

val ideHome = providers.gradleProperty("ideHome")
val ideVersion = providers.gradleProperty("ideVersion")

repositories {
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        if (ideHome.isPresent) local(ideHome.get()) else intellijIdea(ideVersion.get())
        bundledPlugin("com.intellij.modules.jcef")
    }
}
