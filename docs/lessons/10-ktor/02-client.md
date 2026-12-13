# 02 · `client` — Cliente HTTP de Ktor

<!-- toc -->
## Índice

- [02 · `client` — Cliente HTTP de Ktor](#02--client--cliente-http-de-ktor)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un cliente, un motor](#1-un-cliente-un-motor)
    - [2. `expectSuccess`: los errores HTTP no lanzan por defecto](#2-expectsuccess-los-errores-http-no-lanzan-por-defecto)
    - [3. Reintentos: qué sí y qué no](#3-reintentos-qué-sí-y-qué-no)
    - [4. La clave de idempotencia viaja con la petición](#4-la-clave-de-idempotencia-viaja-con-la-petición)
    - [5. Tiempos límite (y su producto con los reintentos)](#5-tiempos-límite-y-su-producto-con-los-reintentos)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `10-ktor` (Ktor 3.6.2, motor CIO) · **Paquete:** `dev.raul.oskar.learning.kotlin.client` · **Caso:** Ambos (cotizaciones del Mercado y transferencias del Banco)
**Enlaces:** [temario](../../Temario.md#10--client--cliente-http-de-ktor) · [ejercicios](../../../10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/client/Exercises.md) · [código](../../../10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/client/) · [pruebas](../../../10-ktor/src/test/kotlin/dev/raul/oskar/learning/kotlin/client/ClientTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A consumir APIs HTTP con el cliente de Ktor (en la JVM y, más adelante, en multiplataforma), con serialización,
reintentos, tiempos límite y una clave de idempotencia que hace seguro reintentar un `POST`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un cliente, un motor

`HttpClient(CIO) { … }` es el equivalente de `java.net.http.HttpClient` con plugins. El **motor** es la implementación de
red y cambia por plataforma: CIO (100 % Kotlin, corrutinas) en la JVM, OkHttp o Java también en la JVM, Darwin en iOS,
Js en el navegador. `marketClient` recibe el motor por parámetro: CIO en producción y `MockEngine` en las pruebas. Un
cliente se crea **una vez** y se cierra al final (`use`): tiene un pool de conexiones y sus corrutinas, y uno por pedido
abre conexiones que no se reutilizan. → [Crear y configurar un cliente][client], [Motores][engines]

[↑ Volver al índice](#índice)

### 2. `expectSuccess`: los errores HTTP no lanzan por defecto

Por defecto, un 404 o un 500 **no** lanza: la respuesta vuelve con su estado y, si se llama `body<Quote>()`, se intenta
deserializar el cuerpo de error. `expectSuccess = true` hace que un 4xx lance `ClientRequestException` y un 5xx
`ServerResponseException` (pruebas `client errors are not retried and expectSuccess makes them throw` y `without
expectSuccess a 404 does not throw`). → [Validación de respuestas][validation]

[↑ Volver al índice](#índice)

### 3. Reintentos: qué sí y qué no

`HttpRequestRetry` reintenta con espera exponencial (`exponentialDelay`). La lección lo configura para reintentar ante
5xx y fallas de red, nunca ante un 4xx (el error no se arregla repitiendo), y un `POST` **solo si lleva clave de
idempotencia** (`safeToRetry`): reintentar un `POST` sin clave puede duplicar una transferencia si la primera llegó y lo
que se perdió fue la respuesta. Las pruebas cuentan los intentos con `MockEngine`: 4 para un 503 persistente con 3
reintentos (prueba `server errors are retried and then thrown`), 3 para una falla transitoria que se recupera (prueba `a
transient failure recovers on retry`) y 1 para un 404. → [Reintentos][retry]

[↑ Volver al índice](#índice)

### 4. La clave de idempotencia viaja con la petición

`TransferClient.transfer` genera la clave una vez y la pone en la cabecera `Idempotency-Key`. `HttpRequestRetry` repite
**la misma** petición, así que cada reintento lleva la misma clave, y un servidor que la registre no duplica el asiento.
La prueba `a retried POST always carries the same idempotency key` lo comprueba: tres intentos, la misma clave
`"k-42"`. Es lo que pide el ⚡ de `09 · boot` del lado del servidor.

[↑ Volver al índice](#índice)

### 5. Tiempos límite (y su producto con los reintentos)

`HttpTimeout` limita cada petición (`requestTimeoutMillis`); una respuesta lenta da `HttpRequestTimeoutException`
(prueba `the request timeout fires`). Ojo con la combinación: un tiempo límite de 2 s con 3 reintentos y espera
exponencial puede tardar bastante más de 6 s en fallar. Hay que pensar el tiempo total, no solo el de un intento. →
[Tiempos límite][timeout]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 10-ktor run -Plesson=client                  # levanta un servidor en 8082 y lo consulta
./gradlew -p 10-ktor test --tests '*.client.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `QuoteClient.kt`: `marketClient` (plugins y motor), `QuoteClient`, `TransferClient` y `safeToRetry`.
2. `ClientTest.kt`: cada comportamiento con `MockEngine`, contando intentos.
3. `Main.kt`: el cliente contra el servidor de `server` en un puerto de verdad.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `QuoteClient.kt` | Cliente con JSON, `expectSuccess`, reintentos, tiempos límite e idempotencia | `marketClient`, `QuoteClient`, `TransferClient`, `TransferRequest`, `TransferReceipt`, `IDEMPOTENCY_HEADER`, `safeToRetry` | `ClientTest` (todas) |
| `Main.kt` | El cliente contra un servidor real | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Crear y configurar un cliente][client] y [motores][engines] (qué soporta cada uno).
- [Reintentos][retry], [tiempos límite][timeout] y [validación de respuestas][validation].
- [Probar el cliente con `MockEngine`][client-testing].

**Lecturas**

- En este repo: `01-language/exceptions` (backoff con *jitter*) y `09 · boot` (la idempotencia del lado del servidor).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas con `MockEngine`; 40 ejercicios más el ⚡ (6 🎤; B6, tanda 4); 0 resueltos en `practice/`.
- **Falta:** nada de B6 (el cliente multiplataforma llega con `11-multiplatform`, B7).

[client]: https://ktor.io/docs/client-create-and-configure.html
[engines]: https://ktor.io/docs/client-engines.html
[retry]: https://ktor.io/docs/client-request-retry.html
[timeout]: https://ktor.io/docs/client-timeout.html
[validation]: https://ktor.io/docs/client-response-validation.html
[client-testing]: https://ktor.io/docs/client-testing.html

[↑ Volver al índice](#índice)
