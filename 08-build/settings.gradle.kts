// 08-build: el build como código. Las versiones viven en gradle/libs.versions.toml (catálogo) y la configuración
// compartida en los plugins de convención de build-logic (un build incluido, no buildSrc). Un subproyecto por lección:
// gradle, quality, docs y packaging. Es la única sección del repo con catálogo y build-logic: las demás repiten sus
// versiones a propósito (decisión 22), y esta muestra la alternativa.
pluginManagement {
    // build-logic aporta los plugins `learning.*`; como build incluido, cambiarlo no invalida todo el build (buildSrc sí).
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "build-tooling"

include("gradle", "quality", "docs", "packaging")
