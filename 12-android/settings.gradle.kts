// 12-android: Android con Kotlin. Fuera del composite de la raíz: el Android Gradle Plugin (AGP) fija la versión de
// Gradle que acepta, así que la sección trae su propio wrapper (./gradlew dentro de 12-android).
// Un módulo por lección (cada uno es una app instalable) y `cases`, las copias mínimas de los casos (decisión 22).
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android"

include("cases", "android", "compose", "architecture", "androiddata", "di", "background", "androidtesting")
