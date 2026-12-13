# 🐉 1 · Mini `kotlinx.coroutines`

<!-- toc -->
## Índice

- [🐉 1 · Mini `kotlinx.coroutines`](#-1--mini-kotlinxcoroutines)
  - [Qué es](#qué-es)
  - [Lo que ya está](#lo-que-ya-está)
  - [Reglas](#reglas)
  - [Se verifica con](#se-verifica-con)
  - [Pistas](#pistas)
  - [Fuentes](#fuentes)
<!-- /toc -->

> **Cruza:** `02-coroutines` (la API y su comportamiento) y `06-compiler` (la máquina de estados que genera el
> compilador) · **Extiende:** el ⚡ de `02 · internals` (el planificador propio) · **Caso:** el feed del Mercado ·
> **Correr:** `./gradlew -p 27-dragons/01-mini-coroutines test` (falla hasta que esté resuelto).

[↑ Volver al índice](#índice)

## Qué es

Una librería de corrutinas propia, **sin kotlinx**, solo con `kotlin.coroutines` de la stdlib (`createCoroutine`,
`startCoroutine`, `suspendCoroutine`, `Continuation`, `CoroutineContext`): un bucle de eventos de un hilo con reloj
virtual, `Job` con jerarquía padre-hijo, cancelación cooperativa, `Channel` y un `Flow` frío. Encima, el feed del
Mercado: un productor de ticks y un consumidor de velas corriendo sobre la mini librería.

[↑ Volver al índice](#índice)

## Lo que ya está

- `Mini.kt`, `Channel.kt` y `Flow.kt`: la API (interfaces, firmas y KDoc) con cada cuerpo en `TODO("🐉 1: …")`.
- `Feed.kt`: los ticks con semilla (`tickFeed`), las velas de referencia con colecciones (`candlesReference`) y la firma
  de `candlesWithMini`, que es tuya.
- Las pruebas de verificación en `src/test`: `JobTest`, `CancellationAndTimeTest`, `ChannelAndFlowTest` y
  `FeedPipelineTest` (este, con la misma idea escrita con kotlinx como referencia).

[↑ Volver al índice](#índice)

## Reglas

1. Nada de `kotlinx.coroutines` en `src/main` (lo comprueba `main does not depend on kotlinx coroutines`). En las pruebas
   sí, como referencia.
2. Un solo hilo: el bucle de `runMini` corre todo; el reloj es virtual (un `delay(60_000)` no espera un minuto).
3. Concurrencia estructurada: `runMini` vuelve cuando terminaron el bloque y todos sus hijos; un hijo que falla cancela a
   los hermanos y la falla sube; cancelar un padre cancela a sus hijos.
4. Cancelación cooperativa: se nota en el próximo punto de suspensión (`delay`, `yieldNow`, `send`, `receive`) con
   `MiniCancellationException`, y los `finally` corren.
5. Las firmas públicas no cambian (las pruebas dependen de ellas); puedes agregar todo lo interno que quieras.

[↑ Volver al índice](#índice)

## Se verifica con

- **Las pruebas de la librería real, reescritas contra la mini:** estructura de `Job`, cancelación que se propaga,
  `Channel` *rendezvous* y con buffer, `Flow` que no corre hasta `collect` (las cuatro clases de prueba en verde).
- **El pipeline del feed** dando las mismas velas que con kotlinx y que con colecciones (`the mini pipeline gives the
  same candles`, con ventanas de 15 y 60 segundos).
- **La máquina de estados decompilada** de una función `suspend` de tu librería (por ejemplo, `consumeEach`):
  `javap -c -p` sobre su clase (tutorial `04-decompile`, lección `06 · bytecode`), pegada y comentada en un
  `STATE-MACHINE.md` junto a este archivo: qué guarda cada campo (`label`, las variables que sobreviven a una
  suspensión), cuántos estados hay (puntos de suspensión + 1) y dónde se reanuda.

[↑ Volver al índice](#índice)

## Pistas

- Empieza por `runMini` + `yieldNow` + `delay` (lo del ⚡ de `internals`): una cola de continuaciones listas y otra de
  dormidas ordenada por instante.
- Un `MiniJob` es una máquina de estados pequeña (activo, terminando, completo, cancelado) con una lista de hijos y de
  continuaciones que esperan su `join`.
- El elemento de contexto: guarda el `MiniJob` actual en el `CoroutineContext` de cada continuación para que `delay` y
  compañía sepan a quién cancelar.
- Para el canal *rendezvous*, piensa en dos colas: emisores esperando y receptores esperando.

[↑ Volver al índice](#índice)

## Fuentes

- [Coroutines guide](https://kotlinlang.org/docs/coroutines-guide.html) y
  [KEEP de corrutinas](https://github.com/Kotlin/KEEP/blob/master/proposals/coroutines.md): el diseño de
  `Continuation` y la transformación CPS.
- El código de [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) (`JobSupport`, `BufferedChannel`):
  para comparar cuando termines, no antes.

[↑ Volver al índice](#índice)
