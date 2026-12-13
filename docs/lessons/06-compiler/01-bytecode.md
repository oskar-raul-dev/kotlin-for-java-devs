# 01 · `bytecode` — Lambdas, `companion`, `value class`, propiedades

<!-- toc -->
## Índice

- [01 · `bytecode` — Lambdas, `companion`, `value class`, propiedades](#01--bytecode--lambdas-companion-value-class-propiedades)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un mismo destino: la JVM](#1-un-mismo-destino-la-jvm)
    - [2. Propiedades: campo + accesores](#2-propiedades-campo--accesores)
    - [3. Lo estático: `const`, `object`, `companion`, nivel superior](#3-lo-estático-const-object-companion-nivel-superior)
    - [4. Valores por defecto y sobrecargas](#4-valores-por-defecto-y-sobrecargas)
    - [5. `data class` y `@JvmRecord`](#5-data-class-y-jvmrecord)
    - [6. `value class`: el envoltorio que (casi) desaparece](#6-value-class-el-envoltorio-que-casi-desaparece)
    - [7. Lambdas: `invokedynamic` desde 2.0](#7-lambdas-invokedynamic-desde-20)
    - [8. `inline`: copiar tiene precio](#8-inline-copiar-tiene-precio)
    - [9. Comprobaciones de nulos en la frontera](#9-comprobaciones-de-nulos-en-la-frontera)
    - [10. `when` sobre `String` y `@Metadata`](#10-when-sobre-string-y-metadata)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `06-compiler` · **Paquete:** `dev.raul.oskar.learning.kotlin.bytecode` · **Caso:** — (vocabulario del Banco y del Mercado)
**Enlaces:** [temario](../../Temario.md#06--bytecode--lambdas-companion-value-class-propiedades) · [ejercicios](../../../06-compiler/bytecode/src/main/kotlin/dev/raul/oskar/learning/kotlin/bytecode/Exercises.md) · [código](../../../06-compiler/bytecode/src/main/kotlin/dev/raul/oskar/learning/kotlin/bytecode/) · [pruebas](../../../06-compiler/bytecode/src/test/kotlin/dev/raul/oskar/learning/kotlin/bytecode/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. Todo lo que se afirma del
> bytecode está medido con kotlinc 2.4.21, JVM target 21, y lo comprueba `BytecodeTest`.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A leer el bytecode que genera Kotlin para sus construcciones (con `javap`, desde una prueba), a saber qué cuesta cada
una y a predecir cómo la ve un cliente Java. Es la otra mitad de `01 · interop`: allá se diseñaba la frontera, aquí se
mira qué hay debajo.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un mismo destino: la JVM

`kotlinc` y `javac` producen el mismo formato (`.class`, la especificación de la JVM). La JVM no sabe nada de
propiedades, nulabilidad, `object`, funciones de nivel superior ni valores por defecto: todo eso se **traduce** a
clases, campos y métodos que Java ya conoce, más una anotación `@kotlin.Metadata` con lo que se perdió en la traducción.
Leer esa traducción explica casi todas las sorpresas de interop y de rendimiento. La herramienta es `javap` (viene con
el JDK); `Javap.kt` la llama sin lanzar otro proceso con `ToolProvider.findFirst("javap")`, igual que hacía
`01 · interop`. Opciones: `-p` (también privados), `-c` (instrucciones), `-v` (todo, con el *constant pool*). →
[`javap`][javap], [JVM Specification (SE 21)][jvms]

[↑ Volver al índice](#índice)

### 2. Propiedades: campo + accesores

En Java se escribe el campo privado y sus getters/setters (o se delega en Lombok). En Kotlin una propiedad **es** esa
terna: `val id` → campo `private final` + `getId()`; `var balanceCents` → además `setBalanceCents(long)` (`Account` en
`Constructs.kt`). Los accesores son `final` porque las clases de Kotlin son cerradas por defecto. Dos excepciones:

- **`@JvmField`** deja el campo público y no genera métodos (útil para constantes de interop o rendimiento extremo).
- **`lateinit var`** expone el campo como **público** (medido: `public java.lang.String owner`), para que frameworks de
  inyección puedan asignarlo; el getter comprueba y lanza `UninitializedPropertyAccessException` con el nombre de la
  propiedad, no un NPE (prueba `lateinit exposes its field and checks on every read`).

`private` en Kotlin sobre una propiedad elimina los accesores: el acceso es directo al campo. → [Propiedades][props],
[Calling Kotlin from Java][k2j]

[↑ Volver al índice](#índice)

### 3. Lo estático: `const`, `object`, `companion`, nivel superior

Kotlin no tiene `static`. Lo reemplaza con cuatro construcciones, y cada una deja algo distinto:

| Kotlin | Bytecode (medido) | Desde Java |
|---|---|---|
| `const val MAX = 1_000_000L` en `object Limits` | campo `static final` y, en cada uso, **el número copiado** (`ldc2_w … long 1000000l`) | `Limits.MAX_TRANSFER_CENTS` |
| `val dailyCents` en `object Limits` | campo privado + `getDailyCents()` sobre `Limits.INSTANCE` | `Limits.INSTANCE.getDailyCents()` |
| `companion object { fun of() }` en `TransferId` | clase anidada `TransferId$Companion` + campo estático `Companion` | `TransferId.Companion.of(…)` |
| `@JvmStatic fun parse()` en el companion | lo anterior **y** un `static` en `TransferId` | `TransferId.parse(…)` |
| `fun balanceAfter()` en `Ledgers.kt` con `@file:JvmName("Ledgers")` | método `static` en la clase `Ledgers` (sin la anotación, `LedgersKt`) | `Ledgers.balanceAfter(…)` |

La trampa de `const`: como el valor se copia en el llamador, cambiar la constante de una librería no cambia a los
clientes ya compilados (igual que `static final` primitivo en Java). La de `object`: se inicializa al cargar su clase
(seguro entre hilos, por las reglas de inicialización de la JVM), y si su inicializador lanza, la primera lectura da
`ExceptionInInitializerError` y **todas las siguientes** `NoClassDefFoundError: Could not initialize class` (prueba
`an object whose init throws is unusable forever after`). En un log de producción se ve solo el segundo error, lejos de
la causa. → [Declaraciones `object`][objects]

[↑ Volver al índice](#índice)

### 4. Valores por defecto y sobrecargas

Java resuelve los opcionales con sobrecargas o builders. Kotlin genera **un** método con todos los parámetros y otro
sintético `fee$default(long, int, long, int mask, Object)`: el llamador Kotlin pone en la máscara un bit por cada
parámetro omitido, y `$default` sustituye esos argumentos y llama al real. El último `Object` está reservado (siempre
`null`). Java no ve "parámetros opcionales": solo `fee(long, int, long)`. `@JvmOverloads` genera además sobrecargas
reales de derecha a izquierda (`feeForJava(long)`, `feeForJava(long, int)`). La `data class` usa el mismo mecanismo en
`copy$default`. → [Calling Kotlin from Java: overloads][k2j]

[↑ Volver al índice](#índice)

### 5. `data class` y `@JvmRecord`

Una `data class` genera `equals`, `hashCode`, `toString`, `componentN` y `copy` (+ `copy$default`), y extiende `Object`
(prueba `a data class generates …`). No es un `record` de Java: Java no la puede desestructurar con patrones. Con
`@JvmRecord` (JVM target 16+), kotlinc emite un `record` real: extiende `java.lang.Record`, tiene `recordComponents` y
accesores `symbol()` **además** de los `componentN`. Restricciones: solo `val`, no puede extender otra clase. →
[Data classes][data], [JVM records][records], [JEP 395][jep395]

[↑ Volver al índice](#índice)

### 6. `value class`: el envoltorio que (casi) desaparece

En Java un `Money` envoltorio es un objeto en el heap. `@JvmInline value class Money(val cents: Long)` se compila a
`long` donde se puede: `deposit(Money, Money): Money` aparece como `deposit-dL3Y59s(long, long)` que devuelve `long`
(medido). El **nombre alterado** (*mangling*) evita choques con una sobrecarga que reciba `long` y que Java la llame
por error con un `long` cualquiera; por eso Java no puede llamarla salvo con `@JvmName`. La clase `Money` existe igual
(para cuando hace falta la caja) con `box-impl`, `unbox-impl` y versiones estáticas `…-impl` de sus métodos.

No es siempre gratis: se **boxea** cuando se usa como nullable de un tipo primitivo (`centsOrZero-owGS-2g(Money)`
recibe la caja), como argumento genérico (`total(java.util.List<Money>)`) o como `Any`. → [Inline value classes][value]

[↑ Volver al índice](#índice)

### 7. Lambdas: `invokedynamic` desde 2.0

Java 8 compila sus lambdas con `invokedynamic` y `LambdaMetafactory`: no hay `.class` por lambda; la JVM crea una
clase oculta en runtime. Kotlin hasta 1.9 generaba una clase por lambda (`…$withFee$1`). Desde 2.0, por defecto,
también usa `invokedynamic`: el cuerpo queda como método privado `withFee$lambda$0` y `withFee.javaClass.name` es
`ConstructsKt$$Lambda/0x…` (prueba `a lambda is an invokedynamic call site …`). Menos clases, menos tamaño, y un
`toString` distinto (track 19 lo usa en su prueba de humo). Las funciones `inline` no crean ni eso: la lambda se copia.
→ [What's new in Kotlin 2.0: invokedynamic][whatsnew20], [`LambdaMetafactory`][lmf]

[↑ Volver al índice](#índice)

### 8. `inline`: copiar tiene precio

`inline fun audited(label, block)` copia su cuerpo **y el de la lambda** en cada llamador: no hay objeto función ni
llamada. El precio es tamaño: `threeInlined` (tres usos) tiene 86 instrucciones frente a 18 de `threeCalls` con la
versión normal (medido con `instructionCount`; prueba `an inline function copies its body into every caller`). Una
función `inline` grande usada en muchos sitios infla el bytecode y puede perjudicar al JIT (métodos demasiado grandes
no se compilan en línea). Vale para funciones chicas que reciben lambdas o necesitan `reified`. → [Inline functions][inline]

[↑ Volver al índice](#índice)

### 9. Comprobaciones de nulos en la frontera

Kotlin confía en sus tipos al compilar, pero Java puede pasar `null` a cualquier cosa. Por eso cada función **pública**
(e `internal`) con parámetros no nullables empieza con `Intrinsics.checkNotNullParameter(id, "id")`; las `private` no
(solo Kotlin las llama). El NPE que recibe un llamador Java nombra método y parámetro: `Parameter specified as non-null
is null: method …normalizeAccountId, parameter id` (prueba `public functions check non-null parameters …`). Al revés,
lo que llega de Java (tipos plataforma) se comprueba con `checkNotNullExpressionValue` al asignarlo a un tipo no
nullable. Es una llamada por parámetro, barata y casi siempre eliminada por el JIT. → [Null safety and platform types][jinterop]

[↑ Volver al índice](#índice)

### 10. `when` sobre `String` y `@Metadata`

Un `when` sobre `String` con varias ramas compila como el `switch` de `javac`: `hashCode()`, `lookupswitch` y
`String.equals` para confirmar (prueba `a when over strings …`). Y toda clase compilada por Kotlin lleva
`@kotlin.Metadata`: `k` (1 = clase, 2 = archivo de nivel superior), `mv` (versión de metadata, `2.4.0`), y en `d1`/`d2`
un protobuf con lo que la JVM no expresa: propiedades, nulabilidad, `lateinit`, valores por defecto, `suspend`. La
reflexión de Kotlin (`06 · reflection`) y el compilador al leer una librería dependen de ella. Una herramienta que la
borra (R8 sin reglas en Android) deja clases que Kotlin ya no entiende (prueba `the Metadata annotation …`). →
[Kotlin Metadata JVM library][metadata], [Shrink code (R8)][r8]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 06-compiler :bytecode:run --console=plain   # javap de las construcciones principales
./gradlew -p 06-compiler :bytecode:test
javap -p -c -cp 06-compiler/bytecode/build/classes/kotlin/main dev.raul.oskar.learning.kotlin.bytecode.ConstructsKt
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Javap.kt`: cómo se corre `javap` desde Kotlin (`javap`, `signatures`, `instructionCount`).
2. `Constructs.kt` de arriba abajo, con `javap -p` al lado: `Account`, `Limits`, `TransferId`, `fee`/`feeForJava`,
   `Candle`/`TickRecord`, `Money`/`deposit`, `currencyName`, `withFee`, `normalizeAccountId`, `BrokenRates`, `audited`.
3. `Ledgers.kt`: `@file:JvmName`.
4. `BytecodeTest.kt`: una prueba por construcción y por trampa.
5. `Main.kt`: la demo que imprime los `javap`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Javap.kt` | `javap` por `ToolProvider` y utilidades para comparar su salida | `javap`, `signatures`, `instructionCount` | `BytecodeTest` (todas) |
| `Constructs.kt` | Propiedades, `@JvmField`, `lateinit` | `Account` | `a property is a private field …`, `lateinit exposes its field …` |
| `Constructs.kt` | `const val` frente a `val` | `Limits`, `exceedsTransferLimit`, `exceedsDailyLimit` | `a const val is copied into the caller …` |
| `Constructs.kt` | `companion object` y `@JvmStatic` | `TransferId` | `a companion object is a nested class …` |
| `Constructs.kt` | Parámetros por defecto y `@JvmOverloads` | `fee`, `feeForJava` | `default parameters become a synthetic default method …` |
| `Constructs.kt` | `data class` y `@JvmRecord` | `Candle`, `TickRecord` | `a data class generates …` |
| `Constructs.kt` | `value class`, nombres alterados y boxing | `Money`, `deposit`, `centsOrZero`, `total` | `a value class disappears from signatures …` |
| `Constructs.kt` | `when` sobre `String` | `currencyName` | `a when over strings …` |
| `Constructs.kt` | Lambdas con `invokedynamic` | `withFee`, `applyToAll` | `a lambda is an invokedynamic call site …` |
| `Constructs.kt` | Comprobación de parámetros | `normalizeAccountId`, `normalizeTwice` | `public functions check non-null parameters …` |
| `Constructs.kt` | `object` con init que falla | `BrokenRates` | `an object whose init throws is unusable forever after` |
| `Constructs.kt` | Costo de `inline` | `audited`, `auditedCall`, `threeInlined`, `threeCalls` | `an inline function copies its body into every caller` |
| `Ledgers.kt` | `@file:JvmName` | `balanceAfter` | `top-level functions live in a FileKt class …` |
| — | `@Metadata` | `Account`, `ConstructsKt` | `the Metadata annotation carries what only Kotlin knows` |
| `Main.kt` | La demo | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Calling Kotlin from Java][k2j] (kotlinlang.org): propiedades, `@JvmField`, `@JvmStatic`, `@JvmName`, `@JvmOverloads`,
  `@Throws` y cómo los ve Java. Es la referencia de este tema.
- [Calling Java from Kotlin][jinterop]: tipos plataforma y comprobaciones de nulos.
- [Inline value classes][value], [Inline functions][inline], [Data classes][data], [JVM records][records],
  [Declaraciones `object`][objects], [Propiedades][props].
- [What's new in Kotlin 2.0][whatsnew20]: lambdas con `invokedynamic` por defecto.
- [Kotlin Metadata JVM library][metadata]: leer `@Metadata` (ejercicio 35).
- [`javap`][javap] y la [JVM Specification (SE 21)][jvms]: formato de clase e instrucciones.
- [JEP 395: Records][jep395], [JEP 409: Sealed Classes][jep409] y [`LambdaMetafactory`][lmf] (lo que Kotlin reutiliza de Java).

**Lecturas**

- [binary-compatibility-validator][bcv] (Kotlin): la herramienta que compara la API pública compilada; la idea del
  ejercicio 40 y del ⚡.
- El tutorial `tutorials/04-decompile` del curso: `javap` y el decompilador de IntelliJ paso a paso.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 14 pruebas; 40 ejercicios más el ⚡ (6 🎤); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección. El 🐉 de corrutinas (B10) usa lo de aquí para leer la máquina de estados.

[javap]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/javap.html
[jvms]: https://docs.oracle.com/javase/specs/jvms/se21/html/index.html
[props]: https://kotlinlang.org/docs/properties.html
[k2j]: https://kotlinlang.org/docs/java-to-kotlin-interop.html
[jinterop]: https://kotlinlang.org/docs/java-interop.html
[objects]: https://kotlinlang.org/docs/object-declarations.html
[data]: https://kotlinlang.org/docs/data-classes.html
[records]: https://kotlinlang.org/docs/jvm-records.html
[jep395]: https://openjdk.org/jeps/395
[jep409]: https://openjdk.org/jeps/409
[value]: https://kotlinlang.org/docs/inline-classes.html
[whatsnew20]: https://kotlinlang.org/docs/whatsnew20.html
[lmf]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/invoke/LambdaMetafactory.html
[inline]: https://kotlinlang.org/docs/inline-functions.html
[metadata]: https://kotlinlang.org/docs/metadata-jvm.html
[r8]: https://developer.android.com/build/shrink-code
[bcv]: https://github.com/Kotlin/binary-compatibility-validator

[↑ Volver al índice](#índice)
