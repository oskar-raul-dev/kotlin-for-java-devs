# 03 · `webflux` — Corrutinas, `Flow`, `coRouter`, `WebClient`

<!-- toc -->
## Índice

- [03 · `webflux` — Corrutinas, `Flow`, `coRouter`, `WebClient`](#03--webflux--corrutinas-flow-corouter-webclient)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. WebFlux: otro modelo, el mismo Spring](#1-webflux-otro-modelo-el-mismo-spring)
    - [2. `suspend` y `Flow` en vez de `Mono` y `Flux`](#2-suspend-y-flow-en-vez-de-mono-y-flux)
    - [3. *Streaming*: SSE frente a JSON](#3-streaming-sse-frente-a-json)
    - [4. No bloquear el *event loop*](#4-no-bloquear-el-event-loop)
    - [5. El contexto viaja con la corrutina, no con el hilo](#5-el-contexto-viaja-con-la-corrutina-no-con-el-hilo)
    - [6. Estilo funcional: `coRouter`](#6-estilo-funcional-corouter)
    - [7. `WebClient` con corrutinas](#7-webclient-con-corrutinas)
    - [8. Probar contra el servidor real](#8-probar-contra-el-servidor-real)
    - [9. ¿WebFlux o MVC con hilos virtuales?](#9-webflux-o-mvc-con-hilos-virtuales)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `09-spring` (módulo `webflux`; Spring Boot 4.2, Spring WebFlux 7.1 sobre Netty) · **Paquete:** `dev.raul.oskar.learning.kotlin.webflux` · **Caso:** Ambos (transferencias del Banco y feed del Mercado)
**Enlaces:** [temario](../../Temario.md#09--webflux--corrutinas-flow-corouter-webclient) · [ejercicios](../../../09-spring/webflux/src/main/kotlin/dev/raul/oskar/learning/kotlin/webflux/Exercises.md) · [código](../../../09-spring/webflux/src/main/kotlin/dev/raul/oskar/learning/kotlin/webflux/) · [pruebas](../../../09-spring/webflux/src/test/kotlin/dev/raul/oskar/learning/kotlin/webflux/WebFluxTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir un backend reactivo con Spring WebFlux usando corrutinas (`suspend` y `Flow`) en vez de `Mono`/`Flux`, a
devolver un *stream* de precios por SSE, a usar el estilo funcional (`coRouter`) y `WebClient` con `awaitBody`, y a
saber cuándo conviene frente a Spring MVC. Requiere `02-coroutines` (`flow`, `hotflows`) y `03-reactive/bridges`.

[↑ Volver al índice](#índice)

## Teoría

### 1. WebFlux: otro modelo, el mismo Spring

Spring MVC atiende cada petición en un hilo (del pool de Tomcat, o un hilo virtual): si la base tarda, el hilo espera.
WebFlux atiende las peticiones en pocos hilos (el *event loop* de Netty) y nadie espera: cada operación devuelve un
`Publisher` y el trabajo sigue cuando llega la respuesta. Lo decide el classpath: con solo
`spring-boot-starter-webflux`, la app es reactiva (prueba `only the WebFlux starter means a reactive application`); con
los dos starters, gana MVC, y la app no es reactiva aunque se escriba como tal. → [Spring WebFlux][webflux]

[↑ Volver al índice](#índice)

### 2. `suspend` y `Flow` en vez de `Mono` y `Flux`

Con `kotlinx-coroutines-reactor` en el classpath, Spring acepta `suspend fun account(id): Account` (en vez de
`Mono<Account>`) y `fun stream(): Flow<Tick>` (en vez de `Flux<Tick>`), y hace el puente por dentro
(`TransferController`, `PriceController`). El código se lee secuencial, con `try`/`catch` y los operadores de `Flow`.
Las excepciones de un handler `suspend` pasan por el `@RestControllerAdvice` como siempre (prueba `exceptions from
suspend handlers become problem details`). El ledger usa un `Mutex` de corrutinas, no `synchronized`: en un servidor
reactivo no se bloquea un hilo esperando un lock. → [Corrutinas en Spring][spring-coroutines]

[↑ Volver al índice](#índice)

### 3. *Streaming*: SSE frente a JSON

El mismo `Flow` se responde de dos formas según el `produces`:

- Con `text/event-stream` (Server-Sent Events), cada tick sale cuando se emite: el primer evento llega mucho antes de
  que termine el feed (prueba `the first SSE event comes long before the whole Flow ends`), y el cliente puede cortar
  después de tres (prueba `a Flow with text event stream arrives element by element`).
- Con `application/json`, Spring junta el `Flow` entero y responde un arreglo al final (prueba `the same Flow as JSON
  is collected entirely before responding`).

Un `Flow` devuelto sin tipo de *streaming* se junta entero: para un feed infinito, nunca responde. → [Server-Sent
Events][sse]

[↑ Volver al índice](#índice)

### 4. No bloquear el *event loop*

Los handlers corren en el *event loop* de Netty. Medido en Boot 4.2: esos hilos se llaman `webflux-http-nio-N` (en
versiones anteriores, `reactor-http-nio-N`), y con `-ea` las corrutinas agregan ` @coroutine#N` al nombre (prueba
`handlers run on the Netty event loop …`). Una llamada bloqueante (JDBC, `Thread.sleep`) en un handler ocupa ese hilo y
frena a todas las conexiones que atiende. Lo bloqueante que no se puede evitar va en `withContext(Dispatchers.IO)`,
que lo mueve a otro hilo (el `io` de la misma prueba: `DefaultDispatcher-worker-N`). Lo mejor es no tenerlo: R2DBC en
vez de JDBC (`04 · r2dbc`).

[↑ Volver al índice](#índice)

### 5. El contexto viaja con la corrutina, no con el hilo

Sin un hilo fijo, un `ThreadLocal` no sirve para pasar un `traceId` o la seguridad. WebFlux usa el **contexto de
Reactor**: el `traceFilter` lo escribe con `contextWrite`, y Spring lo pasa a la corrutina del handler como
`ReactorContext` (prueba `the Reactor context written by a WebFilter reaches the coroutine`). Un `launch` en otro *scope*
(por ejemplo, `GlobalScope`) lo pierde: el contexto solo viaja por la estructura de corrutinas. → [Contexto de
Reactor][reactor-context], [`ReactorContext`][reactorcontext-api]

[↑ Volver al índice](#índice)

### 6. Estilo funcional: `coRouter`

`coRouter { GET("/fx/{from}/{to}", handler::rate) }` es el DSL de Kotlin para rutas funcionales con handlers `suspend`
(`ServerRequest` → `ServerResponse`), el equivalente de `RouterFunctions.route()` de Java con `Mono<ServerResponse>`.
Sirve para rutas armadas por código o agrupadas (`nest`); para la mayoría de las APIs, los controladores anotados son
igual de buenos. → [Endpoints funcionales][functional]

[↑ Volver al índice](#índice)

### 7. `WebClient` con corrutinas

`client.get().uri(…).retrieve().awaitBody<FxRate>()` suspende la corrutina mientras llega la respuesta: no bloquea
(nada de `block()`). Un 404 llega como `WebClientResponseException.NotFound` (prueba `WebClient with awaitBody against
coRouter routes`). Para un *stream*, `bodyToFlow<T>()`. → [WebClient][webclient]

[↑ Volver al índice](#índice)

### 8. Probar contra el servidor real

`WebFluxTest` arranca Netty en un puerto aleatorio y usa `WebTestClient`, con `expectBody<T>()` y `returnResult<T>()`
(extensiones de Kotlin con `reified`), para ver el *streaming* de verdad. Se usa `runBlocking` y no `runTest` cuando la
prueba cruza a Reactor: los hilos de Reactor no conocen el reloj virtual. `PriceFeedTest` sí usa `runTest`: el feed solo,
sin Spring, con tres `delay` de un segundo que tardan tres segundos **virtuales**. → [WebTestClient][wtc]

[↑ Volver al índice](#índice)

### 9. ¿WebFlux o MVC con hilos virtuales?

Con hilos virtuales (JDK 21, `spring.threads.virtual.enabled`), Spring MVC bloqueante ya escala bien con muchas
peticiones que esperan I/O, con código más simple. WebFlux gana en *streaming* (SSE, WebSocket), con muchas conexiones
lentas o largas y en pilas que ya son reactivas de punta a punta (R2DBC, `WebClient`). La comparación medida (la misma
API en los dos sabores con una prueba de carga) es `13-spring-api`. → [Spring Boot: aplicaciones reactivas][boot-reactive]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 09-spring :webflux:bootRun                    # Netty en el puerto 8080
curl -N localhost:8080/prices/ACME?count=5                 # SSE: los ticks llegan de a uno
curl localhost:8080/prices/ACME/all?count=5                # el mismo Flow, juntado en un arreglo
curl localhost:8080/fx/USD/EUR
./gradlew -p 09-spring :webflux:test
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `build.gradle.kts` del módulo: solo el starter de WebFlux y el puente de corrutinas.
2. `Ledger.kt` (`suspend` + `Mutex`) y `Market.kt` (el feed como `Flow` frío).
3. `Controllers.kt`: handlers `suspend`, el feed por SSE y por JSON, los hilos y el contexto.
4. `Routes.kt`: `coRouter`, el `WebFilter` del `traceId` y `FxClient`.
5. `WebFluxTest.kt` (y `PriceFeedTest`).

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Ledger.kt` | Ledger `suspend` con `Mutex` | `SuspendLedger`, `Account`, `Entry` | `WebFluxTest` (`a suspend controller transfers …`) |
| `Market.kt` | El feed como `Flow` frío con semilla | `PriceFeed`, `Tick`, `REFERENCE_PRICES` | `PriceFeedTest`, `WebFluxTest` (`a Flow with text event stream …`) |
| `Controllers.kt` | `suspend`/`Flow` en controladores, SSE frente a JSON, hilos, `ReactorContext` | `TransferController`, `PriceController`, `ThreadController`, `ProblemHandler` | `WebFluxTest` (`exceptions from suspend handlers …`, `the first SSE event …`, `the same Flow as JSON …`, `handlers run on the Netty event loop …`, `the Reactor context …`) |
| `Routes.kt` | `coRouter`, `WebFilter` con `contextWrite`, `WebClient` con `awaitBody` | `FxHandler`, `RoutesConfig`, `FxClient`, `FxRate` | `WebFluxTest` (`WebClient with awaitBody against coRouter routes`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Spring WebFlux][webflux] y [Corrutinas en Spring][spring-coroutines] (las firmas `suspend` y `Flow`, `coRouter`).
- [Endpoints funcionales][functional], [WebClient][webclient] y [WebTestClient][wtc].
- [Spring Boot: aplicaciones reactivas][boot-reactive].
- [Contexto de Reactor][reactor-context] y [`ReactorContext`][reactorcontext-api] (kotlinx-coroutines-reactor).

**Lecturas**

- [Server-Sent Events][sse] (especificación HTML de WHATWG): el formato `text/event-stream`.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas; 40 ejercicios más el ⚡ (6 🎤; B6, tanda 3; el ⚡ se achicó: la API completa y la
  prueba de carga frente a MVC pasaron a `13-spring-api`); 0 resueltos en `practice/`.
- **Falta:** nada de B6.

[webflux]: https://docs.spring.io/spring-framework/reference/web/webflux.html
[spring-coroutines]: https://docs.spring.io/spring-framework/reference/languages/kotlin/coroutines.html
[functional]: https://docs.spring.io/spring-framework/reference/web/webflux-functional.html
[webclient]: https://docs.spring.io/spring-framework/reference/web/webflux-webclient.html
[wtc]: https://docs.spring.io/spring-framework/reference/testing/webtestclient.html
[boot-reactive]: https://docs.spring.io/spring-boot/reference/web/reactive.html
[reactor-context]: https://projectreactor.io/docs/core/release/reference/advancedFeatures/context.html
[reactorcontext-api]: https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-reactor/kotlinx.coroutines.reactor/-reactor-context/
[sse]: https://html.spec.whatwg.org/multipage/server-sent-events.html

[↑ Volver al índice](#índice)
