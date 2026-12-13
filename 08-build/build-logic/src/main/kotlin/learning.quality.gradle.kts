// Plugin de convención: análisis estático (detekt), formato (ktlint) y cobertura (Kover) en `check`. Hacen fallar el
// build, no la revisión de código. Solo lo aplican los módulos de 08-build (aplicarlo a todo el repo es el ⚡ de quality).
import io.gitlab.arturbosch.detekt.Detekt

plugins {
    id("io.gitlab.arturbosch.detekt")
    id("org.jlleitschuh.gradle.ktlint")
    id("org.jetbrains.kotlinx.kover")
}

val libs = the<VersionCatalogsExtension>().named("libs")

detekt {
    // Las reglas por defecto más los ajustes del repo (config/detekt/detekt.yml de 08-build, si existe).
    buildUponDefaultConfig = true
    val shared = rootProject.layout.projectDirectory.file("config/detekt/detekt.yml").asFile
    if (shared.exists()) config.setFrom(shared)
    // La baseline congela la deuda vieja: lo que está en el archivo no falla. Si no existe, no se usa.
    baseline = file("detekt-baseline.xml")
}

// detekt 1.23.8 trae su propio compilador de Kotlin (2.0.21). Medido: aquí su configuración ya resuelve 2.0.21 aunque el
// proyecto use 2.4.21; si un BOM de Kotlin (por ejemplo, el manejo de dependencias de Spring) la subiera, detekt no
// arrancaría ("compiled with Kotlin 2.0.21 but is currently running with …"). Se fija lo que detekt espera.
configurations.matching { it.name == "detekt" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") useVersion(io.gitlab.arturbosch.detekt.getSupportedKotlinVersion())
    }
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = libs.findVersion("jdk").get().requiredVersion
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

// `check` corre detekt (sin resolución de tipos) por defecto; detektMain (con tipos) se agrega para que reglas como
// UnsafeCallOnNullableType (el `!!`) también hagan fallar el build.
tasks.named("check") {
    dependsOn("detektMain", "detektTest")
}

ktlint {
    version.set(libs.findVersion("ktlint").get().requiredVersion)
    // El código generado (BuildInfo.kt de learning.build-info) no se formatea ni se revisa.
    filter {
        exclude { it.file.path.contains("/build/") }
    }
}

kover {
    reports {
        filters {
            excludes {
                // Las demos (Main.kt) y el código generado no cuentan para la cobertura.
                classes("*.MainKt", "*.BuildInfo")
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
