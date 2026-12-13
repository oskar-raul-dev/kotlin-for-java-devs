// Tareas de la sección que recorren las cuatro lecciones y las pruebas de build-logic (los plugins de convención,
// probados con Gradle TestKit):
//   ./gradlew -p 08-build build | test | check | clean
// Una lección: ./gradlew -p 08-build :gradle:run, :quality:check, :docs:dokkaGenerate, :packaging:verifyNative…
plugins {
    // Los plugins que un subproyecto aplica con versión se cargan aquí, una vez, con `apply false`: si cada subproyecto
    // trajera los suyos, Gradle cargaría el plugin de Kotlin en más de un classloader (medido: aviso "The Kotlin Gradle
    // plugin was loaded multiple times in different subprojects").
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.graalvm.native) apply false
}

val lessons = listOf(":gradle", ":quality", ":docs", ":packaging")
val buildLogic = gradle.includedBuild("build-logic")

listOf("build", "test", "check", "clean").forEach { name ->
    tasks.register(name) {
        group = "monorepo"
        description = "Corre '$name' en las lecciones de 08-build y en build-logic"
        dependsOn(lessons.map { "$it:$name" })
        dependsOn(buildLogic.task(":$name"))
    }
}
