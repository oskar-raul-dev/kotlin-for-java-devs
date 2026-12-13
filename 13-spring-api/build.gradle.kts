// 13-spring-api: Spring Boot 4.2 con Kotlin 2.4.21 y JDK 21. Proyecto autocontenido; se construye solo
// (./gradlew -p 13-spring-api test) o desde el agregador de la raíz. Lo que no está en el BOM de Boot (springdoc,
// Resilience4j) se fija en cada módulo. Versiones en docs/Versions.md.
plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.spring") version "2.4.21" apply false
    kotlin("plugin.jpa") version "2.4.21" apply false
    id("org.springframework.boot") version "4.2.0" apply false
}

listOf("build", "test", "check", "clean").forEach { name ->
    tasks.register(name) {
        group = "monorepo"
        description = "Corre '$name' en los módulos de 13-spring-api"
        dependsOn(subprojects.map { "${it.path}:$name" })
    }
}
