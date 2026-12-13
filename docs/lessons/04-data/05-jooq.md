# 05 · `jooq` — jOOQ desde Kotlin

<!-- toc -->
## Índice

- [05 · `jooq` — jOOQ desde Kotlin](#05--jooq--jooq-desde-kotlin)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. jOOQ: el SQL es el centro](#1-jooq-el-sql-es-el-centro)
    - [2. Generar código desde el esquema](#2-generar-código-desde-el-esquema)
    - [3. Los tipos generados y los nulos](#3-los-tipos-generados-y-los-nulos)
    - [4. Un dialecto, el mismo DSL](#4-un-dialecto-el-mismo-dsl)
    - [5. El DDL de cada motor: la trampa de `DDLDatabase`](#5-el-ddl-de-cada-motor-la-trampa-de-ddldatabase)
    - [6. Leer resultados: `fetchOne`, `fetchAny`, `fetchSingle`](#6-leer-resultados-fetchone-fetchany-fetchsingle)
    - [7. Transacciones](#7-transacciones)
    - [8. Funciones de ventana: el fuerte de jOOQ](#8-funciones-de-ventana-el-fuerte-de-jooq)
    - [9. Exposed frente a jOOQ](#9-exposed-frente-a-jooq)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-data` · **Paquete:** `dev.raul.oskar.learning.kotlin.jooq` · **Caso:** Ambos (ledger del Banco y ticks del Mercado)
**Enlaces:** [temario](../../Temario.md#04--jooq--jooq-desde-kotlin) · [ejercicios](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/jooq/Exercises.md) · [código](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/jooq/) · [pruebas](../../../04-data/src/test/kotlin/dev/raul/oskar/learning/kotlin/jooq/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir SQL complejo (ventanas, agregados, upserts) con el DSL tipado de jOOQ desde Kotlin, con el código generado
desde el esquema en el build. Sobre el ledger del Banco (para compararlo con Exposed) y sobre los ticks del Mercado
(VWAP diario y media móvil calculados en la base y comparados uno a uno con el cálculo en memoria), en H2, PostgreSQL y
MySQL.

[↑ Volver al índice](#índice)

## Teoría

### 1. jOOQ: el SQL es el centro

jOOQ (*jOOQ Object Oriented Querying*) es una librería **Java** que modela SQL como un DSL: `ctx.select(ACCOUNT.ID)
.from(ACCOUNT).where(ACCOUNT.BALANCE.gt(x))`. No es un ORM: no hay entidades administradas ni *dirty checking*; lo que
escribes es la consulta que corre. Desde Kotlin se usa igual que desde Java, con lambdas finales, sin `;` y con
desestructuración de registros (`fetch { (id, description) -> … }`, gracias a `component1()`… que trae
`jooq-kotlin`). Donde brilla: SQL que JPA no expresa bien (funciones de ventana, CTE, `MERGE`, `MULTISET`), esquemas
que no diseñaste y reportes. → [Manual de jOOQ][manual], [jOOQ y Kotlin][kotlin]

[↑ Volver al índice](#índice)

### 2. Generar código desde el esquema

Las clases `ACCOUNT`, `POSTING`, `TICK` (con sus `TableField` tipados), los registros (`AccountRecord`) y los POJO salen
de la **generación de código**. El build de `04-data` la corre con el plugin oficial (`org.jooq.jooq-codegen-gradle`,
tarea `jooqCodegen`, enganchada a `compileKotlin`) y lee el esquema con `DDLDatabase`: interpreta
`src/main/resources/jooq/schema.sql` en un H2 interno, así que **el build no necesita una base arriba ni Docker**. La
alternativa común es generar contra una base real (ejercicio 39): el esquema es el de verdad, pero compilar exige la
base. El generador es `KotlinGenerator`, con `isKotlinNotNullRecordAttributes` y compañía: los atributos de registros y
POJO son no nulos donde la columna es `NOT NULL`. → [Generación con DDLDatabase][ddl], [Plugin de Gradle][gradle],
[KotlinGenerator][kotlingen]

[↑ Volver al índice](#índice)

### 3. Los tipos generados y los nulos

Aun con el generador de Kotlin, los `TableField` son nullables: `ACCOUNT.BALANCE` es `TableField<AccountRecord,
BigDecimal?>`. Tiene sentido (una columna NOT NULL puede llegar nula en un `LEFT JOIN`), pero cambia cómo se mapea:
`Records.mapping(::AccountRow)` no compila porque el constructor espera `String` y el registro trae `String?`. Por eso
`JooqLedgerRepository` mapea con una lambda (`toAccount`) y `!!` donde la consulta garantiza el valor. Con el generador
de Java la situación es peor: los tipos llegan como *platform types* (`BigDecimal!`) y un `null` entra a Kotlin sin
aviso (ejercicio 20). → [KotlinGenerator][kotlingen]

[↑ Volver al índice](#índice)

### 4. Un dialecto, el mismo DSL

`DSL.using(connection, SQLDialect.POSTGRES)` dice para qué motor escribir. La misma consulta sale distinta: comillas
dobles en PostgreSQL y H2, invertidas en MySQL (prueba `identifiers are quoted per dialect`), y el mismo upsert
(`insertInto(…).onConflict(…).doUpdate()`) sale como `ON CONFLICT` en PostgreSQL, `ON DUPLICATE KEY UPDATE` en MySQL y
`MERGE INTO` en H2 (prueba `the same upsert renders differently in each dialect`). jOOQ emula lo que un motor no tiene
cuando puede; cuando no, falla. Y lo que uno escribe crudo (`field("date_trunc(…)")`) sigue siendo de ese motor
(ejercicio 24). La edición gratuita cubre las bases de código abierto (PostgreSQL, MySQL, H2, SQLite…); Oracle o SQL
Server piden licencia.

[↑ Volver al índice](#índice)

### 5. El DDL de cada motor: la trampa de `DDLDatabase`

La lección crea el esquema de cada motor desde el mismo `schema.sql`. La primera idea fue exportarlo del modelo
generado (`ctx.ddl(DefaultSchema.DEFAULT_SCHEMA)`), pero falla en MySQL: `DDLDatabase` guarda los CHECK como texto tal
como los dejó su H2 interno, con comillas dobles (`check (("balance" >= CAST(0 AS NUMERIC(1))))`) y nombres de
restricción inventados (`CONSTRAINT_B9`). En MySQL las comillas dobles son una **cadena**, no una columna (prueba
`ddl from the generated model copies H2 quoting into checks`). La solución de `recreateSchema` es **traducir** el SQL
original con el parser de jOOQ (`parser().parse(schemaSql)`): el CHECK se reescribe como condición real, la identidad
sale como `AUTO_INCREMENT` en MySQL, y los nombres se renderizan citados en minúsculas para que H2 no los guarde en
MAYÚSCULAS. El parser sirve también para traducir SQL de un dialecto a otro (ejercicio 31). → [Parser][parser]

[↑ Volver al índice](#índice)

### 6. Leer resultados: `fetchOne`, `fetchAny`, `fetchSingle`

| Método | 0 filas | 1 fila | 2 o más |
|---|---|---|---|
| `fetchOne()` | `null` | la fila | `TooManyRowsException` |
| `fetchAny()` | `null` | la fila | la primera |
| `fetchSingle()` | `NoDataFoundException` | la fila | `TooManyRowsException` |

Se elige según lo que **garantiza la consulta**: `findAccount` busca por clave primaria (`fetchOne`); `totalBalance`
siempre devuelve una fila (`fetchSingle`) (prueba `fetchOne throws with two rows and fetchAny does not`).

[↑ Volver al índice](#índice)

### 7. Transacciones

`ctx.transactionResult { tx -> … }` hace commit si el bloque termina y rollback si lanza; dentro se usa
`tx.dsl()`, el contexto atado a la transacción, no el de afuera. Una transacción anidada usa un *savepoint* (ejercicio
17). Los errores llegan como `DataAccessException` (y subclases como `DataIntegrityViolationException`), no como
`SQLException`: jOOQ traduce. `returningResult(JOURNAL_ENTRY.ID)` pide el id generado, que jOOQ obtiene con `RETURNING`
en PostgreSQL o `getGeneratedKeys` en MySQL. → [Transacciones][tx]

[↑ Volver al índice](#índice)

### 8. Funciones de ventana: el fuerte de jOOQ

Una función de ventana calcula sobre un grupo de filas **sin colapsarlas**, a diferencia de `GROUP BY`. La media móvil
de `MarketAnalytics.movingAverage` es `avg(price) over (order by ts rows between 4 preceding and current row)`:
el promedio del tick y los cuatro anteriores. El marco importa: `ROWS` cuenta filas; `RANGE` cuenta valores de `ts`, y
con dos ticks en el mismo instante da otra respuesta (ejercicio 12). `dailyVwap` agrupa por `cast(ts as DATE)` y
divide `sum(price × qty)` entre `sum(qty)`. Para comparar con Kotlin se redondea **en la base** (`round(…, 4)`): sin
eso, cada motor devuelve la división con otra escala (MySQL agrega 4 decimales, PostgreSQL muchos más). Las pruebas
`daily VWAP in SQL equals the in-memory calculation` y `moving average with a ROWS window equals …` comparan uno a uno
con `InMemoryMarket` en los tres motores. → [Funciones de ventana][windows], [Modern SQL][modern-sql]

[↑ Volver al índice](#índice)

### 9. Exposed frente a jOOQ

| | Exposed | jOOQ |
|---|---|---|
| Quién manda | El código: el esquema se declara en Kotlin | La base: el código se genera del esquema |
| Lenguaje | Kotlin, idiomático (infijas, receptores) | Java, cómodo desde Kotlin |
| SQL cubierto | El común (joins, agregados, upsert) | Casi todo (ventanas, CTE, `MULTISET`, parser) |
| Objetos | DSL + capa DAO con entidades | Registros (`UpdatableRecord`) y POJO, sin entidades administradas |
| Build | Nada especial | Generación de código (y su fuente: DDL o base) |

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 04-data run -Plesson=jooq                   # H2 en memoria
./gradlew -p 04-data run -Plesson=jooq --args=postgres   # o mysql: con su docker compose arriba
./gradlew -p 04-data jooqCodegen                         # solo regenerar (build/generated-sources/jooq)
./gradlew -p 04-data test --tests '*.jooq.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `src/main/resources/jooq/schema.sql` y el bloque `jooq { }` de `04-data/build.gradle.kts`; después mira lo generado en
   `build/generated-sources/jooq` (`tables/Account.kt`, `tables/records/AccountRecord.kt`).
2. `Jooq.kt`: `JooqDb`, `recreateSchema` (el parser) y `ddlFromGeneratedModel` (la trampa).
3. `JooqLedgerRepository.kt` al lado de `exposed/ExposedLedgerRepository.kt`.
4. `Market.kt`: los ticks, el VWAP y la media móvil, y la referencia en memoria.
5. `JooqContract.kt` (con `JooqTests.kt`) y `JooqTest.kt` (el SQL de cada dialecto, sin base).
6. `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `schema.sql` | El esquema del que sale el código y el DDL de cada motor | — | `JooqDdlTest` |
| `Jooq.kt` | Conexión por dialecto, DDL traducido con el parser y el que sale del modelo | `JooqDb`, `use`, `h2`, `postgres`, `mysql`, `schemaSql`, `recreateSchema`, `ddlFromGeneratedModel` | `JooqDdlTest` (`ddl from the generated model copies H2 quoting into checks`), `JooqContract` |
| `JooqLedgerRepository.kt` | El ledger con jOOQ: INSERT de varias filas, `transactionResult`, `returningResult`, `onKey()`, `CASE`, upsert emulado | `openAccounts`, `findAccount`, `accounts`, `totalBalance`, `transfer`, `movements`, `entriesMatching`, `unbalancedEntries`, `upsertRate`, `rate`, `findAccountSql` | `JooqContract` (`multi-row insert and typed queries`, `transfer in transactionResult is one balanced entry`, `a failing transfer rolls back and the error is a DataAccessException`, `fetchOne throws with two rows and fetchAny does not`, `upsert written once works in every dialect`) |
| `Market.kt` | Ticks con semilla, VWAP diario y media móvil con ventana `ROWS`, y la referencia en memoria | `TickRow`, `DailyVwap`, `MovingAverage`, `tickSeries`, `MarketAnalytics`, `InMemoryMarket` | `JooqContract` (`daily VWAP in SQL equals the in-memory calculation`, `moving average with a ROWS window equals the in-memory calculation`), `JooqTest` (`the tick series is deterministic`) |
| `JooqTest.kt` | El SQL de cada dialecto, sin conexión | — | `the same upsert renders differently in each dialect`, `identifiers are quoted per dialect` |
| `Main.kt` | El recorrido en el motor elegido | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Manual de jOOQ][manual]: la referencia completa (versión en curso).
- [jOOQ y Kotlin][kotlin]: extensiones de `jooq-kotlin`, desestructuración y lambdas.
- [Generación con DDLDatabase][ddl], [plugin de Gradle][gradle] y [KotlinGenerator][kotlingen]: lo que usa el build.
- [Parser de SQL][parser]: traducir SQL entre dialectos.
- [Funciones de ventana][windows], [MULTISET][multiset] y [transacciones][tx].

**Lecturas**

- [Modern SQL][modern-sql] (Markus Winand): qué soporta cada motor de lo que jOOQ escribe (ventanas, `MERGE`, CTE).
- [No offset][no-offset] (Use the Index, Luke!): por qué paginar por clave (`seek`, ejercicio 25).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 25 pruebas (7 × 3 motores en el contrato, 3 sin base y 1 del DDL); 40 ejercicios más el ⚡ (6 🎤;
  B8, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[manual]: https://www.jooq.org/doc/latest/manual/
[kotlin]: https://www.jooq.org/doc/latest/manual/sql-building/kotlin-sql-building/
[ddl]: https://www.jooq.org/doc/latest/manual/code-generation/codegen-ddl/
[gradle]: https://www.jooq.org/doc/latest/manual/code-generation/codegen-gradle/
[kotlingen]: https://www.jooq.org/doc/latest/manual/code-generation/kotlingenerator/
[parser]: https://www.jooq.org/doc/latest/manual/sql-building/sql-parser/
[windows]: https://www.jooq.org/doc/latest/manual/sql-building/column-expressions/window-functions/
[multiset]: https://www.jooq.org/doc/latest/manual/sql-building/column-expressions/multiset-value-constructor/
[tx]: https://www.jooq.org/doc/latest/manual/sql-execution/transaction-management/
[modern-sql]: https://modern-sql.com/
[no-offset]: https://use-the-index-luke.com/no-offset

[↑ Volver al índice](#índice)
