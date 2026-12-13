# 11 · `generics` — Varianza, `*`, `reified`, `T & Any`, `typealias`

<!-- toc -->
## Índice

- [11 · `generics` — Varianza, `*`, `reified`, `T & Any`, `typealias`](#11--generics--varianza--reified-t--any-typealias)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué existe la varianza](#1-por-qué-existe-la-varianza)
    - [2. Varianza en la declaración: `out` e `in`](#2-varianza-en-la-declaración-out-e-in)
    - [3. Varianza en el uso y proyección estrella](#3-varianza-en-el-uso-y-proyección-estrella)
    - [4. Borrado y `reified`](#4-borrado-y-reified)
    - [5. Cotas, `where` y `T & Any`](#5-cotas-where-y-t--any)
    - [6. Inferencia y guion bajo](#6-inferencia-y-guion-bajo)
    - [7. `typealias` no es un tipo](#7-typealias-no-es-un-tipo)
    - [8. Clases genéricas con cota, y lo que Java ve](#8-clases-genéricas-con-cota-y-lo-que-java-ve)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.generics` · **Caso:** Mercado
**Enlaces:** [temario](../../Temario.md#01--generics--varianza--reified-t--any-typealias) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/generics/Exercises.md) · [código](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/generics/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/generics/GenericsTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-24.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir APIs genéricas que acepten lo que deben, con varianza en la declaración y en el uso; qué se borra en
runtime y cuándo `reified` lo evita; y a leer las firmas genéricas de la stdlib sin adivinar.

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué existe la varianza

Si `Trade` es un `MarketEvent`, ¿una lista de trades es una lista de eventos? Para **leer**, sí: todo lo que salga
será un evento. Para **escribir**, no: alguien podría meter una `Quote` en una lista que solo debía tener trades. Java
resuelve esto con comodines en cada uso (`List<? extends MarketEvent>` para leer, `Consumer<? super Trade>` para
escribir) y con los arreglos lo resolvió mal: `Trade[]` es un `Object[]` y la escritura equivocada se descubre en
runtime con `ArrayStoreException` (`writeIntoTradeArray`, prueba `jvm arrays are covariant and check every write`).
Kotlin hace invariante a `Array<T>` y a `MutableList<T>` (no compila asignar `Array<Trade>` a `Array<MarketEvent>`:
medido) y pone la varianza en el tipo. → [Generics: in, out, where][generics]

[↑ Volver al índice](#índice)

### 2. Varianza en la declaración: `out` e `in`

`interface Source<out T>` promete que `T` solo sale (retornos): entonces `Source<Trade>` **es** un
`Source<MarketEvent>`, sin comodín en ningún lado (`a Source of trades is a Source of events`). Si se intenta usar `T`
como parámetro, el compilador lo rechaza ("type parameter 'T' is declared as 'out' but occurs in 'in' position",
medido). `fun interface Handler<in T>` es lo contrario: `T` solo entra, y un `Handler<MarketEvent>` sirve donde se pide
un `Handler<Trade>` (`TickerRecorder`, `feedTrades`). Es el *PECS* de Java (*Producer Extends, Consumer Super*) escrito
una sola vez, en la clase, y no en cada firma: `drain(source, handler)` no lleva comodines. La stdlib está hecha así:
`List<out E>`, `Comparable<in T>`, `Comparator<in T>`, `(P) -> R` es `Function1<in P, out R>`. Por eso `List` es
covariante (solo lee) y `MutableList` no (lee y escribe). → [Kotlin Generic Variance Modifiers][kt-variance],
[An Illustrated Guide to Covariance and Contravariance in Kotlin][leeds]

[↑ Volver al índice](#índice)

### 3. Varianza en el uso y proyección estrella

Cuando el tipo es invariante (`MutableList`), la varianza se pone en el parámetro: `from: List<out MarketEvent>` (solo
se lee) y `to: MutableList<in MarketEvent>` (solo se escribe) en `copyEvents`, que acepta una `MutableList<Any>` como
destino. `List<*>` es la **proyección estrella**: "una lista de algo que no sé". Se lee como `Any?` y en una
`MutableList<*>` no se puede escribir nada ("star projection which prohibits the use of 'fun add'", medido), aunque
sí `removeAt` y `clear` (`dropFirst`). No es lo mismo que `MutableList<Any?>`, que acepta cualquier cosa. Es el
`List<?>` de Java, sin los tipos crudos, que Kotlin no tiene.

[↑ Volver al índice](#índice)

### 4. Borrado y `reified`

El borrado es el de Java: `ArrayList<Trade>` y `ArrayList<String>` son la misma clase (`sameClassAtRuntime`), y
`x is List<Trade>` no compila ("cannot check for instance of erased type", medido). La salida de Java es pasar un
`Class<T>` extra (`onlyOfClass`). Kotlin tiene otra: en una función `inline`, el cuerpo se copia en cada llamada, y con
`reified` el compilador pone ahí el tipo concreto, así que `is T`, `T::class` y `typeOf<T>()` funcionan (`only`,
`typeName`). Fuera de una función `inline`, `reified` no compila ("only type parameters of inline functions can be
reified", medido), y desde Java no se puede llamar a una función `reified`. `decode<List<Tick>>()` muestra la ventaja
real: el serializador se elige con el tipo completo, argumentos incluidos (`reified decode keeps the type argument`). La
stdlib lo usa en `filterIsInstance`, `emptyArray` y `typeOf`. → [Reified type parameters][reified]

[↑ Volver al índice](#índice)

### 5. Cotas, `where` y `T & Any`

`T : Comparable<T>` es el `<T extends Comparable<T>>` de Java (`highest`), y varias cotas van en un `where`
(`highestSerializable`): `Money` es `Comparable` pero no `Serializable`, así que no entra. Un `T` sin cota admite
`null`: su cota implícita es `Any?`. Para exigir no nulo en todo el tipo se escribe `T : Any`; para exigirlo en un
solo uso, `T & Any` `[1.7]` (*definitely non-nullable*): `firstPresent` recibe una `List<String?>` y devuelve `String`.
Es lo que Java intenta con `@NonNull T`, que el compilador de Java no comprueba. → [Generics: in, out, where][generics]

[↑ Volver al índice](#índice)

### 6. Inferencia y guion bajo

Kotlin infiere los argumentos de tipo de los argumentos y del tipo esperado. Cuando solo uno no se puede inferir, el
guion bajo `[1.7]` deja escribir ese y nada más: `mixed.valuesOfType<_, Money>()` infiere la clave del receptor. En
Java, con un argumento explícito hay que escribirlos todos (`Util.<String, Money>valuesOfType(m)`).

[↑ Volver al índice](#índice)

### 7. `typealias` no es un tipo

`typealias Prices = Map<String, Money>` es solo un nombre: `Prices` y `Map<String, Money>` se asignan en los dos
sentidos (`a typealias is only a name`). Sirve para acortar tipos función y genéricos largos, pero no protege nada:
`typealias AccountNumber = String` deja pasar un ticker (`accountLabel("ACME")`). Para un tipo distinto hace falta una
`value class` (lección `inline`). Desde 2.3 un alias puede ir anidado en una clase (`OrderBook.Ladder`), pero no puede
usar los parámetros de tipo de la clase ("unresolved reference 'O'", medido). → [Type aliases][typealias]

[↑ Volver al índice](#índice)

### 8. Clases genéricas con cota, y lo que Java ve

`OrderBook<O : Order>` acepta `LimitOrder` u `Order` y devuelve el tipo concreto sin casts (`generic order book keeps
the concrete type`). Es invariante a propósito: lee y escribe, y si `OrderBook<LimitOrder>` fuera un
`OrderBook<Order>`, se le podría agregar una `MarketOrder`. Una extensión sobre el tipo concreto (`bestBid` sobre
`OrderBook<LimitOrder>`) agrega lo que solo tiene sentido ahí. Desde Java, un `List<MarketEvent>` en un parámetro se
ve como `List<? extends MarketEvent>`, pero un `List<Trade>` se ve sin comodín, porque `Trade` es `final` y no puede
tener subtipos (medido con `javap`). Si una API Java necesita otra cosa, se usa `@JvmSuppressWildcards` o
`@JvmWildcard`. → [Variant generics][interop-variance]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=generics
./gradlew -p 01-language test --tests '*.generics.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Variance.kt`: `Source<out T>` y `ListSource`, `Handler<in T>` y `TickerRecorder`, `drain` sin comodines,
   `copyEvents` con varianza en el uso, `describeAll` y `dropFirst` con proyección estrella.
2. `Erasure.kt`: el borrado (`sameClassAtRuntime`, `onlyOfClass`), `reified` (`only`, `typeName`, `decode`) y la
   trampa de los arreglos (`writeIntoTradeArray`).
3. `Bounds.kt`: `highest`, `highestSerializable`, `firstPresent`, `valuesOfType`, `Prices` y `AccountNumber`.
4. `GenericBook.kt`: `OrderBook<O : Order>`, su alias anidado `Ladder`, `bestBid` y `totalOrders`.
5. `GenericsTest.kt`: en los comentarios está lo que **no** compila, con el motivo. `Main.kt` imprime todo junto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Variance.kt` | Varianza en la declaración y en el uso, proyección estrella | `Source`, `ListSource`, `Handler`, `drain`, `copyEvents`, `TickerRecorder`, `feedTrades`, `describeAll`, `dropFirst` | `GenericsTest` (`a Source of trades is a Source of events`, `a Handler of events handles trades`, `use-site projections copy from out to in`, `star projection reads as Any and still removes`) |
| `Erasure.kt` | Borrado, `reified`, arreglos covariantes de la JVM | `sameClassAtRuntime`, `onlyOfClass`, `only`, `typeName`, `decode`, `writeIntoTradeArray` | `GenericsTest` (`generic types are erased at runtime`, `reified filters by type without a Class parameter`, `reified decode keeps the type argument`, `jvm arrays are covariant and check every write`) |
| `Bounds.kt` | Cotas, `where`, `T & Any`, guion bajo, alias | `highest`, `highestSerializable`, `firstPresent`, `valuesOfType`, `Prices`, `valueOf`, `AccountNumber`, `accountLabel` | `GenericsTest` (`bounds and where clauses`, `T and Any excludes null in one use`, `underscore infers the key type`, `a typealias is only a name`) |
| `GenericBook.kt` | Clase genérica con cota, alias anidado, extensión sobre el tipo concreto | `OrderBook`, `OrderBook.Ladder`, `bestBid`, `totalOrders` | `GenericsTest` (`generic order book keeps the concrete type`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Generics: in, out, where][generics] (kotlinlang.org): varianza, proyecciones, borrado, guion bajo y `T & Any`.
- [Reified type parameters][reified] y [Type aliases][typealias] (kotlinlang.org).
- [Variant generics][interop-variance] en "Calling Kotlin from Java": cómo se traducen `out`/`in` a comodines.

**Lecturas**

- [Kotlin Generic Variance Modifiers][kt-variance] (Marcin Moskała, Kt. Academy, del libro *Advanced Kotlin*): `in` y
  `out` con ejemplos de listas y consumidores.
- [An Illustrated Guide to Covariance and Contravariance in Kotlin][leeds] (Dave Leeds): la idea de fondo con
  diagramas; los genéricos y las proyecciones siguen en [The Ins and Outs of Generic Variance][leeds-generics].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas; 40 ejercicios más el ⚡ (6 🎤; B4, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de B4.

[generics]: https://kotlinlang.org/docs/generics.html
[reified]: https://kotlinlang.org/docs/inline-functions.html#reified-type-parameters
[typealias]: https://kotlinlang.org/docs/type-aliases.html
[interop-variance]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#variant-generics
[kt-variance]: https://kt.academy/article/ak-variance
[leeds]: https://typealias.com/guides/illustrated-guide-covariance-contravariance/
[leeds-generics]: https://typealias.com/guides/ins-and-outs-of-generic-variance/

[↑ Volver al índice](#índice)
