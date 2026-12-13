# 14 · `dsl` — `@DslMarker`, builders

<!-- toc -->
## Índice

- [14 · `dsl` — `@DslMarker`, builders](#14--dsl--dslmarker-builders)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Lambda con receptor: la pieza de todo DSL](#1-lambda-con-receptor-la-pieza-de-todo-dsl)
    - [2. Validar al terminar y no dejar escapar el builder](#2-validar-al-terminar-y-no-dejar-escapar-el-builder)
    - [3. `@DslMarker`: que el bloque de afuera no se cuele](#3-dslmarker-que-el-bloque-de-afuera-no-se-cuele)
    - [4. Los builders de la stdlib](#4-los-builders-de-la-stdlib)
    - [5. Plantillas con varios `$` `[2.2]`](#5-plantillas-con-varios--22)
    - [6. Parámetros de contexto `[2.4]`](#6-parámetros-de-contexto-24)
    - [7. Adiós a los *context receivers*](#7-adiós-a-los-context-receivers)
    - [8. Cuándo un DSL estorba](#8-cuándo-un-dsl-estorba)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.dsl` · **Caso:** Ambos
**Enlaces:** [temario](../../Temario.md#01--dsl--dslmarker-builders) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/dsl/Exercises.md) · [código](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/dsl/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/dsl/DslTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-25.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A diseñar DSLs type-safe con lambdas con receptor, a impedir que se mezclen los receptores de los bloques anidados, a
pasar contexto (transacción, registro) con *context parameters* y a reconocer cuándo un DSL ayuda y cuándo estorba.

[↑ Volver al índice](#índice)

## Teoría

### 1. Lambda con receptor: la pieza de todo DSL

Un tipo `JournalEntryBuilder.() -> Unit` es una función que se llama **sobre** un `JournalEntryBuilder`: adentro,
`this` es el builder, y `debit("CASH", "1.00")` es `this.debit(...)`. Nada más hace falta para que
`journalEntry(day) { debit(…); credit(…) }` parezca sintaxis nueva. En la JVM es una `Function1<JournalEntryBuilder,
Unit>`, igual que `(JournalEntryBuilder) -> Unit`; la diferencia es solo de alcance en el código fuente. `apply`,
`with` y `run` de la lección `functional` son lambdas con receptor, y `journalEntry` es `JournalEntryBuilder(date).apply(block).build()`.
El builder de Java (`withX(…).withY(…).build()`) encadena llamadas; el de Kotlin admite cualquier código dentro del
bloque (`for`, `if`, variables locales). → [Function literals with receiver][receiver], [Type-safe builders][builders]

[↑ Volver al índice](#índice)

### 2. Validar al terminar y no dejar escapar el builder

El builder es mutable, pero lo que sale del bloque no debe serlo. `build()` valida al final (un asiento desbalanceado
lanza `UnbalancedEntry` de `exceptions`: `an unbalanced entry fails when the block ends`) y devuelve un `JournalEntry`
con una **copia** de las líneas. Si alguien guarda `this` en una variable de afuera, puede seguir llamando a `debit`
después: la bandera `built` lo convierte en `IllegalStateException` y la copia protege el valor ya construido (`a
builder that escapes the block cannot change the entry`). El constructor `internal` impide crear el builder fuera del
DSL.

[↑ Volver al índice](#índice)

### 3. `@DslMarker`: que el bloque de afuera no se cuele

Dentro de `journal { entry(d) { … } }` hay dos receptores implícitos: el `JournalEntryBuilder` y, afuera, el
`JournalBuilder`. Sin marca, escribir `entry(d) { }` dentro de un `entry` **compila** y llama al `entry` del diario,
que agrega un asiento de más (medido). Con `@LedgerDsl` en las dos clases, el compilador oculta el receptor de afuera
dentro del bloque de adentro: "cannot be called in this context with an implicit receiver" (medido; comentario en
`journal builds several entries`). Para llamarlo a propósito se escribe `this@journal.entry(…)` o se guarda el
receptor en una variable. La marca también se puede poner en el tipo de la lambda (`block: @LedgerDsl Row.() ->
Unit`) cuando la clase es de una biblioteca, y para eso la anotación necesita `@Target(AnnotationTarget.TYPE)`
(medido). → [Scope control: @DslMarker][dslmarker]

[↑ Volver al índice](#índice)

### 4. Los builders de la stdlib

`buildString { }`, `buildList { }` `[1.6]`, `buildMap { }` y `buildSet { }` son el mismo patrón: el receptor es un
`StringBuilder` o una colección mutable, y afuera queda un valor terminado. `portfolioReport` arma el reporte del
portafolio del Mercado con `buildString`, y `losers` la lista de tickers en pérdida con `buildList` (`buildString and
buildList return finished values`). La lista de `buildList` no se puede modificar después, ni con un cast a
`MutableList` (`UnsupportedOperationException`, medido). En 1.5 `buildList` pedía `@OptIn(ExperimentalStdlibApi::class)`
(medido). Son `inline`: el bloque no cuesta un objeto. → [`buildList`][buildlist]

[↑ Volver al índice](#índice)

### 5. Plantillas con varios `$` `[2.2]`

En un DSL que genera JSON o HTML, el `$` suelto molesta: `"$type"` se lee como interpolación. Con `$$"""…"""`, la
interpolación pide `$$` y un `$` solo es texto: `positionsJson` escribe `"$type"` literal y `$${p.ticker}` interpolado
(`a multi-dollar template leaves a lone dollar as text`). Antes de 2.2 había que escribir `${'$'}`, y en 2.1 pedía
`-Xmulti-dollar-interpolation` (medido). → [Multi-dollar string interpolation][strings]

[↑ Volver al índice](#índice)

### 6. Parámetros de contexto `[2.4]`

Pasar a mano la transacción y el registro a cada función ensucia todas las firmas; en Java se resuelve con un
`ThreadLocal` o con inyección. `context(tx: Transaction, log: AuditLog) fun post(entry)` declara que `post` necesita
los dos, y el llamador los pone en el contexto: dentro de `inTransaction("TX-1", log) { post(e) }`, el bloque es de tipo
`context(Transaction, AuditLog) () -> T` y los dos están disponibles (`context parameters reach post without passing
them`). Un receptor implícito también sirve, así que `with(tx) { with(log) { post(e) } }` compila (`an implicit
receiver also fills a context parameter`). Fuera de un contexto, la llamada no compila ("no context argument for 'tx:
Transaction' found", medido), y `tx.post(e)` tampoco, porque un contexto no es un receptor. La regla para elegir: el
receptor es *sobre qué* opera la función; el contexto es *qué necesita tener a mano*. A diferencia de un `ThreadLocal`,
el contexto viaja con la llamada y no con el hilo. En 2.4 son estables; de 2.1 a 2.3 pedían `-Xcontext-parameters`
(medido). → [Context parameters][context], [KEEP: Context parameters][keep-context]

[↑ Volver al índice](#índice)

### 7. Adiós a los *context receivers*

Desde 1.6.20 existía, experimental, `context(AuditLog) fun f()` sin nombre: los miembros de `AuditLog` quedaban
disponibles como si fuera un receptor. Se reemplazó por los parámetros de contexto, y en 2.4 ya no compila: "context
parameters must be named. Use '_' to declare an anonymous context parameter" (medido con
`scripts/version-probes.sh context-receivers`; en 2.3 el error era "superseded by context parameters"). La migración es
poner nombre (`context(log: AuditLog)`) y llamar `log.info(…)` en vez de `info(…)`. → [What's new in Kotlin 2.4.0][whatsnew24]

[↑ Volver al índice](#índice)

### 8. Cuándo un DSL estorba

Un DSL cuesta: hay que leer el builder para saber qué se puede llamar dentro de cada bloque. Para tres campos, una
función con argumentos con nombre (`transfer(from = …, to = …, amount = …)`) se lee mejor y valida en compilación lo
mismo. Un DSL paga cuando la estructura es anidada y repetida (un asiento de veinte líneas, un HTML, las rutas de un
servidor) o cuando la escribe gente que no programa la biblioteca. El DSL más usado de Kotlin es el de Gradle
(`build.gradle.kts`: `plugins { }`, `dependencies { }` son lambdas con receptor); se ve a fondo en `08-build`. Otro
truco conocido, `operator fun String.unaryPlus()` para agregar texto (`+"Saldo"`), lo usa kotlinx.html, pero una
función con nombre (`text("Saldo")`) se entiende sin leer la documentación. → [kotlinx.html][kotlinx-html]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=dsl
./gradlew -p 01-language test --tests '*.dsl.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Journal.kt`: `@LedgerDsl`, `JournalEntryBuilder` (validación en `build`, la bandera `built`), `journalEntry`,
   `JournalBuilder` y `journal`.
2. `Context.kt`: `Transaction` y `AuditLog` (con campos de respaldo explícitos), `post` con dos parámetros de contexto e
   `inTransaction` con un tipo función con contexto.
3. `Text.kt`: `portfolioReport` con `buildString`, `totalPnl`, `losers` con `buildList` y `positionsJson` con `$$`.
4. `DslTest.kt` (en los comentarios, lo que no compila) y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Journal.kt` | Lambda con receptor, validación al terminar, builder que escapa, `@DslMarker` | `LedgerDsl`, `JournalLine`, `JournalEntry`, `JournalEntryBuilder`, `journalEntry`, `JournalBuilder`, `journal` | `DslTest` (`journalEntry builds a balanced entry`, `an unbalanced entry fails when the block ends`, `a builder that escapes the block cannot change the entry`, `journal builds several entries`) |
| `Context.kt` | Parámetros de contexto `[2.4]` y tipos función con contexto | `Transaction`, `AuditLog`, `post`, `inTransaction` | `DslTest` (`context parameters reach post without passing them`, `an implicit receiver also fills a context parameter`) |
| `Text.kt` | Builders de la stdlib y plantillas con `$$` `[2.2]` | `portfolioReport`, `totalPnl`, `losers`, `positionsJson` | `DslTest` (`buildString and buildList return finished values`, `a multi-dollar template leaves a lone dollar as text`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Type-safe builders][builders] (kotlinlang.org): el ejemplo de HTML, `@DslMarker` y cómo funciona el alcance de los
  receptores; base del ⚡.
- [Function literals with receiver][receiver] en "Higher-order functions and lambdas".
- [Context parameters][context] y su diseño en [KEEP: Context parameters][keep-context]; [What's new in Kotlin
  2.4.0][whatsnew24] (estables, y el retiro de los context receivers).
- [Multi-dollar string interpolation][strings] en "Strings" y su diseño en [KEEP: Dollar escape][keep-dollar].

**Lecturas**

- [DSL type-safe builders][ka-dsl] (Marcin Moskała, Kt. Academy, del libro *Functional Kotlin*): de la lambda con
  receptor al DSL completo, con `@DslMarker`.
- [kotlinx.html][kotlinx-html]: un DSL de HTML de verdad, para comparar con el ⚡.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas; 40 ejercicios más el ⚡ (6 🎤; B4, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de B4.

[builders]: https://kotlinlang.org/docs/type-safe-builders.html
[dslmarker]: https://kotlinlang.org/docs/type-safe-builders.html#scope-control-dslmarker
[receiver]: https://kotlinlang.org/docs/lambdas.html#function-literals-with-receiver
[buildlist]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/build-list.html
[strings]: https://kotlinlang.org/docs/strings.html#multi-dollar-string-interpolation
[context]: https://kotlinlang.org/docs/context-parameters.html
[keep-context]: https://github.com/Kotlin/KEEP/blob/master/proposals/context-parameters.md
[keep-dollar]: https://github.com/Kotlin/KEEP/blob/master/proposals/dollar-escape.md
[whatsnew24]: https://kotlinlang.org/docs/whatsnew24.html
[ka-dsl]: https://kt.academy/article/fk-dsl
[kotlinx-html]: https://github.com/Kotlin/kotlinx.html

[↑ Volver al índice](#índice)
