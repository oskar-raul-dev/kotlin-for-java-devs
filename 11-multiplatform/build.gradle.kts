// 11-multiplatform: Kotlin Multiplatform con un subproyecto por lección (kmp, shared, composemp, web). Fuera del
// composite de la raíz: tiene su propio wrapper (Gradle 9.9.1, el mismo número que la raíz) porque AGP y el plugin de
// Kotlin Multiplatform fijan qué Gradle aceptan. Versiones fijadas a propósito (docs/Versions.md): Kotlin 2.4.21,
// AGP 9.5.3, Compose Multiplatform 1.13.0, SQLDelight 2.4.1, Ktor 3.6.2, kotlinx-datetime 0.8.0.
//   ./gradlew test        las pruebas que corren sin navegador (JVM, iOS simulador, Node para JS y Wasm)
plugins {
    kotlin("multiplatform") version "2.4.21" apply false
    kotlin("plugin.serialization") version "2.4.21" apply false
    kotlin("plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.compose") version "1.13.0" apply false
    id("com.android.kotlin.multiplatform.library") version "9.5.3" apply false
    id("app.cash.sqldelight") version "2.4.1" apply false
}

// Tareas agregadas como en 09-spring: cada lección es un subproyecto. Solo entra lo que corre sin navegador: JVM,
// simulador de iOS y Node (JS y Wasm). Las pruebas de shared en wasmJs necesitan un navegador (el driver de SQLDelight
// es un Web Worker) y quedan fuera; composemp se prueba en la JVM y comprueba que compila en los tres targets.
val testTasks = listOf(
    ":kmp:allTests",
    ":shared:jvmTest", ":shared:iosSimulatorArm64Test",
    ":composemp:jvmTest",
    ":web:allTests",
)
tasks.register("test") {
    group = "verification"
    description = "Corre las pruebas que no necesitan navegador en todas las lecciones"
    dependsOn(testTasks)
}

// El plugin de JS/Wasm aplica `base` a la raíz (para Node y Yarn), así que build, check y clean ya existen: se
// enganchan en vez de registrarse.
plugins.apply("base")
tasks.named("check") {
    dependsOn("test", ":shared:verifyCommonMainLocalDbMigration", ":composemp:compileAllTargets")
}
tasks.named("build") {
    dependsOn("check", listOf(":kmp", ":shared", ":composemp", ":web").map { "$it:assemble" })
}
tasks.named("clean") {
    dependsOn(listOf(":kmp", ":shared", ":composemp", ":web").map { "$it:clean" })
}
