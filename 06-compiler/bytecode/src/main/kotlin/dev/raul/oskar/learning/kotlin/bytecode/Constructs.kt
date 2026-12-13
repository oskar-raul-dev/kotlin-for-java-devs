package dev.raul.oskar.learning.kotlin.bytecode

// Una construcción de Kotlin por declaración, para leer qué genera cada una con javap (BytecodeTest). Vocabulario del
// Banco y del Mercado; datos ficticios.

/**
 * Propiedades. `id` (val) → campo privado final + `getId()`; `balanceCents` (var) → campo + getter + setter;
 * `@JvmField currency` → campo público, sin métodos; `lateinit owner` → campo público (!) con getter que comprueba.
 */
class Account(val id: String, var balanceCents: Long) {
    @JvmField
    val currency: String = "USD"

    lateinit var owner: String

    fun isOwnerKnown(): Boolean = ::owner.isInitialized
}

/** `const val` se copia en cada uso (constante en línea); una `val` normal es un campo con getter. */
object Limits {
    const val MAX_TRANSFER_CENTS: Long = 1_000_000
    val dailyCents: Long = 5_000_000
}

/** Usa la constante: en el bytecode queda el número (`ldc2_w`), sin referencia a `Limits`. */
fun exceedsTransferLimit(cents: Long): Boolean = cents > Limits.MAX_TRANSFER_CENTS

/** Usa la `val`: en el bytecode queda la lectura de `Limits.INSTANCE` y la llamada a `getDailyCents()`. */
fun exceedsDailyLimit(cents: Long): Boolean = cents > Limits.dailyCents

/**
 * `companion object` → clase anidada `TransferId$Companion` + campo estático `Companion`. Sin `@JvmStatic`, el método
 * vive solo en `Companion` (Java escribe `TransferId.Companion.of(…)`); con `@JvmStatic` hay además un estático.
 */
class TransferId private constructor(val value: String) {
    companion object {
        fun of(value: String): TransferId = TransferId(value)

        @JvmStatic
        fun parse(text: String): TransferId = TransferId(text.trim().uppercase())
    }
}

/** Parámetros por defecto → `fee` con todos los parámetros + `fee$default(…, int mask, Object)` sintético. */
fun fee(amountCents: Long, rateBps: Int = 25, minimumCents: Long = 100): Long =
    maxOf(amountCents * rateBps / 10_000, minimumCents)

/** `@JvmOverloads` → además, una sobrecarga real por cada parámetro con valor por defecto (para Java). */
@JvmOverloads
fun feeForJava(amountCents: Long, rateBps: Int = 25, minimumCents: Long = 100): Long = fee(amountCents, rateBps, minimumCents)

/** `data class` → `equals`, `hashCode`, `toString`, `componentN`, `copy` y `copy$default`. */
data class Candle(val symbol: String, val open: Long, val close: Long)

/** `@JvmRecord` → un `record` de Java de verdad (extiende `java.lang.Record`), con accesores `symbol()`. */
@JvmRecord
data class TickRecord(val symbol: String, val priceCents: Long)

/**
 * `value class` → en las firmas aparece el `long` de adentro, y las funciones que la reciben llevan el nombre alterado
 * (`deposit-…`) para que no choquen con una sobrecarga que reciba `long`. Se boxea cuando se usa como nullable,
 * genérica o `Any`.
 */
@JvmInline
value class Money(val cents: Long) {
    operator fun plus(other: Money): Money = Money(cents + other.cents)
}

fun deposit(balance: Money, amount: Money): Money = balance + amount

/** `Money?` no puede ser un `long`: aquí viaja la caja (`Money`), como `Long?` viaja como `java.lang.Long`. */
fun centsOrZero(amount: Money?): Long = amount?.cents ?: 0

/** En una colección también va en su caja. */
fun total(amounts: List<Money>): Money = amounts.fold(Money(0)) { acc, m -> acc + m }

/** `when` sobre `String` → `hashCode()` + `equals`, como el `switch` de `javac`. */
fun currencyName(code: String): String = when (code) {
    "USD" -> "Dólar"
    "EUR" -> "Euro"
    "CLP" -> "Peso chileno"
    else -> "Desconocida"
}

/** Una lambda → `invokedynamic` (LambdaMetafactory) desde Kotlin 2.0; antes, una clase por lambda. */
val withFee: (Long) -> Long = { cents -> cents + fee(cents) }

fun applyToAll(prices: List<Long>, f: (Long) -> Long): List<Long> = prices.map(f)

/** Parámetro público no nullable → `Intrinsics.checkNotNullParameter(id, "id")` al entrar al método. */
fun normalizeAccountId(id: String): String = id.trim().uppercase()

/** Lo mismo `private`: Kotlin no comprueba (solo Kotlin puede llamarla, y Kotlin ya comprobó al compilar). */
private fun normalizeQuietly(id: String): String = id.trim().uppercase()

fun normalizeTwice(id: String): String = normalizeQuietly(normalizeQuietly(id))

/** Un `object` se inicializa al cargar su clase; si su init lanza, la clase queda inutilizable para siempre. */
object BrokenRates {
    val usdToEur: Double = loadRate("USD/EUR")
}

private fun loadRate(pair: String): Double = throw IllegalStateException("no hay tasa para $pair")

/** `inline` copia el cuerpo (y la lambda) en cada llamador; la versión normal es una llamada. */
inline fun <T> audited(label: String, block: () -> T): T {
    val start = System.nanoTime()
    val result = block()
    val elapsed = System.nanoTime() - start
    if (elapsed > 1_000_000_000) println("$label tardó $elapsed ns")
    return result
}

fun <T> auditedCall(label: String, block: () -> T): T {
    val start = System.nanoTime()
    val result = block()
    val elapsed = System.nanoTime() - start
    if (elapsed > 1_000_000_000) println("$label tardó $elapsed ns")
    return result
}

fun threeInlined(): Long = audited("a") { 1L } + audited("b") { 2L } + audited("c") { 3L }

fun threeCalls(): Long = auditedCall("a") { 1L } + auditedCall("b") { 2L } + auditedCall("c") { 3L }
