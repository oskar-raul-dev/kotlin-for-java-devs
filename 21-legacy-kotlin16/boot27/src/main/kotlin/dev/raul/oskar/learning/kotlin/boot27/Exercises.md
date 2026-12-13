# Ejercicios: Spring Boot 2.7 con `javax` (Kotlin 1.6.21)

<!-- toc -->
## Índice

- [Ejercicios: Spring Boot 2.7 con `javax` (Kotlin 1.6.21)](#ejercicios-spring-boot-27-con-javax-kotlin-1621)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `boot27` (subproyecto `21-legacy-kotlin16/boot27`; Spring Boot 2.7.18, Spring 5.3, Hibernate 5.6) ·
> **Dónde se resuelven:** `boot27/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../boot27/practice/ExNN<Nombre>Test.kt`,
> dentro del subproyecto · **Correr:** `./scripts/legacy.sh 16 :boot27:test --tests '*.boot27.practice.*'` o, en
> nativo, `cd 21-legacy-kotlin16 && sdk env && ./gradlew :boot27:test --tests '*.boot27.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa la API de la lección
> (`BankProperties`, `AccountEntity`, `EntryEntity`, `JpaLedger`, `TransferService`, `TransferController`, `Problem`,
> `ProblemHandler`) y el contrato de `TransferApiContractTest`. Las pruebas con base corren contra la PostgreSQL de
> `docker/postgres` (en `k16`, por `host.docker.internal`) y se saltan con `@EnabledIf` si no responde. Se escribe
> como en 2022: `javax`, Kotlin 1.6, sin subir ninguna versión del track. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué cambia entre Boot 2.7 y 3?** Una respuesta con pruebas.
- Firma: cuatro pruebas en el track que muestran lo de 2.7: `javax` en el classpath, `@ConstructorBinding` necesaria,
  sin `ProblemDetail`, `HttpStatus.UNPROCESSABLE_ENTITY`
- Casos: cada una pasa. Responde en un comentario: Boot 3 pide JDK 17, Spring 6, Jakarta EE 9+ (`jakarta.*`),
  Hibernate 6 y un Kotlin más nuevo (Boot 3.0.0 fija 1.7.21, medido en su BOM).

**02 🟢 `@ConstructorBinding`.** Quitarla y ver.
- Firma: una copia de `BankProperties` sin la anotación registrada con `@EnableConfigurationProperties` en una prueba
  con `ApplicationContextRunner`
- Casos: el contexto no arranca; copia el mensaje (el de `Boot27Test`). Explica por qué el `Binder` suelto sí la enlaza.

**03 🟢 `javax.validation`.** Un campo nuevo.
- Firma: `description` en `TransferRequest` con `@field:Size(max = 140)` de `javax.validation`
- Casos: 141 caracteres → 400 en el contrato (si la base está arriba).

**04 🟢 `UNPROCESSABLE_ENTITY`.** El nombre de 2022.
- Firma: una prueba que lee `HttpStatus.UNPROCESSABLE_ENTITY.value()`
- Casos: 422; explica por qué Spring 7 lo renombró (RFC 9110: "Unprocessable Content").

**05 🟢 El `Problem` a mano.** Un campo más.
- Firma: agrega `instance` (la ruta de la petición) a `Problem` y llénalo en `ProblemHandler`
- Casos: el JSON trae `instance`; compara con `ProblemDetail.instance` de Spring 6.

**06 🟢 `jackson-module-kotlin` de Jackson 2.** El paquete.
- Firma: una prueba que lee una `data class` con `jacksonObjectMapper()` de `com.fasterxml`
- Casos: funciona; anota el paquete (`com.fasterxml.jackson` frente a `tools.jackson` de Jackson 3 en `09-spring`).

**07 🟢 🎤 ¿Qué es `javax` → `jakarta` y por qué duele?** Una respuesta.
- Firma: una prueba que intenta cargar `jakarta.persistence.Entity` y otra `javax.persistence.Entity`
- Casos: la primera falla, la segunda no. Responde en un comentario: Oracle donó Java EE a Eclipse sin la marca "javax";
  Jakarta EE 9 cambió todos los paquetes; cualquier librería que los use tiene que publicar una versión nueva.

**08 🟢 `open-in-view: false`.** Lo que hace.
- Firma: una prueba que lee `spring.jpa.open-in-view` del `Environment` del contexto
- Casos: `false`; explica qué pasa con el valor por defecto (`true`) y por qué esconde el N+1.

**09 🟢 `ddl-auto: create-drop`.** El esquema de las pruebas.
- Firma: una prueba que cuenta las tablas de la base después de arrancar (con `JdbcTemplate`)
- Casos: `account` y `journal_entry` existen; explica por qué en producción se usa Flyway (`13-spring-api`).

**10 🟢 `findByIdOrNull`.** La extensión de Spring Data.
- Firma: una prueba de `AccountRepository.findByIdOrNull` con una cuenta existente y otra no
- Casos: la entidad y `null`; compara con `findById(...).orElse(null)`.

**11 🟢 `-Xjsr305=strict`.** Nulabilidad de Spring 5.
- Firma: una llamada a una API de Spring 5.3 anotada `@Nullable` usada como no nula (por ejemplo,
  `Environment.getProperty`)
- Casos: copia el error que da con `-Xjsr305=strict` (está en el build); explica qué cambió con JSpecify en Spring 7.

**12 🟢 El seed de cuentas.** `ApplicationRunner`.
- Firma: una prueba que comprueba las tres cuentas de `application.yml` después de arrancar
- Casos: los saldos con escala 2.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo mantienes un servicio que no puedes migrar todavía?** Un plan con pruebas.
- Firma: un comentario con el plan (parches de la línea 2.7, aislar dependencias `javax`, pruebas de contrato,
  `spring-boot-properties-migrator`) y una prueba por cada punto que se pueda demostrar
- Casos: responde en un comentario por qué Boot 2.7 fuera de soporte gratuito es un motivo concreto para migrar.

**14 🟡 Mezclar `jakarta` en Boot 2.7.** El error en ejecución.
- Firma: en una copia del build, agrega una dependencia que use `jakarta.validation` (Hibernate Validator 8) y un
  `@field:jakarta.validation.constraints.NotBlank`
- Casos: compila; la validación no corre o falla en ejecución (`ClassNotFoundException` o anotación ignorada): anota qué
  pasa y por qué no lo detecta el compilador.

**15 🟡 `@Version` y bloqueo optimista.** Dos transferencias a la vez.
- Firma: dos hilos que transfieren desde la misma cuenta con `JpaLedger.transfer`
- Casos: una de las dos recibe `ObjectOptimisticLockingFailureException`; reintenta y la suma se conserva.

**16 🟡 Hibernate 5.6 y el SQL.** Verlo.
- Firma: `spring.jpa.show-sql=true` (o un `StatementInspector`) en una prueba de transferencia
- Casos: cuenta las sentencias de una transferencia; anota el SQL de Hibernate 5.6 para comparar después con 6.

**17 🟡 `WebSecurityConfigurerAdapter`.** Seguridad de 2022.
- Firma: agrega `spring-boot-starter-security` en una copia y protege `POST /transfers` con básica, primero con
  `WebSecurityConfigurerAdapter` (deprecado en 5.7) y después con un bean `SecurityFilterChain`
- Casos: sin credenciales, 401; con, 201. Copia el aviso de deprecación de la primera forma.

**18 🟡 Corrutinas en Spring 5.3.** `suspend` en un controlador MVC.
- Firma: un endpoint `suspend fun quote(): Quote` en el controlador (con `kotlinx-coroutines-reactor` 1.6.4)
- Casos: responde; explica qué hace Spring 5.3 con un `suspend` en MVC.

**19 🟡 `spring-boot-properties-migrator`.** Propiedades viejas.
- Firma: agrégalo en una copia y usa una propiedad renombrada en Boot 2.x
- Casos: el aviso en el arranque; explica para qué se usa en una migración a 3.

**20 🟡 🎤 ¿Qué pruebas pondrías antes de migrar?** Con el contrato.
- Firma: agrega al contrato dos pruebas que falten (una consulta de movimientos y un error de JSON mal formado)
- Casos: pasan en 2.7. Responde en un comentario por qué el contrato es HTTP y no de clases.

**21 🟡 Movimientos de una cuenta.** `GET /accounts/{id}/entries`.
- Firma: una consulta derivada de Spring Data (`findByFromOrToOrderById`) y su endpoint
- Casos: después de dos transferencias, los dos asientos en orden.

**22 🟡 Proyecciones.** Solo lo necesario.
- Firma: una interfaz de proyección `EntryView` y un método de repositorio que la devuelve
- Casos: el SQL selecciona solo las columnas de la proyección (míralo en el log).

**23 🟡 `@Transactional` y la llamada interna.** La trampa.
- Firma: un método del servicio que llama a otro `@Transactional(propagation = REQUIRES_NEW)` de la misma clase
- Casos: la transacción nueva no se abre (demuéstralo con `TransactionSynchronizationManager`); explica por qué (no pasa
  por el proxy).

**24 🟡 JDK 17 en Boot 2.7.** Lo que funciona.
- Firma: un `record` de Java 17 (en `src/main/java` de una copia) devuelto por el controlador
- Casos: Jackson 2.13 lo serializa; explica por qué subir el JDK es el primer paso de la migración.

**25 🟡 Actuator de 2022.** `health` y `info`.
- Firma: agrega `spring-boot-starter-actuator` en una copia y expone `health`
- Casos: `/actuator/health` responde `UP` con la base (y `DOWN` sin ella, en una prueba aparte).

**26 🟡 Perfiles de Boot 2.7.** `spring.config.activate.on-profile`.
- Firma: un documento de `application.yml` para el perfil `local` con otro límite
- Casos: con el perfil, el límite cambia; comenta la sintaxis vieja (`spring.profiles`) que Boot 2.4 deprecó.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Por qué ProblemDetail es mejor que el `Problem` a mano?** Comparación.
- Firma: una tabla en un comentario (estándar, integración con `ResponseEntityExceptionHandler`, `ErrorResponse`) y una
  prueba que muestra un caso que el `Problem` a mano no cubre (por ejemplo, el 405 de Spring)
- Casos: el 405 sale con el formato de Spring, no con el tuyo; arréglalo y comenta cuánto código sobra en Boot 3.

**28 🟠 Contrato contra H2 frente a PostgreSQL.** Lo que cambia.
- Firma: una copia del contrato que corre con H2 en memoria (perfil de prueba)
- Casos: pasa; busca una consulta que dé distinto en H2 y en PostgreSQL (por ejemplo, orden o tipos) y anótala.

**29 🟠 Testcontainers 1.x en Boot 2.7.** Sin `@ServiceConnection`.
- Firma: el contrato con un PostgreSQL de Testcontainers (versión de la época) y `@DynamicPropertySource`
- Casos: pasa sin el compose; compara con `@ServiceConnection` de Boot 3.1+ (`09-spring`).

**30 🟠 Idempotencia en Boot 2.7.** El ⚡ de `09 · boot`, aquí.
- Firma: la cabecera `Idempotency-Key` con una tabla en PostgreSQL y restricción `UNIQUE`
- Casos: la misma clave no duplica el asiento, también con dos peticiones concurrentes.

**31 🟠 Métricas de Hibernate 5.6.** Contar sentencias.
- Firma: `hibernate.generate_statistics=true` y una prueba que lee `Statistics.prepareStatementCount`
- Casos: una transferencia ejecuta un número fijo de sentencias; anótalo para compararlo con Hibernate 6.

**32 🟠 Una librería sin versión `jakarta`.** El bloqueo.
- Firma: una dependencia inventada (un módulo de prueba en el track) que use `javax.servlet.Filter`, registrada como
  filtro
- Casos: funciona en 2.7; explica qué harías en la migración si la librería no publica versión `jakarta` (reemplazar,
  bifurcar, transformar el bytecode con el Eclipse Transformer).

**33 🟠 🎤 ¿Qué cuidarías al tocar Hibernate 5.6?** Medido.
- Firma: tres consultas HQL que Hibernate 6 trata distinto (búscalas en la guía de migración de Hibernate 6) escritas
  en 2.7
- Casos: pasan en 5.6; responde en un comentario qué cambiaría en 6.

**34 🟠 Arranque y memoria de Boot 2.7.** Medido.
- Firma: el tiempo de arranque del contexto y la memoria usada después de arrancar
- Casos: anota los números para compararlos después con Boot 3 y 4 (lección `migration16`).

**35 🟠 Jackson 2.13 y `BigDecimal`.** Escala en el JSON.
- Firma: `spring.jackson.serialization.write-bigdecimal-as-plain` y una respuesta con `5000.00`
- Casos: con y sin la opción; anota cómo sale el número y si conserva la escala.

**36 🟠 Logs de 2022.** Logback y MDC.
- Firma: un filtro que pone un `traceId` en el MDC y un patrón de log que lo imprime
- Casos: la salida capturada tiene el `traceId`; compara con los logs estructurados de Boot 3.4+.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 La app de 2022 completa.** Con seguridad y movimientos.
- Firma: `boot27` con seguridad básica (`SecurityFilterChain`), movimientos, idempotencia y Actuator, todo en 2.7
- Casos: el contrato ampliado en verde contra PostgreSQL, en nativo y en `k16`.

**38 🔴 Migrar a Boot 3.0 en una rama.** El primer salto.
- Firma: una copia de `boot27` en Boot 3.0.x con Kotlin 1.7.21, `jakarta` y `ProblemDetail` (en un repositorio o rama
  aparte; el track no cambia)
- Casos: el mismo contrato en verde; la lista de cambios. Ensayo del ⚡ de `migration16`.

**39 🔴 Rendimiento con hilos de plataforma.** Antes de los virtuales.
- Firma: una prueba de carga (200 clientes concurrentes contra `POST /transfers` con latencia de base simulada) y el
  número de hilos de Tomcat usados
- Casos: la tabla de *throughput* y p99; compárala después con `spring.threads.virtual.enabled` en Boot 3.2+.

**40 🔴 Un contrato compartido de verdad.** Un módulo de pruebas.
- Firma: el contrato de `TransferApiContractTest` en un subproyecto de pruebas del track, usado por `boot27` y por una
  copia migrada
- Casos: las dos corren el mismo código de prueba.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ La API de transferencias en Boot 2.7.** La API de `09 · boot` con `javax`, `@ConstructorBinding` y Hibernate 5.6.
- Firma: tu versión propia de la API (o la de la lección extendida con lo que le falte de `09 · boot`: idempotencia,
  todos los errores) en `boot27/practice/`, con su contrato
- Reglas: las mismas peticiones y respuestas que `09-spring/boot` (estado, `application/problem+json`, campos); base
  PostgreSQL; nada de `jakarta`.
- **Se verifica con:** las mismas pruebas de contrato de la API de `09-spring` en verde contra esta versión, en el
  contenedor `k16` con PostgreSQL (`./scripts/legacy.sh 16 :boot27:test`).

[↑ Volver al índice](#índice)
