# 03 · `ktortesting` — Pruebas de Ktor

<!-- toc -->
## Índice

- [03 · `ktortesting` — Pruebas de Ktor](#03--ktortesting--pruebas-de-ktor)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. `testApplication`: el servidor en memoria](#1-testapplication-el-servidor-en-memoria)
    - [2. El cliente real sobre el motor de la prueba](#2-el-cliente-real-sobre-el-motor-de-la-prueba)
    - [3. El contrato es el modelo compartido](#3-el-contrato-es-el-modelo-compartido)
    - [4. `MockEngine` para el cliente solo](#4-mockengine-para-el-cliente-solo)
    - [5. WebSockets en las pruebas](#5-websockets-en-las-pruebas)
    - [6. Tiempo real en las pruebas](#6-tiempo-real-en-las-pruebas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `10-ktor` (Ktor 3.6.2, `ktor-server-test-host`, `ktor-client-mock`) · **Paquete:** `dev.raul.oskar.learning.kotlin.ktortesting` · **Caso:** Mercado
**Enlaces:** [temario](../../Temario.md#10--ktortesting--pruebas-de-ktor) · [ejercicios](../../../10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/ktortesting/Exercises.md) · [código](../../../10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/ktortesting/) · [pruebas](../../../10-ktor/src/test/kotlin/dev/raul/oskar/learning/kotlin/ktortesting/ContractTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A probar un servidor Ktor sin abrir puertos y un cliente sin red, de forma rápida y determinista, y a probar el servidor
de `server` y el cliente de `client` **juntos**, con el modelo serializable de `cases` como contrato.

[↑ Volver al índice](#índice)

## Teoría

### 1. `testApplication`: el servidor en memoria

`testApplication { application { marketModule(hub) }; client.get("/quotes/ACME") }` arranca el módulo con un motor de
pruebas: no hay puerto ni red, el `client` habla con el módulo en memoria. Es rápido (la suite de `10-ktor` corre en
segundos) y cada prueba tiene su propia aplicación. El `client` por defecto de la prueba **no** tiene
`ContentNegotiation`: recibe el JSON como texto (prueba `a test client without ContentNegotiation gets the JSON as
text`); para objetos, `createClient { install(ContentNegotiation) { json() } }`. Si el módulo lee `application.conf`,
la prueba también lo carga (se reemplaza con `environment { config = … }`). → [Probar el servidor][server-testing]

[↑ Volver al índice](#índice)

### 2. El cliente real sobre el motor de la prueba

El hallazgo más útil de la lección: `marketClient(client.engine, baseUrl = …)`, con `localhost` como base, arma el cliente **real**
de `client` (con sus plugins: `expectSuccess`, reintentos, tiempos límite) sobre el motor en memoria de
`testApplication`. Así se prueban el servidor y el cliente juntos sin red (prueba `the real client talks to the real
module in memory`): si uno cambia sin el otro, la prueba lo ve.

[↑ Volver al índice](#índice)

### 3. El contrato es el modelo compartido

Servidor y cliente usan las mismas clases `@Serializable` de `cases`. La prueba `a renamed field breaks the contract and
fails on the client side` simula un contrato roto: un `RenamedQuote` con `last` en vez de `price`. Medido: Ktor envuelve
el error de kotlinx-serialization en su propio `JsonConvertException`, con la `JsonDecodingException` ("Encountered an
unknown key 'price'") como causa. Con `ignoreUnknownKeys` no fallaría, pero el precio se perdería en silencio: por eso
no se usa para el contrato.

[↑ Volver al índice](#índice)

### 4. `MockEngine` para el cliente solo

`MockEngine { request -> respond(…) }` reemplaza la red dentro del cliente: responde lo que la prueba dice y guarda las
peticiones (`requestHistory`). Sirve para contar reintentos, provocar *timeouts* o revisar cabeceras (`ClientTest`). Lo
que no hace es probar que el servidor real responda así: eso lo cubre el contrato del punto 2. Frente a WireMock:
`MockEngine` es más rápido y no abre puertos; WireMock prueba también la capa de red y sirve para cualquier cliente. →
[Probar el cliente][client-testing]

[↑ Volver al índice](#índice)

### 5. WebSockets en las pruebas

Dentro de `testApplication`, `client.webSocket("/prices") { … }` abre una sesión en memoria. Dos reglas: publicar
**después** de suscribir (el `SharedFlow` no tiene *replay*) y cerrar la sesión (salir del bloque), porque una sesión que
no se cierra deja la prueba colgada. La prueba `a WebSocket session is closed by the test and the server collector ends`
comprueba con `PriceHub.subscribers` que al cerrar no quedan colectores en el servidor; fue la que destapó la trampa de
la sesión que no leía `incoming` (lección `server`).

[↑ Volver al índice](#índice)

### 6. Tiempo real en las pruebas

`testApplication` usa tiempo real: un `delay` del servidor hace esperar a la prueba. Lo que depende del tiempo (el
`PriceHub`, un publicador con `delay`) se prueba aparte con `runTest` y tiempo virtual; la parte HTTP, con
`testApplication`. Mezclarlos hace las pruebas lentas.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 10-ktor test --tests '*.ktortesting.*'
./gradlew -p 10-ktor run -Plesson=ktortesting             # lo mismo con un puerto real: un cliente WebSocket recibe 3 precios
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ContractTest.kt`: el cliente real sobre `client.engine`, el contrato roto y el WebSocket cerrado.
2. `../server/ServerTest.kt` y `../client/ClientTest.kt` como ejemplos de cada lado por separado.
3. `Main.kt`: la misma interacción con un puerto de verdad.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `ContractTest.kt` (pruebas) | Servidor y cliente juntos en memoria, contrato roto, WebSocket cerrado | `ContractTest`, `RenamedQuote` | `the real client talks to the real module in memory`, `a test client without ContentNegotiation …`, `a renamed field breaks the contract …`, `a WebSocket session is closed …` |
| `Main.kt` | La misma interacción con un puerto real (cliente WebSocket) | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Probar el servidor][server-testing] (`testApplication`, configuración, WebSockets).
- [Probar el cliente][client-testing] (`MockEngine`).

**Lecturas**

- En este repo: `09 · springtesting` (la misma pirámide con Spring) y `02-coroutines/testing` (tiempo virtual).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** 4 pruebas de contrato (más las 6 de `server` y las 8 de `client`, todas sin red: 18 en la sección); 40
  ejercicios más el ⚡ (6 🎤; B6, tanda 4); 0 resueltos en `practice/`.
- **Falta:** nada de B6.

[server-testing]: https://ktor.io/docs/server-testing.html
[client-testing]: https://ktor.io/docs/client-testing.html

[↑ Volver al índice](#índice)
