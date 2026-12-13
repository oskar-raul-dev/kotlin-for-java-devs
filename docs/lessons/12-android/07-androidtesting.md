# 07 · `androidtesting` — Pruebas de Compose, Robolectric

<!-- toc -->
## Índice

- [07 · `androidtesting` — Pruebas de Compose, Robolectric](#07--androidtesting--pruebas-de-compose-robolectric)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Dos *source sets*, dos mundos](#1-dos-source-sets-dos-mundos)
    - [2. Nivel 1: unidad](#2-nivel-1-unidad)
    - [3. Nivel 2: Robolectric](#3-nivel-2-robolectric)
    - [4. Nivel 3: UI de Compose](#4-nivel-3-ui-de-compose)
    - [5. `testTag` y no texto](#5-testtag-y-no-texto)
    - [6. Nivel 4: instrumentadas](#6-nivel-4-instrumentadas)
    - [7. ViewBinding: la migración de `android14`](#7-viewbinding-la-migración-de-android14)
    - [8. La pirámide](#8-la-pirámide)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-android` · **Módulo:** `:androidtesting` · **Paquete:** `dev.raul.oskar.learning.kotlin.androidtesting` · **Caso:** Ambos (el saldo de la app del cliente)
**Enlaces:** [temario](../../Temario.md#12--androidtesting--pruebas-de-compose-robolectric) · [ejercicios](../../../12-android/androidtesting/src/main/kotlin/dev/raul/oskar/learning/kotlin/androidtesting/Exercises.md) · [código](../../../12-android/androidtesting/src/main/kotlin/dev/raul/oskar/learning/kotlin/androidtesting/) · [pruebas en la JVM](../../../12-android/androidtesting/src/test/kotlin/dev/raul/oskar/learning/kotlin/androidtesting/) · [instrumentadas](../../../12-android/androidtesting/src/androidTest/kotlin/dev/raul/oskar/learning/kotlin/androidtesting/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A probar una app Android en los cuatro niveles (unidad en la JVM, Robolectric, UI de Compose e instrumentadas en un
dispositivo), sabiendo qué atrapa cada uno y cuánto cuesta. Sobre la pantalla de saldo de la app del cliente, hecha en
Compose y también con vistas clásicas y ViewBinding (la versión nueva de la pantalla con *synthetics* de `20 · android14`).

[↑ Volver al índice](#índice)

## Teoría

### 1. Dos *source sets*, dos mundos

Un módulo Android tiene dos carpetas de pruebas:

| Carpeta | Corre en | Runner | Tarea |
|---|---|---|---|
| `src/test` | La JVM de tu máquina | JUnit 4 (con Robolectric para lo de Android) | `testDebugUnitTest` |
| `src/androidTest` | Un emulador o teléfono | `AndroidJUnitRunner` | `connectedDebugAndroidTest` |

Las de `src/test` son rápidas y deterministas, y son las que corren siempre (`./gradlew test` en `12-android`); las
instrumentadas son las más reales y las más lentas, y se corren a mano o en CI con un emulador. El `android.jar` con el
que se compila tiene métodos que lanzan `RuntimeException("Stub!")`: en la JVM, el código de Android solo corre con
Robolectric, que lo reemplaza por implementaciones de prueba. → [Fundamentos de pruebas][fundamentals],
[Estrategias][strategies]

[↑ Volver al índice](#índice)

### 2. Nivel 1: unidad

La lógica que no toca Android (el `BalanceViewModel`, los repositorios, las reglas) se prueba en la JVM pura, en
milisegundos (`UnitLevelTest`). La única pieza de Android que aparece es `Dispatchers.Main`, que usa `viewModelScope`:
en la JVM no existe, y sin `Dispatchers.setMain(StandardTestDispatcher())` la prueba falla con "Module with the Main
dispatcher is missing". Son las más numerosas de la pirámide. → [Probar corrutinas en Android][coroutines-test]

[↑ Volver al índice](#índice)

### 3. Nivel 2: Robolectric

Robolectric corre en la JVM lo que necesita Android: Activities, recursos, vistas, el ciclo de vida. `RobolectricLevelTest`
lanza `BalanceViewActivity`, lee el `TextView` por su binding y toca el botón. Es rápido y no necesita emulador, pero **no
es un dispositivo**: medido en `12 · android`, Robolectric niega el permiso `INTERNET` que un teléfono concede al
instalar. Algo que pasa en Robolectric puede fallar en un dispositivo, y al revés. → [Robolectric][robolectric]

[↑ Volver al índice](#índice)

### 4. Nivel 3: UI de Compose

`createComposeRule()` arma una composición; `createAndroidComposeRule<BalanceActivity>()` lanza la Activity entera. Las
pruebas trabajan sobre el árbol de semántica (`onNodeWithTag`, `assertTextEquals`, `performClick`) y **sincronizan
solas**: Compose espera a que la UI quede quieta antes de cada aserción. Lo que no espera es el trabajo propio (una
llamada de red falsa en otro hilo): para eso `waitUntil { condición }`, con tope, nunca `Thread.sleep` (que da pruebas
que fallan de vez en cuando). Corren en Robolectric (aquí) y en el dispositivo (la misma API). → [Probar Compose][compose-testing],
[Hoja de referencia][cheatsheet]

[↑ Volver al índice](#índice)

### 5. `testTag` y no texto

Buscar por texto ata la prueba al idioma: con `@Config(qualifiers = "en")`, "Sin conexión" ya no está y la prueba se
rompe; el `testTag("offline")` sigue ahí (prueba `a test tag survives translation and a text lookup does not`). Para lo
estructural, `testTag`; para lo que el usuario lee, el texto viene del mismo recurso que usa la app.

[↑ Volver al índice](#índice)

### 6. Nivel 4: instrumentadas

`BalanceInstrumentedTest` es la misma prueba de la Activity, pero en un emulador o teléfono: el sistema real, con sus
permisos, su rendimiento y su versión de Android. Se corre con `./gradlew -p 12-android
:androidtesting:connectedDebugAndroidTest` y un emulador arriba (en CI, con aceleración por hardware: sin ella tarda
muchísimo). No forma parte de la validación por defecto. Medido al escribir la lección: el AVD `Medium_Phone_2` de esta
máquina no arranca porque su imagen de sistema está incompleta; hace falta instalar la imagen o crear otro AVD desde
Android Studio. → [Pruebas instrumentadas][instrumented]

[↑ Volver al índice](#índice)

### 7. ViewBinding: la migración de `android14`

Los *synthetics* de `kotlin-android-extensions` (`20 · android14`) generaban propiedades para cada id de un layout sin
declarar nada, y fallaban en runtime si el id no estaba en ese layout. ViewBinding genera una clase por layout
(`ActivityBalanceBinding`) con una propiedad tipada por vista con id: `binding.balance`, `binding.refresh`. Se activa con
`buildFeatures { viewBinding = true }` y no usa procesador de anotaciones (ni kapt ni KSP). Medido: el último
`kotlin-android-extensions` publicado es el 2.2.10, así que la versión vieja de la pantalla no se puede compilar con el
Kotlin del curso; la nueva compila en `12-android` y su prueba de Robolectric pasa. → [ViewBinding][viewbinding],
[Migrar de synthetics][viewbinding-migration]

[↑ Volver al índice](#índice)

### 8. La pirámide

Muchas de unidad, bastantes de Robolectric y Compose, pocas instrumentadas. El "cono de helado" (muchas instrumentadas)
es lento, frágil y caro de mantener. Tiempos medidos en esta lección, en la JVM: la de unidad, ~0,05 s; la de
Robolectric con vistas, ~0,1 s; las de Compose con estado a mano, ~0,2 s; la de la Activity entera, ~4,7 s (la primera
carga de Robolectric y Compose). Las instrumentadas suman además el arranque del emulador. → [Estrategias][strategies]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 12-android :androidtesting:testDebugUnitTest            # niveles 1 a 3, en la JVM
./gradlew -p 12-android :androidtesting:connectedDebugAndroidTest    # nivel 4: con un emulador o teléfono conectado
./gradlew -p 12-android :androidtesting:installDebug
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `BalanceViewModel.kt` y `BalanceScreen.kt`: el estado y la pantalla sin `ViewModel`.
2. `BalanceActivity.kt` y `BalanceViewActivity.kt` (con `res/layout/activity_balance.xml`): las dos pantallas.
3. Las pruebas por nivel: `UnitLevelTest`, `RobolectricLevelTest`, `ComposeLevelTest`, `BalanceInstrumentedTest`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `BalanceViewModel.kt` | El estado de la pantalla de saldo | `BalanceUi`, `BalanceViewModel`, `refresh` | `UnitLevelTest` |
| `BalanceScreen.kt` | La pantalla sin estado, con `testTag` | `BalanceScreen` | `ComposeLevelTest` (`each state draws its own node …`, `a test tag survives translation …`) |
| `BalanceActivity.kt` | La app en Compose con su `ViewModel` | `BalanceActivity`, `api`, `ACCOUNT` | `ActivityComposeLevelTest`, `BalanceInstrumentedTest` |
| `BalanceViewActivity.kt` | La misma pantalla con vistas y ViewBinding | `BalanceViewActivity`, `binding` | `RobolectricLevelTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Fundamentos de pruebas][fundamentals], [estrategias][strategies] y [pruebas instrumentadas][instrumented].
- [Robolectric][robolectric] y [probar corrutinas en Android][coroutines-test].
- [Probar Compose][compose-testing] y su [hoja de referencia][cheatsheet].
- [ViewBinding][viewbinding] y [migrar de synthetics][viewbinding-migration].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 5 pruebas en la JVM (unidad, Robolectric y Compose) más 1 instrumentada que compila; 40 ejercicios
  más el ⚡ (6 🎤; B7, tanda 3); 0 resueltos en `practice/`.
- **Falta:** correr la instrumentada en un emulador con su imagen de sistema completa.

[fundamentals]: https://developer.android.com/training/testing/fundamentals
[strategies]: https://developer.android.com/training/testing/fundamentals/strategies
[instrumented]: https://developer.android.com/training/testing/instrumented-tests
[robolectric]: https://developer.android.com/training/testing/local-tests/robolectric
[coroutines-test]: https://developer.android.com/kotlin/coroutines/test
[compose-testing]: https://developer.android.com/develop/ui/compose/testing
[cheatsheet]: https://developer.android.com/develop/ui/compose/testing/testing-cheatsheet
[viewbinding]: https://developer.android.com/topic/libraries/view-binding
[viewbinding-migration]: https://developer.android.com/topic/libraries/view-binding/migration

[↑ Volver al índice](#índice)
