# 15 · `interop` — Platform types, `@Jvm*`, Java y Kotlin en el mismo módulo

<!-- toc -->
## Índice

- [15 · `interop` — Platform types, `@Jvm*`, Java y Kotlin en el mismo módulo](#15--interop--platform-types-jvm-java-y-kotlin-en-el-mismo-módulo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Platform types: cuando Kotlin no sabe](#1-platform-types-cuando-kotlin-no-sabe)
    - [2. JSpecify: nulabilidad que Kotlin entiende](#2-jspecify-nulabilidad-que-kotlin-entiende)
    - [3. Excepciones comprobadas en el borde](#3-excepciones-comprobadas-en-el-borde)
    - [4. Lo estático: `object`, `companion`, `@JvmStatic`, `@JvmField`, `const`](#4-lo-estático-object-companion-jvmstatic-jvmfield-const)
    - [5. Argumentos por defecto y `@JvmOverloads`](#5-argumentos-por-defecto-y-jvmoverloads)
    - [6. Nombres: `@file:JvmName`, `@JvmName` y los alterados](#6-nombres-filejvmname-jvmname-y-los-alterados)
    - [7. Interfaces, records y colecciones](#7-interfaces-records-y-colecciones)
    - [8. Java y Kotlin en el mismo módulo](#8-java-y-kotlin-en-el-mismo-módulo)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.interop` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#01--interop--platform-types-jvm-java-y-kotlin-en-el-mismo-módulo) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/interop/Exercises.md) · [código Kotlin](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/interop/) · [código Java](../../../01-language/src/main/java/dev/raul/oskar/learning/kotlin/interop/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/interop/InteropTest.kt) · [prueba en Java](../../../01-language/src/test/java/dev/raul/oskar/learning/kotlin/interop/InteropJavaTest.java)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-25.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A llamar a Java desde Kotlin sin NPE escondidos, a escribir APIs Kotlin que Java use con naturalidad (sin
`Companion`, sin `INSTANCE`, con argumentos opcionales), a leer con `javap` lo que el compilador generó, y a tener Java
y Kotlin en el mismo módulo de Gradle.

[↑ Volver al índice](#índice)

## Teoría

### 1. Platform types: cuando Kotlin no sabe

Un método de Java sin anotaciones puede devolver `null` o no; el compilador no tiene cómo saberlo. Tratar todo como
nullable llenaría el código de `!!`, así que Kotlin usa un **platform type**, `String!`: un tipo que se puede usar como
`String` o como `String?`, y la responsabilidad queda en quien lo recibe. `LegacyRateTable.currencyName` es así. La
trampa está en no declarar el tipo: `fun rawName(…) = table.currencyName(code)` devuelve un `String!`, y el null viaja
sin que nadie lo compruebe hasta un `.length` lejano (`a platform type travels unchecked until its first use`). Si en
el borde se declara `String`, Kotlin inserta un chequeo y el NPE salta **ahí**, con el nombre de la llamada:
"currencyName(...) must not be null" (`declaring the type at the border checks it there`). Lo correcto es declarar
`String?` y tratar el null (`nameOrCode`). Las colecciones son `(Mutable)List<String!>!`: entran en una `List` o en
una `MutableList`. → [Null safety and platform types][platform]

[↑ Volver al índice](#índice)

### 2. JSpecify: nulabilidad que Kotlin entiende

Con anotaciones, el platform type desaparece. JSpecify es el estándar común (lo usan Spring 7, Reactor 3.9 y Guava):
`@NullMarked` en una clase o paquete dice "todo es no nulo salvo lo marcado", y `@Nullable` marca lo que puede faltar.
`LegacyFxClient.findRate` es un `BigDecimal?` de verdad: `findRate(…).scale()` no compila ("only safe (?.) or non-null
asserted (!!.) calls are allowed", medido), y pasarle `null` a un parámetro tampoco. Ese error es nuevo: en 2.0 era un
aviso y desde 2.1 es error (medido con `kotlinc` 2.0.21, 2.1.21 y 2.4.21). Subir de compilador puede romper el build
sin tocar el código propio. Mientras se migra, `-Xnullability-annotations=@org.jspecify.annotations:warn` lo baja a
aviso. El módulo fija `org.jspecify:jspecify` 1.0.1 y no pasa ninguna opción: el modo estricto es el de 2.4. →
[JSpecify support][jspecify-kt], [JSpecify: Start Here][jspecify-start]

[↑ Volver al índice](#índice)

### 3. Excepciones comprobadas en el borde

Kotlin no tiene excepciones comprobadas: `legacy.fetchRate` lanza `IOException` y Kotlin no obliga a atraparla
(`a checked exception from java passes through kotlin untouched`). `asFxRateClient` la deja pasar, y el
`TransferService` de `exceptions` la traduce a `FxUnavailable` conservando la `cause`; `strict` hace la traducción en el
propio adaptador. En la otra dirección, Java sí exige `throws`: sin `@Throws(IOException::class)`, `javac` rechaza el
`catch` ("exception IOException is never thrown in body of corresponding try statement", medido en
`InteropJavaTest`). Y una clase Java no puede implementar el `FxRateClient` de Kotlin lanzando `IOException`, porque
`rate` no la declara ("cannot implement … overridden method does not throw IOException", medido). →
[Checked exceptions][checked]

[↑ Volver al índice](#índice)

### 4. Lo estático: `object`, `companion`, `@JvmStatic`, `@JvmField`, `const`

Kotlin no tiene `static`. Un `object` es un singleton: Java lo usa como `Fees.INSTANCE.feeWithoutStatic(…)`. Un
`companion object` es un objeto dentro de la clase: Java escribe `Rates.Companion.parse(…)`. `@JvmStatic` genera
además un método `static` en la clase (`Fees.fee`, `Rates.of`); `@JvmField` deja un campo público sin getter
(`Rates.EMPTY`), y `const val` es un `static final` de verdad, que `javac` puede copiar en el llamador
(`Fees.BASIS_POINTS`). `jvm annotations shape what java sees` lo comprueba sobre la salida de `javap -p`, que la prueba
corre con `ToolProvider.findFirst("javap")` sin lanzar otro proceso. Un detalle que muestra `javap`: el constructor
`private` de `Rates` tiene un gemelo **público y sintético** con un `DefaultConstructorMarker`, para que el companion
lo pueda llamar. → [Static methods][static], [Static fields][fields]

[↑ Volver al índice](#índice)

### 5. Argumentos por defecto y `@JvmOverloads`

Java no tiene argumentos por defecto. Kotlin compila un constructor (o método) completo y uno sintético con una
máscara de bits que dice qué argumentos faltan; Java no ve el sintético. `@JvmOverloads` genera las sobrecargas
**quitando desde el final**: `TransferOrder` tiene constructores de 3, 4 y 5 parámetros (`JvmOverloads generates
constructors dropping from the end`), y no existe uno con `(from, to, amount, instant)`: desde Java,
`new TransferOrder("ACC-1", "ACC-2", one, true)` no compila ("boolean cannot be converted to String", medido). Por eso
los parámetros opcionales más usados van primero. → [Overloads generation][overloads]

[↑ Volver al índice](#índice)

### 6. Nombres: `@file:JvmName`, `@JvmName` y los alterados

Las funciones de nivel superior de `Api.kt` van a una clase `ApiKt`; con `@file:JvmName("BankApi")`, Java escribe
`BankApi.formatCents(…)`, y renombrar el archivo ya no rompe a los llamadores (`file JvmName and Throws are visible in
the bytecode`). `@JvmName` sobre una función resuelve choques ("platform declaration clash") y nombres alterados. Lo
que Java no puede usar bien: una `value class` en la firma (nombre alterado, lección `inline`), una función `suspend`
(Java ve `load(String, Continuation<? super String>)` que devuelve `Object`, medido), un tipo función (`Function1`, y
la lambda de Java debe devolver `Unit.INSTANCE`; una `fun interface` no). Un miembro `internal` queda `public` con el
nombre alterado (`member$módulo`); una función `internal` de nivel superior queda `public` sin alterar (medido): para
Java, `internal` no es una barrera. → [Handling signature clashes][jvmname]

[↑ Volver al índice](#índice)

### 7. Interfaces, records y colecciones

Desde 2.2, un método con cuerpo en una interfaz Kotlin es un método `default` de Java (`FeePolicy.fee`); hasta 2.1
quedaba abstracto, con el cuerpo en `FeePolicy$DefaultImpls`, y una clase Java tenía que escribirlo (medido con
`javap`). Como `FeePolicy` tiene un solo método abstracto, Java la implementa con una lambda. `@JvmRecord data class
FxQuote` `[1.5]` es un `record` (accesores `pair()`, no `getPair()`), con `jvmTarget` 16 o más y solo propiedades `val`
(`interface bodies are java default methods and JvmRecord is a record`). Y las colecciones de solo lectura no existen
para Java: `AccountRegistry.all` es un `java.util.List`, y `getAll().add(…)` desde Java **cambia el registro** (`a
read-only list is a mutable java list`). Un `listOf("USD", "EUR")` lanza `UnsupportedOperationException` en `add`, pero
acepta `set` (es un `Arrays.asList`, medido). Para proteger el estado se devuelve una copia (`snapshot`). Kotlin además
comprueba cada parámetro no nulo de una función pública: `label(null)` desde Java lanza "Parameter specified as
non-null is null: method …label, parameter code" (medido). → [Default methods in interfaces][default-methods],
[Mapped types][collections]

[↑ Volver al índice](#índice)

### 8. Java y Kotlin en el mismo módulo

Con el plugin `kotlin("jvm")`, `src/main/java` y `src/test/java` se compilan solos: primero `kotlinc`, que **lee el
código fuente de Java** para resolver los tipos, y después `javac`, con las clases de Kotlin en el classpath. Por eso
el Java puede usar Kotlin y el Kotlin puede usar Java en el mismo módulo, en cualquier dirección. `javac` corre con
`-Xlint:all -Werror` (un aviso de Java rompe el build: medido con un tipo crudo, "warnings found and -Werror
specified"); en Kotlin no se pone `allWarningsAsErrors`, porque el módulo tiene avisos a propósito (`CollectionsTest`).
`InteropJavaTest` es una prueba JUnit en Java que usa la API Kotlin; corre con las demás en `--tests '*.interop.*'`. →
[Mixing Java and Kotlin][mixing], [Calling Kotlin from Java][kotlin-from-java]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=interop
./gradlew -p 01-language test --tests '*.interop.*'      # InteropTest (Kotlin) e InteropJavaTest (Java)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `LegacyRateTable.java` y `LegacyFxClient.java` (en `src/main/java`): el Java heredado, sin anotar y con JSpecify.
2. `Platform.kt`: `rawName`, `requiredName` y `nameOrCode`; `rateOrOne`, `asFxRateClient` y `strict`.
3. `Api.kt`: `BankApi` (`formatCents`, `readStatement`), `Fees`, `Rates`, `TransferOrder`, `FeePolicy`, `FxQuote`,
   `AccountRegistry`.
4. `InteropTest.kt` (con `javap`) y después `InteropJavaTest.java`: la misma API vista desde Java. `Main.kt` imprime los
   métodos públicos de cada clase.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `LegacyRateTable.java`, `LegacyFxClient.java` | Java sin anotar (platform types) y con JSpecify (`@NullMarked`, `@Nullable`), una excepción comprobada | `LegacyRateTable`, `currencyName`, `codes`, `LegacyFxClient`, `findRate`, `fetchRate` | `InteropTest` (`a platform type travels unchecked until its first use`, `jspecify nullable is a real nullable type`) |
| `Platform.kt` | El borde con Java: dónde se declara el tipo, el adaptador al `FxRateClient` | `rawName`, `requiredName`, `nameOrCode`, `rateOrOne`, `asFxRateClient`, `strict` | `InteropTest` (`declaring the type at the border checks it there`, `a checked exception from java passes through kotlin untouched`) |
| `Api.kt` | Una API Kotlin para Java: `@file:JvmName`, `@Throws`, `object`, `companion`, `@JvmStatic`, `@JvmField`, `const`, `@JvmOverloads`, `default`, `@JvmRecord`, colecciones | `BankApi`, `formatCents`, `readStatement`, `readStatementUnchecked`, `Fees`, `Rates`, `TransferOrder`, `FeePolicy`, `FxQuote`, `AccountRegistry` | `InteropTest` (`jvm annotations shape what java sees`, `JvmOverloads generates constructors dropping from the end`, `file JvmName and Throws are visible in the bytecode`, `interface bodies are java default methods and JvmRecord is a record`, `a read-only list is a mutable java list`) e `InteropJavaTest` (los cinco casos) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Calling Java from Kotlin][java-interop] (kotlinlang.org): platform types, anotaciones de nulabilidad (con la
  sección de [JSpecify][jspecify-kt]), SAM y excepciones comprobadas.
- [Calling Kotlin from Java][kotlin-from-java]: propiedades, `@JvmName`, `@JvmStatic`, `@JvmField`, `@JvmOverloads`,
  `@Throws`, métodos `default`.
- [Mixing Java and Kotlin][mixing] y [Configure a Gradle project][gradle] (el plugin `kotlin("jvm")` con Java en el
  módulo).

**Lecturas**

- [JSpecify: Start Here][jspecify-start] y su [Nullness User Guide][jspecify-guide] (jspecify.dev): qué es `@NullMarked`,
  cómo se anota un paquete y cómo lo leen las herramientas.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código Kotlin y Java, 9 pruebas en Kotlin y 5 en Java; 40 ejercicios más el ⚡ (6 🎤; B4, tanda 3); 0
  resueltos en `practice/`.
- **Falta:** nada de B4.

[java-interop]: https://kotlinlang.org/docs/java-interop.html
[platform]: https://kotlinlang.org/docs/java-interop.html#null-safety-and-platform-types
[jspecify-kt]: https://kotlinlang.org/docs/java-interop.html#jspecify-support
[checked]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#checked-exceptions
[static]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#static-methods
[fields]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#static-fields
[overloads]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#overloads-generation
[jvmname]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#handling-signature-clashes-with-jvmname
[default-methods]: https://kotlinlang.org/docs/java-to-kotlin-interop.html#default-methods-in-interfaces
[collections]: https://kotlinlang.org/docs/java-interop.html#mapped-types
[kotlin-from-java]: https://kotlinlang.org/docs/java-to-kotlin-interop.html
[mixing]: https://kotlinlang.org/docs/mixing-java-kotlin-intellij.html
[gradle]: https://kotlinlang.org/docs/gradle-configure-project.html
[jspecify-start]: https://jspecify.dev/docs/start-here/
[jspecify-guide]: https://jspecify.dev/docs/user-guide/

[↑ Volver al índice](#índice)
