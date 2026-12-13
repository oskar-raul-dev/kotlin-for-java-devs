# 04 · `testcontainers` — Testcontainers

<!-- toc -->
## Índice

- [04 · `testcontainers` — Testcontainers](#04--testcontainers--testcontainers)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué una base real y no H2](#1-por-qué-una-base-real-y-no-h2)
    - [2. Lo básico: imagen fijada y puerto aleatorio](#2-lo-básico-imagen-fijada-y-puerto-aleatorio)
    - [3. El ciclo de vida en JUnit 5 y la trampa del campo de instancia](#3-el-ciclo-de-vida-en-junit-5-y-la-trampa-del-campo-de-instancia)
    - [4. El contenedor único](#4-el-contenedor-único)
    - [5. Sin Docker: saltar o fallar](#5-sin-docker-saltar-o-fallar)
    - [6. El contrato contra los dos motores](#6-el-contrato-contra-los-dos-motores)
    - [7. La actualización perdida y `SELECT … FOR UPDATE`](#7-la-actualización-perdida-y-select--for-update)
    - [8. El aislamiento por defecto no es el mismo](#8-el-aislamiento-por-defecto-no-es-el-mismo)
    - [9. Una suite rápida](#9-una-suite-rápida)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-testing` · **Paquete:** `dev.raul.oskar.learning.kotlin.testcontainers` · **Caso:** Banco (el ledger de `04-data`)
**Enlaces:** [temario](../../Temario.md#05--testcontainers--testcontainers) · [ejercicios](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/testcontainers/Exercises.md) · [código](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/testcontainers/) · [pruebas](../../../05-testing/src/test/kotlin/dev/raul/oskar/learning/kotlin/testcontainers/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A probar contra PostgreSQL y MySQL reales y desechables que la propia prueba levanta, sin `docker compose` previo, y
a mantener la suite rápida: contenedor único, imágenes fijadas, datos por prueba. El caso es el ledger del Banco,
incluida la actualización perdida en un saldo y la diferencia de aislamiento entre los dos motores.

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué una base real y no H2

H2 imita dialectos, pero no es PostgreSQL ni MySQL: tipos, `CHECK`, bloqueos, niveles de aislamiento, funciones y
códigos de error son otros. Una prueba verde en H2 dice que el código funciona en H2. `04-data` ya probaba contra los
motores reales, con contenedores levantados a mano (`docker compose`, puertos fijos 25432 y 23306, y las pruebas
SKIPPED si estaban abajo). Testcontainers da lo mismo desde la prueba: la prueba declara la base que necesita, la
levanta en un puerto libre y la tira al terminar. → [Testcontainers for Java][tc]

[↑ Volver al índice](#índice)

### 2. Lo básico: imagen fijada y puerto aleatorio

`PostgreSQLContainer("postgres:17.2")` (en Testcontainers 2.0, del paquete `org.testcontainers.postgresql`; en 1.x era
`org.testcontainers.containers` y la clase era genérica) arranca la imagen, espera a que acepte conexiones y expone
`jdbcUrl`, `username` y `password`. El puerto 5432 del contenedor se mapea a uno **aleatorio** del host: nunca se
escribe a mano (prueba `the singleton starts once and gives a random host port`). Las imágenes se fijan por versión
como en `docker/postgres` y `docker/mysql` (`POSTGRES_IMAGE`, `MYSQL_IMAGE`): una etiqueta `latest` cambia sola el día
que sale otra versión, y fijarla comparte la caché de imágenes. Las dos imágenes son multi-arquitectura: en Apple
Silicon corren nativas (una imagen solo `amd64` correría emulada, mucho más lenta). → [Módulo de PostgreSQL][tc-pg],
[módulo de MySQL][tc-mysql]

[↑ Volver al índice](#índice)

### 3. El ciclo de vida en JUnit 5 y la trampa del campo de instancia

La extensión `@Testcontainers` arranca y para los campos anotados con `@Container`. JUnit Jupiter crea **una instancia
de la clase por método**, así que un `@Container` en una propiedad de instancia arranca **un contenedor por prueba**
(medido en `PerTestContainerTest`: dos pruebas, dos `containerId`). En Java se resuelve con un campo `static`; en
Kotlin no hay `static`: el contenedor va en el `companion object` con `@JvmField`, que lo convierte en un campo
estático de verdad de la clase (`PerClassContainerTest`: las dos pruebas ven el mismo). `disabledWithoutDocker = true`
deja la clase SKIPPED sin Docker. → [JUnit 5 y Testcontainers][tc-junit]

[↑ Volver al índice](#índice)

### 4. El contenedor único

Uno por clase sigue siendo un arranque por clase. El patrón de **contenedor único** arranca cada base una sola vez
para toda la suite: un `object` de Kotlin con una propiedad `by lazy` que la arranca la primera vez que alguien la
pide (`SharedContainer`, `SharedPostgres`, `SharedMysql`). No se para a mano: Ryuk, el contenedor guardián que
Testcontainers levanta al lado, borra todo lo de esa sesión cuando la JVM termina. El costo es que todas las clases
comparten la misma base, así que **cada prueba prepara y borra sus datos** (`LedgerContainerContract` recrea el
esquema en `@BeforeTest`) o corre en una transacción que revierte. El `object` de Kotlin es justamente un singleton
inicializado de forma perezosa y segura entre hilos: el patrón sale casi gratis. → [Singleton containers][tc-manual],
[ciclo de vida][tc-lifecycle]

[↑ Volver al índice](#índice)

### 5. Sin Docker: saltar o fallar

Si no hay Docker, Testcontainers lanza al intentar arrancar. Hay que decidir: fallar (CI siempre tiene Docker y una
prueba saltada pasaría desapercibida) o saltar (el desarrollador sin Docker puede correr el resto). El curso salta,
como `04-data`: `assumeTrue(dockerAvailable())` en el contrato y `disabledWithoutDocker = true` en las clases con
`@Testcontainers`. `dockerAvailable` envuelve `DockerClientFactory.instance().isDockerAvailable`.

[↑ Volver al índice](#índice)

### 6. El contrato contra los dos motores

`LedgerContainerContract` es el mismo patrón que `LedgerRepositoryContract` de `04-data`: una clase abstracta con las
pruebas y una subclase por motor que solo dice dónde está la base (`PostgresContainerLedgerTest`,
`MysqlContainerLedgerTest`). Como las secciones no dependen entre sí (decisión 22), `Ledger.kt` trae una copia mínima
del repositorio y de los dialectos.

[↑ Volver al índice](#índice)

### 7. La actualización perdida y `SELECT … FOR UPDATE`

"Leer el saldo, restar en la aplicación y escribir el resultado" en dos transacciones a la vez pierde una de las dos
escrituras: las dos leen 1 000.00, una escribe 900.00, la otra 800.00, y el retiro de 100.00 desaparece. Ni
PostgreSQL (READ COMMITTED) ni MySQL (REPEATABLE READ) lo rechazan con su aislamiento por defecto (prueba
`read-modify-write in two transactions loses an update`, en los dos). Dos arreglos:

- **Bloquear al leer:** `SELECT … FOR UPDATE` toma el bloqueo de la fila; la segunda transacción espera a que la
  primera confirme y lee el valor nuevo (prueba `select for update makes the second transaction wait…`: queda 700.00).
- **No leer:** la actualización relativa del repositorio (`UPDATE … SET balance = balance + ?`), que la base aplica
  sobre el valor vigente.

→ [PostgreSQL: bloqueo explícito][pg-lock]

[↑ Volver al índice](#índice)

### 8. El aislamiento por defecto no es el mismo

Una transacción abierta que vuelve a leer una fila que otra ya confirmó ve cosas distintas según el motor: en
PostgreSQL (READ COMMITTED) cada sentencia ve lo confirmado hasta ese momento, así que ve el cambio; en MySQL InnoDB
(REPEATABLE READ) la transacción lee de la foto tomada en su primera lectura, así que no lo ve (prueba
`the default isolation decides what an open transaction sees on a re-read`, con `rereadSeesOtherCommits` en cada
dialecto). Es la razón de fondo para probar contra el motor de producción. → [PostgreSQL: aislamiento][pg-iso],
[MySQL: niveles de aislamiento][mysql-iso]

[↑ Volver al índice](#índice)

### 9. Una suite rápida

La primera corrida baja las imágenes y tarda minutos; después, el arranque de PostgreSQL ronda los 2–3 s (medido en
`run -Plesson=testcontainers` en esta máquina) y MySQL algo más. Lo que más pesa es arrancar de más: contenedor único,
imágenes fijadas y ya bajadas, datos mínimos por prueba. La reutilización entre corridas (`withReuse(true)`) acelera el
desarrollo local, pero deja datos y contenedores vivos: no va en CI. → [Reusable containers][tc-reuse]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 05-testing run -Plesson=testcontainers      # necesita Docker, no un docker compose
./gradlew -p 05-testing test --tests '*.testcontainers.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Containers.kt`: las imágenes, `dockerAvailable`, `connect` y el contenedor único.
2. `Ledger.kt`: la copia mínima del ledger, los dialectos y `balanceOf`/`writeBalance`.
3. `TestcontainersTest.kt`: un contenedor por prueba, por clase y para la suite.
4. `LedgerContainerContract.kt`: el contrato en los dos motores, la actualización perdida y el aislamiento.
5. `Main.kt`: un PostgreSQL desechable en una demo.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Containers.kt` | Imágenes fijadas, conexión y contenedor único | `POSTGRES_IMAGE`, `MYSQL_IMAGE`, `dockerAvailable`, `postgresContainer`, `mysqlContainer`, `connect`, `SharedContainer`, `SharedPostgres`, `SharedMysql` | `SharedContainerTest`, `PerTestContainerTest`, `PerClassContainerTest` |
| `Ledger.kt` | El ledger mínimo y lo que cambia entre motores | `LedgerRepository`, `LedgerDialect`, `PostgresLedger`, `MysqlLedger`, `rereadSeesOtherCommits`, `balanceOf`, `writeBalance`, `inTransaction` | `PostgresContainerLedgerTest`, `MysqlContainerLedgerTest` (las seis pruebas del contrato) |
| `Main.kt` | Un PostgreSQL desechable | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Testcontainers for Java][tc], [JUnit 5][tc-junit] y [singleton containers][tc-manual].
- Los módulos de [PostgreSQL][tc-pg] y [MySQL][tc-mysql]; [reusable containers][tc-reuse].
- [PostgreSQL 17: aislamiento de transacciones][pg-iso] y [bloqueo explícito][pg-lock].
- [MySQL 8.4: niveles de aislamiento de InnoDB][mysql-iso].

**Lecturas**

- [Testcontainers container lifecycle management][tc-lifecycle] (guía de testcontainers.com): por prueba, por clase
  y único.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 17 pruebas (todas con Docker; SKIPPED sin él); 40 ejercicios más el ⚡ (6 🎤; B8, tanda 2); 0
  resueltos en `practice/`.
- **Falta:** nada de esta lección.

[tc]: https://java.testcontainers.org/
[tc-junit]: https://java.testcontainers.org/test_framework_integration/junit_5/
[tc-manual]: https://java.testcontainers.org/test_framework_integration/manual_lifecycle_control/
[tc-pg]: https://java.testcontainers.org/modules/databases/postgres/
[tc-mysql]: https://java.testcontainers.org/modules/databases/mysql/
[tc-reuse]: https://java.testcontainers.org/features/reuse/
[tc-lifecycle]: https://testcontainers.com/guides/testcontainers-container-lifecycle/
[pg-iso]: https://www.postgresql.org/docs/17/transaction-iso.html
[pg-lock]: https://www.postgresql.org/docs/17/explicit-locking.html
[mysql-iso]: https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html

[↑ Volver al índice](#índice)
