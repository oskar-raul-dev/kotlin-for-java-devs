// 09 · boot: la API de transferencias del Banco con Spring MVC. Sin base de datos (el ledger va en memoria): la
// persistencia es la lección springdata.
//   ./gradlew -p 09-spring :boot:bootRun          (puerto 8080)
//   ./gradlew -p 09-spring :boot:test
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    kotlin("jvm")
    // kotlin-spring = all-open para @Component (y sus derivadas), @Transactional, @Async, @Cacheable…: sin él, los
    // beans son final y Spring no puede crear sus proxies.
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
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    // Jackson 3 (tools.jackson) entiende constructores de Kotlin, nulabilidad y valores por defecto con este módulo;
    // Boot lo registra solo si está en el classpath.
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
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
