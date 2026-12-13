# Ejercicios: Exposed (DSL y DAO)

<!-- toc -->
## Índice

- [Ejercicios: Exposed (DSL y DAO)](#ejercicios-exposed-dsl-y-dao)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `exposed` · **Dónde se resuelven:** `exposed/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../exposed/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 04-data test --tests '*.exposed.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Etiquetas de motor como en `jdbc`: `[todos]`, `[H2]`, `[PG]`, `[MySQL]`.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa lo de la lección (`Accounts`,
> `JournalEntries`, `Postings`, `FxRates`, `ledgerTables`, `ExposedLedgerRepository`, `AccountEntity`,
> `JournalEntryEntity`, `PostingEntity`, `DaoLedger`, `SqlRecorder`, `h2Database`, `exposed()`) y las filas de `jdbc`
> (`AccountRow`, `MovementRow`, `money`). Las pruebas con PostgreSQL o MySQL se saltan si su contenedor está abajo, como
> en el contrato (`ExposedLedgerContract`). Exposed 1.x: los paquetes son `org.jetbrains.exposed.v1.*`; los ejemplos
> de internet con `org.jetbrains.exposed.sql` son de la 0.x. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 35.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 [H2] Exposed frente a JPA.** La misma consulta en los dos.
- Firma: una prueba que abre la misma cuenta y hace la misma transferencia con `ExposedLedgerRepository` y con la
  lección `jpa` (`h2Factory`, `inTransaction`), en dos bases H2 distintas
- Casos: los saldos finales son iguales. Responde en un comentario: Exposed no tiene contexto de persistencia ni
  proxies (el DSL es SQL tipado; la capa DAO cachea solo dentro de la transacción), no hay `flush` implícito al
  final de un `EntityManager` ni carga perezosa por proxy; JPA es estándar y trae más (cascadas, *dirty checking*,
  caché de segundo nivel) a cambio de más magia.

**02 🟢 [H2] `selectAll().where`.** Las cuentas de una moneda.
- Firma: `fun accountsIn(db: Database, currency: String): List<String>`
- Casos: dos en USD y una en EUR; una moneda sin cuentas → lista vacía. Comenta por qué `Accounts.currency eq 3` no
  compila.

**03 🟢 [H2] `count()`.** Cuántas cuentas abiertas hay.
- Firma: `fun openCount(db: Database): Long`
- Casos: tres cuentas, una congelada con `freeze` (escríbelo con `update`) → 2.

**04 🟢 [todos] `orderBy` y `limit`.** Las N cuentas con más saldo.
- Firma: `fun richest(db: Database, n: Int): List<AccountRow>`
- Casos: cinco cuentas, `n = 2` → las dos de mayor saldo en orden descendente; empate de saldo → desempata por id.

**05 🟢 [H2] `insertAndGetId`.** El id que da la base.
- Firma: `fun newEntry(db: Database, key: String, description: String, day: LocalDate): Long`
- Casos: dos asientos seguidos dan ids crecientes; la clave repetida lanza `ExposedSQLException` (y su `cause` es una
  `SQLException`: cópiala en un comentario).

**06 🟢 🎤 [H2] ¿Cómo maneja Exposed las transacciones?** Una respuesta con pruebas.
- Firma: tres pruebas: un `transaction { }` que lanza; un `transaction { }` dentro de otro; una consulta usada fuera
  de su bloque
- Casos: el primero hace rollback; el segundo **reusa** la transacción de afuera (por defecto no hay transacciones
  anidadas: un error adentro tumba las dos); el tercero lanza `IllegalStateException`. Responde en un comentario: la
  transacción vive en un `ThreadLocal` (o en el contexto de la corrutina con `suspendTransaction`), el bloque es su
  receptor, y commit/rollback lo decide la salida del bloque.

**07 🟢 [todos] El DDL de cada motor.** Lo que escribe SchemaUtils.
- Firma: `fun ddlOf(db: Database): List<String>` con `SchemaUtils.createStatements(*ledgerTables)` dentro de una
  transacción
- Casos: en PostgreSQL aparece `GENERATED`/`SERIAL` o `BIGSERIAL` (anota cuál), en MySQL `AUTO_INCREMENT`; los tres
  tienen el CHECK `balance_not_negative`. Compáralo con los `Dialect` escritos a mano de `jdbc`.

**08 🟢 [H2] `update` devuelve filas.** Congelar una cuenta.
- Firma: `fun freeze(db: Database, id: String): Boolean`
- Casos: existente → `true` y su `status` es `FROZEN`; inexistente → `false`; una transferencia desde la congelada
  falla (lo dice `move` del repositorio).

**09 🟢 [H2] `deleteWhere` y la foreign key.** Borrar solo lo que se puede.
- Firma: `fun deleteAccount(db: Database, id: String): Boolean`
- Casos: una cuenta sin movimientos se borra; una con postings lanza `ExposedSQLException` y sigue ahí.

**10 🟢 [H2] Columnas nulas.** El tipo lo dice.
- Firma: una tabla nueva `AccountClosures : Table("account_closure")` con `account` (referencia), `closedOn =
  date(...).nullable()` y `reason = varchar(...).nullable()`, y `fun closedOn(db: Database, id: String): LocalDate?`
- Casos: sin fila → `null`; con `closedOn` nulo → `null`; con fecha → la fecha. Comenta qué tipo tiene
  `AccountClosures.closedOn` (`Column<LocalDate?>`) y qué pasa si quitas `.nullable()` e insertas `null`.

**11 🟢 [H2] Enums.** El estado como `enum class`.
- Firma: `enum class AccountStatus { OPEN, FROZEN }` y un `object TypedAccounts : IdTable<String>("account")` igual a
  `Accounts` pero con `enumerationByName("status", 10, AccountStatus::class)`
- Casos: leer las cuentas de `ExposedLedgerRepository` con `TypedAccounts` da los enums; un `status` inválido escrito
  con SQL crudo (`exec`) hace fallar la lectura (copia el error).

**12 🟢 [todos] Ver el SQL.** `addLogger`.
- Firma: una prueba que corre `transfer` dentro de una transacción con `addLogger(StdOutSqlLogger)` y otra con
  `SqlRecorder`
- Casos: cuenta las sentencias de una transferencia (1 INSERT del asiento, el lote de postings, 2 UPDATE); copia el
  SQL de cada motor en un comentario y marca qué cambia entre ellos.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 [H2] DSL frente a DAO.** La misma consulta, dos estilos.
- Firma: `fun richAccountsDsl(db: Database, min: BigDecimal): List<String>` y `fun richAccountsDao(db: Database, min:
  BigDecimal): List<String>` (`AccountEntity.find { }`)
- Casos: mismo resultado; mismo número de SELECT (uno). Responde en un comentario: el DSL es SQL tipado y devuelve
  filas (`ResultRow`); la capa DAO devuelve objetos con identidad y caché por transacción, cómodos para modificar y
  guardar, pero esconde consultas (N+1). ¿Cuál usarías para un reporte y cuál para un caso de uso que cambia una cuenta?

**14 🟡 [H2] Alias.** Quién le pagó a quién.
- Firma: `fun transfersBetween(db: Database): List<Triple<Long, String, String>>` (asiento, origen, destino) uniendo
  `Postings` consigo misma con `Postings.alias("c")` y `Postings.alias("d")`
- Casos: tres transferencias entre tres cuentas → las tres ternas en orden de asiento.

**15 🟡 [H2] Conciliación con `groupBy`.** El saldo desde los postings.
- Firma: `fun netByAccount(db: Database): Map<String, BigDecimal>` (D suma, C resta, con `Case`) y `fun mismatches(db:
  Database, opening: Map<String, BigDecimal>): List<String>`
- Casos: después de tres transferencias, apertura + neto = saldo guardado en todas; un `UPDATE` absoluto que rompe una
  cuenta la hace aparecer en `mismatches`.

**16 🟡 [todos] `batchUpsert`.** Muchas tasas de una vez.
- Firma: `fun saveRates(db: Database, rates: Map<String, BigDecimal>)`
- Casos: tres tasas nuevas; luego dos repetidas con otro valor y una nueva → 4 filas con los valores últimos. Mira con
  `SqlRecorder` qué SQL escribe cada motor.

**17 🟡 [H2] Paginación.** `offset` frente a clave.
- Firma: `fun pageByOffset(db: Database, page: Int, size: Int): List<Long>` y `fun pageAfter(db: Database, lastId: Long,
  size: Int): List<Long>` sobre los asientos
- Casos: 25 asientos, páginas de 10; si se inserta un asiento con id menor entre página y página (insértalo con id
  explícito), la de `offset` repite una fila y la de clave no.

**18 🟡 [H2] Una columna de dominio.** `transform`.
- Firma: `@JvmInline value class Cents(val value: Long)` y una tabla `object CentsAccounts : Table("cents_account")` con
  `val balance = long("balance").transform(wrap = ::Cents, unwrap = Cents::value)`
- Casos: escribir y leer `Cents(105000)`; la columna en la base es BIGINT. Comenta qué ganas frente a convertir en cada
  consulta.

**19 🟡 [H2] Subconsultas.** Cuentas sin movimientos.
- Firma: `fun idleAccounts(db: Database): List<String>` con `notExists` (o `notInSubQuery`)
- Casos: tres cuentas, dos con movimientos → la tercera; sin movimientos en ninguna → todas.

**20 🟡 🎤 [H2] Corrutinas y JDBC.** ¿Qué bloquea?
- Firma: una prueba que lanza 20 `async(Dispatchers.IO) { repo.totalBalanceSuspending("USD") }` y anota los nombres de
  hilo dentro de `suspendTransaction` (`Thread.currentThread().name`)
- Casos: terminan todas; cuenta los hilos distintos. Responde en un comentario: `suspendTransaction` deja suspender
  la corrutina, pero el driver es JDBC: cada consulta bloquea el hilo que la corre (por eso `Dispatchers.IO`). ¿Qué
  cambiaría con `exposed-r2dbc`? ¿Y con hilos virtuales (`02 · loom`)?

**21 🟡 [H2] Auditoría con `EntityHook`.** Qué cambió.
- Firma: `fun auditChanges(db: Database, block: () -> Unit): List<String>` con `EntityHook.subscribe { change -> }`
- Casos: `DaoLedger.transfer` produce cambios `Created` para el asiento y las líneas y `Updated` para las dos cuentas;
  un `update` con el DSL **no** aparece (explica por qué).

**22 🟡 [H2] Cuándo escribe la capa DAO.** El *flush*.
- Firma: una prueba con `AccountEntity.new(...)` seguida, en la misma transacción, de `Accounts.selectAll().count()`
- Casos: la cuenta ya se cuenta (Exposed hace *flush* antes de consultar); con `SqlRecorder` muestra que el INSERT va
  justo antes del SELECT y no al crear la entidad.

**23 🟡 [todos] Actualización perdida.** Absoluto frente a relativo.
- Firma: dos hilos que hacen `DaoLedger.transfer` (que escribe el saldo absoluto) sobre la misma cuenta a la vez, con
  una pausa entre leer y escribir (`Thread.sleep` dentro de la transacción)
- Casos: en H2/PG/MySQL con su aislamiento por defecto se pierde un débito (o falla por bloqueo: anota cuál en cada
  motor); con `ExposedLedgerRepository.transfer` (relativa) no. Repite con `transaction(transactionIsolation =
  Connection.TRANSACTION_SERIALIZABLE)`.

**24 🟡 [H2] Reintentos.** `maxAttempts`.
- Firma: `fun <T> retrying(db: Database, attempts: Int, block: JdbcTransaction.() -> T): T` con `transaction(db) {
  maxAttempts = attempts; … }` y un bloque que falla las primeras dos veces (contador afuera)
- Casos: con 3 intentos termina y el contador vale 3; con 2 lanza. Comenta qué excepciones conviene reintentar y cuáles
  no (una clave repetida no se arregla reintentando).

**25 🟡 [PG] [MySQL] El plan de una consulta.** `explain`.
- Firma: una prueba que corre `explain { Postings.selectAll().where { Postings.account eq id } }` antes y después de
  crear un índice en `account_id` (con `index(...)` en una copia de la tabla o con `exec`)
- Casos: copia los dos planes; en PostgreSQL pasa de *Seq Scan* a *Index Scan* (o *Bitmap*) con suficientes filas.
  Comenta por qué con 10 filas el planificador puede ignorar el índice.

**26 🟡 [H2] Expresiones calculadas.** El monto con signo.
- Firma: `fun signedMovements(db: Database, accountId: String): List<Pair<Long, BigDecimal>>` con una expresión
  `Case().When(Postings.direction eq 'D', Postings.amount).Else(Postings.amount.times(-1))` y su `alias("signed")`
- Casos: dos débitos y un crédito → los signos correctos; la suma de la lista es el neto de la cuenta.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 [H2] ¿Exposed o JPA?** El N+1 de `jpa`, en Exposed.
- Firma: reescribe en Exposed la consulta de la lección `jpa` que muestra el N+1 (asientos con sus líneas) en tres
  versiones: DAO perezosa, DAO con `with`/`load` y DSL con un JOIN
- Casos: cuenta los SELECT de cada una con `SqlRecorder` (N+1, 2 y 1); los resultados son iguales. Responde en un
  comentario cuándo elegirías Exposed y cuándo JPA en un proyecto Spring (pista: `09 · springdata` y el starter de
  Exposed para Spring).

**28 🟠 [H2] Bloqueo optimista a mano.** Una columna `version`.
- Firma: una tabla `VersionedAccounts` con `version = long("version")` y `fun debit(db: Database, id: String, amount:
  BigDecimal, expectedVersion: Long): Boolean` que hace `UPDATE … WHERE id = ? AND version = ?` y suma uno a `version`
- Casos: dos débitos con la misma versión leída: el primero gana y el segundo devuelve `false` sin tocar nada.
  Compara con `@Version` de la lección `jpa`.

**29 🟠 [todos] Idempotencia de verdad.** La clave repetida devuelve el asiento original.
- Firma: `fun transferOnce(db: Database, key: String, …): Long` que, si la clave ya existe, devuelve el id del asiento
  existente sin mover saldos (con `insertIgnore` o atrapando la excepción y consultando)
- Casos: dos llamadas con la misma clave → el mismo id y un solo débito; en PostgreSQL, explica por qué atrapar la
  excepción **dentro** de la misma transacción la deja inutilizable (`current transaction is aborted`) y cómo lo
  resuelve un *savepoint* o `insertIgnore`.

**30 🟠 [H2] Un repositorio genérico.** Genéricos con tablas.
- Firma: `abstract class TableRepository<ID : Any, T>(val db: Database, val table: IdTable<ID>)` con `findById`,
  `all`, `deleteById` y un `abstract fun ResultRow.toModel(): T`; `AccountRepository` lo extiende
- Casos: los tres métodos sobre cuentas; un segundo repositorio para `JournalEntries` con `ID = Long`. Comenta qué
  restricción de genéricos (`01 · generics`) te pidió el compilador.

**31 🟠 [H2] Migraciones con SchemaUtils.** Lo que falta.
- Firma: crea la tabla `account` con `Accounts`, define `object AccountsV2 : IdTable<String>("account")` con una
  columna más (`openedOn = date("opened_on").nullable()`) y `fun pendingMigration(db: Database): List<String>` con
  `SchemaUtils.statementsRequiredToActualizeScheme(AccountsV2)`
- Casos: devuelve el `ALTER TABLE … ADD` de la columna; aplicado, la lista queda vacía. Comenta por qué en producción
  se usa Flyway o Liquibase (`13-spring-api`) y no esto.

**32 🟠 [todos] Lotes grandes.** Cuánto cuesta cada forma.
- Firma: insertar 10 000 postings (con sus asientos) con `insert` uno a uno, con `batchInsert` y con `batchInsert(...,
  shouldReturnGeneratedValues = false)`
- Casos: mide los tres (calentamiento y 3 repeticiones) en cada motor y deja la tabla en un comentario; en MySQL,
  repite con `rewriteBatchedStatements=true` en la URL.

**33 🟠 [H2] Un `Flow` paginado.** Leer mucho sin cargar todo.
- Firma: `fun allEntries(db: Database, pageSize: Int): Flow<Long>` que pide páginas por clave con
  `suspendTransaction` y emite cada id
- Casos: 250 asientos con `pageSize = 100` → 3 consultas y 250 ids; `take(5)` hace una sola consulta (cuéntalas con
  `SqlRecorder`).

**34 🟠 [todos] Un helper de aserción.** `assertQueries`.
- Firma: `fun <T> Database.assertQueries(expected: Int, block: () -> T): T` que falla con el SQL registrado si el
  número de sentencias no coincide
- Casos: úsalo para fijar cuántas sentencias hacen `transfer`, `movements` y `DaoLedger.descriptionsEager` en H2; el
  mensaje de falla lista las sentencias.

**35 🟠 🎤 [H2] Transacciones anidadas y *savepoints*.** Cuándo un error adentro no tumba todo.
- Firma: una `Database` con `DatabaseConfig { useNestedTransactions = true }` y una transferencia que registra un
  "intento fallido" en una transacción anidada que lanza
- Casos: con anidadas, el error adentro vuelve al *savepoint* y lo de afuera se confirma; sin ellas, se pierde todo.
  Responde en un comentario qué es un *savepoint* y qué hace `@Transactional(propagation = NESTED)` en Spring.

**36 🟠 [H2] Conciliación contra el extracto.** Un *full outer join*.
- Firma: una tabla `StatementLines` (fecha, monto, referencia) y `fun reconcile(db: Database): List<Pair<String?,
  Long?>>` que empareja líneas del extracto con asientos por monto y fecha; lo que no empareja de un lado o del otro
  aparece con `null`
- Casos: 3 emparejadas, una solo en el extracto, una solo en el ledger. H2 y PostgreSQL tienen `FULL JOIN`; escríbelo
  con `LEFT JOIN` + `UNION` para que corra también en MySQL.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 [todos] `LedgerQueries` de `jpa`, en el DSL.** Los mismos reportes.
- Firma: porta cada consulta de `jpa/LedgerQueries.kt` al DSL de Exposed con la misma firma y los mismos datos
  (`jpa/Seed.kt` cargado con el DSL)
- Casos: cada reporte da lo mismo que en JPA; ninguno hace más de 2 SELECT. Anota cuál fue más fácil en cada uno.

**38 🔴 [H2] Tu mini Exposed.** Un DSL de consultas.
- Firma: `abstract class MiniTable(val name: String)` con columnas tipadas (`fun text(n: String): Col<String>`), un
  `infix fun <T> Col<T>.eq(v: T): Cond` y `fun MiniTable.select(vararg cols: Col<*>): MiniQuery` con `where { }` que
  produce `Pair<String, List<Any?>>` (SQL con `?` y parámetros)
- Casos: `MiniAccounts.select(id, balance).where { currency eq "USD" }` → el SQL y los parámetros esperados; correrlo
  con JDBC da las mismas filas que Exposed. Usa lo de `01 · dsl` (`@DslMarker`, receptores).

**39 🔴 [PG] [MySQL] Concurrencia con corrutinas.** El ledger bajo carga.
- Firma: 50 corrutinas que hacen 20 transferencias al azar (semilla fija) entre 10 cuentas con `suspendTransaction`,
  reintentando ante *deadlock* o error de serialización
- Casos: la suma de saldos se conserva, `unbalancedEntries()` vacía y ningún saldo negativo; cuenta los reintentos.
  Explica por qué ordenar los dos UPDATE por id de cuenta evita casi todos los *deadlocks*.

**40 🔴 [todos] Archivos dorados de SQL.** Que el SQL no cambie sin que lo veas.
- Firma: `fun recordSql(db: Database, operation: String, block: () -> Unit): String` que escribe lo registrado por
  `SqlRecorder` (con los literales reemplazados por `?`) y una prueba que lo compara con
  `src/test/resources/sql/<motor>/<operación>.sql`; con `-Dsql.update=true` reescribe los archivos
- Casos: los tres motores para `transfer`, `movements` y `upsertRate`; cambiar una consulta del repositorio hace
  fallar la comparación con un diff legible.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ El ledger en Exposed.** El mismo contrato del `LedgerRepository` de `jdbc`, implementado con el DSL de Exposed.
- Firma: extrae de `jdbc/LedgerRepository` una interfaz `LedgerPort` (todas sus operaciones públicas: abrir cuentas,
  buscar, transferir, movimientos, `entriesMatching`, `unbalancedEntries`, `freeze`, `deleteAccount`, `upsertRate`,
  `rate`, `rateCount`, `overwriteBalance`) y escribe `ExposedLedger : LedgerPort` solo con el DSL (nada de SQL en
  cadenas); adapta `LedgerRepositoryContract` para que reciba un `LedgerPort` y córrelo contra las dos implementaciones
- **Se verifica con:** el contrato de `jdbc` en verde en PostgreSQL y MySQL con `ExposedLedger` (incluida la prueba de
  la actualización perdida y la del upsert), y el SQL que genera cada operación guardado con `SqlRecorder` en
  `build/sql/exposed/<motor>/` y revisado: ninguna operación hace N+1 (como mucho una sentencia por fila escrita).

[↑ Volver al índice](#índice)
