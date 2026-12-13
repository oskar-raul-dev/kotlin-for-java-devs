package dev.raul.oskar.learning.kotlin.livecoding

import dev.raul.oskar.learning.kotlin.cases.LedgerMovement
import dev.raul.oskar.learning.kotlin.cases.StatementLine
import java.math.BigDecimal
import java.time.LocalDate

// Problema 3 (Banco): "concilia el extracto con el ledger: empareja líneas por fecha y monto; lo que sobre de cada lado
// es una diferencia". Con montos repetidos el mismo día, cada línea empareja con **un** movimiento (multiconjunto).
//
// Lo que se pregunta antes de escribir: ¿la clave es fecha + monto exactos? ¿`10.0` y `10.00` son el mismo monto?
// (Sí: se normaliza la escala; `BigDecimal.equals` compara la escala.) ¿El orden del resultado importa?

/** El resultado con nombres: cuántas emparejaron y qué sobró de cada lado. */
data class Reconciliation(
    val matched: Int,
    val onlyInStatement: List<StatementLine>,
    val onlyInLedger: List<LedgerMovement>,
) {
    val balanced: Boolean get() = onlyInStatement.isEmpty() && onlyInLedger.isEmpty()
}

private data class Key(val day: LocalDate, val amount: BigDecimal)

private fun key(day: LocalDate, amount: BigDecimal) = Key(day, amount.stripTrailingZeros())

/**
 * O(n + m): los movimientos del ledger van a colas por clave (`getOrPut` + `ArrayDeque`) y cada línea del extracto
 * consume uno de su cola. Lo que queda en las colas no tiene pareja.
 */
fun reconcile(statement: List<StatementLine>, ledger: List<LedgerMovement>): Reconciliation {
    val pending = mutableMapOf<Key, ArrayDeque<LedgerMovement>>()
    for (m in ledger) pending.getOrPut(key(m.day, m.amount)) { ArrayDeque() }.addLast(m)
    var matched = 0
    val orphans = mutableListOf<StatementLine>()
    for (line in statement) {
        val queue = pending[key(line.day, line.amount)]
        if (queue.isNullOrEmpty()) orphans += line else { queue.removeFirst(); matched++ }
    }
    return Reconciliation(matched, orphans, pending.values.flatten().sortedWith(compareBy({ it.day }, { it.reference })))
}
