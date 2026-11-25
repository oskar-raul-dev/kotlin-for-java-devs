package dev.raul.oskar.learning.kotlin.kotlin2

import java.math.BigDecimal
import java.math.RoundingMode

/** Un marcador de API que pide opt-in: la regla de redondeo del ledger se puede usar, pero extenderla es delicado. */
@RequiresOptIn(message = "Implementar una regla de asientos exige conocer el ledger por dentro", level = RequiresOptIn.Level.ERROR)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
annotation class LedgerInternals

/**
 * `@SubclassOptInRequired` [2.1]: usar la interfaz no pide nada; **implementarla** sí. Sin el `@OptIn`, la clase que
 * la implementa no compila. En 2.0 pedía además `@ExperimentalSubclassOptIn`.
 */
@SubclassOptInRequired(LedgerInternals::class)
interface PostingRule {
    fun apply(amount: BigDecimal): BigDecimal
}

@OptIn(LedgerInternals::class)
class RoundToCents : PostingRule {
    override fun apply(amount: BigDecimal): BigDecimal = amount.setScale(2, RoundingMode.HALF_EVEN)
}

/** Usarla no pide opt-in. */
fun applyAll(rules: List<PostingRule>, amount: BigDecimal): BigDecimal = rules.fold(amount) { acc, rule -> rule.apply(acc) }
