# Ejercicios: Testcontainers

<!-- toc -->
## Índice

- [Ejercicios: Testcontainers](#ejercicios-testcontainers)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `testcontainers` · **Dónde se resuelven:** `testcontainers/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../testcontainers/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 05-testing test --tests '*.testcontainers.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Etiquetas de motor: `[todos]`, `[PG]`, `[MySQL]`. Cada ejercicio trae firma
> sugerida y casos que la prueba debe cubrir como mínimo. Usa lo de la lección (`SharedPostgres`, `SharedMysql`,
> `SharedContainer`, `postgresContainer`, `mysqlContainer`, `connect`, `dockerAvailable`, `LedgerRepository`,
> `PostgresLedger`, `MysqlLedger`, `balanceOf`, `writeBalance`, `inTransaction`). Las pruebas necesitan Docker (no un
> `docker compose` previo) y quedan SKIPPED sin él: `assumeTrue(dockerAvailable())` o
> `@Testcontainers(disabledWithoutDocker = true)`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 [PG] ¿Por qué no H2 para probar código que corre en PostgreSQL?** Con pruebas.
- Firma: la misma consulta con `ON CONFLICT … DO UPDATE` (o un `NUMERIC` con `CHECK`) contra H2 en memoria y contra
  `SharedPostgres`
- Casos: en H2 falla o se comporta distinto. Responde en un comentario: H2 imita dialectos, pero tipos, bloqueos,
  aislamiento, funciones y errores no son los de PostgreSQL; una prueba verde en H2 no dice nada del motor real.

**02 🟢 [PG] Un contenedor a mano.** `start()` y `stop()`.
- Firma: `postgresContainer().use { it.start(); … }` (`GenericContainer` es `AutoCloseable`)
- Casos: `SELECT version()` dice 17.2; después de `use`, `isRunning` es `false`.

**03 🟢 [todos] El puerto aleatorio.** Nunca a mano.
- Firma: imprime `jdbcUrl`, `host` y `getMappedPort(5432)` (o 3306) de cada contenedor único
- Casos: el puerto de la URL es el mapeado y cambia entre corridas de Gradle (dos corridas, anótalos).

**04 🟢 [MySQL] Usuario y base.** `withDatabaseName`, `withUsername`.
- Firma: un `mysqlContainer().withDatabaseName("bank").withUsername("teller").withPassword("…")`
- Casos: `SELECT DATABASE(), CURRENT_USER()` devuelve lo configurado.

**05 🟢 [todos] SKIPPED sin Docker.** La decisión.
- Firma: una prueba con `assumeTrue(dockerAvailable())` y otra sin la guarda
- Casos: con Docker apagado, la primera queda SKIPPED y la segunda falla (anota el mensaje). Explica por qué el curso
  elige saltar.

**06 🟢 🎤 [todos] ¿Qué ventaja tiene sobre un `docker compose` previo?** Una respuesta.
- Firma: la misma prueba del ledger contra el compose de `docker/postgres` (puerto 25432) y contra `SharedPostgres`
- Casos: las dos pasan. Responde en un comentario: con Testcontainers la prueba declara su dependencia, cada corrida
  empieza limpia, no hay puertos fijos que choquen y CI no necesita pasos previos; el compose es útil para desarrollar
  a mano.

**07 🟢 [PG] Un script de inicio.** `withInitScript`.
- Firma: un contenedor con `withInitScript("ledger-schema.sql")` en `src/test/resources`
- Casos: las tablas existen al arrancar; compara con `recreateSchema()` de la lección.

**08 🟢 [todos] Recrear el esquema en cada prueba.** Aislamiento.
- Firma: dos pruebas que abren la misma cuenta en el contenedor único
- Casos: pasan en cualquier orden porque cada una recrea el esquema (`@BeforeTest`); sin eso, la segunda falla por
  clave duplicada.

**09 🟢 [PG] La imagen fijada.** `dockerImageName`.
- Firma: compara `SharedPostgres.container.dockerImageName` con `POSTGRES_IMAGE` y con la imagen de
  `docker/postgres/compose.yaml`
- Casos: las tres iguales. Explica qué pasa con `postgres:latest` el día que sale una versión nueva.

**10 🟢 [todos] Los logs del contenedor.** `logs` y `followOutput`.
- Firma: imprime las últimas líneas de `container.logs` del PostgreSQL y del MySQL
- Casos: aparece la línea de "listo para conexiones" de cada motor; anótala.

**11 🟢 [todos] Una transferencia en los dos motores.** El contrato.
- Firma: `LedgerRepository.transfer` contra `SharedPostgres` y `SharedMysql`
- Casos: los saldos cambian igual en los dos; el asiento y sus dos postings existen.

**12 🟢 [PG] `JdbcDatabaseContainer` como `DataSource`.** HikariCP o a mano.
- Firma: una función que arma un `DataSource` mínimo (`PGSimpleDataSource`) desde `jdbcUrl`, `username`, `password`
- Casos: dos conexiones del `DataSource` ven la misma base.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 [PG] La trampa del campo de instancia.** Un contenedor por prueba.
- Firma: reproduce `PerTestContainerTest` de la lección con tres pruebas y mide el tiempo total
- Casos: tres `containerId` distintos y tres arranques. Responde en un comentario: JUnit crea una instancia por método
  y `@Container` en una propiedad de instancia vive lo que vive la instancia; para compartirlo, campo estático
  (`companion object` + `@JvmField`) o contenedor único.

**14 🟡 [PG] `companion object` sin `@JvmField`.** ¿Lo ve la extensión?
- Firma: `@Container val postgres` dentro del `companion object`, sin `@JvmField`
- Casos: anota qué hace la extensión de Testcontainers (¿lo arranca?, ¿por clase?, ¿falla?), medido. Explica qué
  genera Kotlin para una propiedad del `companion` sin `@JvmField` (un campo privado y un getter estático).

**15 🟡 [todos] Tiempo con y sin contenedor único.** Medir.
- Firma: el contrato de la lección corrido con un contenedor por clase y con `SharedPostgres`/`SharedMysql`
- Casos: una tabla con los dos tiempos; explica dónde se va el tiempo (arranque, primera conexión, imagen ya bajada o
  no).

**16 🟡 [PG] La actualización perdida.** Reproducirla.
- Firma: dos conexiones que leen, restan en la app y escriben (`balanceOf` + `writeBalance`)
- Casos: con 1 000.00 y retiros de 100.00 y 200.00, queda 800.00. Explica por qué READ COMMITTED no lo impide.

**17 🟡 [PG] `SELECT … FOR UPDATE`.** Evitarla.
- Firma: la misma secuencia del 16 con `balanceOf(id, forUpdate = true)` y la segunda transacción en otro hilo
- Casos: la segunda espera (compruébalo con un tiempo) y el saldo final es 700.00.

**18 🟡 [todos] La actualización relativa.** La otra salida.
- Firma: los dos retiros como `UPDATE account SET balance = balance - ?` en dos transacciones intercaladas
- Casos: 700.00 en los dos motores sin `FOR UPDATE`; explica por qué funciona (la base bloquea la fila al escribir).

**19 🟡 [MySQL] REPEATABLE READ.** Lo que ve una transacción abierta.
- Firma: la prueba `the default isolation decides…` de la lección solo en MySQL, y luego con
  `SET TRANSACTION ISOLATION LEVEL READ COMMITTED`
- Casos: con REPEATABLE READ ve 1 000.00; con READ COMMITTED, 900.00.

**20 🟡 🎤 [todos] ¿Cómo se mantiene rápida una suite con contenedores?** Con medidas.
- Firma: la suite con contenedor único, esquema recreado por prueba frente a transacción que revierte, y reutilización
  entre corridas (`withReuse(true)` y `testcontainers.reuse.enable`)
- Casos: una tabla de tiempos. Responde en un comentario: contenedor único, imágenes fijadas y ya bajadas, datos
  mínimos por prueba, rollback en vez de recrear, y reutilización solo en desarrollo local.

**21 🟡 [PG] Rollback en vez de recrear.** Una transacción por prueba.
- Firma: una base de prueba que abre una transacción en `@BeforeTest` y hace rollback en `@AfterTest`
- Casos: las pruebas no se ven entre sí; explica por qué no sirve para probar la transferencia (que hace su propio
  commit).

**22 🟡 [todos] Esperar a que esté listo.** Estrategias.
- Firma: un `GenericContainer` de PostgreSQL (no el módulo) con `waitingFor(Wait.forLogMessage(…, 2))` y otro con
  `Wait.forListeningPort()`
- Casos: anota cuál falla a veces en la primera conexión (o por qué el módulo `testcontainers-postgresql` ya espera
  bien) y por qué la línea de log aparece dos veces en PostgreSQL.

**23 🟡 [PG] Variables de entorno y comandos.** `withEnv`, `withCommand`.
- Firma: un PostgreSQL con `withCommand("postgres", "-c", "max_connections=20")`
- Casos: `SHOW max_connections` devuelve 20; abre 25 conexiones y anota el error de la 21.

**24 🟡 [MySQL] El modo SQL estricto.** Lo que H2 no avisa.
- Firma: inserta un monto con tres decimales en `DECIMAL(14,2)` en MySQL y en H2
- Casos: anota qué hace cada uno (redondea, trunca, avisa o falla), medido.

**25 🟡 [PG] Dos clases que comparten el contenedor.** Datos cruzados.
- Firma: dos clases de prueba que usan `SharedPostgres` y no recrean el esquema
- Casos: según el orden de ejecución, una ve los datos de la otra; arréglalo con esquemas distintos por clase
  (`CREATE SCHEMA` y `currentSchema`) o recreando.

**26 🟡 [todos] Apple Silicon.** La arquitectura de la imagen.
- Firma: `docker image inspect` (o la API de Testcontainers) de las dos imágenes fijadas
- Casos: las dos son `arm64` en un Mac con Apple Silicon (o `amd64` en otro equipo); explica cuánto más lenta sería
  una imagen emulada y cómo detectarlo.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 [todos] ¿Testcontainers o un `docker compose` en CI?** Defender una postura.
- Firma: un archivo de CI de ejemplo (en un comentario o en `src/test/resources`) para cada opción
- Casos: Responde en un comentario con ventajas y costos de cada una (Docker en el runner, caché de imágenes,
  paralelismo, tiempo).

**28 🟠 [PG] Ryuk.** Quién limpia.
- Firma: corre una prueba que arranca un contenedor y mata la JVM a la mitad (`Runtime.halt`)
- Casos: `docker ps` muestra que el contenedor desaparece poco después (Ryuk). Explica qué pasa con
  `TESTCONTAINERS_RYUK_DISABLED=true`.

**29 🟠 [todos] Un `ParameterResolver` de JUnit.** Inyectar la conexión.
- Firma: una extensión `@ExtendWith(LedgerDbExtension::class)` que da un `Connection` al contenedor único como
  parámetro de cada prueba y la cierra después
- Casos: las pruebas reciben la conexión sin `lateinit`.

**30 🟠 [PG] Migraciones de verdad.** Flyway contra el contenedor.
- Firma: el esquema del ledger como `V1__ledger.sql` y `V2__fx_rate.sql`, aplicados con la API de Flyway al
  contenedor
- Casos: la prueba arranca, migra y corre el contrato; una migración rota hace fallar el arranque.

**31 🟠 [MySQL] El deadlock.** Provocarlo.
- Firma: dos transferencias cruzadas (A→B y B→A) en dos hilos que bloquean las filas en orden contrario
- Casos: una de las dos falla con el error de deadlock de MySQL (anota el código); arréglalo ordenando los bloqueos por
  id de cuenta.

**32 🟠 [PG] Lo mismo en PostgreSQL.** Comparar.
- Firma: el escenario del 31 en PostgreSQL
- Casos: anota el SQLState del deadlock y cuánto tarda en detectarlo (`deadlock_timeout`); compara con MySQL.

**33 🟠 🎤 [todos] Pruebas que dependen del orden.** Detectarlas.
- Firma: corre la suite de la lección con `junit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random`
  (en `junit-platform.properties`) tres veces
- Casos: sigue en verde. Responde en un comentario cómo se diseñan pruebas que comparten base sin depender del orden.

**34 🟠 [PG] Un contenedor de Valkey al lado.** `GenericContainer`.
- Firma: un `GenericContainer("valkey/valkey:9.2.2-alpine")` con su puerto y su espera, y una caché de saldos que
  guarda el último leído
- Casos: la caché devuelve lo guardado; invalidar después de una transferencia muestra el saldo nuevo.

**35 🟠 [todos] Paralelismo.** JUnit en paralelo con el contenedor único.
- Firma: `junit.jupiter.execution.parallel.enabled=true` y el contrato con un esquema por clase
- Casos: anota el tiempo frente a secuencial y qué se rompe si las clases comparten esquema.

**36 🟠 [PG] La red entre contenedores.** `Network`.
- Firma: un PostgreSQL y un contenedor cliente (`postgres:17.2` con `psql`) en la misma `Network`, el cliente
  conectado por alias
- Casos: el cliente consulta por `postgres:5432` (no por el puerto del host); explica cuándo hace falta.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 [todos] El contrato de `04-data` portado.** Completo.
- Firma: copia `LedgerRepositoryContract` de `04-data` (y lo que necesite de `jdbc`) a tu `practice/` y córrelo contra
  los dos contenedores únicos
- Casos: todas sus pruebas en verde sin `docker compose`. (Las secciones no dependen entre sí: se copia, no se importa.)

**38 🔴 [todos] Una prueba de carga corta.** Concurrencia contra la base.
- Firma: 100 transferencias concurrentes entre 10 cuentas con un pool de conexiones, en los dos motores
- Casos: la suma de saldos se conserva; ningún saldo negativo; tiempo y transferencias por segundo en una tabla.

**39 🔴 [PG] Reutilización entre corridas.** Medir y limitar.
- Firma: `withReuse(true)` con `testcontainers.reuse.enable=true` en `~/.testcontainers.properties`
- Casos: la segunda corrida de Gradle no arranca un contenedor nuevo (mismo id); explica por qué no se usa en CI y qué
  pasa con los datos que quedaron.

**40 🔴 [todos] Un `SharedContainer` genérico mejorado.** Arranque en paralelo.
- Firma: una versión de `SharedContainer` que arranque PostgreSQL y MySQL a la vez (`Startables.deepStart`) la primera
  vez que se pida cualquiera
- Casos: el tiempo de arranque total se acerca al del más lento, no a la suma (mídelo).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ El contrato del ledger con contenedores.** El mismo contrato de `04-data` sobre PostgreSQL y MySQL de
Testcontainers, con un contenedor único por motor.
- Firma: `testcontainers/practice/Ex41LedgerOnContainers.kt` (la copia del repositorio y los dialectos que necesites) y
  `Ex41LedgerOnContainersTest.kt` (el contrato abstracto con una subclase por motor)
- Reglas: ningún `docker compose` previo; un contenedor único por motor para toda la suite; cada prueba prepara y borra
  sus datos; sin Docker, SKIPPED.
- **Se verifica con:** la suite en verde sin ningún `docker compose` previo, el tiempo total medido con y sin
  contenedor único, y una prueba que reproduce la actualización perdida en un saldo en un motor y la evita con
  `SELECT … FOR UPDATE`.

[↑ Volver al índice](#índice)
