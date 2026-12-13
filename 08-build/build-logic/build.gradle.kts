// Los plugins de convención (scripts precompilados en src/main/kotlin/*.gradle.kts y clases en
// dev.raul.oskar.learning.kotlin.gradle/packaging) y sus pruebas con Gradle TestKit.
//   ./gradlew -p 08-build/build-logic test        (o ./gradlew -p 08-build test, que también las corre)
plugins {
    // kotlin-dsl: compila scripts .gradle.kts como plugins y aplica java-gradle-plugin (metadatos para TestKit).
    `kotlin-dsl`
}

dependencies {
    // Para aplicar un plugin desde un plugin de convención, su artefacto va en el classpath de build-logic.
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.serialization.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.ktlint.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    implementation(libs.dokka.gradle.plugin)

    testImplementation(gradleTestKit())
    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testRuntimeOnly(libs.junit.platform.launcher)
}

gradlePlugin {
    plugins {
        register("buildInfo") {
            id = "learning.build-info"
            implementationClass = "dev.raul.oskar.learning.kotlin.gradle.BuildInfoPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
    // Cada prueba arranca builds de Gradle de verdad (TestKit): lentas, así que se reporta cada una.
    testLogging {
        events("passed", "skipped", "failed")
    }
    // Los fixtures de las pruebas (proyectos de muestra) y el catálogo, para copiarlos a cada build temporal.
    systemProperty("catalog", layout.projectDirectory.file("../gradle/libs.versions.toml").asFile.absolutePath)
}
