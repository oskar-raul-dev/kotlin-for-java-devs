# 02 · `springdata` — Spring Data desde Kotlin

<!-- toc -->
## Índice

- [02 · `springdata` — Spring Data desde Kotlin](#02--springdata--spring-data-desde-kotlin)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Repositorios por interfaz](#1-repositorios-por-interfaz)
    - [2. Consultas derivadas, `@Query` y proyecciones](#2-consultas-derivadas-query-y-proyecciones)
    - [3. El N+1 y cómo se evita](#3-el-n1-y-cómo-se-evita)
    - [4. *Open session in view*: apagado](#4-open-session-in-view-apagado)
    - [5. `@Transactional` y el proxy](#5-transactional-y-el-proxy)
    - [6. Bloqueo optimista y `@Retryable` del núcleo](#6-bloqueo-optimista-y-retryable-del-núcleo)
    - [7. `save()` y el `SELECT` previo](#7-save-y-el-select-previo)
    - [8. `JdbcClient` para reportes](#8-jdbcclient-para-reportes)
    - [9. Testcontainers con `@ServiceConnection`](#9-testcontainers-con-serviceconnection)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `09-spring` (módulo `springdata`; Spring Boot 4.2, Spring Data 2026.1, Hibernate 7.4) · **Paquete:** `dev.raul.oskar.learning.kotlin.springdata` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#09--springdata--spring-data-desde-kotlin) · [ejercicios](../../../09-spring/springdata/src/main/kotlin/dev/raul/oskar/learning/kotlin/springdata/Exercises.md) · [código](../../../09-spring/springdata/src/main/kotlin/dev/raul/oskar/learning/kotlin/springdata/) · [pruebas](../../../09-spring/springdata/src/test/kotlin/dev/raul/oskar/learning/kotlin/springdata/SpringDataTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A usar Spring Data JPA desde Kotlin sin `Optional` ni sorpresas de transacciones, sobre el ledger del Banco: repositorios
por interfaz, consultas derivadas y proyecciones, el N+1 y cómo se evita, *open session in view*, `@Transactional` y
su trampa de la llamada interna, el reintento ante el bloqueo optimista con `@Retryable` del núcleo de Spring 7, y
`JdbcClient` para lo que no necesita entidades. Todo contra PostgreSQL en Testcontainers.

[↑ Volver al índice](#índice)

## Teoría

### 1. Repositorios por interfaz

Spring Data genera la implementación de `interface AccountRepository : JpaRepository<Account, String>` en tiempo de
ejecución. Las reglas de las entidades de `04 · jpa` siguen valiendo: no son `data class` (el `equals` de una `data
class` toca colecciones perezosas y cambia con los campos mutables), `kotlin-jpa` les da el constructor vacío y
`all-open` las abre para los proxies. Desde Kotlin, `findByIdOrNull` (una extensión de Spring Data) devuelve `Account?`
en vez de `Optional<Account>`. → [Spring Data: Kotlin support][data-kotlin]

[↑ Volver al índice](#índice)

### 2. Consultas derivadas, `@Query` y proyecciones

`findByCurrencyOrderById` se deriva del nombre del método; un nombre mal escrito (`findByCurency`) falla al **crear**
el repositorio, al arrancar la aplicación, no al compilar (prueba `a misspelled derived query fails …`). `@Query` con
JPQL escribe la consulta a mano (`totalIn`). Una **proyección por interfaz** (`BalanceView`) hace que la consulta
seleccione solo esas columnas, sin cargar la entidad entera (prueba `an interface projection …`). → [Spring Data JPA
Reference][data-jpa]

[↑ Volver al índice](#índice)

### 3. El N+1 y cómo se evita

`findAllByOrderById()` trae los asientos, y tocar `postings` de cada uno dispara una consulta por asiento: con cinco
asientos, **6** sentencias (contadas con las estadísticas de Hibernate). `@EntityGraph(attributePaths = ["postings"])`
las trae en un `join`: **1** sentencia (prueba `N plus one without an entity graph, one query with it`). La otra forma
es `join fetch` en una `@Query`.

[↑ Volver al índice](#índice)

### 4. *Open session in view*: apagado

Spring Boot deja abierta la sesión de Hibernate durante toda la petición web (`spring.jpa.open-in-view`, `true` por
defecto, con un aviso al arrancar). Así la carga perezosa "funciona" en el controlador o al serializar, y el N+1 queda
escondido hasta producción. La lección lo apaga: fuera de una transacción, tocar `postings` da
`LazyInitializationException` (prueba `with open session in view off …`). El error es incómodo, y justamente por eso
sirve: obliga a decidir qué se carga en cada caso. → [The Open Session in View Anti-Pattern][osiv]

[↑ Volver al índice](#índice)

### 5. `@Transactional` y el proxy

`@Transactional` funciona con un proxy alrededor del bean (y `kotlin-spring` abre la clase para que el proxy exista).
Una llamada desde la misma clase (`this.insideTransactional()`) no pasa por el proxy, y no hay transacción (prueba
`Transactional on a method called from the same class does nothing`). Otra consecuencia medida de que `kotlin-spring`
abra la clase: abre **también sus miembros**, y Kotlin prohíbe un setter privado en una propiedad abierta ("Private
setters for open properties are prohibited"); por eso `RetryingTransfers.attempts` es un `AtomicInteger` en un `val`.
→ [Transacciones declarativas][tx]

[↑ Volver al índice](#índice)

### 6. Bloqueo optimista y `@Retryable` del núcleo

`Account` tiene `@Version`: si dos transacciones modifican la misma cuenta, la segunda en confirmar falla con
`ObjectOptimisticLockingFailureException`. Spring Framework 7 trae `@Retryable` en el núcleo
(`org.springframework.resilience`, activado con `@EnableResilientMethods`): ya no hace falta Spring Retry.
`RetryingTransfers` envuelve la transferencia **entera** (cada intento, una transacción nueva) con reintentos, demora y
*jitter*. Medido: 20 transferencias concurrentes desde 8 hilos necesitaron 91 intentos y no perdieron saldo (prueba
`optimistic locking conflicts are retried …`). → [Spring Framework: resiliencia][resilience]

[↑ Volver al índice](#índice)

### 7. `save()` y el `SELECT` previo

Con un id asignado (no generado), Spring Data no sabe si la entidad es nueva y hace `merge`: un `SELECT` y después el
`INSERT`. Medido, con una sorpresa: `Account` tiene `@Version`, y una versión nula le dice a Spring Data que la entidad
es nueva, así que hace **un** `INSERT` directo; `FxRate` (id asignado, sin versión) hace los **dos** (prueba `save with
an assigned id selects before inserting unless a version says it is new`).

[↑ Volver al índice](#índice)

### 8. `JdbcClient` para reportes

Para un extracto no hacen falta entidades: `JdbcClient` (Spring 6.1+) escribe SQL y llena una `data class` por
constructor (`StatementQueries`). Usa el mismo `DataSource` y la misma transacción si la hay. Spring 7 está anotado con
JSpecify y Kotlin lo lee: `query(Class<T>)` admite un `T` nullable, así que `list()` da `List<StatementLine?>`
(medido al compilar) y la lección lo resuelve con `filterNotNull()`. → [JdbcClient][jdbcclient]

[↑ Volver al índice](#índice)

### 9. Testcontainers con `@ServiceConnection`

`SpringDataTest` declara un `PostgreSQLContainer("postgres:17.2")` (la misma imagen que `docker/postgres`) con
`@ServiceConnection`: Spring Boot arma el `DataSource` desde el contenedor, sin `@DynamicPropertySource`. Con
`@Testcontainers(disabledWithoutDocker = true)`, sin Docker la clase queda SKIPPED. En Testcontainers 2 los módulos se
llaman `testcontainers-postgresql` y `testcontainers-junit-jupiter`, y la clase está en `org.testcontainers.postgresql`.
→ [Testcontainers en Spring Boot][boot-tc], [módulo de PostgreSQL][tc-pg]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 09-spring :springdata:test                   # Testcontainers: necesita Docker (si no, SKIPPED)
./gradlew -p 09-spring :springdata:bootRun                # contra docker/postgres (PG_URL)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Entities.kt` y `Repositories.kt`: el modelo y las consultas.
2. `LedgerService.kt`: la transferencia, la trampa de la llamada interna y `RetryingTransfers`.
3. `StatementQueries.kt` y `application.yml` (OSIV apagado, estadísticas encendidas).
4. `SpringDataTest.kt`: una prueba por tema, con el contenedor en el `companion object`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Entities.kt` | Entidades JPA en Kotlin, `@Version`, `cascade` y `orphanRemoval` | `Account`, `JournalEntry`, `Posting` | `SpringDataTest` (`a transfer is one entry with two cascaded postings`) |
| `Repositories.kt` | Consultas derivadas, `@Query`, proyección, `@EntityGraph` | `AccountRepository`, `BalanceView`, `JournalEntryRepository` | `SpringDataTest` (`derived queries and findByIdOrNull`, `an interface projection …`, `N plus one …`, `a misspelled derived query …`) |
| `LedgerService.kt` | `@Transactional`, la llamada interna, `@Retryable` del núcleo | `LedgerService`, `RetryingTransfers`, `InsufficientFunds`, `AccountNotFound` | `SpringDataTest` (`a failed transfer rolls back everything`, `Transactional on a method called …`, `optimistic locking conflicts …`) |
| `StatementQueries.kt` | `JdbcClient` a `data class`, la nulabilidad de JSpecify | `StatementLine`, `StatementQueries` | `SpringDataTest` (`JdbcClient maps rows …`) |
| `LedgerApp.kt` | `@EnableResilientMethods` | `LedgerApp` | `SpringDataTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Spring Data JPA Reference][data-jpa] y [Spring Data: Kotlin support][data-kotlin].
- [Transacciones declarativas][tx] (`@Transactional`, proxies, propagación).
- [Spring Framework: resiliencia][resilience] (`@Retryable` y `@ConcurrencyLimit` del núcleo).
- [JdbcClient][jdbcclient] y [Testcontainers en Spring Boot][boot-tc].

**Lecturas**

- [The Open Session in View Anti-Pattern][osiv] (Vlad Mihalcea): por qué apagar OSIV.
- [Módulo de PostgreSQL de Testcontainers][tc-pg].

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas contra PostgreSQL en Testcontainers; 40 ejercicios más el ⚡ (6 🎤; B6, tanda 2); 0
  resueltos en `practice/`.
- **Falta:** nada de B6.

[data-jpa]: https://docs.spring.io/spring-data/jpa/reference/
[data-kotlin]: https://docs.spring.io/spring-data/commons/reference/kotlin.html
[tx]: https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html
[resilience]: https://docs.spring.io/spring-framework/reference/core/resilience.html
[jdbcclient]: https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html
[boot-tc]: https://docs.spring.io/spring-boot/reference/testing/testcontainers.html
[tc-pg]: https://java.testcontainers.org/modules/databases/postgres/
[osiv]: https://vladmihalcea.com/the-open-session-in-view-anti-pattern/

[↑ Volver al índice](#índice)
