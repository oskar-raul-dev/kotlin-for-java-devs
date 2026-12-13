package dev.raul.oskar.learning.kotlin.di

import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.TransferRequest
import java.time.Clock
import java.util.UUID
import javax.inject.Inject

/** Genera claves de idempotencia: una interfaz para poder fijarla en las pruebas. */
fun interface KeyGenerator {
    fun next(): String
}

class RandomKeys @Inject constructor() : KeyGenerator {
    override fun next(): String = UUID.randomUUID().toString()
}

/**
 * El servicio que arma una transferencia. No sabe nada de Hilt ni de Koin: recibe sus dependencias por constructor
 * (`@Inject constructor` es lo único que Hilt necesita para construirlo; Koin no necesita ni eso).
 */
class TransferService @Inject constructor(
    private val api: BankApi,
    private val keys: KeyGenerator,
    private val clock: Clock,
) {
    suspend fun send(from: String, to: String, amount: Money): Long = api.transfer(TransferRequest(from, to, amount, keys.next()))
    fun stamp(): String = clock.instant().toString()
}

/** Algo de pantalla: debería morir con ella. Declararlo como singleton lo retiene (trampa de scope). */
class TransferDraft @Inject constructor() {
    var to: String = ""
    var amount: String = ""
}
