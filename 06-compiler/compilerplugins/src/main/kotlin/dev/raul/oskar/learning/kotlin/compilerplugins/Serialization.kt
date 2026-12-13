package dev.raul.oskar.learning.kotlin.compilerplugins

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * El plugin kotlinx-serialization genera al compilar un `TransferRequest.$serializer` y `TransferRequest.serializer()`:
 * en runtime no hay reflexión (este módulo ni siquiera tiene kotlin-reflect). Los valores por defecto y la nulabilidad
 * de Kotlin se respetan porque el plugin los conoce, cosa que Jackson solo logra con su módulo de Kotlin y reflexión.
 */
@Serializable
data class TransferRequest(val from: String, val to: String, val amountCents: Long, val memo: String? = null)

val ledgerJson = Json { encodeDefaults = false }

fun toJson(request: TransferRequest): String = ledgerJson.encodeToString(TransferRequest.serializer(), request)

fun fromJson(text: String): TransferRequest = ledgerJson.decodeFromString(TransferRequest.serializer(), text)
