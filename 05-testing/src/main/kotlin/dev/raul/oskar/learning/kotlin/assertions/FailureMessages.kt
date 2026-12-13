package dev.raul.oskar.learning.kotlin.assertions

/**
 * Corre un bloque que debería fallar y devuelve el mensaje de la aserción. Lo usan la demo y las pruebas para
 * comparar estilos sin dejar pruebas en rojo: la prueba falla a propósito **adentro** y se comprueba su mensaje.
 */
fun messageOf(block: () -> Unit): String {
    try {
        block()
    } catch (e: AssertionError) {
        return e.message.orEmpty()
    }
    throw IllegalStateException("se esperaba que la aserción fallara y pasó")
}
