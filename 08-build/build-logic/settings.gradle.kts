// build-logic: los plugins de convención de 08-build. Es un build aparte, incluido desde pluginManagement: sus clases
// se compilan una vez y los subproyectos aplican `id("learning.…")` sin repetir bloques.
dependencyResolutionManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
    // El catálogo vive en el build de afuera; un build incluido no lo ve si no lo declara.
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
