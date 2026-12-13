# 07 · `functional` — Funciones, lambdas, scope functions, pipelines

<!-- toc -->
## Índice

- [07 · `functional` — Funciones, lambdas, scope functions, pipelines](#07--functional--funciones-lambdas-scope-functions-pipelines)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Tipos función en vez de interfaces funcionales](#1-tipos-función-en-vez-de-interfaces-funcionales)
    - [2. Las lambdas capturan variables, también las `var`](#2-las-lambdas-capturan-variables-también-las-var)
    - [3. `inline`: por qué `map` y `filter` no cuestan una lambda](#3-inline-por-qué-map-y-filter-no-cuestan-una-lambda)
    - [4. Colecciones ansiosas, `Sequence` perezosa, `Stream` de Java](#4-colecciones-ansiosas-sequence-perezosa-stream-de-java)
    - [5. `fold`: estado acumulado sin `var`](#5-fold-estado-acumulado-sin-var)
    - [6. Scope functions: cuál devuelve qué](#6-scope-functions-cuál-devuelve-qué)
    - [7. Referencias a funciones, propiedades y constructores](#7-referencias-a-funciones-propiedades-y-constructores)
    - [8. Lambdas con receptor: la base de los builders](#8-lambdas-con-receptor-la-base-de-los-builders)
    - [9. Pureza, inmutabilidad y efectos](#9-pureza-inmutabilidad-y-efectos)
    - [10. Generar secuencias](#10-generar-secuencias)
    - [11. Interoperabilidad con `Stream` de Java](#11-interoperabilidad-con-stream-de-java)
    - [12. Qué cuesta cada cosa](#12-qué-cuesta-cada-cosa)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.functional` · **Caso:** Mercado
**Enlaces:** [temario](../../Temario.md#01--functional--funciones-lambdas-scope-functions-pipelines) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/functional/Exercises.md) · [código](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/functional/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/functional/FunctionalTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-22.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Reemplazar `Function<>`, Streams y `Collectors` por tipos función y operaciones de colección, entender qué cuesta una
lambda y qué arregla `inline`, saber cuándo conviene `Sequence`, y usar las scope functions sin anidarlas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Tipos función en vez de interfaces funcionales

En Java una lambda necesita una interfaz destino (`Function<Integer, Integer>`, `Supplier<T>`, `Consumer<T>`, o una
propia con `@FunctionalInterface`). En Kotlin las funciones tienen tipo propio: `(Int) -> Int`, `() -> T`,
`(T) -> Unit`, y se pasan y devuelven como cualquier valor (`applyTwice`, `multiplier`). Para lo que sí necesita una
interfaz con nombre (una regla de validación, una API para Java) está `fun interface`, que acepta lambdas igual que una
interfaz SAM de Java (`Validator`). La composición (`andThen`) no viene en la stdlib: se escribe como extensión `infix`.
→ [Higher-order functions and lambdas][lambdas], [Functional (SAM) interfaces][fun-interfaces]

[↑ Volver al índice](#índice)

### 2. Las lambdas capturan variables, también las `var`

Java solo deja capturar variables *effectively final*. Kotlin deja capturar una `var` y modificarla desde la lambda
(`memoize` guarda un mapa; los contadores de las pruebas usan `var calls`). El compilador envuelve la variable en un
objeto mutable (`Ref.IntRef` y compañía): funciona, pero la lambda ve el valor del momento en que **corre**, no el del
momento en que se creó, y compartir esa `var` entre hilos es una condición de carrera.

[↑ Volver al índice](#índice)

### 3. `inline`: por qué `map` y `filter` no cuestan una lambda

Una lambda que se guarda es un objeto (desde 2.0, creado con `invokedynamic`, como en Java). Pero `map`, `filter`,
`forEach`, `let`, `apply` y casi todas las funciones de orden superior de la stdlib son `inline`: el compilador copia su
cuerpo y el de la lambda en el llamador, así que no hay objeto ni llamada virtual. Por eso un `return` dentro de un
`forEach` sale de la función que lo contiene (`02 · control`), y por eso `reified` funciona (`filterIsType`): dentro de
una función `inline` el tipo genérico se conoce. → [Inline functions][inline]

[↑ Volver al índice](#índice)

### 4. Colecciones ansiosas, `Sequence` perezosa, `Stream` de Java

`list.map { }.filter { }` sobre una `List` es **ansioso**: cada paso crea una lista intermedia completa. Es lo más rápido
para colecciones chicas y lo más fácil de depurar. `asSequence()` lo vuelve **perezoso**: cada elemento pasa por toda la
cadena antes del siguiente, y lo que no se pide no se calcula (`firstSquaresAbove` lo demuestra con un contador). La
comparación con `Stream` de Java:

| | `List` (Kotlin) | `Sequence` (Kotlin) | `Stream` (Java) |
|---|---|---|---|
| Evaluación | Ansiosa | Perezosa | Perezosa |
| Paralelismo | No | No | `parallel()` |
| Terminal obligatoria | No (cada paso es un resultado) | Sí (`toList`, `sum`, `first`…) | Sí (`collect`…) |
| Para qué | El caso normal | Cadenas largas, datos grandes, infinitos | Lo mismo en Java, y paralelo |

`groupBy { }` materializa una lista por grupo; para contar o sumar alcanza `groupingBy { }.eachCount()` o `fold`, que no
la crean (`ticksPerTicker`). → [Sequences][sequences], [Grouping][grouping]

[↑ Volver al índice](#índice)

### 5. `fold`: estado acumulado sin `var`

`fold(inicial) { acc, x -> … }` reduce una colección con un acumulador; a diferencia de `reduce`, funciona con una
colección vacía. Con un acumulador rico se calcula todo en una pasada: `candleOf` arma una vela OHLC (apertura, máximo,
mínimo, cierre, volumen) recorriendo los ticks una vez. Es el reemplazo idiomático de un bucle con varias `var`, y la base
de la estadística en una pasada de la ruta 🎯.

[↑ Volver al índice](#índice)

### 6. Scope functions: cuál devuelve qué

Las cinco hacen lo mismo (ejecutar un bloque con un objeto) y se distinguen por dos preguntas: ¿el objeto es `this` o
`it`?, ¿devuelven el objeto o el resultado del bloque? (`scopeFunctions`, `summary`).

| | `this` | `it` |
|---|---|---|
| **Devuelve el objeto** | `apply` (configurar) | `also` (efecto lateral: log, validación) |
| **Devuelve el resultado** | `run`, `with` (calcular con el objeto) | `let` (transformar; `?.let` para nulos) |

La trampa no es elegir mal una: es anidarlas. Con dos niveles, `this` e `it` ya apuntan a objetos distintos según dónde
se lea, y es de lo primero que se marca en una revisión de código. → [Scope functions][scope]

[↑ Volver al índice](#índice)

### 7. Referencias a funciones, propiedades y constructores

`String::length`, `::isPrime`, `::Tick` o `Tick::price` son referencias: valores de tipo función que se pasan donde se espera
una lambda (`listOf("1", "22").map(String::length)` en `Main`). Hay dos formas: la **no ligada** (`String::startsWith`)
recibe el objeto como primer parámetro, y la **ligada** (`"ACME"::startsWith`) ya lo tiene fijado (medido: una referencia
ligada tipada como `(String) -> Boolean` funciona). Es el `String::length` de Java, con dos diferencias: en Kotlin la
referencia tiene un tipo función propio, y cuando el nombre está sobrecargado hay que dar el tipo esperado (sin él, el
compilador reporta ambigüedad, medido). → [Callable references][callable-refs]

[↑ Volver al índice](#índice)

### 8. Lambdas con receptor: la base de los builders

Un tipo `StringBuilder.() -> Unit` es una función que se ejecuta **con un `StringBuilder` como `this`**: dentro del bloque
se llama `append(…)` sin prefijo. Así están hechos `buildString`, `buildList`, `apply`, el `inTransaction` de `04 · jdbc`, el
`html { }` de la lección y todos los DSL (`01 · dsl`). En Java no hay equivalente: el patrón builder se escribe con una clase
y métodos encadenados. → [Function literals with receiver][receivers]

[↑ Volver al índice](#índice)

### 9. Pureza, inmutabilidad y efectos

Una función **pura** devuelve lo mismo para los mismos argumentos y no cambia nada afuera. La lección la da por supuesta en
tres lugares: `memoize` solo es correcta si la función memorizada es pura (si no, devuelve un valor viejo), `fold` acumula
sin `var` porque cada paso devuelve un acumulador nuevo, y los pipelines no modifican la lista de entrada (`map` crea una
nueva). En Kotlin la inmutabilidad es una disciplina, no una garantía: `val` impide reasignar, no mutar el objeto, y una
`data class` con `var` sigue siendo mutable. Para "modificar" un valor inmutable se usa `copy(…)` (`OrderTicket` en
`scopeFunctions`).

[↑ Volver al índice](#índice)

### 10. Generar secuencias

Además de `asSequence()`, una `Sequence` se crea con `generateSequence(semilla) { siguiente }` (infinita hasta que devuelva
`null`; `firstSquaresAbove`) o con `sequence { yield(x) }`, que se escribe como código secuencial y produce valores a medida
que se piden. `sequence { }` está hecho con corrutinas restringidas (sin hilos ni dispatcher: `02 · internals`), y es la base
del ⚡ de la lección (operadores propios como `windowedBy`).

[↑ Volver al índice](#índice)

### 11. Interoperabilidad con `Stream` de Java

Un `Stream` que viene de una API Java (`Files.lines`, un repositorio de Spring Data) se convierte con `stream.asSequence()`,
y una `Sequence` se entrega a Java con `asStream()`; las dos están en `kotlin.streams` de la stdlib (medido con 2.4.21). Lo
que `Sequence` no tiene es paralelismo: para repartir trabajo de CPU entre núcleos, en Kotlin se usan corrutinas
(`02 · dispatchers`) o, en la frontera con Java, `parallelStream()`.

[↑ Volver al índice](#índice)

### 12. Qué cuesta cada cosa

- Las lambdas de funciones `inline` (`map`, `filter`, `let`…) no crean objetos; una lambda guardada en una variable o pasada a
  una función no `inline` sí (con `invokedynamic` desde 2.0).
- `Sequence<Int>` y `List<Int>` guardan `Integer` (boxing); para millones de números conviene `IntArray` o un bucle.
- Para colecciones chicas, la `List` ansiosa suele ganarle a la `Sequence` (que paga un objeto por operación): la regla es
  medir con `measureTime` antes de cambiar, como pide el ejercicio 24 de la lección.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=functional
./gradlew -p 01-language test --tests '*.functional.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Functional.kt`: tipos función (`applyTwice`), closures (`multiplier`), composición `infix` (`andThen`), currying
   (`add`), lambda con receptor (`html`), `reified` (`filterIsType`), `memoize`, `fold` (`countIf`), `Result`
   (`parseAll`), las cinco scope functions sobre un boleto de orden mutable (`OrderTicket`, `scopeFunctions`, `summary`), `tailrec`
   (`digitSum`) y `fun interface` (`Validator`).
2. `Pipelines.kt`: sobre ticks limpios (`Tick`, `sampleTicks`): `groupBy` con `sumOf` en `Long`, `groupingBy`,
   `maxBy`, `partition`, una vela OHLC en una pasada con `fold` (`candleOf`), `zipWithNext` y secuencias perezosas.
3. `FunctionalTest.kt` y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Functional.kt` | Funciones de orden superior y scope functions | `applyTwice`, `multiplier`, `andThen`, `add`, `html`, `filterIsType`, `memoize`, `countIf`, `parseAll`, `OrderTicket`, `scopeFunctions`, `summary`, `digitSum`, `Validator`, `notBlank`, `shortText` | `FunctionalTest` (`higher order…`, `reified generics`, `memoize…`, `fold and result`, `scope functions`, `fun interface composition`) |
| `Pipelines.kt` | Pipelines sobre colecciones | `Tick`, `sampleTicks`, `volumeByTicker`, `ticksPerTicker`, `highestByTicker`, `splitLarge`, `daysPerTicker`, `Candle`, `candleOf`, `deltas`, `firstSquaresAbove` | `FunctionalTest` (`grouping pipelines`, `a candle in one pass with fold`, `sequences are lazy`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Higher-order functions and lambdas][lambdas]: tipos función, lambdas, referencias, lambdas con receptor.
- [Inline functions][inline]: qué se copia, `noinline`, `crossinline`, `reified`.
- [Functional (SAM) interfaces][fun-interfaces]: `fun interface` y la conversión de lambdas.
- [Callable references][callable-refs]: referencias a funciones, propiedades y constructores, ligadas y no ligadas.
- [Function literals with receiver][receivers]: el tipo `T.() -> R` que usan los builders.
- [Scope functions][scope]: la tabla oficial de las cinco y cuándo usar cada una.
- [Sequences][sequences]: evaluación perezosa y cuándo conviene.
- [Grouping][grouping]: `groupBy`, `groupingBy`, `eachCount`, `fold`.
- [`java.util.stream`][streams] (Java SE 21): el modelo de Java, para comparar.

**Lecturas**

- [Capacitación de Kotlin para programadores 6: manipulación funcional][bootcamp-functional] (Google) *(es)*: lambdas,
  funciones de orden superior y SAM.

**Videos**

- [Kotlin Scope Functions for Expressiveness: let, run, with, apply][scope-video] (no oficial): las scope functions con
  ejemplos.
- [KOTLIN Funciones de Alcance (Let, Run, With, Also, Apply)][scope-es] *(es)*: las cinco, en español.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código en el caso Mercado (B0′ tanda 4) y 9 pruebas; enunciados ya sobre `Tick`; 40 ejercicios más el ⚡ (6 🎯, 6 🎤; B2, tanda 3); 0 resueltos en `practice/`.
- **Falta:** nada de B2.

[lambdas]: https://kotlinlang.org/docs/lambdas.html
[inline]: https://kotlinlang.org/docs/inline-functions.html
[fun-interfaces]: https://kotlinlang.org/docs/fun-interfaces.html
[scope]: https://kotlinlang.org/docs/scope-functions.html
[sequences]: https://kotlinlang.org/docs/sequences.html
[grouping]: https://kotlinlang.org/docs/collection-grouping.html
[streams]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html
[bootcamp-functional]: https://developers.google.com/codelabs/kotlin-bootcamp-sams?hl=es-419
[scope-video]: https://www.youtube.com/watch?v=d0BYBs4JSsE
[scope-es]: https://www.youtube.com/watch?v=KJdvDejcIdw
[callable-refs]: https://kotlinlang.org/docs/reflection.html#callable-references
[receivers]: https://kotlinlang.org/docs/lambdas.html#function-literals-with-receiver

[↑ Volver al índice](#índice)
