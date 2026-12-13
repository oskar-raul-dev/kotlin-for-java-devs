// 11 · kmp: el dominio común del Banco y del Mercado en commonMain, con un `actual` por plataforma. Targets: JVM,
// Android (plugin KMP de AGP 9), iOS (simulador arm64), JS y Wasm (los dos en Node para las pruebas).
//   ./gradlew -p 11-multiplatform :kmp:allTests          pruebas en jvm, iosSimulatorArm64, js y wasmJs
//   ./gradlew -p 11-multiplatform :kmp:jvmRun            la demo en la JVM
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

kotlin {
    jvmToolchain(21)
    jvm {
        mainRun { mainClass.set("dev.raul.oskar.learning.kotlin.kmp.MainKt") }
    }
    android {
        namespace = "dev.raul.oskar.learning.kotlin.kmp"
        compileSdk = 36
        minSdk = 26
    }
    iosSimulatorArm64()
    js { nodejs() }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { nodejs() }

    compilerOptions {
        // Las clases expect/actual siguen en Beta en 2.4.21: sin esta opción, cada una da un aviso.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
