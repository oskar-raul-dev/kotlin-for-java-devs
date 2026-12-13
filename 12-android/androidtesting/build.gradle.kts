// 12 · androidtesting: la pirámide de pruebas de la app del cliente: unidad (JVM), Robolectric, UI de Compose e
// instrumentadas en el emulador. También una pantalla de vistas clásicas con ViewBinding (el ⚡ de 20 · android14).
//   ./gradlew -p 12-android :androidtesting:testDebugUnitTest            (unidad, Robolectric y Compose en la JVM)
//   ./gradlew -p 12-android :androidtesting:connectedDebugAndroidTest    (instrumentadas: con un emulador arriba)
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.raul.oskar.learning.kotlin.androidtesting"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "dev.raul.oskar.learning.kotlin.androidtesting"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures {
        compose = true
        // ViewBinding: una clase generada por layout XML (ActivityBalanceBinding) con una propiedad por vista con id.
        viewBinding = true
    }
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
val turbine: String by rootProject.extra

dependencies {
    implementation(project(":cases"))
    implementation(platform(composeBom))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation(activityCompose)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycle")

    // Nivel 1 y 2: JVM y Robolectric
    testImplementation(junit4)
    testImplementation(kotlinTest)
    testImplementation(robolectric)
    testImplementation(androidxTestCore)
    testImplementation(androidxTestJunit)
    testImplementation(turbine)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // Nivel 4: instrumentadas (en el emulador): las mismas APIs, otro runner
    androidTestImplementation(platform(composeBom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation(androidxTestJunit)
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation(kotlinTest)
}
