# Ejercicios: jOOQ desde Kotlin

<!-- toc -->
## Índice

- [Ejercicios: jOOQ desde Kotlin](#ejercicios-jooq-desde-kotlin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `jooq` · **Dónde se resuelven:** `jooq/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../jooq/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 04-data test --tests '*.jooq.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Etiquetas de motor como en `jdbc`: `[todos]`, `[H2]`, `[PG]`, `[MySQL]`.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa lo de la lección (`JooqDb`,
> `recreateSchema`, `schemaSql`, `JooqLedgerRepository`, `MarketAnalytics`, `InMemoryMarket`, `tickSeries`, `TickRow`,
> `DailyVwap`, `MovingAverage`) y las tablas generadas (`ACCOUNT`, `JOURNAL_ENTRY`, `POSTING`, `FX_RATE`, `TICK`, en
> `jooq.generated.tables.references`). Si cambias `src/main/resources/jooq/schema.sql`, el build regenera el código.
> Las pruebas con PostgreSQL o MySQL se saltan si su contenedor está abajo, como en `JooqContract`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 12, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 [H2] jOOQ frente a JPA: ¿cuándo cada uno?** Una respuesta con código.
- Firma: el reporte "saldo por moneda con cantidad de cuentas" escrito con jOOQ y con JPQL de la lección `jpa`
- Casos: mismos números. Responde en un comentario: jOOQ cuando el SQL es el centro (reportes, ventanas, CTE,
  upserts, esquemas que no diseñaste); JPA cuando el modelo de objetos manda (agregados que se cargan, cambian y
  guardan). Se pueden combinar en un mismo proyecto.

**02 🟢 [H2] `selectFrom` y el `Record` generado.** Leer una cuenta como registro.
- Firma: `fun accountRecord(ctx: DSLContext, id: String): AccountRecord?`
- Casos: existe → sus campos tipados (`record.balance` es `BigDecimal`, no nulo); no existe → `null`. Compara el tipo
  de `record.balance` con el de `ACCOUNT.BALANCE` (`TableField<…, BigDecimal?>`) y explica la diferencia.

**03 🟢 [H2] `fetch(campo)`.** Una columna como lista.
- Firma: `fun ids(ctx: DSLContext, currency: String): List<String>`
- Casos: dos USD y un EUR; el resultado no tiene nulos aunque `fetch(ACCOUNT.ID)` devuelva `List<String?>`
  (decide entre `filterNotNull()` y `!!` y explica).

**04 🟢 [todos] El SQL que escribe jOOQ.** `renderInlined`.
- Firma: `fun sqlOf(dialect: SQLDialect): String` para `select … from ACCOUNT where BALANCE > 100 order by ID limit 2`
  con `DSL.using(dialect)` (sin conexión)
- Casos: en PostgreSQL `limit`, en MySQL comillas invertidas; en un dialecto de SQL Server (solo para mirar el texto,
  si tu edición lo permite) `top`/`offset … fetch`. Comenta qué hace jOOQ cuando el dialecto no soporta algo.

**05 🟢 [H2] `fetchOne`, `fetchAny`, `fetchSingle`.** Tres contratos.
- Firma: tres pruebas sobre una consulta que devuelve 0, 1 y 2 filas
- Casos: `fetchOne` → `null`, la fila y `TooManyRowsException`; `fetchAny` → `null`, la fila y la primera;
  `fetchSingle` → `NoDataFoundException`, la fila y `TooManyRowsException`. ¿Cuál usa el repositorio en cada método y
  por qué?

**06 🟢 🎤 [H2] ¿Qué gana generar código desde el esquema?** Un error que no compila.
- Firma: un comentario con un SQL en cadena con un nombre de columna mal escrito y su versión jOOQ
- Casos: la cadena compila y falla en la prueba; la versión jOOQ no compila (anota el error). Responde en un
  comentario qué ganas (nombres y tipos verificados al compilar, autocompletado, refactors) y qué pagas (el build depende
  del esquema; regenerar al cambiarlo).

**07 🟢 [H2] `update … set … where`.** Congelar una cuenta.
- Firma: `fun freeze(ctx: DSLContext, id: String): Boolean`
- Casos: existente → `true`; inexistente → `false`; una transferencia desde la congelada falla.

**08 🟢 [H2] `delete` y la foreign key.** Lo que no se puede borrar.
- Firma: `fun deleteAccount(ctx: DSLContext, id: String): Boolean`
- Casos: sin postings se borra; con postings lanza `DataIntegrityViolationException` (subclase de
  `DataAccessException`: comprueba cuál).

**09 🟢 [H2] `UpdatableRecord`.** Cargar, cambiar, guardar.
- Firma: `fun rename(ctx: DSLContext, entryId: Long, description: String)` con `ctx.fetchSingle(JOURNAL_ENTRY,
  JOURNAL_ENTRY.ID.eq(entryId))`, cambiar `description` y `store()`
- Casos: la descripción cambia; `changed()` es `true` antes de `store()` y `false` después; `store()` sin cambios no
  manda UPDATE (compruébalo con un `ExecuteListener` que cuente).

**10 🟢 [todos] `CHAR(3)` rellena.** El `trim` del repositorio.
- Firma: una prueba que guarda la moneda `"US"` (dos letras) en `ACCOUNT.CURRENCY` y la lee sin `trim`
- Casos: anota qué devuelve cada motor (`"US "` en PostgreSQL); explica por qué `toAccount` hace `trim()`.

**11 🟢 [H2] `Records.mapping`.** De registro a `data class`.
- Firma: `fun accountsMapped(ctx: DSLContext): List<AccountRow>` con `.fetch(Records.mapping { id, currency, balance,
  status -> … })`
- Casos: igual que `accounts()`; intenta `mapping(::AccountRow)` y anota el error de tipos (los `TableField` son
  nullables).

**12 🟢 🎤 [H2] ¿Cómo escribirías una media móvil en SQL?** Con una ventana.
- Firma: la consulta de `MarketAnalytics.movingAverage` escrita como SQL plano en un comentario, y la misma con
  `RANGE` en vez de `ROWS`
- Casos: con dos ticks en el mismo instante, `ROWS` y `RANGE` dan resultados distintos (pruébalo). Responde en un
  comentario qué es una función de ventana y por qué no colapsa filas como `GROUP BY`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 [todos] Velas diarias.** OHLC con agregados.
- Firma: `data class Candle(val day: LocalDate, val open: BigDecimal, val high: BigDecimal, val low: BigDecimal, val
  close: BigDecimal)` y `fun dailyCandles(ctx: DSLContext, symbol: String): List<Candle>`
- Casos: `high`/`low` con `max`/`min`; `open`/`close` con `firstValue`/`lastValue` sobre una ventana por día (cuidado
  con el marco por defecto de `lastValue`); igual al cálculo en memoria sobre `tickSeries`.

**14 🟡 [todos] Una CTE.** `with … as`.
- Firma: `fun topDays(ctx: DSLContext, symbol: String, n: Int): List<LocalDate>` con una CTE de volumen diario y una
  consulta que ordena y limita
- Casos: los `n` días de más volumen; empate → el día más antiguo primero.

**15 🟡 [H2] Un `ExecuteListener`.** Contar y registrar sentencias.
- Firma: `class CountingListener : ExecuteListener` que guarda el SQL de cada ejecución, y un `DSLContext` derivado con
  `configuration().derive(DefaultExecuteListenerProvider(listener))`
- Casos: `transfer` hace 4 sentencias (el asiento, el lote de líneas y dos UPDATE); `movements` hace 1.

**16 🟡 [todos] `onDuplicateKeyIgnore` frente a `onConflictDoNothing`.** Insertar si no existe.
- Firma: `fun openIfAbsent(ctx: DSLContext, account: AccountRow): Boolean`
- Casos: la primera vez `true`, la segunda `false` sin error, en los tres motores; copia el SQL de cada uno.

**17 🟡 [H2] Transacciones anidadas.** `transaction` dentro de `transaction`.
- Firma: una transferencia exterior que, en una transacción anidada, intenta registrar una comisión que falla
- Casos: jOOQ usa un *savepoint* para la anidada (la exterior se confirma sin la comisión). Compara con el ejercicio 35
  de `exposed`.

**18 🟡 [todos] Lotes.** `batchInsert` frente a un INSERT con muchas filas.
- Firma: insertar 5 000 ticks con `batchInsert(records)`, con `insertInto(...).valuesOfRows(...)` y con `batch(…)` de
  sentencias con parámetros
- Casos: mismo resultado; mide las tres (calentamiento y 3 repeticiones) y anota la tabla por motor.

**19 🟡 [H2] Consultas dinámicas.** Filtros opcionales.
- Firma: `fun search(ctx: DSLContext, currency: String? = null, minBalance: BigDecimal? = null, status: String? = null):
  List<AccountRow>` que arma la condición con `noCondition()` y `and`
- Casos: sin filtros → todas; cada filtro solo; los tres juntos. Muestra el SQL de cada caso: sin filtros no hay
  `WHERE`.

**20 🟡 🎤 [todos] Tipos generados y nulos.** *Platform types* sin generador Kotlin.
- Firma: cambia el generador a `org.jooq.codegen.JavaGenerator` en una copia del build (o en un módulo aparte) y usa
  `ACCOUNT.BALANCE` desde Kotlin
- Casos: con el generador Java, el tipo es `BigDecimal!` y un `null` llega a Kotlin sin aviso; con `KotlinGenerator` y
  `isKotlinNotNullRecordAttributes` el registro es no nulo. Responde en un comentario por qué los `TableField` siguen
  siendo nullables (una columna NOT NULL puede venir nula en un LEFT JOIN).

**21 🟡 [todos] `LEFT JOIN` y nulos.** Cuentas con o sin movimientos.
- Firma: `fun movementCounts(ctx: DSLContext): Map<String, Int>` con `leftJoin(POSTING).onKey()` y `count(POSTING.ID)`
- Casos: una cuenta sin movimientos aparece con 0 (no con 1: `count(*)` contaría la fila nula; pruébalo).

**22 🟡 [H2] `MULTISET`.** Asientos con sus líneas en una consulta.
- Firma: `data class EntryWithLines(val id: Long, val description: String, val lines: List<Pair<String, BigDecimal>>)`
  y `fun entriesWithLines(ctx: DSLContext): List<EntryWithLines>` con `multiset(select … from POSTING where …)`
- Casos: tres asientos con dos líneas cada uno; una sola sentencia (cuéntala). Comenta cómo lo emula jOOQ en cada motor
  (JSON o XML).

**23 🟡 [todos] Fechas.** Agrupar por día sin zonas.
- Firma: `fun ticksPerDay(ctx: DSLContext): Map<LocalDate, Int>` con `cast(TICK.TS, SQLDataType.LOCALDATE)` y la misma
  con `trunc(TICK.TS, DatePart.DAY)`
- Casos: mismos resultados; muestra el SQL de cada una en los tres motores.

**24 🟡 [PG] [MySQL] Funciones propias de un motor.** Lo que no es portable.
- Firma: el VWAP diario usando `date_trunc` crudo (`field("date_trunc('day', {0})", …)`) en PostgreSQL
- Casos: corre en PostgreSQL y falla en MySQL (copia el error); la versión con `cast` corre en los dos. Comenta: escribir
  "a la jOOQ" no hace portable una función que un motor no tiene.

**25 🟡 [H2] Paginación por clave.** `seek`.
- Firma: `fun pageAfter(ctx: DSLContext, symbol: String, after: LocalDateTime?, size: Int): List<TickRow>` con
  `orderBy(TICK.TS, TICK.ID).seek(…)`
- Casos: recorrer 60 ticks en páginas de 25 da los 60 sin repetir ni saltar, aunque haya ticks con el mismo `ts`.

**26 🟡 [todos] Un reporte de conciliación.** Diferencias entre saldo y postings.
- Firma: `fun mismatches(ctx: DSLContext, opening: Map<String, BigDecimal>): List<String>` con una subconsulta
  correlacionada del neto por cuenta
- Casos: después de transferencias, vacío; un `UPDATE` absoluto que rompe una cuenta la hace aparecer.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 [todos] Exposed frente a jOOQ.** El mismo repositorio, dos librerías.
- Firma: una prueba que corre las mismas operaciones con `ExposedLedgerRepository` y `JooqLedgerRepository` y compara
  resultados y número de sentencias
- Casos: mismos datos; anota el número de sentencias por operación. Responde en un comentario: jOOQ genera desde el
  esquema (la base manda), Exposed declara el esquema en Kotlin (el código manda); jOOQ cubre más SQL, Exposed es
  más idiomático y trae capa DAO.

**28 🟠 [todos] Velas por intervalo.** De ticks a velas de 15 minutos.
- Firma: `fun candles(ctx: DSLContext, symbol: String, minutes: Int): List<Candle>` agrupando por "piso" del instante al
  múltiplo de `minutes` (con aritmética de fechas en SQL o con `extract`)
- Casos: igual al cálculo en memoria; un intervalo sin ticks no aparece.

**29 🟠 [todos] El ranking del día.** `rank()` y `dense_rank()`.
- Firma: `fun dailyLeaders(ctx: DSLContext, day: LocalDate): List<Pair<String, Int>>` (ticker, puesto) por variación
  porcentual entre el primer y el último tick del día
- Casos: cinco tickers; un empate muestra la diferencia entre `rank` y `dense_rank`.

**30 🟠 [H2] Corrutinas sobre jOOQ.** Sin bloquear al que llama.
- Firma: `suspend fun <T> JooqDb.useSuspending(block: (DSLContext) -> T): T` con `withContext(Dispatchers.IO)`
- Casos: 20 llamadas concurrentes; anota los hilos. Comenta qué ofrece jOOQ con R2DBC (`DSL.using(connectionFactory)`)
  y por qué aquí no se usa.

**31 🟠 [todos] El SQL portable de verdad.** Traducir con el parser.
- Firma: `fun translate(sql: String, to: SQLDialect): String` con `DSL.using(to).parser().parse(sql)` y `render`
- Casos: un `CREATE TABLE` con IDENTITY, un `MERGE` y un `LIMIT` traducidos a MySQL y PostgreSQL; corre los traducidos
  en su motor. Relaciónalo con `recreateSchema`.

**32 🟠 [todos] Una tabla nueva en el esquema.** El ciclo completo.
- Firma: agrega a `schema.sql` la tabla `trade` (orden ejecutada: ticker, lado, precio, cantidad, `executed_at`) y
  `fun pnl(ctx: DSLContext, symbol: String): BigDecimal` (P&L realizado por FIFO, calculado en Kotlin sobre lo que
  devuelve la consulta)
- Casos: el build regenera `TRADE`; tres compras y dos ventas dan el P&L esperado a mano.

**33 🟠 🎤 [todos] ¿Cuándo SQL en la base y cuándo en Kotlin?** Medirlo.
- Firma: el VWAP diario de 200 000 ticks calculado en la base (`dailyVwap`) y trayendo las filas a Kotlin
  (`InMemoryMarket`)
- Casos: mismos resultados; mide tiempo y memoria de las dos. Responde en un comentario cuándo conviene cada una
  (volumen de datos, red, índices, reglas de negocio que cambian).

**34 🟠 [PG] Tipos de PostgreSQL.** `jsonb` en un esquema aparte.
- Firma: una tabla `audit_event (id, payload jsonb)` creada con SQL crudo y `fun eventsOf(ctx: DSLContext, account:
  String): List<String>` con `field("payload ->> 'account'")`
- Casos: tres eventos, dos de la cuenta → dos payloads. Comenta qué tendrías que configurar para generar `JSONB` con el
  generador (y por qué no con DDLDatabase sobre H2).

**35 🟠 [todos] Bloqueo pesimista.** `forUpdate()`.
- Firma: `fun debitLocked(ctx: DSLContext, id: String, amount: BigDecimal)` que lee el saldo con `forUpdate()`, valida
  y escribe absoluto
- Casos: dos hilos a la vez sobre la misma cuenta no pierden un débito (el segundo espera); sin `forUpdate()`, sí. En
  H2, anota si el resultado coincide.

**36 🟠 [todos] Archivos dorados del SQL.** Que una consulta no cambie a escondidas.
- Firma: un `ExecuteListener` que escribe el SQL normalizado de cada operación y una prueba que lo compara con
  `src/test/resources/sql/jooq/<motor>/<operación>.sql`
- Casos: los tres motores para `transfer`, `dailyVwap` y `upsertRate`; regenerar con `-Dsql.update=true`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 [todos] El libro de órdenes en SQL.** Mejor compra y mejor venta.
- Firma: una tabla `order_book (id, symbol, side, price, qty, placed_at)` y `fun topOfBook(ctx: DSLContext, symbol:
  String): Pair<BigDecimal?, BigDecimal?>` y `fun depth(ctx: DSLContext, symbol: String, levels: Int)` con ventanas
- Casos: órdenes de prueba escritas en la prueba; mejor compra = máximo de las compras, mejor venta = mínimo de las
  ventas; la profundidad agrega cantidad por precio. Compara con el motor en memoria que escribiste en `01 ·
  collections` (si lo hiciste).

**38 🔴 [todos] Recursión con CTE.** La cadena de transferencias.
- Firma: `fun reachable(ctx: DSLContext, from: String): Set<String>`: las cuentas a las que llegó dinero desde `from`,
  directa o indirectamente, con `withRecursive`
- Casos: A→B, B→C, C→A, D→E: desde A llega a {B, C, A}; un ciclo no hace infinita la consulta (explica cómo lo evitas).

**39 🔴 [todos] Generación desde una base real.** Otra fuente para el generador.
- Firma: en un módulo o *source set* aparte, configura `jooqCodegen` contra PostgreSQL de Testcontainers (o del compose)
  en vez de `DDLDatabase`
- Casos: el código generado es igual salvo lo que cambie el motor (anota las diferencias: tipos, nombres de
  restricciones, CHECK). Explica qué pierde el build (una base arriba para compilar) y qué gana (el esquema real, con
  sus tipos propios).

**40 🔴 [todos] Un `RecordMapper` genérico.** De registro a cualquier `data class`.
- Firma: `inline fun <reified T : Any> Record.toData(): T` con reflexión (constructor primario y nombres de parámetros
  = nombres de columna en *camelCase*)
- Casos: funciona con `AccountRow` y `MovementRow`; un parámetro sin columna lanza con un mensaje claro; compara su
  costo con `Records.mapping` en 100 000 filas (lo verás de nuevo en `06 · reflection`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Analítica del Mercado en SQL.** Velas, media móvil de 7 días y VWAP diario calculados en la base con jOOQ.
- Firma: carga `01-language/src/main/resources/data/ticks.json` (cópialo a `src/test/resources` de 04-data: las
  secciones no dependen entre sí) en `TICK`, y escribe `fun dailyCandles(...)`, `fun movingAverage7d(...)` (sobre el
  cierre diario, ventana de 7 días calendario con `RANGE` o de 7 filas con `ROWS`: decide y justifica) y `fun
  dailyVwap(...)` por ticker
- **Se verifica con:** los mismos resultados que el cálculo en memoria de `01 · functional` sobre `ticks.json`
  (reescríbelo aquí o porta su lógica), comparados uno a uno con una prueba, en PostgreSQL y MySQL.

[↑ Volver al índice](#índice)
