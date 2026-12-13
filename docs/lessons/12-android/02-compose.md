# 02 · `compose` — Jetpack Compose

<!-- toc -->
## Índice

- [02 · `compose` — Jetpack Compose](#02--compose--jetpack-compose)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. De vistas imperativas a UI declarativa](#1-de-vistas-imperativas-a-ui-declarativa)
    - [2. Estado y *state hoisting*](#2-estado-y-state-hoisting)
    - [3. Recomposición y salto: estabilidad](#3-recomposición-y-salto-estabilidad)
    - [4. Las tres fases y dónde leer el estado](#4-las-tres-fases-y-dónde-leer-el-estado)
    - [5. Listas perezosas y la `key`](#5-listas-perezosas-y-la-key)
    - [6. Modificadores: el orden importa](#6-modificadores-el-orden-importa)
    - [7. Efectos](#7-efectos)
    - [8. Probar Compose](#8-probar-compose)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-android` · **Módulo:** `:compose` · **Paquete:** `dev.raul.oskar.learning.kotlin.compose` · **Caso:** Mercado (lista de tickers y vela)
**Enlaces:** [temario](../../Temario.md#12--compose--jetpack-compose) · [ejercicios](../../../12-android/compose/src/main/kotlin/dev/raul/oskar/learning/kotlin/compose/Exercises.md) · [código](../../../12-android/compose/src/main/kotlin/dev/raul/oskar/learning/kotlin/compose/) · [pruebas](../../../12-android/compose/src/test/kotlin/dev/raul/oskar/learning/kotlin/compose/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A construir pantallas con Jetpack Compose sobre la lista de tickers del Mercado: funciones componibles sin estado
(*state hoisting*), listas perezosas con clave, modificadores, efectos atados a la composición, y cómo medir que al
cambiar un precio solo se recompone su fila. Con pruebas de UI de Compose que corren en la JVM con Robolectric.

[↑ Volver al índice](#índice)

## Teoría

### 1. De vistas imperativas a UI declarativa

Con las vistas clásicas (XML + `findViewById`, o Swing en Java), la UI es un árbol de objetos que se **modifica**:
`textView.setText(price)`. En Compose, la UI es una **función del estado**: `@Composable fun TickerRow(quote: Quote,
onClick: …)` describe qué mostrar para ese `quote`, y cuando el estado cambia, Compose vuelve a llamar a las funciones
afectadas (recomposición) y actualiza solo lo que cambió. No hay objetos de vista que mantener sincronizados con los
datos. El plugin del compilador (`org.jetbrains.kotlin.plugin.compose`, versionado con Kotlin) transforma las funciones
`@Composable`: les agrega parámetros ocultos y la lógica para saltarse llamadas. → [El modelo mental de Compose][mental]

[↑ Volver al índice](#índice)

### 2. Estado y *state hoisting*

El estado que se lee en una composición (`mutableStateOf`, un `StateFlow` recolectado) es observable: al escribirlo,
Compose programa la recomposición de quien lo leyó. `remember` lo conserva entre recomposiciones; `rememberSaveable`,
además, a la rotación y a la muerte del proceso (`PricesScreen` guarda así el ticker elegido). *State hoisting* es
subir el estado al que lo necesita: `TickerRow` no tiene estado, recibe el `Quote` y avisa el clic con una lambda; así
se puede reusar y probar. La regla: el estado baja como parámetro, los eventos suben como lambdas (flujo
unidireccional, que la lección `architecture` lleva al `ViewModel`). → [Estado][state]

[↑ Volver al índice](#índice)

### 3. Recomposición y salto: estabilidad

Compose se **salta** una función si sus parámetros no cambiaron. Para decidir "no cambió" usa la estabilidad de cada
tipo: un tipo estable (inmutable, con `val` de tipos estables) se compara con `equals`; uno inestable (con `var`, o una
interfaz como `List` de una librería sin marcar) se compara por identidad (`===`) desde *strong skipping*, el modo por
defecto del compilador de Compose en Kotlin 2.x. Medido en la lección:

- `PriceBoard.apply` cambia solo la fila del tick y deja las demás instancias: al cambiar NVDA se recompone solo NVDA
  (prueba `a price change highlights only that row …`).
- `Quote` (con un `BigDecimal`) resultó **estable** para el compilador de Kotlin 2.4.21: recrear todas las filas con los
  mismos datos igual se salta (prueba `a stable row is compared with equals …`).
- `LiveQuote` tiene un `var`: es inestable y una instancia nueva con los mismos datos recompone todas las filas (prueba
  `an unstable row is compared by identity …`).

`Recompositions` cuenta con un `SideEffect` por fila. Detalle medido: su función `Track` lleva
`@NonRestartableComposable`; sin eso, `Track` era saltable por sí misma y no contaba aunque la fila se recompusiera. →
[Estabilidad][stability], [Strong skipping][strongskipping]

[↑ Volver al índice](#índice)

### 4. Las tres fases y dónde leer el estado

Cada frame pasa por composición (qué mostrar), layout (dónde) y dibujo (cómo). Leer un estado en la composición la
repite; leerlo dentro de una lambda de layout o de dibujo (`Modifier.offset { }`, `drawBehind { }`) repite solo esa
fase. Por eso conviene leer el estado lo más abajo posible: si la lista lee el mapa de precios en el padre, cada tick
recompone la pantalla entera (ejercicio 14). → [Fases de Compose][phases], [Buenas prácticas de rendimiento][bestpractices]

[↑ Volver al índice](#índice)

### 5. Listas perezosas y la `key`

`LazyColumn` compone solo lo visible (el `RecyclerView` sin adaptador). `items(quotes, key = { it.ticker })` le dice qué
fila es cuál. Sin clave, las filas se identifican por **posición**: al invertir la lista, la estrella de favorito
marcada en AAPL queda en la posición 0, que ahora es GOOG (prueba `without keys, row state sticks to the position …`);
con clave, sigue a AAPL. La clave también hace que las animaciones de reordenamiento y el salto de filas funcionen. Las
claves tienen que ser únicas: repetidas, lanza. → [Listas][lists]

[↑ Volver al índice](#índice)

### 6. Modificadores: el orden importa

Un `Modifier` es una cadena donde cada eslabón envuelve a lo que sigue. `size(100.dp).padding(10.dp)` mide 100 con el
relleno adentro; `padding(10.dp).size(100.dp)` mide 120, con el relleno afuera (prueba `modifier order changes the
size`, que mide con `getBoundsInRoot`). Lo mismo con `background` antes o después de `padding` (qué área se pinta) y con
`clickable` (qué área responde). → [Modificadores][modifiers]

[↑ Volver al índice](#índice)

### 7. Efectos

Una función componible debe ser rápida y sin efectos secundarios: puede correr muchas veces, en cualquier orden. Lo que
tiene que pasar "una vez" va en un efecto:

- `LaunchedEffect(clave) { … }` lanza una corrutina atada a la composición; se cancela al salir y **se reinicia si cambia
  la clave**. `CandleDetail` usa el ticker como clave; con `Unit`, correría una sola vez y quedaría mostrando el ticker
  anterior (pruebas `LaunchedEffect keyed by Unit keeps the old ticker` y `… restarts when it changes`).
- `rememberCoroutineScope()` para corrutinas que nacen de un evento (un clic).
- `SideEffect` corre después de cada composición exitosa (lo usa `Recompositions`); `DisposableEffect` limpia al salir.

Un cálculo caro en la composición se repite en cada recomposición; `remember(clave) { … }` lo guarda mientras la clave
no cambie (`Summary`: una llamada con `remember`, cuatro sin él). → [Efectos][effects], [Ciclo de vida de los
componibles][compose-lifecycle]

[↑ Volver al índice](#índice)

### 8. Probar Compose

`createComposeRule()` arma una composición de prueba; `onNodeWithTag`, `performClick` y `assertTextEquals` trabajan
sobre el **árbol de semántica**, no sobre píxeles. Compose sincroniza solo: espera a que la UI quede quieta antes de
cada aserción, sin `Thread.sleep`. Dos detalles medidos: una fila `clickable` fusiona la semántica de sus hijos, así que
el texto del precio se busca con `useUnmergedTree = true`; y `testTag` identifica la estructura sin depender del texto
(que cambia al traducir). Estas pruebas corren en la JVM con Robolectric y, sin cambios, en el emulador
(`src/androidTest`). → [Probar Compose][testing]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 12-android :compose:testDebugUnitTest      # pruebas de UI de Compose en Robolectric
./gradlew -p 12-android :compose:installDebug           # la demo con precios en vivo
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `PriceBoard.kt`: el estado de la pantalla sin Compose (`apply`, `Move`, `LiveQuote`).
2. `Screens.kt`: `TickerRow`, `TickerList`, `FavoriteList`, `CandleDetail`, `ModifierOrder`, `Summary`, `PricesScreen`.
3. `Recompositions.kt`: cómo se cuentan las recomposiciones.
4. `ComposeTest.kt`: cada trampa del temario con su prueba.
5. `PricesActivity.kt`: la demo con el feed.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PriceBoard.kt` | Estado inmutable que cambia solo la fila del tick; un tipo inestable para comparar | `PriceBoard`, `Quote`, `Move`, `apply`, `applyCopyingAll`, `moveOf`, `LiveQuote` | `ComposeTest` (`a price change highlights only that row …`, `a stable row is compared with equals …`, `an unstable row is compared by identity …`) |
| `Screens.kt` | Filas sin estado, lista con y sin clave, efectos con clave, orden de modificadores, `remember` | `TickerRow`, `TickerList`, `LiveList`, `FavoriteList`, `CandleDetail`, `ModifierOrder`, `Summary`, `PricesScreen` | `ComposeTest` (`without keys …`, `with keys …`, `clicking a row selects the ticker …`, `LaunchedEffect …`, `modifier order changes the size`, `remember with a key …`, `without remember …`) |
| `Recompositions.kt` | Contador de recomposiciones por fila | `Recompositions`, `Track` | `ComposeTest` (las de recomposición) |
| `PricesActivity.kt` | La demo con precios en vivo | `PricesActivity` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [El modelo mental de Compose][mental], [estado][state] y [ciclo de vida de los componibles][compose-lifecycle].
- [Listas][lists], [modificadores][modifiers] y [efectos][effects].
- [Fases][phases], [estabilidad][stability], [strong skipping][strongskipping] y [buenas prácticas de rendimiento][bestpractices].
- [Probar Compose][testing].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas de UI de Compose (Robolectric); 40 ejercicios más el ⚡ (6 🎤; B7, tanda 1); 0 resueltos
  en `practice/`.
- **Falta:** nada de esta lección.

[mental]: https://developer.android.com/develop/ui/compose/mental-model
[state]: https://developer.android.com/develop/ui/compose/state
[compose-lifecycle]: https://developer.android.com/develop/ui/compose/lifecycle
[lists]: https://developer.android.com/develop/ui/compose/lists
[modifiers]: https://developer.android.com/develop/ui/compose/modifiers
[effects]: https://developer.android.com/develop/ui/compose/side-effects
[phases]: https://developer.android.com/develop/ui/compose/phases
[stability]: https://developer.android.com/develop/ui/compose/performance/stability
[strongskipping]: https://developer.android.com/develop/ui/compose/performance/stability/strongskipping
[bestpractices]: https://developer.android.com/develop/ui/compose/performance/bestpractices
[testing]: https://developer.android.com/develop/ui/compose/testing

[↑ Volver al índice](#índice)
