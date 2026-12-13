// 06 · ksp (el procesador): un SymbolProcessor que genera un builder por cada clase con @GenerateBuilder. Sus pruebas
// compilan código en memoria con kotlin-compile-testing (kctfork) y miran lo generado y los errores.
//   ./gradlew -p 06-compiler :ksp:processor:test
plugins {
    kotlin("jvm")
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.devtools.ksp:symbol-processing-api:2.3.15")
    implementation("com.squareup:kotlinpoet:2.4.0")
    implementation("com.squareup:kotlinpoet-ksp:2.4.0")

    testImplementation(kotlin("test"))
    // kctfork 0.15.0 está compilado contra Kotlin 2.4.21 (la 0.16.0, contra 2.5.0): compila en memoria con KSP2.
    testImplementation("dev.zacsweers.kctfork:core:0.15.0")
    testImplementation("dev.zacsweers.kctfork:ksp:0.15.0")
    // kctfork 0.15.0 trae la implementación de KSP 2.3.14: se alinea con la API fijada (2.3.15), la misma del plugin.
    testImplementation("com.google.devtools.ksp:symbol-processing-aa-embeddable:2.3.15")
    testImplementation("com.google.devtools.ksp:symbol-processing-common-deps:2.3.15")
    testImplementation("com.google.devtools.ksp:symbol-processing:2.3.15")
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
