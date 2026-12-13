package dev.raul.oskar.learning.kotlin.compilerplugins

/**
 * Con `@Proxied` y el plugin all-open, la clase **y sus miembros** dejan de ser `final`: un framework puede crear una
 * subclase-proxy (CGLIB, ByteBuddy) que intercepte `fee` para abrir una transacción, cachear o medir. Es exactamente lo
 * que hace kotlin-spring con `@Component`, `@Transactional`, `@Async` o `@Cacheable`.
 */
@Proxied
class TransferService {
    val name: String = "transfers"

    fun fee(amountCents: Long): Long = maxOf(amountCents / 400, 100)
}

/** La misma clase sin la anotación: `final`, como todo en Kotlin. Un proxy por subclase no puede existir. */
class ReportService {
    fun title(): String = "Conciliación diaria"
}
