# 02 · `composemp` — Compose Multiplatform: desktop, wasm, iOS

<!-- toc -->
## Índice

- [02 · `composemp` — Compose Multiplatform: desktop, wasm, iOS](#02--composemp--compose-multiplatform-desktop-wasm-ios)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. La UI como función del estado](#1-la-ui-como-función-del-estado)
    - [2. Recomposición y estabilidad](#2-recomposición-y-estabilidad)
    - [3. Estado: `mutableStateOf`, `remember`, `rememberSaveable`](#3-estado-mutablestateof-remember-remembersaveable)
    - [4. Efectos laterales](#4-efectos-laterales)
    - [5. Un código, tres puntos de entrada](#5-un-código-tres-puntos-de-entrada)
    - [6. Recursos tipados](#6-recursos-tipados)
    - [7. Probar la UI en la JVM](#7-probar-la-ui-en-la-jvm)
    - [8. Lo que cuesta cada plataforma](#8-lo-que-cuesta-cada-plataforma)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `11-multiplatform` · **Paquete:** `dev.raul.oskar.learning.kotlin.composemp` · **Caso:** Mercado (el tablero del portafolio)
**Enlaces:** [temario](../../Temario.md#11--composemp--compose-multiplatform-desktop-wasm-ios) · [ejercicios](../../../11-multiplatform/composemp/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/composemp/Exercises.md) · [código](../../../11-multiplatform/composemp/src/) · [pruebas](../../../11-multiplatform/composemp/src/jvmTest/kotlin/dev/raul/oskar/learning/kotlin/composemp/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A construir una interfaz con Compose Multiplatform 1.13.0 que corre en escritorio, en el navegador (Wasm) y en iOS
desde el mismo código, y a entender su modelo: la UI como función del estado, la recomposición, los efectos y la
estabilidad. Sobre el tablero del portafolio del Mercado, probado con `runComposeUiTest` en la JVM.

[↑ Volver al índice](#índice)

## Teoría

### 1. La UI como función del estado

En Swing o JavaFX se arma un árbol de componentes y se lo **modifica**: `label.setText(...)`, `table.fireTableDataChanged()`,
y un `PropertyChangeListener` decide qué repintar. Compose es **declarativo**: una función `@Composable` describe la UI
para un estado dado (`PortfolioScreen(state)`) y, cuando el estado cambia, Compose vuelve a llamar a las funciones que
lo leyeron. No hay objetos de UI que actualizar a mano. El estado del tablero es una clase inmutable
(`PortfolioState`, `RowState`) armada desde las posiciones y un `Flow` de precios (`portfolioStates`); la UI solo lo
dibuja. → [Thinking in Compose][mental]

[↑ Volver al índice](#índice)

### 2. Recomposición y estabilidad

Cuando cambia un estado leído durante la composición, Compose **recompone**: vuelve a ejecutar las funciones que lo
leyeron y **saltea** las que reciben parámetros estables e iguales a los de la vez anterior. Un tipo es estable si
Compose puede confiar en que su `equals` dice la verdad y que no cambia por dentro: tipos primitivos, `String`, clases
inmutables y las marcadas con `@Immutable` o `@Stable`. `RowState` está marcada `@Immutable` y la lista usa
`key = { it.row.symbol }`: al cambiar el precio de NUBE, solo su fila se recompone (prueba `only the row whose state
changed recomposes`, que cuenta con `RecompositionCounter`). Leer el estado en un nivel más alto del necesario recompone
de más (ejercicio 29). El compilador de Compose de Kotlin 2.x activa por defecto el *strong skipping*, que compara por
identidad los parámetros inestables en vez de recomponer siempre (ejercicio 13). → [Lifecycle][lifecycle],
[Stability][stability]

[↑ Volver al índice](#índice)

### 3. Estado: `mutableStateOf`, `remember`, `rememberSaveable`

`mutableStateOf` crea un estado observable; `remember` lo guarda entre recomposiciones. `remember` se pierde cuando la
composición se destruye (en Android, al rotar la pantalla o al recrear la Activity); `rememberSaveable` lo guarda en el
mecanismo de la plataforma (el `Bundle` en Android) y sobrevive. En la lección el estado largo vive en un **ViewModel**
multiplataforma (`PortfolioViewModel`, de lifecycle de JetBrains 2.11.0), que expone un `StateFlow` y la UI lo lee con
`collectAsState()`. → [State][state], [ViewModel en Compose Multiplatform][viewmodel]

[↑ Volver al índice](#índice)

### 4. Efectos laterales

Una función `@Composable` puede correr muchas veces y en cualquier orden: lo que se escribe en su cuerpo (una llamada de
red, un log) corre en **cada** recomposición. Los efectos van en `LaunchedEffect(clave)`, que corre una vez por valor de
la clave (y se cancela si la clave cambia o la función sale de la composición). `PriceLabel` lo demuestra con
`EffectLog`: tras tres cambios de precio, el cuerpo corrió cuatro veces y el `LaunchedEffect`, una (prueba `a side effect
in the body runs on every recomposition - LaunchedEffect once`). Un detalle medido: asignar a un estado el mismo valor
que ya tenía no recompone. → [Side effects][effects]

[↑ Volver al índice](#índice)

### 5. Un código, tres puntos de entrada

Casi todo vive en `commonMain`. Lo que cambia por plataforma es cómo se arranca:

| Plataforma | Punto de entrada | Archivo |
|---|---|---|
| Escritorio (JVM) | `application { Window { App(...) } }` | `jvmMain/Main.kt` |
| Navegador (Wasm) | `ComposeViewport { App(...) }` | `wasmJsMain/Main.kt` + `index.html` |
| iOS | `ComposeUIViewController { App(...) }`, en un *framework* que usa Xcode | `iosMain/MainViewController.kt` |

El dibujo lo hace Skia (Skiko en escritorio y web): Compose Multiplatform no usa los componentes nativos de cada
plataforma, dibuja los suyos. La madurez es distinta por plataforma (escritorio y Android estables; iOS y web más
nuevos). → [Compose Multiplatform][cmp]

[↑ Volver al índice](#índice)

### 6. Recursos tipados

Los textos van en `composeResources/values/strings.xml`; el plugin genera una clase `Res` tipada
(`Res.string.portfolio_title`) que se lee con `stringResource(...)`. Es el equivalente a un `ResourceBundle`, pero con
nombres que el compilador verifica. El paquete de `Res` se fija en el build (`compose.resources { packageOfResClass }`):
sin eso sale del nombre del proyecto Gradle. → [Resources][resources]

[↑ Volver al índice](#índice)

### 7. Probar la UI en la JVM

`runComposeUiTest { setContent { … } }` arma la UI en memoria y permite buscar nodos (`onNodeWithTag`,
`onNodeWithText`), leer su posición (`positionInRoot`) y su texto (`assertTextEquals`), sin ventana. Las pruebas de la
lección cubren el orden por valor de mercado, el total, el resaltado al cambiar un precio y la recomposición. Medido:
el `ViewModel` colecta en `Dispatchers.Main`, que en escritorio es el hilo de Swing; `waitForIdle()` no espera ese
trabajo, y la prueba usa `waitUntil(timeoutMillis = …) { … }` (prueba `a price change highlights its row`). →
[Testing Compose Multiplatform UI][compose-test]

[↑ Volver al índice](#índice)

### 8. Lo que cuesta cada plataforma

**Medido con Compose Multiplatform 1.13.0:** la versión web de producción (`wasmJsBrowserDistribution`) pesa unos 10
MiB: 7,1 MiB del `.wasm` de Skiko, 2,1 MiB del `.wasm` de la app y 0,9 MiB de JavaScript. El *framework* de iOS
(`linkDebugFrameworkIosSimulatorArm64`) enlaza con Kotlin 2.4.21 y Xcode 27.2 en unos dos minutos. La web necesita un
navegador con *Wasm GC* (los actuales; los viejos no sirven).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 11-multiplatform :composemp:run                           # la ventana de escritorio
./gradlew -p 11-multiplatform :composemp:wasmJsBrowserDevelopmentRun   # la versión web (abre el navegador)
./gradlew -p 11-multiplatform :composemp:jvmTest                       # pruebas de UI
./gradlew -p 11-multiplatform :composemp:compileAllTargets             # escritorio, Wasm e iOS compilan
./gradlew -p 11-multiplatform :composemp:linkDebugFrameworkIosSimulatorArm64   # el framework para Xcode
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `PortfolioState.kt`: el estado inmutable, el `Flow` de estados, el feed de precios y el `ViewModel`.
2. `Portfolio.kt`: las funciones `@Composable`, las claves de la lista y el contador de recomposiciones.
3. `Effects.kt`: el efecto en el cuerpo frente a `LaunchedEffect`.
4. Los tres puntos de entrada: `jvmMain/Main.kt`, `wasmJsMain/Main.kt` (con `index.html`) e `iosMain/MainViewController.kt`.
5. `ComposempTest.kt`: una prueba por idea.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PortfolioState.kt` | Estado inmutable, el cambio de precio, el feed como `StateFlow` y el `ViewModel` multiplataforma | `RowState`, `PortfolioState`, `portfolioStates`, `PriceFeed`, `PortfolioViewModel`, `samplePositions`, `samplePrices` | `ComposempTest` (`the view model state follows the price feed`) |
| `Portfolio.kt` | La UI: lista con claves, resaltado, recursos tipados y el contador de recomposiciones | `PortfolioScreen`, `PortfolioRowView`, `App`, `RecompositionCounter` | `ComposempTest` (`rows are ordered by market value and the total adds up`, `a price change highlights its row`, `only the row whose state changed recomposes`) |
| `Effects.kt` | Efecto en el cuerpo frente a `LaunchedEffect` | `PriceLabel`, `EffectLog` | `ComposempTest` (`a side effect in the body runs on every recomposition - LaunchedEffect once`) |
| `jvmMain/Main.kt`, `wasmJsMain/Main.kt`, `iosMain/MainViewController.kt` | Los tres puntos de entrada | `main`, `MainViewController` | `:composemp:compileAllTargets` |
| `composeResources/values/strings.xml` | Los textos de la UI | `portfolio_title`, `total_value` | `ComposempTest` (`rows are ordered …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Compose Multiplatform][cmp] (kotlinlang.org): plataformas, madurez, puntos de entrada.
- [Resources][resources] y [testing Compose Multiplatform UI][compose-test].
- [ViewModel en Compose Multiplatform][viewmodel].
- Android Developers (el modelo es el mismo): [Thinking in Compose][mental], [Lifecycle of composables][lifecycle],
  [State][state], [Side effects][effects] y [Stability][stability].

**Lecturas**

- [Estado de las funciones de WebAssembly][wasm-features] (webassembly.org): qué navegadores soportan Wasm GC.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 5 pruebas de UI en la JVM; los tres targets compilan y el *framework* de iOS enlaza; 40
  ejercicios más el ⚡ (6 🎤; B7, tanda 4); 0 resueltos en `practice/`.
- **Falta:** la app de iOS en Xcode (ejercicio 30 y el ⚡).

[cmp]: https://kotlinlang.org/docs/multiplatform/compose-multiplatform.html
[resources]: https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources.html
[compose-test]: https://kotlinlang.org/docs/multiplatform/compose-test.html
[viewmodel]: https://kotlinlang.org/docs/multiplatform/compose-viewmodel.html
[mental]: https://developer.android.com/develop/ui/compose/mental-model
[lifecycle]: https://developer.android.com/develop/ui/compose/lifecycle
[state]: https://developer.android.com/develop/ui/compose/state
[effects]: https://developer.android.com/develop/ui/compose/side-effects
[stability]: https://developer.android.com/develop/ui/compose/performance/stability
[wasm-features]: https://webassembly.org/features/

[↑ Volver al índice](#índice)
