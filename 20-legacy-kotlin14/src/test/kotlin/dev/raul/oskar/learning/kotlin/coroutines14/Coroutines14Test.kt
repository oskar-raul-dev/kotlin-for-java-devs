package dev.raul.oskar.learning.kotlin.coroutines14

import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.usd
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runBlockingTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * La misma batería contra las dos implementaciones (la de 2020 y su migración), más la diferencia documentada. En
 * 1.4.3 la herramienta de tiempo virtual era `runBlockingTest` (hoy `runTest`, desde la 1.6).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class Coroutines14Test {

    private val thresholds = mapOf("ACME" to usd("100.00"))
    private fun boards(): List<PriceBoard> = listOf(LegacyPriceBoard(thresholds), ModernPriceBoard(thresholds))
    private fun acme(price: String, at: Long = 0) = Tick("ACME", at, usd(price))

    @Test
    fun `both boards keep the last price per ticker`() = runBlockingTest {
        for (board in boards()) {
            board.publish(acme("99.00"))
            board.publish(Tick("NUBE", 0, usd("7.35")))
            board.publish(acme("101.00"))
            assertEquals(mapOf("ACME" to usd("101.00"), "NUBE" to usd("7.35")), board.snapshot, board.toString())
            board.close()
        }
    }

    @Test
    fun `both boards raise the same alerts when a threshold is crossed`() = runBlockingTest {
        for (board in boards()) {
            val seen = mutableListOf<Alert>()
            val job = launch { board.alerts.take(2).toList(seen) }
            listOf("99.00", "101.00", "102.00", "98.00").forEach { board.publish(acme(it)) }
            job.join()
            assertEquals(listOf(Alert("ACME", usd("101.00"), true), Alert("ACME", usd("98.00"), false)), seen)
            board.close()
        }
    }

    @Test
    fun `alerts emitted without subscribers are lost in both`() = runBlockingTest {
        for (board in boards()) {
            board.publish(acme("99.00"))
            board.publish(acme("101.00"))                     // cruce sin nadie escuchando
            val seen = mutableListOf<Alert>()
            val job = launch { board.alerts.take(1).toList(seen) }
            board.publish(acme("98.00"))
            job.join()
            assertEquals(listOf(Alert("ACME", usd("98.00"), false)), seen, board::class.simpleName)
            board.close()
        }
    }

    @Test
    fun `the documented difference - StateFlow drops an equal value, the conflated channel does not`() =
        runBlockingTest {
            val counts = boards().map { board ->
                val seen = mutableListOf<Map<String, java.math.BigDecimal>>()
                val job = launch { board.prices.toList(seen) }
                board.publish(acme("99.00"))
                board.publish(acme("99.00"))                  // mismo mapa: igual por equals
                job.cancel()
                board.close()
                board::class.simpleName to seen.size
            }
            // inicial vacío + dos publicaciones en el canal; inicial + una en el StateFlow
            assertEquals(listOf("LegacyPriceBoard" to 3, "ModernPriceBoard" to 2), counts)
        }

    @Test
    fun `a subscription from openSubscription stays open until it is cancelled`() = runBlockingTest {
        val board = LegacyPriceBoard(thresholds)
        val subscription = board.openPriceSubscription()
        assertEquals(emptyMap(), subscription.receive())
        board.publish(acme("99.00"))
        assertEquals(mapOf("ACME" to usd("99.00")), subscription.receive())
        assertTrue(!subscription.isClosedForReceive)        // nadie la cerró: sigue viva (y retiene memoria)
        subscription.cancel()
        assertTrue(subscription.isClosedForReceive)
        board.close()
    }
}
