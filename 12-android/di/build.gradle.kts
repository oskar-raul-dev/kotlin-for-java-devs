// 12 · di: la misma app con Hilt (grafo validado al compilar, con KSP) y con Koin (DSL en runtime), y a mano.
//   ./gradlew -p 12-android :di:installDebug
//   ./gradlew -p 12-android :di:testDebugUnitTest   (Hilt en Robolectric y Koin en la JVM)
plugins {
    id("com.android.application")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "dev.raul.oskar.learning.kotlin.di"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "dev.raul.oskar.learning.kotlin.di"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin { jvmToolchain(21) }

val hilt: String by rootProject.extra
val koinBom: String by rootProject.extra
val lifecycle: String by rootProject.extra
val activityCompose: String by rootProject.extra
val robolectric: String by rootProject.extra
val junit4: String by rootProject.extra
val kotlinTest: String by rootProject.extra
val androidxTestCore: String by rootProject.extra
val androidxTestJunit: String by rootProject.extra
val coroutines: String by rootProject.extra

dependencies {
    implementation(project(":cases"))
    implementation(activityCompose)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle")
    // Hilt: el runtime y su procesador (KSP). El plugin com.google.dagger.hilt.android genera las clases base.
    implementation("com.google.dagger:hilt-android:$hilt")
    ksp("com.google.dagger:hilt-compiler:$hilt")
    // Koin: sin procesador, todo en runtime
    implementation(platform(koinBom))
    implementation("io.insert-koin:koin-android")

    testImplementation(junit4)
    testImplementation(kotlinTest)
    testImplementation(robolectric)
    testImplementation(androidxTestCore)
    testImplementation(androidxTestJunit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines")
    testImplementation("com.google.dagger:hilt-android-testing:$hilt")
    kspTest("com.google.dagger:hilt-compiler:$hilt")
    testImplementation("io.insert-koin:koin-test")
    testImplementation("io.insert-koin:koin-test-junit4")
}
