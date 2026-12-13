// 06 · compilerplugins: los plugins del compilador que usa todo backend Kotlin (all-open, no-arg, serialization,
// power-assert), medidos en las pruebas. El plugin propio con FIR está en el subproyecto fir-plugin.
//   ./gradlew -p 06-compiler :compilerplugins:run --console=plain
//   ./gradlew -p 06-compiler :compilerplugins:test
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertCompilationFilter

plugins {
    kotlin("jvm")
    // Los cuatro vienen con kotlinc 2.4.21, pero ninguno se activa solo: cada uno se declara aquí.
    kotlin("plugin.allopen")
    kotlin("plugin.noarg")
    kotlin("plugin.serialization")
    kotlin("plugin.power-assert")
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

// all-open: abre (quita el final de) las clases con @Proxied y sus miembros, como hace kotlin-spring con @Component.
allOpen {
    annotation("dev.raul.oskar.learning.kotlin.compilerplugins.Proxied")
}

// no-arg: agrega un constructor sin argumentos (sintético, solo visible por reflexión) a las clases con @NoArg, como
// kotlin-jpa con @Entity. invokeInitializers = false (el valor por defecto): ese constructor NO corre los inicializadores.
noArg {
    annotation("dev.raul.oskar.learning.kotlin.compilerplugins.NoArg")
}

// power-assert: reescribe las llamadas a estas funciones para que el mensaje de falla muestre cada subexpresión.
@OptIn(ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions = listOf("kotlin.assert", "kotlin.require", "kotlin.test.assertTrue", "kotlin.test.assertEquals")
    // Medido en 2.4.21: sin esta línea el código de main no se transforma (el require de Checks.kt da "Failed requirement.").
    // ALL = main y pruebas; `includedSourceSets` hace lo mismo pero está deprecado.
    compilationFilter = PowerAssertCompilationFilter.ALL
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.compilerplugins.MainKt")
    // assert() de Kotlin solo se evalúa con -ea (como el de Java).
    applicationDefaultJvmArgs = listOf("-ea")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
