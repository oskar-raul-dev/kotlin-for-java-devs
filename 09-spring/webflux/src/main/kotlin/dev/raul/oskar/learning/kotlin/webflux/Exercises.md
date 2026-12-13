# Ejercicios: Spring WebFlux con corrutinas (`suspend`, `Flow`, `coRouter`, `WebClient`)

<!-- toc -->
## Índice

- [Ejercicios: Spring WebFlux con corrutinas (`suspend`, `Flow`, `coRouter`, `WebClient`)](#ejercicios-spring-webflux-con-corrutinas-suspend-flow-corouter-webclient)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `webflux` (módulo `09-spring/webflux`) · **Dónde se resuelven:** `webflux/practice/ExNN<Nombre>.kt` y su
> prueba en `src/test/kotlin/.../webflux/practice/ExNN<Nombre>Test.kt`, dentro del módulo · **Correr:**
> `./gradlew -p 09-spring :webflux:test --tests '*.webflux.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa la app de la lección
> (`SuspendLedger`, `PriceFeed`, `TransferController`, `PriceController`, `ThreadController`, `FxHandler`, `FxClient`,
> el `traceFilter`) y prueba con `WebTestClient` contra el servidor real (`RANDOM_PORT`), como `WebFluxTest`. `runTest`
> solo para lo que no cruza a Reactor (sus hilos no conocen el reloj virtual). La API completa con seguridad, caché y
> R2DBC, y la prueba de carga frente a MVC, son `13-spring-api`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 WebFlux con corrutinas frente a MVC con hilos virtuales.** Una respuesta con pruebas.
- Firma: dos pruebas: el hilo de un handler `suspend` en esta app (event loop de Netty) y, en un comentario, el de un
  controlador MVC con `spring.threads.virtual.enabled=true` (mídelo en `boot`)
- Casos: los nombres medidos. Responde en un comentario: WebFlux usa pocos hilos y no bloquea; MVC con hilos virtuales
  bloquea pero los hilos son baratos; WebFlux gana en *streaming* y con muchas conexiones lentas, no siempre.

**02 🟢 Un endpoint `suspend` nuevo.** Saldo total.
- Firma: `GET /accounts/total` con `suspend fun` que suma los saldos del ledger
- Casos: 1250.00 al arrancar; después de una transferencia, igual.

**03 🟢 `Flow` en un endpoint.** Las cuentas.
- Firma: `GET /accounts` que devuelve `Flow<Account>` con `application/json`
- Casos: un arreglo de dos cuentas; comenta por qué aquí no hace falta SSE.

**04 🟢 SSE con otro ticker.** Leerlo.
- Firma: una prueba que lee 5 ticks de `ORBX` por SSE y los compara con `PriceFeed().ticks("ORBX", 5)`
- Casos: iguales (semilla fija); un ticker desconocido da error (anota el estado HTTP).

**05 🟢 `coRouter` con otra ruta.** Todas las tasas.
- Firma: `GET /fx` en el `coRouter` que devuelve todas las tasas
- Casos: dos tasas; el handler es `suspend`.

**06 🟢 `WebClient` con `awaitBody`.** Un cliente de cuentas.
- Firma: `class AccountsClient(client: WebClient) { suspend fun account(id: String): Account }`
- Casos: contra el servidor de la prueba; 404 → `WebClientResponseException.NotFound`.

**07 🟢 🎤 ¿Qué pasa si bloqueas en WebFlux?** Medido.
- Firma: un endpoint con `Thread.sleep(500)` y 10 peticiones concurrentes, y el mismo con `delay(500)`
- Casos: anota el tiempo total de cada uno (con pocos hilos de event loop, el bloqueante se serializa). Responde en un
  comentario: bloquear un hilo del event loop frena a todas las conexiones que atiende.

**08 🟢 `withContext(Dispatchers.IO)`.** Para lo bloqueante.
- Firma: el endpoint bloqueante del 07 envuelto en `withContext(Dispatchers.IO)`
- Casos: las 10 peticiones terminan en paralelo; comenta el costo (cambio de hilo).

**09 🟢 El starter decide.** Medido.
- Firma: una prueba que comprueba el tipo de contexto (`ReactiveWebApplicationContext`) y el servidor (Netty)
- Casos: los dos; explica qué pasaría con `spring-boot-starter-webmvc` también en el classpath.

**10 🟢 El `traceId` en la respuesta.** Una cabecera.
- Firma: el `traceFilter` modificado para devolver el `traceId` como cabecera de respuesta
- Casos: con y sin `X-Trace-Id`.

**11 🟢 `@ExceptionHandler` reactivo.** Un error nuevo.
- Firma: `IllegalArgumentException` (ticker desconocido) como 400 con `ProblemDetail`
- Casos: `GET /prices/XXXX/all` da 400.

**12 🟢 `PriceFeed` en tiempo virtual.** Sin Spring.
- Firma: pruebas de `PriceFeed` con `runTest`: 10 ticks cada 100 ms tardan 1 s virtual
- Casos: `currentTime == 1000`; el primer precio de `ACME` con semilla 42 (anótalo).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo devuelves un *stream* de precios?** Con pruebas.
- Firma: el mismo feed como SSE, como JSON y como NDJSON (`application/x-ndjson`)
- Casos: qué llega y cuándo en cada uno (el primer elemento). Responde en un comentario: con un tipo de *streaming*
  (SSE o NDJSON), cada elemento sale cuando se emite; con JSON, Spring junta el `Flow` entero.

**14 🟡 El cliente se va.** Cancelación de punta a punta.
- Firma: un contador en `PriceFeed` (en `onCompletion`) y un cliente SSE que toma 3 elementos y corta
- Casos: el `Flow` del servidor termina con cancelación poco después (el contador lo registra).

**15 🟡 Varios suscriptores.** Frío frente a caliente.
- Firma: dos clientes SSE del mismo ticker al mismo tiempo
- Casos: con el `Flow` frío, cada uno recibe su propia caminata (iguales, por la semilla); con un `SharedFlow` (en una
  copia), comparten los mismos ticks desde que se suscriben.

**16 🟡 Un feed compartido.** `shareIn`.
- Firma: un bean que publica los precios en un `SharedFlow` con `shareIn(scope, WhileSubscribed(5000))`
- Casos: sin suscriptores no produce; con uno, sí; al irse el último, para después de 5 s (en una prueba con tiempos
  reales cortos).

**17 🟡 `WebClient` con tiempo límite.** Un servidor lento.
- Firma: `FxClient` con `withTimeout` (o el *timeout* de Reactor Netty) contra un endpoint de prueba que tarda 2 s
- Casos: falla a tiempo con la excepción elegida; con el servidor rápido, responde.

**18 🟡 `WebClient` con reintentos.** Errores transitorios.
- Firma: un endpoint que falla las dos primeras veces y un cliente con reintento (con `retryWhen` de Reactor o un bucle
  `suspend` con `delay`)
- Casos: la tercera vez responde; con errores 4xx no reintenta.

**19 🟡 Contexto perdido.** Un `launch` aparte.
- Firma: un handler que lanza trabajo en `GlobalScope.launch` y lee el `traceId` allí
- Casos: dentro del handler, el `traceId`; en el `launch` aparte, `null`. Explica por qué (el contexto viaja con la
  corrutina, no con el hilo).

**20 🟡 🎤 `Mono`/`Flux` o `suspend`/`Flow`?** Las dos firmas.
- Firma: el mismo endpoint escrito con `Mono<Account>` y con `suspend fun`, y el feed con `Flux<Tick>` y `Flow<Tick>`
- Casos: las respuestas iguales. Responde en un comentario: Spring hace el puente; con corrutinas el código es
  secuencial y se usan los operadores de `Flow`.

**21 🟡 Validación en WebFlux.** `@Valid`.
- Firma: `TransferRequest` con `@field:` de Bean Validation (agrega el starter de validación en una copia) y `@Valid`
- Casos: 400 con los campos inválidos (`WebExchangeBindException`); compara con MVC.

**22 🟡 Un `WebFilter` con corrutinas.** `CoWebFilter`.
- Firma: un `CoWebFilter` que mide el tiempo de cada petición y lo pone en una cabecera
- Casos: la cabecera existe y es un número; compara con el `WebFilter` de Reactor de la lección.

**23 🟡 `coRouter` con anidamiento.** Rutas agrupadas.
- Firma: `coRouter { "/api".nest { GET("/fx/{from}/{to}", …); GET("/accounts/{id}", …) } }`
- Casos: las dos rutas responden; comenta cuándo prefieres funcional y cuándo anotado.

**24 🟡 SSE con `ServerSentEvent`.** Ids y eventos.
- Firma: el feed como `Flow<ServerSentEvent<Tick>>` con `id` (el `seq`) y `event` (el ticker)
- Casos: el cliente recibe los ids y el nombre del evento.

**25 🟡 `WebSocket` de precios.** Otra forma de empujar datos.
- Firma: un `WebSocketHandler` que envía los ticks de un ticker
- Casos: un cliente `ReactorNettyWebSocketClient` recibe 3 mensajes. Compara con Ktor (`10 · server`).

**26 🟡 Límite de concurrencia.** `@ConcurrencyLimit` en un `suspend`.
- Firma: `@ConcurrencyLimit` (núcleo de Spring 7) en un método de servicio llamado desde el handler
- Casos: con 20 peticiones concurrentes, nunca más del límite a la vez (contador); comenta si funciona con `suspend`
  (mídelo).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cuándo WebFlux no conviene?** Con datos.
- Firma: el mismo endpoint de cuenta en esta app y en `boot` (MVC, con y sin hilos virtuales), con 200 clientes
  concurrentes y una latencia simulada de 50 ms
- Casos: una tabla de *throughput* y p99. Responde en un comentario con los datos (el detalle completo, en
  `13-spring-api`).

**28 🟠 Backpressure por HTTP.** Un cliente lento.
- Firma: un cliente SSE que procesa un tick por segundo (`delay`) contra un feed rápido
- Casos: el servidor no acumula sin límite (mide la memoria o cuenta lo emitido); comenta cómo viaja la demanda (TCP y
  Reactor Netty).

**29 🟠 Spring Data R2DBC con corrutinas.** El ledger reactivo.
- Firma: `CoroutineCrudRepository<AccountRow, String>` con H2 en memoria (r2dbc-h2) en una copia del módulo, y el
  ledger sobre él
- Casos: transferencia en `@Transactional` con `suspend`; el contexto de la transacción viaja en la corrutina (prueba
  que dos llamadas comparten la transacción). Ensayo de `13-spring-api/reactive`.

**30 🟠 `@Transactional` con `suspend`.** Cómo funciona.
- Firma: el ledger de la copia del 29 con una transferencia que falla a mitad
- Casos: se revierte; explica qué hace Spring con un `suspend` transaccional (`TransactionalOperator` y el contexto).

**31 🟠 Un cliente con `Flow`.** SSE desde `WebClient`.
- Firma: `fun prices(ticker: String): Flow<Tick>` con `WebClient` y `bodyToFlow<Tick>()`
- Casos: el `Flow` del cliente recibe los ticks; cancelar el cliente cierra la conexión (y el servidor lo ve).

**32 🟠 Fusionar feeds.** Varios tickers.
- Firma: `GET /prices?tickers=ACME,NUBE` que combina varios `Flow` con `merge` y los manda por SSE
- Casos: llegan ticks de los dos; el orden es intercalado.

**33 🟠 🎤 ¿Cómo viaja el contexto entre Reactor y corrutinas?** Medido.
- Firma: un valor en el contexto de Reactor (filtro), leído en el handler `suspend`, en un `Flow` devuelto y en un
  `WebClient` llamado desde el handler
- Casos: qué casos lo ven y cuáles no. Responde en un comentario con lo medido (`ReactorContext`, `contextWrite`).

**34 🟠 Observabilidad.** Micrometer y trazas.
- Firma: agrega Actuator en una copia y comprueba que las métricas `http.server.requests` cuentan los endpoints
  `suspend`
- Casos: después de tres peticiones, el contador en 3.

**35 🟠 Pruebas con `@WebFluxTest`.** El slice reactivo.
- Firma: `@WebFluxTest(TransferController::class)` con el ledger mockeado (SpringMockK, `coEvery`)
- Casos: el controlador responde con el mock; el ledger real no se carga.

**36 🟠 Errores en medio de un *stream*.** SSE que falla.
- Firma: un feed que lanza en el tick 3
- Casos: el cliente recibe 3 ticks y luego el error (anota cómo llega); propone cómo comunicarlo (un evento de error).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 El feed del Mercado de punta a punta.** Con velas.
- Firma: `GET /candles/{ticker}?seconds=1` que agrupa el feed en velas OHLC por ventana (`02-coroutines/flow`) y las
  manda por SSE
- Casos: velas correctas para una semilla fija; el último precio de cada vela coincide con el feed.

**38 🔴 Un *gateway* reactivo.** Agregación.
- Firma: un endpoint que llama en paralelo a tres servicios (simulados con `coRouter` en la misma app) con `async` y
  combina las respuestas, con tiempo límite por llamada
- Casos: con un servicio lento, responde con los otros dos y una marca de parcial.

**39 🔴 Carga de SSE.** Miles de suscriptores.
- Firma: 2 000 clientes SSE simultáneos contra el feed compartido del 16
- Casos: todos reciben; anota memoria e hilos del servidor (pocos).

**40 🔴 La misma API en MVC y en WebFlux.** Contrato común.
- Firma: un contrato HTTP abstracto con `WebTestClient` (o `RestTestClient` para MVC) corrido contra `boot` y contra esta
  app
- Casos: las mismas respuestas. Ensayo del contrato compartido de `13-spring-api`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Feed de precios y transferencias reactivos.** SSE con varios suscriptores, cancelación cuando el cliente se va y
un `WebClient` que falla a tiempo.
- Firma: `webflux/practice/Ex41Reactive.kt` (feed compartido, ledger `suspend`, cliente con tiempo límite) y
  `Ex41ReactiveTest.kt` con `WebTestClient` contra el servidor real
- Reglas: el feed se comparte entre suscriptores (`SharedFlow`) y se detiene sin ellos; ningún handler bloquea el event
  loop (los nombres de hilo lo comprueban); el contexto (`traceId`) llega a todos los handlers.
- **Se verifica con:** pruebas `WebTestClient` de que cada suscriptor recibe el feed, de que al cancelar el cliente el
  `Flow` del servidor se cancela (contado), y de que el `WebClient` falla dentro de su tiempo límite contra un servidor
  lento.

[↑ Volver al índice](#índice)
