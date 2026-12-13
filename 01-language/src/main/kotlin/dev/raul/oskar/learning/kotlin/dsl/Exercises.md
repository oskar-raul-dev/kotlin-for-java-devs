# Ejercicios: DSLs, builders y parámetros de contexto

<!-- toc -->
## Índice

- [Ejercicios: DSLs, builders y parámetros de contexto](#ejercicios-dsls-builders-y-parámetros-de-contexto)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `dsl` · **Dónde se resuelven:** `dsl/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../dsl/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 01-language test --tests '*.dsl.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta recomendada); el resto queda para después.
> **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[1.6]` = versión de Kotlin en que es estable · `[2.4]` = estable desde 2.4.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa los tipos de la lección
> (`journalEntry`, `JournalEntry`, `Transaction`, `AuditLog`), el `Money` de `basics`, la `Position` de `oop` y las
> `BankException` de `exceptions`. Lo que "no compila" va como comentario en la prueba, con el error copiado. El ⚡ es
> el 41.

**Prioritarios (🎯):** ninguno (la ruta corta cubre las 10 lecciones base). **Entrevista (🎤):** 01, 08, 14, 20, 27, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es una lambda con receptor?** La misma función, de tres maneras.
- Firma: `fun describe(block: StringBuilder.() -> Unit): String`, `fun describe2(block: (StringBuilder) -> Unit): String`
  y una con `apply`
- Casos: las tres devuelven lo mismo; dentro de la primera, `append("x")` es `this.append("x")`. Explica en un
  comentario cómo se ve el tipo `StringBuilder.() -> Unit` desde Java (`Function1<StringBuilder, Unit>`).

**02 🟢 `buildString`.** Un extracto de cuenta en texto.
- Firma: `fun statement(account: String, movements: List<Money>): String`
- Casos: una línea por movimiento y una de saldo; lista vacía → solo el encabezado y el saldo `0.00 USD`.

**03 🟢 `[1.6]` `buildList`.** Los tickers con posición abierta.
- Firma: `fun openTickers(positions: List<Position>): List<String>`
- Casos: sin posiciones de cantidad cero, ordenados; el resultado no se puede castear a `MutableList` para agregar
  (prueba qué pasa si lo intentas con `as MutableList` y anótalo).

**04 🟢 `buildMap`.** Saldos por cuenta.
- Firma: `fun balances(entries: List<JournalEntry>): Map<String, Money>` con `buildMap` y `merge`
- Casos: débitos suman y créditos restan; una cuenta que vuelve a cero sigue en el mapa.

**05 🟢 Tu primer builder.** Una transferencia.
- Firma: `class TransferBuilder { var from = ""; var to = ""; var amount = "" }` y `fun transfer(block: TransferBuilder.() -> Unit): TransferRequest`
- Casos: devuelve un `TransferRequest` de `exceptions`; un campo vacío → `IllegalArgumentException` que lo nombra.

**06 🟢 Builder frente a argumentos con nombre.** Cuándo un DSL sobra.
- Firma: la misma transferencia como `fun transfer(from: String, to: String, amount: Money)`
- Casos: las dos producen lo mismo. Explica en un comentario cuál elegirías para tres campos y cuál para un asiento
  de veinte líneas, y por qué.

**07 🟢 `apply` como builder.** Lo que ya trae Kotlin.
- Firma: `fun javaStyle(): java.util.Properties` con `Properties().apply { setProperty(…) }`
- Casos: arma las propiedades de conexión del Banco sin variable temporal; compáralo con el builder de Java
  encadenado.

**08 🟢 🎤 `with`, `run`, `apply`: receptores.** Qué es `this` en cada una.
- Firma: tres funciones que arman el mismo `JournalEntry` con cada una
- Casos: las tres devuelven el asiento; explica en un comentario qué devuelve cada una y cuál usarías para un builder.

**09 🟢 `[2.2]` Plantilla con varios `$`.** Un esquema JSON.
- Firma: `fun schemaFor(name: String): String` con `$$"""`
- Casos: la salida contiene `"$schema"` y `"$id"` literales y el `name` interpolado. Escribe la versión anterior a 2.2
  con `${'$'}` y compáralas.

**10 🟢 Nombres de función en vez de operadores.** `unaryPlus` y su alternativa.
- Firma: un builder `Paragraph` con `operator fun String.unaryPlus()` y con `fun text(s: String)`
- Casos: `+"Saldo"` y `text("Saldo")` dan lo mismo. Explica en un comentario por qué el segundo se lee mejor y por qué
  el primero existe (kotlinx.html lo usa).

**11 🟢 Propiedades en el builder.** `memo = "…"` en vez de `memo("…")`.
- Firma: un `AccountBuilder` con `var id`, `var type: AccountType` (de `oop`) y `var status`
- Casos: valores por defecto razonables; un `id` vacío falla al terminar el bloque.

**12 🟢 Una lista dentro del bloque.** Líneas repetidas.
- Firma: `fun payroll(date: LocalDate, salaries: Map<String, String>): JournalEntry` con `journalEntry { … }` y un `for`
- Casos: un débito por empleado y un crédito total; el asiento cuadra. Muestra que dentro del bloque se puede usar
  cualquier código (bucles, `if`), no solo llamadas al DSL.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 Validación al terminar el bloque.** Un asiento con moneda única.
- Firma: tu `journalEntry` con `debit(account, amount: Money)`
- Casos: líneas en dos monedas → `CurrencyMismatch` de `exceptions` al terminar; desbalanceado → `UnbalancedEntry`;
  un asiento válido llega intacto.

**14 🟡 🎤 ¿Para qué sirve `@DslMarker`?** El error antes y después.
- Firma: un `ReportBuilder` con `section { line(…) }` sin marca y luego con `@DslMarker`
- Casos: sin la marca, llamar a `section` dentro de `section` compila y arma un reporte equivocado (mídelo); con la
  marca, copia el error. Explica cómo pedir el de afuera a propósito (`this@ReportBuilder.section`).

**15 🟡 El builder que escapa.** Que el valor terminado no cambie.
- Firma: un builder que guarda las líneas en una `MutableList`
- Casos: una prueba que guarda `this` en una variable de afuera y agrega una línea después: con `lines.toList()` el
  valor terminado no cambia; sin la copia, sí. Agrega la bandera `built` que lanza en el segundo caso.

**16 🟡 Builders anidados.** Un plan de cuentas.
- Firma: `fun chartOfAccounts(block: ChartBuilder.() -> Unit): Map<AccountType, List<String>>` con `group(AccountType.ASSET) { account("CASH") }`
- Casos: cuentas agrupadas por tipo, sin repetidas (una repetida → `IllegalArgumentException`).

**17 🟡 Extensiones sobre el builder.** Agregar vocabulario sin tocar la clase.
- Firma: `fun JournalEntryBuilder.transfer(from: String, to: String, amount: String)` (débito + crédito)
- Casos: un asiento hecho solo con `transfer` cuadra siempre. Explica en un comentario por qué esto es más fácil de
  mantener que agregar el método al builder.

**18 🟡 `[2.4]` Parámetros de contexto.** Un logger que no se pasa.
- Firma: `context(log: AuditLog) fun openAccount(id: String): String`
- Casos: dentro de `with(log) { openAccount("ACC-1") }` deja una línea; afuera no compila (copia el error).

**19 🟡 `[2.4]` Dos contextos.** Transacción y reloj.
- Firma: `context(tx: Transaction, clock: java.time.Clock) fun postNow(entry: JournalEntry)`
- Casos: con un `Clock.fixed`, la línea del registro lleva esa hora; el orden de los contextos en la llamada no importa.

**20 🟡 🎤 Parámetros de contexto o receptor de extensión.** Cuándo cada uno.
- Firma: `fun Transaction.post1(e: JournalEntry)` y `context(tx: Transaction) fun post2(e: JournalEntry)`
- Casos: dentro de `with(tx)`, las dos se llaman igual; `tx.post1(e)` sí y `tx.post2(e)` no (copia el error).
  Responde en un comentario: el receptor es "sobre qué opero"; el contexto es "qué necesito tener a mano".

**21 🟡 `[rm 2.4]` Migrar context receivers.** Del `context(Log)` viejo al nuevo.
- Firma: el código `context(AuditLog) fun log(m: String) = info(m)` (escrito para 1.6.20–2.3 con `-Xcontext-receivers`)
- Casos: copia el error que da en 2.4 y escribe la versión con `context(log: AuditLog)`. Con
  `scripts/version-probes.sh context-receivers` mide en qué versiones compilaba.

**22 🟡 Tipos función con contexto.** Un bloque que recibe la transacción.
- Firma: `fun <T> withAudit(log: AuditLog, block: context(AuditLog) () -> T): T`
- Casos: dentro del bloque, `openAccount` (del 18) compila sin `with`; el resultado del bloque se devuelve.

**23 🟡 Un DSL de consultas.** Filtros del Mercado.
- Firma: `fun query(block: QueryBuilder.() -> Unit): (Position) -> Boolean` con `ticker("ACME")`, `minQuantity(10)`, `losing()`
- Casos: los filtros se combinan con *y*; un bloque vacío acepta todo.

**24 🟡 Valores por defecto en el builder.** Copiar un asiento con cambios.
- Firma: `fun JournalEntry.edit(block: JournalEntryBuilder.() -> Unit): JournalEntry`
- Casos: parte de las líneas existentes; las nuevas se agregan; vuelve a validar (una edición que desbalancea falla).
  Compara con `copy` de un `data class`.

**25 🟡 Un DSL que devuelve una función.** Reglas de comisión.
- Firma: `fun feeRules(block: FeeRulesBuilder.() -> Unit): (Money) -> Money` con `upTo("1000.00") charge "1.00"` (función
  `infix`)
- Casos: la primera regla que aplica gana; montos por encima de la última → la comisión máxima.

**26 🟡 Un DSL de texto con sangría.** Un árbol de cuentas.
- Firma: `fun tree(block: Node.() -> Unit): String` con `node("Activos") { node("Caja") }`
- Casos: dos espacios por nivel; un árbol vacío → `""`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Un DSL type-safe desde cero.** El mismo asiento en Java y en Kotlin.
- Firma: el `journalEntry` de la lección y un builder de Java equivalente (`JournalEntry.builder().debit(…).credit(…).build()`)
  en un comentario
- Casos: lo que el de Kotlin valida en compilación (no se puede llamar a `build` dos veces, no se puede mezclar con el
  de afuera) y lo que los dos validan recién en runtime (balance). Explica en un comentario qué hace "type-safe" a un
  DSL.

**28 🟠 Atributos tipados.** Que un atributo HTML inválido no compile.
- Firma: un `Td` con `var align: Align` (un `enum`) en vez de `attr("align", "…")`
- Casos: `align = Align.RIGHT` compila; `align = "izquierda"` no (copia el error); el HTML generado lleva
  `align="right"`.

**29 🟠 Escapar texto.** El problema de todo DSL que genera HTML o SQL.
- Firma: `fun escapeHtml(s: String): String` y un `text(s)` que lo usa siempre
- Casos: `<`, `>`, `&`, `"` y `'` salen escapados; un ticker `<script>` no se ejecuta en el HTML generado; un
  `unsafe(s)` explícito para HTML confiable.

**30 🟠 Un DSL con estados.** Que `credit` antes de `debit` no compile.
- Firma: `fun entry(): NeedsDebit` con `NeedsDebit.debit(…): NeedsCredit` y `NeedsCredit.credit(…): Complete`
- Casos: solo un `Complete` tiene `build()`; el orden equivocado no compila (copia el error). Compara con el
  builder de lambdas: cuál se lee mejor y cuál valida más.

**31 🟠 🎤 Gradle Kotlin DSL por dentro.** Qué es cada cosa en `build.gradle.kts`.
- Firma: un comentario largo sobre el `01-language/build.gradle.kts` del repo
- Casos: identifica qué es `plugins { }`, `dependencies { }`, `kotlin { jvmToolchain(21) }` y `tasks.named<JavaExec>("run") { }`
  (función, receptor, extensión o accesor generado). Escribe un mini DSL `project { dependencies { implementation("…") } }`
  que imite ese estilo y produzca una lista de coordenadas.

**32 🟠 Contextos en lugar de `ThreadLocal`.** La transacción que viaja sola.
- Firma: `context(tx: Transaction) fun transfer(from: String, to: String, amount: String)` que llama a otras funciones
  con contexto
- Casos: tres niveles de llamadas sin pasar `tx`; una prueba que compara con una versión con `ThreadLocal<Transaction>`
  y muestra qué se rompe al pasar la tarea a otro hilo (el contexto viaja con la llamada; el `ThreadLocal`, no).

**33 🟠 `@DslMarker` sobre un tipo función.** Marcar sin anotar la clase.
- Firma: `fun table(block: @ReportDsl Table.() -> Unit)` y `Table.row(block: @ReportDsl Row.() -> Unit)`, con
  `Table` y `Row` de una biblioteca que no puedes anotar
- Casos: la marca en el tipo de la lambda también corta el receptor de afuera (`row` dentro de `row`); copia el
  error. Copia también el que da si la anotación no lleva `@Target(AnnotationTarget.TYPE)`.

**34 🟠 Un DSL de pruebas.** `given`/`whenever`/`then` para el Banco.
- Firma: `fun scenario(name: String, block: Scenario.() -> Unit)` con `given { account("ACC-1", "100.00") }`,
  `whenever { transfer(…) }`, `then { balance("ACC-1") shouldBe "60.00" }`
- Casos: un escenario que pasa; uno que falla con un mensaje que nombra el escenario y la cuenta.

**35 🟠 DSL y rendimiento.** Lo que cuesta cada bloque.
- Firma: el `journalEntry` de la lección con y sin `inline`
- Casos: con `javap -c`, cuenta las clases o `invokedynamic` que genera cada bloque. Explica en un comentario por qué
  los builders de la stdlib (`buildString`, `buildList`) son `inline`.

**36 🟠 Un DSL de rutas.** El estilo de Ktor, en pequeño.
- Firma: `fun routes(block: Router.() -> Unit): Router` con `get("/accounts/{id}") { params -> … }` y `fun handle(path: String): String?`
- Casos: un parámetro de ruta se extrae; una ruta que no existe → `null`; dos rutas iguales → error al construir.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un DSL de SQL.** Consultas con columnas tipadas.
- Firma: `object Accounts : Table("accounts") { val id = text("id"); val balance = long("balance_cents") }` y
  `fun select(block: SelectBuilder.() -> Unit): Pair<String, List<Any?>>`
- Casos: `where { Accounts.balance greaterThan 100 }` produce SQL con `?` y la lista de parámetros (nunca concatena el
  valor); comparar una columna `long` con un `String` no compila.

**38 🔴 Un intérprete y un DSL.** El mismo asiento, en texto y en código.
- Firma: `fun parseJournal(text: String): List<JournalEntry>` que lee un formato de texto y usa tu DSL por dentro
- Casos: el texto y el DSL producen asientos iguales; un error en el texto nombra la línea. Explica en un comentario
  cuándo conviene un DSL interno (Kotlin) y cuándo uno externo (texto).

**39 🔴 Contextos y corrutinas.** Lo que pasa al suspender.
- Firma: `context(tx: Transaction) suspend fun postLater(entry: JournalEntry)` con `delay`
- Casos: el contexto sigue disponible después de suspender y al cambiar de hilo; compáralo con un `ThreadLocal`
  (que se pierde sin `asContextElement`). Hace falta kotlinx-coroutines en las pruebas: agrégalo solo a
  `testImplementation` y anótalo en `docs/Versions.md`, o hazlo en `02-coroutines`.

**40 🔴 Un DSL de configuración que se valida entero.** Todos los errores juntos, no el primero.
- Firma: `fun bank(block: BankBuilder.() -> Unit): Validation<BankConfig>` (el `Validation` de `exceptions`)
- Casos: tres errores en tres bloques distintos aparecen los tres, cada uno con su ruta (`accounts[2].limit`); una
  configuración válida devuelve el objeto.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ DSL de HTML type-safe.** `html { body { table { tr { td("ACME") } } } }` que genera el reporte del
portafolio del Mercado (posiciones, costo, último precio, P&L).
- Firma: `fun html(block: Html.() -> Unit): String` con `head`, `title`, `body`, `h1`, `table`, `tr`, `th`, `td` y
  atributos tipados (`td(align = Align.RIGHT)`), todos marcados con un `@DslMarker` propio
- Reglas: todo texto se escapa; sangría de dos espacios; el reporte sale de una `List<Position>` y una función
  `portfolioPage(positions): String` usa el DSL.
- **Se verifica con:** la salida idéntica a un HTML dorado (en `src/test/resources`), una prueba de que `<script>` en
  el nombre de un ticker sale escapado, y un comentario con el código que **no** compila gracias a `@DslMarker`
  (llamar a `table` dentro de `td`).

[↑ Volver al índice](#índice)
