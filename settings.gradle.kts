pluginManagement {
    includeBuild("build-logic")
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "idea-x-ai"

include("datastar")
include("kit:web")
include("kit:ide")
include("plugins:reference")
include("plugins:reference:core")
include("plugins:reference:web")
