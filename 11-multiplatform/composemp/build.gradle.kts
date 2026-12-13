// 11 · composemp: el tablero del portafolio del Mercado con Compose Multiplatform 1.13.0, el mismo código en
// escritorio (JVM), navegador (Wasm) e iOS (un framework para una app de Xcode).
//   ./gradlew -p 11-multiplatform :composemp:run                              la app de escritorio
//   ./gradlew -p 11-multiplatform :composemp:wasmJsBrowserDevelopmentRun      la app web (abre el navegador)
//   ./gradlew -p 11-multiplatform :composemp:jvmTest                          pruebas de UI con runComposeUiTest
//   ./gradlew -p 11-multiplatform :composemp:compileAllTargets                los tres targets compilan
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
    kotlin("plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    jvmToolchain(21)
    jvm()
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser { commonWebpackConfig { outputFileName = "composemp.js" } }
        binaries.executable()
    }
    iosSimulatorArm64 {
        binaries.framework { baseName = "Portfolio" }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":kmp"))
            implementation("org.jetbrains.compose.runtime:runtime:1.13.0")
            implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
            implementation("org.jetbrains.compose.material3:material3:1.13.0")
            implementation("org.jetbrains.compose.ui:ui:1.13.0")
            implementation("org.jetbrains.compose.components:components-resources:1.13.0")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.compose.ui:ui-test:1.13.0")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
        }
    }
}

// Recursos de Compose (composeResources/): el plugin genera la clase Res tipada; sin esto, su paquete sale del nombre
// del proyecto Gradle.
compose.resources {
    packageOfResClass = "dev.raul.oskar.learning.kotlin.composemp.generated.resources"
}

compose.desktop {
    application {
        mainClass = "dev.raul.oskar.learning.kotlin.composemp.MainKt"
    }
}

// La tarea de verificación del temario: los tres targets compilan (escritorio, Wasm e iOS).
tasks.register("compileAllTargets") {
    group = "verification"
    description = "Compila el tablero para escritorio, Wasm e iOS"
    dependsOn("compileKotlinJvm", "compileKotlinWasmJs", "compileKotlinIosSimulatorArm64")
}
