// Plugin de convención: kotlinx-serialization (el plugin del compilador y la librería JSON del catálogo).
// Hace falta como plugin propio: que el artefacto del plugin esté en el classpath de build-logic no hace que un
// subproyecto pueda escribir `id("org.jetbrains.kotlin.plugin.serialization")` sin versión (medido: "plugin not found").
plugins {
    id("learning.kotlin-jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    "implementation"(libs.findLibrary("kotlinx-serialization-json").get())
}
