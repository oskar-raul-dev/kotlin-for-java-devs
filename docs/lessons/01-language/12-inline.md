# 12 · `inline` — `noinline`, `crossinline`, contratos, `value class`

<!-- toc -->
## Índice

- [12 · `inline` — `noinline`, `crossinline`, contratos, `value class`](#12--inline--noinline-crossinline-contratos-value-class)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué cuesta una lambda y qué hace `inline`](#1-qué-cuesta-una-lambda-y-qué-hace-inline)
    - [2. *Non-local return*](#2-non-local-return)
    - [3. `noinline` y `crossinline`](#3-noinline-y-crossinline)
    - [4. `@PublishedApi`](#4-publishedapi)
    - [5. Contratos](#5-contratos)
    - [6. `value class`](#6-value-class)
    - [7. Cuándo una `value class` deja de ser gratis](#7-cuándo-una-value-class-deja-de-ser-gratis)
    - [8. `inline` y la depuración](#8-inline-y-la-depuración)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.inline` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#01--inline--noinline-crossinline-contratos-value-class) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/inline/Exercises.md) · [código](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/inline/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/inline/InlineTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-24.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué hace `inline` con el bytecode y cuándo vale la pena, cómo se controlan los `return` dentro de lambdas, qué le
dicen los contratos al compilador, y cómo tipar identificadores y centavos con `value class` sin pagar un objeto por
valor (y cuándo sí se paga).

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué cuesta una lambda y qué hace `inline`

En Java, una lambda que se pasa a un método es un objeto (creado con `invokedynamic`) y cada llamada es una llamada
virtual a su método. Kotlin hace lo mismo desde 2.0 (antes generaba una clase por lambda). Una función `inline` cambia
eso: el compilador **copia el cuerpo de la función y el de la lambda en el llamador**. No queda objeto, ni llamada, ni
boxing de los parámetros de la lambda. Así funcionan `let`, `forEach`, `use`, `synchronized` y `withLock`, y por eso
no cuestan nada. El precio es el tamaño: cada llamada lleva una copia. Una función `inline` que no recibe lambdas solo
agranda el bytecode, y el compilador avisa ("expected performance impact from inlining is insignificant", medido).
`measured`, `retrying` y `guarded` son las tres de la lección. → [Inline functions][inline-functions]

[↑ Volver al índice](#índice)

### 2. *Non-local return*

En Java, un `return` dentro de una lambda sale de la lambda. En una lambda que se pasa a una función `inline`, el
`return` sale **de la función que la contiene**, porque después de copiarla no hay lambda: `firstOverdrawn` devuelve la
cuenta desde dentro de un `forEach`, y la prueba `a return inside retrying leaves the enclosing function` sale desde
dentro de un `retrying`. Para salir solo de la lambda se usa la etiqueta: `return@forEach` es el `continue`
(`overdrawnAccounts`). En una lambda que **no** es inline, el `return` sin etiqueta no compila ("'return' is prohibited
here", medido). Desde 2.2 también se puede usar `break` y `continue` dentro de una lambda inline que está en un bucle
(`postUntilLimit`); en 2.1 no compilaba ("only available since language version 2.2", medido). → [Non-local jump
expressions][nonlocal], [What's new in Kotlin 2.2.0][whatsnew22]

[↑ Volver al índice](#índice)

### 3. `noinline` y `crossinline`

Una lambda inline no existe como objeto, así que no se puede guardar ni pasar a una función que no sea inline. Para
eso está `noinline`: esa lambda queda como objeto y las demás se siguen copiando (`audited` guarda `describe` en una
lista: `a noinline lambda is stored and can be invoked later`). `crossinline` es el término medio: la lambda se copia,
pero dentro de **otro** contexto (un objeto, otra lambda, un `Runnable`), donde un `return` no local no tendría a dónde
volver. Por eso lo prohíbe. `withFallback` arma un `FxRateClient` nuevo que llama al `fallback` después; sin
`crossinline` no compila ("it might contain non-local returns", medido). La trampa es que una lambda `crossinline`
que corre en otro hilo ya no está dentro del `try` del llamador: `onExecutor` lo demuestra, porque la excepción la
recibe el hilo y no el `try` (`a crossinline task on another thread escapes the caller's try`).

[↑ Volver al índice](#índice)

### 4. `@PublishedApi`

Como el cuerpo de una `public inline fun` se copia en el código del cliente, no puede usar nada que el cliente no
vea: ni `private` ni `internal` ("public-API inline function cannot access non-public-API function", medido).
`@PublishedApi internal` (`retryMessage`) la deja usar una función interna. La función queda pública en el bytecode
pero no en la API de Kotlin, así que cambiarla rompe la compatibilidad binaria igual que si fuera pública.

[↑ Volver al índice](#índice)

### 5. Contratos

El compilador no mira dentro de una función para saber qué garantiza. Un contrato se lo dice: `returns() implies
(postings != null)` en `requireBalanced` da un smart cast después de la llamada, como el que da `requireNotNull` de la
stdlib (que tiene ese mismo contrato). `callsInPlace(block, EXACTLY_ONCE)` en `measured` dice que la lambda corre una
vez y ahí mismo, y eso deja inicializar un `val` adentro (`measured runs the block once and lets a val be
initialized`). Siguen siendo experimentales en 2.4: hace falta `@OptIn(ExperimentalContracts::class)` (medido). Y **el
compilador no los verifica**: `lyingIsPresent` promete no nulo y devuelve `true` siempre, así que el llamador recibe un
smart cast falso y un NPE donde el código parecía seguro (`a false contract ends in an NPE`). → [`kotlin.contracts`][contracts-api],
[KEEP: Kotlin Contracts][keep-contracts]

[↑ Volver al índice](#índice)

### 6. `value class`

`@JvmInline value class AccountId(val value: String)` es un tipo distinto en compilación (una función que pide un
`AccountId` no acepta un `String` ni un `TransferId`) y en runtime es el `String` que envuelve: no hay un objeto por
valor. `Cents(val value: Long)` es un `long` en las firmas. Para que ese tipo nuevo no choque con una sobrecarga que
reciba `String` y `long` de verdad, las funciones que reciben una `value class` llevan un **nombre alterado**
(`credit-RkG9gtY(String, long)`: `value classes compile to their underlying type in signatures`). Java no puede llamar
a ese nombre. `@JvmName` le pone otro, y `@JvmExposeBoxed` `[exp 2.4]` genera una versión con el objeto. El `init` sí
corre en cada construcción, así que la validación no se pierde. Sin `@JvmInline` no compila en la JVM ("not yet
supported", medido). `inline class` es la sintaxis vieja, deprecada desde 1.5. → [Inline value classes][value-classes],
[KEEP: Inline classes][keep-inline]

[↑ Volver al índice](#índice)

### 7. Cuándo una `value class` deja de ser gratis

Se **boxea** (se crea el objeto `Cents`) cuando se usa como nullable (`Cents?`: `creditIfPresent` recibe el objeto),
como genérico (`List<Cents>`, `Map<AccountId, Cents>`), como interfaz (`Comparable<Cents>`) o como `Any`. La prueba `a
value class is boxed as Any, as nullable and inside collections` lo mide. La identidad no tiene sentido:
`Cents(5) === Cents(5)` no compila (medido). Un `vararg` de una `value class` tampoco (medido). Una `value class`
genérica que envuelve un `T` `[1.8]` se borra a `Object` en la firma (medido). La regla práctica: los tipos de valor
son gratis en firmas y variables locales, y en colecciones cuestan lo mismo que el `Long` de Java.

[↑ Volver al índice](#índice)

### 8. `inline` y la depuración

Como el cuerpo se copia, una función inline no aparece en el stack trace: el marco es el del llamador. El compilador
deja una tabla (SMAP, la misma que usan los lenguajes que compilan a la JVM) para que el depurador y las excepciones
apunten a la línea original. El tutorial `05-debug` muestra cómo se ve al poner un punto de interrupción dentro de
una lambda inline, y el `04-decompile` cómo leer el bytecode copiado con `javap -c`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=inline
./gradlew -p 01-language test --tests '*.inline.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Ids.kt`: `AccountId`, `Cents` (aritmética exacta con `Math.addExact`) y `Posting`.
2. `Ledger.kt`: `InMemoryLedger` (nombres alterados, el `Cents?` boxeado) y los tres tipos de salto: `firstOverdrawn`,
   `overdrawnAccounts` y `postUntilLimit`.
3. `Inline.kt`: `measured` y `guarded` con `callsInPlace`, `retrying` con `@PublishedApi`, `withFallback` y
   `onExecutor` (`crossinline`), `audited` (`noinline`), y los contratos `requireBalanced` y `lyingIsPresent`.
4. `InlineTest.kt` y `Main.kt`: la demo imprime los métodos de `InMemoryLedger` tal como los ve la JVM.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Ids.kt` | `value class` con validación y operadores | `AccountId`, `Cents`, `Posting` | `InlineTest` (`value classes validate in init`, `a value class is boxed as Any, as nullable and inside collections`) |
| `Ledger.kt` | Nombres alterados, boxing de `Cents?`, returns no locales, `break`/`continue` en lambdas | `InMemoryLedger`, `creditIfPresent`, `firstOverdrawn`, `overdrawnAccounts`, `postUntilLimit` | `InlineTest` (`value classes compile to their underlying type in signatures`, `the ledger moves cents and refuses an overdraft`, `a non-local return leaves the calling function`, `break and continue work inside inline lambdas`) |
| `Inline.kt` | Funciones inline, `noinline`, `crossinline`, `@PublishedApi`, contratos | `measured`, `retrying`, `retryMessage`, `guarded`, `withFallback`, `onExecutor`, `audited`, `requireBalanced`, `lyingIsPresent` | `InlineTest` (`measured runs the block once and lets a val be initialized`, `retrying retries and keeps the last cause`, `a return inside retrying leaves the enclosing function`, `a crossinline fallback runs inside the new client`, `a crossinline task on another thread escapes the caller's try`, `a noinline lambda is stored and can be invoked later`, `a contract gives a smart cast after requireBalanced`, `a false contract ends in an NPE`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Inline functions][inline-functions] (kotlinlang.org): `inline`, `noinline`, `crossinline`, `reified`, returns no
  locales y `break`/`continue`.
- [Inline value classes][value-classes] (kotlinlang.org): representación, boxing, nombres alterados y llamadas desde Java.
- [`kotlin.contracts`][contracts-api] (API) y [What's new in Kotlin 2.2.0][whatsnew22] (los saltos no locales estables).
- Los diseños: [KEEP: Inline classes][keep-inline] y [KEEP: Kotlin Contracts][keep-contracts].

**Lecturas**

- La de la lección `generics` sobre `reified` ([Reified type parameters][reified]) completa la idea: `reified` solo
  existe porque `inline` copia el cuerpo.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 14 pruebas; 40 ejercicios más el ⚡ (6 🎤; B4, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de B4.

[inline-functions]: https://kotlinlang.org/docs/inline-functions.html
[nonlocal]: https://kotlinlang.org/docs/inline-functions.html#non-local-jump-expressions
[reified]: https://kotlinlang.org/docs/inline-functions.html#reified-type-parameters
[value-classes]: https://kotlinlang.org/docs/inline-classes.html
[contracts-api]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.contracts/
[whatsnew22]: https://kotlinlang.org/docs/whatsnew22.html
[keep-inline]: https://github.com/Kotlin/KEEP/blob/master/proposals/inline-classes.md
[keep-contracts]: https://github.com/Kotlin/KEEP/blob/master/proposals/kotlin-contracts.md

[↑ Volver al índice](#índice)
