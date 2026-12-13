// 09-spring: Spring Boot 4.2 (Spring Framework 7.1) con Kotlin 2.4.21 y JDK 21. Proyecto autocontenido (sin parent
// común con las demás secciones); se construye solo (./gradlew -p 09-spring test) o desde el agregador de la raíz.
// Las versiones de Spring y de sus dependencias las fija el BOM de Spring Boot (que coincide con la base en Kotlin,
// coroutines, Hibernate, Reactor y drivers); lo que no está en el BOM se fija en cada subproyecto. Ver docs/Versions.md.
plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.spring") version "2.4.21" apply false
    kotlin("plugin.jpa") version "2.4.21" apply false
    id("org.springframework.boot") version "4.2.0" apply false
}

// El agregador de la raíz llama a ":test" (y build, check, clean) de cada sección: aquí reparten a los subproyectos.
listOf("build", "test", "check", "clean").forEach { name ->
    tasks.register(name) {
        group = "monorepo"
        description = "Corre '$name' en todas las lecciones de 09-spring"
        dependsOn(subprojects.map { "${it.path}:$name" })
    }
}
