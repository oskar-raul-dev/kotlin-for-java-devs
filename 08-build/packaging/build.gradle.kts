// 08 · packaging: el conciliador del Banco en cuatro paquetes: fat jar (Shadow), distribución de `application`,
// imagen de jlink (un JRE recortado con la app al lado) y binario nativo (GraalVM). Las pruebas corren los tres
// primeros; el nativo tarda, así que tiene su propia tarea de verificación, fuera de `test` y `check`.
//   ./gradlew -p 08-build :packaging:run --args="--json" --console=plain
//   ./gradlew -p 08-build :packaging:shadowJar :packaging:installDist :packaging:jlinkImage
//   ./gradlew -p 08-build :packaging:test                 (prueba de humo de cada artefacto)
//   ./gradlew -p 08-build :packaging:verifyNative         (nativeCompile con GraalVM 21 y lo corre; ~1 min)
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import dev.raul.oskar.learning.kotlin.packaging.JlinkImage
import dev.raul.oskar.learning.kotlin.packaging.VerifyCli

plugins {
    id("learning.kotlin-serialization")
    id("learning.quality")
    application
    alias(libs.plugins.shadow)
    alias(libs.plugins.graalvm.native)
}

dependencies {
    // Dos drivers JDBC que nadie usa: los dos registran java.sql.Driver en META-INF/services, para ver qué hace el fat jar.
    runtimeOnly(libs.h2)
    runtimeOnly(libs.postgresql)
}

val main = "dev.raul.oskar.learning.kotlin.packaging.MainKt"

application {
    mainClass.set(main)
    applicationName = "reconcile"
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
}

// El fat jar: la app, la stdlib de Kotlin y todas las dependencias en un solo jar ejecutable con `java -jar`.
// mergeServiceFiles() junta los META-INF/services de igual nombre en vez de quedarse con uno. Medido con Shadow 9.6.1:
// solo no alcanza, porque la estrategia de duplicados por defecto (EXCLUDE) descarta el segundo archivo antes de que
// llegue a fusionarse; hay que dejar pasar los duplicados de META-INF/services.
tasks.shadowJar {
    archiveClassifier.set("all")
    mergeServiceFiles()
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

// El mismo fat jar sin fusionar los servicios: la trampa, para que las pruebas la vean (gana el primer archivo).
val shadowJarWithoutMerge = tasks.register<ShadowJar>("shadowJarWithoutMerge") {
    group = "distribution"
    description = "Fat jar sin mergeServiceFiles(): un archivo de servicios pisa al otro"
    archiveClassifier.set("nomerge")
    from(sourceSets.main.map { it.output })
    configurations.set(listOf(project.configurations.runtimeClasspath.get()))
    manifest.attributes["Main-Class"] = main
}

val jdk = javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) }

// Un JRE con solo java.base (lo único que usan la app, la stdlib y kotlinx-serialization) y la app por classpath.
val jlinkImage = tasks.register<JlinkImage>("jlinkImage") {
    group = "distribution"
    description = "Imagen de jlink: runtime recortado + la app"
    launcher.set(jdk)
    modules.set(listOf("java.base"))
    classpath.from(tasks.jar, configurations.runtimeClasspath)
    mainClass.set(main)
    launcherName.set("reconcile")
    outputDirectory.set(layout.buildDirectory.dir("jlink/reconcile"))
}

graalvmNative {
    // El repositorio de metadatos de alcance (configuración de reflexión de librerías conocidas) viene encendido, pero el
    // de Native Build Tools 1.1.21 trae un esquema que GraalVM CE 21.0.2 no entiende (medido: nativeCompile falla). Esta
    // app no lo necesita: kotlinx-serialization genera su código al compilar y no usa reflexión.
    metadataRepository {
        enabled.set(false)
    }
    binaries.named("main") {
        imageName.set("reconcile")
        mainClass.set(main)
        // native-image viene con GraalVM, no con un JDK cualquiera: se pide un toolchain de ese fabricante (Gradle
        // encuentra el 21.0.2-graalce de SDKMAN). Solo se resuelve si la tarea corre.
        javaLauncher.set(
            javaToolchains.launcherFor {
                languageVersion.set(JavaLanguageVersion.of(21))
                vendor.set(JvmVendorSpec.GRAAL_VM)
            },
        )
        // Los recursos del classpath no entran solos al binario: los CSV de muestra se piden aquí. Y el enum
        // kotlin.DeprecationLevel: native-image lee al compilar las anotaciones (el `@Deprecated` de Kotlin tiene
        // `level = WARNING` por defecto) y eso inicializa el enum; sin permitirlo, falla con "Classes that should be
        // initialized at run time got initialized during image building" (medido con GraalVM CE 21.0.2).
        buildArgs.addAll(
            "--no-fallback",
            "-H:IncludeResources=sample/.*",
            "--initialize-at-build-time=kotlin.DeprecationLevel",
        )
    }
}

tasks.register<VerifyCli>("verifyNative") {
    group = "verification"
    description = "Compila el binario nativo y comprueba su salida (no está en check: tarda)"
    binary.set(tasks.nativeCompile.flatMap { it.outputFile })
    arguments.set(listOf("--json"))
    expected.set(listOf("\"matched\":[", "BNK-70004", "JE-000005", "\"difference\":\"26.40\""))
}

tasks.test {
    // Las pruebas de humo corren los artefactos reales: se construyen antes.
    dependsOn(tasks.shadowJar, shadowJarWithoutMerge, tasks.installDist, jlinkImage)
    val fatJar = tasks.shadowJar.flatMap { it.archiveFile }
    val noMerge = shadowJarWithoutMerge.flatMap { it.archiveFile }
    val dist = tasks.installDist.map { it.destinationDir }
    val image = jlinkImage.flatMap { it.outputDirectory }
    jvmArgumentProviders.add {
        listOf(
            "-Dpackaging.fatJar=${fatJar.get().asFile}",
            "-Dpackaging.noMergeJar=${noMerge.get().asFile}",
            "-Dpackaging.dist=${dist.get()}",
            "-Dpackaging.jlink=${image.get().asFile}",
        )
    }
}
