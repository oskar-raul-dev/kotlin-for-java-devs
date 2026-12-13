# 01 · `mvc` — La API de transferencias con Spring MVC, JPA, seguridad y caché

<!-- toc -->
## Índice

- [01 · `mvc` — La API de transferencias con Spring MVC, JPA, seguridad y caché](#01--mvc--la-api-de-transferencias-con-spring-mvc-jpa-seguridad-y-caché)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Un contrato, dos sabores](#1-un-contrato-dos-sabores)
    - [2. Seguridad: un *resource server* que emite sus propios tokens](#2-seguridad-un-resource-server-que-emite-sus-propios-tokens)
    - [3. Flyway manda; Hibernate valida](#3-flyway-manda-hibernate-valida)
    - [4. Idempotencia en la base](#4-idempotencia-en-la-base)
    - [5. Reintentos y circuit breaker en capas](#5-reintentos-y-circuit-breaker-en-capas)
    - [6. Dos cachés con dos dueños](#6-dos-cachés-con-dos-dueños)
    - [7. Pruebas con contenedores reales](#7-pruebas-con-contenedores-reales)
    - [8. Documentación y observabilidad](#8-documentación-y-observabilidad)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `13-spring-api` (módulos `contract` y `mvc`; Spring Boot 4.2) · **Paquete:** `dev.raul.oskar.learning.kotlin.mvc` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#13--mvc--la-api-de-transferencias-con-spring-mvc-jpa-seguridad-y-caché) · [ejercicios](../../../13-spring-api/mvc/src/main/kotlin/dev/raul/oskar/learning/kotlin/mvc/Exercises.md) · [código](../../../13-spring-api/mvc/src/main/kotlin/dev/raul/oskar/learning/kotlin/mvc/) · [pruebas](../../../13-spring-api/mvc/src/test/kotlin/dev/raul/oskar/learning/kotlin/mvc/) · [contrato](../../../13-spring-api/contract/src/main/kotlin/dev/raul/oskar/learning/kotlin/contract/TransferApiContract.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A llevar la API de `09 · boot` a algo que se pueda poner en producción: persistencia versionada con Flyway, seguridad
con JWT, documentación con springdoc, Actuator, configuración tipada, idempotencia en la base, reintentos y circuit
breaker contra un proveedor externo, y caché en dos niveles (EhCache 3 local y Valkey distribuida). Todo probado contra
PostgreSQL y Valkey reales en Testcontainers y con un **contrato** que también pasa el sabor `reactive`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Un contrato, dos sabores

`contract` es un módulo con una sola clase abstracta, `TransferApiContract`: once pruebas escritas solo con HTTP
(`WebTestClient` contra un puerto real), que no saben nada de MVC, WebFlux, JPA ni R2DBC. Cada sabor la hereda
(`MvcContractTest`), arranca su app en un puerto aleatorio y dice cómo volver al estado inicial (`resetState`). Las
pruebas van en `src/main` del módulo para que otros las usen como dependencia de pruebas. Si un sabor cambia una
respuesta, falla el contrato; si se agrega un caso al contrato, los dos sabores tienen que cumplirlo.

[↑ Volver al índice](#índice)

### 2. Seguridad: un *resource server* que emite sus propios tokens

`SecurityConfig` usa el DSL de Kotlin de Spring Security (`http { authorizeHttpRequests { … }; oauth2ResourceServer {
jwt { } } }`): sin sesión, sin CSRF (no hay cookies), JWT firmado con HMAC (`NimbusJwtDecoder.withSecretKey`). La
propia API emite los tokens en `POST /auth/token` (`TokenController`, con `JwtEncoder`), así no hace falta un servidor de
autorización aparte (lo real es uno aparte, con RSA: ejercicio 38). Lo público es el token, `health` y la documentación;
el resto de Actuator pide el *scope* `ops` (el *claim* `scope` se convierte en la autoridad `SCOPE_ops`). Exponer
Actuator sin seguridad publica el entorno y la configuración. → [Resource server con JWT][rs-jwt], [Spring Security en
Kotlin][security-kotlin]

[↑ Volver al índice](#índice)

### 3. Flyway manda; Hibernate valida

El esquema lo crean las migraciones (`V1__ledger.sql`, `V2__seed.sql`) y Hibernate solo lo valida (`ddl-auto:
validate`): una entidad que no coincide con la base no deja arrancar, y eso es lo que se quiere. Medido en el primer
arranque: la columna `currency CHAR(3)` frente a un `String` en la entidad da "wrong column type encountered in column
[currency] … found [bpchar], but expecting [char(3) (Types#VARCHAR)]"; la lección usa `VARCHAR(3)` (o se anotaría el
campo con `@JdbcTypeCode(SqlTypes.CHAR)`). → [Inicialización de la base con Flyway][flyway]

[↑ Volver al índice](#índice)

### 4. Idempotencia en la base

`journal_entry.idempotency_key` es `UNIQUE` y se guarda con la huella del cuerpo (`TransferCommand.hash`). La misma
clave con la misma huella devuelve el asiento original (la misma respuesta, sin mover saldos otra vez); con otra huella,
422 `idempotency-key-reused`; sin clave, 400 (`@RequestHeader` obligatorio). Dos peticiones simultáneas con la misma
clave chocan en el `UNIQUE`: `TransferFacade` reintenta (con `@Retryable` del núcleo de Spring 7) y el segundo intento
encuentra el asiento del primero. El reintento envuelve a la transacción **entera**: un reintento dentro de una
transacción ya fallida repetiría sobre un estado roto.

[↑ Volver al índice](#índice)

### 5. Reintentos y circuit breaker en capas

El proveedor de tipos de cambio se llama a través de tres beans (la caché, el reintento y el breaker funcionan por
proxy, así que cada uno es un bean aparte):

1. `FxService` con `@Cacheable` en Valkey;
2. `ResilientFx` con `@CircuitBreaker(name = "fx")` de Resilience4j (anotaciones con AOP: `spring-boot-starter-aspectj`);
3. `RetryingFx` con `@Retryable` del núcleo de Spring 7 (`maxRetries = 3`).

El proveedor falso (`FakeFxProvider`, un bean condicional con `@ConditionalOnProperty`; el real es `HttpFxProvider` con
`RestClient`) falla a pedido: dos fallas se absorben con reintentos (tres llamadas, prueba `retries absorb transient
provider failures`); fallas continuas abren el breaker después de cuatro llamadas fallidas, y abierto **ni siquiera
llama** al proveedor (prueba `the circuit breaker opens …`). Agotado o abierto, la API responde 503 `fx-unavailable`.
→ [Circuit breaker de Resilience4j][r4j-cb], [resiliencia en Spring Framework][spring-resilience]

[↑ Volver al índice](#índice)

### 6. Dos cachés con dos dueños

- **EhCache 3 por JCache, local:** las cuentas (`AccountQueries.find`), con TTL corto y dos niveles (`ehcache.xml`):
  *heap* (rápido, chico) y *off-heap* (memoria directa, fuera del GC). El nivel off-heap guarda bytes, así que el valor
  tiene que ser `Serializable`: se cachea `AccountDto`, nunca la entidad (una entidad administrada está ligada a su
  sesión). Una transferencia saca las dos cuentas de la caché (`@CacheEvict`). La segunda lectura no va a la base
  (prueba `the local cache is EhCache through JCache …`, contada con las estadísticas de Hibernate).
- **Valkey, distribuida:** las tasas, compartidas entre instancias, con TTL (`RedisCacheManager`). Valkey es el fork
  abierto de Redis y habla su protocolo, así que se usa con Spring Data Redis (Lettuce). Solo se cachean las respuestas
  buenas.

Cada `@Cacheable` dice su `cacheManager`. Como `@Transactional`, `@Cacheable` en una llamada desde la misma clase no pasa
por el proxy y no cachea. → [Abstracción de caché][cache], [Caché en Spring Boot][boot-cache], [EhCache y JCache][ehcache-107],
[niveles de EhCache][ehcache-tiering]

[↑ Volver al índice](#índice)

### 7. Pruebas con contenedores reales

`Containers` declara PostgreSQL y Valkey como beans de Testcontainers con `@ServiceConnection` (Valkey como servicio
"redis"). Dos lecciones medidas al armarlo: sin una estrategia de espera, el contenedor de Valkey se daba por listo al
abrir el puerto, antes de aceptar comandos, y las primeras operaciones fallaban de vez en cuando (se espera el log
"Ready to accept connections"); y la caché distribuida no siempre mostraba al instante la escritura recién hecha, así
que la prueba espera a ver la clave antes de comprobar el acierto. Las pruebas propias del sabor (`MvcBehaviourTest`)
cubren lo que el contrato no ve por HTTP: aciertos de caché, la clave en Valkey, reintentos y el breaker. → [Testcontainers
en Spring Boot][boot-tc]

[↑ Volver al índice](#índice)

### 8. Documentación y observabilidad

springdoc genera `/v3/api-docs` y `/swagger-ui.html` desde los controladores (el contrato comprueba que `/transfers`
está documentado). Actuator expone `health` (público, sin detalles) y, para `ops`, `metrics`, `caches`, `env` y
`circuitbreakers`. → [springdoc-openapi][springdoc], [Actuator][actuator]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
docker compose -f docker/postgres/compose.yaml up -d --wait
docker compose -f docker/valkey/compose.yaml up -d --wait
./gradlew -p 13-spring-api :mvc:bootRun                   # puerto 8080; Swagger UI en /swagger-ui.html
./gradlew -p 13-spring-api :mvc:test                      # Testcontainers: no necesita los compose (sí Docker)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `contract/.../TransferApiContract.kt`: lo que la API promete.
2. `application.yml`, `BankProperties.kt` y las migraciones de `db/migration`.
3. `Security.kt`, `Controllers.kt` y `Errors.kt`.
4. `Transfers.kt` (idempotencia y reintento) y `Ledger.kt`.
5. `Fx.kt` (las tres capas) y `Config.kt` con `ehcache.xml` (las dos cachés).
6. Las pruebas: `Containers.kt`, `MvcContractTest.kt` y `MvcBehaviourTest.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `contract/TransferApiContract.kt` | El contrato HTTP de los dos sabores | `TransferApiContract` | `MvcContractTest` (11 pruebas) |
| `Security.kt` | Resource server JWT HMAC, emisión de tokens, reglas por *scope* | `SecurityConfig`, `TokenController` | `MvcContractTest` (`a known user gets a token …`, `the API needs a token`, `health and the OpenAPI document are public`) |
| `Transfers.kt` | Idempotencia con huella, transacción, reintento que envuelve la transacción | `TransferCommand`, `AccountQueries`, `TransferService`, `TransferFacade` | `MvcContractTest` (`the same idempotency key replays …`, `the same key with another body …`, `a transfer without an idempotency key …`) |
| `Fx.kt` | Proveedores condicionales, reintentos, circuit breaker y caché en Valkey | `FxProvider`, `FakeFxProvider`, `HttpFxProvider`, `RetryingFx`, `ResilientFx`, `FxService` | `MvcBehaviourTest` (`retries absorb …`, `the circuit breaker opens …`, `fx rates are cached in Valkey …`) |
| `Config.kt`, `ehcache.xml` | EhCache 3 por JCache (heap + off-heap) y `RedisCacheManager` | `CacheConfig`, `LOCAL_CACHE`, `REDIS_CACHE` | `MvcBehaviourTest` (`the local cache is EhCache …`) |
| `Errors.kt` | Errores de dominio y de la petición como `ProblemDetail` | `BankException`, `FxUnavailable`, `ProblemHandler` | `MvcContractTest` (`insufficient funds …`, `an invalid transfer …`) |
| `Ledger.kt`, `db/migration` | Entidades validadas contra Flyway | `Account`, `JournalEntry`, `AccountDto`, `TransferDto` | `MvcContractTest` (`a transfer returns 201 …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Resource server con JWT][rs-jwt] y [Spring Security en Kotlin][security-kotlin].
- [Abstracción de caché de Spring][cache], [caché en Spring Boot][boot-cache], [EhCache 3 y JCache][ehcache-107],
  [niveles de EhCache][ehcache-tiering] y [Spring Data Redis][data-redis].
- [Resiliencia en Spring Framework][spring-resilience] (`@Retryable`) y [circuit breaker de Resilience4j][r4j-cb].
- [Inicialización de la base con Flyway][flyway], [Actuator][actuator], [springdoc-openapi][springdoc] y
  [Testcontainers en Spring Boot][boot-tc].

**Lecturas**

- [Valkey][valkey]: el proyecto, compatible con el protocolo de Redis.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 16 pruebas (11 del contrato y 5 propias) contra PostgreSQL y Valkey en Testcontainers; 40
  ejercicios más el ⚡ (6 🎤; B6′); 0 resueltos en `practice/`.
- **Falta:** nada de B6′.

[rs-jwt]: https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
[security-kotlin]: https://docs.spring.io/spring-security/reference/servlet/configuration/kotlin.html
[cache]: https://docs.spring.io/spring-framework/reference/integration/cache.html
[boot-cache]: https://docs.spring.io/spring-boot/reference/io/caching.html
[ehcache-107]: https://www.ehcache.org/documentation/3.10/107.html
[ehcache-tiering]: https://www.ehcache.org/documentation/3.10/tiering.html
[data-redis]: https://docs.spring.io/spring-data/redis/reference/
[spring-resilience]: https://docs.spring.io/spring-framework/reference/core/resilience.html
[r4j-cb]: https://resilience4j.readme.io/docs/circuitbreaker
[flyway]: https://docs.spring.io/spring-boot/how-to/data-initialization.html
[actuator]: https://docs.spring.io/spring-boot/reference/actuator/index.html
[springdoc]: https://springdoc.org/
[boot-tc]: https://docs.spring.io/spring-boot/reference/testing/testcontainers.html
[valkey]: https://valkey.io/

[↑ Volver al índice](#índice)
