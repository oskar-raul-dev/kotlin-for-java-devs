# 04 · `androiddata` — Room, DataStore

<!-- toc -->
## Índice

- [04 · `androiddata` — Room, DataStore](#04--androiddata--room-datastore)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Room: un DAO generado sobre SQLite](#1-room-un-dao-generado-sobre-sqlite)
    - [2. Nunca en el hilo principal](#2-nunca-en-el-hilo-principal)
    - [3. `Flow` de Room: emite de más](#3-flow-de-room-emite-de-más)
    - [4. La base como fuente de verdad (*offline-first*)](#4-la-base-como-fuente-de-verdad-offline-first)
    - [5. Migraciones: cada versión exportada y probada](#5-migraciones-cada-versión-exportada-y-probada)
    - [6. DataStore: el reemplazo de `SharedPreferences`](#6-datastore-el-reemplazo-de-sharedpreferences)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-android` · **Módulo:** `:androiddata` · **Paquete:** `dev.raul.oskar.learning.kotlin.androiddata` · **Caso:** Banco (cuenta y movimientos guardados en el teléfono)
**Enlaces:** [temario](../../Temario.md#12--androiddata--room-datastore) · [ejercicios](../../../12-android/androiddata/src/main/kotlin/dev/raul/oskar/learning/kotlin/androiddata/Exercises.md) · [código](../../../12-android/androiddata/src/main/kotlin/dev/raul/oskar/learning/kotlin/androiddata/) · [esquemas](../../../12-android/androiddata/schemas/) · [pruebas](../../../12-android/androiddata/src/test/kotlin/dev/raul/oskar/learning/kotlin/androiddata/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A guardar datos locales en Android con Room (SQLite con un DAO generado) y DataStore (preferencias asíncronas), y a
hacer de la base local la fuente de verdad: la pantalla lee Room, la red solo la actualiza. Con una migración de
esquema probada contra la versión exportada.

[↑ Volver al índice](#índice)

## Teoría

### 1. Room: un DAO generado sobre SQLite

En Android, SQLite viene con el sistema; Java lo usaba con `SQLiteOpenHelper` y cursores a mano. Room es una capa encima:
entidades (`@Entity`: `AccountEntity`, `MovementEntity`), un DAO (`@Dao` con `@Query`, `@Upsert`) y la base
(`@Database`). El procesador genera la implementación **con KSP** (`06 · ksp`): kapt también funciona, pero genera stubs
Java de todo el módulo y alarga mucho el build. El SQL de cada `@Query` se valida al compilar contra las entidades: una
columna mal escrita no compila. A diferencia de SQLDelight (`04 · sqldelight`), aquí se parte de Kotlin y el SQL va en
anotaciones. → [Room][room], [Migrar a KSP][ksp]

[↑ Volver al índice](#índice)

### 2. Nunca en el hilo principal

Room lanza `IllegalStateException` ("Cannot access database on the main thread") si una consulta bloqueante corre en el
hilo principal (prueba `a blocking query on the main thread throws`: las pruebas de Robolectric corren en él). Los
métodos del DAO son `suspend` (Room cambia de hilo solo) o devuelven `Flow`. Los montos van en centavos (`Long`): SQLite
no tiene decimal exacto.

[↑ Volver al índice](#índice)

### 3. `Flow` de Room: emite de más

Un `Flow` de Room vuelve a consultar cada vez que cambia **la tabla**, no las filas que importan: guardar un movimiento de
otra cuenta hace emitir otra vez la lista de la primera, con los mismos datos (prueba `a Room Flow emits on any change
…`). `MovementsCache.movements` agrega `distinctUntilChanged()` para que la pantalla no se recomponga por nada.

[↑ Volver al índice](#índice)

### 4. La base como fuente de verdad (*offline-first*)

`MovementsCache` es el camino de lectura de una app *offline-first*: la pantalla observa Room (`account`, `movements`),
nunca la red; `refresh` trae del servidor, escribe en Room, y Room avisa a quien observa. Sin red, `refresh` devuelve
`false` y la pantalla sigue con lo último guardado (prueba `offline the cache keeps showing the last saved data`). El
camino de escritura sin red (transferencias en cola que se envían una sola vez al volver la red, con su regla de
conflicto) es el ⚡ de la lección, y el `SyncWorker` de `background` lo dispara. → [Offline-first][offline]

[↑ Volver al índice](#índice)

### 5. Migraciones: cada versión exportada y probada

Cada cambio de esquema sube `version` en `@Database`. Room exporta cada versión a JSON (`schemas/…/1.json`, `2.json`;
el plugin `androidx.room` lo configura con `schemaDirectory`) y esos archivos van al repo. La migración (`MIGRATION_1_2`:
`ALTER TABLE movement ADD COLUMN bookedOn TEXT`) lleva los datos de una a otra. `MigrationTestHelper` crea una base de la
versión 1 desde su JSON, le pone datos, corre la migración y **valida** el esquema resultante contra el JSON de la 2
(prueba `migration 1 to 2 keeps the rows …`). Sin migración, abrir una base vieja falla (prueba `opening a version 1
database without a migration fails`); con `fallbackToDestructiveMigration`, borra todo. Para que las pruebas de la JVM
lean los JSON, el módulo los agrega como *assets* del *source set* de prueba. Es el mismo ciclo que las fotos `.db` de
SQLDelight. → [Migrar versiones de Room][room-migrations]

[↑ Volver al índice](#índice)

### 6. DataStore: el reemplazo de `SharedPreferences`

`SharedPreferences` leía el archivo de forma síncrona (a veces en el hilo principal), `apply()` escondía errores y no
había transacciones. DataStore es asíncrono: se lee como `Flow` (`Settings.selectedAccount`) y se escribe con
`edit { }`, una transacción. Hay dos sabores: Preferences (clave-valor, el de la lección) y con tipo (un objeto con su
`Serializer`). La trampa: **una instancia por archivo**. Dos `DataStore` activos sobre el mismo archivo lanzan
`IllegalStateException` ("There are multiple DataStores active for the same file", prueba `two DataStores on the same file
throw`); en una app se crea uno solo, con el delegado `preferencesDataStore` o como singleton inyectado. DataStore no
necesita Android: sus pruebas son JVM pura. → [DataStore][datastore]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 12-android :androiddata:testDebugUnitTest
```

Es un módulo de librería (sin app): lo usan las lecciones que vienen y el ⚡.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Entities.kt`, `Daos.kt` y `LedgerDatabase.kt`: el esquema, las consultas y la migración.
2. `schemas/`: las dos versiones exportadas.
3. `MovementsCache.kt`: la base como fuente de verdad.
4. `Settings.kt`: DataStore.
5. `RoomTest.kt` y `DataStoreTest.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Entities.kt` | Entidades con clave compuesta y la columna de la versión 2 | `AccountEntity`, `MovementEntity` | `RoomTest` |
| `Daos.kt` | `suspend`, `Flow`, `@Upsert` y una consulta bloqueante a propósito | `LedgerDao`, `countBlocking` | `RoomTest` (`a blocking query on the main thread throws`, `a Room Flow emits on any change …`) |
| `LedgerDatabase.kt` | La base, su versión y la migración | `LedgerDatabase`, `inMemory`, `onDisk`, `MIGRATION_1_2` | `RoomTest` (`migration 1 to 2 …`, `opening a version 1 database without a migration fails`) |
| `MovementsCache.kt` | Lectura *offline-first*: Room como fuente de verdad | `MovementsCache`, `account`, `movements`, `movementsRaw`, `refresh` | `RoomTest` (`the screen reads Room …`, `offline the cache keeps showing …`) |
| `Settings.kt` | DataStore de preferencias | `Settings`, `selectedAccount`, `selectAccount`, `create` | `DataStoreTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Room][room] y [migrar versiones de Room][room-migrations].
- [DataStore][datastore].
- [Offline-first][offline] (guía de arquitectura de la capa de datos).
- [Migrar a KSP][ksp].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (6 de Room en Robolectric y 2 de DataStore en la JVM); 40 ejercicios más el ⚡ (6 🎤;
  B7, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[room]: https://developer.android.com/training/data-storage/room
[room-migrations]: https://developer.android.com/training/data-storage/room/migrating-db-versions
[datastore]: https://developer.android.com/topic/libraries/architecture/datastore
[offline]: https://developer.android.com/topic/architecture/data-layer/offline-first
[ksp]: https://developer.android.com/build/migrate-to-ksp

[↑ Volver al índice](#índice)
