package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.time.LocalDateTime

// Lo mínimo del Mercado (docs/Casos.md, caso B). Datos inventados.

/** Un tick: precio y cantidad negociada de un ticker en un instante. */
data class Tick(val symbol: String, val ts: LocalDateTime, val price: BigDecimal, val qty: Int)

enum class Side { BUY, SELL }

/** Una orden límite del libro. */
data class Order(val id: Long, val symbol: String, val side: Side, val price: BigDecimal, val qty: Int)
