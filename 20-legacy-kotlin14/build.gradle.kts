// 20-legacy-kotlin14: Kotlin 1.4.32 (Android clásico, Spring Boot 2.3–2.4), como se escribía en 2020–2021.
// Proyecto autocontenido y FUERA del composite de la raíz: su propio wrapper (Gradle 6.8.3) y su JDK (11). Se corre
// desde su carpeta o en su contenedor:
//   cd 20-legacy-kotlin14 && sdk env && ./gradlew test
//   ./scripts/legacy.sh 14                       (desde la raíz: JDK 11 en el contenedor k14)
// Versiones fijadas a propósito y que NO se actualizan nunca: son lo que se estudia (docs/LegacyKotlin.md).
plugins {
    kotlin("jvm") version "1.4.32"
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // kotlinx-coroutines 1.4.3 es la última compilada con Kotlin 1.4 (la 1.5.0 ya pide Kotlin 1.5).
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.4.3")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.4.3")
    // kotlin-test-junit5 ya existía en 1.4.32 (medido en Maven Central): no hace falta JUnit 4.
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.6.3")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    // En 1.4 hasta @OptIn era experimental: sin esta opción, cada @OptIn da el aviso "This class can only be used
    // with the compiler argument '-Xopt-in=kotlin.RequiresOptIn'" (medido). Hoy es -opt-in y ya no hace falta.
    kotlinOptions.freeCompilerArgs += "-Xopt-in=kotlin.RequiresOptIn"
}

// Sin jvmToolchain (llegó en Kotlin 1.5.30): el JDK lo pone el entorno (.sdkmanrc o el contenedor k14).
// Tampoco se cambia jvmTarget: el valor por defecto de 1.4 es "1.6" y es una de las trampas que se estudian
// (language14/Bytecode.kt lo mide leyendo la versión de los .class).

// Cada lección tiene su Main.kt; se elige con -Plesson=<subpaquete> (por defecto: language14):
//   ./gradlew run -Plesson=coroutines14
val lesson: String = (findProperty("lesson") as String?) ?: "language14"

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.$lesson.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
