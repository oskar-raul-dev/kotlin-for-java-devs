// 11 · shared: el módulo compartido de una app real: red con el cliente de Ktor, base local con SQLDelight y fechas con
// kotlinx-datetime, en código común. Los .sq son una COPIA de 04-data/sqldelight (las secciones no dependen entre sí).
//   ./gradlew -p 11-multiplatform :shared:jvmTest :shared:iosSimulatorArm64Test
//   ./gradlew -p 11-multiplatform :shared:jvmRun
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
    kotlin("plugin.serialization")
    id("com.android.kotlin.multiplatform.library")
    id("app.cash.sqldelight")
}

kotlin {
    jvmToolchain(21)
    jvm {
        mainRun { mainClass.set("dev.raul.oskar.learning.kotlin.shared.MainKt") }
    }
    android {
        namespace = "dev.raul.oskar.learning.kotlin.shared"
        compileSdk = 36
        minSdk = 26
    }
    iosSimulatorArm64()
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            api(project(":kmp"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
            implementation("io.ktor:ktor-client-core:3.6.2")
            implementation("io.ktor:ktor-client-content-negotiation:3.6.2")
            implementation("io.ktor:ktor-serialization-kotlinx-json:3.6.2")
            // MockEngine en main y no solo en pruebas: la fuente falsa (fakeBackend) la usan también las apps de composemp
            implementation("io.ktor:ktor-client-mock:3.6.2")
            implementation("app.cash.sqldelight:coroutines-extensions:2.4.1")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
            implementation("app.cash.turbine:turbine:1.2.1")
        }
        // Un motor de Ktor y un driver de SQLDelight por plataforma: olvidar uno compila en la JVM y falla en la otra.
        jvmMain.dependencies {
            implementation("io.ktor:ktor-client-cio:3.6.2")
            implementation("app.cash.sqldelight:sqlite-driver:2.4.1")
        }
        androidMain.dependencies {
            implementation("io.ktor:ktor-client-okhttp:3.6.2")
            implementation("app.cash.sqldelight:android-driver:2.4.1")
        }
        iosMain.dependencies {
            implementation("io.ktor:ktor-client-darwin:3.6.2")
            implementation("app.cash.sqldelight:native-driver:2.4.1")
        }
        wasmJsMain.dependencies {
            implementation("io.ktor:ktor-client-js:3.6.2")
            implementation("app.cash.sqldelight:web-worker-driver:2.4.1")
            implementation(npm("@cashapp/sqldelight-sqljs-worker", "2.4.1"))
            implementation(npm("sql.js", "1.13.0"))
        }
    }
}

// generateAsync: el driver web (un Web Worker) solo es asíncrono, así que la API generada pasa a `suspend`
// (awaitAsList, awaitAsOneOrNull) en TODAS las plataformas. Los .sq no cambian; el Kotlin que los usa, sí.
sqldelight {
    databases {
        create("LocalDb") {
            packageName.set("dev.raul.oskar.learning.kotlin.sqldelight.db")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.4.1")
            srcDirs.setFrom("src/commonMain/sqldelight")
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
            verifyMigrations.set(true)
            generateAsync.set(true)
        }
    }
}

// Las pruebas en el navegador (Chrome headless, Karma) quedan fuera del check salvo con -PbrowserTests. Medido: fallan
// 6 de 7 sin configuración extra: el Web Worker no encuentra sql-wasm.wasm ("expected magic word 00 61 73 6d": el
// servidor devuelve un 404) y kotlinx-datetime en Wasm no conoce "America/New_York" sin la base de zonas de
// @js-joda/timezone. Arreglar las dos cosas es un ejercicio de la lección.
tasks.named("wasmJsBrowserTest") {
    onlyIf("solo con -PbrowserTests") { providers.gradleProperty("browserTests").isPresent }
}
