// 09 · webflux: el Banco y el Mercado con Spring WebFlux y corrutinas (suspend y Flow en vez de Mono y Flux), coRouter,
// WebClient y SSE. Sin base de datos: la persistencia reactiva (R2DBC) es 04 · r2dbc y 13-spring-api/reactive.
//   ./gradlew -p 09-spring :webflux:bootRun        (puerto 8080, Netty)
//   ./gradlew -p 09-spring :webflux:test
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    id("org.springframework.boot")
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    // Solo WebFlux: con spring-boot-starter-webmvc también en el classpath, ganaría MVC (servlet).
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    // El puente que hace que Spring acepte suspend y Flow (y que el contexto de Reactor llegue a la corrutina).
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

    testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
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
