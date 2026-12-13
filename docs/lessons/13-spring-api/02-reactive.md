# 02 · `reactive` — La misma API con WebFlux, corrutinas, R2DBC y caché asíncrona

<!-- toc -->
## Índice

- [02 · `reactive` — La misma API con WebFlux, corrutinas, R2DBC y caché asíncrona](#02--reactive--la-misma-api-con-webflux-corrutinas-r2dbc-y-caché-asíncrona)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Lo que cambia y lo que no](#1-lo-que-cambia-y-lo-que-no)
    - [2. R2DBC: filas, no entidades](#2-r2dbc-filas-no-entidades)
    - [3. La trampa de `@Version` con `Long`](#3-la-trampa-de-version-con-long)
    - [4. Caché asíncrona para funciones `suspend`](#4-caché-asíncrona-para-funciones-suspend)
    - [5. `@Retryable` no entiende `suspend` (medido)](#5-retryable-no-entiende-suspend-medido)
    - [6. Seguridad reactiva](#6-seguridad-reactiva)
    - [7. La comparación](#7-la-comparación)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `13-spring-api` (módulos `contract` y `reactive`; Spring Boot 4.2, WebFlux sobre Netty) · **Paquete:** `dev.raul.oskar.learning.kotlin.reactive` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#13--reactive--la-misma-api-con-webflux-corrutinas-r2dbc-y-caché-asíncrona) · [ejercicios](../../../13-spring-api/reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/reactive/Exercises.md) · [código](../../../13-spring-api/reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/reactive/) · [pruebas](../../../13-spring-api/reactive/src/test/kotlin/dev/raul/oskar/learning/kotlin/reactive/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir la misma API de transferencias de punta a punta sin bloquear (WebFlux, `suspend`, Spring Data R2DBC, Valkey
reactivo), con el mismo contrato que `mvc`, y a ver qué piezas cambian, cuáles no y qué no funciona igual. La
comparación con medición (la prueba de carga) es el ⚡. Requiere `09 · webflux` y `04 · r2dbc`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Lo que cambia y lo que no

El contrato es el mismo y pasa igual (`ReactiveContractTest`). Lo que cambia, pieza por pieza:

| Pieza | `mvc` | `reactive` |
|---|---|---|
| Web | `@RestController` | `@RestController` con `suspend` y una ruta `coRouter` (`FxRoutes`) |
| Datos | Spring Data JPA (entidades) | Spring Data R2DBC (`CoroutineCrudRepository`, filas) |
| Migraciones | Flyway con el `DataSource` | Flyway por JDBC (otra URL), la app por R2DBC |
| Seguridad | `SecurityFilterChain` | `SecurityWebFilterChain` (`@EnableWebFluxSecurity`) |
| Caché local | EhCache 3 por JCache | Caffeine en modo asíncrono |
| Caché distribuida | `RedisCacheManager` | `ReactiveStringRedisTemplate` (Lettuce reactivo) |
| Reintentos | `@Retryable` del núcleo | A mano con `delay` (ver el punto 5) |
| Circuit breaker | `@CircuitBreaker` (AOP) | `executeSuspendFunction` (resilience4j-kotlin) |

→ [Spring Data R2DBC][data-r2dbc], [resource server reactivo][rs-reactive]

[↑ Volver al índice](#índice)

### 2. R2DBC: filas, no entidades

Spring Data R2DBC no tiene carga perezosa, ni cascadas, ni *dirty checking*: cada cambio es un `save` explícito, y una
`data class` sirve como fila (no hay proxies). La transacción funciona con `@Transactional` sobre un `suspend`: la
conexión viaja en el contexto (de Reactor y de la corrutina), no en el hilo (`04 · r2dbc`). Flyway no habla R2DBC, así
que migra por JDBC con `spring.flyway.url` y la app usa `spring.r2dbc.url`; en las pruebas, `@ServiceConnection` arma las
dos conexiones desde el contenedor, para lo que hace falta el módulo `testcontainers-r2dbc` (medido: sin él, la prueba
no arranca por la clase `R2DBCDatabaseContainer` que falta).

[↑ Volver al índice](#índice)

### 3. La trampa de `@Version` con `Long`

Medido en la primera corrida del contrato: con `@Version val version: Long`, cada transferencia daba 500 por
`DuplicateKeyException` en `account_pkey`. Un `Long` de Kotlin no nulo es un `long` primitivo en la JVM, y para Spring
Data una versión primitiva en `0` significa "entidad nueva", así que `save()` hacía un `INSERT` de una cuenta que ya
existía (las de la semilla tienen versión 0). Con `Long?`, solo `null` es nueva y `save()` hace el `UPDATE` con su
control de versión. Es una trampa propia de Kotlin: en Java, el que escribe `Long` (envoltorio) no la ve.

[↑ Volver al índice](#índice)

### 4. Caché asíncrona para funciones `suspend`

`@Cacheable` sobre un `suspend fun` (o un método que devuelve `Mono`) tiene que guardar **el resultado cuando llega**, no
la corrutina: por eso el `CaffeineCacheManager` está en modo asíncrono (`setAsyncCacheMode(true)`, `CacheConfig`). La
prueba `Cacheable on a suspend function caches the value in async Caffeine` comprueba el acierto con las estadísticas de
Caffeine y que lo guardado es el `AccountDto`. Otro detalle medido: `nativeCache` de esa caché es una vista síncrona;
la asíncrona se pide con `CaffeineCache.asyncCache`. Las tasas van a Valkey con `ReactiveStringRedisTemplate` (lectura,
escritura y TTL sin bloquear). → [Abstracción de caché][cache], [Caffeine][caffeine]

[↑ Volver al índice](#índice)

### 5. `@Retryable` no entiende `suspend` (medido)

El interceptor de `@Retryable` del núcleo de Spring 7.1 soporta tipos reactivos (`Mono`/`Flux`, por su registro de
adaptadores), pero sobre una función `suspend` **no reintentó**: una sola llamada y la excepción salió (prueba `the core
Retryable on a suspend function`, con `RetryProbe`). Por eso `RetryingFx` y `TransferFacade` reintentan a mano, con
`delay` (que suspende y no bloquea el *event loop*). Las anotaciones de Resilience4j tampoco entienden `suspend`: el
circuit breaker se aplica con la extensión de corrutinas `executeSuspendFunction` (prueba `the circuit breaker wraps a
suspend function and opens`). → [resiliencia en Spring Framework][spring-resilience], [Resilience4j][r4j]

[↑ Volver al índice](#índice)

### 6. Seguridad reactiva

`SecurityWebFilterChain` con el DSL de Kotlin (`http { authorizeExchange { … }; oauth2ResourceServer { jwt { } } }`) y
`NimbusReactiveJwtDecoder`. El contexto de seguridad no está en un `ThreadLocal` sino en el contexto de Reactor: se lee
con `ReactiveSecurityContextHolder`. Las reglas y los tokens son los mismos que en `mvc`. El manejo de errores también
cambia de clase: el `ResponseEntityExceptionHandler` reactivo es otro, y una cabecera obligatoria que falta llega como
`MissingRequestValueException` a su propio método (`handleMissingRequestValueException`), no al de su clase madre
(medido: sobrescribir `handleServerWebInputException` no la atrapaba).

[↑ Volver al índice](#índice)

### 7. La comparación

Con la misma API y el mismo contrato, la pregunta "¿reactivo o MVC?" se puede responder con datos: el ⚡ pide una prueba
de carga (1 000 clientes concurrentes, latencia de base simulada) contra los dos sabores, con *throughput*, p99 e hilos
usados. La expectativa razonable (que hay que medir, no suponer): con mucha espera de I/O, el sabor reactivo usa muchos
menos hilos; con hilos virtuales, `mvc` se le acerca con un código más simple.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
docker compose -f docker/postgres/compose.yaml up -d --wait
docker compose -f docker/valkey/compose.yaml up -d --wait
./gradlew -p 13-spring-api :reactive:bootRun              # Netty, puerto 8080
./gradlew -p 13-spring-api :reactive:test                 # Testcontainers: necesita Docker
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Ledger.kt` (con el KDoc de `@Version Long?`) y `application.yml` (R2DBC y Flyway por separado).
2. `Transfers.kt`: caché asíncrona, transacción en un `suspend`, reintento a mano.
3. `Fx.kt`: reintentos, `RetryProbe`, circuit breaker con `executeSuspendFunction` y Valkey reactivo.
4. `Security.kt`, `Routes.kt` (controladores y `coRouter`) y `Errors.kt` (el handler reactivo).
5. Las pruebas: `ReactiveContractTest.kt` y `ReactiveBehaviourTest.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Ledger.kt` | Filas de R2DBC, `@Version Long?`, repositorios con corrutinas | `Account`, `JournalEntry`, `AccountRepository`, `JournalEntryRepository` | `ReactiveContractTest` (`a transfer returns 201 …`) |
| `Transfers.kt` | Caché asíncrona, transacción en `suspend`, reintento a mano | `AccountQueries`, `TransferService`, `TransferFacade` | `ReactiveBehaviourTest` (`Cacheable on a suspend function …`), `ReactiveContractTest` (idempotencia) |
| `Fx.kt` | Reintentos, `@Retryable` medido, breaker para `suspend`, Valkey reactivo | `FakeFxProvider`, `RetryingFx`, `RetryProbe`, `FxService` | `ReactiveBehaviourTest` (`fx rates are cached in Valkey …`, `the circuit breaker wraps …`, `the core Retryable on a suspend function`) |
| `Config.kt` | Caffeine en modo asíncrono | `CacheConfig` | `ReactiveBehaviourTest` |
| `Security.kt` | `SecurityWebFilterChain`, decodificador reactivo, emisión de tokens | `SecurityConfig`, `TokenController` | `ReactiveContractTest` (`a known user gets a token …`, `the API needs a token`) |
| `Routes.kt`, `Errors.kt` | Controladores `suspend`, `coRouter`, errores con el handler reactivo | `BankController`, `FxRoutes`, `ProblemHandler` | `ReactiveContractTest` (`a transfer without an idempotency key …`, `an invalid transfer …`, `fx rates survive …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Spring Data R2DBC][data-r2dbc] y [resource server reactivo con JWT][rs-reactive].
- [Abstracción de caché][cache] (cachés asíncronas) y [Caffeine][caffeine].
- [Resiliencia en Spring Framework][spring-resilience] y [Resilience4j][r4j] (el módulo de Kotlin).
- [Spring Data Redis][data-redis] (`ReactiveRedisTemplate`).

**Lecturas**

- En este repo: `09 · webflux` (WebFlux con corrutinas) y `04 · r2dbc` (R2DBC sin Spring).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 15 pruebas (11 del contrato y 4 propias) contra PostgreSQL y Valkey en Testcontainers; 40
  ejercicios más el ⚡ (6 🎤; B6′); 0 resueltos en `practice/`.
- **Falta:** la prueba de carga frente a `mvc` es el ⚡ (para resolver).

[data-r2dbc]: https://docs.spring.io/spring-data/relational/reference/r2dbc.html
[rs-reactive]: https://docs.spring.io/spring-security/reference/reactive/oauth2/resource-server/jwt.html
[cache]: https://docs.spring.io/spring-framework/reference/integration/cache.html
[caffeine]: https://github.com/ben-manes/caffeine/wiki
[spring-resilience]: https://docs.spring.io/spring-framework/reference/core/resilience.html
[r4j]: https://github.com/resilience4j/resilience4j
[data-redis]: https://docs.spring.io/spring-data/redis/reference/

[↑ Volver al índice](#índice)
