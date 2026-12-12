import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    kotlin("jvm")
}

val libs = the<VersionCatalogsExtension>().named("libs")
val segments = path.split(':').filter { it.isNotEmpty() }

group = (listOf("dev.cloudgt.ideaxai") + segments.dropLast(1)).joinToString(".")
base.archivesName = segments.joinToString("-")

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        languageVersion = KotlinVersion.KOTLIN_2_4
        apiVersion = KotlinVersion.KOTLIN_2_4
        allWarningsAsErrors = true
    }
}

dependencies {
    compileOnly(kotlin("stdlib"))
    compileOnly(libs.findLibrary("kotlinx-coroutines-core").get())

    testImplementation(kotlin("stdlib"))
    testImplementation(kotlin("test"))
    testImplementation(libs.findLibrary("kotlinx-coroutines-core").get())
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
