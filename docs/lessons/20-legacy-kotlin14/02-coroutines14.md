# 02 · `coroutines14` — `BroadcastChannel`, `ConflatedBroadcastChannel`

<!-- toc -->
## Índice

- [02 · `coroutines14` — `BroadcastChannel`, `ConflatedBroadcastChannel`](#02--coroutines14--broadcastchannel-conflatedbroadcastchannel)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El problema: un valor o un evento para muchos](#1-el-problema-un-valor-o-un-evento-para-muchos)
    - [2. La API de la época](#2-la-api-de-la-época)
    - [3. `SharedFlow` y `StateFlow`: ya estaban en 1.4](#3-sharedflow-y-stateflow-ya-estaban-en-14)
    - [4. La misma batería contra las dos](#4-la-misma-batería-contra-las-dos)
    - [5. La diferencia que no se puede esconder](#5-la-diferencia-que-no-se-puede-esconder)
    - [6. Qué decidir al migrar a `SharedFlow`](#6-qué-decidir-al-migrar-a-sharedflow)
    - [7. Por qué hoy ni siquiera compila](#7-por-qué-hoy-ni-siquiera-compila)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `20-legacy-kotlin14` (Kotlin 1.4.32, kotlinx-coroutines 1.4.3) · **Paquete:** `dev.raul.oskar.learning.kotlin.coroutines14` · **Caso:** Mercado
**Enlaces:** [temario](../../Temario.md#20--coroutines14--broadcastchannel-conflatedbroadcastchannel) · [ejercicios](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/coroutines14/Exercises.md) · [código](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/coroutines14/) · [pruebas](../../../20-legacy-kotlin14/src/test/kotlin/dev/raul/oskar/learning/kotlin/coroutines14/Coroutines14Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A reconocer las APIs de corrutinas de la época de 1.4 (`BroadcastChannel`, `ConflatedBroadcastChannel`,
`openSubscription`, `broadcastIn`) y a reemplazarlas por `SharedFlow` y `StateFlow` sin cambiar el comportamiento, o
cambiándolo a propósito y con una prueba que lo diga. Requiere `02-coroutines/hotflows`.

[↑ Volver al índice](#índice)

## Teoría

### 1. El problema: un valor o un evento para muchos

Un tablero de precios tiene dos necesidades: **el último valor** (el precio actual de cada ticker, que un suscriptor
nuevo debe ver enseguida) y **eventos** (las alertas, que solo importan a quien está escuchando). Un `Channel` no
sirve para ninguna de las dos: cada elemento lo recibe **un** consumidor. En 2019–2020 la respuesta de
kotlinx-coroutines era `ConflatedBroadcastChannel` para el valor y `BroadcastChannel` para los eventos. En Java el
equivalente sería un `BehaviorSubject` y un `PublishSubject` de RxJava (`03-reactive/rxjava`).

[↑ Volver al índice](#índice)

### 2. La API de la época

`LegacyPriceBoard` (en `PriceBoard.kt`) es el tablero como se escribía con kotlinx-coroutines 1.4.3:

- `ConflatedBroadcastChannel(valorInicial)` guarda el último valor (`.value`) y lo entrega a cada suscriptor nuevo.
- `BroadcastChannel(capacity)` reparte cada elemento a todos los suscriptores **actuales**, con un buffer por
  suscriptor; si uno lento lo llena, `send` **suspende** al publicador.
- Cada lector abre una suscripción con `openSubscription()`, un `ReceiveChannel` que **hay que cancelar** (prueba `a
  subscription from openSubscription stays open until it is cancelled`). Olvidarlo deja la suscripción viva con su
  buffer: una fuga de memoria típica de esas apps.
- `asFlow()` sobre estos canales existía, pero pedía `FlowPreview`; las dos clases pedían `ExperimentalCoroutinesApi`
  (medido en el track).

[↑ Volver al índice](#índice)

### 3. `SharedFlow` y `StateFlow`: ya estaban en 1.4

`SharedFlow` llegó en kotlinx-coroutines 1.4.0 y, junto con `StateFlow`, se declaró estable en esa misma versión
(#2316): en 1.4.3 compilan **sin** opt-in (medido). Es decir, el código de 2020 ya podía migrar en el mismo track, sin subir Kotlin. `ModernPriceBoard` es esa
migración: `MutableStateFlow` para el valor y `MutableSharedFlow(replay = 0, extraBufferCapacity = 16)` para los
eventos. No hay suscripciones que cerrar: la suscripción vive lo que vive el `collect`, y se cancela con su corrutina.
→ [kotlinx.coroutines 1.4.0][release140], [`SharedFlow`][sharedflow]

[↑ Volver al índice](#índice)

### 4. La misma batería contra las dos

`PriceBoard` es una interfaz con las dos implementaciones, y `Coroutines14Test` corre las mismas pruebas sobre las dos:
último precio por ticker, alertas al cruzar un umbral (`crossing`) y alertas perdidas sin suscriptores (un evento
emitido sin nadie escuchando se pierde en los dos modelos). Ese es el método para migrar: **primero la batería contra
lo viejo, después lo nuevo que la pasa**. Las pruebas usan `runBlockingTest`, el tiempo virtual de la época (hoy
`runTest`, desde la 1.6).

[↑ Volver al índice](#índice)

### 5. La diferencia que no se puede esconder

`StateFlow` descarta un valor **igual** (`equals`) al actual; `ConflatedBroadcastChannel` no. Publicar dos veces el
mismo mapa entrega tres valores en el canal (el inicial y los dos) y dos en el `StateFlow` (prueba `the documented
difference …`). Para quien solo muestra el último precio da igual; para quien cuenta actualizaciones, no. Al migrar
hay que decidirlo: aceptar el cambio y documentarlo, o usar un `MutableSharedFlow(replay = 1)`, que no compara.

[↑ Volver al índice](#índice)

### 6. Qué decidir al migrar a `SharedFlow`

La `capacity` de un `BroadcastChannel` se reparte en tres decisiones explícitas de `MutableSharedFlow`:

- **`replay`**: cuántos valores ve un suscriptor que llega tarde (0 para eventos; 1 se parece a un valor actual).
- **`extraBufferCapacity`**: cuánto se acumula para suscriptores lentos antes de aplicar la política.
- **`onBufferOverflow`**: `SUSPEND` (lo que hacía el canal), `DROP_OLDEST` o `DROP_LATEST`.

Con los valores por defecto (`replay = 0`, sin buffer) `tryEmit` devuelve `false` y `emit` suspende hasta que todos
los suscriptores reciben: el `extraBufferCapacity = 16` de `ModernPriceBoard` evita frenar al publicador.

[↑ Volver al índice](#índice)

### 7. Por qué hoy ni siquiera compila

`BroadcastChannel` y su API se deprecaron en kotlinx-coroutines 1.7.0 (#2680), el nivel subió en 1.9.0 (#4197) y en
1.11.0 son deprecación con **error** (medido en B3): `PriceBoard.kt` no compila en `02-coroutines`. Es el patrón de
deprecación de las librerías de Kotlin: aviso, error, oculto. Un servicio que se quedó en 1.4 no puede subir la
librería sin migrar antes estas clases. → [CHANGES.md de kotlinx.coroutines][changes], [issue #2680][issue2680]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./scripts/legacy.sh 14 run -Plesson=coroutines14 --console=plain
./scripts/legacy.sh 14 test --tests '*.coroutines14.*'
cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.coroutines14.*'    # en nativo
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `PriceBoard.kt`: la interfaz, `crossing`, y las dos implementaciones una al lado de la otra.
2. `Coroutines14Test.kt`: la batería común y las dos pruebas que solo aplican a una (la diferencia y la suscripción).
3. `Main.kt`: las dos implementaciones con el feed sintético.
4. Para comparar: `02-coroutines/hotflows` (la misma idea en kotlinx-coroutines 1.11.0).

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PriceBoard.kt` | El tablero de 2020 y su migración detrás de la misma interfaz | `PriceBoard`, `Alert`, `crossing`, `LegacyPriceBoard`, `ModernPriceBoard`, `openPriceSubscription` | `Coroutines14Test` (`both boards keep the last price per ticker`, `both boards raise the same alerts …`, `alerts emitted without subscribers are lost in both`, `the documented difference …`, `a subscription from openSubscription …`) |
| `Main.kt` | Las dos implementaciones con `tickFeed` | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Release 1.4.0 de kotlinx.coroutines][release140]: `SharedFlow`, `shareIn`/`stateIn` y `StateFlow` estable.
- [`SharedFlow`][sharedflow] (API): `replay`, buffer, políticas de desborde y su comparación con `BroadcastChannel`.
- [CHANGES.md][changes]: la deprecación de `BroadcastChannel` en 1.7.0 y su avance en 1.9.0.

**Lecturas**

- [Consider keeping BroadcastChannel in a deprecated state for longer (issue #2680)][issue2680]: la discusión de la
  deprecación, con los casos de uso que quedaban y sus reemplazos.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 5 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de B5.

[release140]: https://github.com/Kotlin/kotlinx.coroutines/releases/tag/1.4.0
[sharedflow]: https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-shared-flow/
[changes]: https://github.com/Kotlin/kotlinx.coroutines/blob/master/CHANGES.md
[issue2680]: https://github.com/Kotlin/kotlinx.coroutines/issues/2680

[↑ Volver al índice](#índice)
