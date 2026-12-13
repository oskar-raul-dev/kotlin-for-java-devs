# Ejercicios: Spring Data desde Kotlin

<!-- toc -->
## Índice

- [Ejercicios: Spring Data desde Kotlin](#ejercicios-spring-data-desde-kotlin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `springdata` (módulo `09-spring/springdata`) · **Dónde se resuelven:** `springdata/practice/ExNN<Nombre>.kt`
> y su prueba en `src/test/kotlin/.../springdata/practice/ExNN<Nombre>Test.kt`, dentro del módulo · **Correr:**
> `./gradlew -p 09-spring :springdata:test --tests '*.springdata.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa el ledger de la lección
> (`Account`, `JournalEntry`, `Posting`, `AccountRepository`, `JournalEntryRepository`, `LedgerService`,
> `RetryingTransfers`, `StatementQueries`) y prueba contra PostgreSQL en Testcontainers con `@ServiceConnection`, como
> `SpringDataTest` (sin Docker, SKIPPED). Cuenta sentencias con las estadísticas de Hibernate
> (`hibernate.generate_statistics` ya está activo). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué falla `@Transactional` en una llamada interna?** Con una prueba.
- Firma: un método del servicio sin `@Transactional` que llama a otro con `@Transactional(readOnly = true)` y comprueba
  `TransactionSynchronizationManager.isCurrentTransactionReadOnly()`
- Casos: por el proxy, `true`; por la llamada interna, `false`. Responde en un comentario: `@Transactional` funciona
  con un proxy alrededor del bean; una llamada a `this` no pasa por el proxy.

**02 🟢 `findByIdOrNull`.** Frente a `Optional`.
- Firma: `fun balanceOf(id: String): BigDecimal?` con `findByIdOrNull` y otra versión con `findById(id).orElse(null)`
- Casos: existente e inexistente; comenta qué tipo devuelve cada una en Kotlin.

**03 🟢 Una consulta derivada nueva.** Por saldo.
- Firma: `fun findByBalanceGreaterThanOrderByBalanceDesc(min: BigDecimal): List<Account>`
- Casos: con las tres cuentas de la semilla, las de más de 300; ninguna con un mínimo alto.

**04 🟢 Una consulta derivada mal escrita.** Medida.
- Firma: un repositorio con `findByCurency` (mal escrito) creado con `JpaRepositoryFactory`
- Casos: la excepción menciona la propiedad; explica por qué falla al arrancar y no al compilar.

**05 🟢 `@Query` con JPQL.** Total por moneda.
- Firma: `@Query("select a.currency, sum(a.balance) from Account a group by a.currency") fun totals(): List<Array<Any>>`
- Casos: USD y EUR; reescríbela con una proyección por interfaz y compara la legibilidad.

**06 🟢 Proyección por interfaz.** Otra.
- Firma: `interface AccountSummary { val id: String; val currency: String }` y un método que la devuelve
- Casos: el SQL selecciona solo dos columnas (míralo con `spring.jpa.show-sql` o las estadísticas).

**07 🟢 🎤 Spring Data JPA frente a JDBC.** Una tabla con pruebas.
- Firma: la misma consulta de movimientos con un repositorio JPA y con `JdbcClient`
- Casos: los mismos datos; cuenta sentencias en cada una. Responde en un comentario: JPA da entidades administradas,
  *dirty checking* y carga perezosa; JDBC da SQL explícito, sin contexto de persistencia ni sorpresas.

**08 🟢 *Open session in view*.** Medido.
- Firma: una prueba que lee `spring.jpa.open-in-view` y otra con el valor por defecto (sin la propiedad, en
  `@SpringBootTest(properties = …)`)
- Casos: `false` en la lección; anota el aviso que Boot imprime con el valor por defecto.

**09 🟢 `cascade` y `orphanRemoval`.** Quitar un posting.
- Firma: un método transaccional que quita un posting de un asiento y lo guarda
- Casos: el posting desaparece de la base (`orphanRemoval`); sin la opción, quedaría huérfano (compruébalo en una copia).

**10 🟢 `JdbcClient` con parámetros.** Movimientos por fecha.
- Firma: `fun entriesOn(day: LocalDate): List<StatementLine>` con `JdbcClient`
- Casos: dos del día y una de otro; comenta por qué hace falta `filterNotNull()` (JSpecify).

**11 🟢 `deleteAll` frente a `deleteAllInBatch`.** Contado.
- Firma: borrar diez cuentas sin movimientos con cada uno
- Casos: cuántas sentencias hace cada uno; explica por qué.

**12 🟢 Paginación.** `Pageable`.
- Firma: `fun findByCurrency(currency: String, page: Pageable): Page<Account>`
- Casos: página 0 de tamaño 1; `totalElements` correcto; comenta la consulta `count` extra.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué es *open session in view* y por qué desactivarlo?** Con una prueba.
- Firma: un controlador de juguete (o un método fuera de transacción) que toca `postings` con OSIV activo y con OSIV
  apagado
- Casos: con OSIV, funciona y hace N+1 sin que se vea; sin OSIV, `LazyInitializationException`. Responde en un comentario.

**14 🟡 N+1 con `join fetch`.** La otra solución.
- Firma: `@Query("select distinct e from JournalEntry e join fetch e.postings order by e.id")`
- Casos: una sentencia para cinco asientos; compara con el `@EntityGraph` de la lección.

**15 🟡 `@Version` en la respuesta.** Concurrencia optimista en una API.
- Firma: un método que recibe la versión esperada y falla si no coincide
- Casos: con la versión correcta, actualiza; con una vieja, `ObjectOptimisticLockingFailureException`.

**16 🟡 `@Retryable` del núcleo.** Configurado.
- Firma: un `@Retryable` con `maxRetries`, `delay`, `multiplier` y `jitter`, y un `RetryListener` (o un contador) que
  registra los intentos
- Casos: con conflictos forzados, los intentos crecen con el *backoff*; anota cuántos.

**17 🟡 `@Transactional(readOnly = true)`.** Qué cambia.
- Firma: el mismo listado con y sin `readOnly`
- Casos: con `readOnly`, Hibernate no hace *dirty checking* (modifica una entidad y comprueba que no se escribe).

**18 🟡 Propagación `REQUIRES_NEW`.** Un registro de auditoría.
- Firma: un servicio de auditoría con `REQUIRES_NEW` llamado desde la transferencia, que después falla
- Casos: la transferencia se revierte; la auditoría queda (en otra transacción).

**19 🟡 `save()` y el `SELECT` previo.** Con id asignado.
- Firma: una entidad con id asignado sin `@Version` y otra que implementa `Persistable` con `isNew()`
- Casos: la primera hace SELECT + INSERT; la segunda, solo INSERT (como `Account` con `@Version`).

**20 🟡 🎤 ¿Cómo evitas el N+1 en Spring Data?** Con datos.
- Firma: tres formas (entity graph, `join fetch`, `@BatchSize`/`default_batch_fetch_size`) sobre 20 asientos
- Casos: el número de sentencias de cada una. Responde en un comentario cuándo usarías cada una.

**21 🟡 Especificaciones.** Filtros dinámicos.
- Firma: `JpaSpecificationExecutor<Account>` y una búsqueda por moneda y saldo mínimo opcionales
- Casos: con un filtro, con los dos y sin ninguno.

**22 🟡 Auditoría de Spring Data.** `@CreatedDate`.
- Firma: `@EnableJpaAuditing` y una entidad con `@CreatedDate`/`@LastModifiedDate`
- Casos: las fechas se llenan al guardar y al modificar (con un `Clock` fijo como `DateTimeProvider`).

**23 🟡 Consultas nativas.** Saldo acumulado.
- Firma: `@Query(nativeQuery = true)` con una función de ventana (`sum(...) over (order by e.id)`)
- Casos: el saldo acumulado de una cuenta coincide con el saldo final.

**24 🟡 `JdbcClient` en la misma transacción.** JPA y JDBC juntos.
- Firma: un método transaccional que modifica una entidad y luego consulta con `JdbcClient`
- Casos: sin `flush`, `JdbcClient` no ve el cambio; con `entityManager.flush()`, sí. Explica por qué.

**25 🟡 Flyway en vez de `create-drop`.** El esquema versionado.
- Firma: agrega `spring-boot-starter-flyway` en una copia y una migración `V1__ledger.sql`
- Casos: con `ddl-auto: validate`, la app arranca si el esquema coincide y falla si no (quita una columna).

**26 🟡 `@DataJpaTest` de esta lección.** Más rápido.
- Firma: las pruebas de repositorios con `@DataJpaTest` y Testcontainers (como `springtesting`)
- Casos: corren en transacciones revertidas; compara el tiempo con `@SpringBootTest`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Transacciones y corrutinas en Spring Data JPA.** No se mezclan.
- Firma: un método `suspend` con `@Transactional` que hace un `withContext(Dispatchers.IO)` antes de tocar la base
- Casos: la transacción no viaja al otro hilo (demuéstralo); explica por qué JPA y `@Transactional` son por hilo y qué
  hace Spring con `suspend` (lección `webflux`).

**28 🟠 Conciliación en SQL.** Extracto contra ledger.
- Firma: una consulta (nativa o `JdbcClient`) que compara un extracto cargado en una tabla temporal con los postings
- Casos: tres diferencias plantadas aparecen; ninguna con datos iguales.

**29 🟠 Bloqueo pesimista.** `@Lock(PESSIMISTIC_WRITE)`.
- Firma: `@Lock` en un `findById` del repositorio y una transferencia que lo usa
- Casos: 50 transferencias concurrentes sin reintentos y con la suma conservada; compara el tiempo con el optimista.

**30 🟠 Un repositorio personalizado.** `Impl`.
- Firma: `interface AccountRepositoryCustom { fun transferInSql(...) }` con su `AccountRepositoryCustomImpl`
- Casos: la transferencia en dos `UPDATE` relativos; compara con el *dirty checking*.

**31 🟠 Eventos de dominio.** `@DomainEvents`.
- Firma: un evento `TransferBooked` publicado desde el agregado con `AbstractAggregateRoot` y un
  `@TransactionalEventListener`
- Casos: el listener corre después del commit; si la transacción se revierte, no corre.

**32 🟠 *Outbox* transaccional.** Sin perder eventos.
- Firma: una tabla `outbox` escrita en la misma transacción que la transferencia y un `@Scheduled` que la publica
- Casos: una transferencia que falla no deja evento; los publicados se marcan.

**33 🟠 🎤 ¿Qué cuidarías en una entidad JPA escrita en Kotlin?** Medido.
- Firma: cuatro pruebas: `data class` como entidad (`equals` con colecciones perezosas), propiedad `val` modificada por
  Hibernate, clase `final` sin `all-open`, constructor sin `kotlin-jpa`
- Casos: qué falla en cada una. Responde en un comentario con lo medido.

**34 🟠 Consultas por lotes.** `IN` con muchos ids.
- Firma: `findAllById` con 2 000 ids
- Casos: cuántas sentencias hace Hibernate (con `in_clause_parameter_padding`); comenta el límite de parámetros de
  PostgreSQL.

**35 🟠 Multitenencia simple.** Un filtro por moneda.
- Firma: un filtro de Hibernate (`@Filter`) activado por petición
- Casos: con el filtro en EUR, solo esa cuenta; sin filtro, todas.

**36 🟠 Pruebas de rendimiento de repositorios.** Medidas.
- Firma: insertar 10 000 asientos con `saveAll` con y sin `hibernate.jdbc.batch_size`
- Casos: el número de sentencias y el tiempo de cada una; explica por qué `IDENTITY` impide el *batching* de inserts.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Ledger con Spring Data JDBC.** Sin JPA.
- Firma: el mismo ledger con Spring Data JDBC (agregados, sin carga perezosa) en un módulo nuevo
- Casos: las pruebas de la lección adaptadas pasan; comenta qué desaparece (N+1, `LazyInitializationException`) y qué
  cambia (el agregado se guarda entero).

**38 🔴 Ledger con Spring Data R2DBC y corrutinas.** `CoroutineCrudRepository`.
- Firma: el ledger con `CoroutineCrudRepository` (`suspend` y `Flow`) en un módulo nuevo (no en este: mezclar JPA y R2DBC
  duplica la configuración)
- Casos: la transferencia en `@Transactional` con `suspend`; la consulta de movimientos como `Flow`. Ensayo de
  `13-spring-api/reactive`.

**39 🔴 Particiones por fecha.** PostgreSQL.
- Firma: `journal_entry` particionada por mes (DDL nativo con Flyway) y las consultas de Spring Data sobre ella
- Casos: una consulta por fecha solo toca su partición (`EXPLAIN`).

**40 🔴 Idempotencia con la base.** Para el ⚡ de `boot`.
- Firma: la `idempotency_key UNIQUE` de `JournalEntry` usada para que dos peticiones iguales concurrentes produzcan un
  solo asiento
- Casos: 10 peticiones concurrentes con la misma clave → un asiento y nueve respuestas iguales.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Ledger con Spring Data.** Repositorios del ledger, reintento ante `OptimisticLockingFailureException` y consultas
sin N+1.
- Firma: `springdata/practice/Ex41Ledger.kt` (servicio y repositorios propios o los de la lección extendidos) y
  `Ex41LedgerTest.kt` con Testcontainers
- Reglas: cada operación con un número fijo de sentencias contado con las estadísticas de Hibernate; reintento con
  `@Retryable` del núcleo de Spring; *open session in view* desactivado.
- **Se verifica con:** pruebas con Testcontainers donde cada endpoint (u operación del servicio) ejecuta un número fijo
  de sentencias (contadas), una transferencia concurrente que se reintenta y no pierde saldo, y *open session in view*
  desactivado.

[↑ Volver al índice](#índice)
