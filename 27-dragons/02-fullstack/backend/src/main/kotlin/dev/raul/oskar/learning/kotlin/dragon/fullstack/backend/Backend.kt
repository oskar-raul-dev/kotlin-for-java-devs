package dev.raul.oskar.learning.kotlin.dragon.fullstack.backend

import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.Exchange
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.LedgerStore
import io.ktor.server.application.Application

/**
 * 🐉 2 · La API del producto (Ktor, como `10-ktor`):
 * - `POST /orders` (cuerpo `OrderRequest`) → `OrderResult`
 * - `GET /accounts/{id}/balance` → `Balance`
 * - `GET /accounts/{id}/positions/{ticker}` → `Position`
 * - `WS /prices` → un `PriceUpdate` en JSON por cada ejecución
 */
fun Application.fullstackModule(exchange: Exchange, store: LedgerStore): Unit = TODO("🐉 2: las rutas")
