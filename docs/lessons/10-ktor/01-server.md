# 01 · `server` — Routing, plugins, auth, WebSockets

<!-- toc -->
## Índice

- [01 · `server` — Routing, plugins, auth, WebSockets](#01--server--routing-plugins-auth-websockets)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Todo es código](#1-todo-es-código)
    - [2. Rutas con DSL](#2-rutas-con-dsl)
    - [3. Plugins: el *pipeline* de una llamada](#3-plugins-el-pipeline-de-una-llamada)
    - [4. Autenticación con JWT](#4-autenticación-con-jwt)
    - [5. WebSockets: una sesión es una corrutina](#5-websockets-una-sesión-es-una-corrutina)
    - [6. La sesión que no se entera de que el cliente se fue](#6-la-sesión-que-no-se-entera-de-que-el-cliente-se-fue)
    - [7. No bloquear](#7-no-bloquear)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `10-ktor` (Ktor 3.6.2, motor Netty) · **Paquete:** `dev.raul.oskar.learning.kotlin.server` · **Caso:** Mercado (el servidor de precios)
**Enlaces:** [temario](../../Temario.md#10--server--routing-plugins-auth-websockets) · [ejercicios](../../../10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/server/Exercises.md) · [código](../../../10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/server/) · [pruebas](../../../10-ktor/src/test/kotlin/dev/raul/oskar/learning/kotlin/server/ServerTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir un servidor HTTP y WebSocket con Ktor: rutas con DSL, plugins, autenticación con JWT y *streaming* con
corrutinas, sin la magia de Spring. El caso es el servidor de precios del Mercado: REST para las cotizaciones y un
WebSocket donde cada cliente se suscribe a tickers y recibe precios y alertas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Todo es código

Spring Boot decide por el classpath y por las anotaciones; Ktor no decide nada solo. Un servidor es
`embeddedServer(Netty, port = 8081) { marketModule(hub) }` (en `Main.kt`), y un **módulo** es una función de extensión
de `Application` que instala plugins y declara rutas (`marketModule` en `MarketModule.kt`). No hay escaneo de clases ni
contenedor: las dependencias (`PriceHub`, `JwtSettings`) se pasan como parámetros, y por eso la prueba puede darle a cada
caso su propio hub. En Java, lo más parecido es Javalin o los Servlets a mano. → [Ktor][ktor], [Routing][routing]

[↑ Volver al índice](#índice)

### 2. Rutas con DSL

`routing { get("/quotes/{ticker}") { call.respond(…) } }`: la ruta es una lambda con receptor que recibe `call`
(petición y respuesta). `call.parameters["ticker"]` lee la ruta, `call.receive<AlertRule>()` lee el cuerpo
(deserializado con kotlinx-serialization) y `call.respond(quote)` lo serializa. `call.receive` se puede llamar **una
sola vez**: el cuerpo es un *stream* y la segunda lectura no encuentra nada. → [Serialización][serialization]

[↑ Volver al índice](#índice)

### 3. Plugins: el *pipeline* de una llamada

Lo que en Spring son filtros, interceptores y *advice*, en Ktor son plugins que se enganchan a las fases de una llamada:
`ContentNegotiation` (JSON), `StatusPages` (errores), `Authentication`, `WebSockets`. Se instalan con `install(...)` y el
orden importa: una ruta `authenticate` necesita que `Authentication` esté instalado antes. Sin `StatusPages`, una
excepción sale como 500 sin cuerpo útil; con él, `UnknownTicker` es un 404 con un `ApiError` (prueba `StatusPages turns
an unknown ticker into a 404 …`) y un `require` fallido, un 400 (prueba `a bad alert is a 400 …`). → [Plugins][plugins],
[Status pages][statuspages]

[↑ Volver al índice](#índice)

### 4. Autenticación con JWT

`install(Authentication) { jwt("admin") { verifier(...); validate { … } } }` y `authenticate("admin") { post("/alerts")
{ … } }`: las rutas se protegen por bloque. El verificador comprueba la firma (HMAC) y el emisor; `validate` decide con
los *claims* (aquí, el rol). Sin token o con rol `viewer`, 401; con `admin`, 201 (prueba `alerts need an admin JWT`).
`JwtSettings.token` emite tokens para el `Main` y las pruebas; en producción el secreto viene del entorno. → [JWT][jwt]

[↑ Volver al índice](#índice)

### 5. WebSockets: una sesión es una corrutina

`webSocket("/prices") { … }` corre una corrutina por conexión: lee el primer mensaje (`Subscribe`, deserializado con
`receiveDeserialized`) y empuja los precios de sus tickers con `sendSerialized`. Los mensajes salen de un `SharedFlow` en
`PriceHub` con un buffer por suscriptor y `DROP_OLDEST`: un cliente lento pierde los mensajes viejos en vez de frenar a
los demás o al publicador (`02-coroutines/hotflows`). Cada cliente recibe solo sus tickers (prueba `a WebSocket subscriber
receives only its tickers`) y las alertas se disparan una vez por cruce del umbral (prueba `an alert fires when the price
crosses its threshold`). → [WebSockets][websockets], [serialización en WebSockets][ws-serialization]

[↑ Volver al índice](#índice)

### 6. La sesión que no se entera de que el cliente se fue

Una trampa del temario, medida: la primera versión de la ruta era solo `hub.feedFor(...).collect { sendSerialized(it) }`.
Cuando el cliente cerraba, el servidor seguía suscrito, porque el handler estaba suspendido en `collect` y nadie leía
`incoming` (donde llega el cierre); el colector recién se iba al fallar el siguiente envío. La versión de la lección
envía en una corrutina **hija** (`launch`) y se queda consumiendo `incoming`; cuando el cliente cierra, `incoming`
termina y el `finally` cancela el envío. `PriceHub.subscribers` (el `subscriptionCount` del `SharedFlow`) lo comprueba
en `ktortesting`.

[↑ Volver al índice](#índice)

### 7. No bloquear

Ktor corre los handlers en corrutinas sobre pocos hilos: un handler que bloquea (JDBC sin `withContext(Dispatchers.IO)`,
`Thread.sleep`) frena a los demás que comparten el hilo, igual que en WebFlux (`09 · webflux`). El `PriceHub` no usa
locks: `MutableStateFlow.update` y `tryEmit` no bloquean.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 10-ktor run                                   # servidor en el puerto 8081 (imprime un token de admin)
curl localhost:8081/quotes/ACME
curl -X POST localhost:8081/alerts -H "Authorization: Bearer <token>" -H 'Content-Type: application/json' \
  -d '{"ticker":"ACME","threshold":"101.00","above":true}'
./gradlew -p 10-ktor test --tests '*.server.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `../cases/Market.kt`: el modelo `@Serializable` que comparten servidor y cliente.
2. `PriceHub.kt`: último precio, `SharedFlow` con buffer y alertas.
3. `MarketModule.kt`: plugins, rutas, JWT y el WebSocket.
4. `Main.kt` y `ServerTest.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PriceHub.kt` | Estado y difusión con `StateFlow`/`SharedFlow`, alertas | `PriceHub`, `publish`, `feedFor`, `subscribers` | `ServerTest` (`quotes come from the hub as JSON`, `an alert fires …`) |
| `MarketModule.kt` | El módulo: plugins, rutas, JWT, WebSocket | `marketModule`, `UnknownTicker`, `JwtSettings`, `token` | `ServerTest` (`StatusPages turns …`, `alerts need an admin JWT`, `a bad alert is a 400 …`, `a WebSocket subscriber …`) |
| `Main.kt` | `embeddedServer(Netty)` con un feed | `main` | — |
| `../cases/Market.kt` | El modelo serializable compartido | `Tick`, `Quote`, `AlertRule`, `MarketMessage`, `Subscribe`, `ApiError`, `tickFeed` | `ServerTest`, `ContractTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Ktor][ktor], [Routing][routing], [Plugins][plugins] y [plugins propios][custom-plugins].
- [Status pages][statuspages], [JWT][jwt], [WebSockets][websockets] y [su serialización][ws-serialization].
- [Serialización con kotlinx-serialization][serialization].

**Lecturas**

- En este repo: `02-coroutines/hotflows` (el `SharedFlow` del hub) y `09 · webflux` (la misma idea con Spring).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 6 pruebas; 40 ejercicios más el ⚡ (6 🎤; B6, tanda 4); 0 resueltos en `practice/`.
- **Falta:** nada de B6.

[ktor]: https://ktor.io/docs/welcome.html
[routing]: https://ktor.io/docs/server-routing.html
[plugins]: https://ktor.io/docs/server-plugins.html
[custom-plugins]: https://ktor.io/docs/server-custom-plugins.html
[statuspages]: https://ktor.io/docs/server-status-pages.html
[jwt]: https://ktor.io/docs/server-jwt.html
[websockets]: https://ktor.io/docs/server-websockets.html
[ws-serialization]: https://ktor.io/docs/server-websocket-serialization.html
[serialization]: https://ktor.io/docs/server-serialization.html

[↑ Volver al índice](#índice)
