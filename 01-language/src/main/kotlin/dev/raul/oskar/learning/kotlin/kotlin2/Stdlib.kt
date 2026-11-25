package dev.raul.oskar.learning.kotlin.kotlin2

import dev.raul.oskar.learning.kotlin.json.Tick
import dev.raul.oskar.learning.kotlin.oop.Side
import java.security.MessageDigest
import kotlin.enums.enumEntries
import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * `kotlin.uuid.Uuid` [2.4] como clave de idempotencia de una transferencia del Banco. Es de la stdlib (sirve en
 * multiplataforma); `toJavaUuid()` y `toKotlinUuid()` convierten con `java.util.UUID`. Hasta 2.3 pedía
 * `@OptIn(ExperimentalUuidApi::class)`.
 */
class IdempotencyRegistry {
    private val seen = mutableMapOf<Uuid, String>()

    /** Registra la transferencia; si la clave ya se usó, devuelve la que quedó registrada. */
    fun register(key: Uuid, transfer: String): String = seen.getOrPut(key) { transfer }

    fun newKey(): Uuid = Uuid.random()
}

/** `kotlin.time.Instant` y `Clock` [2.3]: el `epochMillis` del tick como instante, sin `java.time`. */
fun Tick.instant(): Instant = Instant.fromEpochMilliseconds(epochMillis)

/** El `Clock` se inyecta: en la prueba, uno fijo. */
fun Tick.isStale(clock: Clock, maxAge: Duration): Boolean = clock.now() - instant() > maxAge

/** `toHexString()` [2.2] y `Base64` [2.2]: la huella de un extracto en hexadecimal y en Base64. */
fun statementDigest(lines: List<String>): Pair<String, String> {
    val bytes = MessageDigest.getInstance("SHA-256").digest(lines.joinToString("\n").encodeToByteArray())
    return bytes.toHexString() to Base64.encode(bytes)
}

/** `enumEntries<E>()` [2.0]: las constantes de un enum genérico sin `values()` ni reflexión. */
inline fun <reified E : Enum<E>> parseEnum(text: String): E? = enumEntries<E>().firstOrNull { it.name.equals(text, ignoreCase = true) }

fun parseSide(text: String): Side? = parseEnum<Side>(text)
