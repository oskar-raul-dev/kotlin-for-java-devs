package dev.raul.oskar.learning.kotlin.fp

import arrow.optics.optics
import dev.raul.oskar.learning.kotlin.cases.Money

// Optics: modificar en profundidad una estructura inmutable sin `copy` anidados. `@optics` + KSP genera, en el
// `companion object` de cada clase, una Lens por propiedad (AccountProfile.limits, Limits.daily…), que se componen con
// `.`: AccountProfile.limits.daily es una Lens<AccountProfile, Money>. El `companion object` vacío es obligatorio.

@optics
data class Limits(val daily: Money, val monthly: Money) {
    companion object
}

@optics
data class Owner(val name: String, val email: String) {
    companion object
}

@optics
data class AccountProfile(val id: String, val owner: Owner, val limits: Limits) {
    companion object
}

/** Con `copy` anidado: se lee bien con dos niveles, empeora con cada nivel más. */
fun raiseDailyLimitWithCopy(profile: AccountProfile, by: Money): AccountProfile =
    profile.copy(limits = profile.limits.copy(daily = profile.limits.daily + by))

/** Con optics: el camino y la modificación. */
fun raiseDailyLimit(profile: AccountProfile, by: Money): AccountProfile =
    AccountProfile.limits.daily.modify(profile) { it + by }

/** Las lentes son valores: se guardan, se pasan y se componen. */
val ownerEmail = AccountProfile.owner.email
