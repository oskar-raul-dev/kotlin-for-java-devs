package dev.raul.oskar.learning.kotlin.idioms

// Las funciones de extensión se resuelven por el tipo DECLARADO (estático), no por el real: no son polimórficas.

open class BankAccount(val id: String) {
    /** Un miembro gana siempre a una extensión con la misma firma. */
    open fun describe(): String = "cuenta $id"
}

class SavingsAccount(id: String) : BankAccount(id) {
    override fun describe(): String = "ahorro $id"
}

fun BankAccount.kind(): String = "cuenta"
fun SavingsAccount.kind(): String = "ahorro"

/** Nunca se llama: `describe()` es miembro (el compilador avisa "extension is shadowed by a member"). */
@Suppress("EXTENSION_SHADOWED_BY_MEMBER")
fun BankAccount.describe(): String = "extensión"
