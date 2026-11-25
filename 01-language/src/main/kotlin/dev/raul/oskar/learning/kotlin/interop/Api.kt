@file:JvmName("BankApi")

package dev.raul.oskar.learning.kotlin.interop

import dev.raul.oskar.learning.kotlin.basics.Money
import java.io.IOException
import java.math.BigDecimal
import java.nio.file.Files
import java.nio.file.Path

// Una API Kotlin pensada para que Java la use sin `Companion`, sin `INSTANCE` y sin pasar todos los argumentos.
// InteropJavaTest (src/test/java) la usa desde Java; InteropTest mira con javap lo que se generó.

/** Función de nivel superior: Java la ve como `BankApi.formatCents(…)` gracias a `@file:JvmName` (si no, `ApiKt`). */
fun formatCents(cents: Long): String = Money.ofCents(cents).toString()

/** `@Throws`: sin ella, `javac` no deja atrapar la `IOException` ("never thrown in body of corresponding try"). */
@Throws(IOException::class)
fun readStatement(path: Path): List<String> = Files.readAllLines(path)

/** La misma función sin `@Throws`, para comparar desde Java. */
fun readStatementUnchecked(path: Path): List<String> = Files.readAllLines(path)

/** `object`: Java lo usa como `Fees.INSTANCE.…`, salvo lo marcado con `@JvmStatic`. `const val` es un `static final`. */
object Fees {
    const val BASIS_POINTS: Long = 25

    @JvmStatic
    fun fee(amount: Money): Money = amount.times(BigDecimal(BASIS_POINTS).movePointLeft(4))

    fun feeWithoutStatic(amount: Money): Money = fee(amount)
}

/** `companion object`: sin anotaciones, Java escribe `Rates.Companion.parse(…)`; con `@JvmStatic`, `Rates.of(…)`. */
class Rates private constructor(private val table: Map<String, BigDecimal>) {
    fun rate(code: String): BigDecimal? = table[code]

    val size: Int get() = table.size

    companion object {
        @JvmField
        val EMPTY: Rates = Rates(emptyMap())

        @JvmStatic
        fun of(table: Map<String, BigDecimal>): Rates = Rates(table.toMap())

        /** `"EUR=0.92,GBP=0.79"` */
        fun parse(text: String): Rates = Rates(
            text.split(",").filter { it.isNotBlank() }.associate { pair ->
                val (code, rate) = pair.split("=")
                code.trim() to BigDecimal(rate.trim())
            },
        )
    }
}

/**
 * Parámetros por defecto + `@JvmOverloads`: el compilador genera los constructores de 3, 4 y 5 argumentos, quitando
 * desde el final. `@JvmField` deja `from` y `to` como campos públicos, sin getter.
 */
class TransferOrder @JvmOverloads constructor(
    @JvmField val from: String,
    @JvmField val to: String,
    val amount: Money,
    val memo: String = "",
    val instant: Boolean = false,
)

/** Un método con cuerpo en una interfaz es un método `default` de Java desde 2.2 (antes quedaba en `DefaultImpls`). */
interface FeePolicy {
    fun name(): String

    fun fee(amount: Money): Money = Fees.fee(amount)
}

/** `@JvmRecord` [1.5]: un `record` de Java de verdad (`pair()` y `rate()` como accesores). Pide `jvmTarget` 16+. */
@JvmRecord
data class FxQuote(val pair: String, val rate: BigDecimal)

/**
 * Las colecciones de solo lectura no existen para Java: `all` es un `java.util.List` y un `add` desde Java cambia el
 * registro. `snapshot` devuelve una copia y protege el estado.
 */
class AccountRegistry {
    private val ids = mutableListOf<String>()

    val all: List<String> get() = ids

    val snapshot: List<String> get() = ids.toList()

    fun open(id: String) {
        require(id !in ids) { "la cuenta ya existe: $id" }
        ids += id
    }
}
