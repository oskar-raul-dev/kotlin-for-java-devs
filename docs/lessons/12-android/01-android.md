# 01 · `android` — Activity, ciclo de vida

<!-- toc -->
## Índice

- [01 · `android` — Activity, ciclo de vida](#01--android--activity-ciclo-de-vida)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. No hay `main`: el sistema manda](#1-no-hay-main-el-sistema-manda)
    - [2. Rotar destruye la pantalla](#2-rotar-destruye-la-pantalla)
    - [3. La muerte del proceso: el `Bundle` vuelve, la memoria no](#3-la-muerte-del-proceso-el-bundle-vuelve-la-memoria-no)
    - [4. `Context` y `Application`](#4-context-y-application)
    - [5. La fuga del `Context`](#5-la-fuga-del-context)
    - [6. El hilo principal y el ANR](#6-el-hilo-principal-y-el-anr)
    - [7. Permisos](#7-permisos)
    - [8. El build: AGP, su Gradle y su Kotlin](#8-el-build-agp-su-gradle-y-su-kotlin)
    - [9. Probar en la JVM con Robolectric](#9-probar-en-la-jvm-con-robolectric)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-android` · **Módulo:** `:android` · **Paquete:** `dev.raul.oskar.learning.kotlin.android` · **Caso:** Ambos (saldo del Banco, ticker del Mercado)
**Enlaces:** [temario](../../Temario.md#12--android--activity-ciclo-de-vida) · [ejercicios](../../../12-android/android/src/main/kotlin/dev/raul/oskar/learning/kotlin/android/Exercises.md) · [código](../../../12-android/android/src/main/kotlin/dev/raul/oskar/learning/kotlin/android/) · [pruebas](../../../12-android/android/src/test/kotlin/dev/raul/oskar/learning/kotlin/android/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Las piezas base de una app Android (Activity, ciclo de vida, `Context`, `Application`, recursos y permisos) y los
problemas que vienen de ellas: la rotación que recrea la pantalla, la muerte del proceso en segundo plano, la fuga de un
`Context` y el trabajo en el hilo principal. Todo probado en la JVM con Robolectric, sin emulador.

[↑ Volver al índice](#índice)

## Teoría

### 1. No hay `main`: el sistema manda

Un servicio Java arranca en `main` y vive lo que el programa quiere. Una app Android no tiene `main` propio: el sistema
crea el proceso, la `Application` y las pantallas (`Activity`) cuando decide, y las destruye cuando necesita memoria o
cuando cambia la configuración. El código reacciona a llamadas del sistema: `onCreate`, `onStart`, `onResume` al
aparecer; `onPause`, `onStop`, `onDestroy` al irse. `LifecycleLog` (un `DefaultLifecycleObserver`) registra ese orden
y la prueba `the system drives the lifecycle …` lo comprueba. Desde Android 10 no hay garantía de que `onDestroy` corra
si el proceso muere: lo que importa guardar se guarda antes (en `onStop` o, mejor, continuamente). →
[El ciclo de vida de una Activity][lifecycle]

[↑ Volver al índice](#índice)

### 2. Rotar destruye la pantalla

Un cambio de configuración (rotación, idioma, tema oscuro, tamaño de ventana) **destruye y recrea** la Activity para
cargar los recursos que correspondan. Lo que estaba en sus campos se pierde: `draftInField` vuelve a `""` tras
`scenario.recreate()`. El `ViewModel` sobrevive, porque su `ViewModelStore` pasa de la instancia vieja a la nueva: la
prueba `rotation recreates the activity …` comprueba que es el mismo objeto y que no volvió a pedir el saldo
(`loads == 1`). Desactivar la recreación con `android:configChanges` existe, pero la guía oficial lo desaconseja como
arreglo general: la app igual tiene que sobrevivir a la muerte del proceso. → [Cambios de configuración][config]

[↑ Volver al índice](#índice)

### 3. La muerte del proceso: el `Bundle` vuelve, la memoria no

Con la app en segundo plano, el sistema puede matar el proceso sin avisar. Cuando el usuario vuelve, Android recrea la
pila de pantallas **desde los `Bundle`** que guardó, no desde la memoria: un `ViewModel` nuevo, vacío. Por eso hay tres
lugares para el estado, que sobreviven a cosas distintas:

| Dónde | Rotación | Muerte del proceso | Para qué |
|---|---|---|---|
| Campo de la Activity, `remember` | ❌ | ❌ | Nada que importe |
| `ViewModel` | ✅ | ❌ | Datos cargados (el saldo) |
| `SavedStateHandle`, `rememberSaveable` | ✅ | ✅ | Lo que el usuario eligió o escribió (el ticker, un borrador) |
| Base local (`androiddata`) | ✅ | ✅ | Datos persistentes |

`AccountViewModel` guarda el ticker con `state[KEY_TICKER]` y lo expone con `getStateFlow`. La prueba `process death
- the saved state comes back …` lo simula con Robolectric: `saveInstanceState(bundle)`, destruir, y una Activity nueva
con `setup(bundle)`. En un dispositivo se reproduce con `adb shell am kill` o con "No conservar actividades". En un
`Bundle` solo caben valores chicos y serializables: un id, no la lista de movimientos. → [Guardar estados de la UI][saving],
[SavedStateHandle][savedstate], [Procesos y ciclo de vida de la app][process]

[↑ Volver al índice](#índice)

### 4. `Context` y `Application`

El `Context` es la puerta a casi todo lo del sistema: recursos (`getString(R.string.balance, …)`), archivos privados,
servicios (`ConnectivityManager`), el `PackageManager`. No hay equivalente en Java de servidor; reemplaza a la vez a
`System.getProperty`, al classpath y a un contenedor. Hay dos tipos que importan: el de una `Activity` (vive lo que vive
la pantalla, con toda su vista) y el de la `Application` (vive lo que el proceso). `BankApp` es la `Application` de la
lección: el lugar para lo que se comparte entre pantallas. → [Recursos][resources]

[↑ Volver al índice](#índice)

### 5. La fuga del `Context`

Guardar una Activity en un singleton la retiene después de destruida, con todo su árbol de vistas, mientras viva el
proceso. En Java es el mismo error de siempre (una referencia estática que nadie suelta), pero en Android el sistema
destruye pantallas en cada rotación, así que la fuga crece sola. `LeakyHolder` la comete y la prueba `keeping an
activity in a singleton …` ve la Activity destruida todavía referenciada; `SafeHolder` guarda `applicationContext`. En
una app real, LeakCanary detecta estas fugas en desarrollo (ejercicio 28).

[↑ Volver al índice](#índice)

### 6. El hilo principal y el ANR

El hilo principal (*main* o *UI thread*) dibuja la pantalla y atiende los toques. Si se bloquea (disco, red, cálculo
largo), la UI se congela y, a los ~5 segundos sin responder a un evento, el sistema muestra un ANR ("la aplicación no
responde"). Android lanza `NetworkOnMainThreadException` si se usa la red desde ahí; para el resto, se usa StrictMode
(ejercicio 21) o una regla propia como `MainThread.requireBackground`. La solución en Kotlin son las corrutinas:
`slowRead` se mueve a `Dispatchers.IO`, y `lifecycleScope`/`viewModelScope` atan las corrutinas a la vida de la pantalla
o del `ViewModel` (se cancelan solas). → [ANR][anr], [Corrutinas con componentes de ciclo de vida][coroutines]

[↑ Volver al índice](#índice)

### 7. Permisos

En un servidor no hay permisos de usuario. En Android, los permisos "normales" (`INTERNET`) se conceden al instalar y
los "peligrosos" (notificaciones desde Android 13, ubicación, cámara) se declaran en `AndroidManifest.xml` **y** se piden
en runtime; el usuario puede negarlos o revocarlos cuando quiera. `Permissions.canNotify` lo comprueba con
`ContextCompat.checkSelfPermission`. Medido: Robolectric no modela la instalación y niega también `INTERNET` hasta que la
prueba lo concede (`shadowOf(app).grantPermissions`): un ejemplo de que lo que pasa en Robolectric no siempre es lo que
pasa en un teléfono. → [Pedir permisos][permissions]

[↑ Volver al índice](#índice)

### 8. El build: AGP, su Gradle y su Kotlin

El Android Gradle Plugin (AGP) fija las versiones de Gradle que acepta; por eso `12-android` está fuera del composite de
la raíz, con su propio wrapper (Gradle 9.9.1, aceptado por AGP 9.5.3). AGP 9 trae **Kotlin integrado**: los módulos no
aplican `org.jetbrains.kotlin.android`. Medido: AGP 9.5.3 depende de KGP 2.2.10, y el plugin de Compose 2.4.21 declarado
en la raíz lo sube a 2.4.21, la versión del curso. La BOM de Compose 2026.12.00 exige compilar contra la API 37.1
(`compileSdk { version = release(37) { minorApiLevel = 1 } }`) aunque `targetSdk` siga en 36: compilar contra una API
más nueva no cambia el comportamiento de la app, `targetSdk` sí. → [Notas de AGP][agp], [Kotlin en AGP][agp-kotlin]

[↑ Volver al índice](#índice)

### 9. Probar en la JVM con Robolectric

Robolectric corre el código de Android en la JVM, sin emulador: crea Activities, mueve su ciclo de vida, infla recursos
y simula rotaciones. Las pruebas son JUnit 4 (`@RunWith(AndroidJUnit4::class)`): Robolectric no corre sobre JUnit 5, así
que `12-android` usa JUnit 4 con las aserciones de `kotlin.test`. Las pruebas instrumentadas (`src/androidTest`) corren
en un emulador o teléfono y son las más reales; la lección `androidtesting` compara los niveles. →
[Robolectric][robolectric-android], [robolectric.org][robolectric]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 12-android :android:testDebugUnitTest      # Robolectric, en la JVM
./gradlew -p 12-android :android:installDebug           # con un emulador o un teléfono conectado
```

El wrapper es el de `12-android` (sección fuera del composite). La primera vez, AGP baja la plataforma de Android que
falte (hace falta el SDK en `~/Library/Android/sdk` o `ANDROID_HOME`, con las licencias aceptadas).

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `build.gradle.kts` de la raíz de `12-android` y el del módulo: AGP, `compileSdk`, Compose, Robolectric.
2. `AndroidManifest.xml`: la `Application`, la Activity de inicio y los permisos.
3. `AccountActivity.kt` y `AccountViewModel.kt`: el estado en sus tres lugares.
4. `LifecycleLog.kt`, `ContextHolders.kt`, `MainThread.kt`, `Permissions.kt`: una trampa cada uno.
5. `AndroidTest.kt`: cada trampa del temario con la prueba que la demuestra.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `AccountActivity.kt` | La pantalla: un campo que se pierde, el `ViewModel` con su fábrica, Compose | `AccountActivity`, `draftInField`, `lifecycleLog`, `viewModel` | `AndroidTest` (`rotation recreates the activity …`, `process death …`) |
| `AccountViewModel.kt` | Estado que sobrevive a la rotación (memoria) y a la muerte del proceso (`SavedStateHandle`) | `AccountViewModel`, `account`, `selectedTicker`, `select`, `loads`, `KEY_TICKER` | `AndroidTest` (`SavedStateHandle restored from a map …`) |
| `LifecycleLog.kt` | El orden de las llamadas del sistema | `LifecycleLog` | `AndroidTest` (`the system drives the lifecycle …`) |
| `BankApp.kt` | La `Application`: lo que vive con el proceso | `BankApp`, `api` | `AndroidTest` (`resources come from the Context …`) |
| `ContextHolders.kt` | La fuga del `Context` y su arreglo | `LeakyHolder`, `SafeHolder` | `AndroidTest` (`keeping an activity in a singleton …`) |
| `MainThread.kt` | El hilo principal y el trabajo lento | `MainThread`, `slowRead` | `AndroidTest` (`slow work belongs off the main thread`) |
| `Permissions.kt` | Permisos normales y peligrosos | `Permissions` | `AndroidTest` (`dangerous permissions are denied …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [El ciclo de vida de una Activity][lifecycle] y [procesos y ciclo de vida de la app][process] (Android Developers).
- [Guardar estados de la UI][saving] y [SavedStateHandle][savedstate]: qué sobrevive a qué.
- [Cambios de configuración][config], [recursos][resources] y [pedir permisos][permissions].
- [ANR][anr] y [corrutinas con componentes de ciclo de vida][coroutines].
- [Notas de AGP][agp] y [Kotlin en AGP][agp-kotlin]: versiones de Gradle, Kotlin integrado.
- [Robolectric en Android Developers][robolectric-android] y [robolectric.org][robolectric].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (Robolectric); 40 ejercicios más el ⚡ (6 🎤; B7, tanda 1); 0 resueltos en `practice/`.
- **Falta:** usar el módulo compartido de `11 · shared` cuando exista (hoy, las copias de `:cases`).

[lifecycle]: https://developer.android.com/guide/components/activities/activity-lifecycle
[process]: https://developer.android.com/guide/components/activities/process-lifecycle
[saving]: https://developer.android.com/topic/libraries/architecture/saving-states
[savedstate]: https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate
[config]: https://developer.android.com/guide/topics/resources/runtime-changes
[resources]: https://developer.android.com/guide/topics/resources/providing-resources
[permissions]: https://developer.android.com/training/permissions/requesting
[anr]: https://developer.android.com/topic/performance/vitals/anr
[coroutines]: https://developer.android.com/topic/libraries/architecture/coroutines
[agp]: https://developer.android.com/build/releases/gradle-plugin
[agp-kotlin]: https://developer.android.com/build/kotlin-support
[robolectric-android]: https://developer.android.com/training/testing/local-tests/robolectric
[robolectric]: https://robolectric.org/

[↑ Volver al índice](#índice)
