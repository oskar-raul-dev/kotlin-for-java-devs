package dev.raul.oskar.learning.kotlin.boot

import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal

/** El comando de transferencia ya validado en su forma (lo construye el controlador). */
data class TransferCommand(val from: String, val to: String, val amount: BigDecimal, val currency: String)

/**
 * Las reglas de negocio. Inyección por constructor, sin `@Autowired` (con un solo constructor Spring lo usa solo).
 *
 * `@Validated` hace que Spring envuelva el bean en un proxy CGLIB (validación de métodos): una subclase generada en
 * tiempo de ejecución. Sin `kotlin-spring` la clase sería `final` y el proxy no se podría crear (prueba
 * `the service is an open CGLIB proxy thanks to kotlin-spring`).
 */
@Service
@Validated
class TransferService(private val ledger: InMemoryLedger, private val properties: BankProperties) {

    fun transfer(command: TransferCommand): Entry {
        val amount = InMemoryLedger.scaled(command.amount)
        if (command.from == command.to) throw BankException.SameAccount(command.from)
        if (amount > properties.maxTransfer) throw BankException.LimitExceeded(properties.maxTransfer)
        return ledger.transfer(command.from, command.to, amount)
    }

    fun account(id: String): Account = ledger.find(id) ?: throw BankException.AccountNotFound(id)
}
