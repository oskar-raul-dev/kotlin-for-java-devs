package dev.raul.oskar.learning.kotlin.compilerplugins

/**
 * `require` está en la lista de power-assert del build: si falla, el mensaje dibuja el valor de cada subexpresión
 * debajo del código, sin escribir un mensaje a mano.
 */
fun debit(balanceCents: Long, amountCents: Long): Long {
    require(balanceCents - amountCents >= 0)
    return balanceCents - amountCents
}
