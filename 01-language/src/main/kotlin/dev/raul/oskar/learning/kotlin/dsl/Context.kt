package dev.raul.oskar.learning.kotlin.dsl

/**
 * Parámetros de contexto [2.4]: `context(tx: Transaction, log: AuditLog) fun post(...)` pide que haya una transacción
 * y un registro en el contexto del llamador, sin pasarlos en cada llamada. Es lo que en Java se resuelve con un
 * `ThreadLocal` o pasando el objeto a mano. Los *context receivers* sin nombre de 1.6–2.3 (`context(Transaction)`)
 * ya no compilan en 2.4 ("context parameters must be named", medido).
 */
class Transaction(val id: String) {
    val posted: List<JournalEntry>
        field = mutableListOf()

    var committed: Boolean = false
        private set

    fun add(entry: JournalEntry) {
        check(!committed) { "la transacción $id ya se confirmó" }
        posted.add(entry)
    }

    fun commit() {
        committed = true
    }
}

class AuditLog {
    val lines: List<String>
        field = mutableListOf()

    fun info(message: String) {
        lines.add(message)
    }
}

/** Sin una `Transaction` y un `AuditLog` en el contexto, la llamada no compila ("no context argument", medido). */
context(tx: Transaction, log: AuditLog)
fun post(entry: JournalEntry) {
    tx.add(entry)
    log.info("${tx.id}: ${entry.memo} por ${entry.total}")
}

/**
 * Un tipo función con contexto (`context(Transaction, AuditLog) () -> T`): dentro del bloque los dos están
 * disponibles, como el receptor de una lambda con receptor, pero sin volverse `this`.
 */
fun <T> inTransaction(id: String, log: AuditLog, block: context(Transaction, AuditLog) () -> T): T {
    val tx = Transaction(id)
    val result = block(tx, log)
    tx.commit()
    log.info("$id: commit de ${tx.posted.size} asientos")
    return result
}
