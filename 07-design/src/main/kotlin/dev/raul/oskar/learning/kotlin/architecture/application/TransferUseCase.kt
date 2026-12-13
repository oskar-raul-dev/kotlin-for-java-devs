package dev.raul.oskar.learning.kotlin.architecture.application

import dev.raul.oskar.learning.kotlin.architecture.domain.AccountId
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountRepository
import dev.raul.oskar.learning.kotlin.architecture.domain.EventPublisher
import dev.raul.oskar.learning.kotlin.architecture.domain.Outbox
import dev.raul.oskar.learning.kotlin.cases.Money

/**
 * Un caso de uso de la aplicación: orquesta, no decide. Carga los agregados por el puerto, les pide la operación (las
 * reglas están en `Account`), los guarda y deja sus eventos en el outbox en la misma unidad de trabajo.
 *
 * Modificar dos agregados a la vez es la trampa del temario: aquí se hace a propósito para mostrarla (ejercicio 33:
 * débito, evento y crédito en un consumidor).
 */
class TransferUseCase(private val accounts: AccountRepository, private val outbox: Outbox) {
    fun transfer(from: AccountId, to: AccountId, amount: Money) {
        val source = requireNotNull(accounts.find(from)) { "no existe ${from.value}" }
        val target = requireNotNull(accounts.find(to)) { "no existe ${to.value}" }
        source.debit(amount)
        target.credit(amount)
        accounts.save(source)
        accounts.save(target)
        outbox.append(source.pullEvents() + target.pullEvents())
    }
}

/**
 * El relevo del outbox: entrega lo pendiente y lo marca como entregado. Si el publicador falla después de entregar
 * pero antes de marcar, el próximo intento vuelve a entregar: el outbox garantiza "al menos una vez", no "exactamente
 * una vez". Lo exacto lo pone un consumidor idempotente.
 */
class OutboxRelay(private val outbox: Outbox, private val publisher: EventPublisher) {
    /** Devuelve cuántos entregó; una excepción del publicador corta y deja el resto pendiente. */
    fun deliverPending(): Int {
        var delivered = 0
        for (event in outbox.pending()) {
            publisher.publish(event)
            outbox.markDelivered(event.eventId)
            delivered++
        }
        return delivered
    }
}
