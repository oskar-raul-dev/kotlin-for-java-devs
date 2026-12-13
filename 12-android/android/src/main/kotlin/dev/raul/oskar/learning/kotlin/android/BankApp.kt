package dev.raul.oskar.learning.kotlin.android

import android.app.Application
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi

/**
 * La `Application` vive lo que vive el proceso: es el lugar para lo que se comparte entre pantallas (aquí, el servidor
 * falso). Su `Context` es seguro de guardar; el de una `Activity` no (ver [ContextHolders]).
 */
class BankApp : Application() {
    val api: BankApi by lazy { FakeBankApi() }
}
