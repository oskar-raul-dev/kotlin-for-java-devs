// Agregador de los proyectos Gradle del monorepo (composite build, sin herencia).
// Cada sección es autocontenida y se construye sola con ./gradlew -p <sección> <tarea>.
// Las secciones vacías se agregan aquí cuando tengan build. Fuera de este agregador
// quedarán 12-android (AGP con su propio wrapper) y los tracks 20-22 (Kotlin legacy).
rootProject.name = "kotlin-for-java-devs"

listOf(
    "01-language",
    "02-coroutines",
    "03-reactive",
    "04-data",
    "05-testing",
    "06-compiler",
    "07-design",
    "08-build",
    "09-spring",
    "10-ktor",
    "13-spring-api",
    "25-interview",
).forEach { includeBuild(it) }
