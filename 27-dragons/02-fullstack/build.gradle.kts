// 🐉 2 · Producto full-stack (04 + 09/10 + 11/12 + 08). Versiones fijadas a propósito (las de 10-ktor y 05-testing):
// Kotlin 2.4.21, Ktor 3.6.2, kotlinx-serialization 1.13.0, kotlinx-coroutines 1.11.0, Testcontainers 2.0.5, JDK 21.
plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.serialization") version "2.4.21" apply false
}

subprojects {
    group = "dev.raul.oskar.learning.kotlin"
    version = "1.0-SNAPSHOT"
    repositories { mavenCentral() }
}

listOf("build", "test", "check", "clean").forEach { name ->
    tasks.register(name) {
        group = "monorepo"
        dependsOn(subprojects.map { "${it.path}:$name" })
    }
}
