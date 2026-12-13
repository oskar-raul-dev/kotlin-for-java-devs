// 08 · quality: detekt, ktlint y Kover en `check`, aplicados por el plugin de convención learning.quality. El código de
// la lección lee los reportes que dejan (el de detekt en formato checkstyle y el XML de Kover) y los resume.
//   ./gradlew -p 08-build :quality:check            (las tres puertas; las pruebas que las hacen fallar están en build-logic)
//   ./gradlew -p 08-build :quality:run --console=plain
plugins {
    id("learning.kotlin-jvm")
    id("learning.quality")
    application
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.quality.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
}
