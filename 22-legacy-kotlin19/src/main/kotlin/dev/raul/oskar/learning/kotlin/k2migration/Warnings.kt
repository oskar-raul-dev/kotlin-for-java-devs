package dev.raul.oskar.learning.kotlin.k2migration

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * Los tres avisos nuevos que dio la migración a 2.4.21 en el paso A7 (ver `docs/k2-notes.md`), reproducidos en código
 * de este track y **medidos** con `scripts/migration-hops.sh` sobre este archivo:
 *
 * | `kotlinc` | `!!` innecesario | `java.lang.Long` | `==` entre arreglos |
 * |---|---|---|---|
 * | 1.9.22 (K1) | aviso (mismo módulo) | — | — |
 * | 2.0.21, 2.1.21, 2.2.21 | — | — | — |
 * | 2.3.21, 2.4.21 | aviso | aviso | aviso |
 *
 * O sea: no son "avisos de K2" desde 2.0, sino diagnósticos que llegaron en 2.3. En ejecución hacen lo mismo con
 * todos: son avisos, no cambios de comportamiento. Sin `@Suppress` a propósito: suprimirlos aquí también los taparía
 * en 2.3+, que es lo que se mide. El aviso de 1.9.22 en el build del track es esperado (ver `nextId`).
 */
data class Account(val id: Long?, val number: String)

/** Como `assertNotNull` de kotlin-test: un contrato que le dice al compilador que, si vuelve, [value] no es nulo. */
@OptIn(ExperimentalContracts::class)
fun <T : Any> checkPresent(value: T?): T {
    contract { returns() implies (value != null) }
    return value ?: throw IllegalStateException("se esperaba un valor")
}

/**
 * 1. Después de `checkPresent(account.id)` el compilador puede hacer smart cast de `account.id` a `Long`. En el **mismo
 * módulo**, K1 1.9.22 ya lo hace y avisa que el `!!` sobra. Entre módulos (el caso de A7: la `data class` en `src/main`,
 * el `!!` en `src/test`), K1 no puede ("public API property declared in different module") y el `!!` hace falta; 2.3+
 * sí lo hace y avisa (prueba `across modules K1 does not smart cast …`).
 */
fun nextId(account: Account): Long {
    checkPresent(account.id)
    return account.id!! + 1
}

/**
 * 2. Nombrar el tipo en caja de Java. En K2: "This class is not recommended for use in Kotlin. Use 'kotlin.Long'
 * instead". El arreglo, `Long::class.javaObjectType` (`Long::class.java` es el primitivo `long`).
 */
fun boxedLongClass(): Class<*> = java.lang.Long::class.java

fun boxedLongClassK2Style(): Class<*> = Long::class.javaObjectType

/** 3. `==` entre arreglos compara referencias. En K2: "'==' on arrays compares only references". */
fun sameDigits(a: IntArray, b: IntArray): Boolean = a == b

fun sameDigitsByContent(a: IntArray, b: IntArray): Boolean = a.contentEquals(b)
