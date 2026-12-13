package dev.raul.oskar.learning.kotlin.gradle

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GradleTest {

    @Test
    fun `dashes in an alias become dots in the accessor`() {
        assertEquals("libs.kotlinx.serialization.json", accessorFor("kotlinx-serialization-json"))
        assertEquals("libs.junit.platform.launcher", accessorFor("junit_platform.launcher"))
        assertEquals("libs.plugins.graalvm.native", accessorFor("graalvm-native", plugin = true))
    }

    @Test
    fun `the section catalog is parsed with refs, literal versions and BOM-managed libraries`() {
        val catalog = parseCatalog(File("../gradle/libs.versions.toml").readText())
        assertEquals("2.4.21", catalog.versions["kotlin"])
        assertEquals("1.13.0", catalog.versionOf("kotlinx-serialization-json"))
        // Sin versión: la pone el BOM.
        assertNull(catalog.versionOf("junit-platform-launcher"))
        assertEquals("com.gradleup.shadow", catalog.plugins["shadow"])
    }

    @Test
    fun `string notation and comments are understood`() {
        val catalog = parseCatalog(
            """
            [versions]
            ktor = "3.6.2" # comentario
            [libraries]
            ktor-client = "io.ktor:ktor-client-core:3.6.2"
            [plugins]
            ksp = "com.google.devtools.ksp:2.3.15"
            """.trimIndent(),
        )
        assertEquals(CatalogLibrary("ktor-client", "io.ktor:ktor-client-core", "3.6.2"), catalog.libraries.single())
        assertEquals("3.6.2", catalog.versions["ktor"])
        assertEquals("com.google.devtools.ksp:2.3.15", catalog.plugins["ksp"])
    }

    @Test
    fun `the generated BuildInfo tells the project Kotlin from the one embedded in Gradle`() {
        assertEquals("2.4.21", BuildInfo.projectKotlin)
        // La stdlib que corre es la del proyecto, no la de Gradle.
        assertEquals(KotlinVersion.CURRENT.toString(), BuildInfo.projectKotlin)
        assertTrue(BuildInfo.gradleEmbeddedKotlin.isNotBlank())
        assertEquals("9.9.1", BuildInfo.gradleVersion)
        assertEquals("1.0-SNAPSHOT", BuildInfo.moduleVersion)
    }
}
