plugins {
    id("ideaxai.kotlin")
}

dependencies {
    api(project(":kit:web"))
    api(project(":plugins:reference:core"))
}

tasks.register<JavaExec>("preview") {
    group = "live plugin"
    description = "Serves the page outside the IDE and prints its address."
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "dev.cloudgt.ideaxai.reference.web.PreviewKt"
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}
