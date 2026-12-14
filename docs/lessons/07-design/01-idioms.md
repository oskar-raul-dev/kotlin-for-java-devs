# 01 · `idioms` — Effective Kotlin

<!-- toc -->
## Índice

- [01 · `idioms` — Effective Kotlin](#01--idioms--effective-kotlin)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Código que compila no es código que se aprueba](#1-código-que-compila-no-es-código-que-se-aprueba)
    - [2. Effective Java, leído desde Kotlin](#2-effective-java-leído-desde-kotlin)
    - [3. Extensión o miembro: la resolución es estática](#3-extensión-o-miembro-la-resolución-es-estática)
    - [4. Null-safety sin `!!`](#4-null-safety-sin-)
    - [5. El tipo justo: estados y valores](#5-el-tipo-justo-estados-y-valores)
    - [6. `require`, `check` y de quién es la culpa](#6-require-check-y-de-quién-es-la-culpa)
    - [7. Inmutable por defecto y colecciones que no se filtran](#7-inmutable-por-defecto-y-colecciones-que-no-se-filtran)
    - [8. Scope functions con medida](#8-scope-functions-con-medida)
    - [9. Una revisión automática mínima y el rescate de legado](#9-una-revisión-automática-mínima-y-el-rescate-de-legado)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `07-design` · **Paquete:** `dev.raul.oskar.learning.kotlin.idioms` · **Caso:** Ambos (revisión de código del Banco y del Mercado)
**Enlaces:** [temario](../../Temario.md#07--idioms--effective-kotlin) · [ejercicios](../../../07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/idioms/Exercises.md) · [código](../../../07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/idioms/) · [pruebas](../../../07-design/src/test/kotlin/dev/raul/oskar/learning/kotlin/idioms/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir Kotlin que un equipo Kotlin aprueba en una revisión: inmutable por defecto, null-safety sin `!!`, el tipo
justo para cada cosa y la stdlib en vez de utilidades propias. La lección pone lado a lado código "portado de Java tal
cual" y su versión idiomática, mide lo que un revisor marca con una revisión automática mínima, y deja el material del
⚡: una clase dios heredada para rescatar.

[↑ Volver al índice](#índice)

## Teoría

### 1. Código que compila no es código que se aprueba

El convertidor de Java a Kotlin del IDE produce código que compila y se comporta igual, pero que en una revisión de un
equipo Kotlin vuelve lleno de comentarios: `var` nullables por todos lados, `!!`, `Optional`, objetos `…Utils`,
getters escritos a mano. `JavaStyle.kt` reúne esos estilos (`MoneyUtils`, `FlaggedAccount`, `LeakyWatchlist`,
`OptionalAccounts`, `legacyDebit`) e `Idiomatic.kt` las mismas ideas como se escriben en Kotlin. Las pruebas comparan
comportamiento: la diferencia no es qué hace el código sino cuánto dice su forma sobre la intención. →
[Idioms][idioms], [Coding conventions][conventions]

[↑ Volver al índice](#índice)

### 2. Effective Java, leído desde Kotlin

Muchos ítems de *Effective Java* los resuelve el lenguaje; otros siguen vigentes:

| Effective Java | En Kotlin |
|---|---|
| 1. Fábricas estáticas | `companion object { fun of(…) }`, funciones de nivel superior |
| 2. Builder ante muchos parámetros | Parámetros con nombre y por defecto (`TransferRequest`) |
| 10–11. `equals`/`hashCode` | `data class` (para valores, no para entidades) |
| 17. Minimizar la mutabilidad | `val`, colecciones de solo lectura, clases `final` por defecto |
| 19. Diseñar para herencia o prohibirla | Clases `final` por defecto; `open` es explícito |
| 55. `Optional` con criterio | `T?` con `?.` y `?:` |
| 69–72. Excepciones para lo excepcional | Igual; Kotlin no tiene excepciones verificadas (ver `fp`) |

*Effective Kotlin* (Marcin Moskała) toma ese formato y agrega lo propio del lenguaje: seguridad ante nulos, tipos que
expresan estados, legibilidad de las scope functions, cuándo una extensión. El curso tiene su propio índice en
`docs/EffectiveKotlin.md` (fase B9). → [Effective Java][ej], [Effective Kotlin][ek]

[↑ Volver al índice](#índice)

### 3. Extensión o miembro: la resolución es estática

Una función de extensión se ve como un miembro (`money.format()`), pero es una función estática con el receptor como
primer parámetro. Por eso se resuelve por el **tipo declarado** de la expresión, no por el tipo real del objeto: con
`val a: BankAccount = SavingsAccount(…)`, `a.kind()` llama a la extensión de `BankAccount` aunque el objeto sea un
ahorro (prueba `extensions are resolved by the declared type - they are not polymorphic`). Y un miembro con la misma
firma gana siempre: la extensión `BankAccount.describe()` nunca se llama y el compilador avisa
`EXTENSION_SHADOWED_BY_MEMBER`. Regla práctica: extensión para utilidades sobre la API pública de un tipo (sobre todo
tipos que no son tuyos); miembro para lo que es contrato del tipo, necesita estado privado o debe ser polimórfico. →
[Extensions][extensions]

[↑ Volver al índice](#índice)

### 4. Null-safety sin `!!`

En Java, `@Nullable` es un comentario que el compilador ignora; en Kotlin, `T?` es otro tipo. Cada `!!` es una decisión
pendiente: si el valor puede faltar, se maneja (`?.`, `?:`, `let`); si no puede, el tipo debe decirlo o se valida con
`requireNotNull(x) { "mensaje" }`, que falla con contexto en vez de con un `NullPointerException` anónimo. `Optional`
compila, pero agrega una envoltura que el lenguaje ya resuelve (`OptionalAccounts` frente a `Accounts`, prueba
`nullable types replace Optional`). → [Null safety][null-safety]

[↑ Volver al índice](#índice)

### 5. El tipo justo: estados y valores

Banderas `boolean` para el estado permiten combinaciones imposibles (`FlaggedAccount` congelada y cerrada a la vez). Un
`sealed interface AccountStatus` con `Open`, `Frozen(reason)` y `Closed` hace que esos estados no existan, y el `when`
exhaustivo (`canDebit`) deja de compilar cuando se agrega un estado sin cubrirlo. Para valores, `data class` da
igualdad por contenido, `copy` y desestructuración; para identificadores, `value class` (ver `architecture`). Para
entidades con identidad mutable o de JPA, `data class` es un error: `equals` y `hashCode` cambian con el id (ejercicio
12). → [Sealed classes][sealed], [Data classes][data]

[↑ Volver al índice](#índice)

### 6. `require`, `check` y de quién es la culpa

`require(cond) { … }` lanza `IllegalArgumentException`: el que llamó pasó algo inválido. `check(cond) { … }` lanza
`IllegalStateException`: el estado no permite la operación. `requireNotNull` y `checkNotNull` hacen lo mismo con nulos
y además hacen *smart cast*. `debit` usa los dos; `legacyDebit` lanza `RuntimeException` en ambos casos y quien atrapa
no puede distinguirlos (prueba `require blames the caller and check blames the state`). → [Exceptions][exceptions]

[↑ Volver al índice](#índice)

### 7. Inmutable por defecto y colecciones que no se filtran

`List` en Kotlin es una vista de solo lectura, no una lista inmutable: si una clase expone su `MutableList` interna
como `List`, el que la lee ve los cambios posteriores y, con un cast, puede modificarla (`LeakyWatchlist`, prueba `a
mutable list exposed as List changes under the reader`). `Watchlist` devuelve una copia (`toList()`). Lo mismo con
`var`: una propiedad que no cambia es `val`, y un acumulador se reemplaza por `fold`/`sumOf`. Las clases son `final` por
defecto, al revés que en Java.

[↑ Volver al índice](#índice)

### 8. Scope functions con medida

`let`, `run`, `with`, `apply` y `also` existen para cosas distintas: `apply` configura un objeto y lo devuelve; `also`
agrega un efecto lateral; `let` transforma (sobre todo un nulable); `run`/`with` agrupan llamadas sobre un receptor. Más
de dos anidadas en una expresión dejan de leerse (¿qué es `it`? ¿qué es `this`?); una variable local con nombre suele
ser mejor (ejercicio 15). → [Scope functions][scope]

[↑ Volver al índice](#índice)

### 9. Una revisión automática mínima y el rescate de legado

`review` (en `Review.kt`) cuenta por texto lo que un revisor marca (`Smell`: `BANG_BANG`, `VAR`, `OPTIONAL`,
`EXPOSED_MUTABLE`, `DATA_CLASS_ENTITY`, `JAVA_UTILS`), sin contar comentarios ni cadenas. No reemplaza a detekt
(`08 · quality`) ni a un revisor: sirve para **medir**. Sobre `LegacyTransferService` (unas 290 líneas, el material
del ⚡) cuenta 68 `!!` y 55 `var` (medido al escribir la lección). Ese archivo no se arregla en la lección: el ⚡ pide
primero pruebas de caracterización (un *golden master* que fija lo que el código hace hoy, incluidos sus errores) y
después el refactor, con las mismas pruebas en verde antes y después. → [Characterization test][characterization]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 07-design run -Plesson=idioms
./gradlew -p 07-design test --tests '*.idioms.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `JavaStyle.kt` e `Idiomatic.kt` lado a lado.
2. `Dispatch.kt`: la extensión que no es polimórfica y la que nunca se llama.
3. `Review.kt`: qué cuenta la revisión automática y por qué ignora comentarios y cadenas.
4. `LegacyTransferService.kt`: el material del ⚡ (léelo como revisor: ¿cuántos comentarios dejarías?).
5. `IdiomsTest.kt` y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `JavaStyle.kt` | Kotlin con estilo de Java: utilidades, banderas, lista filtrada, `Optional`, `RuntimeException` | `MoneyUtils`, `FlaggedAccount`, `LeakyWatchlist`, `OptionalAccounts`, `legacyDebit` | `IdiomsTest` (todas las de comparación) |
| `Idiomatic.kt` | Las mismas ideas en Kotlin: extensión, estado sellado, copia defensiva, `T?`, `require`/`check`, parámetros por defecto | `format`, `AccountStatus`, `canDebit`, `Watchlist`, `Accounts`, `debit`, `TransferRequest` | `IdiomsTest` (`an extension reads like a member …`, `boolean flags allow impossible states …`, `nullable types replace Optional`, `require blames the caller …`, `named and default parameters replace a builder …`) |
| `Dispatch.kt` | Resolución estática de extensiones y miembro que gana | `BankAccount`, `SavingsAccount`, `kind`, `describe` | `IdiomsTest` (`extensions are resolved by the declared type …`) |
| `Review.kt` | Revisión automática mínima por texto | `Smell`, `ReviewReport`, `review`, `stripCommentsAndStrings` | `IdiomsTest` (`the review counts what a Kotlin team flags in a PR`, `the review ignores comments and strings`) |
| `LegacyTransferService.kt` | La clase dios del ⚡, sin refactorizar | `LegacyTransferService`, `parseCents`, `formatCents` | `IdiomsTest` (`the legacy service is the baseline …`, `the legacy service behaves as documented …`) |
| `Main.kt` | El recorrido | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Idioms][idioms] y [Coding conventions][conventions] (kotlinlang.org): el estilo que espera un equipo Kotlin.
- [Extensions][extensions], [Null safety][null-safety], [Sealed classes][sealed], [Data classes][data],
  [Scope functions][scope] y [Exceptions][exceptions].

**Lecturas**

- [Effective Kotlin][ek] (Marcin Moskała, Kt. Academy): los ítems de la lección con más profundidad.
- [Effective Java][ej] (Joshua Bloch): el original, para ver qué resuelve el lenguaje y qué no.
- [Characterization test][characterization] (Wikipedia): la técnica de Michael Feathers para el ⚡.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas; 40 ejercicios más el ⚡ (6 🎤; B9, tanda 1) con su material
  (`LegacyTransferService`); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección; [`docs/EffectiveKotlin.md`](../../EffectiveKotlin.md) ya existe (B9, tanda 3).

[idioms]: https://kotlinlang.org/docs/idioms.html
[conventions]: https://kotlinlang.org/docs/coding-conventions.html
[extensions]: https://kotlinlang.org/docs/extensions.html
[null-safety]: https://kotlinlang.org/docs/null-safety.html
[sealed]: https://kotlinlang.org/docs/sealed-classes.html
[data]: https://kotlinlang.org/docs/data-classes.html
[scope]: https://kotlinlang.org/docs/scope-functions.html
[exceptions]: https://kotlinlang.org/docs/exceptions.html
[ek]: https://kt.academy/book/effectivekotlin
[ej]: https://www.oracle.com/java/technologies/effectivejava.html
[characterization]: https://en.wikipedia.org/wiki/Characterization_test

[↑ Volver al índice](#índice)
