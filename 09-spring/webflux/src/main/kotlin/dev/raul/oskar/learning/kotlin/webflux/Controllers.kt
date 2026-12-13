package dev.raul.oskar.learning.kotlin.webflux

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactor.ReactorContext
import kotlinx.coroutines.withContext
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.math.BigDecimal
import kotlin.coroutines.coroutineContext

data class TransferRequest(val from: String, val to: String, val amount: BigDecimal)

/**
 * Controladores anotados con corrutinas: `suspend fun` en vez de `Mono<T>`, `Flow<T>` en vez de `Flux<T>`. Spring hace
 * el puente (con kotlinx-coroutines-reactor): por dentro sigue siendo Reactor sobre Netty.
 */
@RestController
class TransferController(private val ledger: SuspendLedger) {

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun transfer(@RequestBody request: TransferRequest): Entry = ledger.transfer(request.from, request.to, request.amount)

    @GetMapping("/accounts/{id}")
    suspend fun account(@PathVariable id: String): Account = ledger.find(id) ?: throw AccountNotFound(id)
}

@RestController
class PriceController(private val feed: PriceFeed) {

    /** *Streaming* con Server-Sent Events: cada tick sale cuando se emite, sin juntar el `Flow`. */
    @GetMapping("/prices/{ticker}", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(@PathVariable ticker: String, @RequestParam(defaultValue = "10") count: Int): Flow<Tick> = feed.ticks(ticker, count)

    /** El mismo `Flow` sin tipo de *streaming*: Spring lo junta entero y responde un arreglo JSON al final. */
    @GetMapping("/prices/{ticker}/all", produces = [MediaType.APPLICATION_JSON_VALUE])
    fun all(@PathVariable ticker: String, @RequestParam(defaultValue = "10") count: Int): Flow<Tick> = feed.ticks(ticker, count)
}

/** En qué hilo corre cada cosa: el *event loop* de Netty, o `Dispatchers.IO` si el handler se mueve. */
@RestController
class ThreadController {
    @GetMapping("/threads")
    suspend fun threads(): Map<String, String> {
        val handler = Thread.currentThread().name
        val io = withContext(Dispatchers.IO) { Thread.currentThread().name }
        return mapOf("handler" to handler, "io" to io)
    }

    /** El contexto de Reactor (el que llena un `WebFilter`) llega a la corrutina como `ReactorContext`. */
    @GetMapping("/trace")
    suspend fun trace(): Map<String, String?> =
        mapOf("traceId" to coroutineContext[ReactorContext]?.context?.getOrDefault<String>(TRACE_KEY, null))
}

@RestControllerAdvice
class ProblemHandler {
    @ExceptionHandler(AccountNotFound::class)
    fun notFound(e: AccountNotFound) = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "").apply { title = "account-not-found" }

    @ExceptionHandler(InsufficientFunds::class)
    fun funds(e: InsufficientFunds) = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.message ?: "").apply { title = "insufficient-funds" }
}
