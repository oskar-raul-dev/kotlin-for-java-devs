package dev.raul.oskar.learning.kotlin.springtesting

import com.ninjasquad.springmockk.MockkBean
import dev.raul.oskar.learning.kotlin.boot.BankApp
import dev.raul.oskar.learning.kotlin.boot.TransferService
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestContextManager
import kotlin.test.Test
import kotlin.test.assertNotSame
import kotlin.test.assertSame

/**
 * La caché de contextos de Spring: dos clases de prueba con **la misma** configuración comparten el contexto (se
 * arranca una vez); cambiar un bean mockeado crea otra clave y otro contexto. Con muchas combinaciones de
 * `@MockkBean`, la suite arranca un contexto por clase y tarda minutos.
 */
class ContextCacheTest {

    @SpringBootTest(classes = [BankApp::class]) class PlainA
    @SpringBootTest(classes = [BankApp::class]) class PlainB
    @SpringBootTest(classes = [BankApp::class]) class WithMock {
        @MockkBean lateinit var service: TransferService
    }

    private fun contextOf(type: Class<*>) = TestContextManager(type).testContext.applicationContext

    @Test
    fun `the same configuration reuses the cached context`() {
        assertSame(contextOf(PlainA::class.java), contextOf(PlainB::class.java))
    }

    @Test
    fun `a different mocked bean means a different context`() {
        assertNotSame(contextOf(PlainA::class.java), contextOf(WithMock::class.java))
    }
}
