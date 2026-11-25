package dev.raul.oskar.learning.kotlin.kotlin2

import dev.raul.oskar.learning.kotlin.json.Quote

/** El registro que piden los parámetros de contexto de [QuoteBook.add]. */
class EventLog {
    val lines: List<String>
        field = mutableListOf()

    fun record(line: String) {
        lines.add(line)
    }
}

/**
 * Las dos novedades de lenguaje de 2.4 juntas (vistas a fondo en `delegation` y `dsl`): un campo de respaldo
 * explícito (`quotes` es `MutableList` adentro y `List` afuera) y un parámetro de contexto (`add` necesita un
 * `EventLog` a mano). Las dos pedían `-X…` hasta 2.3.
 */
class QuoteBook {
    val quotes: List<Quote>
        field = mutableListOf()

    context(log: EventLog)
    fun add(quote: Quote) {
        require(quote.bid <= quote.ask) { "cotización cruzada: ${quote.bid} > ${quote.ask}" }
        quotes.add(quote)
        log.record("${quote.ticker} ${quote.bid}/${quote.ask}")
    }

    fun bestBid(ticker: String): Quote? = quotes.filter { it.ticker == ticker }.maxByOrNull { it.bid }
}
