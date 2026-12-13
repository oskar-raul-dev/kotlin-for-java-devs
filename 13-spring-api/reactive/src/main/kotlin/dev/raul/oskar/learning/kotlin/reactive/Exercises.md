# Ejercicios: la API de transferencias reactiva (WebFlux, corrutinas, R2DBC, caché asíncrona)

<!-- toc -->
## Índice

- [Ejercicios: la API de transferencias reactiva (WebFlux, corrutinas, R2DBC, caché asíncrona)](#ejercicios-la-api-de-transferencias-reactiva-webflux-corrutinas-r2dbc-caché-asíncrona)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Sabor:** `reactive` (`13-spring-api/reactive`) · **Dónde se resuelven:** `reactive/practice/ExNN<Nombre>.kt` y su
> prueba en `src/test/kotlin/.../reactive/practice/ExNN<Nombre>Test.kt`, dentro del módulo · **Correr:**
> `./gradlew -p 13-spring-api :reactive:test --tests '*.reactive.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra el sabor.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa la API del sabor
> (`TransferFacade`, `TransferService`, `AccountQueries`, `FxService`, `RetryingFx`, `RetryProbe`, `FakeFxProvider`,
> `SecurityConfig`, `FxRoutes`, `CacheConfig`) y prueba con `@Import(Containers::class)` (PostgreSQL y Valkey en
> Testcontainers; sin Docker, SKIPPED) y `runBlocking` (los drivers no conocen el reloj virtual). Lo que cambie la API
> pública tiene que seguir pasando el contrato de `contract` (`ReactiveContractTest`). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cuándo vale la pena el sabor reactivo?** Una respuesta con pruebas.
- Firma: una prueba que comprueba que los handlers corren en el *event loop* (nombre del hilo) y que ninguna operación
  de la transferencia bloquea (BlockHound, si lo agregas: anótalo en `docs/Versions.md`)
- Casos: el hilo es de Netty. Responde en un comentario: con mucha concurrencia, conexiones lentas o *streaming*, y si
  toda la pila es reactiva (R2DBC, Valkey reactivo, `WebClient`); si no, MVC con hilos virtuales es más simple.

**02 🟢 `CoroutineCrudRepository`.** Una consulta derivada.
- Firma: `fun findByCurrency(currency: String): Flow<Account>` en `AccountRepository`
- Casos: dos cuentas en USD; comenta por qué devuelve `Flow` y no `List`.

**03 🟢 Un endpoint con `Flow`.** Las cuentas.
- Firma: `GET /accounts?currency=USD` que devuelve `Flow<AccountDto>`
- Casos: dos cuentas; protegido por token.

**04 🟢 `coRouter` con otra ruta.** Todas las tasas.
- Firma: `GET /fx` en `FxRoutes` con las dos tasas
- Casos: el JSON trae las dos; sin token, 401.

**05 🟢 `@Version` como `Long?`.** La trampa medida.
- Firma: una copia de `Account` con `@Version val version: Long` (no nullable) y un `save` de una cuenta de la semilla
- Casos: `DuplicateKeyException` (Spring Data la toma por nueva); explica por qué con `Long?` no pasa.

**06 🟢 `Persistable`.** Decidir qué es nuevo.
- Firma: una fila con id asignado que implementa `Persistable<String>` con `isNew()` propio
- Casos: `save` de una nueva hace INSERT y de una existente, UPDATE.

**07 🟢 🎤 ¿Por qué la caché tiene que ser asíncrona?** Medido.
- Firma: el `CacheManager` de Caffeine **sin** `setAsyncCacheMode(true)` y una lectura de `AccountQueries.find`
- Casos: copia lo que pasa (error o valor equivocado en la caché). Responde en un comentario: `@Cacheable` sobre un
  `suspend` (o un `Mono`) necesita guardar el resultado cuando llega, no la corrutina.

**08 🟢 Las estadísticas de Caffeine.** Aciertos y fallos.
- Firma: `(cache as CaffeineCache).asyncCache.synchronous().stats()` después de leer tres cuentas dos veces
- Casos: 3 aciertos y 3 fallos.

**09 🟢 Valkey reactivo.** Leer la tasa cacheada.
- Firma: una prueba que lee `fx::USD-EUR` con `ReactiveStringRedisTemplate` después de pedir la tasa
- Casos: `"0.9200"`; con `TTL`, menos de 60 s.

**10 🟢 El contexto de seguridad.** Quién soy.
- Firma: `GET /me` que lee el `sub` del token con `ReactiveSecurityContextHolder.getContext().awaitSingle()`
- Casos: `ana`; comenta por qué no hay `SecurityContextHolder` (un `ThreadLocal`) en WebFlux.

**11 🟢 Flyway por JDBC.** Medido.
- Firma: una prueba que comprueba que existe la tabla `flyway_schema_history` (con `DatabaseClient`)
- Casos: las dos migraciones aplicadas; comenta qué conexión usó Flyway y cuál usa la app.

**12 🟢 `@Retryable` sobre `suspend`.** La medición de la lección.
- Firma: la prueba `the core Retryable on a suspend function` y una variante con `fun failTwice(): Mono<String>`
- Casos: con `suspend`, una sola llamada (medido); con `Mono`, ¿reintenta? Mídelo y anótalo.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo viaja la transacción en R2DBC?** Con pruebas.
- Firma: una transferencia que falla después del primer `save` (lanza a propósito en una copia)
- Casos: se revierte entero. Responde en un comentario: `@Transactional` sobre un `suspend` usa el
  `R2dbcTransactionManager` y la conexión viaja en el contexto (de Reactor y de la corrutina), no en el hilo.

**14 🟡 Concurrencia con `@Version`.** 20 transferencias.
- Firma: 20 transferencias concurrentes (`async`) desde la misma cuenta
- Casos: la suma se conserva; cuenta los reintentos de `TransferFacade`.

**15 🟡 La misma clave en paralelo.** Idempotencia.
- Firma: dos peticiones concurrentes con la misma clave (dos `async` contra el puerto de la prueba)
- Casos: un solo asiento y dos respuestas iguales.

**16 🟡 Reintentos con `Flow.retryWhen`.** Otra forma.
- Firma: `RetryingFx` reescrito como `flow { emit(provider.rate(...)) }.retryWhen { e, attempt -> … }.single()`
- Casos: los mismos intentos que la versión a mano.

**17 🟡 Circuit breaker y sus eventos.** Medidos.
- Firma: un consumidor de eventos del breaker (`breaker.eventPublisher.onStateTransition { … }`)
- Casos: con fallas forzadas, la transición `CLOSED → OPEN` aparece.

**18 🟡 Caché de dos niveles en reactivo.** Caffeine + Valkey.
- Firma: las tasas en Caffeine (local, segundos) delante de Valkey (minutos)
- Casos: la segunda lectura no toca Valkey (cuenta comandos con `MONITOR` o con un contador en la app).

**19 🟡 Errores del proveedor con `WebClient`.** Un proveedor HTTP.
- Firma: un `HttpFxProvider` con `WebClient` y `awaitBody`, probado contra un servidor de juguete (un `coRouter` en otra
  app de prueba)
- Casos: la tasa llega; un 500 se convierte en `FxUnavailable` y se reintenta.

**20 🟡 🎤 ¿Qué no debe pasar en un handler reactivo?** Medido.
- Firma: un handler que llama a un cliente bloqueante (un `RestClient`) y 50 peticiones concurrentes
- Casos: anota el tiempo total frente a la versión con `WebClient`. Responde en un comentario.

**21 🟡 `SecurityWebFilterChain` con *scopes*.** Más reglas.
- Firma: `POST /transfers` solo para *scope* `client` y `GET /accounts/**` para `client` y `ops`
- Casos: un token `ops` no puede transferir (403).

**22 🟡 Validación en WebFlux.** Un validador propio.
- Firma: `@ValidAccount` (dígito de control inventado) en `TransferRequest`
- Casos: inválido → 400 con el campo en `errors` (por `handleWebExchangeBindException`).

**23 🟡 springdoc con `coRouter`.** Documentar rutas funcionales.
- Firma: `@RouterOperation` (o el *builder* de springdoc) para `GET /fx/{from}/{to}`
- Casos: `/v3/api-docs` trae la ruta funcional.

**24 🟡 Movimientos como SSE.** *Streaming*.
- Firma: `GET /accounts/{id}/entries/stream` (SSE) con los asientos nuevos de una cuenta (un `SharedFlow` alimentado por
  `TransferService`)
- Casos: un cliente SSE recibe el asiento de una transferencia hecha después de suscribirse.

**25 🟡 Logs con contexto.** El `traceId`.
- Firma: un `WebFilter` que pone un `traceId` en el contexto de Reactor y un log en `TransferService` que lo lee
  (`coroutineContext[ReactorContext]`)
- Casos: el log capturado lleva el `traceId` de la petición.

**26 🟡 `R2dbcEntityTemplate`.** Consultas a mano.
- Firma: el saldo total por moneda con `R2dbcEntityTemplate` o `DatabaseClient` (SQL)
- Casos: USD 1250.00, EUR 500.00.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué cambia entre los dos sabores?** Una tabla con pruebas.
- Firma: para cada pieza (web, datos, transacciones, seguridad, caché, reintentos), la clase de `mvc` y la de `reactive`
  y una prueba que muestra la diferencia de comportamiento (si la hay)
- Casos: responde en un comentario con la tabla.

**28 🟠 La prueba de carga.** El corazón del ⚡.
- Firma: un generador de carga con corrutinas (1 000 clientes concurrentes con `WebClient`) contra los dos sabores, con una
  latencia de base simulada (`pg_sleep` en una consulta o una demora en el proveedor)
- Casos: *throughput*, p50 y p99 de cada sabor, y los hilos usados (`Thread.activeCount` o métricas de JVM).

**29 🟠 Backpressure en una consulta larga.** 100 000 asientos.
- Firma: `GET /entries/export` como `Flow` (NDJSON) de 100 000 asientos generados en la prueba
- Casos: la memoria del servidor no crece con el tamaño (mídela); un cliente lento no rompe nada.

**30 🟠 Transacción con `TransactionalOperator`.** Programática.
- Firma: la transferencia con `TransactionalOperator.executeAndAwait { }` en vez de `@Transactional`
- Casos: el mismo comportamiento; comenta cuándo prefieres cada una.

**31 🟠 Reintentos como aspecto propio.** Para `suspend`.
- Firma: una anotación `@SuspendRetry` con su interceptor (`MethodInterceptor` que entiende funciones `suspend` con
  `CoroutinesUtils` o `KotlinDetector`)
- Casos: `RetryProbe.failTwice` con tu anotación hace tres llamadas.

**32 🟠 *Outbox* reactivo.** Eventos sin perderlos.
- Firma: la tabla `outbox` escrita en la misma transacción R2DBC y un publicador en corrutinas que la vacía
- Casos: una transferencia que falla no deja evento; reinicios no duplican.

**33 🟠 🎤 ¿Cómo depuras una pila reactiva?** Con herramientas.
- Firma: un error provocado en el medio de la transferencia y su traza con y sin
  `Hooks.enableAutomaticContextPropagation()`/`ReactorDebugAgent` y el modo debug de corrutinas
- Casos: copia las dos trazas. Responde en un comentario qué ayuda en cada caso.

**34 🟠 Pool de R2DBC.** Agotarlo.
- Firma: `spring.r2dbc.pool.max-size=2` y 20 transferencias concurrentes
- Casos: todas terminan (esperan su conexión); con `max-acquire-time` corto, algunas fallan con un error controlado.

**35 🟠 El contrato con `WebSocket`.** Para los dos sabores.
- Firma: una notificación de transferencia por WebSocket en `reactive` y su prueba
- Casos: el cliente recibe el asiento; comenta cómo lo harías en `mvc`.

**36 🟠 Valkey caído.** Degradar sin romper.
- Firma: el cliente de Valkey con *timeouts* cortos y la tasa obtenida del proveedor si Valkey no responde
- Casos: con el contenedor de Valkey pausado, `GET /fx` sigue respondiendo (más lento).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Conversión de moneda reactiva.** Con el proveedor y R2DBC.
- Firma: la transferencia USD → EUR del 37 de `mvc`, en `reactive`
- Casos: los saldos correctos; con el proveedor caído, 503 y nada se mueve.

**38 🔴 La API sin Spring Data.** Solo `DatabaseClient`.
- Firma: los repositorios reescritos con `DatabaseClient` y SQL
- Casos: el contrato pasa igual; compara el código y el número de sentencias.

**39 🔴 Imagen nativa reactiva.** GraalVM.
- Firma: el sabor como imagen nativa con los *hints* necesarios (R2DBC, Resilience4j)
- Casos: arranca y responde; anota arranque y memoria frente a la JVM y frente a `mvc` nativo.

**40 🔴 Los dos sabores detrás de un *gateway*.** Mitad y mitad.
- Firma: un enrutador de prueba que manda la mitad del tráfico a cada sabor, los dos contra la misma base
- Casos: el ledger queda consistente (la suma se conserva) con tráfico mezclado e idempotencia compartida.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ La misma API con el mismo contrato y una prueba de carga frente a `mvc`.**
- Firma: el sabor `reactive` extendido con lo que le falte para igualar a `mvc`, y
  `reactive/practice/Ex41LoadTest.kt` (o un módulo de carga aparte) con la carga contra los dos sabores
- Reglas: 1 000 clientes concurrentes, latencia de base simulada, calentamiento y repeticiones; la misma máquina y la
  misma base para los dos; los resultados en una tabla en `reactive/practice/Ex41Results.md`.
- **Se verifica con:** el contrato en verde contra `reactive`, y una prueba de carga (1 000 clientes concurrentes,
  latencia de base simulada) contra los dos sabores con una tabla de *throughput*, p99 y hilos usados.

[↑ Volver al índice](#índice)
