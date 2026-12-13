// Plugin de convención: lo que repetía cada build.gradle.kts del repo (Kotlin JVM, toolchain 21, kotlin.test sobre
// JUnit 5 con su BOM y el launcher). Un módulo lo aplica con `id("learning.kotlin-jvm")` y queda listo.
plugins {
    id("org.jetbrains.kotlin.jvm")
}

// En un script precompilado no hay accesores `libs.…` (solo existen en los builds que consumen el catálogo): se pide
// el catálogo por nombre y se busca cada entrada con su alias de guiones.
val libs = the<VersionCatalogsExtension>().named("libs")

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

kotlin {
    jvmToolchain(libs.findVersion("jdk").get().requiredVersion.toInt())
}

dependencies {
    "testImplementation"(kotlin("test"))
    "testImplementation"(platform(libs.findLibrary("junit-bom").get()))
    "testRuntimeOnly"(libs.findLibrary("junit-platform-launcher").get())
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
