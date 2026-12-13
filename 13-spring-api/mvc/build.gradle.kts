// 13 · mvc: la API de transferencias con Spring MVC, JPA + Flyway, seguridad JWT, springdoc, Actuator, reintentos y
// circuit breaker, EhCache 3 (JCache, con nivel off-heap) y Valkey. Pruebas con PostgreSQL y Valkey en Testcontainers.
//   docker compose -f docker/postgres/compose.yaml up -d --wait && docker compose -f docker/valkey/compose.yaml up -d --wait
//   ./gradlew -p 13-spring-api :mvc:bootRun        (puerto 8080)
//   ./gradlew -p 13-spring-api :mvc:test
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
    id("org.springframework.boot")
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    // EhCache 3 por JCache (JSR-107): la API javax.cache y la variante jakarta del jar de EhCache.
    implementation("javax.cache:cache-api")
    implementation("org.ehcache:ehcache::jakarta")
    // Resilience4j (circuit breaker) con sus anotaciones, que necesitan AOP (en Boot 4, el starter se llama aspectj).
    implementation("io.github.resilience4j:resilience4j-spring-boot4:2.4.0")
    implementation("org.springframework.boot:spring-boot-starter-aspectj")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.0")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation(project(":contract"))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

allOpen {
    annotation("jakarta.persistence.Entity")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
