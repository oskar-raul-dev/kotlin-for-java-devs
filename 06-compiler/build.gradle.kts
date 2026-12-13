// 06-compiler: bytecode, reflexión, KSP y plugins del compilador, con Kotlin 2.4.21 y JDK 21. Proyecto autocontenido
// (sin parent común con las demás secciones); se construye solo (./gradlew -p 06-compiler test) o desde el agregador de
// la raíz. Versiones fijadas a propósito (docs/Versions.md): KSP 2.3.15 (KSP2, ya no sigue la versión de Kotlin),
// KotlinPoet 2.4.0, kotlin-compile-testing (kctfork) 0.15.0 (la 0.16.0 pide Kotlin 2.5), kotlinx-serialization 1.13.0.
// El plugin FIR se compila contra kotlin-compiler-embeddable 2.4.21 exacto: la API del compilador no es estable.
plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.allopen") version "2.4.21" apply false
    kotlin("plugin.noarg") version "2.4.21" apply false
    kotlin("plugin.serialization") version "2.4.21" apply false
    kotlin("plugin.power-assert") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
}

// Los proyectos con código (ksp es solo una carpeta que agrupa processor y app).
val lessons = listOf(":bytecode", ":reflection", ":ksp:processor", ":ksp:app", ":compilerplugins", ":compilerplugins:fir-plugin")

// El agregador de la raíz llama a ":test" (y build, check, clean) de cada sección: aquí reparten a los subproyectos.
listOf("build", "test", "check", "clean").forEach { name ->
    tasks.register(name) {
        group = "monorepo"
        description = "Corre '$name' en todas las lecciones de 06-compiler"
        dependsOn(lessons.map { "$it:$name" })
    }
}
