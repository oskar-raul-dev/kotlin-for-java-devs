# Ejercicios: la API de transferencias en Spring MVC (seguridad, caché, reintentos, contenedores)

<!-- toc -->
## Índice

- [Ejercicios: la API de transferencias en Spring MVC (seguridad, caché, reintentos, contenedores)](#ejercicios-la-api-de-transferencias-en-spring-mvc-seguridad-caché-reintentos-contenedores)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Sabor:** `mvc` (`13-spring-api/mvc`) · **Dónde se resuelven:** `mvc/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../mvc/practice/ExNN<Nombre>Test.kt`, dentro del módulo · **Correr:**
> `./gradlew -p 13-spring-api :mvc:test --tests '*.mvc.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra el sabor.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa la API del sabor
> (`TransferFacade`, `TransferService`, `AccountQueries`, `FxService`, `ResilientFx`, `RetryingFx`, `FakeFxProvider`,
> `SecurityConfig`, `TokenController`, `ProblemHandler`, `CacheConfig`) y prueba con `@Import(Containers::class)`
> (PostgreSQL y Valkey en Testcontainers; sin Docker, SKIPPED). Lo que cambie la API pública tiene que seguir pasando el
> contrato de `contract` (`MvcContractTest`). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo protegerías esta API?** Una respuesta con pruebas.
- Firma: pruebas de las reglas de `SecurityConfig`: público (`/auth/token`, `health`, documentación), autenticado (lo
  demás) y *scope* `ops` (Actuator)
- Casos: un token `client` no entra a `/actuator/env` (403) y uno `ops` sí. Responde en un comentario: JWT corto,
  HTTPS, *scopes* por endpoint, secretos fuera del código, Actuator cerrado.

**02 🟢 Un usuario nuevo.** En la configuración.
- Firma: un usuario `auditor` con *scope* `ops` en un perfil de prueba
- Casos: obtiene token y entra a `/actuator/caches`.

**03 🟢 La expiración del token.** Medida.
- Firma: un `Clock` de prueba que avanza más que `token-minutes`
- Casos: el token emitido antes da 401 después.

**04 🟢 `@ConfigurationProperties` validadas.** Un secreto corto.
- Firma: `bank.security.jwt-secret` de 10 caracteres en un `ApplicationContextRunner`
- Casos: la app no arranca (copia el mensaje de la validación).

**05 🟢 Un endpoint nuevo.** Los movimientos de una cuenta.
- Firma: `GET /accounts/{id}/entries` con una consulta derivada en `JournalEntryRepository`
- Casos: después de dos transferencias, dos asientos; protegido por token.

**06 🟢 La documentación.** springdoc.
- Firma: anotaciones `@Operation` y `@ApiResponse` (de swagger-annotations) en `BankController`
- Casos: `/v3/api-docs` trae la descripción y la respuesta 422 de `/transfers`.

**07 🟢 🎤 ¿Qué cachearías y dónde?** Con pruebas.
- Firma: una prueba que muestra qué hay en cada caché después de leer una cuenta y una tasa (EhCache local y Valkey)
- Casos: la cuenta en EhCache, la tasa en Valkey. Responde en un comentario: local para datos por instancia que cambian
  y se invalidan (cuentas, TTL corto); distribuida para datos compartidos y caros de obtener (tasas).

**08 🟢 Invalidación.** Después de una transferencia.
- Firma: leer las dos cuentas, transferir y volver a leer
- Casos: la segunda lectura trae el saldo nuevo (el `@CacheEvict`); comenta qué pasaría sin él.

**09 🟢 Actuator.** `health` con detalles para `ops`.
- Firma: `management.endpoint.health.show-details: when-authorized` con el rol adecuado
- Casos: anónimo ve solo `UP`; `ops` ve `db` y `redis`.

**10 🟢 Flyway.** Una migración nueva.
- Firma: `V3__entry_description.sql` que agrega una columna con valor por defecto, y el campo en la entidad
- Casos: la app arranca (`validate`); sin el campo en la entidad también (columnas de más no fallan: compruébalo).

**11 🟢 El `CHAR(3)` que no deja arrancar.** Medido.
- Firma: una copia de la migración con `CHAR(3)` en `currency` y la entidad con `String`
- Casos: copia el error de `validate`; arréglalo con `@JdbcTypeCode(SqlTypes.CHAR)` en vez de cambiar la columna.

**12 🟢 Métricas de caché.** Micrometer.
- Firma: `management.metrics` de las cachés y una prueba que lee `cache.gets` con `result=hit`
- Casos: después de dos lecturas de una cuenta, un acierto.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo reintentas sin duplicar una transferencia?** Con pruebas.
- Firma: dos peticiones concurrentes con la misma clave de idempotencia (dos hilos contra el puerto de la prueba)
- Casos: un solo asiento y dos respuestas iguales. Responde en un comentario: la clave `UNIQUE` en la base, la huella
  del cuerpo y el reintento de `TransferFacade` que encuentra el asiento de la otra petición.

**14 🟡 La huella del cuerpo.** Bordes.
- Firma: pruebas de `TransferCommand.hash` con `100.0` y `100.00`, y con otra moneda
- Casos: los dos primeros dan la misma huella (la escala se normaliza); la moneda la cambia.

**15 🟡 `@Retryable` del núcleo.** Medir los intentos.
- Firma: un `RetryListener` (o un contador en el proveedor) y `provider.failNext(n)` para n = 0, 1, 2, 3, 4
- Casos: los intentos de cada caso; con 4 fallas se agota (`maxRetries = 3`).

**16 🟡 El circuit breaker y su estado.** Medio abierto.
- Firma: el breaker abierto, `wait-duration-in-open-state` corto en un perfil de prueba y la transición a `HALF_OPEN`
- Casos: en medio abierto, una llamada buena lo cierra; una mala lo vuelve a abrir.

**17 🟡 Un *fallback*.** Tasa de respaldo.
- Firma: `@CircuitBreaker(name = "fx", fallbackMethod = "lastKnown")` con la última tasa conocida (guardada en Valkey)
- Casos: con el proveedor caído y el breaker abierto, responde la última tasa con una marca de "vieja".

**18 🟡 El proveedor HTTP.** `bank.fx.mode: http`.
- Firma: una prueba con `MockRestServiceServer` (o un servidor de juguete en un puerto) para `HttpFxProvider`
- Casos: la tasa llega; un 500 se convierte en `FxUnavailable` y se reintenta.

**19 🟡 `@Cacheable` y la llamada interna.** La trampa.
- Firma: un método de `AccountQueries` que llama a `find` de la misma clase
- Casos: la segunda lectura va a la base (no pasa por el proxy); arréglalo moviendo el método a otro bean.

**20 🟡 🎤 ¿Por qué no cachear la entidad?** Medido.
- Firma: una copia que cachea `Account` (la entidad) en vez de `AccountDto`
- Casos: copia el error del nivel off-heap (no es serializable) o el comportamiento raro al modificarla fuera de la
  sesión. Responde en un comentario.

**21 🟡 EhCache: heap y off-heap.** Medido.
- Firma: 500 cuentas leídas con un heap de 100 entradas y off-heap de 8 MB
- Casos: las estadísticas de EhCache (JCache) muestran aciertos más allá de las 100 en heap.

**22 🟡 TTL en Valkey.** La tasa vence.
- Firma: `bank.fx.cache-ttl: 1s` en un perfil y una espera
- Casos: después del TTL, el proveedor se llama otra vez; `TTL fx::USD-EUR` en Valkey baja.

**23 🟡 Serialización de la caché distribuida.** JSON en vez de Java.
- Firma: el `RedisCacheManager` con un serializador JSON (de Jackson) para `FxDto`
- Casos: el valor en Valkey es legible (`GET` devuelve JSON); comenta qué se gana entre versiones de la app.

**24 🟡 Seguridad por método.** `@PreAuthorize`.
- Firma: `@EnableMethodSecurity` y `@PreAuthorize("hasAuthority('SCOPE_ops')")` en un servicio de ajustes manuales
- Casos: `client` 403, `ops` 200.

**25 🟡 El usuario en el asiento.** Auditoría.
- Firma: guardar el `sub` del JWT en `journal_entry` (migración nueva) leyéndolo del `SecurityContext`
- Casos: el asiento lleva `ana`.

**26 🟡 Errores de seguridad como `ProblemDetail`.** 401 y 403.
- Firma: un `AuthenticationEntryPoint` y un `AccessDeniedHandler` que responden `application/problem+json`
- Casos: sin token, 401 con `title`; sin *scope*, 403 con `title`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué cambiarías para tener varias instancias?** Diseño con prueba.
- Firma: dos contextos de la app en la misma prueba (dos puertos) contra la misma base y el mismo Valkey
- Casos: una transferencia en la instancia A invalida la cuenta en la caché local de B (o no: medilo y arreglalo con un
  evento por Valkey pub/sub). Responde en un comentario.

**28 🟠 Rotación de claves JWT.** Dos secretos.
- Firma: un `JwtDecoder` que acepta tokens firmados con la clave actual o con la anterior (`kid` en la cabecera)
- Casos: un token viejo sigue valiendo durante la rotación; uno con una clave desconocida, no.

**29 🟠 Límite de tasa por usuario.** `@ConcurrencyLimit` o un filtro.
- Firma: un límite de transferencias por minuto por `sub`, con el contador en Valkey
- Casos: la sexta transferencia del minuto da 429 con `ProblemDetail`.

**30 🟠 *Outbox* de transferencias.** Eventos sin perderlos.
- Firma: una tabla `outbox` escrita en la misma transacción que el asiento y un `@Scheduled` que la publica (en un log o
  en Valkey streams)
- Casos: una transferencia que falla no deja evento; los eventos salen en orden.

**31 🟠 Observabilidad.** Trazas.
- Firma: Micrometer Tracing con un `traceId` en los logs y en los `ProblemDetail`
- Casos: el `traceId` de la respuesta de error coincide con el del log capturado.

**32 🟠 Pruebas de carga del sabor.** Medidas.
- Firma: una prueba de carga (100 y 1 000 clientes concurrentes con hilos virtuales contra el puerto de la prueba) sobre
  `GET /accounts/{id}` y `POST /transfers`
- Casos: *throughput* y p99 en una tabla; anota cuántos hilos usa Tomcat. Base de la comparación con `reactive`.

**33 🟠 🎤 ¿MVC con hilos virtuales cambia algo?** Medido.
- Firma: la prueba del 32 con `spring.threads.virtual.enabled=true`
- Casos: la tabla con y sin hilos virtuales. Responde en un comentario.

**34 🟠 Migración de datos con Flyway.** Sin parar.
- Firma: una migración que agrega una columna `NOT NULL` en dos pasos (columna nullable + relleno + restricción)
- Casos: con datos existentes, las dos migraciones pasan; explica por qué no en una.

**35 🟠 El contrato con un caso nuevo.** Para los dos sabores.
- Firma: agrega a `TransferApiContract` (en una copia, o en el módulo si lo haces para los dos sabores) una prueba de
  `GET /accounts/{id}/entries`
- Casos: la implementas en `mvc` y la prueba pasa; en `reactive`, falla hasta implementarla.

**36 🟠 Seguridad del token endpoint.** Fuerza bruta.
- Firma: un bloqueo temporal tras 5 contraseñas malas por usuario (contador en Valkey con TTL)
- Casos: el sexto intento da 429 aunque la contraseña sea buena; después del TTL, vuelve a andar.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Conversión de moneda en la transferencia.** Con el proveedor.
- Firma: `POST /transfers` entre una cuenta USD y una EUR, con la tasa de `FxService` y un asiento de conversión
- Casos: los saldos con la tasa redondeada (`HALF_EVEN`); si el proveedor está caído, 503 y nada se mueve.

**38 🔴 Autorización real.** Un servidor de autorización.
- Firma: Spring Authorization Server en un módulo nuevo (o Keycloak en Testcontainers) emitiendo los tokens, y la API como
  *resource server* con RSA
- Casos: el contrato pasa con tokens del servidor nuevo; `POST /auth/token` desaparece (ajusta el contrato).

**39 🔴 Imagen nativa.** GraalVM.
- Firma: el sabor compilado como imagen nativa (`nativeCompile` de Spring Boot) con los *hints* que haga falta (EhCache,
  Resilience4j)
- Casos: arranca y responde; anota el tiempo de arranque y la memoria frente a la JVM.

**40 🔴 Caos.** Valkey y PostgreSQL que se caen.
- Firma: Toxiproxy en Testcontainers entre la app y Valkey/PostgreSQL
- Casos: con Valkey caído, las tasas siguen (sin caché, con el proveedor); con PostgreSQL lento, las transferencias
  responden con un error controlado dentro de un tiempo límite.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ La API de transferencias con idempotencia, seguridad y caché.** La API completa en verde con el contrato.
- Firma: el sabor `mvc` extendido con lo que le falte (movimientos de cuenta, errores de seguridad como `ProblemDetail`,
  métricas de caché) y `mvc/practice/Ex41ApiTest.kt` con las pruebas propias
- Reglas: nada cambia el contrato de `contract`; la idempotencia aguanta concurrencia; Actuator cerrado salvo `health`.
- **Se verifica con:** el contrato de `contract` en verde contra `mvc` con PostgreSQL y Valkey en Testcontainers, las
  estadísticas de la caché mostrando aciertos, y el circuit breaker abriéndose ante un proveedor caído.

[↑ Volver al índice](#índice)
