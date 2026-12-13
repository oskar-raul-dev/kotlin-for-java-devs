# Ejercicios: SQLDelight

<!-- toc -->
## Índice

- [Ejercicios: SQLDelight](#ejercicios-sqldelight)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `sqldelight` · **Dónde se resuelven:** `sqldelight/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../sqldelight/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 04-data test --tests '*.sqldelight.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`LocalLedger`, `LocalWatchlist`, `inMemoryDriver`, `fileDriver`, `localDb`,
> `bigDecimalAdapter`, `toCents`, `fromCents`) y lo generado (`LocalDb`, `AccountQueries`, `MovementQueries`,
> `WatchlistQueries`, `Account`, `Movement`, `Watchlist`, `TotalByCurrency`). Las consultas nuevas van en los `.sq` de
> `src/main/sqldelight/dev/raul/oskar/learning/kotlin/sqldelight/db/` (el build regenera); un cambio de esquema necesita
> su `.sqm` en `src/main/sqldelight/migrations/` o `verifyMainLocalDbMigration` falla. Todo corre en SQLite, sin
> Docker. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 SQL primero frente a anotaciones.** SQLDelight frente a Room.
- Firma: un comentario con la misma consulta "movimientos de una cuenta" en un `.sq` y como DAO de Room (`@Dao`,
  `@Query`), y una prueba que la corre con SQLDelight
- Casos: la prueba devuelve los movimientos. Responde en un comentario: en SQLDelight el SQL es la fuente y se
  generan los tipos (sirve en JVM, Android, iOS y web); en Room las anotaciones sobre Kotlin generan el código con KSP
  y es solo Android/KMP reciente. Los dos validan el SQL al compilar.

**02 🟢 Una consulta con nombre.** Cuentas de una moneda.
- Firma: `selectByCurrency:` en `Account.sq` y `fun accountsIn(db: LocalDb, currency: String): List<AccountRow>`
- Casos: dos USD y un EUR; una moneda sin cuentas → lista vacía.

**03 🟢 `executeAsOne`, `executeAsOneOrNull`, `executeAsList`.** Tres contratos.
- Firma: tres pruebas con `selectById` sobre 0 y 1 filas, y con una consulta sin `WHERE` sobre 2 filas
- Casos: `executeAsOne` sin filas lanza (`NullPointerException`: cópiala) y con dos también (`IllegalStateException`);
  `executeAsOneOrNull` devuelve `null`.

**04 🟢 Parámetros con nombre.** `:id` frente a `?`.
- Firma: una consulta `byRange:` con `:min` y `:max` sobre `balance_cents`
- Casos: los nombres aparecen en la firma generada (`byRange(min = …, max = …)`); con `?` serían `value_` y `value__`
  (anota lo que genera).

**05 🟢 🎤 ¿Qué valida SQLDelight al compilar?** Romperlo a propósito.
- Firma: tres cambios en un `.sq` que rompen el build: una columna inexistente, un tipo que no compara y una
  función que el dialecto no tiene
- Casos: copia el mensaje del plugin de cada uno y vuelve atrás. Responde en un comentario: valida nombres, tipos,
  aridad de parámetros y el dialecto configurado (`sqlite-3-38-dialect`); no valida lo que solo se sabe al correr
  (datos, *locks*, rendimiento).

**06 🟢 Proyecciones.** Un tipo generado por consulta.
- Firma: `balancesOnly:` con `SELECT id, balance_cents FROM account`
- Casos: el tipo generado (`BalancesOnly`) tiene solo esas dos propiedades; anota su nombre y su paquete.

**07 🟢 `SUM` y nulos.** Lo que dice el tipo.
- Firma: `fun totalOf(db: LocalDb, currency: String): BigDecimal` con una consulta nueva sin `COALESCE`
- Casos: sin filas, la columna generada es `Long?` y vale `null`; con `COALESCE` es `Long`. Compara con
  `TotalByCurrency.total_cents`.

**08 🟢 Borrar con resultado.** Cuántas filas cambió.
- Firma: `fun remove(db: LocalDb, symbol: String): Long` con `remove` seguido de `SELECT changes()` (o con el valor que
  devuelve `execute`)
- Casos: un ticker que estaba → 1; uno que no → 0.

**09 🟢 Centavos.** Dinero exacto en SQLite.
- Firma: pruebas de `toCents` y `fromCents` con 0, negativos y el máximo de `Long`
- Casos: `BigDecimal("-12.34").toCents() == -1234L`; `10.005` lanza; comenta por qué no se guarda `REAL` (`0.1 + 0.2`).

**10 🟢 Un `ColumnAdapter` propio.** `TEXT AS LocalDate`.
- Firma: una tabla `snapshot (account_id TEXT, taken_on TEXT AS java.time.LocalDate, balance_cents INTEGER)` con su
  migración y un adaptador
- Casos: guardar y leer una fecha; la columna en SQLite es texto ISO (`2026-10-07`). Comenta qué pasa si olvidas pasar
  el adaptador al construir `LocalDb`.

**11 🟢 `INSERT OR IGNORE` frente a `INSERT OR REPLACE`.** Qué hace cada uno.
- Firma: una consulta `replace:` con `INSERT OR REPLACE` en `Movement.sq`
- Casos: repetir una fila con otra descripción: IGNORE conserva la vieja, REPLACE la cambia; con una fila que viola el
  CHECK, los dos la descartan o fallan (mídelo y explica con la prueba `INSERT OR IGNORE also swallows CHECK violations`).

**12 🟢 El driver.** Memoria frente a archivo.
- Firma: dos pruebas: datos en `inMemoryDriver()` y en `fileDriver(tempFile)`, cerrando y reabriendo cada uno
- Casos: en memoria los datos mueren al cerrar; en archivo sobreviven. Anota qué `PRAGMA user_version` queda en el
  archivo.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo se migra el esquema?** Una migración nueva.
- Firma: agrega `last_synced_at INTEGER` a `account` con `2.sqm`, genera `2.db` con `generateMainLocalDbSchema` antes
  de cambiar el `.sq` y corre `verifyMainLocalDbMigration`
- Casos: una base de la versión 2 se migra a la 3 con los datos intactos (como la prueba `a version 1 database is
  migrated …`). Responde en un comentario el ciclo: snapshot `.db` de la versión vieja, `.sqm` con el cambio, `.sq`
  con el esquema nuevo, verificación al compilar.

**14 🟡 Transacciones con resultado.** `transactionWithResult`.
- Firma: `fun applyTransfer(db: LocalDb, from: String, to: String, amount: BigDecimal, entryId: Long): Boolean` que
  mueve saldos e inserta los dos movimientos, y devuelve `false` si el origen no alcanza (con `rollback()`)
- Casos: con saldo → `true` y todo guardado; sin saldo → `false` y nada cambia.

**15 🟡 `afterCommit` y `afterRollback`.** Avisar solo si se confirmó.
- Firma: `fun saveAndNotify(db: LocalDb, …, notify: (String) -> Unit)` que llama a `notify` en `afterCommit`
- Casos: si la transacción falla, `notify` no se llama; si se confirma, se llama una vez.

**16 🟡 `Flow` de una fila.** `mapToOneOrNull`.
- Firma: `fun accountFlow(db: LocalDb, id: String): Flow<AccountRow?>`
- Casos: emite `null`, luego la cuenta al guardarla y el saldo nuevo al cambiarlo (usa `produceIn` como la prueba de la
  lección, o Turbine si lo agregas pidiendo la versión).

**17 🟡 Re-ejecución de más.** Medirlo.
- Firma: un contador de emisiones de `accountFlow(db, ana)` mientras se modifican 10 cuentas distintas
- Casos: emite 11 veces aunque `ana` no cambió; con `distinctUntilChanged()` solo 1. Explica por qué SQLDelight avisa
  por tabla y no por fila.

**18 🟡 Paginación.** `OFFSET` frente a clave.
- Firma: `byAccountPage:` con `LIMIT :limit OFFSET :offset` y comparación con `byAccountAfter`
- Casos: 25 movimientos, páginas de 10; si llega un movimiento nuevo con `entry_id` menor entre páginas, la de
  `OFFSET` repite uno y la de clave no.

**19 🟡 `IN` con una lista.** Varios tickers a la vez.
- Firma: `bySymbols:` con `WHERE symbol IN ?` y `fun watchlistOf(db: LocalDb, symbols: Collection<String>)`
- Casos: tres de cinco tickers; lista vacía → anota qué genera SQLDelight y qué devuelve.

**20 🟡 🎤 Room frente a SQLDelight en KMP.** Una respuesta.
- Firma: un comentario y una prueba que muestre el mismo código de `LocalLedger` usado con dos drivers distintos
  (memoria y archivo) sin cambiar una línea
- Casos: la prueba pasa con los dos drivers. Responde en un comentario: qué cambia entre JVM (`JdbcSqliteDriver`),
  Android (`AndroidSqliteDriver`), iOS (`NativeSqliteDriver`) y web (`WebWorkerDriver`), y qué ofrece Room KMP hoy.

**21 🟡 Una vista.** `CREATE VIEW` en un `.sq`.
- Firma: una vista `account_balance_check` que une `account` con el neto de `movement` y una consulta que devuelve las
  cuentas cuyo saldo no coincide
- Casos: después de guardar movimientos coherentes, vacía; cambiar un saldo a mano hace aparecer la cuenta.

**22 🟡 Un `JOIN` con tipo propio.** Movimientos con su moneda.
- Firma: `movementsWithCurrency:` que une `movement` y `account`
- Casos: el tipo generado trae las columnas de los dos; dos cuentas en monedas distintas.

**23 🟡 *Upsert* de la lista de seguimiento.** Reordenar.
- Firma: `fun moveTo(db: LocalDb, symbol: String, position: Long)` que corre las demás posiciones en una transacción
- Casos: mover el tercero al primer lugar deja `1, 2, 3` sin huecos ni repetidos.

**24 🟡 `FTS5`.** Buscar en descripciones.
- Firma: una tabla virtual `movement_search USING fts5(description, content='movement')` (o una tabla aparte que llenas)
  y `fun search(db: LocalDb, text: String): List<Long>`
- Casos: buscar "pago" encuentra los asientos con esa palabra; anota si el dialecto 3.38 del plugin acepta `fts5` y qué
  hace falta.

**25 🟡 Agrupar por día.** Fechas en SQLite.
- Firma: guarda la fecha de cada movimiento como texto ISO (migración nueva) y `byDay:` con `GROUP BY` sobre esa
  columna
- Casos: tres días con movimientos; el neto de cada día. Comenta por qué en SQLite conviene ISO-8601 o *epoch* y no un
  formato local.

**26 🟡 Sincronización idempotente.** Lo del servidor, una sola vez.
- Firma: `fun sync(db: LocalDb, accountId: String, fromServer: List<MovementRow>, serverBalance: BigDecimal)` que
  guarda movimientos y saldo en una transacción
- Casos: aplicar dos veces la misma respuesta deja lo mismo; una respuesta con un movimiento nuevo suma solo ese.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 SQL primero frente a ORM.** El mismo caso en SQLDelight y Exposed.
- Firma: `LocalLedger` reescrito con Exposed sobre SQLite (`Database.connect("jdbc:sqlite:…")`), con las mismas pruebas
- Casos: las pruebas de la lección pasan con los dos. Responde en un comentario qué es más fácil de mantener en una app
  KMP y por qué Exposed no corre en iOS.

**28 🟠 Corrutinas con un pool.** Lecturas y escrituras concurrentes.
- Firma: un `JdbcSqliteDriver` sobre archivo con `journal_mode=WAL` y 10 corrutinas que leen mientras una escribe
- Casos: ninguna lectura falla con `SQLITE_BUSY`; sin WAL, anota qué pasa. Explica por qué SQLite permite un solo
  escritor a la vez.

**29 🟠 Migración con datos.** Mover una columna.
- Firma: una migración que separa `watchlist.alert_price` en una tabla `alert (symbol, price, created_at)` copiando los
  datos (`INSERT INTO … SELECT`) y quitando la columna (recrear la tabla: SQLite no siempre puede `DROP COLUMN`)
- Casos: una base con alertas se migra y las alertas siguen ahí; `verifyMigrations` pasa.

**30 🟠 Probar todas las migraciones.** De la 1 a la última.
- Firma: una prueba parametrizada que crea la base en cada versión vieja (con los `.db` guardados), le pone datos y la
  migra hasta la actual
- Casos: los datos sobreviven en todas; una migración que borra datos hace fallar su caso.

**31 🟠 Saldo materializado frente a calculado.** Medir.
- Firma: 50 000 movimientos y dos formas de leer el saldo: la columna `balance_cents` y el `SUM` de `netCents`, con y
  sin el índice `movement_by_account`
- Casos: mismos números; mide los cuatro casos (calentamiento y 3 repeticiones). Comenta cuándo conviene materializar.

**32 🟠 Un repositorio con caché en memoria.** Sin consultas de más.
- Firma: `class CachedLedger(db: LocalDb)` que guarda en un `StateFlow<Map<String, AccountRow>>` lo que observa de
  `accountsFlow()`
- Casos: leer un saldo no consulta la base (cuenta consultas con un driver envoltorio); un cambio en la base llega al
  `StateFlow`.

**33 🟠 🎤 ¿Por qué SQLite en el teléfono?** Y no un archivo JSON.
- Firma: guardar 10 000 movimientos como un JSON (kotlinx-serialization no está en 04-data: usa un formato simple de
  líneas) y en SQLite; buscar los de una cuenta
- Casos: mide escritura y búsqueda de las dos. Responde en un comentario: transacciones, índices, consultas parciales,
  migraciones, sin cargar todo en memoria.

**34 🟠 Un driver que registra.** El SQL que corre de verdad.
- Firma: `class LoggingDriver(val delegate: SqlDriver) : SqlDriver by delegate` que registra el SQL de `execute` y
  `executeQuery`
- Casos: `saveMovements` de 3 filas corre 3 INSERT dentro de una transacción; `accountsFlow` vuelve a correr su SELECT
  tras cada cambio.

**35 🟠 Conflictos de sincronización.** Último en escribir gana… o no.
- Firma: un campo `updated_at` en `account` y `fun merge(db: LocalDb, fromServer: AccountRow, serverUpdatedAt: Long)`
  que solo aplica si el servidor es más nuevo
- Casos: servidor más nuevo → aplica; más viejo → conserva el local; empate → decide y documenta.

**36 🟠 La cola de operaciones sin red.** *Outbox* local.
- Firma: una tabla `pending_operation (id INTEGER PRIMARY KEY AUTOINCREMENT, payload TEXT, attempts INTEGER)` y
  funciones `enqueue`, `next`, `markDone`, `markFailed`
- Casos: tres operaciones salen en orden; una que falla vuelve con `attempts + 1`; las hechas no vuelven. Es la base del
  🐉 2 (la app que funciona sin red).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini SQLDelight.** Generar Kotlin desde SQL.
- Firma: un generador (una función, no un plugin) que lee un `.sq` sencillo (una tabla y consultas `nombre: SELECT …
  WHERE col = ?`) y escribe el código Kotlin de una data class y un objeto de consultas sobre JDBC
- Casos: con `Watchlist.sq` simplificado genera código que compila (compílalo en la prueba con el compilador embebido o
  compáralo con un archivo dorado). Lo verás en serio en `06 · ksp`.

**38 🔴 El libro mayor local completo.** Asientos y líneas.
- Firma: tablas `journal_entry` y `posting` en el teléfono con su migración, y `fun book(db: LocalDb, entry: …)` que
  valida doble partida antes de guardar
- Casos: un asiento desbalanceado se rechaza; uno balanceado mueve los dos saldos; `account_balance_check` (ejercicio
  21) queda vacía.

**39 🔴 Consultas reactivas finas.** Avisar solo si cambió lo mío.
- Firma: un `Flow` de una cuenta que se suscribe a la tabla pero solo vuelve a consultar si el cambio tocó esa cuenta
  (con un registro de ids cambiados que llenan tus funciones de escritura)
- Casos: 10 cambios en otras cuentas → 0 consultas extra; un cambio en la suya → 1. Compara con el ejercicio 17.

**40 🔴 Exportar e importar.** Una copia de seguridad consistente.
- Firma: `fun backup(driver: SqlDriver, to: Path)` con `VACUUM INTO` y `fun restore(from: Path): SqlDriver` que valida
  la versión del esquema (y migra si es vieja)
- Casos: una copia hecha mientras otra corrutina escribe es consistente; restaurar una copia de la versión 1 la migra.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Capa local compartida.** Las consultas `.sq` de saldo, movimientos y lista de seguimiento con su migración.
- Firma: completa los `.sq` de la lección con todo lo que la app necesita (saldo por cuenta, movimientos paginados,
  lista de seguimiento ordenada con alertas, la cola sin red del 36) y una migración nueva `2.sqm` con su `2.db`;
  `LocalLedger` y `LocalWatchlist` no conocen la plataforma (solo reciben un `SqlDriver`)
- **Se verifica con:** pruebas en la JVM con SQLite en memoria; una migración `.sqm` aplicada sobre una base de la
  versión anterior con los datos intactos (y `verifyMainLocalDbMigration` en verde); y la misma capa usada luego por
  `11-multiplatform` sin cambios (cuando exista su lección `shared`).

[↑ Volver al índice](#índice)
