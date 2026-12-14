# 06 · `sqldelight` — SQLDelight

<!-- toc -->
## Índice

- [06 · `sqldelight` — SQLDelight](#06--sqldelight--sqldelight)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. SQL primero](#1-sql-primero)
    - [2. Los tipos los decide el SQL](#2-los-tipos-los-decide-el-sql)
    - [3. Dialecto y driver](#3-dialecto-y-driver)
    - [4. Migraciones verificadas al compilar](#4-migraciones-verificadas-al-compilar)
    - [5. Transacciones](#5-transacciones)
    - [6. `INSERT OR IGNORE` no es solo "si existe"](#6-insert-or-ignore-no-es-solo-si-existe)
    - [7. Consultas reactivas](#7-consultas-reactivas)
    - [8. SQLDelight frente a Room](#8-sqldelight-frente-a-room)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-data` · **Paquete:** `dev.raul.oskar.learning.kotlin.sqldelight` · **Caso:** Ambos (saldos del Banco y lista de seguimiento del Mercado)
**Enlaces:** [temario](../../Temario.md#04--sqldelight--sqldelight) · [ejercicios](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/sqldelight/Exercises.md) · [código](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/sqldelight/) · [SQL](../../../04-data/src/main/sqldelight/) · [pruebas](../../../04-data/src/test/kotlin/dev/raul/oskar/learning/kotlin/sqldelight/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir el SQL a mano en archivos `.sq` y obtener una API Kotlin tipada generada al compilar, con migraciones
`.sqm` verificadas por el build. Es el acceso a datos más usado en Kotlin Multiplatform: esta lección arma la capa local
de la app (saldos y movimientos del Banco, lista de seguimiento del Mercado) que usará `11-multiplatform`, probada en la
JVM con SQLite.

[↑ Volver al índice](#índice)

## Teoría

### 1. SQL primero

Exposed y jOOQ escriben SQL desde Kotlin. SQLDelight hace lo contrario: **el SQL es la fuente** y el Kotlin se
genera. Cada `.sq` tiene sus `CREATE TABLE` y consultas con nombre (`selectById:`, `upsert:`); el plugin de Gradle
(`app.cash.sqldelight`) las valida contra el dialecto configurado y genera:

- una `data class` por tabla (`Account`, `Movement`, `Watchlist`) y por proyección distinta (`TotalByCurrency`);
- un objeto de consultas por archivo (`AccountQueries.selectById(id)`), con parámetros con nombre (`:balanceCents`);
- la base (`LocalDb`) con su `Schema` (crear y migrar).

Un error de SQL (columna inexistente, tipos que no comparan, función que el dialecto no tiene) **rompe el build**; el
mensaje sale del plugin, no del compilador de Kotlin (ejercicio 05). → [SQLDelight][home], [JVM con SQLite][jvm]

[↑ Volver al índice](#índice)

### 2. Los tipos los decide el SQL

La nulabilidad y los tipos generados salen del SQL, no de anotaciones: `balance_cents INTEGER NOT NULL` es `Long`;
`SUM(balance_cents)` es `Long?` porque puede ser `NULL` (`TotalByCurrency.total_cents`, prueba `generated queries are
typed and nullable where SQL says so`). Para tipos propios, `alert_price TEXT AS BigDecimal` pide un `ColumnAdapter`
(`bigDecimalAdapter`) que se pasa al construir `LocalDb`; sin él, no compila (prueba `a column adapter maps TEXT to
BigDecimal`). SQLite no tiene decimal exacto: los montos van en **centavos** (`INTEGER`), con `toCents`/`fromCents`
en el borde (prueba `cents keep money exact`). → [Tipos][types]

[↑ Volver al índice](#índice)

### 3. Dialecto y driver

El dialecto se fija en el build (`sqlite-3-38-dialect`): escribir SQL de PostgreSQL con el dialecto de SQLite no
compila. El driver se elige al correr y es lo único que depende de la plataforma:

| Plataforma | Driver |
|---|---|
| JVM (esta lección) | `JdbcSqliteDriver` (`inMemoryDriver`, `fileDriver`) |
| Android | `AndroidSqliteDriver` |
| iOS / nativo | `NativeSqliteDriver` |
| Web | `WebWorkerDriver` |

`LocalLedger` y `LocalWatchlist` solo reciben un `LocalDb`: la misma capa sirve en las cuatro. Un detalle de SQLite que
se repite de `jdbc`: las foreign keys vienen apagadas y hay que encenderlas en cada conexión (`foreign_keys=true` en
`inMemoryDriver`; prueba `foreign keys are on - a movement needs its account`). → [SQLite: foreign keys][fk]

[↑ Volver al índice](#índice)

### 4. Migraciones verificadas al compilar

Las migraciones son responsabilidad propia: una base vieja en el teléfono de alguien no tiene la columna nueva hasta que
corre su migración. SQLDelight lo ordena así:

1. Los `.sq` describen el esquema **actual** (versión 2 en la lección).
2. Cada `N.sqm` migra de la versión N a la N+1 (`migrations/1.sqm`: agrega `alert_price` y el índice nuevo). Es SQL de
   SQLite tal cual: no admite `AS BigDecimal`.
3. `databases/1.db` es una foto del esquema de la versión 1, generada con `generateMainLocalDbSchema` **antes** de
   cambiar los `.sq`.
4. Con `verifyMigrations`, la tarea `verifyMainLocalDbMigration` aplica los `.sqm` sobre cada foto y compara con el
   esquema actual. Al escribir la lección atrapó un olvido real: el índice `movement_by_account` estaba en el `.sq` y no
   en la migración ("`/tables[movement]/indexes[movement.movement_by_account] - ADDED`").

Al correr, el driver con `schema` lee `PRAGMA user_version` y migra lo que falta (prueba `a version 1 database is
migrated to version 2 with its data intact`). La alternativa `deriveSchemaFromMigrations` invierte el orden: el esquema
sale solo de los `.sqm`. → [Migraciones][migrations]

[↑ Volver al índice](#índice)

### 5. Transacciones

`db.transaction { }` confirma si el bloque termina y revierte si lanza; las anidadas se unen a la de afuera (prueba
`a failing statement rolls back the enclosing transaction`). `transactionWithResult` devuelve un valor, `rollback()`
aborta sin excepción, y `afterCommit { }`/`afterRollback { }` registran acciones para después (avisar solo si se
confirmó, ejercicio 15).

[↑ Volver al índice](#índice)

### 6. `INSERT OR IGNORE` no es solo "si existe"

`Movement.insert` usa `INSERT OR IGNORE` para que repetir una sincronización no duplique filas (prueba `saving the same
sync twice does not duplicate and pages go by key`). Pero en SQLite la cláusula de conflicto cubre `UNIQUE`, `NOT NULL`,
`CHECK` y `PRIMARY KEY`: una fila con monto cero **desaparece sin error** (prueba `INSERT OR IGNORE also swallows CHECK
violations`). Una foreign key rota sí lanza. Si la idempotencia es el objetivo, `ON CONFLICT (entry_id, account_id) DO
NOTHING` es más preciso: solo ignora el conflicto de esa clave. → [SQLite: ON CONFLICT][conflict]

[↑ Volver al índice](#índice)

### 7. Consultas reactivas

`asFlow()` (de `coroutines-extensions`) convierte una consulta en un `Flow` que vuelve a correr cada vez que cambia la
tabla; `mapToList`, `mapToOne` y `mapToOneOrNull` la ejecutan en el dispatcher que se les pasa. La trampa del temario:
el aviso es **por tabla**, no por fila, así que guardar otra cuenta vuelve a consultar la lista entera (prueba `a
reactive query re-runs when any row of the table changes`). En una UI se combina con `distinctUntilChanged()`
(ejercicio 17). → [Corrutinas][coroutines]

[↑ Volver al índice](#índice)

### 8. SQLDelight frente a Room

| | SQLDelight | Room |
|---|---|---|
| Fuente | SQL (`.sq`) | Anotaciones sobre Kotlin (`@Entity`, `@Dao`, `@Query`) |
| Generación | Plugin de Gradle | KSP (`06 · ksp`) |
| Plataformas | JVM, Android, iOS, web | Android, y KMP en versiones recientes |
| Migraciones | `.sqm` verificadas contra fotos `.db` | `Migration` en código o automáticas, con esquemas exportados |

Los dos validan el SQL al compilar. En `12-android` aparece Room (`androiddata`); en `11-multiplatform`, esta capa. →
[Room en KMP][room]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 04-data run -Plesson=sqldelight
./gradlew -p 04-data generateMainLocalDbInterface        # solo regenerar (build/generated/sqldelight)
./gradlew -p 04-data verifyMainLocalDbMigration          # comprobar las migraciones (también corre en check)
./gradlew -p 04-data test --tests '*.sqldelight.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. Los `.sq` de `src/main/sqldelight/dev/raul/oskar/learning/kotlin/sqldelight/db/` y el bloque `sqldelight { }` del
   build; después mira lo generado en `build/generated/sqldelight`.
2. `migrations/1.sqm` y `databases/1.db`: la migración y la foto de la versión 1.
3. `Local.kt`: drivers, el adaptador, centavos, `LocalLedger` y `LocalWatchlist`.
4. `SqlDelightTest.kt`: una prueba por trampa del temario.
5. `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Account.sq`, `Movement.sq`, `Watchlist.sq` | El esquema actual y las consultas con nombre | `upsert`, `selectAll`, `selectById`, `totalByCurrency`, `insert`, `byAccount`, `byAccountAfter`, `netCents`, `add`, `setAlert` | `SqlDelightTest` (todas) |
| `migrations/1.sqm`, `databases/1.db` | La migración de la 1 a la 2 y la foto de la versión 1 | — | `verifyMainLocalDbMigration`, `SqlDelightTest` (`a version 1 database is migrated …`) |
| `Local.kt` | Drivers, adaptador de columna, centavos y la capa local | `bigDecimalAdapter`, `inMemoryDriver`, `fileDriver`, `localDb`, `toCents`, `fromCents`, `LocalLedger`, `LocalWatchlist`, `accountsFlow` | `SqlDelightTest` (`generated queries are typed …`, `upsert replaces the cached balance`, `saving the same sync twice …`, `INSERT OR IGNORE also swallows CHECK violations`, `a failing statement rolls back …`, `foreign keys are on …`, `a column adapter maps TEXT to BigDecimal`, `a reactive query re-runs …`, `cents keep money exact`) |
| `Main.kt` | El recorrido en SQLite en memoria | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [SQLDelight][home] y [JVM con SQLite][jvm]: instalación, `.sq`, drivers.
- [Migraciones][migrations]: `.sqm`, fotos `.db`, `verifyMigrations`, `deriveSchemaFromMigrations`.
- [Tipos][types]: `AS`, `ColumnAdapter`, enums.
- [Corrutinas][coroutines]: `asFlow`, `mapToList`.
- SQLite: [ON CONFLICT][conflict] y [foreign keys][fk].
- [Room en Kotlin Multiplatform][room] (Android Developers): la alternativa con anotaciones.

**Lecturas**

- [El repositorio de SQLDelight][gh] (GitHub): ejemplos por plataforma y el *changelog*.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (SQLite en memoria y en archivo, sin Docker); 40 ejercicios más el ⚡ (6 🎤; B8, tanda
  1); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección. `11 · shared` (B7) copió estos `.sq` a `commonMain`: compilan sin cambios salvo
  `Watchlist.sq` (`AS java.math.BigDecimal` pasa a `AS Cents`).

[home]: https://sqldelight.github.io/sqldelight/latest/
[jvm]: https://sqldelight.github.io/sqldelight/latest/jvm_sqlite/
[migrations]: https://sqldelight.github.io/sqldelight/latest/jvm_sqlite/migrations/
[types]: https://sqldelight.github.io/sqldelight/latest/jvm_sqlite/types/
[coroutines]: https://sqldelight.github.io/sqldelight/latest/jvm_sqlite/coroutines/
[conflict]: https://www.sqlite.org/lang_conflict.html
[fk]: https://www.sqlite.org/foreignkeys.html
[room]: https://developer.android.com/kotlin/multiplatform/room
[gh]: https://github.com/sqldelight/sqldelight

[↑ Volver al índice](#índice)
