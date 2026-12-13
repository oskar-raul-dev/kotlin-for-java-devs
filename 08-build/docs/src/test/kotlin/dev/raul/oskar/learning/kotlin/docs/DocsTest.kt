package dev.raul.oskar.learning.kotlin.docs

import dev.raul.oskar.learning.kotlin.docs.samples.FeedSamples
import dev.raul.oskar.learning.kotlin.docs.samples.LedgerSamples
import dev.raul.oskar.learning.kotlin.docs.samples.MoneySamples
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Los ejemplos de la documentación corren como pruebas, y el sitio que generó Dokka se revisa. */
class DocsTest {
    private val html = File(System.getProperty("dokka.html"))

    private fun page(name: String): String = html.walkTopDown().first { it.name == name }.readText()

    @Test
    fun `every sample runs`() {
        assertEquals(Money.of("10.50"), MoneySamples.create())
        assertEquals(Money.ofCents(1075), MoneySamples.add())
        assertEquals(1L, LedgerSamples.transfer())
        assertEquals("141.30", FeedSamples.dailyCandles().high.toPlainString())
    }

    @Test
    fun `adding two currencies throws what the KDoc says`() {
        assertFailsWith<IllegalArgumentException> { Money.of("1.00", "USD") + Money.of("1.00", "EUR") }
    }

    @Test
    fun `the site has the sample code inside the function page`() {
        val plus = page("plus.html")
        assertContains(plus, "Money.of(&quot;10.50&quot;) + Money.of(&quot;0.25&quot;)")
    }

    @Test
    fun `internal declarations are not documented`() {
        assertTrue(html.walkTopDown().none { it.name == "normalize.html" })
        assertFalse("normalize" in page("index.html"))
    }

    @Test
    fun `an html tag in KDoc reaches the site unescaped`() {
        // Medido con Dokka 2.3.1: no se escapa (no sale "&lt;p&gt;"); queda como etiqueta y parte el párrafo.
        val money = html.resolve("docs/dev.raul.oskar.learning.kotlin.docs/-money/index.html").readText()
        assertContains(money, "<p> sin escaparlo")
        assertFalse("&lt;p&gt;" in money)
    }

    @Test
    fun `Module md documents the module and the package`() {
        assertContains(page("index.html"), "montos exactos")
    }
}
