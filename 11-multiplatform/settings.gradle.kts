// 11-multiplatform: Kotlin Multiplatform fuera del composite de la raíz (wrapper propio: AGP y el plugin de
// Kotlin Multiplatform fijan su propio Gradle). Un subproyecto por lección.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "multiplatform"

include(":kmp", ":shared", ":composemp", ":web")
