@file:JvmName("QuotesApi")

package dev.raul.oskar.learning.kotlin.compat

import java.math.BigDecimal

/**
 * La API pública de una librería chica de cotizaciones, para ver qué rompe la **compatibilidad binaria** (la de los
 * `.class` ya compilados contra ella) aunque el código fuente de quien la usa siga compilando.
 *
 * Un parámetro con valor por defecto no existe en el bytecode: el compilador genera `quote(String, String)` y un
 * método sintético `quote$default(String, String, int, Object)` que rellena lo que falta. Agregar un parámetro con
 * defecto en la versión 2 compila igual en las fuentes de quien llama, pero sus `.class` viejos llaman a una firma que
 * ya no existe → `NoSuchMethodError` en ejecución.
 */
fun quote(ticker: String, currency: String = "USD"): String = "$ticker en $currency"

/** Con `@JvmOverloads` hay una sobrecarga real por cada defecto: Java (y los binarios viejos) las encuentran. */
@JvmOverloads
fun quoteFor(ticker: String, currency: String = "USD", venue: String = "XNOR"): String = "$ticker en $currency ($venue)"

/** Una función `inline` pública copia su cuerpo en quien la llama: cambiar el cuerpo no cambia los binarios viejos. */
@Suppress("NOTHING_TO_INLINE")
inline fun spread(bid: BigDecimal, ask: BigDecimal): BigDecimal = ask - bid

/** Los métodos de la fachada `QuotesApi` con su firma de JVM, como los ve un binario que la usa. */
fun facadeSignatures(): List<String> =
    Class.forName("dev.raul.oskar.learning.kotlin.compat.QuotesApi").declaredMethods
        .filter { java.lang.reflect.Modifier.isPublic(it.modifiers) || it.isSynthetic }
        .map { m -> "${m.name}(${m.parameterTypes.joinToString(",") { it.simpleName }})" }
        .sorted()
