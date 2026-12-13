# 01 · `kotlin25` — Lo nuevo de 2.5 cuando salga estable

<!-- toc -->
## Índice

- [01 · `kotlin25` — Lo nuevo de 2.5 cuando salga estable](#01--kotlin25--lo-nuevo-de-25-cuando-salga-estable)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Estable, experimental y por qué importa](#1-estable-experimental-y-por-qué-importa)
    - [2. Lo que se vuelve estable en 2.5.0](#2-lo-que-se-vuelve-estable-en-250)
    - [3. Bloques y extensiones de `companion` (experimental)](#3-bloques-y-extensiones-de-companion-experimental)
    - [4. Clases `value` completas y objetos `value` (experimental)](#4-clases-value-completas-y-objetos-value-experimental)
    - [5. La stdlib: `Boolean` y puntos de código (experimental)](#5-la-stdlib-boolean-y-puntos-de-código-experimental)
    - [6. Medir: `version-probes.sh`](#6-medir-version-probessh)
    - [7. Por qué fuera del composite (y por qué la base no sube)](#7-por-qué-fuera-del-composite-y-por-qué-la-base-no-sube)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `26-kotlin-next` · **Paquete:** `dev.raul.oskar.learning.kotlin.kotlin25` · **Caso:** — (ejemplos con el vocabulario de los dos casos)
**Enlaces:** [temario](../../Temario.md#26--kotlin25--lo-nuevo-de-25-cuando-salga-estable) · [ejercicios](../../../26-kotlin-next/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotlin25/Exercises.md) · [código](../../../26-kotlin-next/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotlin25/) · [pruebas](../../../26-kotlin-next/src/test/kotlin/dev/raul/oskar/learning/kotlin/kotlin25/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A seguir una versión nueva de Kotlin sin subir la base: qué trae 2.5.0 (estable desde el 2 de diciembre de 2026), qué
es estable y qué experimental, y cómo medirlo con la misma herramienta que el resto del curso
(`scripts/version-probes.sh`). La sección corre con Kotlin 2.5.0, fuera del composite, mientras todo lo demás sigue en
2.4.21.

[↑ Volver al índice](#índice)

## Teoría

### 1. Estable, experimental y por qué importa

Kotlin publica cada característica con un nivel de estabilidad: **experimental** (puede cambiar o desaparecer; pide una
opción del compilador o un `@OptIn`), **alfa**, **beta** y **estable** (compatible hacia adelante). Las notas de versión
dicen en qué nivel está cada cosa, y los KEEP (*Kotlin Evolution and Enhancement Process*) explican el diseño. En Java
el equivalente son las *preview features* (`--enable-preview`): la misma idea, otra forma de pedirla. La lección separa
las dos cosas en dos archivos: `Stable.kt` compila sin opciones; `Experimental.kt` solo con las opciones de
`build.gradle.kts`. → [Estabilidad de los componentes][stability], [Principios de evolución][evolution]

[↑ Volver al índice](#índice)

### 2. Lo que se vuelve estable en 2.5.0

| Característica | En 2.4.21 (medido) | En 2.5.0 (medido) | La lección |
|---|---|---|---|
| Desestructuración por nombre `(val price, val ticker) = t` | `exp` ("only available since language version 2.5") | `ok` | `describeByName` |
| `kotlin.math.TAU` | `no` | `ok` | `fractionOfTurn` |
| `KCallable.container` | `no` | `ok` | `ownerName` |
| Constantes de compilación mejoradas, `@IntroducedAt`, chequeo de valor de retorno sin usar | — | estables según las notas | ejercicios 18 y 19 |

La desestructuración por nombre corrige un error clásico: `val (a, b) = tick` toma `component1()` y `component2()` por
**posición**, así que si alguien reordena las propiedades de la `data class`, el código sigue compilando con los valores
cambiados. La forma nueva, con `val` dentro de los paréntesis, toma cada propiedad por su **nombre**. La vieja no cambia
de significado (prueba `name-based destructuring ignores the order and positional destructuring does not`).
`container` da la clase que declara una propiedad o función sin castear a clases internas de `kotlin-reflect`
(prueba `KCallable container gives the declaring class`; leerlo en ejecución pide `kotlin-reflect`). →
[Novedades de 2.5.0][whatsnew], [Desestructuración][destructuring]

[↑ Volver al índice](#índice)

### 3. Bloques y extensiones de `companion` (experimental)

En Java, un miembro "del tipo" es `static`. En Kotlin hasta 2.4 había que declarar un `companion object` (un objeto de
verdad, `Money.Companion`) y, para que Java lo viera como estático, `@JvmStatic`. 2.5.0 trae, como experimental:

- **Bloques `companion { }`** dentro de la clase: funciones y propiedades del tipo **sin** objeto; en la JVM salen como
  miembros estáticos (prueba `a companion block member compiles to a static method of the class`: `getZero` y
  `ofUnits` son `static` y no existe `Money$Companion`).
- **Extensiones de `companion`** de nivel superior (`companion val Money.OneCent`): se usan como `Money.OneCent` aunque
  `Money` no declare nada, útil para tipos ajenos.

Medido: el compilador 2.4.21 ya reconocía la característica detrás de `-Xcompanion-blocks-and-extensions`; 2.5.0 la
mantiene experimental. → [Novedades de 2.5.0][whatsnew], [Objetos y companion][objects]

[↑ Volver al índice](#índice)

### 4. Clases `value` completas y objetos `value` (experimental)

Hasta 2.4, una `value class` envolvía **una** propiedad (`@JvmInline value class Cents(val v: Long)`, lo de `01 · oop`
y `06 · bytecode`). 2.5.0 permite, como experimental (`-Xfull-value-classes`), clases `value` con varias propiedades
(`Quote(bid, ask)`): el conjunto de propiedades **es** el valor y la identidad del objeto no importa. Generan `equals`,
`hashCode` y `toString` como una `data class`, pero no `copy()` ni `componentN()` (prueba `a full value class compares
by value and has no copy`). Pueden ser abstractas y selladas (la invariante vive en el padre) y existen **objetos
`value`** sin propiedades (`value object Unknown`, prueba `a value object stands for a single value`).

La relación con la JVM es Project Valhalla: clases de valor sin identidad que la JVM puede aplanar en memoria. En la JVM
21 de hoy no hay aplanado: el beneficio es semántico (no depender de `===`) y de preparación. Medido: con 2.4.21 la
opción existía como `-XXLanguage:+FullValueClasses`. → [Clases inline][inline], [Valhalla][valhalla]

[↑ Volver al índice](#índice)

### 5. La stdlib: `Boolean` y puntos de código (experimental)

- `onTrue { }`, `onFalse { }` e `ifOrNull(cond) { }` (opt-in `ExperimentalStdlibApi`): actuar según un `Boolean` sin
  perderlo, o producir un valor o `null` (prueba `onTrue onFalse and ifOrNull keep the Boolean`).
- `CodePoint` y `asCodePointSequence()` en `kotlin.text.unicode` (opt-in `ExperimentalUnicodeApi`): un `Char` es una
  unidad UTF-16, y un emoji como 💸 ocupa **dos** (`"Pago 💸".length` es 7 y tiene 6 puntos de código). En la JVM ya
  existía `String.codePoints()` de Java; lo nuevo es que sirve en todas las plataformas. Medido: la propiedad que dice
  cuántos `Char` ocupa se llama `size` (no `charCount`) (prueba `an emoji is one code point and two chars`). →
  [Opt-in][optin]

[↑ Volver al índice](#índice)

### 6. Medir: `version-probes.sh`

El script compila un ejemplo de una línea con cada `kotlinc` instalado con SDKMAN y clasifica el resultado (`ok`, `exp`,
`dep`, `no`). Para 2.5 se agregaron diez construcciones (`companion-block`, `companion-extension`, `full-value-class`,
`value-object`, `name-destructuring`, `tau`, `on-true`, `if-or-null`, `code-point`, `callable-container`). Una
limitación de su heurística: `value-object` sale `no` en 2.5.0 porque el primer error ("value classes without
'@JvmInline' annotation are not yet supported") no dice "experimental"; con `-Xfull-value-classes` compila (medido). La
tabla completa con la columna 2.5 es el ejercicio 40.

```bash
VERSIONS="2.3.21 2.4.21 2.5.0" scripts/version-probes.sh companion-block full-value-class name-destructuring tau
```

[↑ Volver al índice](#índice)

### 7. Por qué fuera del composite (y por qué la base no sube)

El composite de la raíz incluye secciones que fijan cada una su versión, pero la regla del curso es que la base cambia
de versión solo por decisión del plan (`docs/Versions.md`, todos los `build.gradle.kts`, el README y `CLAUDE.md` a la
vez). `26-kotlin-next` usa el wrapper de la raíz con `-p` y declara `kotlin("jvm") version "2.5.0"` solo para sí. Un
compilador 2.4.21 con `-language-version 2.5` **no** es Kotlin 2.5: activa lo que 2.4 ya implementa de 2.5 y avisa que
no hay garantías (ejercicio 24).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 26-kotlin-next run --console=plain
./gradlew -p 26-kotlin-next test
VERSIONS="2.4.21 2.5.0" scripts/version-probes.sh name-destructuring tau callable-container   # kotlinc 2.5.0 con SDKMAN
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `build.gradle.kts`: Kotlin 2.5.0 y las opciones experimentales, cada una explicada.
2. `Stable.kt`: lo que compila sin opciones.
3. `Experimental.kt`: lo que pide opciones o `@OptIn`.
4. `Kotlin25Test.kt` y `Main.kt`. Después, `scripts/version-probes.sh` con las construcciones nuevas.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Stable.kt` | Lo estable en 2.5.0 | `Tick`, `describeByName`, `describeByPosition`, `fractionOfTurn`, `ownerName`, `Account` | `Kotlin25Test` (`name-based destructuring …`, `TAU is two PI`, `KCallable container gives the declaring class`) |
| `Experimental.kt` | Lo experimental en 2.5.0 | `Money` (bloque `companion`), `OneCent`, `Quote`, `Lookup`, `Found`, `Unknown`, `lookup`, `watch`, `marketBanner`, `codePoints`, `utf16Size` | `Kotlin25Test` (`companion blocks and companion extensions …`, `a companion block member compiles to a static method …`, `a full value class compares by value and has no copy`, `a value object stands for a single value`, `onTrue onFalse and ifOrNull keep the Boolean`, `an emoji is one code point and two chars`) |
| `Main.kt` | Todo junto | `main` | `runs on the 2_5 compiler and stdlib` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Novedades de Kotlin 2.5.0][whatsnew]: la fuente de todo lo de esta lección.
- [Estabilidad de los componentes][stability] y [principios de evolución del lenguaje][evolution].
- [Opt-in][optin], [clases inline][inline], [desestructuración][destructuring] y [objetos y companion][objects].
- [Versiones de Kotlin][releases]: calendario y compatibilidad.

**Lecturas**

- [KEEP][keep] (GitHub): las propuestas de diseño (bloques de companion, clases value, desestructuración por nombre).
- [El blog de Kotlin][blog]: los artículos de cada característica grande.
- [Project Valhalla][valhalla] (OpenJDK): las clases de valor en la JVM.
- [YouTrack de Kotlin][youtrack]: donde se sigue cada característica experimental.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas con Kotlin 2.5.0; 40 ejercicios sin ⚡ (la lección es un radar); 10 construcciones
  nuevas en `scripts/version-probes.sh` (B10); 0 resueltos en `practice/`.
- **Falta:** la columna 2.5 completa de la referencia (ejercicio 40) y decidir, aparte, si la base sube a 2.5.

[whatsnew]: https://kotlinlang.org/docs/whatsnew25.html
[stability]: https://kotlinlang.org/docs/components-stability.html
[evolution]: https://kotlinlang.org/docs/kotlin-evolution-principles.html
[optin]: https://kotlinlang.org/docs/opt-in-requirements.html
[inline]: https://kotlinlang.org/docs/inline-classes.html
[destructuring]: https://kotlinlang.org/docs/destructuring-declarations.html
[objects]: https://kotlinlang.org/docs/object-declarations.html
[releases]: https://kotlinlang.org/docs/releases.html
[keep]: https://github.com/Kotlin/KEEP
[blog]: https://blog.jetbrains.com/kotlin/
[valhalla]: https://openjdk.org/projects/valhalla/
[youtrack]: https://youtrack.jetbrains.com/issues/KT

[↑ Volver al índice](#índice)
