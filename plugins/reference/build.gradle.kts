plugins {
    id("ideaxai.live-plugin")
}

livePlugin {
    entryPoint = "dev.cloudgt.ideaxai.reference.load"
    dependsOnPlugins = listOf("com.intellij.modules.jcef")
}

dependencies {
    implementation(project(":kit:ide"))
    implementation(project(":plugins:reference:core"))
    implementation(project(":plugins:reference:web"))
}
