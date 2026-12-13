# 16 · `kotlin2` — Lo de 2.0 a 2.4, con su etiqueta

<!-- toc -->
## Índice

- [16 · `kotlin2` — Lo de 2.0 a 2.4, con su etiqueta](#16--kotlin2--lo-de-20-a-24-con-su-etiqueta)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. K2 es otro compilador](#1-k2-es-otro-compilador)
    - [2. Smart casts nuevos `[2.0]`](#2-smart-casts-nuevos-20)
    - [3. `when` con guardas `[2.2]` y exhaustividad por flujo de datos `[2.3]`](#3-when-con-guardas-22-y-exhaustividad-por-flujo-de-datos-23)
    - [4. La stdlib de 2.x: `Uuid`, `Instant`, `Clock`, hexadecimal y Base64](#4-la-stdlib-de-2x-uuid-instant-clock-hexadecimal-y-base64)
    - [5. Opt-in para implementar `[2.1]` y `enumEntries` `[2.0]`](#5-opt-in-para-implementar-21-y-enumentries-20)
    - [6. Lo de 2.4: *context parameters* y *explicit backing fields*](#6-lo-de-24-context-parameters-y-explicit-backing-fields)
    - [7. Cambios que se notan sin tocar el código](#7-cambios-que-se-notan-sin-tocar-el-código)
    - [8. Cómo se miden las etiquetas](#8-cómo-se-miden-las-etiquetas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.kotlin2` · **Caso:** Ambos
**Enlaces:** [temario](../../Temario.md#01--kotlin2--lo-de-20-a-24-con-su-etiqueta) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotlin2/Exercises.md) · [código](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotlin2/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/kotlin2/Kotlin2Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-25.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué trajo cada versión de 2.0 a 2.4 (lenguaje, stdlib y compilador), qué cambió al pasar de K1 a K2 y cómo se nota en
código que se migra. Cada construcción lleva su etiqueta **medida**: `scripts/version-probes.sh` la compila con cada
`kotlinc` instalado, y cada prueba lleva la etiqueta en el nombre (`2_2 …`: la JVM no admite puntos en un nombre de
método).

[↑ Volver al índice](#índice)

## Teoría

### 1. K2 es otro compilador

Kotlin 2.0 no es 1.9 con cambios: el *frontend* se reescribió (K2, sobre un árbol intermedio llamado FIR). Compila más
rápido y su análisis de flujo es más fino, así que infiere cosas que K1 no podía, y también marca cosas que K1 dejaba
pasar. Las notas de la migración de este repo ([`k2-notes.md`][k2-notes]) muestran tres avisos nuevos en código que
compilaba sin avisos con 1.9.22 (un `!!` innecesario después de un `assertNotNull` con contrato, entre otros). La regla
para migrar: primero el plugin y el compilador, después leer los avisos nuevos uno por uno, después buscar los cambios
de comportamiento (las secciones 6 y 7). → [K2 compiler migration guide][k2-guide], [What's new in Kotlin 2.0.0][whatsnew20]

[↑ Volver al índice](#índice)

### 2. Smart casts nuevos `[2.0]`

Los cuatro de `SmartCasts.kt`, medidos con `scripts/version-probes.sh` (`no` en 1.9.22, `ok` desde 2.0.21; `2_0 K2 smart
casts that K1 rejected`):

- **Supertipo común con `||`:** `if (x is Trade || x is Quote) x.ticker` (`tickerOf`). K1: "unresolved reference".
- **Desde un `val` booleano:** `val isTrade = event is Trade; if (isTrade) event.price` (`priceOf`).
- **Propiedad de tipo función:** `if (onTrade != null) onTrade(trade)` (`TradeFeed`); K1 pedía `?.invoke()`.
- **Variable asignada en una lambda `inline`:** después de `run { ticker = … }`, `ticker.length` (`lastTicker`); K1:
  "captured by a changing closure".

En Java 21 el equivalente más cercano es el *pattern matching* (`if (x instanceof Trade t)`), que siempre declara una
variable nueva; Kotlin reusa la misma.

[↑ Volver al índice](#índice)

### 3. `when` con guardas `[2.2]` y exhaustividad por flujo de datos `[2.3]`

`is Trade if event.quantity >= 1_000 ->` es el `case Trade t when t.quantity() >= 1000 ->` de Java 21 (`describe`). La
condición ve el smart cast. Una rama con guarda **no** cuenta para la exhaustividad: cada tipo de la jerarquía sellada
lleva además su rama sin guarda. En 2.0 y 2.1 pedía `-Xwhen-guards` (medido). En 2.3 llegó lo inverso: el compilador
recuerda lo que un `return` anterior descartó, y en `side` el `when` sin la rama `Halt` ni `else` compila; en 2.2 daba
"'when' expression must be exhaustive" (medido con la prueba nueva del script, `when-dataflow-exhaustive`; `2_2 a
guard adds a condition to a when branch`, `2_3 when is exhaustive after an early return`). → [Guard conditions in
when][guards], [What's new in Kotlin 2.3.0][whatsnew23]

[↑ Volver al índice](#índice)

### 4. La stdlib de 2.x: `Uuid`, `Instant`, `Clock`, hexadecimal y Base64

Lo que antes era de `java.util` y `java.time` ahora existe en la stdlib, y por eso sirve en multiplataforma:

- **`kotlin.uuid.Uuid` `[2.4]`:** la clave de idempotencia de `IdempotencyRegistry`; `toJavaUuid`/`toKotlinUuid`
  convierten. Hasta 2.3 pedía `@OptIn(ExperimentalUuidApi::class)` (medido).
- **`kotlin.time.Instant` y `Clock` `[2.3]`:** el `epochMillis` de un `Tick` como instante (`instant`), y un `Clock`
  inyectado para probar sin esperar (`isStale` con un reloj fijo). Las zonas horarias siguen en `kotlinx-datetime`.
- **`toHexString()` y `Base64` `[2.2]`:** la huella SHA-256 de un extracto (`statementDigest`).

`2_4 Uuid keys an idempotent transfer`, `2_3 Instant and Clock from the stdlib` y `2_2 hex and Base64 in the stdlib` lo
prueban. → [`Uuid`][uuid], [`Instant`][instant]

[↑ Volver al índice](#índice)

### 5. Opt-in para implementar `[2.1]` y `enumEntries` `[2.0]`

`@SubclassOptInRequired(LedgerInternals::class)` sobre `PostingRule` hace que usar la interfaz sea libre e
implementarla pida el opt-in: sin `@OptIn`, "this class or interface requires opt-in to be implemented" (medido). Sirve
para APIs que se pueden llamar pero cuyo contrato de implementación todavía cambia. En 2.0 pedía además
`@ExperimentalSubclassOptIn`. `enumEntries<E>()` da las constantes de un enum genérico (`parseEnum`), sin `values()`
(que crea un arreglo nuevo en cada llamada) ni reflexión. → [Opt-in requirements][optin]

[↑ Volver al índice](#índice)

### 6. Lo de 2.4: *context parameters* y *explicit backing fields*

Son las dos novedades de lenguaje de 2.4, y las dos pedían `-X…` hasta 2.3 (medido). Las lecciones `dsl` y
`delegation` las ven a fondo; aquí van juntas en `QuoteBook` (`2_4 explicit backing field and context parameter
together`): `quotes` es una `MutableList` dentro y una `List` afuera, y `add` pide un `EventLog` en el contexto. Los
*context receivers* sin nombre (`context(EventLog)`), experimentales desde 1.6.20, se **retiraron** `[rm 2.4]`: en 2.4
dan "context parameters must be named", así que el código que los usaba con su opción hay que migrarlo. → [What's new
in Kotlin 2.4.0][whatsnew24]

[↑ Volver al índice](#índice)

### 7. Cambios que se notan sin tocar el código

Tres cambios de 2.x no piden escribir nada nuevo, pero cambian lo que pasa:

- **Lambdas con `invokedynamic` `[2.0]`:** como en Java, sin una clase por lambda. El `toString()` pasó de
  `Function0<kotlin.Unit>` a `…$$Lambda/0x…@…`, y cualquier log o prueba que comparara ese texto se rompe (el track 19
  lo fija en `Legacy19SmokeTest`). `@JvmSerializableLambda` vuelve a generar una clase para una lambda (es
  `Serializable`, y su `toString()` vuelve a ser `Function0<kotlin.Unit>` en este módulo); para todo el módulo existe
  `-Xlambdas=class` (`2_0 lambdas use invokedynamic and changed their toString`).
- **JSpecify como error `[2.1]`:** lección `interop`.
- **Métodos `default` en interfaces `[2.2]`:** lección `interop`.

Además, un `kotlinc` 2.4 rechaza `-language-version 1.9` (tutorial `cli`): para compilar como 1.9 hace falta el
compilador de 1.9, que es lo que hacen los tracks legacy.

[↑ Volver al índice](#índice)

### 8. Cómo se miden las etiquetas

`scripts/version-probes.sh` tiene una línea por construcción (nombre y código de una línea) y la compila con cada
`kotlinc` de SDKMAN, de 1.4.31 a 2.4.21. Clasifica el resultado en `ok`, `exp` (pide una opción u opt-in), `dep`,
`dep!` y `no`; `VERBOSE=1` muestra el primer error. Esta lección le agregó cuatro (`smartcast-bool-val`,
`smartcast-fun-property`, `smartcast-inline-lambda` y `when-dataflow-exhaustive`), y sus filas están en la
[referencia medida][reference]. Una etiqueta `[2.2]` quiere decir "estable en 2.2.21 y no en la versión anterior
medida", no una fecha de la documentación. → [Kotlin evolution principles][evolution]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=kotlin2
./gradlew -p 01-language test --tests '*.kotlin2.*'
scripts/version-probes.sh guard when-dataflow-exhaustive smartcast-or uuid    # las etiquetas, con cada kotlinc
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `SmartCasts.kt`: los cuatro smart casts de K2, y después `Guards.kt` (`describe`, `side`).
2. `Stdlib.kt`: `IdempotencyRegistry` con `Uuid`, `instant` e `isStale` con `Instant` y `Clock`, `statementDigest`,
   `parseEnum`.
3. `OptIn.kt` (`@SubclassOptInRequired`), `Book.kt` (lo de 2.4) y `Lambdas.kt`.
4. `Kotlin2Test.kt` (una prueba por etiqueta) y `Main.kt`. Después, `scripts/version-probes.sh` con los nombres de la
   sección 8.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Guards.kt` | Guardas en `when` `[2.2]`, exhaustividad por flujo de datos `[2.3]` | `describe`, `side` | `Kotlin2Test` (`2_2 a guard adds a condition to a when branch`, `2_3 when is exhaustive after an early return`) |
| `SmartCasts.kt` | Los smart casts nuevos de K2 `[2.0]` | `tickerOf`, `priceOf`, `TradeFeed`, `lastTicker` | `Kotlin2Test` (`2_0 K2 smart casts that K1 rejected`) |
| `Stdlib.kt` | `Uuid` `[2.4]`, `Instant` y `Clock` `[2.3]`, hexadecimal y Base64 `[2.2]`, `enumEntries` `[2.0]` | `IdempotencyRegistry`, `instant`, `isStale`, `statementDigest`, `parseEnum`, `parseSide` | `Kotlin2Test` (`2_4 Uuid keys an idempotent transfer`, `2_3 Instant and Clock from the stdlib`, `2_2 hex and Base64 in the stdlib`, `2_0 enumEntries works on a generic enum`) |
| `OptIn.kt` | `@SubclassOptInRequired` `[2.1]` | `LedgerInternals`, `PostingRule`, `RoundToCents`, `applyAll` | `Kotlin2Test` (`2_1 SubclassOptInRequired guards implementations only`) |
| `Book.kt` | Campo de respaldo explícito y parámetro de contexto `[2.4]` | `EventLog`, `QuoteBook` | `Kotlin2Test` (`2_4 explicit backing field and context parameter together`) |
| `Lambdas.kt` | Lambdas con `invokedynamic` `[2.0]` y `@JvmSerializableLambda` | `describeLambda`, `serializableTask`, `plainTask` | `Kotlin2Test` (`2_0 lambdas use invokedynamic and changed their toString`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- Las notas de cada versión: [2.0.0][whatsnew20], [2.1.0][whatsnew21], [2.2.0][whatsnew22], [2.3.0][whatsnew23] y
  [2.4.0][whatsnew24].
- [K2 compiler migration guide][k2-guide]: los cambios de comportamiento de K2, con ejemplos.
- [Guard conditions in when][guards], [Opt-in requirements][optin], y la API de [`Uuid`][uuid] e [`Instant`][instant].
- [Kotlin evolution principles][evolution]: qué significan *experimental*, *beta* y *stable*, y cómo se deprecia algo.

**Lecturas**

- [Celebrating Kotlin 2.0: Fast, Smart, and Multiplatform][blog20] (blog de JetBrains, mayo de 2024): qué cambió con K2
  y los números de velocidad de compilación.
- En este repo: [`k2-notes.md`][k2-notes] (la migración real de 1.9.22 a 2.4.21) y la [referencia medida][reference].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas; 40 ejercicios más el ⚡ (6 🎤; B4, tanda 3); 4 construcciones nuevas en
  `scripts/version-probes.sh`; 0 resueltos en `practice/`.
- **Falta:** nada de B4.

[k2-notes]: ../../../22-legacy-kotlin19/docs/k2-notes.md
[reference]: ../../archive/Temario-Plan.md#referencia-de-versiones-medida
[k2-guide]: https://kotlinlang.org/docs/k2-compiler-migration-guide.html
[whatsnew20]: https://kotlinlang.org/docs/whatsnew20.html
[whatsnew21]: https://kotlinlang.org/docs/whatsnew21.html
[whatsnew22]: https://kotlinlang.org/docs/whatsnew22.html
[whatsnew23]: https://kotlinlang.org/docs/whatsnew23.html
[whatsnew24]: https://kotlinlang.org/docs/whatsnew24.html
[guards]: https://kotlinlang.org/docs/control-flow.html#guard-conditions-in-when-expressions
[optin]: https://kotlinlang.org/docs/opt-in-requirements.html
[uuid]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.uuid/-uuid/
[instant]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.time/-instant/
[evolution]: https://kotlinlang.org/docs/kotlin-evolution-principles.html
[blog20]: https://blog.jetbrains.com/kotlin/2024/05/celebrating-kotlin-2-0-fast-smart-and-multiplatform/

[↑ Volver al índice](#índice)
