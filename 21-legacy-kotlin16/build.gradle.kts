// 21-legacy-kotlin16: Kotlin 1.6.21 (el de Spring Boot 2.7, todavía muy común), como se escribía en 2022.
// Proyecto autocontenido y FUERA del composite de la raíz: su propio wrapper (Gradle 7.6.4) y su JDK (17). Se corre
// desde su carpeta o en su contenedor:
//   cd 21-legacy-kotlin16 && sdk env && ./gradlew test
//   ./scripts/legacy.sh 16                       (desde la raíz: JDK 17 en el contenedor k16)
// Versiones fijadas a propósito y que NO se actualizan nunca: son lo que se estudia (docs/LegacyKotlin.md).
plugins {
    kotlin("jvm") version "1.6.21"
    application
    // Para el subproyecto boot27 (Spring Boot 2.7.18, el último 2.x): se declaran aquí con su versión y se aplican allá.
    kotlin("plugin.spring") version "1.6.21" apply false
    kotlin("plugin.jpa") version "1.6.21" apply false
    id("org.springframework.boot") version "2.7.18" apply false
    id("io.spring.dependency-management") version "1.0.15.RELEASE" apply false
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // kotlinx-coroutines 1.6.4 es la última compilada con Kotlin 1.6 (la 1.7.0 ya pide Kotlin 1.8).
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.4")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.6.4")
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.8.2")
}

// jvmToolchain ya existe (llegó en 1.5.30): el track pide JDK 17, el del contenedor k16.
kotlin {
    jvmToolchain {
        (this as JavaToolchainSpec).languageVersion.set(JavaLanguageVersion.of(17))
    }
}

// Cada lección tiene su Main.kt; se elige con -Plesson=<subpaquete> (por defecto: language16):
//   ./gradlew run -Plesson=language16
val lesson: String = (findProperty("lesson") as String?) ?: "language16"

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
