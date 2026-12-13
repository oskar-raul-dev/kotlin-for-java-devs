# Ejercicios: R2DBC con corrutinas

<!-- toc -->
## Índice

- [Ejercicios: R2DBC con corrutinas](#ejercicios-r2dbc-con-corrutinas)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `r2dbc` · **Dónde se resuelven:** `r2dbc/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../r2dbc/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 04-data test --tests '*.r2dbc.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Etiquetas de motor como en `jdbc`: `[todos]`, `[H2]`, `[PG]`, `[MySQL]`.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa el ledger de la lección
> (`R2dbcLedgerRepository`, `R2dbcDialect` y sus tres objetos, `R2dbcConfig`, `useConnection`, `inTransaction`,
> `queryFlow`, `queryList`, `update`, `value`) y las filas de `jdbc` (`AccountRow`, `MovementRow`, `money`). Las pruebas
> con PostgreSQL o MySQL se saltan si su contenedor está abajo (como el contrato); usa `runBlocking`, no `runTest` (los
> drivers corren en sus hilos). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 [todos] ¿Qué problema resuelve R2DBC?** Una respuesta con pruebas.
- Firma: una prueba que lanza 50 consultas concurrentes con `async` sobre un pool de 4 conexiones en H2 y cuenta los
  hilos distintos que usaron (nombre de hilo dentro del `map` de filas)
- Casos: terminan todas; muy pocos hilos. Responde en un comentario: R2DBC no bloquea hilos mientras la base responde;
  la concurrencia la limita el pool, no los hilos. No acelera una consulta sola.

**02 🟢 [H2] Una consulta con `queryList`.** Cuentas en una moneda.
- Firma: `suspend fun accountsIn(db: ConnectionFactory, dialect: R2dbcDialect, currency: String): List<String>`
- Casos: dos en USD y una en EUR; una moneda sin cuentas → lista vacía.

**03 🟢 [todos] El marcador de parámetros.** `$1` frente a `?`.
- Firma: una prueba que corre la misma consulta con `dialect.p(1)` en los tres motores
- Casos: copia el error de usar `?` en PostgreSQL y `$1` en MySQL. Explica por qué JDBC no tiene este problema.

**04 🟢 [H2] `Row.get` con tipo.** Qué devuelve cada driver.
- Firma: una prueba que lee `balance`, `id` (de `journal_entry`) y `booked_on` con `row.get(nombre)` sin tipo e imprime
  la clase
- Casos: anota la clase de cada columna en H2 (y en PG/MySQL si están arriba); explica por qué la lección usa
  `value<T>()`.

**05 🟢 [todos] `COALESCE` y `SUM`.** Otra vez.
- Firma: `suspend fun totalOf(currency: String): BigDecimal` sin `COALESCE`
- Casos: sin filas, el valor es `NULL` y `value` lanza; con `COALESCE`, cero. Comenta qué pasaba en `jdbc`.

**06 🟢 [H2] Un `Flow` es frío.** Medirlo.
- Firma: un `ConnectionFactory` envoltorio que cuenta las llamadas a `create()`, y `repo.accounts()` sin colectar
- Casos: crear el flow no abre conexión; colectarlo dos veces abre dos.

**07 🟢 🎤 [todos] ¿R2DBC o JDBC con hilos virtuales?** Una respuesta.
- Firma: dos funciones que hacen 100 lecturas concurrentes: R2DBC con `async` y JDBC (de `jdbc`) dentro de
  `Executors.newVirtualThreadPerTaskExecutor()`
- Casos: las dos terminan; mide el tiempo de cada una. Responde en un comentario: con hilos virtuales, JDBC bloqueante
  ya es barato; R2DBC gana con mucha concurrencia, *streaming* o una pila que ya es reactiva (WebFlux).

**08 🟢 [H2] `useConnection` siempre cierra.** Aunque el bloque falle.
- Firma: un `ConnectionFactory` envoltorio que cuenta conexiones abiertas y cerradas, y un `useConnection` que lanza
- Casos: abiertas = cerradas después de la excepción.

**09 🟢 [todos] `rowsUpdated`.** Cuántas filas cambió.
- Firma: `suspend fun freeze(id: String): Boolean` con `update`
- Casos: una cuenta existente → `true`; una inexistente → `false`.

**10 🟢 [H2] El pool y su tamaño.** `maxSize`.
- Firma: un pool de 1 y dos `useConnection` anidados
- Casos: el segundo espera hasta el `maxAcquireTime` y falla (con un tiempo corto); explica el *deadlock* de tomar dos
  conexiones del mismo pool chico.

**11 🟢 [todos] Fechas.** `LocalDate` sin conversiones.
- Firma: `suspend fun entriesOn(day: LocalDate): List<String>`
- Casos: dos asientos del día y uno de otro; compara con `java.sql.Date` de `jdbc`.

**12 🟢 [H2] `LIKE` con parámetro.** El `%` en el valor.
- Firma: `suspend fun entriesMatching(fragment: String): List<String>`
- Casos: mayúsculas y minúsculas; un fragmento con `%` literal (decide si lo escapas y documéntalo).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 [todos] ¿Cómo maneja R2DBC las transacciones?** Con pruebas.
- Firma: dos pruebas: una transacción con `inTransaction` que hace dos `update` y falla en el segundo, y la misma sin
  transacción
- Casos: con transacción, nada cambia; sin ella, el primero queda. Responde en un comentario: la transacción vive en la
  conexión (que se pasa explícitamente o viaja en el contexto, como en Spring Data R2DBC), no en el hilo.

**14 🟡 [todos] Lote con `add()`.** Muchas filas en una sentencia.
- Firma: `openAccounts` con 1 000 cuentas, medido, y la misma inserción con 1 000 `update` sueltos en una transacción
- Casos: los dos dejan 1 000 filas; anota los tiempos por motor.

**15 🟡 [todos] Clave generada.** `returnGeneratedValues`.
- Firma: `suspend fun newEntry(key: String, description: String): Long`
- Casos: dos asientos dan ids crecientes; en MySQL, explica qué hace el driver (LAST_INSERT_ID) frente al `RETURNING`
  de PostgreSQL.

**16 🟡 [PG] `RETURNING` a mano.** Sin `returnGeneratedValues`.
- Firma: `INSERT … RETURNING id, booked_on` leído con `queryList`
- Casos: devuelve las dos columnas; compara con el ejercicio anterior.

**17 🟡 [todos] Paginación por clave.** Un `Flow` por páginas.
- Firma: `fun movementsPaged(account: String, pageSize: Int): Flow<MovementRow>` que pide páginas con `WHERE id > ?
  ORDER BY id LIMIT ?` hasta agotar
- Casos: 25 movimientos con páginas de 10 → 25 en orden; cancelar en la página 2 no pide la 3.

**18 🟡 [todos] Un `Flow` largo sin juntarlo.** Memoria acotada.
- Firma: el saldo acumulado de una cuenta con `movements(...).runningFold`
- Casos: con 10 000 movimientos, el último valor coincide con el saldo; comenta por qué no hace falta una lista.

**19 🟡 [todos] Cancelar a mitad.** La conexión vuelve al pool.
- Firma: con un pool de 1, `movements(...).take(3)` seguido de otra consulta, con `withTimeout`
- Casos: termina antes del tiempo; repite con un `queryFlow` hecho con `create()` sin `usingWhen` (escríbelo mal a
  propósito) y muestra que el pool se agota.

**20 🟡 🎤 [todos] ¿Qué pasa si no consumes un `Flux` de filas?** Medido.
- Firma: un `Publisher` de filas al que se suscribe con `request(1)` y nunca pide más
- Casos: la conexión queda ocupada (el pool de 1 se agota); responde en un comentario por qué hay que consumir o
  cancelar.

**21 🟡 [todos] Errores tipados.** `R2dbcException` y sus hijas.
- Firma: `suspend fun transferOrError(...): TransferOutcome` (sellada: `Ok`, `Duplicate`, `InsufficientFunds`) mapeando
  las excepciones del driver
- Casos: clave repetida → `Duplicate` (`R2dbcDataIntegrityViolationException`); sin fondos → `InsufficientFunds`. Anota
  la excepción concreta de cada motor.

**22 🟡 [todos] Reintento ante conflicto.** Con espera.
- Firma: `suspend fun <T> retrying(times: Int, block: suspend () -> T): T` que reintenta ante
  `R2dbcTransientResourceException`
- Casos: un bloque que falla dos veces y luego pasa; uno que siempre falla agota los intentos.

**23 🟡 [PG] `jsonb` desde R2DBC.** Metadatos del asiento.
- Firma: una columna `jsonb` en `journal_entry` (en una tabla propia) y su lectura como `io.r2dbc.postgresql.codec.Json`
- Casos: ida y vuelta de un JSON chico; comenta qué códec necesita cada motor.

**24 🟡 [MySQL] `ON DUPLICATE KEY UPDATE`.** Un upsert reactivo.
- Firma: `suspend fun upsertRate(currency: String, rate: BigDecimal)` en una tabla `fx_rate` propia
- Casos: insertar y actualizar; el `AUTO_INCREMENT` que se consume (si la tabla lo tuviera) como en `jdbc`.

**25 🟡 [todos] Aislamiento.** `setTransactionIsolationLevel`.
- Firma: una transacción `SERIALIZABLE` y otra `READ COMMITTED` leyendo un saldo que otra conexión cambia
- Casos: qué ve cada una en cada motor; compara con `Dialect.defaultIsolation` de `jdbc`.

**26 🟡 [H2] Métricas del pool.** `ConnectionPool.metrics`.
- Firma: una prueba que lee `acquiredSize`, `idleSize` y `pendingAcquireSize` durante 10 consultas concurrentes
- Casos: `acquiredSize` nunca pasa de `maxSize`; anota los valores.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 [todos] ¿Cuándo R2DBC solo complica?** Un análisis con medición.
- Firma: el mismo servicio de "saldo + movimientos" con JDBC bloqueante, JDBC en hilos virtuales y R2DBC, con 10, 100 y
  1 000 clientes concurrentes y una latencia de base simulada (`pg_sleep` en PG o un `delay` en H2)
- Casos: una tabla de tiempo total y memoria; responde en un comentario con los datos.

**28 🟠 [todos] La lost update en R2DBC.** Leer, restar en la app, escribir.
- Firma: `suspend fun withdrawNaive(id, amount)` que lee el saldo, resta en Kotlin y escribe el absoluto, lanzado dos
  veces en paralelo
- Casos: se pierde una actualización (como en `jdbc`); arréglalo con la actualización relativa o `SELECT … FOR UPDATE`.

**29 🟠 [PG] `SELECT … FOR UPDATE`.** Bloqueo de fila.
- Firma: una transferencia que bloquea las dos cuentas en orden de id antes de mover
- Casos: 50 transferencias cruzadas concurrentes sin *deadlock* y con la suma conservada.

**30 🟠 [todos] Una transacción en el contexto.** Como Spring Data R2DBC.
- Firma: un `CoroutineContext.Element` que guarda la `Connection` de la transacción, y un repositorio que la usa si
  existe o toma una nueva si no
- Casos: dentro de `inTx { }`, dos llamadas al repositorio comparten la conexión (y la transacción); afuera, no.

**31 🟠 [todos] Contrato propio.** El ledger detrás de un puerto.
- Firma: `interface LedgerPort { suspend fun transfer(...); fun movements(...): Flow<...> }` con dos adaptadores: el de
  R2DBC y uno de JDBC en `Dispatchers.IO`
- Casos: un contrato abstracto que pasan los dos (como `R2dbcLedgerContract`). Es el corazón del ⚡.

**32 🟠 [todos] Backpressure de punta a punta.** Base lenta, consumidor lento.
- Firma: `movements(...)` colectado con un `delay(10)` por fila y `buffer(5)`
- Casos: anota cuántas filas pide el driver por adelantado (`doOnRequest` en el `Flux` interno); comenta qué hace
  `prefetch` y qué pasa con `buffer`.

**33 🟠 🎤 [todos] ¿Qué no soportan igual los drivers?** Medido.
- Firma: cinco pruebas en los tres motores: `returnGeneratedValues` con varias columnas, lotes con `add()`, `RETURNING`,
  tipos `UUID` y `Instant`
- Casos: una tabla de qué funciona en cada uno; responde en un comentario con la tabla.

**34 🟠 [PG] `LISTEN`/`NOTIFY`.** Eventos de la base como `Flow`.
- Firma: `fun notifications(channel: String): Flow<String>` con `PostgresqlConnection.getNotifications()`
- Casos: un `NOTIFY` desde otra conexión llega al flow; cancelar el colector hace `UNLISTEN`.

**35 🟠 [todos] Migraciones sin Flyway.** Versionado del esquema.
- Firma: una tabla `schema_version` y una lista de scripts aplicados en orden dentro de transacciones
- Casos: aplicar dos veces no repite; un script que falla deja la versión anterior.

**36 🟠 [todos] Proxy de R2DBC.** Contar sentencias.
- Firma: un `ConnectionFactory` decorador que cuenta `createStatement` (o `r2dbc-proxy` si lo agregas: anótalo en
  `docs/Versions.md`)
- Casos: una transferencia ejecuta un número fijo de sentencias (cuéntalas); compáralo con `jdbc` y `jpa`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 [todos] Conciliación reactiva.** El extracto contra el ledger.
- Firma: dos `Flow` ordenados (el extracto, generado en la prueba, y los movimientos de la base) mezclados en un solo
  pasada que produce coincidencias y diferencias
- Casos: 1 000 movimientos con 3 diferencias plantadas; memoria constante (no juntes listas).

**38 🔴 [todos] Un pool propio.** Para entender r2dbc-pool.
- Firma: `class TinyPool(factory, size)` con un `Semaphore` de corrutinas y una cola de conexiones libres
- Casos: nunca más de `size` conexiones; cancelar mientras espera no pierde permisos; pasa el contrato de la lección.

**39 🔴 [PG] Replicación lógica de juguete.** Un *outbox* reactivo.
- Firma: una tabla `outbox` escrita en la misma transacción que la transferencia y un `Flow` que la publica y marca
- Casos: una transferencia que falla no deja evento; los eventos salen en orden y una vez (con un reinicio en el medio).

**40 🔴 [todos] El ledger en cinco accesos, primera parte.** JDBC, JPA y R2DBC.
- Firma: el `LedgerPort` del 31 con tres adaptadores (JDBC, JPA de `jpa`, R2DBC) y el mismo contrato
- Casos: los tres pasan; el SQL de cada uno guardado (contado o capturado). Base del ⚡ (Exposed y jOOQ llegan en B8).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ La misma app en cinco accesos.** El ledger con JDBC, JPA, Exposed, jOOQ y R2DBC detrás del mismo puerto.
- Firma: `r2dbc/practice/Ex41FiveWays.kt` con el puerto y sus adaptadores (Exposed y jOOQ cuando existan sus lecciones,
  en B8; hasta entonces, JDBC, JPA y R2DBC), `Ex41FiveWaysTest.kt` con el contrato, y un benchmark propio
- Reglas: el contrato es el de `LedgerRepository` (transferencia atómica, movimientos, saldos, invariantes); el
  benchmark calienta, repite y reporta mediana y p99 con carga concurrente (100 y 1 000 clientes).
- **Se verifica con:** el contrato del `LedgerRepository` en verde en todos los adaptadores, el SQL generado por cada
  uno guardado para comparar, y un benchmark de throughput con carga concurrente (calentamiento y repeticiones) con su
  tabla.

[↑ Volver al índice](#índice)
