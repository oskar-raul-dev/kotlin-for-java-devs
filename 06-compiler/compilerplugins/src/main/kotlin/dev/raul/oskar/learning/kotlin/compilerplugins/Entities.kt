package dev.raul.oskar.learning.kotlin.compilerplugins

/**
 * Con `@NoArg` el plugin no-arg agrega un constructor sin argumentos que **Kotlin no ve** (solo la reflexión, como la que
 * usa JPA para instanciar al cargar una fila). Por defecto ese constructor no corre los inicializadores: `status` queda
 * `null` aunque el tipo diga `String` (la opción `invokeInitializers = true` los corre).
 */
@NoArg
class AccountEntity(val id: String, val currency: String) {
    val status: String = "OPEN"
}
