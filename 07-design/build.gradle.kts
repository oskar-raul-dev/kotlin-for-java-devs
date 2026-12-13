// 07-design: diseño en Kotlin (idioms, gof, fp con Arrow, architecture hexagonal + DDD). Proyecto autocontenido (sin
// parent común); se construye solo (./gradlew -p 07-design test) o desde el agregador de la raíz.
// Versiones fijadas a propósito: Kotlin 2.4.21, Arrow 2.3.0, KSP 2.3.15, JDK 21. Se repiten en cada sección (sin parent
// común): mantenerlas en sincronía con docs/Versions.md.
plugins {
    kotlin("jvm") version "2.4.21"
    // KSP: genera las optics de Arrow (@optics) en build/generated/ksp
    id("com.google.devtools.ksp") version "2.3.15"
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // fp: errores como valores (Either, Raise, acumulación) y optics
    implementation("io.arrow-kt:arrow-core:2.3.0")
    implementation("io.arrow-kt:arrow-optics:2.3.0")
    ksp("io.arrow-kt:arrow-optics-ksp-plugin:2.3.0")
    // gof: el Observer con StateFlow
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    // architecture: el adaptador JDBC del puerto de cuentas, contra H2 en memoria (sin Docker)
    implementation("com.h2database:h2:2.5.252")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    // El BOM alinea JUnit y el launcher se declara explícito, como en el resto de las secciones.
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

// gof trae las versiones Java de los patrones en src/main/java: javac con todos los avisos como error (como interop en
// 01-language). El Kotlin del módulo NO lleva allWarningsAsErrors.
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

// Cada lección tiene su propio Main.kt; se elige con -Plesson=<subpaquete> (por defecto: idioms):
//   ./gradlew -p 07-design run -Plesson=fp
val lesson: String = (findProperty("lesson") as String?) ?: "idioms"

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
