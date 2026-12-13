package dev.raul.oskar.learning.kotlin.compat

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CompatTest {

    private val facade = Class.forName("dev.raul.oskar.learning.kotlin.compat.QuotesApi")

    @Test
    fun `classes compiled by 1_9_22 carry metadata version 1_9_0`() {
        assertEquals(listOf(1, 9, 0), metadataOf(MetadataInfo::class.java)!!.version)
    }

    @Test
    fun `metadata says what kind of class it is`() {
        assertEquals("clase", kindName(metadataOf(MetadataInfo::class.java)!!.kind))
        assertEquals("archivo", kindName(metadataOf(facade)!!.kind))
        assertNull(metadataOf(String::class.java))                    // Java: sin @Metadata
    }

    @Test
    fun `the stdlib on the classpath has its own metadata version`() {
        val stdlib = metadataOf(KotlinVersion::class.java)!!.version
        assertEquals(listOf(1, 9, 0), stdlib)
    }

    @Test
    fun `each Kotlin module ships a kotlin_module file`() {
        val modules = kotlinModules()
        assertTrue(modules.any { it.contains("kotlin-stdlib") }, modules.toString())
        assertTrue(modules.any { it.contains("legacy-kotlin19") }, modules.toString())
    }

    @Test
    fun `a default parameter becomes one method plus a synthetic default method`() {
        val sigs = facadeSignatures()
        assertTrue("quote(String,String)" in sigs, sigs.toString())
        assertTrue("quote\$default(String,String,int,Object)" in sigs, sigs.toString())
        assertTrue("quote(String)" !in sigs)                          // un binario que llame quote(String) no lo encuentra
        assertEquals("ACME en USD", quote("ACME"))
    }

    @Test
    fun `JvmOverloads generates one real overload per default`() {
        val sigs = facadeSignatures()
        assertTrue(listOf("quoteFor(String)", "quoteFor(String,String)", "quoteFor(String,String,String)").all { it in sigs })
    }

    @Test
    fun `an inline function body is copied into the caller`() {
        assertEquals(BigDecimal("0.10"), spread(BigDecimal("7.30"), BigDecimal("7.40")))
    }
}
