// 21 · boot27: la API de transferencias del Banco (la de 09-spring/boot) escrita como en 2022: Spring Boot 2.7.18,
// Kotlin 1.6.21, javax.*, Hibernate 5.6 y PostgreSQL. Como se hacía entonces, con el plugin
// io.spring.dependency-management (hoy se prefiere platform(...) con el BOM, como en 09-spring).
//   ./gradlew :boot27:bootRun                      (PostgreSQL de docker/postgres arriba)
//   ./gradlew :boot27:test                         (las pruebas con base quedan SKIPPED si no responde)
plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")      // Jackson 2 (com.fasterxml), no 3
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
}

// La toolchain con el bloque largo, como en el módulo raíz del track.
kotlin {
    jvmToolchain {
        (this as JavaToolchainSpec).languageVersion.set(JavaLanguageVersion.of(17))
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    // Lo que recomendaba Spring en 2022: que las anotaciones de nulabilidad de Spring (JSR-305) sean errores.
    kotlinOptions.freeCompilerArgs += "-Xjsr305=strict"
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
