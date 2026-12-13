package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.time.LocalDate

// Lo mínimo del Banco (docs/Casos.md, caso A) para los problemas y los PRs de la sección. Datos inventados.

/** Una cuenta con su saldo. */
data class Account(val id: String, val currency: String, val balance: BigDecimal)

/** Un movimiento del ledger visto desde una cuenta: positivo entra, negativo sale. */
data class LedgerMovement(val accountId: String, val day: LocalDate, val amount: BigDecimal, val reference: String)

/** Una línea del extracto que manda el banco corresponsal: sin id del ledger, solo fecha, monto y texto libre. */
data class StatementLine(val day: LocalDate, val amount: BigDecimal, val text: String)
