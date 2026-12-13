// 06 · ksp (la app): usa el procesador de :ksp:processor con el plugin de KSP; el código generado queda en
// build/generated/ksp/main/kotlin y sus pruebas lo usan como cualquier otro.
//   ./gradlew -p 06-compiler :ksp:app:run --console=plain
//   ./gradlew -p 06-compiler :ksp:app:test
plugins {
    kotlin("jvm")
    id("com.google.devtools.ksp")
    application
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // "ksp" es la configuración del plugin: el procesador corre al compilar, no viaja en el classpath de la app.
    ksp(project(":ksp:processor"))

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.ksp.MainKt")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
