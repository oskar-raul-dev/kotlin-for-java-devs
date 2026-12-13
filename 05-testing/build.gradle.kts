// 05-testing: pruebas (kotest, mockk, assertions, testcontainers). Proyecto autocontenido (sin parent común); se
// construye solo (./gradlew -p 05-testing test) o desde el agregador de la raíz.
// Versiones fijadas a propósito: Kotlin 2.4.21, Kotest 6.2.7, MockK 1.14.13, AssertK 0.28.1, Testcontainers 2.0.5,
// JDK 21. Se repiten en cada sección (sin parent común): mantenerlas en sincronía con docs/Versions.md.
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertCompilationFilter

plugins {
    kotlin("jvm") version "2.4.21"
    // power-assert (lección assertions): el compilador reescribe las llamadas configuradas abajo para que, al fallar,
    // el mensaje dibuje el valor de cada subexpresión. Viene con kotlinc; la versión es la de Kotlin.
    kotlin("plugin.power-assert") version "2.4.21"
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // Es una sección sobre pruebas: las librerías de prueba van también en `main`, porque cada lección guarda ahí su
    // lógica (generadores Arb, estilos de aserción, contenedores únicos) y su Main.kt las usa para la demo.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation(kotlin("test"))
    // Kotest 6: el runner sobre JUnit Platform (conviven Kotest y kotlin.test en el mismo `test`), los matchers y
    // las pruebas basadas en propiedades (Arb, checkAll, shrinking).
    implementation("io.kotest:kotest-runner-junit5:6.2.7")
    implementation("io.kotest:kotest-assertions-core:6.2.7")
    implementation("io.kotest:kotest-property:6.2.7")
    implementation("io.mockk:mockk:1.14.13")
    implementation("com.willowtreeapps.assertk:assertk:0.28.1")
    // Testcontainers 2.0: los módulos se llaman testcontainers-<módulo> (en 1.x eran postgresql, mysql, junit-jupiter).
    implementation("org.testcontainers:testcontainers-postgresql:2.0.5")
    implementation("org.testcontainers:testcontainers-mysql:2.0.5")
    implementation("org.testcontainers:testcontainers-junit-jupiter:2.0.5")
    implementation("org.postgresql:postgresql:42.7.14")
    implementation("com.mysql:mysql-connector-j:26.10.0")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.20")

    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    // El BOM alinea JUnit y el launcher se declara explícito, como en las otras secciones.
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

// Qué funciones reescribe power-assert: solo estas. `check`, `require` y `assertEquals` siguen con su mensaje plano
// (la trampa de la lección assertions). `kotlin.assert` solo corre con -ea (Gradle lo pone en las pruebas; `run` no).
@OptIn(ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions = listOf("kotlin.assert", "kotlin.test.assertTrue", "kotlin.test.assertNotNull")
    // Por defecto (TESTS) solo transforma las compilaciones de prueba; la lección assertions guarda sus estilos en
    // `main`. En 2.4.21 el viejo `includedSourceSets` está deprecado en favor de este filtro.
    compilationFilter = PowerAssertCompilationFilter.ALL
}

// Cada lección tiene su propio Main.kt; se elige con -Plesson=<subpaquete> (por defecto: kotest):
//   ./gradlew -p 05-testing run -Plesson=mockk
val lesson: String = (findProperty("lesson") as String?) ?: "kotest"

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.$lesson.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
    jvmArgs("-XX:+EnableDynamicAgentLoading")
}

tasks.test {
    // Sin useJUnitPlatform() las especificaciones de Kotest no corren y el build sale verde igual (trampa de kotest).
    useJUnitPlatform()
    // MockK carga ByteBuddy como agente en caliente; el JDK 21 lo avisa (JEP 451) y uno futuro lo prohibirá.
    jvmArgs("-XX:+EnableDynamicAgentLoading")
    testLogging {
        events("passed", "skipped", "failed")
    }
}
