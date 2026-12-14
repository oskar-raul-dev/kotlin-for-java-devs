# 03 · `r2dbc` — R2DBC con corrutinas

<!-- toc -->
## Índice

- [03 · `r2dbc` — R2DBC con corrutinas](#03--r2dbc--r2dbc-con-corrutinas)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué es R2DBC](#1-qué-es-r2dbc)
    - [2. Desde corrutinas: estilo directo](#2-desde-corrutinas-estilo-directo)
    - [3. Los marcadores de parámetros](#3-los-marcadores-de-parámetros)
    - [4. La transacción vive en la conexión](#4-la-transacción-vive-en-la-conexión)
    - [5. `Flow` de filas y la conexión ocupada](#5-flow-de-filas-y-la-conexión-ocupada)
    - [6. Lo que R2DBC no es](#6-lo-que-r2dbc-no-es)
    - [7. Los drivers](#7-los-drivers)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `04-data` · **Paquete:** `dev.raul.oskar.learning.kotlin.r2dbc` · **Caso:** Banco (el ledger de `jdbc`)
**Enlaces:** [temario](../../Temario.md#04--r2dbc--r2dbc-con-corrutinas) · [ejercicios](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/r2dbc/Exercises.md) · [código](../../../04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/r2dbc/) · [pruebas](../../../04-data/src/test/kotlin/dev/raul/oskar/learning/kotlin/r2dbc/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A acceder a la base sin bloquear hilos con R2DBC y corrutinas, sobre el mismo ledger del Banco que `jdbc`, y a saber
cuándo eso mejora algo y cuándo solo complica frente a JDBC (o JDBC con hilos virtuales). Tres motores (H2 en memoria,
PostgreSQL y MySQL) pasan el mismo contrato de pruebas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué es R2DBC

JDBC es bloqueante por diseño: `executeQuery()` no vuelve hasta que la base responde, y el hilo espera. R2DBC
(*Reactive Relational Database Connectivity*) es una especificación aparte, con la misma idea que JDBC (una SPI que
implementa cada driver) pero sobre Reactive Streams: `ConnectionFactory.create()`, `Statement.execute()` y
`Result.map()` devuelven `Publisher`. Mientras la base trabaja no hay hilo bloqueado: el driver (Netty en PostgreSQL y
MySQL) avisa cuando llegan los bytes. No hace más rápida una consulta: permite tener muchas en vuelo con pocos hilos.
→ [Especificación R2DBC 1.0][spec]

[↑ Volver al índice](#índice)

### 2. Desde corrutinas: estilo directo

`R2dbc.kt` envuelve la SPI con kotlinx-coroutines-reactive (`03-reactive/bridges`): `awaitSingle()` para un valor,
`asFlow()` para muchos. Con eso el repositorio se lee como el de JDBC, pero con `suspend`:

| JDBC (`jdbc/LedgerRepository`) | R2DBC (`R2dbcLedgerRepository`) |
|---|---|
| `Connection`, `PreparedStatement` | `ConnectionFactory`, `Statement` (`Publisher`) |
| `conn.inTransaction { }` | `db.inTransaction { }` (`suspend`) |
| `List<MovementRow>` | `Flow<MovementRow>` (`movements`) |
| `RETURN_GENERATED_KEYS` | `returnGeneratedValues("id")` |
| HikariCP (o ninguno) | r2dbc-pool (`R2dbcConfig.pool`) |

`useConnection` cierra la conexión (la devuelve al pool) en un `finally` con `NonCancellable`, para que una
cancelación no la deje tomada. → [kotlinx-coroutines-reactive][kx-reactive]

[↑ Volver al índice](#índice)

### 3. Los marcadores de parámetros

JDBC usa siempre `?`. R2DBC deja que cada driver use el suyo: `$1, $2…` en PostgreSQL y H2, `?` en MySQL. Por eso
`R2dbcDialect` tiene `p(index)` además del DDL, y el repositorio arma el SQL con `${p(1)}`. La ligadura por posición
(`bind(0, valor)`) es igual en los tres (`bindAll`). Es el tipo de diferencia que en `jdbc` no existía y aquí rompe al
cambiar de motor (prueba `batch insert and queries` en los tres).

[↑ Volver al índice](#índice)

### 4. La transacción vive en la conexión

En JDBC con Spring, `@Transactional` guarda la conexión en un `ThreadLocal`: la transacción "sigue al hilo". En código
reactivo no hay un hilo fijo, así que la transacción vive en la **conexión**: `inTransaction` abre una, corre el bloque
con esa conexión como receptor (todas las sentencias por ahí) y hace `commit` o `rollback`. Otra conexión del pool no ve
lo que todavía no se confirmó (prueba `the transaction lives in the connection …`). Spring Data R2DBC hace lo mismo pero
la pone en el contexto de Reactor o de la corrutina (`09 · springdata`). Mezclar R2DBC y JDBC en una transacción no se
puede: son conexiones distintas. → [Spring Framework: R2DBC][spring-r2dbc]

[↑ Volver al índice](#índice)

### 5. `Flow` de filas y la conexión ocupada

`queryFlow` devuelve un `Flow` **frío**: no toca la base hasta que alguien colecta, y cada colección vuelve a consultar
(prueba `a flow is cold …`). Por dentro usa `Flux.usingWhen`, que toma la conexión al suscribirse y la devuelve al
terminar, al fallar **o al cancelar**. Esto importa: un `Flux` de filas sin consumir mantiene la conexión ocupada. La
prueba `cancelling a flow gives the connection back to the pool` hace tres `first()` seguidos con un pool de dos
conexiones: si la cancelación no la liberara, el pool se agotaría. → [`Flux.usingWhen`][flux]

[↑ Volver al índice](#índice)

### 6. Lo que R2DBC no es

- **No es JPA**: no hay carga perezosa, ni cascadas, ni contexto de persistencia; es SQL con otra forma de esperar.
- **No es más rápido por sí solo**: una consulta tarda lo que tarda la base.
- **Los drivers no soportan todo igual**: generados, lotes, tipos (`returnGeneratedValues` en MySQL usa el id de la
  sesión; en PostgreSQL agrega `RETURNING`).
- **Frente a hilos virtuales (JDK 21)**: JDBC bloqueante sobre hilos virtuales ya es barato (`02-coroutines/loom`).
  R2DBC gana con mucha concurrencia, *streaming* largo o una pila que ya es reactiva (WebFlux, `13-spring-api`). Si no,
  suele ser más complejo sin ganar nada. → [JEP 444: Virtual Threads][jep444]

[↑ Volver al índice](#índice)

### 7. Los drivers

H2 (r2dbc-h2) corre en memoria y sin Docker, para que las pruebas pasen siempre; PostgreSQL (r2dbc-postgresql, del
proyecto pgjdbc) y MySQL (r2dbc-mysql de io.asyncer, el driver mantenido para MySQL) usan los mismos compose de
`docker/` que `jdbc`, con las variables `PG_R2DBC_URL`/`MYSQL_R2DBC_URL` y los mismos usuarios. Netty avisa en macOS
que no encuentra su resolvedor DNS nativo; `simplelogger.properties` lo silencia (las bases están en `localhost`). →
[r2dbc-pool][pool], [r2dbc-postgresql][pg], [r2dbc-mysql][mysql], [r2dbc-h2][h2]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 04-data run -Plesson=r2dbc                  # H2 en memoria
./gradlew -p 04-data run -Plesson=r2dbc --args=postgres  # o mysql: con su docker compose arriba
./gradlew -p 04-data test --tests '*.r2dbc.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `R2dbc.kt`: la configuración del pool y los puentes (`useConnection`, `inTransaction`, `queryFlow`, `update`).
2. `Dialects.kt`: el DDL y el marcador de cada motor.
3. `R2dbcLedgerRepository.kt` al lado de `jdbc/LedgerRepository.kt`: la misma lógica, otra forma de esperar.
4. `R2dbcLedgerContract.kt` (y `R2dbcLedgerTests.kt`, una subclase por motor) y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `R2dbc.kt` | La SPI desde corrutinas: pool, conexión que siempre se cierra, transacción en la conexión, `Flow` que libera al cancelar | `R2dbcConfig`, `isReachable`, `useConnection`, `inTransaction`, `bindAll`, `update`, `queryList`, `queryFlow`, `value` | `R2dbcLedgerContract` (todas) |
| `Dialects.kt` | DDL y marcadores por motor | `R2dbcDialect`, `H2R2dbc`, `PostgresR2dbc`, `MySqlR2dbc`, `h2Config`, `postgresR2dbcConfig`, `mysqlR2dbcConfig` | `H2R2dbcLedgerTest`, `PostgresR2dbcLedgerTest`, `MySqlR2dbcLedgerTest` |
| `R2dbcLedgerRepository.kt` | El ledger con `suspend` y `Flow` | `recreateSchema`, `openAccounts`, `findAccount`, `accounts`, `totalBalance`, `transfer`, `movements`, `unbalancedEntries` | `R2dbcLedgerContract` (`transfer returns the generated entry id …`, `a transfer without funds rolls back …`, `a repeated idempotency key …`, `cancelling a flow …`, `the transaction lives in the connection …`, `a flow is cold …`) |
| `Main.kt` | El recorrido en el motor elegido | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Especificación R2DBC 1.0][spec] y [r2dbc.io][r2dbc-io]: la SPI, transacciones, `Statement` y `Result`.
- [Spring Framework: R2DBC][spring-r2dbc]: `DatabaseClient` y las transacciones reactivas (lo que usa `09-spring`).
- [kotlinx-coroutines-reactive][kx-reactive]: `awaitSingle`, `asFlow` y la cancelación entre los dos mundos.
- [`Flux.usingWhen`][flux] (Reactor): recursos asíncronos que se liberan al cancelar.
- [JEP 444: Virtual Threads][jep444]: la alternativa sin reescribir.

**Lecturas**

- Los drivers: [r2dbc-pool][pool], [r2dbc-postgresql][pg], [r2dbc-mysql][mysql] y [r2dbc-h2][h2] (sus README dicen
  qué soporta cada uno).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 30 pruebas (10 × 3 motores; H2 sin Docker); 40 ejercicios más el ⚡ (6 🎤; B6, tanda 1); 0
  resueltos en `practice/`.
- **Falta:** nada de esta lección; `exposed` y `jooq` ya existen (B8), así que el ⚡ de los cinco accesos se puede hacer.

[spec]: https://r2dbc.io/spec/1.0.0.RELEASE/spec/html/
[r2dbc-io]: https://r2dbc.io/
[spring-r2dbc]: https://docs.spring.io/spring-framework/reference/data-access/r2dbc.html
[kx-reactive]: https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-reactive/
[flux]: https://projectreactor.io/docs/core/release/api/reactor/core/publisher/Flux.html
[jep444]: https://openjdk.org/jeps/444
[pool]: https://github.com/r2dbc/r2dbc-pool
[pg]: https://github.com/pgjdbc/r2dbc-postgresql
[mysql]: https://github.com/asyncer-io/r2dbc-mysql
[h2]: https://github.com/r2dbc/r2dbc-h2

[↑ Volver al índice](#índice)
