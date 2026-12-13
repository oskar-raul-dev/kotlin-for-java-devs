package dev.raul.oskar.learning.kotlin.kotlin25

import kotlin.text.unicode.CodePoint
import kotlin.text.unicode.asCodePointSequence

// Lo EXPERIMENTAL de 2.5.0: compila solo con las opciones de build.gradle.kts (-Xcompanion-blocks-and-extensions,
// -Xfull-value-classes y los opt-in de la stdlib). Puede cambiar o desaparecer en la próxima versión.

/** Un monto en centavos con un bloque `companion { }`: miembros "del tipo" sin declarar un `companion object`. */
data class Money(val cents: Long) {
    companion {
        /** En la JVM sale como miembro estático de `Money`, sin `@JvmStatic`. */
        val Zero: Money get() = Money(0)

        fun ofUnits(units: Long): Money = Money(units * 100)
    }
}

/** Extensión de `companion` de nivel superior: se usa como `Money.OneCent` aunque `Money` no la declare. */
companion val Money.OneCent: Money get() = Money(1)

/**
 * Clase `value` **completa** (varias propiedades): igualdad por valor, sin identidad. Genera `equals`, `hashCode` y
 * `toString` como una `data class`, pero no `copy()` ni `componentN()` (se desestructura por nombre).
 */
value class Quote(val bid: Long, val ask: Long) {
    val spread: Long get() = ask - bid
}

/** Un resultado de búsqueda con un objeto `value` (sin propiedades y sin identidad) como "no encontrado". */
sealed interface Lookup
value class Found(val accountId: String) : Lookup
value object Unknown : Lookup

fun lookup(ids: Set<String>, id: String): Lookup = if (id in ids) Found(id) else Unknown

/** `onTrue`/`onFalse`: actuar según un `Boolean` sin perderlo; `ifOrNull`: un valor si es verdadero, si no `null`. */
fun watch(watchlist: MutableSet<String>, ticker: String, log: MutableList<String>): Boolean =
    watchlist.add(ticker).onTrue { log += "agregado $ticker" }.onFalse { log += "ya estaba $ticker" }

fun marketBanner(open: Boolean): String? = ifOrNull(open) { "Mercado abierto" }

/**
 * `CodePoint` (en `kotlin.text.unicode`, multiplataforma): recorrer puntos de código y no `Char` (unidades UTF-16).
 * Un emoji como 💸 es **un** punto de código y **dos** `Char` (un par sustituto). Antes, en la JVM, era
 * `String.codePoints()` de Java; esto funciona igual en JS, Wasm y Native.
 */
fun codePoints(text: String): List<CodePoint> = text.asCodePointSequence().toList()

/** Cuántos `Char` ocupa un punto de código: 1 en el plano básico, 2 si es suplementario. */
fun utf16Size(codePoint: Int): Int = CodePoint(codePoint).size
