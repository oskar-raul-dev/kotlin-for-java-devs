# Ejercicios: Room y DataStore

<!-- toc -->
## Índice

- [Ejercicios: Room y DataStore](#ejercicios-room-y-datastore)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `androiddata` · **Dónde se resuelven:** `androiddata/src/main/kotlin/.../androiddata/practice/ExNN<Nombre>.kt`
> y su prueba en `androiddata/src/test/kotlin/.../androiddata/practice/ExNN<Nombre>Test.kt` ·
> **Correr:** `./gradlew -p 12-android :androiddata:testDebugUnitTest --tests '*.androiddata.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`LedgerDatabase`, `LedgerDao`, `AccountEntity`, `MovementEntity`, `MIGRATION_1_2`,
> `MovementsCache`, `Settings`) y de `:cases` (`FakeBankApi`, `Money`, `TransferRequest`). Las pruebas de Room van en
> `src/test` con Robolectric (`LedgerDatabase.inMemory`); las de DataStore pueden ser JVM pura. Un cambio de esquema
> sube `version`, exporta el JSON nuevo en `schemas/` y trae su `Migration` probada con `MigrationTestHelper`. El ⚡ es
> el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Room frente a SQLDelight.** Una respuesta con código.
- Firma: la consulta "movimientos de una cuenta" en `LedgerDao` y la misma en un `.sq` de `04 · sqldelight` (en un
  comentario)
- Casos: la de Room pasa una prueba. Responde en un comentario: Room parte de anotaciones sobre Kotlin y genera con KSP
  (Android y KMP reciente); SQLDelight parte del SQL (JVM, Android, iOS, web). Los dos validan el SQL al compilar.

**02 🟢 Una consulta nueva.** Movimientos de un tipo.
- Firma: `@Query` `debits(accountId): Flow<List<MovementEntity>>` con `direction = 'D'`
- Casos: dos débitos y un crédito → dos.

**03 🟢 `@Insert` con conflicto.** `IGNORE` frente a `REPLACE`.
- Firma: dos métodos `insertIgnore` e `insertReplace` para `MovementEntity`
- Casos: repetir una fila con otra descripción: uno la conserva, el otro la cambia. Compara con `@Upsert`.

**04 🟢 `suspend` en el DAO.** Fuera del hilo principal.
- Firma: `suspend fun countSuspending(): Int` y su llamada desde `runBlocking` en la prueba
- Casos: funciona (Room cambia de hilo solo); `countBlocking()` en el hilo principal lanza.

**05 🟢 Una proyección.** Solo lo que hace falta.
- Firma: `data class Balance(val id: String, val balanceCents: Long)` y `@Query("SELECT id, balanceCents FROM account")`
- Casos: Room arma el objeto por nombre de columna; un nombre que no existe no compila (anota el error de KSP).

**06 🟢 🎤 ¿Qué es una app *offline-first*?** Mostrarlo.
- Firma: una prueba con `MovementsCache`: refrescar con red, cortar la red, volver a leer
- Casos: la pantalla sigue con los datos. Responde en un comentario: la base local es la fuente de verdad; la red solo la
  actualiza; la UI nunca espera a la red para mostrar algo.

**07 🟢 Una preferencia nueva.** El tema oscuro.
- Firma: `Settings.darkMode: Flow<Boolean>` con valor por defecto `false` y `setDarkMode`
- Casos: sin escribir, `false`; tras escribir, `true`; otro `Settings` sobre otro archivo no lo ve.

**08 🟢 Borrar con resultado.** Cuántas filas.
- Firma: `@Query("DELETE FROM movement WHERE accountId = :id") suspend fun clear(id: String): Int`
- Casos: devuelve la cantidad borrada; la otra cuenta no se toca.

**09 🟢 `TypeConverter`.** Fechas.
- Firma: un `@TypeConverter` de `LocalDate` a `String` y `MovementEntity.bookedOn` como `LocalDate?`
- Casos: guardar y leer una fecha; la columna sigue siendo texto ISO (no cambia el esquema).

**10 🟢 Centavos.** Dinero exacto.
- Firma: pruebas de la conversión de `MovementsCache` (`Money` ↔ centavos)
- Casos: `10.50` ↔ `1050`; un tercer decimal lanza; comenta por qué no `REAL`.

**11 🟢 Índice.** Para la consulta de todos los días.
- Firma: `@Entity(indices = [Index("accountId")])` en una versión nueva del esquema con su migración
- Casos: `EXPLAIN QUERY PLAN` (con `db.query`) usa el índice.

**12 🟢 `Flow` de una fila.** La cuenta.
- Firma: una prueba de `dao.account(id)` con Turbine
- Casos: `null`, luego la cuenta al guardarla, luego el saldo nuevo al cambiarlo.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo pruebas una migración de Room?** La 2 → 3.
- Firma: agrega `owner` a `movement` (versión 3) con `MIGRATION_2_3`, exporta `3.json` y prueba con
  `MigrationTestHelper`
- Casos: una base de la versión 2 con datos migra con los datos intactos; también la 1 → 3 encadenando. Responde en un
  comentario qué valida `runMigrationsAndValidate` (el esquema contra el JSON exportado).

**14 🟡 `AutoMigration`.** Cuando Room puede solo.
- Firma: `@Database(autoMigrations = [AutoMigration(from = 2, to = 3)])` para una columna nueva con valor por defecto
- Casos: la prueba de migración pasa sin escribir SQL; comenta cuándo no alcanza (renombrar, partir una tabla).

**15 🟡 Migración destructiva.** Lo que se pierde.
- Firma: `fallbackToDestructiveMigration(dropAllTables = true)` y una versión sin migración
- Casos: abrir una base vieja borra los datos (pruébalo con un archivo); comenta cuándo sería aceptable (una caché).

**16 🟡 Relaciones.** Cuenta con sus movimientos.
- Firma: `data class AccountWithMovements(@Embedded val account: AccountEntity, @Relation(...) val movements: List<MovementEntity>)`
  y `@Transaction @Query`
- Casos: una consulta trae la cuenta con sus tres movimientos; comenta por qué hace falta `@Transaction`.

**17 🟡 Transacción en Room.** Todo o nada.
- Firma: `@Transaction suspend fun replaceAll(accountId, movements)` que borra e inserta
- Casos: si la inserción falla (fila inválida), lo borrado vuelve.

**18 🟡 Paginación.** Paging 3 con Room (pide la versión de `paging` antes de agregarla).
- Firma: `@Query` que devuelve `PagingSource<Int, MovementEntity>`
- Casos: con 100 movimientos y páginas de 20, la primera carga trae 20 (usa `TestPager`).

**19 🟡 DataStore con tipo.** Proto o JSON.
- Firma: un `DataStore<Prefs>` con un `Serializer` propio sobre kotlinx-serialization
- Casos: escribir y leer el objeto completo; un archivo corrupto usa `CorruptionHandler` y vuelve al valor por defecto.

**20 🟡 🎤 `SharedPreferences` frente a DataStore.** Medirlo.
- Firma: la misma preferencia con `SharedPreferences` (`commit` y `apply`) y con DataStore
- Casos: `commit` bloquea el hilo que llama; DataStore no. Responde en un comentario por qué DataStore la reemplaza (sin
  lecturas síncronas de disco en el hilo principal, errores visibles, transacciones).

**21 🟡 La instancia única de DataStore.** Como singleton.
- Firma: `val Context.settingsStore by preferencesDataStore(name = "settings")` y dos lecturas desde lugares distintos
- Casos: no lanza (una sola instancia por proceso); comenta qué pasa en la prueba `two DataStores on the same file throw`.

**22 🟡 Refrescar sin pisar.** Movimientos que ya estaban.
- Firma: `refresh` que solo inserta movimientos nuevos y actualiza el saldo
- Casos: dos refrescos seguidos no duplican; un movimiento borrado en el servidor… decide y documenta qué pasa.

**23 🟡 Observar mientras se refresca.** La pantalla se entera sola.
- Firma: una prueba con Turbine sobre `cache.movements(ana)` mientras se llama a `refresh` dos veces con datos nuevos
- Casos: emite cada versión nueva; con `distinctUntilChanged`, no repite listas iguales.

**24 🟡 Exportar el esquema.** Lo que guarda `schemas/`.
- Firma: un comentario que explica el `2.json` de la lección (tablas, `identityHash`, consultas de creación)
- Casos: cambia una columna sin subir la versión y anota qué dice Room al abrir la base (`identityHash` distinto).

**25 🟡 Base en archivo.** `onDisk`.
- Firma: `LedgerDatabase.onDisk(context, "prueba.db")` en Robolectric, cerrar y reabrir
- Casos: los datos sobreviven; borrar el archivo con `context.deleteDatabase` los borra.

**26 🟡 Consultas en tiempo real con filtros.** `Flow` con parámetros.
- Firma: movimientos de una cuenta con un texto de búsqueda (`LIKE`) que cambia con `flatMapLatest`
- Casos: cada cambio de texto consulta de nuevo y la lista refleja el filtro.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Room frente a SQLDelight, medido.** El mismo caso.
- Firma: guardar y leer 10 000 movimientos con Room y con SQLDelight (usa las consultas de `04 · sqldelight`, copiadas)
- Casos: mismos resultados; mide tiempos y tamaño del código generado. Responde en un comentario cuál elegirías para una
  app solo Android y cuál para KMP.

**28 🟠 Conflicto de sincronización.** Último en escribir gana… o no.
- Firma: `updatedAt` en `AccountEntity` y un `refresh` que solo pisa el saldo si el del servidor es más nuevo
- Casos: servidor más nuevo → pisa; más viejo → conserva; empate → decide y documenta.

**29 🟠 Partir una tabla.** Migración con datos.
- Firma: una migración que separa `owner` de `account` en una tabla `customer` copiando los datos
- Casos: la prueba de migración comprueba que cada cuenta apunta a su cliente y que no se perdió nada.

**30 🟠 Base pre-cargada.** `createFromAsset`.
- Firma: una base con los cinco tickers del Mercado en `assets/` y `Room.databaseBuilder(...).createFromAsset(...)`
- Casos: la primera apertura trae los tickers; la segunda no vuelve a copiar.

**31 🟠 Varios procesos.** `enableMultiInstanceInvalidation`.
- Firma: dos instancias de `LedgerDatabase` sobre el mismo archivo con invalidación entre instancias
- Casos: un cambio en una avisa al `Flow` de la otra; sin la opción, no.

**32 🟠 Room en KMP.** El mismo DAO en `commonMain`.
- Firma: un módulo de práctica con Room KMP (`androidx.room` en `commonMain`, `BundledSQLiteDriver`) para JVM y Android
- Casos: las mismas pruebas en las dos plataformas. Compara con `11 · shared`.

**33 🟠 🎤 ¿Dónde guardar cada cosa?** Una tabla con pruebas.
- Firma: decide dónde va: el saldo, los movimientos, la cuenta elegida, el token de sesión, el borrador de una
  transferencia, un PDF del extracto
- Casos: una prueba por decisión. Responde en un comentario por qué el token no va en DataStore sin cifrar.

**34 🟠 Cifrado.** La base y las preferencias.
- Firma: SQLCipher para Room (o el `EncryptedFile` de AndroidX) — pide la versión antes de agregarlo
- Casos: el archivo en disco no contiene el texto de un movimiento; comenta el costo en rendimiento.

**35 🟠 Pruebas de rendimiento de una consulta.** Con y sin índice.
- Firma: 50 000 movimientos y la consulta por cuenta con y sin `Index("accountId")`
- Casos: mide (calentamiento y repeticiones); `EXPLAIN QUERY PLAN` muestra la diferencia.

**36 🟠 Limpieza de datos viejos.** Política de retención.
- Firma: borrar movimientos de más de 90 días con una consulta parametrizada por un reloj inyectado
- Casos: con un reloj fijo, borra exactamente los viejos; los de hoy quedan.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini Room.** Lo que genera KSP.
- Firma: un DAO escrito a mano sobre `SupportSQLiteDatabase` que hace lo mismo que `LedgerDao` (incluido el `Flow` que
  se invalida con un `InvalidationTracker` propio)
- Casos: las mismas pruebas que el DAO generado; compara con el código que generó Room en `build/generated/ksp`.

**38 🔴 Sincronización bidireccional.** Cambios locales y remotos.
- Firma: un registro de cambios locales (tabla `change`) y un algoritmo de sincronización con el servidor falso
- Casos: cambios en los dos lados convergen; un conflicto se resuelve con la regla del 28.

**39 🔴 Migraciones desde cualquier versión.** Todas probadas.
- Firma: una prueba parametrizada que crea la base en cada versión exportada, le pone datos y la migra hasta la última
- Casos: los datos sobreviven en todas; una migración que pierde datos hace fallar su caso.

**40 🔴 Exportar e importar.** Copia de seguridad del teléfono.
- Firma: exportar movimientos y preferencias a un archivo JSON e importarlos en una base vacía (con validación de versión)
- Casos: la importación reproduce el estado; un archivo de una versión vieja se migra al importar.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ App *offline-first* con sincronización.** Movimientos y transferencias pendientes en Room como fuente de
verdad, y sincronización con el servidor cuando hay red.
- Firma: una tabla de transferencias pendientes (versión nueva del esquema, con su migración), un repositorio que
  encola sin red y sincroniza con red usando la clave de idempotencia, y la pantalla que muestra las pendientes
- **Se verifica con:** pruebas de que una transferencia hecha sin red queda pendiente y se envía una sola vez al volver
  la red (servidor falso: `FakeBankApi.applied`), una regla de conflicto probada, y una migración de esquema con datos.

[↑ Volver al índice](#índice)
