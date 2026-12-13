// 11 · web: el motor de comisiones del Mercado en el navegador, compilado a JavaScript (Kotlin/JS) y a WebAssembly
// (Kotlin/Wasm), con una API @JsExport. Las pruebas corren en Node para los dos targets.
//   ./gradlew -p 11-multiplatform :web:allTests        jsNodeTest y wasmJsNodeTest
//   ./gradlew -p 11-multiplatform :web:bundleSizes     el tamaño de cada salida de producción
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
}

kotlin {
    js {
        nodejs()
        binaries.library()
        generateTypeScriptDefinitions()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        nodejs()
        binaries.library()
        generateTypeScriptDefinitions()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// La tabla del ⚡ empieza aquí: cuánto pesa cada salida de producción (sin minificar con webpack).
tasks.register("bundleSizes") {
    group = "verification"
    description = "Imprime el tamaño de las salidas de producción de JS y Wasm"
    dependsOn("compileProductionLibraryKotlinJs", "compileProductionLibraryKotlinWasmJs")
    val dirs = listOf("js", "wasmJs").associateWith { layout.buildDirectory.dir("compileSync/$it/main/productionLibrary/kotlin") }
    doLast {
        dirs.forEach { (target, dir) ->
            val files = dir.get().asFile.walkTopDown().filter { it.isFile && (it.extension == "js" || it.extension == "mjs" || it.extension == "wasm") }.toList()
            println("$target: ${files.sumOf { it.length() } / 1024} KiB en ${files.size} archivos")
            files.sortedByDescending { it.length() }.take(4).forEach { println("  ${it.name}: ${it.length() / 1024} KiB") }
        }
    }
}
