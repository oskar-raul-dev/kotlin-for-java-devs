# Ejercicios: Lambdas, `companion`, `value class`, propiedades (bytecode)

<!-- toc -->
## Índice

- [Ejercicios: Lambdas, `companion`, `value class`, propiedades (bytecode)](#ejercicios-lambdas-companion-value-class-propiedades-bytecode)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `bytecode` · **Dónde se resuelven:** `bytecode/practice/ExNN<Nombre>.kt` (en
> `06-compiler/bytecode/src/main/kotlin/...`) y su prueba en `bytecode/src/test/kotlin/.../bytecode/practice/ExNN<Nombre>Test.kt`
> · **Correr:** `./gradlew -p 06-compiler :bytecode:test --tests '*.bytecode.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Las pruebas leen el bytecode con `javap(tipo, opciones)` y `javap("NombreKt", …)` de `Javap.kt` (que corre `javap`
> por `ToolProvider`), `signatures` e `instructionCount`, o con la reflexión de Java (`Class.forName`, `declaredMethods`).
> Lo medido vale para kotlinc 2.4.21 con JVM target 21: si algo no coincide con el enunciado, gana lo que diga `javap`
> (y se anota en un comentario). "Explica en un comentario" va en la prueba, junto al caso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 09, 13, 21, 29.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo ve Java un `companion object`?** Con `javap`.
- Firma: `class FxRate private constructor(val pair: String) { companion object { fun of(pair: String): FxRate } }` y una
  prueba que lee `javap` de `FxRate` y de `FxRate$Companion`
- Casos: el campo estático `Companion`; `of` solo en `FxRate$Companion`. Responde en un comentario cómo lo llama Java
  (`FxRate.Companion.of(…)`) y qué cambia con `@JvmStatic`.

**02 🟢 Getter y setter.** Una `var` con `private set`.
- Firma: `class Wallet { var balanceCents: Long = 0; private set }`
- Casos: `getBalanceCents` público y `setBalanceCents` privado en `javap -p`; el campo siempre privado.

**03 🟢 `@JvmField`.** Sin métodos.
- Firma: `class Quote(@JvmField val symbol: String, val priceCents: Long)`
- Casos: `symbol` es campo público y no hay `getSymbol`; `priceCents` sigue con getter. Explica por qué `@JvmField` no se
  puede poner en una propiedad `open` ni con getter propio.

**04 🟢 `const val` frente a `val`.** El número copiado.
- Firma: `object Fees { const val BASE_BPS = 25; val surchargeBps = 5 }` y dos funciones que los usan
- Casos: en `javap -c`, la primera tiene `bipush 25` (o `ldc`) y no menciona `Fees`; la segunda llama a `getSurchargeBps`.
  Explica por qué cambiar una `const` de una librería obliga a recompilar a sus clientes.

**05 🟢 🎤 ¿Qué genera un parámetro por defecto?** El método `$default`.
- Firma: `fun quote(symbol: String, levels: Int = 5, includeTrades: Boolean = false): String`
- Casos: `quote$default(String, int, boolean, int, Object)` en `javap -p`; responde en un comentario qué es el `int` (la
  máscara de bits de los parámetros omitidos) y por qué Java no puede llamar a `quote("KTLN")`.

**06 🟢 `@JvmOverloads`.** Las sobrecargas reales.
- Firma: la misma `quote` con `@JvmOverloads`
- Casos: aparecen `quote(String)` y `quote(String, int)`; no aparece `quote(String, boolean)`. Explica el orden.

**07 🟢 `@file:JvmName`.** La clase de las funciones de nivel superior.
- Firma: un archivo `Reconciliation.kt` con `@file:JvmName("Reconciler")` y `fun matches(a: Long, b: Long): Boolean`
- Casos: `Class.forName("…Reconciler")` existe y `…ReconciliationKt` no; el método es `static`.

**08 🟢 `data class`.** Lo que trae gratis.
- Firma: `data class Posting(val account: String, val direction: Char, val cents: Long)`
- Casos: `component1..3`, `copy`, `copy$default`, `equals`, `hashCode`, `toString` en `javap -p`; ninguno de esos en una
  `class` normal con las mismas propiedades.

**09 🟢 🎤 ¿Una `value class` es siempre gratis?** Con `javap`.
- Firma: `@JvmInline value class AccountId(val raw: String)` y tres funciones: `fun open(id: AccountId)`,
  `fun find(id: AccountId?)` y `fun all(ids: List<AccountId>)`
- Casos: la primera recibe `String` con nombre alterado; la segunda, nullable de un tipo de referencia, también `String`
  (mídelo: con un `Long` de adentro sería la caja); la tercera, `List<AccountId>` (cajas). Responde en un comentario
  cuándo se boxea.

**10 🟢 `lateinit` en la JVM.** El campo y la excepción.
- Firma: `class Session { lateinit var token: String }`
- Casos: el campo es público en `javap -p` (anota por qué); leer sin asignar lanza `UninitializedPropertyAccessException`
  con el nombre de la propiedad, no un NPE.

**11 🟢 `object`.** Un singleton con su `INSTANCE`.
- Firma: `object Clearing { fun settle(cents: Long): Long = cents }`
- Casos: `public static final Clearing INSTANCE` y constructor privado; desde la prueba, `Clearing::class.java.getField("INSTANCE")`.

**12 🟢 `when` sobre `String`.** Como `javac`.
- Firma: `fun side(code: String): String` con tres ramas (`"B"`, `"S"`, `"X"`)
- Casos: `hashCode` + `lookupswitch` (o `tableswitch`) + `equals` en `javap -c`; escribe la versión Java equivalente en
  un comentario.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué cuesta `checkNotNullParameter`?** Medirlo.
- Firma: `fun settle(account: String, cents: Long)` pública y la misma `internal` y `private`
- Casos: la comprobación está en la pública y en la `internal` (mídelo) y no en la privada; llamada por reflexión con
  `null`, el NPE nombra el parámetro. Responde en un comentario qué pasa con `-Xno-param-assertions` y por qué no se usa.

**14 🟡 Lambdas con `invokedynamic`.** Y la que captura.
- Firma: `fun pricer(spreadBps: Int): (Long) -> Long = { it + it * spreadBps / 10_000 }` y una lambda sin captura
- Casos: las dos con `invokedynamic`; el cuerpo es un método privado `…$lambda$N` y la que captura recibe `spreadBps`
  como parámetro extra; `javaClass.name` contiene `$$Lambda`.

**15 🟡 `fun interface` frente a tipo función.** Lo que ve Java.
- Firma: `fun interface PriceRule { fun apply(cents: Long): Long }` y `fun reprice(rule: PriceRule)` frente a
  `fun reprice2(rule: (Long) -> Long)`
- Casos: firmas en `javap`: `PriceRule` frente a `Function1<Long, Long>` (con boxing de `Long`); una prueba Java no hace
  falta: compara con `signatures`.

**16 🟡 `inline` y el tamaño.** Cuántas instrucciones.
- Firma: una función `inline` de 10 líneas llamada en 5 sitios y su versión normal
- Casos: con `instructionCount`, el llamador `inline` crece unas 5 veces lo que el otro; explica cuándo vale (lambdas
  que no se alocan, `reified`) y cuándo no.

**17 🟡 `crossinline` y `noinline`.** Qué queda como objeto.
- Firma: `inline fun audit(noinline log: (String) -> Unit, block: () -> Long): Long`
- Casos: en el llamador, `log` aparece como `invokedynamic` (objeto) y `block` está copiado; con `crossinline` dentro de
  un `Runnable`, también un objeto.

**18 🟡 `reified` en el bytecode.** El tipo escrito.
- Firma: `inline fun <reified T> isA(x: Any): Boolean = x is T` y dos llamadas con `Long` y `String`
- Casos: en el llamador hay `instanceof java/lang/Long` y `instanceof java/lang/String`; la propia `isA` existe pero
  lanza si se la llama por reflexión (mídelo y anota qué lanza).

**19 🟡 Propiedades de extensión.** No hay campo.
- Firma: `val Long.asEuros: String get() = …`
- Casos: un método estático `getAsEuros(long)` en el `…Kt`; no hay campo. Explica por qué una propiedad de extensión no
  puede tener inicializador.

**20 🟡 `by lazy` en el bytecode.** El delegado.
- Firma: `class RateCache { val table: Map<String, Long> by lazy { … } }`
- Casos: un campo `table$delegate` de tipo `Lazy`, y `getTable()` que llama a `getValue()`; ningún campo `table`.

**21 🟡 🎤 `object` que falla al iniciar.** Diagnosticarlo.
- Firma: `object Config { val rate = System.getenv("FX_RATE")!!.toLong() }` (sin la variable)
- Casos: primera lectura → `ExceptionInInitializerError` con la causa; segunda → `NoClassDefFoundError: Could not
  initialize class`. Responde en un comentario cómo se ve esto en un log de producción y cómo evitarlo (`by lazy`,
  inyección).

**22 🟡 `sealed` en Java 17+.** `PermittedSubclasses`.
- Firma: `sealed interface Order` con `Limit` y `Market`
- Casos: `Order::class.java.isSealed` y `permittedSubclasses` con los dos (JVM target 21). Explica qué pasaría con target 11.

**23 🟡 `@JvmRecord`.** Restricciones.
- Firma: `@JvmRecord data class Fill(val price: Long, val qty: Long)` y un intento con `var` (comentado, con el error)
- Casos: `isRecord`, `recordComponents` con nombres y tipos, y los accesores `price()`; anota el error de compilación con
  `var` y con una clase `open`.

**24 🟡 Accesores sintéticos.** `access$`.
- Firma: una función `private` de nivel superior usada desde un `object` del mismo archivo (como `loadRate` y
  `BrokenRates` en `Constructs.kt`)
- Casos: aparece `access$…` en `javap -p`; explica por qué hace falta (son clases distintas para la JVM).

**25 🟡 `@Throws` para Java.** Excepciones comprobadas.
- Firma: `fun readStatement(path: String): String` que lanza `IOException`, con y sin `@Throws(IOException::class)`
- Casos: con `javap -v` (o `getExceptionTypes()`), solo la anotada declara `throws`. Explica qué ve un llamador Java.

**26 🟡 `Intrinsics` de expresiones.** `checkNotNullExpressionValue`.
- Firma: una función que devuelve `String` y llama a un método Java que devuelve un tipo plataforma (`System.getProperty`)
  asignado a un `String` no nullable
- Casos: en `javap -c`, `checkNotNullExpressionValue`; si la propiedad no existe, el NPE nombra la expresión.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 Máscara de bits de `$default`.** Llamarlo a mano.
- Firma: invocar `quote$default` (del 05) por reflexión con distintas máscaras
- Casos: máscara `0b110` usa los dos valores por defecto; `0b010` solo el segundo; explica qué es el último parámetro
  (`Object`, siempre `null`: reservado). Más de 32 parámetros: ¿qué genera? (mídelo con una función de 33).

**28 🟠 Nombres alterados.** De dónde sale el sufijo.
- Firma: `value class Cents(val v: Long)` y `fun pay(c: Cents)`, `fun pay(v: Long)` y `@JvmName("payCents") fun pay2(c: Cents)`
- Casos: las dos primeras conviven (el sufijo evita el choque); con `@JvmName` el nombre queda fijo y Java puede llamarla.
  Explica por qué el sufijo es un hash y no el nombre del tipo.

**29 🟠 🎤 `companion` y `@JvmStatic` desde Java.** Una prueba en Java.
- Firma: una clase Java en `bytecode/src/test/java` (agrega el plugin `java` si hace falta) que llama a `TransferId.parse`,
  `TransferId.Companion.of` y `Limits.MAX_TRANSFER_CENTS`
- Casos: compila y pasa; responde en un comentario cómo se diseña una API Kotlin pensando en clientes Java
  (`@JvmStatic`, `@JvmOverloads`, `@JvmField`, `@Throws`, `@JvmName`).

**30 🟠 Corrutinas por dentro.** La `Continuation` en la firma.
- Firma: `suspend fun fetchRate(pair: String): Long` con dos `delay`
- Casos: `javap -p` muestra `fetchRate(String, Continuation)` que devuelve `Object`; una clase `…$fetchRate$1` con
  `label`. Explica el `COROUTINE_SUSPENDED` (es la base del 🐉 de corrutinas).

**31 🟠 Boxing medido.** `List<Long>` frente a `LongArray`.
- Firma: sumar un millón de montos con `List<Long>`, `LongArray` y `List<Money>` (de la lección)
- Casos: `javap -c` muestra `Long.valueOf`/`longValue` en la primera y la tercera; mide los tiempos con calentamiento y
  anota la tabla.

**32 🟠 `when` sobre `enum`.** La tabla `$WhenMappings`.
- Firma: `enum class Side { BUY, SELL }` y `fun sign(s: Side) = when (s) { … }` en otro archivo
- Casos: aparece la clase `…$WhenMappings` con un arreglo; explica por qué no usa `ordinal()` directo (compilación
  separada).

**33 🟠 Interfaces con cuerpo.** `-Xjvm-default`.
- Firma: `interface Fee { fun bps(): Int = 25 }` implementada en Kotlin
- Casos: en 2.4 el método por defecto está en la interfaz (método `default` de Java); no hay `Fee$DefaultImpls` (mídelo).
  Explica la opción `-jvm-default` y qué pasaba antes de 2.0.

**34 🟠 Tamaño de `data class`.** Contar bytes.
- Firma: `data class Wide(…)` con 12 propiedades y la misma como `class`
- Casos: compara el tamaño del `.class` (desde `codeSource`); anota cuánto suman `componentN`, `copy` y `toString`.

**35 🟠 `@Metadata` decodificada.** Lo que Kotlin guarda.
- Firma: usar `kotlin-metadata-jvm` (agrégala a las pruebas, versión 2.4.21) para leer la metadata de `Account`
- Casos: lista las propiedades con su nulabilidad y si son `lateinit`; muestra que la reflexión de Java no ve nada de eso.

**36 🟠 Código que borra la metadata.** El fallo de R8 simulado.
- Firma: copia el `.class` de `Account` con ASM (o reescribe con `ClassWriter`) sin la anotación `@Metadata` y cárgalo
  en un `ClassLoader` propio
- Casos: la reflexión de Java sigue; `KClass.memberProperties` (con kotlin-reflect en esa prueba) falla o trata la clase
  como Java. Anota qué pasa exactamente.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Diferencias K1 frente a K2.** Con dos compiladores.
- Firma: compila `Constructs.kt` con `kotlinc` 1.9.22 (SDKMAN) y con 2.4.21 a dos carpetas y compara `javap -p`
- Casos: al menos tres diferencias reales (lambdas, `$WhenMappings`, `DefaultImpls`, nombres de lambdas), con su
  explicación; cruza con `22-legacy-kotlin19/docs/k2-notes.md`.

**38 🔴 Un decompilador mínimo.** De `javap -c` a pseudocódigo.
- Firma: `fun decompile(method: String): String` que lea la salida de `javap -c` de una función aritmética simple
  (`fee`) y devuelva una expresión
- Casos: `fee` y dos funciones más de una línea; documenta qué instrucciones soporta.

**39 🔴 Costo de `value class` en genéricos.** Medido de punta a punta.
- Firma: un `OrderBook` de juguete con precios `Price(val cents: Long)` en `TreeMap<Price, Long>` frente a
  `TreeMap<Long, Long>`
- Casos: `javap` muestra las cajas; mide inserción y lectura de un millón de órdenes con calentamiento; anota la tabla
  y cuándo conviene la `value class`.

**40 🔴 Un verificador de API para Java.** Que falle si se rompe.
- Firma: una prueba que lee `javap -p` de las clases públicas de un paquete y compara con una lista esperada de firmas
- Casos: agregar un parámetro por defecto sin `@JvmOverloads` o quitar un `@JvmStatic` hace fallar la prueba con un
  mensaje claro (es el principio del ⚡ y de herramientas como binary-compatibility-validator).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Catálogo de bytecode con archivos dorados.** Una construcción por archivo y su `javap -p` guardado.
- Firma: `bytecode/practice/catalog/` con un archivo por construcción (propiedad, `@JvmField`, `const`, `companion`,
  `@JvmStatic`, nivel superior, `@JvmName`, `$default`, `@JvmOverloads`, `data class`, `@JvmRecord`, `value class`,
  `lambda`, `when` sobre `String`, `lateinit`, `inline`), sus dorados en `src/test/resources/golden/<Construcción>.txt` y
  `Ex41GoldenBytecodeTest.kt`
- Reglas: cada dorado es la salida normalizada de `javap -p` (sin rutas ni números de constant pool); una propiedad del
  sistema `-Pgolden.update=true` regenera los dorados en vez de comparar; un README corto por construcción explica lo que
  muestra.
- **Se verifica con:** una prueba que compila cada ejemplo, corre `javap` con `ToolProvider` y compara con su dorado, de
  modo que un cambio de compilador que altera el bytecode hace fallar la prueba y obliga a documentarlo.

[↑ Volver al índice](#índice)
