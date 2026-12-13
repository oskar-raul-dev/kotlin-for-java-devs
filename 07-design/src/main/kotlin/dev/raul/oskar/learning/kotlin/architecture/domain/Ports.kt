package dev.raul.oskar.learning.kotlin.architecture.domain

/**
 * Puertos: interfaces que el dominio define y la infraestructura implementa (adaptadores en memoria, JDBC…). En la
 * arquitectura en capas de Spring, la interfaz del repositorio suele vivir junto a su implementación; aquí vive en el
 * dominio, que no sabe nada de cómo se guarda.
 */
interface AccountRepository {
    fun find(id: AccountId): Account?

    /** Guarda el agregado con bloqueo optimista: falla si otro lo guardó antes (versión distinta). */
    fun save(account: Account)
}

class ConcurrentModification(message: String) : RuntimeException(message)

/** Eventos guardados para publicar después (patrón outbox). */
interface Outbox {
    fun append(events: List<AccountEvent>)
    fun pending(): List<AccountEvent>
    fun markDelivered(eventId: String)
}

/** A quién se le entregan los eventos (un bus, una cola, otro servicio). Puede fallar. */
fun interface EventPublisher {
    fun publish(event: AccountEvent)
}
