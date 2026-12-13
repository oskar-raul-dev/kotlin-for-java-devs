# 01 · `language14` — Lo que no existía todavía

<!-- toc -->
## Índice

- [01 · `language14` — Lo que no existía todavía](#01--language14--lo-que-no-existía-todavía)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué un track con el compilador viejo](#1-por-qué-un-track-con-el-compilador-viejo)
    - [2. Lo que 1.4 sí trajo](#2-lo-que-14-sí-trajo)
    - [3. Lo que todavía no existía (y cómo se escribía)](#3-lo-que-todavía-no-existía-y-cómo-se-escribía)
    - [4. Dos niveles de opt-in](#4-dos-niveles-de-opt-in)
    - [5. `inline class`: el antecesor de `value class`](#5-inline-class-el-antecesor-de-value-class)
    - [6. `jvmTarget` 1.6 y el backend viejo](#6-jvmtarget-16-y-el-backend-viejo)
    - [7. Qué cuidar al tocar un servicio en 1.4](#7-qué-cuidar-al-tocar-un-servicio-en-14)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `20-legacy-kotlin14` (Kotlin 1.4.32, Gradle 6.8.3, JDK 11) · **Paquete:** `dev.raul.oskar.learning.kotlin.language14` · **Caso:** Mercado (la mini app de cotizaciones)
**Enlaces:** [temario](../../Temario.md#20--language14--lo-que-no-existía-todavía) · [ejercicios](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/language14/Exercises.md) · [código](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/language14/) · [pruebas](../../../20-legacy-kotlin14/src/test/kotlin/dev/raul/oskar/learning/kotlin/language14/Language14Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A leer y mantener código Kotlin 1.4 (Android de 2019–2021, Spring Boot 2.3–2.4): qué del Kotlin actual todavía no
existía, qué se escribía distinto y qué trampas de build trae la época. Todo corre con el compilador **real** 1.4.32:
cada afirmación de esta guía está medida en el track o con `scripts/version-probes.sh`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué un track con el compilador viejo

Un `kotlinc` 2.4 no compila "como 1.4": rechaza `-language-version` por debajo de 2.0 (lección `compat` del track 19).
Y aunque lo aceptara, no reproduciría el backend JVM viejo ni el `jvmTarget` por defecto. Por eso el track tiene su
propio Gradle (6.8.3, el último 6.x; Gradle 6 no arranca en JDK 16 o más nuevos) y su propio JDK (11, en el contenedor
`k14` o con `sdk env`). La primera prueba (`the track really runs Kotlin 1_4_32`) falla si alguien sube la versión:
el track se estudia tal cual. Tampoco existe `jvmToolchain` (llegó en 1.5.30): el JDK lo pone el entorno. →
[What's new in Kotlin 1.4][whatsnew14]

[↑ Volver al índice](#índice)

### 2. Lo que 1.4 sí trajo

El código de la época ya usa lo que trajo 1.4, y conviene reconocerlo (`New14.kt`, prueba `what 1_4 did bring …`):

- **`fun interface`**: conversión SAM para interfaces de Kotlin (`PriceRule { it > 0 }`); antes solo para las de Java.
- **Coma final** en parámetros y argumentos (`alert`).
- **Argumentos con nombre y posicionales mezclados**, si cada uno está en su posición.
- **`ArrayDeque`** de Kotlin (`Window`) y **`runningFold`**/`scan` (`cumulative`).
- **`maxByOrNull`/`minByOrNull`/`maxOrNull`**: nombres nuevos, porque `max()` y `minBy` devolvían `T?` y se
  deprecaron (medido: "'max(): T?' is deprecated. Use maxOrNull instead"). En 1.7 volvieron, ahora no nulos.
- **La inferencia nueva**, activada por defecto: infiere más casos con lambdas y conversiones SAM.

→ [What's new in Kotlin 1.4][whatsnew14], [Functional (SAM) interfaces][fun-interfaces]

[↑ Volver al índice](#índice)

### 3. Lo que todavía no existía (y cómo se escribía)

La tabla del temario, medida con `kotlinc` 1.4.32 en este track (`Quotes.kt`):

| Hoy (2.4) | En 1.4.32 | Medido |
|---|---|---|
| `fun f(): Result<T>` `[1.5]` | Jerarquía sellada propia (`QuoteResult`) | Error: "'kotlin.Result' cannot be used as a return type" |
| `@JvmInline value class` `[1.5]` | `inline class Cents` | Aviso: "The feature "inline classes" is experimental" |
| `sealed interface` `[1.5]` | `sealed class`, hijas en el mismo archivo | — |
| `lowercase()`, `uppercase()`, `Char.code` `[1.5]` | `toLowerCase()`, `capitalize()`, `toInt()` | Ya existen, pero experimentales: error sin `@OptIn(ExperimentalStdlibApi::class)` |
| `buildList { }` `[1.6]` | El mismo, con `@OptIn(ExperimentalStdlibApi::class)` | Sin el opt-in: error de experimental |
| `data object`, `entries`, `..<` `[1.9]` | `object` con `toString()` a mano, `values()`, `until` | — |

`values()` crea un arreglo nuevo en cada llamada (prueba `values creates a new array on every call`): por eso
`entries` lo reemplazó. `toLowerCase()` dependía del `Locale` por defecto (el problema de la "i" turca); se deprecó en
1.5 y es **error** desde 2.1: el código de 1.4 no compila hoy sin tocarlo. `capitalize()`, deprecado en el mismo
salto, sigue siendo solo un aviso en 2.4 (medido): las deprecaciones no avanzan todas al mismo ritmo. → [Compatibility guide for Kotlin
1.5][compat15]

[↑ Volver al índice](#índice)

### 4. Dos niveles de opt-in

En 1.4 hasta el mecanismo de opt-in era experimental. Usar `buildList` pedía `@OptIn(ExperimentalStdlibApi::class)`, y
ese `@OptIn` daba a su vez el aviso "This class can only be used with the compiler argument
'-Xopt-in=kotlin.RequiresOptIn'" (medido). El build del track agrega esa opción (`freeCompilerArgs`), como hacían los
proyectos de la época. `RequiresOptIn` se estabilizó en 1.7 y la opción pasó a `-opt-in` sin `X`. Al migrar, esas
opciones `-X…` del build son lo primero que rompe o queda obsoleto. → [Opt-in requirements][optin]

[↑ Volver al índice](#índice)

### 5. `inline class`: el antecesor de `value class`

`inline class Cents(val value: Long)` envuelve un `Long` sin crear un objeto en las firmas (prueba `inline class wraps
…`). Era experimental: el *mangling* de los nombres de las funciones que lo reciben (para que Java no las confunda con
las que reciben un `Long`) cambió en 1.4.30, y librerías compiladas con 1.4.0 y 1.4.30 no se entendían entre sí. En
1.5 se estabilizó con otra sintaxis, `@JvmInline value class`, que deja lugar para las *value classes* de Valhalla. →
[Inline value classes][inline-classes]

[↑ Volver al índice](#índice)

### 6. `jvmTarget` 1.6 y el backend viejo

El `jvmTarget` por defecto de 1.4 es **1.6**: el bytecode no usa métodos `default` de interfaz (sus cuerpos van en una
clase `$DefaultImpls`) ni `invokedynamic`. `classFileMajor` lee los bytes 6 y 7 de un `.class` y da **50** (Java 6) en
este track (prueba `default jvmTarget of 1_4 is 1_6 …`); en 1.5 el defecto pasó a 1.8. Además, el backend JVM de 1.4
no es el IR (que pasó a ser el defecto en 1.5): cada lambda es una clase propia y su `toString()` es
`Function1<java.lang.String, java.lang.Integer>` (prueba `a lambda is its own class …`). Con K2 (2.0) son
`invokedynamic`: el track 19 y `01-language/kotlin2` lo miden del otro lado. → [What's new in Kotlin 1.5][whatsnew15]

[↑ Volver al índice](#índice)

### 7. Qué cuidar al tocar un servicio en 1.4

- **No subir "de paso"**: las librerías están fijadas a lo que compila con 1.4 (kotlinx-coroutines 1.4.3 es la última;
  la 1.5.0 ya pide Kotlin 1.5).
- **Las deprecaciones de hoy son errores de mañana**: `toLowerCase()`, `capitalize()`, `max()`. Limpiarlas en el
  propio 1.4 (con `toLowerCase(Locale.ROOT)`, `maxOrNull()`) hace la migración más chica.
- **Los `when` como sentencia sobre un `sealed` sin todas las ramas** compilan sin aviso en 1.4, avisan en 1.6 y fallan
  en 1.7 (`scripts/version-probes.sh sealed-when-statement`).
- **IntelliJ actual y Gradle 6.8**: el track se trabaja por CLI y contenedor; si se abre en el IDE, como proyecto
  aparte con su JDK 11.

La migración por saltos es la lección `migration14`. → [Kotlin evolution principles][evolution]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./scripts/legacy.sh 14                                    # pruebas del track, JDK 11 en el contenedor k14
./scripts/legacy.sh 14 run --console=plain                # Main de language14
cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.language14.*'    # en nativo (JDK 11 de SDKMAN)
VERSIONS="1.4.31 1.5.31 2.4.21" scripts/version-probes.sh result-return value-class lowercase build-list
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Quotes.kt`: la mini app de cotizaciones como en 2020; cada comentario dice cómo se escribe hoy y su etiqueta.
2. `New14.kt`: lo que 1.4 sí trajo.
3. `Bytecode.kt`: el `jvmTarget` y las lambdas, medidos desde dentro.
4. `Language14Test.kt` y `Main.kt` (`./scripts/legacy.sh 14 run`).
5. `build.gradle.kts` del track: sin `jvmToolchain`, la opción `-Xopt-in` y las versiones fijadas.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Quotes.kt` | `Result` que no puede ser retorno, `inline class`, `sealed class`, `values()`, `toLowerCase()`, `toInt()`, `maxByOrNull`, `buildList` con opt-in | `QuoteResult`, `parseQuote`, `Cents`, `Exchange`, `normalizeTicker`, `displayName`, `checksum`, `bestAndWorst`, `quoteLines` | `Language14Test` (`parseQuote returns a sealed result …`, `old string and char API …`, `inline class wraps …`, `maxByOrNull and minByOrNull …`, `buildList needs two opt-ins …`, `values creates a new array …`) |
| `New14.kt` | Lo nuevo de 1.4 | `PriceRule`, `positive`, `alert`, `Window`, `cumulative` | `Language14Test` (`what 1_4 did bring …`) |
| `Bytecode.kt` | `jvmTarget` 1.6 y lambdas como clases | `classFileMajor`, `tickerLength`, `describeLambda` | `Language14Test` (`default jvmTarget of 1_4 is 1_6 …`, `a lambda is its own class …`) |
| `../cases/Market.kt` | Copia mínima del Mercado escrita en 1.4 | `TICKERS`, `REFERENCE_PRICES`, `Tick`, `usd`, `tickFeed` | `Language14Test`, `Coroutines14Test` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [What's new in Kotlin 1.4][whatsnew14] y [1.5][whatsnew15]: lo que trajo cada una.
- [Compatibility guide for Kotlin 1.5][compat15] y [1.6][compat16]: qué se depreca y qué rompe en cada salto.
- [Inline value classes][inline-classes], [Functional (SAM) interfaces][fun-interfaces], [Opt-in requirements][optin].
- [Kotlin evolution principles][evolution]: cómo se depreca algo (aviso → error → oculto).

**Lecturas**

- [Kotlin 1.4 Released with a Focus on Quality and Performance][blog14] (blog de JetBrains, agosto de 2020): el
  anuncio, con la inferencia nueva y el backend IR en alfa.
- En este repo: [`docs/LegacyKotlin.md`](../../LegacyKotlin.md) (las versiones de 1.0 a 2.x y los tres tracks).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de B5.

[whatsnew14]: https://kotlinlang.org/docs/whatsnew14.html
[whatsnew15]: https://kotlinlang.org/docs/whatsnew15.html
[compat15]: https://kotlinlang.org/docs/compatibility-guide-15.html
[compat16]: https://kotlinlang.org/docs/compatibility-guide-16.html
[inline-classes]: https://kotlinlang.org/docs/inline-classes.html
[fun-interfaces]: https://kotlinlang.org/docs/fun-interfaces.html
[optin]: https://kotlinlang.org/docs/opt-in-requirements.html
[evolution]: https://kotlinlang.org/docs/kotlin-evolution-principles.html
[blog14]: https://blog.jetbrains.com/kotlin/2020/08/kotlin-1-4-released-with-a-focus-on-quality-and-performance/

[↑ Volver al índice](#índice)
