// 06 · reflection: KClass, KProperty, kotlin-reflect y su costo, con un mapper de filas a data class.
//   ./gradlew -p 06-compiler :reflection:run --console=plain     (incluye la medición: tarda unos segundos)
//   ./gradlew -p 06-compiler :reflection:test                    (corre también la suite noReflectTest)
//
// Dos suites de pruebas (JVM Test Suites de Gradle):
//   src/test          → con kotlin-reflect (lo trae la lección: el mapper usa primaryConstructor y callBy)
//   src/noReflectTest → SIN kotlin-reflect en el classpath, para medir qué funciona solo con la stdlib
plugins {
    kotlin("jvm")
    application
    `jvm-test-suite`
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // La reflexión completa de Kotlin (≈ 3.8 MB): sin ella, KClass solo sabe nombre y poco más.
    implementation("org.jetbrains.kotlin:kotlin-reflect:2.4.21")
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter("5.14.4")
            dependencies {
                implementation(project())
                implementation("org.jetbrains.kotlin:kotlin-test-junit5")
            }
        }
        // No depende del proyecto (que trae kotlin-reflect): solo de la stdlib y kotlin-test.
        register<JvmTestSuite>("noReflectTest") {
            useJUnitJupiter("5.14.4")
            dependencies {
                implementation("org.jetbrains.kotlin:kotlin-test-junit5")
            }
        }
    }
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.reflection.MainKt")
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("passed", "skipped", "failed")
    }
}

// El agregador llama a ":test": que corra también la otra suite.
tasks.named("test") { dependsOn(testing.suites.named("noReflectTest")) }
