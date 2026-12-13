// 12 · architecture: ViewModel con StateFlow, flujo unidireccional, eventos de una vez y navegación con rutas tipadas.
//   ./gradlew -p 12-android :architecture:installDebug        (con un emulador o un teléfono conectado)
//   ./gradlew -p 12-android :architecture:testDebugUnitTest   (Robolectric, en la JVM)
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    // Rutas de navegación tipadas: las rutas son clases @Serializable
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "dev.raul.oskar.learning.kotlin.architecture"
    // La BOM de Compose 2026.12.00 pide compilar contra la API 37.1 (medido); targetSdk sigue en 36.
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "dev.raul.oskar.learning.kotlin.architecture"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { compose = true }
    // Robolectric necesita los recursos y el manifiesto fusionado para inflar pantallas y leer R.string.
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin { jvmToolchain(21) }

val composeBom: String by rootProject.extra
val activityCompose: String by rootProject.extra
val lifecycle: String by rootProject.extra
val robolectric: String by rootProject.extra
val junit4: String by rootProject.extra
val kotlinTest: String by rootProject.extra
val androidxTestCore: String by rootProject.extra
val androidxTestJunit: String by rootProject.extra
val coroutines: String by rootProject.extra
val navigation: String by rootProject.extra
val turbine: String by rootProject.extra
val serializationJson: String by rootProject.extra

dependencies {
    implementation(project(":cases"))
    implementation(platform(composeBom))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation(activityCompose)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycle")
    implementation("androidx.navigation:navigation-compose:$navigation")
    implementation(serializationJson)

    testImplementation(junit4)
    testImplementation(kotlinTest)
    testImplementation(robolectric)
    testImplementation(androidxTestCore)
    testImplementation(androidxTestJunit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines")
    // Pruebas de UI de Compose: corren en Robolectric (aquí) y en el emulador (androidTest) con la misma API.
    testImplementation(turbine)
    testImplementation("androidx.lifecycle:lifecycle-runtime-testing:$lifecycle")
    testImplementation("androidx.navigation:navigation-testing:$navigation")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
