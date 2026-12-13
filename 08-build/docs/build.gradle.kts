// 08 · docs: KDoc y Dokka. La API documentada (Money, LedgerPort, el feed de ticks), los ejemplos de @sample como código
// que compila y corre como prueba, y Module.md con la documentación del módulo y de su paquete.
//   ./gradlew -p 08-build :docs:dokkaGenerate       (HTML en docs/build/dokka/html/index.html)
//   ./gradlew -p 08-build :docs:test                (genera la documentación y la revisa)
//   ./gradlew -p 08-build :docs:run --console=plain
plugins {
    id("learning.kotlin-jvm")
    id("learning.quality")
    id("learning.docs")
    application
}

// Los ejemplos de src/samples son también fuentes de prueba: compilan con el módulo y DocsTest los corre.
kotlin.sourceSets.named("test") {
    kotlin.srcDir("src/samples/kotlin")
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.docs.MainKt")
}

val dokkaHtml = layout.buildDirectory.dir("dokka/html")

tasks.test {
    // Las pruebas leen el HTML generado: primero Dokka.
    dependsOn("dokkaGeneratePublicationHtml")
    val dir = dokkaHtml
    jvmArgumentProviders.add { listOf("-Ddokka.html=${dir.get().asFile.absolutePath}") }
}
