package dev.raul.oskar.learning.kotlin.packaging

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Una línea del extracto del banco (`date,description,amount,reference`). */
data class StatementLine(val date: LocalDate, val description: String, val amount: BigDecimal, val reference: String)

/** Un movimiento del ledger (`id,date,description,amount`). */
data class LedgerLine(val id: String, val date: LocalDate, val description: String, val amount: BigDecimal)

/**
 * El resultado de conciliar, listo para imprimir o para serializar a JSON. `@Serializable` genera el serializador al
 * compilar: no hay reflexión, y por eso funciona igual en el binario nativo sin configuración extra.
 */
@Serializable
data class Reconciliation(
    val matched: List<Pair<String, String>>,
    val onlyInStatement: List<String>,
    val onlyInLedger: List<String>,
    val difference: String,
)

/** Separa una línea CSV respetando comillas (`"PAGO TARJETA, LIBRERÍA NORTE"` es un solo campo). */
fun splitCsv(line: String): List<String> {
    val fields = mutableListOf<String>()
    val current = StringBuilder()
    var quoted = false
    for (char in line) {
        when {
            char == '"' -> quoted = !quoted
            char == ',' && !quoted -> fields += current.toString().also { current.clear() }
            else -> current.append(char)
        }
    }
    return fields + current.toString()
}

private fun rows(csv: String): List<List<String>> =
    csv.lineSequence().drop(1).filter { it.isNotBlank() }.map(::splitCsv).toList()

fun parseStatement(csv: String): List<StatementLine> = rows(csv).map { row ->
    val (date, description, amount) = row
    StatementLine(LocalDate.parse(date), description, BigDecimal(amount), row.last())
}

fun parseLedger(csv: String): List<LedgerLine> = rows(csv).map { row ->
    val (date, description, amount) = row.drop(1)
    LedgerLine(row.first(), LocalDate.parse(date), description, BigDecimal(amount))
}

/**
 * Empareja cada línea del extracto con un movimiento del ledger del **mismo monto** y a lo sumo `toleranceDays` días de
 * distancia (el más cercano; cada movimiento se usa una vez). Lo que no empareja queda de cada lado, y `difference` es
 * la suma del extracto menos la del ledger.
 */
fun reconcile(statement: List<StatementLine>, ledger: List<LedgerLine>, toleranceDays: Long = 2): Reconciliation {
    val pending = ledger.toMutableList()
    val matched = mutableListOf<Pair<String, String>>()
    val onlyInStatement = mutableListOf<String>()
    for (line in statement) {
        val candidate = pending
            .filter { it.amount.compareTo(line.amount) == 0 }
            .map { it to abs(ChronoUnit.DAYS.between(line.date, it.date)) }
            .filter { (_, days) -> days <= toleranceDays }
            .minByOrNull { (_, days) -> days }
            ?.first
        if (candidate == null) {
            onlyInStatement += line.reference
        } else {
            pending -= candidate
            matched += line.reference to candidate.id
        }
    }
    val difference = statement.sumOf { it.amount } - ledger.sumOf { it.amount }
    return Reconciliation(matched, onlyInStatement, pending.map { it.id }, difference.toPlainString())
}

/** El reporte en texto, una línea por dato (lo que comparan las pruebas de humo de cada paquete). */
fun Reconciliation.report(): String = buildString {
    appendLine("emparejadas: ${matched.size}")
    matched.forEach { (bank, entry) -> appendLine("  $bank = $entry") }
    appendLine("solo en el extracto: $onlyInStatement")
    appendLine("solo en el ledger: $onlyInLedger")
    append("diferencia: $difference")
}
