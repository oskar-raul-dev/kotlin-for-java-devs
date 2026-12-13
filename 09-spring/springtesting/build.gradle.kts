// 09 · springtesting: cómo probar las apps de boot y springdata a cada nivel (unidad, slice, aplicación completa) con los
// DSL de Kotlin, SpringMockK y Testcontainers. Solo tiene pruebas: el código bajo prueba son los otros dos módulos.
//   ./gradlew -p 09-spring :springtesting:test          (corre también la suite dataTest)
//
// Dos suites de pruebas (JVM Test Suites de Gradle), una por aplicación, porque juntas en un classpath se pisan: los
// dos application.yml compiten (gana uno) y, con JPA en el classpath, la app de boot intenta configurar un DataSource
// que no tiene (medido: "Failed to determine a suitable driver class").
//   src/test      → la app de boot (web: slice, aplicación completa, caché de contextos)
//   src/dataTest  → la app de springdata (slice de JPA contra PostgreSQL en Testcontainers)
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    `jvm-test-suite`
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter()
            dependencies {
                implementation(platform(SpringBootPlugin.BOM_COORDINATES))
                implementation(project(":boot"))
                implementation("org.springframework.boot:spring-boot-starter-webmvc-test")
                // SpringMockK: @MockkBean y @SpykBean, el @MockitoBean de MockK (05 · mockk). No está en el BOM de Boot.
                implementation("com.ninja-squad:springmockk:5.0.1")
                implementation("org.jetbrains.kotlin:kotlin-test-junit5")
            }
        }
        register<JvmTestSuite>("dataTest") {
            useJUnitJupiter()
            dependencies {
                implementation(platform(SpringBootPlugin.BOM_COORDINATES))
                implementation(project(":springdata"))
                implementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
                implementation("org.springframework.boot:spring-boot-testcontainers")
                implementation("org.testcontainers:testcontainers-postgresql")
                implementation("org.testcontainers:testcontainers-junit-jupiter")
                implementation("org.jetbrains.kotlin:kotlin-test-junit5")
            }
        }
    }
}

kotlin {
    jvmToolchain(21)
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("passed", "skipped", "failed")
    }
}

// El agregador llama a ":test": que corra también la otra suite.
tasks.named("test") { dependsOn(testing.suites.named("dataTest")) }
