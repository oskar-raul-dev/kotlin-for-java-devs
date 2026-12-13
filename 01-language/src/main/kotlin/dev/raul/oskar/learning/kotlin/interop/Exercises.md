# Ejercicios: Java y Kotlin en el mismo módulo

<!-- toc -->
## Índice

- [Ejercicios: Java y Kotlin en el mismo módulo](#ejercicios-java-y-kotlin-en-el-mismo-módulo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `interop` · **Dónde se resuelven:** `interop/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../interop/practice/ExNN<Nombre>Test.kt`; lo escrito en Java va en `src/main/java/.../interop/practice/`
> y sus pruebas Java en `src/test/java/.../interop/practice/` · **Correr:** `./gradlew -p 01-language test --tests '*.interop.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta recomendada); el resto queda para después.
> **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[1.5]` = versión de Kotlin en que es estable · `[2.2]` = desde 2.2.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa los tipos de la lección
> (`LegacyRateTable`, `LegacyFxClient`, `Fees`, `Rates`, `TransferOrder`, `AccountRegistry`), el `Money` de `basics` y el
> `FxRateClient` y `TransferService` de `exceptions`. `javac` corre con `-Xlint:all -Werror`: un aviso en tu Java rompe
> el build. Kotlin trata JSpecify en modo estricto (errores, no avisos). Para leer bytecode desde una prueba,
> `ToolProvider.findFirst("javap")` (como en `InteropTest`). Lo que "no compila" va como comentario, con el error
> copiado. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (la ruta corta cubre las 10 lecciones base). **Entrevista (🎤):** 01, 08, 14, 20, 27, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es un platform type y por qué existe?** El nombre de una moneda que puede faltar.
- Firma: `fun displayName(table: LegacyRateTable, code: String): String` que devuelve el código si no hay nombre
- Casos: `"EUR"` → `"Euro"`; `"XXX"` → `"XXX"`. Escribe también la versión sin tipo declarado y una prueba que
  muestre dónde salta el NPE. Responde en un comentario: por qué Kotlin no trata todo lo de Java como nullable (cada
  `String` de Java sería `String?` y habría `!!` en todas partes).

**02 🟢 Declarar en el borde.** Tres formas de recibir lo mismo.
- Firma: tres funciones que reciben `table.currencyName(code)` como `val a = …`, `val b: String = …` y `val c: String? = …`
- Casos: con `"XXX"`, la primera no falla hasta usarla; la segunda falla en la asignación (copia el mensaje); la
  tercera obliga a tratar el `null`.

**03 🟢 Colecciones de Java.** Lo que es `(Mutable)List<String!>!`.
- Firma: `fun sortedCodes(table: LegacyRateTable): List<String>`
- Casos: ordenados; muestra que el resultado de `codes()` se puede asignar a `List<String>` y a `MutableList<String>`, y
  que modificarlo no cambia la tabla (es una copia nueva).

**04 🟢 Un `@Nullable` de JSpecify.** Lo que ya no es un platform type.
- Firma: `fun LegacyFxClient.rateOrNull(from: Currency, to: Currency): BigDecimal?`
- Casos: con tasa y sin tasa. Copia el error de llamar a `.scale()` sin `?.` sobre `findRate`. Con
  `scripts/version-probes.sh` o a mano con `kotlinc` 2.0.21, mide que en 2.0 era solo un aviso.

**05 🟢 `@JvmStatic`.** Un método de fábrica que Java llama sin `Companion`.
- Firma: `class AccountNumber private constructor(val value: String) { companion object { @JvmStatic fun parse(s: String): AccountNumber } }`
- Casos: desde una prueba en Java, `AccountNumber.parse("ACC-00001234-82")`; quita `@JvmStatic` y copia el error de
  Java. Explica qué escribe Java en cada caso.

**06 🟢 `const val` y `@JvmField`.** Constantes que Java lee como campos.
- Firma: `object Limits { const val MAX_TRANSFER_CENTS = 1_000_000L; @JvmField val DEFAULT_CURRENCY: Currency = Currency.getInstance("USD") }`
- Casos: desde Java, `Limits.MAX_TRANSFER_CENTS` y `Limits.DEFAULT_CURRENCY`, sin getter ni `INSTANCE`; copia por qué
  `const` no admite un `Currency` (solo primitivos y `String`).

**07 🟢 `@file:JvmName`.** El nombre de la clase de las funciones de nivel superior.
- Firma: un archivo `Formatting.kt` con `fun formatAccount(id: String): String`
- Casos: desde Java, primero `FormattingKt.formatAccount(…)`, después con `@file:JvmName("Formatting")`. Explica en un
  comentario qué se rompe al renombrar el archivo si no se fija el nombre.

**08 🟢 🎤 ¿Cómo se ve un `companion object` desde Java?** Con `javap`.
- Firma: `class Accounts { companion object { val count = 0; fun open(id: String) = id } }`
- Casos: con `javap -p` (desde la prueba) muestra el campo `Companion`, la clase `Accounts$Companion` y dónde quedó el
  campo de `count`. Repite con `@JvmStatic`, `@JvmField` y `const` y anota qué cambia en cada uno.

**09 🟢 `@JvmOverloads`.** Parámetros por defecto para Java.
- Firma: `@JvmOverloads fun statement(account: String, from: LocalDate = …, to: LocalDate = …, limit: Int = 100): List<String>`
- Casos: desde Java, las cuatro llamadas que existen; copia el error de una que no existe (`statement("ACC-1", 50)`).

**10 🟢 `@Throws`.** Que Java pueda atrapar la excepción.
- Firma: `@Throws(IOException::class) fun loadRates(path: Path): Map<String, BigDecimal>`
- Casos: desde Java, el `catch (IOException e)` compila; sin `@Throws`, copia el error de `javac` y muestra que la
  excepción igual llega en runtime.

**11 🟢 `[1.5]` `@JvmRecord`.** Un `record` para una API de Java.
- Firma: `@JvmRecord data class AccountSummary(val id: String, val balanceCents: Long)`
- Casos: `isRecord` es `true`; desde Java, `summary.id()` y no `getId()`. Copia el error de poner `@JvmRecord` en una
  clase con una propiedad `var` ("constructor parameter of '@JvmRecord' class must be a 'val'") y el de compilar con
  un `jvmTarget` menor que 16.

**12 🟢 Nombres de getters.** `is…`, `get…` y `@get:JvmName`.
- Firma: `class Flags(val isFrozen: Boolean, val active: Boolean, @get:JvmName("hasOverdraft") val overdraft: Boolean)`
- Casos: desde Java, `isFrozen()`, `getActive()` y `hasOverdraft()`; anota la regla de los nombres que empiezan con `is`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 Envolver un cliente heredado.** El adaptador de la lección, con reintentos.
- Firma: `fun LegacyFxClient.withRetries(times: Int): FxRateClient`
- Casos: un `IOException` se reintenta; al agotar los intentos, `FxUnavailable` con la última como `cause`; con un
  `TransferService`, una transferencia con conversión funciona con el cliente de Java.

**14 🟡 🎤 ¿Qué anotaciones pones para que Java use bien tu API Kotlin?** Una fachada del Banco.
- Firma: `object Bank` con `open`, `transfer` y `balance`, pensada para Java
- Casos: una prueba en Java que la usa sin `INSTANCE`, sin `Companion` y con argumentos opcionales. Responde en un
  comentario con la lista: `@JvmStatic`, `@JvmOverloads`, `@JvmField`/`const`, `@Throws`, `@file:JvmName`,
  `@JvmName`, y qué evitar en la firma (`value class`, `suspend`, tipos función, `Nothing`).

**15 🟡 Una `value class` en una API pública.** Lo que Java ve.
- Firma: `fun credit(account: AccountId, amount: Cents)` (los de `inline`)
- Casos: con `javap`, el nombre alterado; desde Java no se puede llamar por su nombre (copia el error de `javac`).
  Arréglalo con `@JvmName("credit")` y explica qué choque evita el nombre alterado.

**16 🟡 Una función `suspend` desde Java.** El último parámetro escondido.
- Firma: `suspend fun fetchRate(code: String): BigDecimal`
- Casos: con `javap`, la firma `(String, Continuation<? super BigDecimal>) Object`; escribe para Java una versión que
  devuelva `CompletableFuture<BigDecimal>` (sin kotlinx-coroutines: con un `Executor` y `runBlocking` no; explica por
  qué este ejercicio se termina en `02-coroutines` con `future { }`).

**17 🟡 Tipos función desde Java.** `Function1` y `Unit`.
- Firma: `fun onTransfer(listener: (String) -> Unit)` y `fun interface TransferListener { fun on(id: String) }` con `fun onTransfer2(listener: TransferListener)`
- Casos: desde Java, la primera pide `return Unit.INSTANCE;` en la lambda; la segunda no. Explica por qué las APIs para
  Java prefieren `fun interface`.

**18 🟡 Colecciones que Java modifica.** Proteger el estado.
- Firma: `class Portfolio` con `val positions: List<Position>` (la `Position` de `oop`)
- Casos: desde Java, `getPositions().add(…)` no debe cambiar el portafolio; prueba tres formas (copia con `toList()`,
  `Collections.unmodifiableList`, una vista de solo lectura) y anota qué pasa en cada una (cambio silencioso,
  `UnsupportedOperationException`).

**19 🟡 `listOf` para Java.** No es lo que parece.
- Firma: `fun fixedCodes(): List<String> = listOf("USD", "EUR")`
- Casos: desde Java, `add` lanza `UnsupportedOperationException` pero `set(0, "GBP")` funciona (es un `Arrays.asList`);
  mídelo y explica en un comentario por qué `List` de Kotlin no garantiza inmutabilidad.

**20 🟡 🎤 Nulabilidad en las dos direcciones.** Lo que Kotlin promete a Java.
- Firma: `fun label(code: String): String` y `fun labelOrNull(code: String): String?`
- Casos: desde Java, llamar a `label(null)` lanza `NullPointerException` con el nombre del parámetro (copia el
  mensaje: es el chequeo que Kotlin pone en cada parámetro público); muestra con `javap -c` la llamada a
  `Intrinsics.checkNotNullParameter`. Explica qué anotaciones ve un IDE de Java en las firmas (`@NotNull`/`@Nullable` de
  `org.jetbrains.annotations`).

**21 🟡 `@NullMarked` en tu propio Java.** Anotar un paquete entero.
- Firma: un `package-info.java` con `@NullMarked` en `interop.practice` y una clase Java `LegacyLedger`
- Casos: Kotlin ve `String` (no `String!`) en todo el paquete; un método con `@Nullable` sale `String?`; un `null`
  pasado desde Kotlin no compila.

**22 🟡 Excepciones comprobadas en una interfaz Kotlin.** Lo que Java no puede implementar.
- Firma: una clase Java que implementa `FxRateClient` de `exceptions` y quiere lanzar `IOException`
- Casos: copia el error de `javac` ("cannot implement …; overridden method does not throw IOException"); resuélvelo de
  dos maneras: envolviendo en una excepción no comprobada en Java, o con una interfaz Kotlin nueva con `@Throws` en el
  método.

**23 🟡 `Nothing` y `Unit` vistos desde Java.** Los tipos que Java no tiene.
- Firma: `fun fail(message: String): Nothing` y `fun log(message: String)`
- Casos: con `javap`, `fail` devuelve `Void` y `log` devuelve `void`; desde Java, después de `fail(…)` el compilador no
  sabe que no vuelve (hay que escribir `throw` igual). Explica por qué.

**24 🟡 Sobrecargas que chocan.** `@JvmName` para separar.
- Firma: `fun total(amounts: List<Long>): Long` y `fun total(amounts: List<Money>): Money`
- Casos: copia el error de "platform declaration clash"; resuélvelo con `@JvmName("totalMoney")` y llama a las dos
  desde Java.

**25 🟡 `internal` desde Java.** Lo que se filtra.
- Firma: `class Reconciler { internal fun reconcile(…) }` y una `internal fun reconcileAll(…)` de nivel superior
- Casos: con `javap`, el miembro queda como `public` con el nombre `reconcile$<módulo>` (mide qué nombre de módulo pone
  Gradle) y la función de nivel superior queda `public` **sin** alterar
  (medido con `kotlinc -module-name`); desde Java del mismo módulo se llaman las dos. Explica por qué `internal` no es
  una barrera para Java.

**26 🟡 Wildcards en firmas.** `out`/`in` y `@JvmSuppressWildcards`.
- Firma: `fun sum(amounts: List<Money>): Money` y `fun register(handler: (Money) -> Unit)`
- Casos: con `javap`, qué comodines aparecen y cuáles no (`Money` es `final`); con `@JvmSuppressWildcards` y
  `@JvmWildcard`, cómo cambian. Enlaza con la lección `generics`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Migrar una clase de Java a Kotlin sin romper a los llamadores.** El `LegacyRateTable`, reescrito.
- Firma: `class RateTable` en Kotlin con la misma API binaria que `LegacyRateTable` (mismos nombres y firmas para Java)
- Casos: una prueba Java escrita contra la vieja pasa contra la nueva cambiando solo el `new`; compara las salidas
  de `javap -p` de las dos. Explica en un comentario el orden de una migración real (pruebas primero, una clase por
  vez, anotaciones `@Jvm*` donde hace falta).

**28 🟠 El orden de compilación.** Java que usa Kotlin que usa Java.
- Firma: una clase Java `LegacyReport` que llama a `Fees.fee` (Kotlin), y una función Kotlin que usa `LegacyReport`
- Casos: compila en el mismo módulo; explica en un comentario cómo lo hace Gradle (Kotlin compila primero y ve el
  código fuente de Java; `javac` compila después con las clases de Kotlin en el classpath) y qué no se puede hacer
  (procesadores de anotaciones de Java sobre código Kotlin sin kapt/KSP).

**29 🟠 Un `Iterable` de Java en un `for` de Kotlin.** Y al revés.
- Firma: una clase Java `LegacyStatement implements Iterable<String>` y una `class Statement : Iterable<String>` en Kotlin
- Casos: el `for` de Kotlin recorre la de Java; el `for-each` de Java recorre la de Kotlin; `Statement` desde Java
  tiene `forEach` y `spliterator` (métodos `default` de `Iterable`).

**30 🟠 `equals`, `hashCode` y `data class` desde Java.** Un `HashSet` mixto.
- Firma: `data class AccountKey(val bank: String, val number: String)` y una clase Java `LegacyKey` con los mismos
  campos
- Casos: una `AccountKey` y una `LegacyKey` con los mismos datos no son `equals` (clases distintas); en un `HashSet`
  de Java conviven; explica en un comentario por qué mezclar las dos en un mapa es un error.

**31 🟠 🎤 Por qué `!!` no es la respuesta.** Un servicio que recibe nulos de Java.
- Firma: `class StatementImporter(private val table: LegacyRateTable)` que importa líneas con códigos de moneda
- Casos: con `!!`, un código desconocido tumba la importación entera; con `String?` y un resultado por línea (el
  `Validation` de `exceptions`), las líneas buenas pasan y las malas se informan. Responde en un comentario qué
  buscarías en una revisión de código de interop.

**32 🟠 JSpecify en las dos direcciones.** Que Java vea la nulabilidad de Kotlin.
- Firma: una API Kotlin con tipos `String?` y una clase Java que la usa con `-Xlint:all -Werror`
- Casos: `javac` no comprueba nulabilidad (no hay aviso); explica qué herramienta lo haría (NullAway, Error Prone) y
  qué anotaciones genera Kotlin para que la vean. No agregues dependencias: documenta.

**33 🟠 Herencia cruzada.** Una clase abierta de Kotlin extendida en Java.
- Firma: `open class BaseAccount(val id: String) { open fun fee(): Money = … ; fun describe() = "$id ${fee()}" }` y
  una clase Java `PremiumAccount extends BaseAccount`
- Casos: el `override` en Java se llama desde `describe`; un método no `open` es `final` para Java (copia el error al
  sobrescribirlo). Explica por qué Kotlin hace las clases `final` por defecto y qué hace Spring con eso (`allopen`).

**34 🟠 SAM de Java desde Kotlin.** `Comparator`, `Runnable` y una interfaz propia.
- Firma: una interfaz Java `RateListener { void onRate(String code, BigDecimal rate); }` y una función Kotlin que la recibe
- Casos: desde Kotlin, `RateListener { code, rate -> … }` sin `object :`; una interfaz Kotlin normal (no `fun
  interface`) no admite lambda (copia el error).

**35 🟠 Una prueba de compatibilidad binaria.** Que la API para Java no cambie sin querer.
- Firma: `fun apiSnapshot(type: Class<*>): String` con `javap -p` y una salida guardada en `src/test/resources`
- Casos: cambiar un parámetro por defecto o quitar un `@JvmOverloads` hace fallar la prueba con un diff legible.
  Explica en un comentario qué hace el plugin `binary-compatibility-validator` de JetBrains.

**36 🟠 Varargs y arreglos.** `vararg` desde Java y `Array<out T>`.
- Firma: `fun openAll(vararg ids: String): List<String>` y `fun openAll2(ids: Array<String>): List<String>`
- Casos: desde Java, las dos aceptan `String[]` y la primera también una lista de argumentos; desde Kotlin, pasar un
  arreglo a un `vararg` pide `*` (spread). Mide si el spread copia el arreglo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un cliente Java con callbacks, envuelto sin perder errores.** El estilo de las librerías de Java viejas.
- Firma: una clase Java `AsyncFxClient` con `void rate(String pair, Consumer<BigDecimal> ok, Consumer<Throwable> error)`
  que responde en otro hilo, y una función Kotlin `fun AsyncFxClient.rateBlocking(pair: String, timeout: Duration): BigDecimal`
- Casos: el éxito y el error llegan a quien llama; un timeout lanza; un callback que llega dos veces no rompe nada. En
  `02-coroutines`, la versión con `suspendCancellableCoroutine`.

**38 🔴 Una librería Kotlin para equipos de Java.** El diseño completo.
- Firma: un paquete `interop.practice.sdk` con una fachada, tipos de dominio y errores, sin `value class` ni `suspend`
  en la API pública
- Casos: una prueba Java de 50 líneas o más que lo usa sin `Companion`, `INSTANCE`, `Unit.INSTANCE` ni nombres
  alterados; `-Xlint:all -Werror` en verde; la salida de `javap` de la fachada guardada como en el 35.

**39 🔴 Nulabilidad medida en tres versiones.** El mismo código Java con JSpecify en 1.9, 2.0 y 2.4.
- Firma: un script en `practice/` (o una prueba que llama a `kotlinc` con `ProcessBuilder`) sobre un `.kt` que usa
  `findRate(…).scale()`
- Casos: 1.9 y 2.0 dan aviso, 2.1 y 2.4 error; anota la salida de cada uno. Explica en un comentario por qué subir el
  compilador puede romper el build sin tocar el código propio, y cómo bajar a aviso con
  `-Xnullability-annotations=@org.jspecify.annotations:warn` mientras se migra.

**40 🔴 Interfaces con métodos por defecto, antes y después de 2.2.** `DefaultImpls` medido.
- Firma: `interface FeeRule { fun fee(amount: Money): Money = Money.zero() }` compilada con `kotlinc` 2.1.21 y 2.4.21
- Casos: con `javap`, en 2.1 el método es abstracto y el cuerpo está en `FeeRule$DefaultImpls`; en 2.4 es `default`.
  Una clase Java que implementa la de 2.1 debe escribir el método; la de 2.4, no. Explica la opción `-jvm-default`
  (`-Xjvm-default` está deprecada desde 2.2, medido) y qué se rompe al mezclar versiones.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Módulo mixto Java + Kotlin.** `src/main/java` con el cliente heredado y `src/main/kotlin` con la API nueva,
en el mismo módulo de Gradle.
- Firma: un cliente Java `LegacyLedgerClient` (anotado con JSpecify, con excepciones comprobadas) y una API Kotlin
  `LedgerApi` que lo envuelve, con `@JvmStatic`, `@JvmOverloads`, `@JvmField`, `@Throws` y `@file:JvmName` donde
  hagan falta
- Reglas: ningún platform type cruza la API Kotlin (cada valor de Java se declara en el borde); errores del dominio
  con su `cause`; `-Xlint:all -Werror` en verde.
- **Se verifica con:** una prueba JUnit escrita en Java que usa la API Kotlin sin `Companion`, sin `INSTANCE` y con
  parámetros opcionales; el build con `-Werror` y JSpecify en modo estricto; y una salida de `javap` guardada en la
  prueba que muestra los métodos `static` y las sobrecargas generadas.

[↑ Volver al índice](#índice)
