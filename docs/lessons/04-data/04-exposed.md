# 04 · `exposed` — Exposed (DSL y DAO)

<!-- toc -->
## Índice

- [04 · `exposed` — Exposed (DSL y DAO)](#04--exposed--exposed-dsl-y-dao)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué es Exposed y dónde cae](#1-qué-es-exposed-y-dónde-cae)
    - [2. El esquema en Kotlin](#2-el-esquema-en-kotlin)
    - [3. El DSL: SQL que el compilador revisa](#3-el-dsl-sql-que-el-compilador-revisa)
    - [4. Transacciones: el bloque es la transacción](#4-transacciones-el-bloque-es-la-transacción)
    - [5. Corrutinas: `suspendTransaction` no hace el JDBC asíncrono](#5-corrutinas-suspendtransaction-no-hace-el-jdbc-asíncrono)
    - [6. La capa DAO: entidades sin proxies](#6-la-capa-dao-entidades-sin-proxies)
    - [7. La caché de la transacción](#7-la-caché-de-la-transacción)
    - [8. N+1, igual que en JPA](#8-n1-igual-que-en-jpa)
    - [9. Decimales y la versión de la API](#9-decimales-y-la-versión-de-la-api)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-data` · **Paquete:** `dev.raul.oskar.learning.kotlin.exposed` · **Caso:** Banco (el ledger de `jdbc`)
**Enlaces:** [temario](../../Temario.md#04--exposed--exposed-dsl-y-dao) · [ejercicios](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/exposed/Exercises.md) · [código](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/exposed/) · [pruebas](../../../04-data/src/test/kotlin/dev/raul/oskar/learning/kotlin/exposed/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A acceder a SQL con Exposed, el framework SQL de JetBrains, en sus dos estilos: el **DSL** (SQL tipado, las columnas
son objetos de Kotlin) y la capa **DAO** (entidades livianas, más cerca de JPA). Sobre el mismo ledger del Banco que
`jdbc`, con el esquema escrito en Kotlin y tres motores (H2, PostgreSQL y MySQL) pasando el mismo contrato.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué es Exposed y dónde cae

En Java, el acceso a datos suele estar en un extremo u otro: JDBC con SQL en cadenas (control total, cero ayuda del
compilador) o JPA/Hibernate (objetos que se cargan, cambian y se guardan solos, con mucha magia por debajo). Exposed
ocupa el medio con dos capas sobre JDBC:

| Capa | Se parece a | Devuelve | La lección |
|---|---|---|---|
| DSL | jOOQ, Querydsl, SQL a mano | `ResultRow` (filas) | `ExposedLedgerRepository` |
| DAO | JPA, ActiveRecord | Entidades con identidad | `AccountEntity`, `DaoLedger` |

Las dos comparten las tablas (`Tables.kt`) y las transacciones. No hay proxies, ni `EntityManager`, ni carga perezosa
por bytecode: la capa DAO es explícita y su "contexto de persistencia" es la transacción en curso. → [Exposed][home]

[↑ Volver al índice](#índice)

### 2. El esquema en Kotlin

Una tabla es un `object` y cada columna una propiedad tipada: `Accounts.balance` es un `Column<BigDecimal>`, así que
`Accounts.balance eq "x"` no compila. Las variantes que usa la lección:

- `IdTable<String>` para `Accounts`, porque su clave es el número de cuenta (`varchar("id", 20).entityId()`);
- `LongIdTable` para `JournalEntries` y `Postings`, que traen un `id` autoincremental;
- `Table` para `FxRates`, sin `id` propio, con la moneda como `primaryKey`.

`reference("entry_id", JournalEntries)` crea la columna **y** la foreign key; `.check("nombre") { it greaterEq 0 }` el
CHECK; `.default("OPEN")` el valor por defecto; `date(...)` viene del módulo `exposed-java-time`. `SchemaUtils.create`
escribe el DDL de cada motor desde aquí: en `jdbc`, cada `Dialect` lo traía escrito a mano. Para producción, el esquema
lo manejan migraciones versionadas (Flyway, Liquibase); `SchemaUtils` sirve para pruebas y prototipos. →
[Working with tables][tables]

[↑ Volver al índice](#índice)

### 3. El DSL: SQL que el compilador revisa

`Accounts.selectAll().where { Accounts.currency eq currency }` se lee como SQL y se escribe con funciones de Kotlin:
`eq`, `and`, `greaterEq`, `like` son funciones infijas (lo de `01 · dsl`), y `where { }` recibe una lambda que arma la
condición. Todo valor va como **parámetro** (prueba `values are bound as parameters - no sql injection`). Lo que la
lección usa:

- `batchInsert` para el lote de cuentas y de postings; `insertAndGetId` para el id generado del asiento;
- `update({ condición }) { it[balance] = balance + delta }`: una actualización **relativa**, como en `jdbc`, para no
  perder escrituras concurrentes;
- `innerJoin` sobre las foreign keys declaradas (`movements`), `Case().When(...).Else(...)` y `having`
  (`unbalancedEntries`);
- `upsert`, que Exposed escribe como `ON CONFLICT`, `ON DUPLICATE KEY UPDATE` o `MERGE` según el motor (prueba
  `upsert is translated to each engine`).

Las funciones de agregación tienen el tipo honesto: `Accounts.balance.sum()` es un `Expression<BigDecimal?>`, porque
`SUM` de cero filas es `NULL` (en `jdbc` había que acordarse del `COALESCE`). → [Querying data][dsl-query],
[CRUD operations][crud], [Joining tables][joins]

[↑ Volver al índice](#índice)

### 4. Transacciones: el bloque es la transacción

`transaction(db) { … }` abre una conexión, corre el bloque con la transacción como **receptor** (`JdbcTransaction`) y
hace commit si el bloque termina o rollback si lanza. Por dentro guarda la transacción en un `ThreadLocal`, como
`@Transactional` en Spring. Consecuencias que el temario marca como trampas:

- **Fuera del bloque no hay conexión.** Las consultas son perezosas: `transaction { Accounts.selectAll() }` devuelve
  la consulta sin correrla, y recorrerla afuera lanza `IllegalStateException` (prueba `a query used outside its
  transaction fails`). Se materializa adentro (`toList()`, `map { }`).
- **Un `transaction` dentro de otro se une al de afuera** por defecto: un error adentro tumba todo. Con
  `useNestedTransactions = true` (en `DatabaseConfig`) cada anidada usa un *savepoint* (ejercicio 35).
- **Reintentos:** `maxAttempts` repite el bloque ante `SQLException` (ejercicio 24), útil para *deadlocks* o errores
  de serialización, inútil para una clave repetida.

El aislamiento se pide por transacción (`transaction(db, transactionIsolation = …)`) o por defecto en `DatabaseConfig`.
→ [Transactions][tx]

[↑ Volver al índice](#índice)

### 5. Corrutinas: `suspendTransaction` no hace el JDBC asíncrono

Exposed 1.x trae `suspendTransaction(db) { }`, que guarda la transacción en el contexto de la corrutina en vez del
`ThreadLocal`; `newSuspendedTransaction` quedó en el paquete `experimental` (ejemplos viejos). La lección lo usa en
`totalBalanceSuspending`. Lo importante: el driver sigue siendo **JDBC**, así que cada consulta bloquea el hilo que la
ejecuta. Se suspende la corrutina que llama, no la espera de la base. Por eso se corre en `Dispatchers.IO` (o en hilos
virtuales, `02 · loom`). Exposed 1.x tiene además un módulo `exposed-r2dbc` para un driver no bloqueante (lo de
`r2dbc`); no se usa aquí. → [Transactions][tx], [Migration guide 1.0][migration]

[↑ Volver al índice](#índice)

### 6. La capa DAO: entidades sin proxies

`AccountEntity` hereda de `Entity<String>` y declara sus propiedades delegadas a columnas (`var balance by
Accounts.balance`); su `companion object : EntityClass<…>(Accounts)` trae `findById`, `find { }`, `all()` y `new { }`.
Las relaciones son también delegados: `referencedOn` (el lado "muchos": `PostingEntity.entry`) y `referrersOn` (el lado
"uno": `AccountEntity.postings`). → [Entity definition][dao-entity], [Relationships][dao-rel]

Diferencias con JPA que importan al venir de Java:

| JPA / Hibernate | Exposed DAO |
|---|---|
| `EntityManager` y contexto de persistencia | La transacción en curso y su `EntityCache` |
| *Dirty checking* al hacer `flush`/commit | Igual: los cambios se escriben al terminar o antes de una consulta |
| Proxies y carga perezosa por bytecode | Delegados: leer `posting.entry` hace la consulta en ese momento |
| `@Version` | No hay: se hace a mano (ejercicio 28) |
| Cascadas | No hay: se borra o se crea cada cosa |

`DaoLedger.transfer` escribe el saldo **absoluto** (`source.balance -= amount`): leer, sumar en la app y escribir. Con
dos transferencias a la vez se pierde una (ejercicio 23); el DSL relativo no tiene ese problema.

[↑ Volver al índice](#índice)

### 7. La caché de la transacción

Dentro de una transacción, la capa DAO guarda cada entidad cargada. Si después alguien cambia la fila con el DSL (o
con SQL crudo), la entidad **no se entera**: `staleAfterDslUpdate` lee 1000.00 después de un `UPDATE` a 1.00, y solo
`refresh()` trae el valor nuevo (prueba `an entity already loaded does not see an update made with the DSL until
refresh`). Mezclar DAO y DSL sobre las mismas filas en una transacción es la forma más común de leer datos viejos.

[↑ Volver al índice](#índice)

### 8. N+1, igual que en JPA

Recorrer referencias desde la capa DAO hace una consulta por elemento: `descriptionsNPlusOne` hace 1 SELECT para las
líneas y uno más por cada asiento (`posting.entry.description`). La cura es la carga ansiosa: `with(PostingEntity::entry)`
trae todos los asientos en una consulta más (`descriptionsEager`, 2 SELECT), y `load(AccountEntity::postings)` precarga
la colección de una entidad. El DSL no protege por sí solo: un JOIN bien escrito sí (prueba `walking references from
the DAO is N+1 and with() fixes it`). Para verlo, `SqlRecorder` implementa `SqlLogger` y se registra por transacción
con `addLogger`: guarda cada sentencia con sus parámetros (`expandArgs`), cuenta los SELECT y sirve para el ⚡ (el SQL
de cada operación guardado). → [Eager loading][dao-rel]

[↑ Volver al índice](#índice)

### 9. Decimales y la versión de la API

- `decimal("balance", 14, 2)` es exacto, pero un monto con más escala **no se rechaza**: en H2, 10.005 queda en 10.01
  sin aviso (prueba `a decimal with more scale than the column is rounded silently`). Cada motor decide cómo redondear;
  la regla del curso es normalizar la escala antes de escribir (`money()`).
- **Exposed cambió mucho su API.** La 1.0 movió todo a `org.jetbrains.exposed.v1.*` y separó `core` de `jdbc`; antes
  ya había cambiado `select { }` por `selectAll().where { }`. La mayoría de los ejemplos de internet son de la 0.x: la
  [guía de migración][migration] lista los cambios.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 04-data run -Plesson=exposed                   # H2 en memoria
./gradlew -p 04-data run -Plesson=exposed --args=postgres   # o mysql: con su docker compose arriba
./gradlew -p 04-data test --tests '*.exposed.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Tables.kt`: el esquema en Kotlin, al lado de `jdbc/postgres/PostgresDialect.kt` (el mismo esquema en SQL).
2. `ExposedLedgerRepository.kt` al lado de `jdbc/LedgerRepository.kt`: las mismas operaciones con el DSL.
3. `Databases.kt`: cómo se conecta a cada motor (`h2Database`, `exposed()`).
4. `Daos.kt` y `DaoLedger.kt`: las entidades, la caché, el N+1 y `SqlRecorder`.
5. `ExposedLedgerContract.kt` (con `ExposedLedgerTests.kt`, una subclase por motor) y `ExposedTest.kt` (las trampas).
6. `Main.kt`: todo junto en el motor elegido.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Tables.kt` | El esquema del ledger como objetos tipados, con CHECK, foreign keys y default | `Accounts`, `JournalEntries`, `Postings`, `FxRates`, `ledgerTables` | `ExposedLedgerContract` (todas) |
| `ExposedLedgerRepository.kt` | El ledger con el DSL: lotes, id generado, update relativo, JOIN, CASE, upsert, corrutinas | `recreateSchema`, `openAccounts`, `findAccount`, `accounts`, `totalBalance`, `transfer`, `movements`, `entriesMatching`, `unbalancedEntries`, `upsertRate`, `rate`, `totalBalanceSuspending` | `ExposedLedgerContract` (`batch insert and typed queries`, `transfer is one balanced entry with relative updates`, `a transfer without funds rolls back the whole transaction`, `a repeated idempotency key is an ExposedSQLException`, `upsert is translated to each engine`, `suspendTransaction gives the same answer from a coroutine`) |
| `Databases.kt` | Conexión a H2, PostgreSQL y MySQL | `h2Database`, `exposed` | `H2ExposedLedgerTest`, `PostgresExposedLedgerTest`, `MySqlExposedLedgerTest` |
| `Daos.kt` | Entidades con propiedades delegadas y relaciones | `AccountEntity`, `JournalEntryEntity`, `PostingEntity` | `ExposedTest` (`the DAO layer gives the same balances as the DSL`) |
| `DaoLedger.kt` | La capa DAO, su caché, el N+1 y el registro del SQL | `DaoLedger`, `transfer`, `descriptionsNPlusOne`, `descriptionsEager`, `postingCount`, `staleAfterDslUpdate`, `SqlRecorder` | `ExposedTest` (`an entity already loaded does not see …`, `walking references from the DAO is N+1 …`, `the recorder keeps the SQL with its parameters`) |
| `ExposedTest.kt` | Las trampas del temario en H2 | — | `a query used outside its transaction fails`, `a decimal with more scale than the column is rounded silently` |
| `Main.kt` | El recorrido en el motor elegido | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Exposed][home] (JetBrains): el punto de partida, con DSL y DAO lado a lado.
- [Working with tables][tables] y [Querying data][dsl-query]: columnas, restricciones, `selectAll().where`.
- [CRUD operations][crud] y [Joining tables][joins]: `batchInsert`, `upsert`, `insertAndGetId`, joins y alias.
- [Transactions][tx]: bloques, anidadas, aislamiento, reintentos y `suspendTransaction`.
- [Entity definition][dao-entity] y [Relationships][dao-rel]: la capa DAO, `referencedOn`, `referrersOn`, `with`,
  `load`.
- [Migration guide 1.0][migration]: qué cambió de la 0.x a la 1.x (paquetes `v1`, `core`/`jdbc`, transacciones).

**Lecturas**

- [El repositorio de Exposed][gh] (GitHub): ejemplos y las pruebas de la librería, la mejor referencia de uso real.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 27 pruebas (7 × 3 motores en el contrato más 6 de trampas en H2); 40 ejercicios más el ⚡ (6
  🎤; B8, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección; el ⚡ de `r2dbc` (cinco accesos detrás del mismo puerto) ya puede usar Exposed.

[home]: https://www.jetbrains.com/help/exposed/home.html
[tables]: https://www.jetbrains.com/help/exposed/working-with-tables.html
[dsl-query]: https://www.jetbrains.com/help/exposed/dsl-querying-data.html
[crud]: https://www.jetbrains.com/help/exposed/dsl-crud-operations.html
[joins]: https://www.jetbrains.com/help/exposed/dsl-joining-tables.html
[tx]: https://www.jetbrains.com/help/exposed/transactions.html
[dao-entity]: https://www.jetbrains.com/help/exposed/dao-entity-definition.html
[dao-rel]: https://www.jetbrains.com/help/exposed/dao-relationships.html
[migration]: https://www.jetbrains.com/help/exposed/migration-guide-1-0-0.html
[gh]: https://github.com/JetBrains/Exposed

[↑ Volver al índice](#índice)
