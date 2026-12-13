package dev.raul.oskar.learning.kotlin.kotest

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * La trampa del aislamiento. Kotest 6.2.7 crea **una sola instancia** de la especificación para todas sus pruebas
 * (`IsolationMode.SingleInstance`, medido): la lista de la clase se comparte. Las pruebas corren en orden de
 * declaración, así que la segunda ve lo que agregó la primera.
 */
class SharedStateSpec : FunSpec({
    val seen = mutableListOf<String>()
    test("primera") { seen += "a"; seen shouldContainExactly listOf("a") }
    test("segunda: ve lo de la primera") { seen += "b"; seen shouldContainExactly listOf("a", "b") }
})

/** Con `InstancePerRoot` cada prueba de primer nivel tiene su instancia, como un método `@Test` de JUnit. */
class IsolatedSpec : FunSpec({
    isolationMode = IsolationMode.InstancePerRoot
    val seen = mutableListOf<String>()
    test("primera") { seen += "a"; seen shouldContainExactly listOf("a") }
    test("segunda: empieza vacía") { seen += "b"; seen shouldContainExactly listOf("b") }
})

/** Y kotlin.test (JUnit 5) en el mismo módulo y la misma tarea `test`: una instancia por método. */
class JUnitAlongsideTest {
    private val seen = mutableListOf<String>()

    @Test
    fun `each method gets a fresh instance (a)`() { seen += "a"; assertEquals(listOf("a"), seen) }

    @Test
    fun `each method gets a fresh instance (b)`() { seen += "b"; assertEquals(listOf("b"), seen) }
}
