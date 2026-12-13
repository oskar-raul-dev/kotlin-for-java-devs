# Ejercicios: funciones inline y value classes

<!-- toc -->
## Índice

- [Ejercicios: funciones inline y value classes](#ejercicios-funciones-inline-y-value-classes)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `inline` · **Dónde se resuelven:** `inline/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../inline/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 01-language test --tests '*.inline.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta recomendada); el resto queda para después.
> **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[1.5]` = versión de Kotlin en que es estable · `[exp 2.4]` = experimental en 2.4.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa los tipos de la lección
> (`AccountId`, `Cents`, `Posting`, `InMemoryLedger`), el `TransferId` de `oop` y el `FxRateClient` y las
> `BankException` de `exceptions`. Los contratos piden `@OptIn(ExperimentalContracts::class)`. Para leer bytecode
> desde una prueba, `java.util.spi.ToolProvider.findFirst("javap")` corre `javap` sin lanzar otro proceso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (la ruta corta cubre las 10 lecciones base). **Entrevista (🎤):** 01, 08, 14, 20, 27, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Tu primera función `inline`.** Medir un bloque y anotar cuánto tardó.
- Firma: `inline fun <T> timed(label: String, log: MutableList<String>, block: () -> T): T`
- Casos: devuelve lo que devuelve el bloque; deja una línea con la etiqueta en el log, también si el bloque lanza.
  Escribe además `inline fun twice(x: Int) = x * 2` y copia el aviso del compilador en un comentario: explica qué
  hace `inline` y cuándo no conviene.

**02 🟢 `[1.5]` Un monto de transferencia.** Una `value class` con validación.
- Firma: `@JvmInline value class TransferAmount(val cents: Cents)` con `init` que exige más de cero
- Casos: `TransferAmount(Cents(1))` vale; `Cents(0)` y negativos → `IllegalArgumentException`; `toString` muestra el
  monto como dinero (`"0.01 USD"`).

**03 🟢 Un ticker tipado.** Que un ticker no pase por un número de cuenta.
- Firma: `@JvmInline value class Ticker(val symbol: String)` (de 1 a 5 letras mayúsculas)
- Casos: `"ACME"` vale; `"acme"` y `"TOOLONG"` no; una función `fun label(t: Ticker)` no acepta un `AccountId` ni un
  `String` (copia el error). Compara con el `typealias` de `generics`.

**04 🟢 Sumar centavos.** Y ver dónde se boxean.
- Firma: `fun total(amounts: List<Cents>): Cents`
- Casos: lista vacía → `Cents.ZERO`; un desborde → `ArithmeticException`. Explica en un comentario por qué la lista
  guarda objetos `Cents`, y copia el error de `fun total(vararg amounts: Cents)` (un `vararg` de una `value class` no
  compila: sería un arreglo de objetos que parece de `long`).

**05 🟢 `return@forEach`.** Saltar elementos sin salir de la función.
- Firma: `fun nonZeroCount(amounts: List<Cents>): Int` con `forEach` y `return@forEach`
- Casos: ceros y no ceros mezclados; lista vacía → 0. Escribe la misma función con un `return` sin etiqueta y explica
  qué cambia (la prueba debe fallar con esa versión).

**06 🟢 Return no local.** Buscar una cuenta y salir en cuanto aparece.
- Firma: `fun indexOfAccount(accounts: List<AccountId>, wanted: AccountId): Int` con `forEachIndexed` y `return`
- Casos: la primera, la última, una que no está (→ -1); con cuentas repetidas devuelve la primera.

**07 🟢 `inline` + `reified`.** Atrapar solo un tipo de error del Banco.
- Firma: `inline fun <reified E : BankException> catching(block: () -> Unit): E?`
- Casos: `catching<AccountFrozen> { throw AccountFrozen("ACC-00001234-82") }` lo devuelve; otra `BankException`
  sigue de largo; si no lanza → `null`.

**08 🟢 🎤 Return no local, frente a frente.** Por qué solo existe con `inline`.
- Firma: `fun interface Visitor { fun visit(p: Posting) }` y `fun walk(postings: List<Posting>, visitor: Visitor)` (no inline)
- Casos: con `forEach` (inline) un `return` sale de la función que llama; con `walk` el mismo `return` no compila
  (copia el error) y hay que usar `return@walk`. Explica qué es un *non-local return* y por qué solo es posible cuando
  la lambda se copia en el llamador.

**09 🟢 `[2.2]` `break` y `continue` en una lambda.** Sumar hasta la primera cuenta congelada.
- Firma: `fun sumUntilFrozen(entries: List<Pair<AccountId, Cents>>, frozen: Set<AccountId>): Cents` con `for` y un `let` adentro
- Casos: corta (`break`) en la primera congelada; salta (`continue`) los montos en cero. Explica en un comentario cómo
  había que escribirlo antes de 2.2.

**10 🟢 Tu propio `use`.** Una función inline con `try`/`finally`.
- Firma: `inline fun <T : AutoCloseable, R> T.closing(block: (T) -> R): R`
- Casos: cierra al terminar y al lanzar; si `close` también lanza, la del bloque gana y la de `close` va en
  `suppressed` (como `use`).

**11 🟢 Igualdad de una `value class`.** `==` sí, `===` no.
- Firma: ninguna nueva; usa `Cents` y `AccountId`
- Casos: `Cents(5) == Cents(5)`; `Cents(5) === Cents(5)` no compila (copia el error); un `Cents` y un `Long` con el
  mismo valor no son iguales. Explica por qué la identidad no tiene sentido para un valor que no es un objeto.

**12 🟢 `@PublishedApi`.** Una `inline` pública que usa un detalle interno.
- Firma: `inline fun <T> auditedTransfer(log: MutableList<String>, block: () -> T): T` que usa una función de formato propia
- Casos: con la función de formato `private`, no compila (copia el error); con `@PublishedApi internal`, sí. Explica
  por qué: el cuerpo se copia en el código del cliente.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 `noinline`.** Guardar una lambda y ejecutar otra en el lugar.
- Firma: `inline fun schedule(queue: MutableList<() -> Unit>, noinline later: () -> Unit, now: () -> Unit)`
- Casos: `now` corre al llamar; `later` queda en la cola y corre al vaciarla; `now` puede hacer un `return` no local y
  `later` no (copia el error).

**14 🟡 🎤 `crossinline`.** Un cliente de tasas que registra cada consulta.
- Firma: `inline fun FxRateClient.logged(crossinline log: (from: Currency, to: Currency, rate: BigDecimal) -> Unit): FxRateClient`
- Casos: cada consulta se registra con su resultado; si el cliente original lanza, no se registra y la excepción sale.
  Sin `crossinline` no compila (copia el error). Explica qué prohíbe `crossinline` y por qué hace falta aquí.

**15 🟡 Reintentos con espera creciente.** El `retrying` de la lección, con *backoff*.
- Firma: `inline fun <T> retryingWithBackoff(times: Int, initial: Duration, sleep: (Duration) -> Unit, block: (attempt: Int) -> T): T`
- Casos: las esperas son 1×, 2×, 4× la inicial (con un `sleep` falso que las anota); éxito al tercer intento; sin
  éxito, la última excepción como causa; `times = 0` → `IllegalArgumentException`.

**16 🟡 `callsInPlace`.** Inicializar un `val` dentro de una lambda.
- Firma: `inline fun <T> inTransaction(ledger: InMemoryLedger, block: InMemoryLedger.() -> T): T` con `contract { callsInPlace(block, EXACTLY_ONCE) }`
- Casos: `val balance: Cents; inTransaction(ledger) { balance = balance(alice) }` compila; sin el contrato, no (copia
  el error).

**17 🟡 Contrato sobre el receptor.** Un smart cast a `LimitOrder` después de preguntar.
- Firma: `fun Order.isLimit(): Boolean` con `contract { returns(true) implies (this@isLimit is LimitOrder) }`
- Casos: `if (order.isLimit()) order.limit` compila sin cast; con una `MarketOrder` devuelve `false`.

**18 🟡 `returnsNotNull`.** Parsear una cuenta y que el compilador lo sepa.
- Firma: `fun parseAccount(text: String?): AccountId?` con `contract { returnsNotNull() implies (text != null) }`
- Casos: `if (parseAccount(t) != null) t.length` compila sin `?.`; texto inválido → `null`; `null` → `null`.

**19 🟡 Firmas en la JVM.** Dónde una `value class` es un `long` y dónde un objeto.
- Firma: un `object Signatures` con funciones que reciben `Cents`, `Cents?`, `List<Cents>`, `Comparable<Cents>` y un `T` genérico
- Casos: con reflexión (`declaredMethods`, `parameterTypes`) comprueba que solo la primera recibe `long`; explica el
  nombre alterado (`-…`) de cada una y cuáles no lo llevan.

**20 🟡 🎤 Cuándo una `value class` deja de ser gratis.** Contar objetos de verdad.
- Firma: `fun boxes(values: List<Cents>): Int` (cuántos objetos distintos hay, por identidad, con `System.identityHashCode`)
- Casos: dos `Cents(5)` metidos en un `List<Any>` son dos objetos distintos; el mismo `val c = Cents(5)` pasado dos
  veces a una función que recibe `Any` también da dos objetos (cada paso boxea). Explica los cuatro casos en que se
  boxea: nullable, genérico, interfaz y `Any`.

**21 🟡 `[1.8]` `value class` genérica.** Un resultado envuelto sin objeto extra.
- Firma: `@JvmInline value class Checked<T>(val value: T)` y `fun <T> T.checked(predicate: (T) -> Boolean): Checked<T>?`
- Casos: `Checked(Cents(5))` envuelve un `Cents`; con `predicate` falso → `null`. Mide con reflexión qué tipo tiene el
  parámetro de una función que recibe `Checked<String>` (es `Object`: el borrado gana).

**22 🟡 `@JvmName` en una `value class`.** Un nombre que Java pueda llamar.
- Firma: `class PublicLedger` con `@JvmName("creditCents") fun credit(account: AccountId, amount: Cents)`
- Casos: con reflexión, el método se llama `creditCents` (sin el sufijo alterado) y recibe `String` y `long`; sin la
  anotación, el nombre lleva `-`. Explica qué es `@JvmExposeBoxed` `[exp 2.4]` y en qué se diferencia.

**23 🟡 Propiedades `inline`.** Un getter que se copia en el llamador.
- Firma: `val AccountId.number: String inline get()` (los 8 dígitos) y `val AccountId.checkDigits: Int inline get()`
- Casos: con `ACC-00001234-82` → `"00001234"` y `82`; comprueba que los dígitos de control son los de mod 97 de
  `docs/Casos.md`.

**24 🟡 Tu propio `withLock`.** Y que de verdad excluya.
- Firma: `inline fun <T> ReentrantLock.locked(block: () -> T): T`
- Casos: 8 hilos × 10 000 incrementos de un contador → exacto; el lock queda libre después de una excepción
  (`isLocked` es `false`); después de un `return` no local también.

**25 🟡 Un localizador con `reified`.** Servicios por tipo, sin `Class` en la llamada.
- Firma: `class Services` con `fun <T : Any> register(type: KClass<T>, instance: T)` y `inline fun <reified T : Any> get(): T`
- Casos: `services.get<FxRateClient>()` devuelve el registrado; uno que falta → `IllegalStateException` con el nombre
  del tipo; registrar dos veces el mismo tipo reemplaza.

**26 🟡 `try`/`finally` y el return no local.** Que el `finally` corra aunque se salga de golpe.
- Firma: `fun firstRich(ledger: InMemoryLedger, accounts: List<AccountId>, lock: ReentrantLock, threshold: Cents): AccountId?` con `guarded` y `forEach`
- Casos: el `return` dentro del `forEach` dentro de `guarded` sale de la función y el lock queda libre; sin ninguna
  cuenta que pase el umbral → `null`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 El bytecode de una `inline`.** Lo que `inline` hace, medido.
- Firma: un `object Callers` con `fun withInline()` (que usa `measured` de la lección) y `fun withoutInline()` (que
  usa una copia sin `inline`); `fun disassemble(className: String): String` con `ToolProvider.findFirst("javap")` y `-c -p`
- Casos: el bytecode de `withInline` no tiene `invokedynamic` ni una llamada a `measured`; el de `withoutInline` tiene
  un `invokedynamic` y un `invokestatic …measuredNotInline`. Explica qué hace `inline`, cuándo no conviene (lambdas
  grandes, muchas llamadas: el bytecode crece) y qué gana el JIT de todas formas.

**28 🟠 Tareas en otro hilo, bien hechas.** Que los errores de una lambda `crossinline` no se pierdan.
- Firma: `inline fun runAsync(executor: Executor, crossinline onError: (Throwable) -> Unit, crossinline task: () -> Unit)`
- Casos: una excepción de la tarea llega a `onError` y no al `try` del llamador (pruébalo con un executor de un hilo
  propio y un `CountDownLatch`); sin error, `onError` no corre.

**29 🟠 Un arreglo de centavos sin boxing.** Como `UIntArray` sobre `IntArray`.
- Firma: `@JvmInline value class CentsArray(private val raw: LongArray) : Collection<Cents>` con `operator fun get(i: Int): Cents`, `operator fun set(i: Int, v: Cents)` y `fun sum(): Cents`
- Casos: `get` y `set` no crean objetos `Cents` (en la firma son `long`); iterarlo sí los crea (es un `Iterator<Cents>`:
  explica por qué); `sum` de 1 000 000 de elementos coincide con la de un `LongArray`.

**30 🟠 `value class` con interfaz.** El boxing que llega por la puerta de atrás.
- Firma: `interface HasCents { val cents: Cents }` y `@JvmInline value class Fee(override val cents: Cents) : HasCents`
- Casos: una función que recibe `Fee` recibe un `long`; una que recibe `HasCents` recibe el objeto (reflexión); la
  misma `Fee` pasada dos veces como `HasCents` da dos objetos distintos (identidad).

**31 🟠 🎤 `inline` y el tamaño del código.** Cuándo copiar el cuerpo sale caro.
- Firma: `inline fun bigInline(block: () -> Unit)` con un cuerpo grande (veinte líneas de lógica) y diez llamadores
- Casos: con `javap -c`, mide los bytes del método llamador con `inline` y sin él; documenta en un comentario la
  diferencia y la regla: `inline` para funciones pequeñas que reciben lambdas, no para todo. Explica qué hace el JIT
  con una llamada chica y caliente aunque no sea `inline`.

**32 🟠 Un contrato mentiroso, cazado.** La prueba que el compilador no hace.
- Firma: `fun isValidAccount(text: String?): Boolean` con `contract { returns(true) implies (text != null) }` y un error
  a propósito (devuelve `true` para la cadena vacía... o para `null`)
- Casos: una prueba con 1 000 entradas aleatorias (semilla fija, incluido `null`) que encuentra la entrada que rompe
  la promesa del contrato. Explica qué smart cast falso habilita y dónde terminaría en NPE.

**33 🟠 Varias `inline` anidadas.** El orden en que salen las cosas.
- Firma: `fun nested(log: MutableList<String>, lock: ReentrantLock): Int` con `retrying` ⊃ `guarded` ⊃ `measured` ⊃ `forEach` y un `return` no local en el centro
- Casos: el log muestra que los `finally` corren de adentro hacia afuera; el lock queda libre; `retrying` no reintenta
  (el `return` no es una excepción).

**34 🟠 Un `Result` propio.** La stdlib usa una `value class` para `Result`: hazlo tú.
- Firma: `@JvmInline value class Attempt<out T> internal constructor(@PublishedApi internal val raw: Any?)` con
  `val isSuccess`, `fun getOrNull(): T?`, `fun exceptionOrNull(): Throwable?` y `inline fun <T> attempt(block: () -> T): Attempt<T>`
- Casos: éxito y falla; `Attempt<Cents>` de éxito guarda el `Cents` sin otro objeto (el fallo sí envuelve la
  excepción en una clase interna); `map` como extensión `inline`.

**35 🟠 Identificadores del Banco con una interfaz sellada.** El costo de unificar.
- Firma: `sealed interface BankId { val raw: String }` con `AccountId2`, `TransferId2` y `EntryId` como `value class`
- Casos: un `when` exhaustivo sobre `BankId`; una función que recibe `BankId` recibe un objeto y una que recibe
  `EntryId` recibe un `String` (reflexión). Explica cuándo conviene la interfaz y cuándo no.

**36 🟠 Pilas de llamadas y `inline`.** Lo que desaparece del stack trace.
- Firma: `fun failInside(): Throwable` que lanza dentro de `measured { }` y devuelve la excepción
- Casos: ningún `StackTraceElement` tiene `methodName == "measured"`; el número de línea apunta al archivo de la lección
  (la tabla SMAP lo traduce). Compara con la versión sin `inline` del 27, donde sí aparece.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Asignaciones medidas.** Que `Cents` no asigna y un `data class` sí.
- Firma: `fun allocatedBytes(block: () -> Unit): Long` con `com.sun.management.ThreadMXBean.getThreadAllocatedBytes`
- Casos: sumar 1 000 000 de `Cents` en un bucle asigna casi nada (tras calentar); la misma suma con
  `data class BoxedCents(val v: Long)` asigna del orden de 16 MB; sumar `List<Cents>` asigna los boxes. Documenta los
  números medidos en un comentario y por qué la prueba usa márgenes y no valores exactos.

**38 🔴 Sobrecargas por el tipo de la lambda.** Un `sumOf` para `Cents`, y la trampa de taparle el nombre a la stdlib.
- Firma: primero `inline fun <T> Iterable<T>.sumOf(selector: (T) -> Cents): Cents` en tu paquete; después
  `sumOfCents` con el mismo cuerpo
- Casos: con el `sumOf` propio, `postings.sumOf { it.amount }` compila pero `postings.sumOf { it.amount.value }` deja
  de compilar ("return type mismatch"): una declaración del paquete tapa a la de la stdlib y ni siquiera
  `@OverloadResolutionByLambdaReturnType` lo arregla, porque solo elige entre candidatos del mismo nivel (copia los
  errores y pruébalo). Con `sumOfCents` conviven las dos. Explica cómo usa la stdlib esa anotación en sus `sumOf` de
  `Int`/`Long`/`Double` y por qué no puede tener uno por cada `value class`.

**39 🔴 Reintentos por tipo de excepción.** `reified` + `crossinline` + return no local, juntos.
- Firma: `inline fun <reified E : Exception, T> retryOn(times: Int, crossinline onRetry: (Int, E) -> Unit, block: () -> T): T`
- Casos: reintenta solo con `E` (y sus subtipos); otra excepción sale al primer intento sin reintentar; `onRetry`
  corre dentro de una lambda guardada en un `Executor` de registro (por eso `crossinline`); un `return` no local
  dentro de `block` termina sin reintentar.

**40 🔴 Validación con contratos combinados.** Que el compilador encadene lo que sabe.
- Firma: `fun Posting?.isDebit(): Boolean` con `returns(true) implies (this@isDebit != null)`,
  `fun requireEntry(postings: List<Posting>?, id: TransferId?)` con dos `implies`, y una función que los combina
- Casos: después de `requireEntry` se usan `postings.size` e `id.value` sin `?.`; con `if (p.isDebit() && …)` el
  compilador sabe que `p` no es nulo en la rama; explica qué no pueden expresar los contratos todavía (por ejemplo,
  relaciones entre dos argumentos) y por qué siguen experimentales.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Utilidades sin asignaciones.** `measured`, `retrying` y `withLock` como funciones `inline` y `Cents`/`AccountId`
como `value class`, usadas por un servicio de transferencias en memoria.
- Firma: `class AllocationFreeTransfers(clock: () -> Long)` con `fun transfer(from: AccountId, to: AccountId, amount: Cents): Cents`
  y `fun balance(account: AccountId): Cents`; tus propias `measured`, `retrying` y `withLock` en `practice/` (no las de
  la lección).
- Reglas: saldos en un `LongArray` indexado por cuenta (sin `Map<AccountId, Cents>`), un lock por servicio, reintento
  ante un fallo transitorio simulado y medición de cada transferencia.
- **Se verifica con:** `javap -c` sobre `AllocationFreeTransfers`: cero `invokedynamic` y ninguna clase `$lambda` o
  `$transfer$1` generada para las lambdas inline, y `Cents` como `long` en las firmas (`transfer-…(Ljava/lang/String;Ljava/lang/String;J)J`);
  una prueba de que el `return` no local sale de la función llamadora; y una de que la lambda `noinline` guardada se
  puede invocar después.

[↑ Volver al índice](#índice)
