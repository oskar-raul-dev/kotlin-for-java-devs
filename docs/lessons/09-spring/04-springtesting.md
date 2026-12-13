# 04 · `springtesting` — MockMvc DSL, `RestTestClient`, SpringMockK

<!-- toc -->
## Índice

- [04 · `springtesting` — MockMvc DSL, `RestTestClient`, SpringMockK](#04--springtesting--mockmvc-dsl-resttestclient-springmockk)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Dos apps, dos classpaths](#1-dos-apps-dos-classpaths)
    - [2. *Slices*: una capa por vez](#2-slices-una-capa-por-vez)
    - [3. SpringMockK](#3-springmockk)
    - [4. La aplicación completa con `RestTestClient`](#4-la-aplicación-completa-con-resttestclient)
    - [5. La caché de contextos](#5-la-caché-de-contextos)
    - [6. Testcontainers en los slices](#6-testcontainers-en-los-slices)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `09-spring` (módulo `springtesting`, solo pruebas) · **Paquete:** `dev.raul.oskar.learning.kotlin.springtesting` · **Caso:** Banco (las apps de `boot` y `springdata`)
**Enlaces:** [temario](../../Temario.md#09--springtesting--mockmvc-dsl-webtestclient-springmockk) · [ejercicios](../../../09-spring/springtesting/src/test/kotlin/dev/raul/oskar/learning/kotlin/springtesting/Exercises.md) · [pruebas web](../../../09-spring/springtesting/src/test/kotlin/dev/raul/oskar/learning/kotlin/springtesting/) · [pruebas de datos](../../../09-spring/springtesting/src/dataTest/kotlin/dev/raul/oskar/learning/kotlin/springtesting/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A probar una aplicación Spring en Kotlin a cada nivel (unidad, *slice*, aplicación completa) con los DSL de Kotlin,
SpringMockK y Testcontainers, sin que la suite tarde minutos. El módulo no tiene código propio: prueba las apps de
`boot` (web) y `springdata` (JPA), cada una en su propia suite de pruebas.

[↑ Volver al índice](#índice)

## Teoría

### 1. Dos apps, dos classpaths

La primera lección del módulo fue un error medido: con las dos apps en el mismo classpath de pruebas, los dos
`application.yml` compiten (gana uno) y, como JPA está en el classpath, la app de `boot` intenta configurar un
`DataSource` que no tiene ("Failed to determine a suitable driver class"). La autoconfiguración de Spring Boot decide
por lo que hay en el classpath. Por eso el módulo usa dos *JVM Test Suites* de Gradle: `src/test` (con `:boot`) y
`src/dataTest` (con `:springdata`), y `test` depende de `dataTest` para que el agregador corra las dos. Como las
pruebas viven en otro paquete que las apps, cada una dice su configuración (`@ContextConfiguration(classes =
[BankApp::class])`): Spring busca la `@SpringBootConfiguration` subiendo por los paquetes y no la encontraría. →
[JVM Test Suite Plugin][gradle-suites]

[↑ Volver al índice](#índice)

### 2. *Slices*: una capa por vez

`@WebMvcTest(TransferController::class)` carga solo la capa web: el controlador, los conversores de Jackson, la
validación y el `@RestControllerAdvice`; no carga servicios ni el ledger (prueba `the slice has the controller and a
MockK mock …`). Lo que el controlador necesita y no es web se mockea. Otro hallazgo medido: el slice no corre el
`@ConfigurationPropertiesScan` de `BankApp`, así que `BankProperties` falta ("No qualifying bean") y la prueba la
registra con `@EnableConfigurationProperties`. Un bean que falta en un slice da un error de contexto que parece del
código y es de la prueba. `@DataJpaTest` es el slice de datos: JPA y repositorios, cada prueba en una transacción que
se revierte (pruebas `each test runs in a transaction that is rolled back` y `the previous test left nothing behind`).
→ [Probar aplicaciones Spring Boot][boot-testing]

[↑ Volver al índice](#índice)

### 3. SpringMockK

`@MockkBean lateinit var service: TransferService` registra un mock de MockK como bean, y `every { }`/`verify { }` lo
programan y lo verifican. Frente a `@MockitoBean`: MockK está hecho para Kotlin (clases `final` sin configuración,
funciones `suspend` con `coEvery`, y `any()` que no da NPE en parámetros no nulos, una trampa conocida de Mockito en
Kotlin). SpringMockK 5 es la versión para Spring 7. Los errores del mock pasan por el `ProblemHandler` real (prueba
`domain errors from the mock still go through the real ProblemHandler`) y la validación corre antes de llamar al
servicio (prueba `validation runs in the slice, the service is never called`). → [SpringMockK][springmockk]

[↑ Volver al índice](#índice)

### 4. La aplicación completa con `RestTestClient`

`@SpringBootTest` + `@AutoConfigureMockMvc` arranca todo, sin servidor real. Spring Framework 7 trae `RestTestClient`,
el cliente fluido de pruebas para MVC (antes había que traer WebFlux para usar `WebTestClient`), con la extensión de
Kotlin `expectBody<T>()` que usa `reified` para pasar el tipo (prueba `RestTestClient with reified expectBody …`). Para
WebFlux, el equivalente es `WebTestClient` (lección `webflux`). → [RestTestClient][rtc]

[↑ Volver al índice](#índice)

### 5. La caché de contextos

Spring cachea el contexto por su configuración: dos clases de prueba con la misma configuración comparten el contexto
(se arranca una vez); cambiar un bean mockeado, una propiedad o usar `@DirtiesContext` crea otra clave y otro contexto
(`ContextCacheTest`, medido con `TestContextManager`). Una suite con muchas combinaciones de `@MockkBean` arranca un
contexto por clase y tarda minutos: la regla es agrupar las pruebas por configuración. → [Caché de contextos][cache]

[↑ Volver al índice](#índice)

### 6. Testcontainers en los slices

`DataSliceTest` corre `@DataJpaTest` contra PostgreSQL en Testcontainers con `@ServiceConnection`. Hace falta
`@AutoConfigureTestDatabase(replace = NONE)` para que el slice no cambie la base por una embebida. Una prueba
`@Transactional` revierte al final y nunca hace *flush*: errores de restricciones que en producción saltan al confirmar
aquí pueden no aparecer (forzar `flush()` en la prueba lo destapa). → [Testcontainers en Spring Boot][boot-tc]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 09-spring :springtesting:test               # las dos suites (test y dataTest)
./gradlew -p 09-spring :springtesting:dataTest           # solo la de datos (Testcontainers)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `springtesting/build.gradle.kts`: las dos suites y por qué.
2. `WebSliceTest.kt` (slice web con SpringMockK) y `FullAppTest.kt` (app completa con `RestTestClient`).
3. `ContextCacheTest.kt`: la caché, medida.
4. `src/dataTest/.../DataSliceTest.kt`: el slice de JPA con Testcontainers.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `WebSliceTest.kt` | `@WebMvcTest`, `@MockkBean`, el DSL de MockMvc | `WebSliceTest` | `the slice has the controller …`, `domain errors from the mock …`, `validation runs in the slice …` |
| `FullAppTest.kt` | `@SpringBootTest` con `RestTestClient` y `expectBody<T>()` | `FullAppTest` | `RestTestClient with reified expectBody …`, `problem responses are checked …` |
| `ContextCacheTest.kt` | La caché de contextos de Spring | `ContextCacheTest` | `the same configuration reuses …`, `a different mocked bean …` |
| `DataSliceTest.kt` (suite `dataTest`) | `@DataJpaTest` con Testcontainers y rollback | `DataSliceTest` | `each test runs in a transaction …`, `the previous test left nothing behind`, `the data slice does not load services` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Probar aplicaciones Spring Boot][boot-testing] (slices, `@SpringBootTest`) y [Testcontainers en Spring Boot][boot-tc].
- [RestTestClient][rtc] y [la caché de contextos][cache] (Spring Framework).
- [JVM Test Suite Plugin][gradle-suites] (Gradle).

**Lecturas**

- [SpringMockK][springmockk] (README del proyecto): `@MockkBean`, `@SpykBean` y sus diferencias con Mockito.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** 10 pruebas en dos suites (7 web, 3 de datos con Testcontainers); 40 ejercicios más el ⚡ (6 🎤; B6, tanda 2);
  0 resueltos en `practice/`.
- **Falta:** nada de B6.

[gradle-suites]: https://docs.gradle.org/current/userguide/jvm_test_suite_plugin.html
[boot-testing]: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html
[springmockk]: https://github.com/Ninja-Squad/springmockk
[rtc]: https://docs.spring.io/spring-framework/reference/testing/resttestclient.html
[cache]: https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html
[boot-tc]: https://docs.spring.io/spring-boot/reference/testing/testcontainers.html

[↑ Volver al índice](#índice)
