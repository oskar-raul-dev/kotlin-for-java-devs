// 12 · androiddata: Room (base local como fuente de verdad) y DataStore, con una migración de esquema probada.
//   ./gradlew -p 12-android :androiddata:testDebugUnitTest   (Robolectric, en la JVM)
// Room genera su código con KSP (no kapt) y exporta cada versión del esquema a schemas/ (va al repo): las pruebas de
// migración la leen como asset.
plugins {
    id("com.android.library")
    id("com.google.devtools.ksp")
    id("androidx.room")
}

android {
    namespace = "dev.raul.oskar.learning.kotlin.androiddata"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 26 }
    testOptions { unitTests.isIncludeAndroidResources = true }
    // MigrationTestHelper lee los esquemas exportados como assets: también en las pruebas de la JVM.
    sourceSets["test"].assets.directories.add("$projectDir/schemas")
}

kotlin { jvmToolchain(21) }

room {
    schemaDirectory("$projectDir/schemas")
}

val room: String by rootProject.extra
val datastore: String by rootProject.extra
val robolectric: String by rootProject.extra
val junit4: String by rootProject.extra
val kotlinTest: String by rootProject.extra
val androidxTestCore: String by rootProject.extra
val androidxTestJunit: String by rootProject.extra
val coroutines: String by rootProject.extra
val turbine: String by rootProject.extra

dependencies {
    api(project(":cases"))
    implementation("androidx.room:room-runtime:$room")
    implementation("androidx.room:room-ktx:$room")
    ksp("androidx.room:room-compiler:$room")
    implementation(datastore)

    testImplementation(junit4)
    testImplementation(kotlinTest)
    testImplementation(robolectric)
    testImplementation(androidxTestCore)
    testImplementation(androidxTestJunit)
    testImplementation(turbine)
    testImplementation("androidx.room:room-testing:$room")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutines")
}
