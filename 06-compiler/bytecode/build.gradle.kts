// 06 · bytecode: lo que genera Kotlin para cada construcción, leído con javap desde las pruebas (ToolProvider).
//   ./gradlew -p 06-compiler :bytecode:run --console=plain
//   ./gradlew -p 06-compiler :bytecode:test
plugins {
    kotlin("jvm")
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.bytecode.MainKt")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
