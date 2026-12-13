package dev.raul.oskar.learning.kotlin.dragon.fullstack.domain

import kotlinx.coroutines.flow.Flow

/** Donde vive el ledger y las posiciones: en memoria para las pruebas de carga, en PostgreSQL para la de punta a punta. */
interface LedgerStore {
    /** Acredita efectivo a una cuenta (crea la cuenta si no existe), con su asiento contra la cuenta del banco. */
    suspend fun deposit(accountId: String, cents: Long)

    /** Da acciones de un ticker a una cuenta (las posiciones iniciales de los vendedores). */
    suspend fun grant(accountId: String, ticker: String, quantity: Long)

    suspend fun balance(accountId: String): Long
    suspend fun position(accountId: String, ticker: String): Long
    suspend fun entries(): List<JournalEntry>
}

fun inMemoryLedgerStore(): LedgerStore = TODO("🐉 2: el ledger en memoria")

fun jdbcLedgerStore(jdbcUrl: String, user: String, password: String): LedgerStore = TODO("🐉 2: el ledger en PostgreSQL")

/** La bolsa: recibe órdenes, las empareja (precio-tiempo) y liquida cada ejecución como un asiento balanceado. */
interface Exchange {
    /**
     * Rechaza **antes de entrar al libro** una compra sin saldo para su cantidad × precio límite (el chequeo que cruza
     * los casos) y una venta sin posición. Una orden repetida (mismo `clientOrderId`) devuelve el mismo resultado sin
     * volver a ejecutarse.
     */
    suspend fun place(order: OrderRequest): OrderResult

    /** Las órdenes en reposo de un ticker (lo que quedó sin emparejar). */
    suspend fun restingOrders(ticker: String): List<OrderRequest>

    /** El último precio de cada ejecución, en vivo (para el WebSocket de la app). */
    fun prices(): Flow<PriceUpdate>
}

fun settlingExchange(store: LedgerStore): Exchange = TODO("🐉 2: el motor con liquidación")
