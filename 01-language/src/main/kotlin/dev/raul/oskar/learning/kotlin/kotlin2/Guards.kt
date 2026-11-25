package dev.raul.oskar.learning.kotlin.kotlin2

import dev.raul.oskar.learning.kotlin.json.Halt
import dev.raul.oskar.learning.kotlin.json.MarketEvent
import dev.raul.oskar.learning.kotlin.json.Quote
import dev.raul.oskar.learning.kotlin.json.Trade

/**
 * Guardas en `when` [2.2]: `is Trade if …` agrega una condición a la rama, con el smart cast ya hecho. Es el
 * `case Trade t when t.quantity() >= 1000 ->` de Java 21. Una rama con guarda no cuenta para la exhaustividad: por
 * eso cada tipo lleva además su rama sin guarda. En 2.0 y 2.1 pedía `-Xwhen-guards` (medido).
 */
fun describe(event: MarketEvent): String = when (event) {
    is Trade if event.quantity >= 1_000 -> "bloque: ${event.quantity} ${event.ticker}"
    is Trade -> "trade: ${event.quantity} ${event.ticker}"
    is Quote if event.bid > event.ask -> "cotización cruzada en ${event.ticker}"
    is Quote -> "cotización de ${event.ticker}"
    is Halt -> "suspensión de ${event.ticker}: ${event.reason}"
}

/**
 * Exhaustividad por flujo de datos [2.3]: después del `return` el compilador sabe que `event` no es un `Halt`, y el
 * `when` sin esa rama ni `else` compila. En 2.2 pedía la rama `is Halt` ("'when' expression must be exhaustive",
 * medido con `scripts/version-probes.sh when-dataflow-exhaustive`).
 */
fun side(event: MarketEvent): String {
    if (event is Halt) return "sin lado"
    return when (event) {
        is Trade -> "operación"
        is Quote -> "cotización"
    }
}
