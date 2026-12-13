// 12 · background: trabajo en segundo plano confiable con WorkManager (restricciones, reintentos, trabajo único).
//   ./gradlew -p 12-android :background:testDebugUnitTest   (work-testing + Robolectric, en la JVM)
plugins {
    id("com.android.library")
}

android {
    namespace = "dev.raul.oskar.learning.kotlin.background"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 26 }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin { jvmToolchain(21) }

val work: String by rootProject.extra
val robolectric: String by rootProject.extra
val junit4: String by rootProject.extra
val kotlinTest: String by rootProject.extra
val androidxTestCore: String by rootProject.extra
val androidxTestJunit: String by rootProject.extra
val coroutines: String by rootProject.extra

dependencies {
    api(project(":cases"))
    implementation("androidx.work:work-runtime-ktx:$work")

    testImplementation(junit4)
    testImplementation(kotlinTest)
    testImplementation(robolectric)
    testImplementation(androidxTestCore)
    testImplementation(androidxTestJunit)
    testImplementation("androidx.work:work-testing:$work")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines")
}
