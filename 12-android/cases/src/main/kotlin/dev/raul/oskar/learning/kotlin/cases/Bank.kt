package dev.raul.oskar.learning.kotlin.cases

import kotlinx.coroutines.delay
import java.io.IOException

// El Banco (docs/Casos.md, caso A), lo que ve la app del cliente: su cuenta, sus movimientos y las transferencias.

data class Account(val id: String, val owner: String, val balance: Money)

/** Una línea del extracto de la cuenta: DEBIT suma y CREDIT resta (convención de la cuenta del cliente). */
data class Movement(val entryId: Long, val description: String, val direction: Char, val amount: Money)

data class TransferRequest(val from: String, val to: String, val amount: Money, val idempotencyKey: String)

/** El rechazo de una regla del Banco, con el campo del formulario al que corresponde. */
data class RuleViolation(val field: String, val message: String)

/** Las reglas de una transferencia (las de `01 · exceptions`): todas se revisan, no solo la primera. */
object TransferRules {
    private val accountId = Regex("ACC-\\d{8}-\\d{2}")
    val limit: Money = Money.of("10000.00")

    fun validate(from: String, to: String, amountText: String, balance: Money): List<RuleViolation> = buildList {
        if (!accountId.matches(to)) add(RuleViolation("to", "cuenta de destino inválida"))
        if (to == from) add(RuleViolation("to", "no se puede transferir a la misma cuenta"))
        val amount = amountText.toBigDecimalOrNull()
        when {
            amount == null -> add(RuleViolation("amount", "monto inválido"))
            amount.scale() > 2 -> add(RuleViolation("amount", "a lo más dos decimales"))
            amount.signum() <= 0 -> add(RuleViolation("amount", "el monto debe ser positivo"))
            Money.of(amountText, balance.currency) > limit -> add(RuleViolation("amount", "supera el límite de $limit"))
            Money.of(amountText, balance.currency) > balance -> add(RuleViolation("amount", "saldo insuficiente"))
        }
    }
}

/** El servidor del Banco visto desde la app. Las pruebas usan [FakeBankApi]. */
interface BankApi {
    suspend fun account(id: String): Account
    suspend fun movements(accountId: String): List<Movement>
    suspend fun transfer(request: TransferRequest): Long
}

/**
 * Un servidor falso en memoria: idempotente por clave (repetir una transferencia no la duplica), con latencia y con un
 * interruptor de red (`online = false` hace que todo lance [IOException], como sin conexión).
 */
class FakeBankApi(
    accounts: List<Account> = listOf(
        Account("ACC-00001234-82", "Ana", Money.of("1000.00")),
        Account("ACC-00005678-39", "Bea", Money.of("250.00")),
    ),
    private val latencyMillis: Long = 0,
) : BankApi {
    var online = true
    private val balances = accounts.associateBy { it.id }.toMutableMap()
    private val history = mutableMapOf<String, MutableList<Movement>>()
    private val done = mutableMapOf<String, Long>()
    private var nextEntry = 1L

    /** Cuántas transferencias distintas aplicó de verdad (para probar que una pendiente se envía una sola vez). */
    val applied: Int get() = done.size

    override suspend fun account(id: String): Account = call { balances[id] ?: throw NoSuchElementException(id) }

    override suspend fun movements(accountId: String): List<Movement> = call { history[accountId].orEmpty().toList() }

    override suspend fun transfer(request: TransferRequest): Long = call {
        done[request.idempotencyKey]?.let { return@call it }
        val source = balances.getValue(request.from)
        val target = balances[request.to] ?: throw NoSuchElementException(request.to)
        require(source.balance >= request.amount) { "saldo insuficiente" }
        val entry = nextEntry++
        balances[source.id] = source.copy(balance = source.balance - request.amount)
        balances[target.id] = target.copy(balance = target.balance + request.amount)
        history.getOrPut(source.id) { mutableListOf() } += Movement(entry, "Transferencia a ${target.id}", 'C', request.amount)
        history.getOrPut(target.id) { mutableListOf() } += Movement(entry, "Transferencia de ${source.id}", 'D', request.amount)
        done[request.idempotencyKey] = entry
        entry
    }

    private suspend fun <T> call(block: () -> T): T {
        if (latencyMillis > 0) delay(latencyMillis)
        if (!online) throw IOException("sin red")
        return block()
    }
}
