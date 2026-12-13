# 01 · `kmp` — `expect`/`actual`, source sets, targets

<!-- toc -->
## Índice

- [01 · `kmp` — `expect`/`actual`, source sets, targets](#01--kmp--expectactual-source-sets-targets)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un proyecto, varios compiladores](#1-un-proyecto-varios-compiladores)
    - [2. *Source sets* y la jerarquía por defecto](#2-source-sets-y-la-jerarquía-por-defecto)
    - [3. `expect`/`actual`](#3-expectactual)
    - [4. Preferir interfaces](#4-preferir-interfaces)
    - [5. Lo que la stdlib ya trae](#5-lo-que-la-stdlib-ya-trae)
    - [6. Una prueba, cuatro plataformas](#6-una-prueba-cuatro-plataformas)
    - [7. iOS: Kotlin/Native, Swift y el modelo de memoria](#7-ios-kotlinnative-swift-y-el-modelo-de-memoria)
    - [8. Android con AGP 9](#8-android-con-agp-9)
    - [9. El costo](#9-el-costo)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `11-multiplatform` · **Paquete:** `dev.raul.oskar.learning.kotlin.kmp` · **Caso:** Ambos (el dominio común del Banco y del Mercado)
**Enlaces:** [temario](../../Temario.md#11--kmp--expectactual-source-sets-targets) · [ejercicios](../../../11-multiplatform/kmp/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/kmp/Exercises.md) · [código](../../../11-multiplatform/kmp/src/) · [pruebas](../../../11-multiplatform/kmp/src/commonTest/kotlin/dev/raul/oskar/learning/kotlin/kmp/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A compartir código Kotlin entre JVM, Android, iOS, JavaScript y WebAssembly con Kotlin Multiplatform: cómo se organizan
los *source sets*, qué es `expect`/`actual` y cuándo conviene una interfaz, y qué de la JVM no existe en el código
común. El dominio de los casos (centavos, cuentas `ACC-…`, ticks, libro de órdenes, portafolio) vive en `commonMain` y
sus pruebas corren en cuatro plataformas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un proyecto, varios compiladores

En Java, "multiplataforma" significa la JVM: un `.jar` corre donde haya una JVM. Kotlin tiene **varios compiladores**:
Kotlin/JVM (bytecode), Kotlin/Native (binarios nativos vía LLVM, para iOS y macOS), Kotlin/JS (JavaScript) y Kotlin/Wasm
(WebAssembly). El plugin `kotlin("multiplatform")` compila el mismo código común con cada uno. En `kmp/build.gradle.kts`
cada *target* es una línea: `jvm()`, `android { }`, `iosSimulatorArm64()`, `js { nodejs() }` y `wasmJs { nodejs() }`.
Lo que se comparte es **código fuente**, no binarios: cada target produce su artefacto (un `.jar`, un `.aar`, un
`.klib` y un *framework*, un `.js`, un `.wasm`). → [Get started][start], [Project structure][structure]

[↑ Volver al índice](#índice)

### 2. *Source sets* y la jerarquía por defecto

El código se reparte en *source sets*: `commonMain` (lo que ven todos), `jvmMain`, `androidMain`, `iosMain`, `jsMain` y
`wasmJsMain`, cada uno con su `…Test`. La **jerarquía por defecto** los conecta sola: `iosMain` depende de `appleMain`,
que depende de `nativeMain`, que depende de `commonMain`; agregar `macosArm64()` reusa `appleMain` sin tocar nada
(ejercicio 21). Lo que importa para alguien que viene de Java: en `commonMain` solo existe la **stdlib común** y las
librerías multiplataforma. No hay `java.*`. El `Money` de `01-language` (con `java.math.BigDecimal`) no compila aquí, y
por eso `Cents` guarda centavos en un `Long` dentro de una `value class`, con su redondeo HALF_EVEN escrito a mano y
comparado contra `BigDecimal` en `jvmTest` (prueba `cents agree with BigDecimal half-even on the JVM`). Tampoco hay
`TreeMap`: `OrderBook` mantiene cada lado como una lista ordenada con búsqueda binaria. → [Hierarchical project
structure][hierarchy]

[↑ Volver al índice](#índice)

### 3. `expect`/`actual`

Cuando el código común necesita algo que cada plataforma resuelve distinto, declara un `expect` y cada *source set* de
plataforma da su `actual`. `platformName()` es una función `expect` con cinco `actual` (`Platform.jvm.kt`,
`Platform.android.kt`, `Platform.ios.kt`, `Platform.js.kt`, `Platform.wasmJs.kt`). `NumberStyle` es una **clase**
`expect`: cada `actual` repite el constructor y los miembros, y usa la API de su plataforma (`java.text` en la JVM y
Android, `NSLocale` de Foundation en iOS, `toLocaleString()` del motor en JS y Wasm). Las funciones `expect` son
estables; las clases `expect` siguen en **Beta** en 2.4.21 (sin `-Xexpect-actual-classes` en el build, cada una da un
aviso). → [Expected and actual declarations][expect]

[↑ Volver al índice](#índice)

### 4. Preferir interfaces

`expect class` ata la API a cada plataforma y no se puede reemplazar en una prueba. La alternativa idiomática es una
**interfaz inyectada**: `TimeSource` es una `fun interface` con un `systemTime` que usa `kotlin.time.Clock.System`, y en
las pruebas se pasa un reloj fijo (prueba `an injected time source beats expect class`). Es lo mismo que se hace en Java
con una interfaz y un *bean* por entorno, sin el contenedor. `expect` conviene para funciones pequeñas y estables
(`platformName`); para todo lo que tenga estado o haya que probar con falsos, una interfaz.

[↑ Volver al índice](#índice)

### 5. Lo que la stdlib ya trae

Desde Kotlin 2.3, `kotlin.time.Instant` y `kotlin.time.Clock` están en la stdlib común: `Tick.at` es un `Instant` sin
java.time ni kotlinx-datetime (prueba `kotlin time Instant replaces java time in common code`). Para calendario y zonas
horarias (el día de mercado en Nueva York) hace falta kotlinx-datetime, que se ve en `shared`. Otras ausencias que se
sienten al venir de Java: `String.format` (`Cents.toString` formatea a mano), `Math.multiplyExact`, `TreeMap`,
`BigDecimal`, `ConcurrentHashMap`. → [Time measurement][time]

[↑ Volver al índice](#índice)

### 6. Una prueba, cuatro plataformas

`commonTest` corre en **cada** target: `:kmp:allTests` ejecuta `KmpTest` en la JVM, en el simulador de iOS, en Node como
JavaScript y en Node como Wasm. Una prueba puede pasar en una y fallar en otra por una diferencia de plataforma. Medido
en la lección: `1.0.toString()` es `"1.0"` en la JVM, iOS y Wasm, y `"1"` en JS, porque Kotlin/JS usa el `number` de
JavaScript (prueba `the same test sees a platform difference - Double to String`). También cambian el *locale* por
defecto, la precisión de algunos cálculos de punto flotante y el formato de números. → [Run tests][tests]

[↑ Volver al índice](#índice)

### 7. iOS: Kotlin/Native, Swift y el modelo de memoria

Kotlin/Native compila a código nativo y llama directo a las APIs de Objective-C (`platform.Foundation`,
`platform.UIKit`). Hacia Swift, el código común se publica como *framework* (ver `composemp`). Lo que cambia al cruzar:
una `sealed class` no es un `enum` exhaustivo en Swift, los genéricos se pierden en parte, una función `suspend` llega
como *completion handler* (o `async` en Swift moderno) y una excepción no declarada con `@Throws` termina la app. El
modelo de memoria actual de Kotlin/Native (por defecto desde 1.7.20) tiene un recolector de basura y comparte objetos
entre hilos como en la JVM: el `freeze()` de los ejemplos viejos ya no hace falta. → [Interoperabilidad con Objective-C
y Swift][objc], [Memory manager][memory]

**Medido con Kotlin 2.4.21 y Xcode 27.2:** las pruebas del simulador (`iosSimulatorArm64Test`) y el enlace del
*framework* funcionan, aunque las notas de 2.5 anuncian el soporte "oficial" de Xcode 27. La primera corrida tardó casi
una hora (descarga de Kotlin/Native y de su caché, y el simulador); las siguientes, uno o dos minutos. El enlazador
imprime avisos `could not open …libkotlin…a.o` de la caché de Kotlin/Native que no afectan el resultado.

[↑ Volver al índice](#índice)

### 8. Android con AGP 9

El target Android usa el plugin `com.android.kotlin.multiplatform.library` de AGP 9.5.3, que se configura **dentro** del
bloque `kotlin { android { … } }` (`namespace`, `compileSdk`, `minSdk`), en vez de la combinación clásica de
`com.android.library` + `kotlin("multiplatform")`. AGP 9.5.3 acepta el mismo Gradle 9.9.1 que la raíz del repo, pero
la sección tiene **wrapper propio** y queda fuera del composite (AGP fija qué Gradle acepta). Las pruebas de host del
target Android vienen apagadas (ejercicio 36). → [Android KMP library plugin][agp-kmp]

[↑ Volver al índice](#índice)

### 9. El costo

Cada target suma tiempo de configuración y compilación: Kotlin/Native es el más lento. La sincronización del IDE de un
proyecto multiplataforma también. En el día a día conviene compilar solo los targets que se usan (ejercicio 31).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 11-multiplatform :kmp:allTests          # jvm, iosSimulatorArm64, js y wasmJs (Node)
./gradlew -p 11-multiplatform :kmp:jvmTest            # solo la JVM, la más rápida
./gradlew -p 11-multiplatform :kmp:jvmRun             # la demo en la JVM
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `kmp/build.gradle.kts`: los cinco targets y el bloque `android { }` de AGP 9.
2. `Cents.kt` y `AccountId.kt`: lo que reemplaza a `BigDecimal` y la validación `ACC-…` con mod 97.
3. `Market.kt`: ticks con `kotlin.time.Instant` y el libro de órdenes sin `TreeMap`.
4. `Platform.kt` y los cinco `Platform.<plataforma>.kt`: `expect`/`actual`.
5. `Portfolio.kt`: `TimeSource` (la interfaz que conviene) y las filas del tablero.
6. `KmpTest.kt` (corre en las cuatro plataformas) y `KmpJvmTest.kt` (solo JVM); `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Cents.kt` | Montos en centavos, redondeo HALF_EVEN sin `BigDecimal`, formato sin `String.format` | `Cents`, `basisPoints`, `parse` | `KmpTest` (`cents are exact and round half-even like the base Money`), `KmpJvmTest` (`cents agree with BigDecimal half-even on the JVM`) |
| `AccountId.kt` | La cuenta `ACC-…` con control mod 97 y constructor privado | `AccountId`, `parse`, `of`, `control` | `KmpTest` (`account ids carry an IBAN-like control`) |
| `Market.kt` | Ticks, órdenes y el libro sin `TreeMap` | `TICKERS`, `REFERENCE_PRICES`, `Tick`, `LimitOrder`, `Execution`, `OrderBook`, `Position` | `KmpTest` (`the order book matches by price then time without TreeMap`, `kotlin time Instant replaces java time in common code`) |
| `Portfolio.kt` | La interfaz inyectada, las filas del tablero y un `Double` escrito por cada plataforma | `TimeSource`, `systemTime`, `PortfolioRow`, `portfolioRows`, `describe` | `KmpTest` (`portfolio rows value positions with the last price`, `an injected time source beats expect class`, `the same test sees a platform difference - Double to String`) |
| `Platform.kt` + `Platform.*.kt` | `expect fun` y `expect class` con un `actual` por plataforma | `platformName`, `NumberStyle` | `KmpTest` (`every platform provides its actual`), `KmpJvmTest` (`the JVM actual follows the default locale`) |
| `Main.kt` | El dominio común corriendo en la JVM | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Get started with Kotlin Multiplatform][start] y [project structure][structure]: targets, *source sets* y artefactos.
- [Hierarchical project structure][hierarchy]: la jerarquía por defecto y cómo armar intermedios propios.
- [Expected and actual declarations][expect]: reglas de `expect`/`actual`, `typealias`, el estado Beta de las clases.
- [Run tests][tests]: `allTests`, pruebas por target y en el simulador.
- [Interoperability with Swift/Objective-C][objc] y [Kotlin/Native memory manager][memory].
- [Android KMP library plugin][agp-kmp] (Android Developers): el plugin de AGP 9 para el target Android.
- [Time measurement][time]: `kotlin.time` (y `Instant`/`Clock` en la stdlib).

**Lecturas**

- [What's new in Kotlin 2.5][wn25]: lo que cambia en la próxima versión (Wasm estable, soporte de Xcode 27, Swift export).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (8 comunes que corren en jvm, iosSimulatorArm64, js y wasmJs, más 2 de la JVM); 40
  ejercicios más el ⚡ (6 🎤; B7, tanda 4); 0 resueltos en `practice/`.
- **Falta:** que `12-android` use este dominio (como dice el caso) y el ⚡ (la comprobación de que `commonMain` no
  importa `java.*`).

[start]: https://kotlinlang.org/docs/multiplatform/get-started.html
[structure]: https://kotlinlang.org/docs/multiplatform/multiplatform-discover-project.html
[hierarchy]: https://kotlinlang.org/docs/multiplatform/multiplatform-hierarchy.html
[expect]: https://kotlinlang.org/docs/multiplatform/multiplatform-expect-actual.html
[tests]: https://kotlinlang.org/docs/multiplatform/multiplatform-run-tests.html
[objc]: https://kotlinlang.org/docs/native-objc-interop.html
[memory]: https://kotlinlang.org/docs/native-memory-manager.html
[agp-kmp]: https://developer.android.com/kotlin/multiplatform/plugin
[time]: https://kotlinlang.org/docs/time-measurement.html
[wn25]: https://kotlinlang.org/docs/whatsnew25.html

[↑ Volver al índice](#índice)
