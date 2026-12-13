// Copias mínimas de los casos (docs/Casos.md) para las lecciones de 12-android: Money, cuentas y movimientos del Banco,
// tickers y precios del Mercado, las reglas de una transferencia y un servidor falso. Ninguna sección depende de otra.
plugins {
    id("com.android.library")
}

android {
    namespace = "dev.raul.oskar.learning.kotlin.cases"
    // La BOM de Compose 2026.12.00 pide compilar contra la API 37.1 (medido); targetSdk sigue en 36.
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 26 }
}

kotlin { jvmToolchain(21) }

val coroutines: String by rootProject.extra
val junit4: String by rootProject.extra
val kotlinTest: String by rootProject.extra

dependencies {
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutines")
    testImplementation(junit4)
    testImplementation(kotlinTest)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines")
}
