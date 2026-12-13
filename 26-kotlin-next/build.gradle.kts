// 26-kotlin-next · kotlin25: lo nuevo de Kotlin 2.5.0 (estable desde el 2 de diciembre de 2026), medido.
// Versiones fijadas a propósito: Kotlin 2.5.0 (solo aquí), JDK 21, JUnit BOM 5.14.4. Ver docs/Versions.md.
plugins {
    kotlin("jvm") version "2.5.0"
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // KCallable.container (2.5.0) se declara en la stdlib; para leerlo en tiempo de ejecución hace falta kotlin-reflect
    implementation(kotlin("reflect"))
    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        // Experimental en 2.5.0: bloques y extensiones de companion, y clases value completas (varias propiedades)
        freeCompilerArgs.addAll("-Xcompanion-blocks-and-extensions", "-Xfull-value-classes")
        // Experimental en la stdlib 2.5.0: onTrue/onFalse/ifOrNull y CodePoint
        optIn.addAll("kotlin.ExperimentalStdlibApi", "kotlin.text.unicode.ExperimentalUnicodeApi")
    }
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.kotlin25.MainKt")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
