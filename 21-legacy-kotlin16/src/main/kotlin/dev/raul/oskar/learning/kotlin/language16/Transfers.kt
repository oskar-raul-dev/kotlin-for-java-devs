package dev.raul.oskar.learning.kotlin.language16

import dev.raul.oskar.learning.kotlin.cases.Money
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * El dominio de transferencias del Banco como se escribía en Kotlin 1.6.21 (el de Spring Boot 2.7). A diferencia de
 * 1.4, ya tiene casi todo lo "moderno" de 1.5 y 1.6: `sealed interface`, `value class`, `Result` como retorno,
 * `lowercase()`, `buildList`, `Duration`, `readln()`. Lo que falta es de 1.7 en adelante, y cada comentario lo dice.
 */

/** `@JvmInline value class` ya es estable `[1.5]`: el `inline class` de 1.4 queda atrás. */
@JvmInline
value class AccountId(val value: String) {
    init {
        require(PATTERN.matches(value)) { "cuenta inválida: $value" }
    }

    companion object {
        private val PATTERN = Regex("""ACC-\d{8}-\d{2}""")
    }
}

data class Transfer(val from: AccountId, val to: AccountId, val amount: Money, val key: String)

/** `sealed interface` `[1.5]`. Hoy los casos sin estado serían `data object` `[1.9]`; en 1.6, `object` sin `toString`. */
sealed interface TransferError {
    data class InsufficientFunds(val available: Money) : TransferError
    data class LimitExceeded(val limit: Money) : TransferError
    object SameAccount : TransferError
    object Duplicate : TransferError
}

class TransferException(val error: TransferError) : RuntimeException(error.toString())

/** `Result<T>` como tipo de retorno ya compila `[1.5]` (en 1.4 era error). */
fun validate(transfer: Transfer, balance: Money, limit: Money): Result<Transfer> = when {
    transfer.from == transfer.to -> Result.failure(TransferException(TransferError.SameAccount))
    transfer.amount > limit -> Result.failure(TransferException(TransferError.LimitExceeded(limit)))
    transfer.amount > balance -> Result.failure(TransferException(TransferError.InsufficientFunds(balance)))
    else -> Result.success(transfer)
}

/**
 * Un `when` como **sentencia** sobre un `sealed` al que le falta una rama: en 1.6 compila con el aviso "Non
 * exhaustive 'when' statements on sealed class/interface will be prohibited in 1.7" (medido), y el código de la época
 * lo silenciaba. El caso `Duplicate` no hace nada, sin error. Desde 1.7 no compila.
 */
fun auditLine(error: TransferError, out: MutableList<String>) {
    @Suppress("NON_EXHAUSTIVE_WHEN_STATEMENT")
    when (error) {
        is TransferError.InsufficientFunds -> out += "fondos: ${error.available}"
        is TransferError.LimitExceeded -> out += "límite: ${error.limit}"
        TransferError.SameAccount -> out += "misma cuenta"
    }
}

/** Hoy: `min()` no nulo `[1.7]`. En 1.6, `min()` estaba **oculto** (deprecado en 1.4): se usaba `minOrNull()`. */
fun lowestBalance(balances: Map<AccountId, Money>): Money? = balances.values.minOrNull()

/** `buildList` ya es estable `[1.6]`, sin opt-in. */
fun statementLines(transfers: List<Transfer>): List<String> = buildList {
    add("FROM;TO;AMOUNT")
    transfers.forEach { add("${it.from.value};${it.to.value};${it.amount}") }
}

/** `kotlin.time.Duration` y `5.minutes` ya son estables `[1.6]`: ventana de idempotencia. */
val IDEMPOTENCY_WINDOW: Duration = 5.minutes

/** Hoy: `0..<n` `[1.9]`. En 1.6, `until`. */
fun batches(transfers: List<Transfer>, size: Int): List<List<Transfer>> =
    (0 until transfers.size step size).map { transfers.subList(it, minOf(it + size, transfers.size)) }

/** Hoy: `entries` `[1.9]`. En 1.6, `values()`. */
enum class Channel { BRANCH, ONLINE, API }

fun channelOf(text: String): Channel? = Channel.values().firstOrNull { it.name == text.uppercase() }
