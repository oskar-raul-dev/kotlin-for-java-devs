# 03 · `architecture` — ViewModel, `StateFlow`, navegación

<!-- toc -->
## Índice

- [03 · `architecture` — ViewModel, `StateFlow`, navegación](#03--architecture--viewmodel-stateflow-navegación)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Del MVP al flujo unidireccional](#1-del-mvp-al-flujo-unidireccional)
    - [2. El estado como una clase sellada](#2-el-estado-como-una-clase-sellada)
    - [3. `StateFlow` frente a `LiveData`](#3-stateflow-frente-a-livedata)
    - [4. Eventos de una sola vez](#4-eventos-de-una-sola-vez)
    - [5. Probar el `ViewModel` en la JVM](#5-probar-el-viewmodel-en-la-jvm)
    - [6. Navegación con rutas tipadas](#6-navegación-con-rutas-tipadas)
    - [7. Lo que el `ViewModel` no debe tener](#7-lo-que-el-viewmodel-no-debe-tener)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-android` · **Módulo:** `:architecture` · **Paquete:** `dev.raul.oskar.learning.kotlin.architecture` · **Caso:** Banco (cuentas y movimientos)
**Enlaces:** [temario](../../Temario.md#12--architecture--viewmodel-stateflow-navegación) · [ejercicios](../../../12-android/architecture/src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/Exercises.md) · [código](../../../12-android/architecture/src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/) · [pruebas](../../../12-android/architecture/src/test/kotlin/dev/raul/oskar/learning/kotlin/architecture/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A organizar una pantalla Android con flujo de datos unidireccional: un `ViewModel` que expone `StateFlow<UiState>`,
eventos de la vista como funciones, eventos de una sola vez que no se repiten al rotar, y navegación con rutas tipadas.
Con pruebas del `ViewModel` en la JVM (`runTest` y Turbine) y de navegación en Robolectric.

[↑ Volver al índice](#índice)

## Teoría

### 1. Del MVP al flujo unidireccional

En Java/Android clásico, un presentador (MVP) tenía una referencia a la vista y la llamaba (`view.showBalance(…)`): la
vista y el presentador se conocían, y el presentador podía quedar llamando a una vista destruida. El patrón actual
invierte la relación: el `ViewModel` **expone estado** y la vista lo observa; la vista **avisa eventos** llamando
funciones (`retry()`, `refresh()`). El estado baja, los eventos suben y hay una sola fuente de verdad (UDF,
*unidirectional data flow*). El `ViewModel` no conoce la vista ni su `Context`: sobrevive a la rotación (lección
`android`) y se prueba en la JVM sin Android. → [Guía de arquitectura][arch], [Capa de UI][ui-layer], [ViewModel][viewmodel]

[↑ Volver al índice](#índice)

### 2. El estado como una clase sellada

`MovementsUi` es un `sealed interface` con `Loading`, `Content` y `Error`: la vista hace un `when` exhaustivo y no puede
quedar en un estado imposible (cargando y con error a la vez), algo que con tres booleanos sueltos sí pasa. El
`ViewModel` guarda un `MutableStateFlow` privado y expone `StateFlow` con `asStateFlow()`: un envoltorio de solo
lectura que la vista no puede castear de vuelta (prueba `asStateFlow cannot be cast back …`). Exponer el `Mutable…`
(como `LeakyStateViewModel`) deja que la vista cambie el estado por su cuenta y rompe la fuente única.

[↑ Volver al índice](#índice)

### 3. `StateFlow` frente a `LiveData`

`LiveData` fue el observable de Android: sabe del ciclo de vida, pero es de Android (se prueba con trucos) y tiene pocos
operadores. `StateFlow` es Kotlin puro (`02 · hotflows`): siempre tiene valor, compara con `equals` antes de emitir y
trae todos los operadores de `Flow`. Lo que le faltaba, el ciclo de vida, lo pone quien recolecta:
`collectAsStateWithLifecycle()` en Compose (o `repeatOnLifecycle`/`flowWithLifecycle` en vistas) deja de recolectar
cuando la pantalla no se ve. La prueba `collection tied to the lifecycle stops …` lo mide con `TestLifecycleOwner`: en
segundo plano no llegan ticks. `collectAsState()` a secas seguiría recolectando y gastando batería. Detalle medido:
`TestLifecycleOwner` cambia de estado con un `runBlocking` sobre su dispatcher, y con el `StandardTestDispatcher` de
`runTest` se traba; con un `UnconfinedTestDispatcher` sobre el mismo reloj, no. → [StateFlow y SharedFlow][stateflow]

[↑ Volver al índice](#índice)

### 4. Eventos de una sola vez

Un aviso ("Sin conexión: se muestran los datos anteriores") o una navegación pasan una vez. Guardados como **estado**
(`MessageAsStateViewModel`), se repiten: al rotar, la vista nueva lee el estado y vuelve a mostrar el aviso (prueba `a
one-time message stored as state comes back …`). Dos formas de evitarlo:

- un `Channel` expuesto con `receiveAsFlow()` (`MovementsViewModel.events`): cada evento lo recibe un colector, una vez;
- el estado con un campo que la vista **confirma** (`onMessageShown()`), que es lo que recomienda hoy la guía oficial
  porque no pierde eventos si nadie está escuchando.

→ [Eventos de UI][ui-events]

[↑ Volver al índice](#índice)

### 5. Probar el `ViewModel` en la JVM

`viewModelScope` corre en `Dispatchers.Main`, que en la JVM no existe. `MainDispatcherRule` lo reemplaza por un
`StandardTestDispatcher` (con `Dispatchers.setMain`) y `runTest` usa el mismo reloj virtual. Turbine (`flow.test { }`)
deja leer la secuencia exacta de estados (`awaitItem()`), comprobar que no llega nada más (`expectNoEvents()`) y falla
si algo queda sin consumir. Las pruebas de la lección revisan la secuencia `Loading → Content`, el error sin red y el
reintento, y el refresco fallido que conserva el contenido y manda un evento. → [Probar corrutinas en
Android][coroutines-test], [Turbine][turbine]

[↑ Volver al índice](#índice)

### 6. Navegación con rutas tipadas

Navigation Compose 2.10 usa rutas **tipadas**: cada destino es una clase `@Serializable` (`AccountsRoute`,
`MovementsRoute(accountId)`) y los argumentos son sus propiedades, leídos con `entry.toRoute<MovementsRoute>()`. Antes
eran cadenas con plantillas (`"movements/{id}"`) sin chequeo del compilador. Cada entrada de la pila tiene su propio
`ViewModelStore`: el `ViewModel` de los movimientos vive mientras su entrada esté en la pila. Los argumentos viajan en un
`Bundle` (muerte del proceso incluida), así que se pasan ids, no objetos: el `Bundle` tiene un límite de tamaño. La prueba
`NavigationTest` usa `TestNavHostController` para ver la pila: tocar una cuenta navega con el argumento tipado y volver
la saca. → [Navegación con tipos][nav-types], [Probar la navegación][nav-testing]

[↑ Volver al índice](#índice)

### 7. Lo que el `ViewModel` no debe tener

- **El `Context` de una `Activity`:** el `ViewModel` vive más que la Activity (sobrevive a la rotación), así que la
  retendría (fuga). Si hace falta un `Context`, el de la `Application` (o mejor, inyectar lo que se necesita: `di`).
- **Referencias a la vista** (callbacks, `View`): mismo problema.
- **Estado duplicado:** si el saldo vive en el repositorio, el `ViewModel` lo observa, no lo copia.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 12-android :architecture:testDebugUnitTest
./gradlew -p 12-android :architecture:installDebug
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `MovementsViewModel.kt`: el estado sellado, el `Channel` de eventos y las funciones que llama la vista.
2. `Traps.kt`: las dos trampas del temario como código.
3. `Navigation.kt`: las rutas tipadas, el grafo y la pantalla.
4. `MainDispatcherRule.kt`, `ArchitectureTest.kt` y `NavigationTest.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `MovementsViewModel.kt` | UDF: estado sellado en `StateFlow`, eventos de una vez por `Channel` | `MovementsUi`, `MovementsEvent`, `MovementsViewModel`, `ui`, `events`, `retry`, `refresh` | `ArchitectureTest` (`the state goes Loading then Content …`, `offline gives Error and retry recovers`, `a failed refresh keeps the content …`) |
| `Traps.kt` | El `MutableStateFlow` expuesto y el aviso guardado como estado | `LeakyStateViewModel`, `MessageAsStateViewModel` | `ArchitectureTest` (`asStateFlow cannot be cast back …`, `a one-time message stored as state …`) |
| `Navigation.kt` | Rutas tipadas, `NavHost`, `ViewModel` por destino, `collectAsStateWithLifecycle` | `AccountsRoute`, `MovementsRoute`, `BankNavHost`, `MovementsScreen` | `NavigationTest` |
| `MainDispatcherRule.kt` (pruebas) | `Dispatchers.Main` reemplazado en la JVM | `MainDispatcherRule` | todas las de `ArchitectureTest` |
| `MainActivity.kt` | La demo con latencia | `MainActivity` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Guía de arquitectura][arch], [capa de UI][ui-layer], [eventos de UI][ui-events] y [ViewModel][viewmodel].
- [StateFlow y SharedFlow][stateflow] y [probar corrutinas en Android][coroutines-test].
- [Navegación con tipos][nav-types] y [probar la navegación][nav-testing].

**Lecturas**

- [Turbine][turbine] (Cash App): la librería de pruebas de `Flow`.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas (6 del `ViewModel` en la JVM y 1 de navegación en Robolectric); 40 ejercicios más el ⚡
  (6 🎤; B7, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[arch]: https://developer.android.com/topic/architecture
[ui-layer]: https://developer.android.com/topic/architecture/ui-layer
[ui-events]: https://developer.android.com/topic/architecture/ui-layer/events
[viewmodel]: https://developer.android.com/topic/libraries/architecture/viewmodel
[stateflow]: https://developer.android.com/kotlin/flow/stateflow-and-sharedflow
[coroutines-test]: https://developer.android.com/kotlin/coroutines/test
[nav-types]: https://developer.android.com/guide/navigation/design/type-safety
[nav-testing]: https://developer.android.com/guide/navigation/testing
[turbine]: https://github.com/cashapp/turbine

[↑ Volver al índice](#índice)
