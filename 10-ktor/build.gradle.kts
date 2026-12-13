// 10-ktor: Ktor 3.6.2 con Kotlin 2.4.21 y JDK 21. Proyecto autocontenido (sin parent común); se construye solo
// (./gradlew -p 10-ktor test) o desde el agregador de la raíz. Versiones fijadas: ver docs/Versions.md.
plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // El BOM de Ktor alinea todos los módulos (servidor, cliente y pruebas) en la misma versión.
    implementation(platform("io.ktor:ktor-bom:3.6.2"))

    // Servidor: motor Netty, JSON con kotlinx-serialization, errores, autenticación JWT y WebSockets.
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-netty")
    implementation("io.ktor:ktor-server-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    implementation("io.ktor:ktor-server-status-pages")
    implementation("io.ktor:ktor-server-auth-jwt")
    implementation("io.ktor:ktor-server-websockets")

    // Cliente: motor CIO (100 % Kotlin, corrutinas), JSON, reintentos y tiempos límite (vienen en el core).
    implementation("io.ktor:ktor-client-core")
    implementation("io.ktor:ktor-client-cio")
    implementation("io.ktor:ktor-client-content-negotiation")
    implementation("io.ktor:ktor-client-websockets")

    // Ktor registra por SLF4J: sin binding imprime un aviso. Como en 04-data.
    runtimeOnly("org.slf4j:slf4j-simple:2.0.20")

    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation("io.ktor:ktor-client-mock")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

// Cada lección tiene su Main.kt; se elige con -Plesson=<subpaquete> (por defecto: server):
//   ./gradlew -p 10-ktor run -Plesson=client
val lesson: String = (findProperty("lesson") as String?) ?: "server"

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
