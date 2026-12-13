// 08 · gradle: Kotlin DSL, catálogo de versiones y plugins de convención. Este build.gradle.kts es el resultado: tres
// líneas de plugins y ninguna versión (salen del catálogo o de build-logic).
//   ./gradlew -p 08-build :gradle:run --console=plain
//   ./gradlew -p 08-build :gradle:test           (las pruebas de los plugins: ./gradlew -p 08-build/build-logic test)
plugins {
    id("learning.kotlin-jvm")
    id("learning.quality")
    id("learning.build-info")
    application
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.gradle.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
}
