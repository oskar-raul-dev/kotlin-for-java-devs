// 12-android: versiones fijadas a propósito (docs/Versions.md). AGP 9 trae Kotlin integrado: los módulos no aplican
// `org.jetbrains.kotlin.android`; la versión de Kotlin (2.4.21) la fija el plugin de Compose, que trae su KGP.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.android.library") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
    id("com.google.dagger.hilt.android") version "2.61" apply false
    id("androidx.room") version "2.8.5" apply false
}

// Versiones de librerías, una sola vez para todos los módulos de la sección (se leen con `by rootProject.extra`).
extra["composeBom"] = "androidx.compose:compose-bom:2026.12.00"
extra["activityCompose"] = "androidx.activity:activity-compose:1.13.0"
extra["lifecycle"] = "2.11.1"
extra["navigation"] = "2.10.2"
extra["room"] = "2.8.5"
extra["datastore"] = "androidx.datastore:datastore-preferences:1.3.0"
extra["work"] = "2.12.0"
extra["hilt"] = "2.61"
extra["androidxHilt"] = "1.4.0"
extra["koinBom"] = "io.insert-koin:koin-bom:4.2.2"
extra["coroutines"] = "1.11.0"
extra["robolectric"] = "org.robolectric:robolectric:4.18.1"
extra["turbine"] = "app.cash.turbine:turbine:1.2.1"
extra["junit4"] = "junit:junit:4.13.2"
extra["kotlinTest"] = "org.jetbrains.kotlin:kotlin-test-junit:2.4.21"
extra["androidxTestCore"] = "androidx.test:core-ktx:1.7.0"
extra["androidxTestJunit"] = "androidx.test.ext:junit-ktx:1.3.0"
extra["serializationJson"] = "org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0"

// Tareas agregadas: solo pruebas en la JVM (unidad y Robolectric) de la variante debug. Las instrumentadas
// (connectedDebugAndroidTest) se corren a mano con un emulador.
val lessonModules = listOf(":cases", ":android", ":compose", ":architecture", ":androiddata", ":di", ":background", ":androidtesting")
listOf("build", "test", "check", "clean").forEach { name ->
    tasks.register(name) {
        group = "monorepo"
        description = "Corre '$name' en todos los módulos de 12-android"
        val target = if (name == "test") "testDebugUnitTest" else name
        dependsOn(lessonModules.map { "$it:$target" })
    }
}
