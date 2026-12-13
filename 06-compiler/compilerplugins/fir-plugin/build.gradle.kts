// 06 · compilerplugins (el plugin propio): un checker del frontend K2 (FIR) que avisa cuando una entidad JPA se
// declara como data class. Se compila contra kotlin-compiler-embeddable 2.4.21 EXACTO: la API del compilador es
// interna e inestable, y un plugin compilado para 2.4.21 casi seguro no carga en 2.5.
//   ./gradlew -p 06-compiler :compilerplugins:fir-plugin:test
plugins {
    kotlin("jvm")
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // compileOnly: el compilador ya está cuando el plugin carga; no se empaqueta con él.
    compileOnly("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.4.21")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.4.21")
    testImplementation("dev.zacsweers.kctfork:core:0.15.0")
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
