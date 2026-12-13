// Las pruebas del criterio del 🐉 2. Las de Testcontainers quedan SKIPPED sin Docker; las demás fallan hasta resolverlo.
plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}

dependencies {
    testImplementation(project(":domain"))
    testImplementation(project(":backend"))
    testImplementation(project(":client"))
    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation(platform("io.ktor:ktor-bom:3.6.2"))
    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation("io.ktor:ktor-client-content-negotiation")
    testImplementation("io.ktor:ktor-serialization-kotlinx-json")
    testImplementation("org.testcontainers:testcontainers-postgresql:2.0.5")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter:2.0.5")
    testImplementation("org.postgresql:postgresql:42.7.14")
    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.20")
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
    workingDir = rootDir
    testLogging { events("passed", "skipped", "failed") }
}
