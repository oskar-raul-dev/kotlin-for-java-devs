// 25-interview: práctica de entrevista técnica en Kotlin (livecoding: problemas resueltos en vivo; prreview: revisar
// PRs con errores sembrados). Proyecto autocontenido (sin parent común); se construye solo
// (./gradlew -p 25-interview test) o desde el agregador de la raíz.
// Versiones fijadas a propósito: Kotlin 2.4.21, kotlinx-coroutines 1.11.0 (solo para el PR de runCatching), JDK 21.
// Se repiten en cada sección (sin parent común): mantenerlas en sincronía con docs/Versions.md.
plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // prreview: el PR resuelto muestra cómo runCatching se traga la cancelación de una corrutina
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")

    testImplementation(kotlin("test"))
    // El BOM alinea JUnit y el launcher se declara explícito, como pide Gradle 9 (ver CLAUDE.md, "Known gotchas").
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

// Cada lección tiene su propio Main.kt; se elige con -Plesson=<subpaquete> (por defecto: livecoding):
//   ./gradlew -p 25-interview run -Plesson=prreview
val lesson: String = (findProperty("lesson") as String?) ?: "livecoding"

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.$lesson.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
