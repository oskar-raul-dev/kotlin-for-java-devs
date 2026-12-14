# 03 · `android14` — Synthetics y kapt (solo lectura y demo JVM)

<!-- toc -->
## Índice

- [03 · `android14` — Synthetics y kapt (solo lectura y demo JVM)](#03--android14--synthetics-y-kapt-solo-lectura-y-demo-jvm)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué un Android de juguete](#1-por-qué-un-android-de-juguete)
    - [2. Qué eran los synthetics](#2-qué-eran-los-synthetics)
    - [3. Las tres fallas](#3-las-tres-fallas)
    - [4. ViewBinding: el reemplazo](#4-viewbinding-el-reemplazo)
    - [5. kapt y KSP](#5-kapt-y-ksp)
    - [6. `@Parcelize` cambió de plugin](#6-parcelize-cambió-de-plugin)
    - [7. `AsyncTask`: sin ciclo de vida](#7-asynctask-sin-ciclo-de-vida)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `20-legacy-kotlin14` (Kotlin 1.4.32) · **Paquete:** `dev.raul.oskar.learning.kotlin.android14` · **Caso:** Banco (una app vieja de saldo)
**Enlaces:** [temario](../../Temario.md#20--android14--synthetics-y-kapt-solo-lectura-y-demo-jvm) · [ejercicios](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/android14/Exercises.md) · [código](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/android14/) · [fragmentos de 2020](../../../20-legacy-kotlin14/src/main/resources/android14/legacy/) · [pruebas](../../../20-legacy-kotlin14/src/test/kotlin/dev/raul/oskar/learning/kotlin/android14/Android14Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A reconocer en código Android de 2019–2021 los *synthetics* de `kotlin-android-extensions`, kapt y `AsyncTask`, a
saber por qué se reemplazaron (ViewBinding, KSP, corrutinas con ciclo de vida) y a planear la migración pantalla por
pantalla. El track **no compila Android**: lee fragmentos de la época y reproduce sus fallas con un Android de juguete
en la JVM. La app de verdad, y el ⚡, llegan con `12-android` (fase B7).

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué un Android de juguete

Compilar una app necesita el Android Gradle Plugin, el SDK y un emulador (o Robolectric): eso es `12-android`. Lo que
importa aquí es **leer** código de 2020 y entender sus fallas, y para eso alcanza con lo que define `Views.kt`: vistas
con un id entero, un árbol con `findViewById` (búsqueda en profundidad, la primera que coincide) y una clase `R` con un
**solo espacio de ids** para todos los layouts, como la que generaba el build. Los fragmentos de
`src/main/resources/android14/legacy/` son el código de la época tal cual, en `.txt` para que no se compilen.

[↑ Volver al índice](#índice)

### 2. Qué eran los synthetics

Con el plugin `kotlin-android-extensions`, `import kotlinx.android.synthetic.main.activity_balance.*` traía una
propiedad por cada `@+id` del layout (`balance`, `refresh`…). El plugin generaba, para cada `Activity` o `Fragment`,
un caché `HashMap<Int, View>` y un método `_$_findCachedViewById`; en un `Fragment` lo vaciaba en `onDestroyView`.
`Synthetics.kt` lo escribe a mano (`SyntheticHost`, `findCachedViewById`, `clearFindViewByIdCache`) y
`BalanceActivity.kt.txt` muestra cómo se usaba. Comparado con Java de la época (`findViewById` y un cast en cada
pantalla, o Butter Knife), eliminaba mucho código repetido: por eso se usó tanto. → [What's new in Kotlin
1.4.20][whatsnew1420]

[↑ Volver al índice](#índice)

### 3. Las tres fallas

`Android14Test` reproduce las tres fallas típicas de esas apps:

- **Vista nula después de `onDestroyView`**: un `Fragment` en el back stack está vivo, pero su vista no. Un callback
  de red que llega tarde usa `balance` y explota (prueba `after onDestroyView a synthetic view is null …`). Kotlin veía
  la propiedad como no nula, así que no había advertencia.
- **Ids repetidos entre layouts**: `R.id.balance` es el mismo entero en `activity_balance` (un `TextView`) y en
  `item_movement` (un medidor). Importar los synthetics del layout equivocado compila y falla al usarse con
  `ClassCastException` (prueba `ids share one namespace …`).
- **Sin seguridad de tipos**: el tipo venía del layout importado, no del que estaba inflado.

[↑ Volver al índice](#índice)

### 4. ViewBinding: el reemplazo

ViewBinding genera **una clase por layout** (`ActivityBalanceBinding`) con un campo tipado por vista, sacado de **ese**
layout, y busca todas las vistas una vez al inflar (`ActivityBalanceBinding.inflate`). En un `Fragment`, el patrón es
`_binding` nullable, `binding get() = _binding!!` y `_binding = null` en `onDestroyView` (`BindingBalanceFragment`). El
`!!` es aceptable porque solo se usa entre `onCreateView` y `onDestroyView`; para lo que puede llegar tarde, se
comprueba `_binding` (`showBalanceIfAlive`). La migración se hace pantalla por pantalla. → [View binding][viewbinding],
[Migrate from Kotlin synthetics to view binding][vb-migration]

[↑ Volver al índice](#índice)

### 5. kapt y KSP

kapt hace correr los procesadores de anotaciones **de Java** (Room, Dagger) sobre código Kotlin: para eso genera
*stubs* Java de **todo** el módulo y después compila. Es lento y no entiende bien algunos tipos de Kotlin. KSP lee el
modelo de Kotlin directamente, sin *stubs*, y es el reemplazo para Room, Moshi o Hilt (el `build.gradle.txt` de 2020
marca cada línea `kapt`). La lección `06 · ksp` (fase B8) lo ve a fondo. → [kapt][kapt], [KSP][ksp], [Migrate from
kapt to KSP][migrate-ksp]

[↑ Volver al índice](#índice)

### 6. `@Parcelize` cambió de plugin

`@Parcelize` vivía dentro de `kotlin-android-extensions` (`kotlinx.android.parcel.Parcelize`, `Movement.kt.txt`). En
1.4.20 pasó a su propio plugin, `kotlin-parcelize` (`kotlinx.parcelize.Parcelize`), y el resto del plugin viejo, los
synthetics, entró en deprecación. Una app que usaba los dos tenía que cambiar los `import` y el plugin aunque no
tocara las vistas. → [Parcelable implementation generator][parcelize]

[↑ Volver al índice](#índice)

### 7. `AsyncTask`: sin ciclo de vida

`AsyncTask` (deprecado en Android 11) hacía el trabajo en un hilo y entregaba el resultado en el de UI, sin saber nada
del ciclo de vida: después de una rotación entregaba el resultado a una `Activity` destruida y, mientras tanto, la
retenía (la `inner class` guarda una referencia al `this` externo). `Tasks.kt` lo reproduce con ejecutores
inyectados (`LegacyAsyncTask`, `LoadBalanceTask`, prueba `an AsyncTask delivers its result to a destroyed screen`).
El reemplazo son las corrutinas con un *scope* atado al ciclo de vida (`lifecycleScope`,
`viewLifecycleOwner.lifecycleScope`), que se cancelan solas: es la cancelación estructurada de
`02-coroutines/fundamentals`. → [`AsyncTask`][asynctask]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./scripts/legacy.sh 14 run -Plesson=android14 --console=plain
./scripts/legacy.sh 14 test --tests '*.android14.*'
cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.android14.*'    # en nativo
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. Los fragmentos de `src/main/resources/android14/legacy/`: `BalanceActivity.kt.txt`, `BalanceFragment.kt.txt`
   (con su versión migrada en comentarios), `build.gradle.txt` y `Movement.kt.txt`. Cada `⚠️` es un punto de la teoría.
2. `Views.kt` y `Synthetics.kt`: el mecanismo de los synthetics.
3. `ViewBinding.kt` y `Tasks.kt`: el reemplazo y el problema de `AsyncTask`.
4. `Android14Test.kt` y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Views.kt` | Vistas, `findViewById`, un solo espacio de ids, dos layouts que repiten `balance` | `View`, `TextView`, `Button`, `ProgressBar`, `R`, `Layouts` | `Android14Test` (todas) |
| `Synthetics.kt` | Lo que generaba `kotlin-android-extensions`: caché por instancia y propiedades por id | `SyntheticHost`, `findCachedViewById`, `balance`, `refresh`, `progress`, `BalanceFragment` | `Android14Test` (`synthetics find a view by id …`, `after onDestroyView a synthetic view is null …`, `ids share one namespace …`) |
| `ViewBinding.kt` | ViewBinding y el patrón `_binding` | `ActivityBalanceBinding`, `BindingBalanceFragment`, `showBalanceIfAlive` | `Android14Test` (`view binding is typed per layout …`, `binding finds every view once …`) |
| `Tasks.kt` | `AsyncTask` sin ciclo de vida | `LegacyAsyncTask`, `BalanceScreen`, `LoadBalanceTask` | `Android14Test` (`an AsyncTask delivers its result to a destroyed screen`) |
| `resources/android14/legacy/*.txt` | El código de 2020, para leer | — | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [View binding][viewbinding] y [Migrate from Kotlin synthetics to view binding][vb-migration] (Android Developers).
- [What's new in Kotlin 1.4.20][whatsnew1420]: la deprecación de los synthetics y el plugin `kotlin-parcelize`.
- [Parcelable implementation generator][parcelize], [kapt][kapt], [KSP overview][ksp] y [Migrate from kapt to
  KSP][migrate-ksp].
- [`AsyncTask`][asynctask] (referencia de Android, con su nota de deprecación).

**Lecturas**

- En este repo: `02-coroutines/fundamentals` (cancelación estructurada, el reemplazo de `AsyncTask`) y
  `03-reactive/rxjava` (la otra alternativa de la época).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 6 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada: el ⚡ quedó verificado en B7 (la pantalla con ViewBinding compila en `12-android` y pasa en
  Robolectric; la versión con *synthetics* es de lectura, porque no hay `kotlin-android-extensions` para Kotlin 2.4).

[whatsnew1420]: https://kotlinlang.org/docs/whatsnew1420.html
[viewbinding]: https://developer.android.com/topic/libraries/view-binding
[vb-migration]: https://developer.android.com/topic/libraries/view-binding/migration
[parcelize]: https://developer.android.com/kotlin/parcelize
[kapt]: https://kotlinlang.org/docs/kapt.html
[ksp]: https://kotlinlang.org/docs/ksp-overview.html
[migrate-ksp]: https://developer.android.com/build/migrate-to-ksp
[asynctask]: https://developer.android.com/reference/android/os/AsyncTask

[↑ Volver al índice](#índice)
