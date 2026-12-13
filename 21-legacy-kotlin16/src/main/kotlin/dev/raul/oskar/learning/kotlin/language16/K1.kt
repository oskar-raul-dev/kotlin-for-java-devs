package dev.raul.oskar.learning.kotlin.language16

/**
 * Lo que cambia con el compilador: 1.6.21 es K1. Estas funciones están escritas como **había** que escribirlas en K1;
 * con K2 `[2.0]` la versión corta compila (medido en `01-language/kotlin2` y en el track 19).
 */

/** K1 no hace smart cast desde un `val` booleano: hace falta el cast explícito (o repetir el `is`). */
fun describe(error: TransferError): String {
    val isFunds = error is TransferError.InsufficientFunds
    return if (isFunds) "fondos: ${(error as TransferError.InsufficientFunds).available}" else error.toString()
}

/** El `toString()` de un `object` sin `data`: `TransferError$SameAccount@1b2c3d`. `data object` `[1.9]` da "SameAccount". */
fun objectName(error: TransferError): String = error.toString()

/** Las lambdas siguen siendo clases en 1.6 (`invokedynamic` solo con `-Xlambdas=indy`); por defecto en `[2.0]`. */
val accountLength: (String) -> Int = { it.length }

/** La versión mayor del `.class` de [type]: 52 = Java 8, 61 = Java 17. */
fun classFileMajor(type: Class<*>): Int {
    val bytes = type.classLoader.getResourceAsStream(type.name.replace('.', '/') + ".class")!!.use { it.readBytes() }
    return ((bytes[6].toInt() and 0xff) shl 8) or (bytes[7].toInt() and 0xff)
}
