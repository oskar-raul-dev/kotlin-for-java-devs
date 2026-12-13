package dev.raul.oskar.learning.kotlin.prreview

import kotlinx.coroutines.delay
import java.math.BigDecimal

// PR 01 resuelto (pr01-runcatching-poller.diff): el código tal como llegó, los comentarios de revisión y la corrección.

/** El proveedor de tasas. Falla con [FxUnavailable] cuando no responde. */
fun interface FxClient {
    suspend fun rate(currency: String): BigDecimal
}

class FxUnavailable(message: String) : RuntimeException(message)

/** Lo que tienen en común el código del PR y la corrección, para correr la misma prueba sobre los dos. */
interface Poller {
    suspend fun poll(currency: String, times: Int, onRate: (BigDecimal) -> Unit)
    suspend fun latestOrNull(currency: String): BigDecimal?
}

/**
 * **Antes** (el PR tal cual): `runCatching` atrapa `Throwable`, y en una corrutina eso incluye la
 * `CancellationException` con la que `delay` avisa que el job se canceló. El bucle sigue como si nada: cada `delay`
 * vuelve a lanzar al instante, `runCatching` lo traga y se llama al proveedor `times` veces sin esperar.
 */
class RatePollerAsSubmitted(private val client: FxClient, private val intervalMillis: Long) : Poller {
    override suspend fun poll(currency: String, times: Int, onRate: (BigDecimal) -> Unit) {
        repeat(times) {
            val rate = runCatching {
                val r = client.rate(currency)
                delay(intervalMillis)
                r
            }.getOrNull()
            if (rate != null) onRate(rate)
        }
    }

    override suspend fun latestOrNull(currency: String): BigDecimal? = runCatching { client.rate(currency) }.getOrNull()
}

/**
 * **Después:** se atrapa solo lo que se sabe manejar ([FxUnavailable]) y el `delay` queda fuera del `try`: una
 * cancelación sube y termina el bucle. Si de verdad hace falta atrapar todo, la regla es relanzar
 * `CancellationException` (ver `runCatchingCancellable`).
 */
class RatePoller(private val client: FxClient, private val intervalMillis: Long) : Poller {
    override suspend fun poll(currency: String, times: Int, onRate: (BigDecimal) -> Unit) {
        repeat(times) {
            try {
                onRate(client.rate(currency))
            } catch (e: FxUnavailable) {
                // el proveedor falló esta vez: se sigue con la próxima
            }
            delay(intervalMillis)
        }
    }

    override suspend fun latestOrNull(currency: String): BigDecimal? = runCatchingCancellable { client.rate(currency) }.getOrNull()
}

/** Como `runCatching`, pero deja pasar la cancelación: la forma segura de "atrapar todo" en código `suspend`. */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: kotlin.coroutines.cancellation.CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

/** Los comentarios que se dejaron en el PR 01, anclados a su código. */
val pr01Review = listOf(
    ReviewComment(
        anchor = "val rate = runCatching {",
        severity = Severity.BLOCKER,
        risk = "runCatching atrapa Throwable, incluida la CancellationException: si se cancela el scope, el bucle sigue " +
            "y llama al proveedor sin pausa hasta agotar `times` (la prueba lo cuenta).",
        request = "Atrapar solo FxUnavailable (o relanzar CancellationException) y sacar el delay del bloque protegido.",
    ),
    ReviewComment(
        anchor = "delay(intervalMillis)",
        severity = Severity.MAJOR,
        risk = "El delay dentro del bloque protegido hace que la pausa se salte cuando falla el proveedor: con un " +
            "proveedor caído, el bucle lo martilla sin esperar.",
        request = "Mover el delay afuera: se espera siempre, haya fallado o no la llamada.",
    ),
    ReviewComment(
        anchor = "runCatching { client.rate(currency) }.getOrNull()",
        severity = Severity.MAJOR,
        risk = "Mismo problema en latestOrNull: un llamador cancelado recibe null y sigue trabajando.",
        request = "Usar un runCatching que relance la cancelación (runCatchingCancellable) o capturar la excepción concreta.",
    ),
    ReviewComment(
        anchor = "class RatePoller(",
        severity = Severity.MINOR,
        risk = "Sin prueba de cancelación: las pruebas felices pasan con el error adentro.",
        request = "Agregar una prueba que cancele el job a mitad del sondeo y verifique que se detiene.",
    ),
)
