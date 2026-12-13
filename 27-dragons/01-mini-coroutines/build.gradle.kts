// 🐉 1 · Mini kotlinx.coroutines (02-coroutines + 06-compiler). Versiones fijadas a propósito: Kotlin 2.4.21, JDK 21.
// El código de main NO puede depender de kotlinx.coroutines (solo kotlin.coroutines de la stdlib); kotlinx está solo en
// las pruebas, como referencia de comportamiento y para comparar las velas del feed.
plugins {
    kotlin("jvm") version "2.4.21"
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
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
