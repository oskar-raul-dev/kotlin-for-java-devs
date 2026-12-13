// 06-compiler: lo que hace el compilador de Kotlin con el código (bytecode), lo que queda para runtime (reflexión) y
// las dos formas de engancharse a la compilación (KSP y plugins del compilador). Un subproyecto por lección; ksp y
// compilerplugins tienen además un subproyecto con la herramienta (el procesador y el plugin FIR).
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "compiler"

include(
    "bytecode",
    "reflection",
    "ksp:processor",
    "ksp:app",
    "compilerplugins",
    "compilerplugins:fir-plugin",
)
