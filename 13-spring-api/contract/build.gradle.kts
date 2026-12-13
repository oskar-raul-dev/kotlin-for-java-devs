// contract: las pruebas HTTP de la API, escritas una vez y heredadas por los dos sabores. Van en src/main (no en
// src/test) para que otros módulos las usen como dependencia de pruebas. Hablan HTTP de verdad con WebTestClient
// (que necesita el cliente de WebFlux, solo en el classpath de pruebas de quien lo use).
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    kotlin("jvm")
    `java-library`
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    api(platform(SpringBootPlugin.BOM_COORDINATES))
    api("org.springframework:spring-test")
    api("org.springframework:spring-webflux")
    api("io.projectreactor.netty:reactor-netty-http")
    api("tools.jackson.module:jackson-module-kotlin")
    api("org.jetbrains.kotlin:kotlin-test-junit5")
    api("org.junit.jupiter:junit-jupiter-api")
}

kotlin {
    jvmToolchain(21)
}
