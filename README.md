# Kotlin para quien viene de Java

<!-- toc -->
## Índice

- [Kotlin para quien viene de Java](#kotlin-para-quien-viene-de-java)
  - [Documentos](#documentos)
  - [Requisitos](#requisitos)
  - [Cómo se usa](#cómo-se-usa)
  - [Índice de secciones](#índice-de-secciones)
  - [Versiones](#versiones)
  - [Lecciones](#lecciones)
  - [Ejercicios](#ejercicios)
  - [Ruta prioritaria](#ruta-prioritaria)
  - [Bases de datos con Docker](#bases-de-datos-con-docker)
  - [Tracks legacy](#tracks-legacy)
  - [Estructura](#estructura)
  - [Trampas encontradas al armarlo](#trampas-encontradas-al-armarlo)
  - [Convenciones](#convenciones)
  - [Agregar una lección](#agregar-una-lección)
<!-- /toc -->

Curso de Kotlin para un dev Java senior, con miras a **backend web** (Spring, WebFlux, Ktor) y **móvil** (Android,
Kotlin Multiplatform). La base es **Kotlin 2.4**; aparte hay **tracks legacy** que corren el compilador real de
1.4, 1.6 y 1.9, porque mucho código en producción sigue ahí. Cada lección tiene ejemplos que corren, pruebas y
ejercicios graduados **sin soluciones**. Los ejemplos y los ejercicios siguen dos casos ficticios de punta a punta
([`docs/Casos.md`](docs/Casos.md)): un **Banco** (ledger de doble partida, transferencias, conciliación) y un
**Mercado** (ticks, velas, libro de órdenes).

> **Estado:** fase A cerrada (monorepo, Kotlin 2.4.21, track 1.9 con su contenedor) y fase B en curso: los 5
> tutoriales están listos, todo el código y los ejercicios ya usan los casos Banco y Mercado, y el temario nuevo
> está completo y revisado (B0 cerrado). Las 12 lecciones con ejercicios ya tienen 40 cada una más su ⚡ (B2
> cerrado). Hay 34 lecciones con código en `01-language`, `02-coroutines`, `03-reactive` y `04-data` (B3 y B4
> cerrados), verificadas en Kotlin 2.4.21, cada una con su guía en [`docs/lessons/`](docs/lessons/README.md). El avance está en
> [`CHECKLIST.md`](CHECKLIST.md) (con el orden de lo que falta) y las decisiones en
> [`docs/Decisions.md`](docs/Decisions.md).

[↑ Volver al índice](#índice)

## Documentos

| Documento | Para qué |
|---|---|
| [`CHECKLIST.md`](CHECKLIST.md) | Avance por sección y por lección, y la bitácora con fechas |
| [`docs/Decisions.md`](docs/Decisions.md) | Las decisiones de diseño del curso, con su fecha |
| [`docs/Versions.md`](docs/Versions.md) | Todas las versiones fijadas (base, secciones, tracks, imágenes) y cómo actualizarlas |
| [`docs/LegacyKotlin.md`](docs/LegacyKotlin.md) | Qué trajo cada versión de 1.0 a 2.x, los tres tracks legacy y cómo correrlos |
| [`docs/Casos.md`](docs/Casos.md) | Los dos casos de estudio, Banco y Mercado: entidades, datos y qué lección usa cada uno |
| [`docs/Propuesta-14-19.md`](docs/Propuesta-14-19.md) | Borrador para discutir: seis secciones nuevas (14 a 19: mensajería, servicios distribuidos, rendimiento, Kotlin nativo y Wasm, LLMs, laboratorio de concurrencia) con planificación, código e ideas de ejercicios y proyectos |
| [`docs/Rutas.md`](docs/Rutas.md) | Rutas de estudio según el objetivo: corta (los 🎯), lenguaje, backend sin Spring, Spring reactivo, Spring MVC, móvil, concurrencia, legacy, entrevista y completa |
| [`docs/EffectiveKotlin.md`](docs/EffectiveKotlin.md) | Los consejos de *Effective Java* (3.ª ed.) revisados en Kotlin, por capítulo: qué resuelve el lenguaje, qué cambia de forma, la trampa nueva y la lección del curso que lo muestra |
| [`docs/Plan-Cierre.md`](docs/Plan-Cierre.md) | Lo que falta para cerrar el curso, con sus tandas: la base a Kotlin 2.5 y las soluciones en la rama `solutions` (C), lo móvil pendiente (D) y las secciones 14 a 19, por definir (E) |
| [`docs/JavaToKotlin.md`](docs/JavaToKotlin.md) | La chuleta Java 21 → Kotlin en una página, por tema, con la lección que explica cada fila |
| [`docs/Temario.md`](docs/Temario.md) | Temario por lección: mapeo Java → Kotlin, trampas, versión, caso y ⚡ (completo y revisado; el anterior, en [`docs/archive/`](docs/archive/Temario-v1.md)) |
| [`docs/lessons/`](docs/lessons/README.md) | Guías de lección: por dónde leer cada lección con código, qué archivo muestra qué y qué prueba lo demuestra |
| [`docs/archive/`](docs/archive/) | Lo cerrado: el temario v1, el plan de tandas de B0 (con la plantilla de lección y las versiones medidas) y su prompt |
| [`22-legacy-kotlin19/docs/k2-notes.md`](22-legacy-kotlin19/docs/k2-notes.md) | Qué cambió de verdad al pasar este repo de Kotlin 1.9.22 (K1) a 2.4.21 (K2) |

[↑ Volver al índice](#índice)

## Requisitos

- **JDK 21.** Con SDKMAN, `sdk env install` en la raíz lee [`.sdkmanrc`](.sdkmanrc). Kotlin no se instala: Gradle
  baja el compilador de cada proyecto.
- No hace falta instalar Gradle: la raíz trae Gradle Wrapper 9.9.1 y cada track legacy, el suyo.
- Opcional: **Docker**, para PostgreSQL y MySQL (sin ellos esas pruebas salen `SKIPPED`) y para correr los tracks
  legacy sin instalar JDK viejos.

[↑ Volver al índice](#índice)

## Cómo se usa

**En el IDE:**

- **IntelliJ IDEA**: abrir la carpeta raíz. Importa el *composite build* (las secciones de la base). Los tracks
  legacy se abren aparte, cada uno como su propio proyecto.
- **VS Code**: un `kotlin-for-java-devs.code-workspace` propio (no se versiona; es configuración personal).
- Cada lección se corre dando play a su `Main.kt`, pero lo que vale está en sus pruebas.

**En la terminal** (desde la raíz):

```bash
sdk env                                                         # JDK 21
./gradlew test                                                  # todas las secciones de la base
./gradlew -p 01-language test                                   # una sección
./gradlew -p 01-language test --tests '*.strings.*'             # una lección (incluye su práctica)
./gradlew -p 01-language test --tests '*.strings.practice.*'    # solo tus ejercicios de esa lección
./gradlew -p 01-language run -Plesson=basics                    # el Main de una lección
./gradlew -p 01-language run -Plesson=io --console=plain        # la parte de consola lee de la terminal
./gradlew -p 04-data run -Plesson=jdbc.postgres
./gradlew -p 04-data run -Plesson=jpa --args=postgres
cd 22-legacy-kotlin19 && ./gradlew test                         # track legacy Kotlin 1.9, en nativo
./scripts/legacy.sh 19                                          # el mismo track, en su contenedor con JDK 21
```

- El repo es un **monorepo**: cada sección (`01-language`, `04-data`…) es un proyecto Gradle autocontenido. La
  raíz es un *composite build* que solo las agrega; `./gradlew test` en la raíz corre todas, y `-p <sección>` entra
  a una para filtrar pruebas o correr un `Main`.
- `-Plesson=<subpaquete>` elige qué `Main.kt` corre: el build arma `dev.raul.oskar.learning.kotlin.<lesson>.MainKt`.
  Sin `-Plesson`, corre `basics` en `01-language`, `fundamentals` en `02-coroutines`, `reactor` en `03-reactive`,
  `jdbc.sqlite` en `04-data`, `kotest` en `05-testing`, `idioms` en `07-design`, `server` en `10-ktor` y `livecoding` en `25-interview`. En `06-compiler`, `08-build` y `09-spring`
  cada lección es un subproyecto: `./gradlew -p 06-compiler :bytecode:run`, `./gradlew -p 09-spring :boot:bootRun`.
- `--tests` filtra por nombre de clase con comodines.
- `--args` pasa argumentos al `main(args)`.
- `--console=plain` quita la barra de progreso de Gradle, que se mezcla con lo que se escribe en la consola.

Estado actual: **773 pruebas** en la base (178 en `01-language`, 109 en `02-coroutines`, 39 en `03-reactive`, 142 en
`04-data`, 63 en `05-testing`, 53 en `06-compiler`, 45 en `07-design`, 35 en `08-build`, 41 en `09-spring`, 18 en `10-ktor`, 31 en `13-spring-api` y 19 en `25-interview`), todas en verde, más las de los tracks legacy, que van aparte:
**28** en `20-legacy-kotlin14`, **25** en `21-legacy-kotlin16` (5 contra PostgreSQL) y **22** en `22-legacy-kotlin19` (4 de ellas, la prueba de humo), **57** en `12-android` (JVM y Robolectric, fuera del composite), **61** en `11-multiplatform` (JVM, simulador de iOS, JS y Wasm, fuera del composite) y **11** en `26-kotlin-next` (Kotlin 2.5.0, fuera del composite). Las 74 de PostgreSQL y MySQL (JDBC, R2DBC, Exposed y jOOQ) salen `SKIPPED` si sus contenedores no están arriba, y las 62 con
Testcontainers (`05-testing`, `09-spring` y `13-spring-api`), si no hay Docker.

[↑ Volver al índice](#índice)

## Índice de secciones

El número del directorio es el orden de estudio. El nivel indica qué tan complejo es el build: 0 sin build ·
1 Gradle simple · 2 Gradle con librerías (y Docker) · 3 framework · 4 multiplataforma · 5 herramientas de build ·
6 legacy en contenedor. El detalle de cada lección está en
[`docs/Temario.md`](docs/Temario.md).

| Sección | Tema | Kotlin | Build | Lecciones | Estado |
|---|---|---|---|---|---|
| [`tutorials/`](tutorials/) | Guías de la terminal | 2.4 | 0 | `01-install`, `02-cli`, `03-repl`, `04-decompile`, `05-debug` | ✅ 5 tutoriales, 72 ejercicios |
| [`01-language/`](01-language/) | El lenguaje y su stdlib desde Java | 2.4 | 1 | `basics`, `control`, `strings`, `oop`, `io`, `collections`, `functional`, `json`, `datetime`, `exceptions`, `generics`, `inline`, `interop`, `delegation`, `dsl`, `kotlin2` | ✅ 16 lecciones (B4) |
| [`02-coroutines/`](02-coroutines/) | Corrutinas, `Flow` y concurrencia | 2.4 | 1 | `fundamentals`, `cancellation`, `dispatchers`, `channels`, `flow`, `hotflows`, `sync`, `internals`, `testing`, `loom` | ✅ 10 lecciones (B3) |
| [`03-reactive/`](03-reactive/) | Reactor, RxJava y puentes con corrutinas | 2.4 | 2 | `reactor`, `rxjava`, `bridges`, `backpressure` | ✅ 4 lecciones (B3) |
| [`04-data/`](04-data/) | Bases de datos relacionales | 2.4 | 2 | `jdbc` (SQLite, PostgreSQL, MySQL), `jpa`, `exposed`, `jooq`, `r2dbc`, `sqldelight` | ✅ 8 lecciones (B8) |
| [`05-testing/`](05-testing/) | Pruebas | 2.4 | 2 | `kotest`, `mockk`, `assertions`, `testcontainers` | ✅ 4 lecciones (B8) |
| [`06-compiler/`](06-compiler/) | Bytecode, reflexión, KSP y plugins del compilador | 2.4 | 2 | `bytecode`, `reflection`, `ksp`, `compilerplugins` | ✅ 4 lecciones (B8) |
| [`07-design/`](07-design/) | Idioms, patrones, FP y arquitectura | 2.4 | 1 | `idioms`, `gof`, `fp`, `architecture` | ✅ 4 lecciones (B9) |
| [`08-build/`](08-build/) | Gradle, calidad, docs y empaquetado | 2.4 | 5 | `gradle`, `quality`, `docs`, `packaging` | ✅ 4 lecciones (B9) |
| [`09-spring/`](09-spring/) | Spring Boot y WebFlux | 2.4 | 3 | `boot`, `springdata`, `webflux`, `springtesting` | ✅ 4 lecciones (B6; Spring Boot 4.2, un módulo por lección) |
| [`10-ktor/`](10-ktor/) | Ktor | 2.4 | 3 | `server`, `client`, `ktortesting` | ✅ 3 lecciones (B6; Ktor 3.6.2, un módulo con paquetes) |
| [`11-multiplatform/`](11-multiplatform/) | Kotlin Multiplatform y Compose | 2.4 | 4 | `kmp`, `composemp`, `shared`, `web` | ✅ 4 lecciones (B7) |
| [`12-android/`](12-android/) | Android | 2.4 | 4 (fuera del composite) | `android`, `compose`, `architecture`, `androiddata`, `di`, `background`, `androidtesting` | ✅ 7 lecciones (B7) |
| [`13-spring-api/`](13-spring-api/) | API Spring de punta a punta (MVC y reactiva) | 2.4 | 3 | `mvc`, `reactive` (sabores opcionales) | ✅ 2 sabores con el mismo contrato (B6′) |
| [`20-legacy-kotlin14/`](20-legacy-kotlin14/) | Legacy: Android clásico y Boot 2.3–2.4 | 1.4.32 | 6 | `language14`, `coroutines14`, `android14`, `migration14` | ✅ 4 lecciones (B5; Gradle 6.8.3, JDK 11) |
| [`21-legacy-kotlin16/`](21-legacy-kotlin16/) | Legacy: Spring Boot 2.7 con `javax` | 1.6.21 | 6 | `language16`, `boot27`, `migration16` | ✅ 3 lecciones (B5; Gradle 7.6.4, JDK 17, `boot27` en Boot 2.7.18) |
| [`22-legacy-kotlin19/`](22-legacy-kotlin19/) | Legacy: el último K1 y la migración a K2 | 1.9.22 | 6 | `language19`, `k2migration`, `compat` | ✅ 3 lecciones (B5), humo y notas |
| [`25-interview/`](25-interview/) | Simulacros y revisión de PRs | 2.4 | 1 | `livecoding`, `prreview` | ✅ 2 lecciones (B9) |
| [`26-kotlin-next/`](26-kotlin-next/) | Radar de la siguiente versión | 2.5 | 1 (fuera del composite) | `kotlin25` | ✅ 1 lección (B10) |
| [`27-dragons/`](27-dragons/README.md) | Los dos jefes finales 🐉 | 2.4 | 1 (fuera del composite; pruebas en rojo hasta resolverlos) | `01-mini-coroutines`, `02-fullstack` | ✅ 2 arneses (B10; sin solución) |

Las secciones sin build tienen solo un `.gitkeep`. La numeración y los cortes legacy siguen abiertos a revisión
(sección 10 del plan).

[↑ Volver al índice](#índice)

## Versiones

Fijadas a propósito; el detalle, los tracks legacy y cómo actualizarlas están en [`docs/Versions.md`](docs/Versions.md):

| Pieza | Versión |
|---|---|
| Kotlin (plugins `jvm`, `serialization`, `jpa`, `allopen`) | 2.4.21 |
| kotlinx-serialization-json | 1.13.0 |
| Kermit (logging) | 2.2.0 |
| JSpecify (anotaciones de nulabilidad, `01-language`) | 1.0.1 |
| JDK (toolchain) | 21 |
| Gradle (wrapper) | 9.9.1 |

Agregado para las lecciones de bases de datos y pruebas: sqlite-jdbc 3.54.1.0, PostgreSQL JDBC 42.7.14,
mysql-connector-j 26.10.0, Hibernate ORM 7.4.15.Final, H2 2.5.252, slf4j-simple 2.0.20 y el BOM de JUnit 5.14.4.

Agregado para backend web (B6): Spring Boot 4.2.0 (su BOM fija Spring Framework 7.1, Jackson 3, JUnit 6.1.3 en
`09-spring` y coincide con la base en Kotlin, coroutines, Hibernate, Reactor y drivers), r2dbc-spi 1.0.0, r2dbc-pool
1.0.2, r2dbc-h2 1.1.0, r2dbc-postgresql 1.1.3, r2dbc-mysql (io.asyncer) 1.4.3, Testcontainers 2.0.5, SpringMockK 5.0.1,
Ktor 3.6.2 (BOM), springdoc-openapi 3.3.0, Resilience4j 2.4.0, EhCache 3.12.0, Caffeine 3.3.1 y la imagen
`valkey/valkey:9.2.2-alpine`.

Agregado para datos, pruebas y compilador (B8): Exposed 1.6.1, jOOQ 3.21.10 (con su plugin de Gradle y
`jooq-meta-extensions` para generar desde DDL) y SQLDelight 2.4.1 en `04-data`; Kotest 6.2.7, MockK 1.14.13, AssertK 0.28.1, power-assert (plugin de Kotlin 2.4.21)
y Testcontainers 2.0.5 con PostgreSQL 17.2 y MySQL 8.4.3 en `05-testing`; KSP 2.3.15, KotlinPoet 2.4.0,
kotlin-compile-testing (kctfork) 0.15.0, kotlin-reflect y kotlin-compiler-embeddable 2.4.21 en `06-compiler`.

Agregado para diseño, build y entrevistas (B9): Arrow 2.3.0 (`arrow-core`, `arrow-optics` y su plugin de KSP) en `07-design`;
detekt 1.23.8, ktlint 1.8.0 (plugin ktlint-gradle 15.0.1), Kover 0.9.11, Dokka 2.3.1, Shadow 9.6.1, GraalVM Native Build
Tools 1.1.21 y GraalVM CE 21.0.2 (por SDKMAN, solo para la imagen nativa) en `08-build`, la única sección con catálogo de
versiones y `build-logic`.

Agregado para corrutinas y reactivo (B3): kotlinx-coroutines 1.11.0 (`-core`, `-test`, `-reactor`, `-rx3`),
Turbine 1.2.1, atomicfu 0.33.0, el BOM de Reactor 2026.0.0 (reactor-core 3.9.0), reactor-kotlin-extensions 1.3.3,
RxJava 3.1.12 y RxKotlin 3.0.1.

[↑ Volver al índice](#índice)

## Lecciones

Paquete raíz: `dev.raul.oskar.learning.kotlin`. Cada subpaquete tiene su `Main.kt` y su `Exercises.md` en
`<sección>/src/main/kotlin/…/<subpaquete>/`, y sus pruebas en el mismo paquete bajo `<sección>/src/test/kotlin`.
Las lecciones 1–9, 14 y 29–34 están en `01-language`; la 43 (`r2dbc`) y las 55–57 (`exposed`, `jooq`, `sqldelight`) en `04-data`, con las de bases de datos; las 58–61 (`kotest`, `mockk`, `assertions`, `testcontainers`), en `05-testing`; las 62–65 (`bytecode`, `reflection`, `ksp`, `compilerplugins`), en los subproyectos de `06-compiler`; las 66–69 (`idioms`, `gof`, `fp`, `architecture`), en `07-design`; las 70–73 (`gradle`, `quality`, `docs`, `packaging`), en los subproyectos de `08-build`; las 74–75 (`livecoding`, `prreview`), en `25-interview`; las 76–82, en los módulos de `12-android`, y las 83–86, en los de `11-multiplatform` (las dos fuera del composite, con su propio wrapper); las 44 y 47–49 (`boot`, `springdata`, `springtesting`, `webflux`) en los módulos de `09-spring`; las 50–52, en `10-ktor`; las 53–54, los dos sabores de `13-spring-api`; las 35–38, en el track `20-legacy-kotlin14` (Kotlin 1.4.32), la 39 y las 45–46, en `21-legacy-kotlin16` (Kotlin 1.6.21), y las 40–42, en `22-legacy-kotlin19` (Kotlin 1.9.22); las de bases de datos (10–13), en `04-data`; las de corrutinas (15–24),
en `02-coroutines`, y las de reactivo (25–28), en `03-reactive`; cada una de esas dos secciones trae su propio paquete
`cases` (copias mínimas de `Money` y de los casos). Cada una tiene su
**guía** en [`docs/lessons/`](docs/lessons/README.md): por dónde empezar a leer, qué muestra cada archivo y qué prueba
lo demuestra. Los datos de los casos (`ticks.json`, `bank-statement.csv`, `ledger-movements.csv`, `fx-rates.json`) los
genera el paquete `datagen` con semilla fija: `./gradlew -p 01-language run -Plesson=datagen`. Las órdenes del libro
no van en un archivo: las pruebas las piden al vuelo con `orderStream(seed, count)`.

| # | Subpaquete | Qué repasa | Ejercicios | 🎯 |
|---|---|---|---|---|
| 1 | `basics` | Tipos numéricos, conversiones explícitas, overflow, `BigDecimal` (escala, redondeo, nunca desde `Double`), `Money` del Banco con operadores y moneda, `Char`, `==` frente a `===`, `Any`/`Unit`/`Nothing`, smart casts | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/basics/Exercises.md) | 5 |
| 2 | `control` | `if`/`when` como expresiones, rangos (`..`, `..<`, `until`, `downTo`, `step`), tramos de comisión con `when`, bucles, etiquetas `break@`, algoritmos de pizarra (gcd, primos, búsqueda binaria sobre precios, two-sum, paréntesis) | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/control/Exercises.md) | 4 |
| 3 | `strings` | Plantillas, raw strings, `buildString`, `substringBefore/After`, regex con grupos con nombre sobre cuentas `ACC-…`, mensajes estilo FIX, `replace` con lambda y lookbehind. **La trampa de `split("\\/")`** | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/strings/Exercises.md) | 3 |
| 4 | `oop` | Cuentas con `init`, setters privados, `open`/`abstract`; `Order` sellado + `when` exhaustivo; enums con `companion` y `of`; `object`, `data class`, `value class` (`TransferId`), operadores, delegación `by`, `lazy` | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/oop/Exercises.md) | 4 |
| 5 | `io` | `Path` + `kotlin.io.path`, `useLines`, `use {}`, recursos del classpath, CSV con comillas, conciliación exacta del extracto bancario, consola testeable, Kermit | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/io/Exercises.md) | 3 |
| 6 | `collections` | Solo lectura frente a mutable, listas, sets, mapas (`getOrPut`), `TreeMap` de cierres, libro de órdenes con `TreeMap` + `ArrayDeque`, `PriorityQueue`, arrays | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/collections/Exercises.md) | 5 |
| 7 | `functional` | Tipos función, closures, composición, lambdas con receptor, `reified`, `Result`, scope functions, `fun interface`, pipelines sobre ticks (`groupBy`, `groupingBy`, `partition`, vela con `fold`), secuencias perezosas | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/functional/Exercises.md) | 6 |
| 8 | `json` | kotlinx-serialization sobre el feed `ticks.json`: `@SerialName`, `explicitNulls`, `ignoreUnknownKeys`, defaults, `MarketEvent` sellado, serializadores para `BigDecimal`/`LocalDate`, árbol `JsonElement` | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/json/Exercises.md) | 4 |
| 9 | `datetime` | `java.time` con el calendario del Mercado: parseo estricto `MM/dd/uuuu`, día de mercado en Nueva York, sesión y horario de verano, feriados, `Clock` inyectado, ventana de 7 días, cierre de mes | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/datetime/Exercises.md) | 5 |
| 10 | `jdbc.sqlite` | Ledger del Banco con JDBC común (asientos de doble partida, transferencia en una transacción, `CHECK` que revierte) + dialecto SQLite (sin servidor) | [40 + ⚡, compartidos](04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/jdbc/Exercises.md) | — |
| 11 | `jdbc.postgres` | Mismo ledger en PostgreSQL (`READ COMMITTED`, actualización perdida) + `RETURNING`, `= ANY(array)`, `jsonb` | ↑ | — |
| 12 | `jdbc.mysql` | Mismo ledger en MySQL (`REPEATABLE READ`) + `ON DUPLICATE KEY`, `LAST_INSERT_ID()`, foreign keys a nivel de tabla | ↑ | — |
| 13 | `jpa` | Hibernate 7 sin Spring sobre el ledger: entidades en Kotlin, cascade, `orphanRemoval`, N+1 y `join fetch`, dirty checking, `LazyInitializationException`, `@Version`, UPDATE masivo | [40 + ⚡](04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/jpa/Exercises.md) | — |
| 14 | `exceptions` | Sin checked exceptions, `try`/`throw` como expresiones, `require`/`check`/`error`, sin multi-catch (`when` en el catch), `BankException` sellada con `cause` y su traducción a HTTP, `TransferService`, `Result`/`runCatching` (y su trampa con `CancellationException`), validación que acumula errores, `use` y suppressed, `@Throws` para Java | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/exceptions/Exercises.md) | 4 |
| 15 | `fundamentals` | Funciones `suspend` (que no cambian de hilo), `launch`/`async`/`runBlocking`, `coroutineScope` y structured concurrency, jerarquía de `Job`, fan-out de cotizaciones del Mercado y saldo + tasa del Banco en paralelo, la fuga de `GlobalScope`, tiempo virtual con `runTest` | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/fundamentals/Exercises.md) | — |
| 16 | `cancellation` | Cancelación cooperativa (`ensureActive`), la trampa de atrapar `CancellationException`, `withTimeout`/`withTimeoutOrNull` y su error de dominio, compensación de una transferencia con `NonCancellable`, `supervisorScope`, `CoroutineExceptionHandler` en la raíz, `launch(SupervisorJob())` (deprecado en 1.11.0) | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/cancellation/Exercises.md) | — |
| 17 | `dispatchers` | `Default`/`IO` (y que comparten hilos), JDBC simulado con `withContext`, `limitedParallelism` del tamaño del pool, hilos virtuales como dispatcher, `ThreadLocal` y `asContextElement`, `Unconfined`, confinamiento con `limitedParallelism(1)`, dispatcher inyectado | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/dispatchers/Exercises.md) | — |
| 18 | `channels` | `Channel` como `BlockingQueue` que suspende, capacidades (*rendezvous*, buffer, `UNLIMITED`), `close` y `for`, `produce`, *fan-out*/*fan-in*, `select` con tiempo límite, el libro de órdenes del Mercado como actor (precio-tiempo, ejecuciones parciales, sin locks) | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/channels/Exercises.md) | — |
| 19 | `flow` | `Flow` frío, backpressure por suspensión, operadores propios con estado (limpieza del feed, velas, alertas), `flowOn` y la invariante de contexto, `catch` aguas arriba, `callbackFlow`, `buffer`/`conflate` con un consumidor lento, Turbine | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/flow/Exercises.md) | — |
| 20 | `hotflows` | `StateFlow` (valor actual, `equals`, conflación, `update`) y `SharedFlow` (replay, eventos perdidos, buffer y descarte), tablero de precios y alertas, saldos en vivo del Banco, `stateIn` con `WhileSubscribed(5000)` | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/hotflows/Exercises.md) | — |
| 21 | `sync` | Carreras de datos frente a intercalaciones, `@Volatile` y el JMM, `Mutex` (no reentrante, sin `suspend` dentro de `synchronized`), deadlock de transferencias y orden de locks, `Semaphore`, atómicos de Java, atomicfu y la stdlib, confinamiento y su límite, `getOrPut` frente a `computeIfAbsent` | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/sync/Exercises.md) | — |
| 22 | `internals` | CPS y `COROUTINE_SUSPENDED`, la máquina de estados (`label`, variables como campos), `startCoroutine` sin kotlinx, callbacks a `suspend` con cancelación, doble reanudación, `sequence`, elementos propios del contexto | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/internals/Exercises.md) | — |
| 23 | `testing` | `runTest` y tiempo virtual, `advanceTimeBy`/`runCurrent`/`advanceUntilIdle`, dispatcher inyectado (y el `IO` fijo que escapa), Standard frente a Unconfined, `backgroundScope`, Turbine y la conflación de `StateFlow`, `setMain`, una hora de sesión en milisegundos | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/testing/Exercises.md) | — |
| 24 | `loom` | Hilos de plataforma, hilos virtuales, corrutinas y corrutinas sobre hilos virtuales con el mismo trabajo; qué trae cada modelo; el *pinning* de `synchronized` en el JDK 21 medido | [40 + ⚡](02-coroutines/src/main/kotlin/dev/raul/oskar/learning/kotlin/loom/Exercises.md) | — |
| 25 | `reactor` | `Mono`/`Flux` desde Kotlin, *lazy*, vacío frente a `null` (Reactor 3.9 con JSpecify: Kotlin ve los `null` en compilación), `block()` prohibido en hilos no bloqueantes, concurrencia de `flatMap`, el pipeline del feed (limpieza, velas, cruces) con estado por suscripción, `StepVerifier` en tiempo virtual | [40 + ⚡](03-reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/reactor/Exercises.md) | — |
| 26 | `rxjava` | Los cinco tipos, error sin `onError`, `subscribeBy` y `CompositeDisposable` de RxKotlin, `subscribeOn`/`observeOn`, `null` desde platform types, `TestScheduler`, el mismo pipeline y la migración incremental a corrutinas (`await`, `asFlow`, `rxSingle`) | [40 + ⚡](03-reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/rxjava/Exercises.md) | — |
| 27 | `bridges` | `awaitSingle`/`awaitSingleOrNull`, `asFlow`, `mono { }`, `flux { }`, `asFlux`; cancelación, contexto (`ReactorContext`) y backpressure cruzando en las dos direcciones | [40 + ⚡](03-reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/bridges/Exercises.md) | — |
| 28 | `backpressure` | `request(n)` frente a suspensión; buffer acotado, descarte y último valor en Reactor, `Flowable` y `Flow` (con lo que llega en cada caso medido); `Observable` sin backpressure; relojes sin demanda | [40 + ⚡](03-reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/backpressure/Exercises.md) | — |
| 29 | `generics` | Varianza en la declaración (`Source<out T>`, `Handler<in T>`) y en el uso, proyección estrella, borrado y `reified` (`decode<List<Tick>>`), arreglos covariantes de la JVM, cotas con `where`, `T & Any`, guion bajo, `typealias` (también anidado), `OrderBook<O : Order>` genérico | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/generics/Exercises.md) | — |
| 30 | `inline` | Qué copia `inline`, returns no locales, `break`/`continue` en lambdas, `noinline`, `crossinline` (y la excepción que escapa en otro hilo), `@PublishedApi`, contratos (y uno falso), `AccountId`/`Cents` como `value class`: nombres alterados y cuándo se boxean | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/inline/Exercises.md) | — |
| 31 | `delegation` | Delegación de clase (`AuditedLedger : Ledger by inner`) y la trampa de `this`, el delegado fijo, `lazy` y sus modos, `observable` y `vetoable`, `by map` y sus fallas tardías (también el número truncado), `lateinit` y `notNull`, `by this::status`, campo de respaldo explícito `[2.4]`, delegados propios y `provideDelegate` | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/delegation/Exercises.md) | — |
| 32 | `dsl` | Lambdas con receptor, `journalEntry { }` que rechaza un asiento desbalanceado, el builder que escapa, `@DslMarker`, `buildString`/`buildList`, plantillas con `$$` `[2.2]`, parámetros de contexto `[2.4]` y el retiro de los context receivers | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/dsl/Exercises.md) | — |
| 33 | `interop` | Platform types (el NPE que viaja y el chequeo en el borde), JSpecify como error `[2.1]`, excepciones comprobadas en las dos direcciones, `object`/`companion` con `@JvmStatic`, `@JvmField`, `const`, `@JvmOverloads`, `@file:JvmName`, `@Throws`, `default` `[2.2]`, `@JvmRecord`, listas de solo lectura que Java modifica; Java y Kotlin en el mismo módulo, una prueba en Java y `javap` desde la prueba | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/interop/Exercises.md) | — |
| 34 | `kotlin2` | Lo de 2.0 a 2.4 con su etiqueta medida: smart casts de K2, guardas `[2.2]`, exhaustividad por flujo de datos `[2.3]`, `Uuid` `[2.4]`, `Instant`/`Clock` `[2.3]`, hex y Base64 `[2.2]`, `enumEntries`, `@SubclassOptInRequired` `[2.1]`, lo de 2.4 junto, lambdas con `invokedynamic`; cuatro pruebas nuevas en `scripts/version-probes.sh` | [40 + ⚡](01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotlin2/Exercises.md) | — |
| 35 | `language14` | Kotlin 1.4.32 de verdad: lo que no existía (`Result` como retorno, `value class`, `sealed interface`, `lowercase`, `Char.code`, `entries`) y cómo se escribía, los dos niveles de opt-in, `inline class` experimental, `jvmTarget` 1.6 medido en el `.class`, lambdas como clases; lo que 1.4 sí trajo (`fun interface`, coma final, `ArrayDeque`) | [40 + ⚡](20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/language14/Exercises.md) | — |
| 36 | `coroutines14` | `BroadcastChannel` y `ConflatedBroadcastChannel` (kotlinx-coroutines 1.4.3) frente a `SharedFlow`/`StateFlow`: el tablero de precios en las dos versiones con la misma batería en `runBlockingTest`, la suscripción que hay que cancelar y la diferencia de valores repetidos | [40 + ⚡](20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/coroutines14/Exercises.md) | — |
| 37 | `android14` | Android de 2020 leído y simulado en la JVM: fragmentos con synthetics, kapt, `@Parcelize` viejo y `AsyncTask`; un Android de juguete que reproduce la vista nula después de `onDestroyView`, los ids repetidos entre layouts y el resultado entregado a una pantalla destruida; ViewBinding y su patrón `_binding` | [40 + ⚡](20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/android14/Exercises.md) | — |
| 38 | `migration14` | De 1.4 a 1.6 (y a 2.4) por saltos chicos, medidos con `scripts/migration-hops.sh` (cada `kotlinc` de SDKMAN): el catálogo de lo que rompe cada salto, lo que el compilador no avisa y la mini app en el subconjunto que compila sin avisos de 1.4.31 a 2.4.21 (con la diferencia de la "ß") | [40 + ⚡](20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration14/Exercises.md) | — |
| 39 | `language16` | Kotlin 1.6.21 (el de Spring Boot 2.7) sobre el dominio de transferencias: lo que ya tiene (`value class`, `sealed interface`, `Result`, `buildList`, `Duration`), lo que falta (`min()` no nulo, `T & Any`, `data object`, smart casts de K2), el `when` sin rama que avisa y en 1.7 falla, la toolchain que fija el `jvmTarget` | [40 + ⚡](21-legacy-kotlin16/src/main/kotlin/dev/raul/oskar/learning/kotlin/language16/Exercises.md) | — |
| 40 | `language19` | Kotlin 1.9.22, el último K1: lo que ya tiene (`data object`, `entries`, `..<`, `T & Any`, `value class` genérica) y lo que no, separado en "de K2" (smart casts, lambdas `invokedynamic`) y "de 2.1 a 2.4" (guardas, `$$`, `Uuid`, context parameters), escrito como lo exige K1 | [40 + ⚡](22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/language19/Exercises.md) | — |
| 41 | `k2migration` | El paso A7 (1.9.22 → 2.4.21) como método: subpasos, pruebas en cada uno, los tres avisos nuevos reproducidos y medidos versión por versión (llegaron en 2.3, no en 2.0), el `!!` que depende del módulo y el `toString()` de las lambdas que cambia sin aviso | [40 + ⚡](22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/k2migration/Exercises.md) | — |
| 42 | `compat` | `@Metadata` y `.kotlin_module` leídos sin `kotlin-reflect`, la metadata de una versión hacia adelante, `-language-version` y `-api-version` con su piso, y lo que rompe binarios sin romper el código fuente (`$default`, `@JvmOverloads`, `inline`, `const`) | [40 + ⚡](22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/compat/Exercises.md) | — |
| 43 | `r2dbc` | El ledger del Banco con R2DBC y corrutinas en H2, PostgreSQL y MySQL con el mismo contrato: `suspend` y `Flow` en vez de bloquear, el marcador de parámetros de cada driver, la transacción que vive en la conexión, el `Flow` frío que devuelve la conexión al pool al cancelar, y cuándo R2DBC no gana frente a JDBC con hilos virtuales | [40 + ⚡](04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/r2dbc/Exercises.md) | — |
| 44 | `boot` | La API de transferencias con Spring Boot 4: `kotlin-spring` y los proxies, inyección por constructor, `@ConfigurationProperties` inmutables (y el YAML que pierde la escala), `@field:` y el destino por defecto de las anotaciones que cambió en 2.4 (medido), Jackson 3 sin el módulo de Kotlin, `ProblemDetail` y el DSL de MockMvc | [40 + ⚡](09-spring/boot/src/main/kotlin/dev/raul/oskar/learning/kotlin/boot/Exercises.md) | — |
| 45 | `boot27` | La API de `09 · boot` en Spring Boot 2.7.18 (Kotlin 1.6.21, `javax`, Hibernate 5.6, PostgreSQL) con el mismo contrato HTTP: `@ConstructorBinding` obligatoria (medido: sin ella el bean no arranca), el `Problem` RFC 7807 a mano (sin `ProblemDetail`), `UNPROCESSABLE_ENTITY`, la base desde el contenedor `k16` por `host.docker.internal` | [40 + ⚡](21-legacy-kotlin16/boot27/src/main/kotlin/dev/raul/oskar/learning/kotlin/boot27/Exercises.md) | — |
| 46 | `migration16` | De Boot 2.7 a 3 (y a 4) por pasos con el contrato en verde: las versiones que fija cada Boot (medidas), el inventario de `javax`, qué paquetes pasan a `jakarta` y cuáles son del JDK (`javax.crypto`, `javax.transaction.xa`), una reescritura de `import` con notas para lo manual | [40 + ⚡](21-legacy-kotlin16/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration16/Exercises.md) | — |
| 47 | `springdata` | El ledger con Spring Data JPA contra PostgreSQL en Testcontainers (`@ServiceConnection`): `findByIdOrNull`, consultas derivadas que fallan al arrancar, proyecciones, N+1 contado (6 sentencias frente a 1 con `@EntityGraph`), OSIV apagado, `@Transactional` y la llamada interna, `@Retryable` del núcleo de Spring 7 contra `@Version`, `save()` y el `SELECT` previo, `JdbcClient` | [40 + ⚡](09-spring/springdata/src/main/kotlin/dev/raul/oskar/learning/kotlin/springdata/Exercises.md) | — |
| 48 | `springtesting` | Probar las apps de `boot` y `springdata` a cada nivel: dos *test suites* porque juntas se pisan (medido), `@WebMvcTest` con `@MockkBean` (SpringMockK), `RestTestClient` de Spring 7 con `expectBody<T>()`, la caché de contextos medida, `@DataJpaTest` con Testcontainers y rollback | [40 + ⚡](09-spring/springtesting/src/test/kotlin/dev/raul/oskar/learning/kotlin/springtesting/Exercises.md) | — |
| 49 | `webflux` | WebFlux con corrutinas sobre Netty: handlers `suspend` y `Flow`, el feed del Mercado por SSE (llega de a uno) frente al mismo `Flow` como JSON (se junta), el *event loop* que no se bloquea (`webflux-http-nio-N`, medido) y `withContext(Dispatchers.IO)`, el contexto de Reactor que llega a la corrutina, `coRouter` y `WebClient` con `awaitBody` | [40 + ⚡](09-spring/webflux/src/main/kotlin/dev/raul/oskar/learning/kotlin/webflux/Exercises.md) | — |
| 50 | `server` | El servidor de precios del Mercado con Ktor: módulo como función de extensión, rutas con DSL, plugins (`ContentNegotiation`, `StatusPages`, JWT, WebSockets) y su orden, `call.receive` una sola vez, un WebSocket por suscriptor sobre un `SharedFlow` con `DROP_OLDEST`, alertas por cruce y la sesión que no se enteraba del cierre (medido) | [40 + ⚡](10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/server/Exercises.md) | — |
| 51 | `client` | El cliente de Ktor (CIO): un `HttpClient` reutilizado, `expectSuccess`, reintentos con espera exponencial solo para lo seguro (GET o POST con clave de idempotencia, que viaja igual en cada reintento), tiempos límite y su producto con los reintentos, todo contado con `MockEngine` | [40 + ⚡](10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/client/Exercises.md) | — |
| 52 | `ktortesting` | `testApplication` sin puertos, el cliente real sobre `client.engine` (servidor y cliente juntos en memoria), el modelo `@Serializable` como contrato (un campo renombrado falla con `JsonConvertException`), `MockEngine` frente a WireMock, WebSockets que se cierran y no dejan colectores | [40 + ⚡](10-ktor/src/main/kotlin/dev/raul/oskar/learning/kotlin/ktortesting/Exercises.md) | — |
| 53 | `mvc` (`13-spring-api`) | La API de transferencias lista para producción en Spring MVC: contrato HTTP compartido, JWT HMAC emitido por la propia API, Flyway con `validate` (el `CHAR(3)` que no deja arrancar), idempotencia en la base, `@Retryable` del núcleo + circuit breaker de Resilience4j, EhCache 3 por JCache con *off-heap* y Valkey, springdoc y Actuator, PostgreSQL y Valkey en Testcontainers | [40 + ⚡](13-spring-api/mvc/src/main/kotlin/dev/raul/oskar/learning/kotlin/mvc/Exercises.md) | — |
| 54 | `reactive` (`13-spring-api`) | La misma API con WebFlux, `suspend` y R2DBC, con el mismo contrato: `@Version Long?` (con `Long` primitivo, `save` hace INSERT: medido), Flyway por JDBC, Caffeine asíncrona para `@Cacheable` en `suspend`, Valkey reactivo, `@Retryable` que no reintenta un `suspend` (medido) y el breaker con `executeSuspendFunction` | [40 + ⚡](13-spring-api/reactive/src/main/kotlin/dev/raul/oskar/learning/kotlin/reactive/Exercises.md) | — |
| 55 | `exposed` | El ledger del Banco con Exposed 1.x en H2, PostgreSQL y MySQL con el mismo contrato: el esquema en Kotlin (`IdTable`, `LongIdTable`, CHECK, foreign keys), el DSL tipado (lotes, update relativo, JOIN, `CASE`, upsert por motor), `transaction { }` como receptor, `suspendTransaction`, la capa DAO con su caché por transacción, el N+1 y `with()`, y el SQL registrado con `SqlLogger` | [40 + ⚡](04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/exposed/Exercises.md) | — |
| 56 | `jooq` | jOOQ con código generado desde `schema.sql` (`DDLDatabase`, sin base en el build) en H2, PostgreSQL y MySQL: el ledger con `transactionResult`, upsert emulado por dialecto, `fetchOne`/`fetchAny`, el DDL traducido con el parser, y la analítica del Mercado (VWAP diario y media móvil con ventana `ROWS`) comparada uno a uno con el cálculo en memoria | [40 + ⚡](04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/jooq/Exercises.md) | — |
| 57 | `sqldelight` | La capa local de la app en SQLite: consultas `.sq` con tipos generados, un `ColumnAdapter`, centavos en vez de decimales, transacciones, `INSERT OR IGNORE` (y su trampa con los CHECK), consultas reactivas que se repiten por tabla, y la migración `1.sqm` verificada al compilar contra la foto `1.db` | [40 + ⚡](04-data/src/main/kotlin/dev/raul/oskar/learning/kotlin/sqldelight/Exercises.md) | — |
| 58 | `kotest` | Kotest 6 sobre JUnit Platform junto a `kotlin.test`: estilos (`FunSpec`, `DescribeSpec`, `StringSpec`, `BehaviorSpec`), `withData`, el aislamiento de una sola instancia, y las propiedades del libro de órdenes del Mercado con un error sembrado que Kotest encuentra y achica (de 13 a 6 órdenes: el *shrinker* de listas no quita del medio), la semilla y `BigDecimal` con `shouldBe` | [40 + ⚡](05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotest/Exercises.md) | — |
| 59 | `mockk` | El `TransferService` del Banco aislado con MockK: `coEvery`/`coVerify` para `suspend`, `slot`, `confirmVerified`, `mockkObject` y la JVM contaminada, `mockkStatic` y el nombre `FeesKt`, el mock relajado que acredita 0.00, el NPE del `any()` de Mockito desde Kotlin, y *fakes* que prueban estado | [40 + ⚡](05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/mockk/Exercises.md) | — |
| 60 | `assertions` | El mismo error contado por `kotlin.test`, Kotest, AssertK y power-assert: el mensaje que cambia según el `Asserter`, el diff por campo, `prop`, `assertSoftly`/`assertAll`, power-assert solo en las funciones configuradas, escala de `BigDecimal` y tolerancia de `Double` | [40 + ⚡](05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/assertions/Exercises.md) | — |
| 61 | `testcontainers` | PostgreSQL 17.2 y MySQL 8.4.3 desechables desde la prueba: puerto aleatorio, un contenedor por prueba, por clase (`companion` + `@JvmField`) o para la suite, el contrato del ledger en los dos motores, la actualización perdida y `SELECT … FOR UPDATE`, y el aislamiento por defecto que difiere entre motores | [40 + ⚡](05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/testcontainers/Exercises.md) | — |
| 62 | `bytecode` | Lo que genera Kotlin leído con `javap` desde la prueba (`ToolProvider`): propiedades y sus accesores, `const`/`companion`/`@JvmStatic`, `$default`, `data class` y `@JvmRecord`, `value class` y los nombres alterados (`deposit-dL3Y59s`), lambdas con `invokedynamic`, `inline` (cuántas instrucciones cuesta), `access$` y `@Metadata` | [40 + ⚡](06-compiler/bytecode/src/main/kotlin/dev/raul/oskar/learning/kotlin/bytecode/Exercises.md) | — |
| 63 | `reflection` | `KClass` frente a `Class`, qué funciona sin `kotlin-reflect` (una *test suite* sin la librería), un mapper genérico con `callBy` y parámetros por defecto, `typeOf`, y el costo medido (a mano ~50 ns por fila frente a ~400 con reflexión) | [40 + ⚡](06-compiler/reflection/src/main/kotlin/dev/raul/oskar/learning/kotlin/reflection/Exercises.md) | — |
| 64 | `ksp` | Un procesador KSP2 con KotlinPoet que genera builders, con errores que señalan el símbolo, aislado frente a agregado, probado en memoria con kotlin-compile-testing y usado por una app consumidora; por qué kapt es lento | [40 + ⚡](06-compiler/ksp/app/src/main/kotlin/dev/raul/oskar/learning/kotlin/ksp/Exercises.md) | — |
| 65 | `compilerplugins` | all-open, no-arg, kotlinx-serialization y power-assert medidos en las pruebas, y un plugin propio de K2 (un *checker* FIR que avisa de una entidad JPA declarada `data class`) atado a 2.4.21 | [40 + ⚡](06-compiler/compilerplugins/src/main/kotlin/dev/raul/oskar/learning/kotlin/compilerplugins/Exercises.md) | — |
| 66 | `idioms` | Kotlin que aprueba una revisión: utilidades → extensiones (resueltas por el tipo declarado), `Optional` → `T?`, banderas → `sealed`, `require`/`check`, listas que no se filtran, parámetros por defecto en vez de Builder, una revisión automática mínima (`review`) y la clase dios del ⚡ para rescatar | [40 + ⚡](07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/idioms/Exercises.md) | — |
| 67 | `gof` | Qué patrones absorbe Kotlin: Strategy como `fun interface`/lambda (y el `enum` con nombre), Visitor como `sealed` + `when`, Decorator con `by`, Builder con parámetros por defecto; Java (`src/main/java`) y Kotlin con la misma batería parametrizada; `object` como estado global, `operator invoke`, Template method y Observer con `StateFlow` | [40 + ⚡](07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/gof/Exercises.md) | — |
| 68 | `fp` | Arrow 2.3: errores del Banco como `sealed`, `Either` y el DSL `Raise` (`either`, `ensure`, `bind`), cortocircuito frente a `zipOrAccumulate`, `Either.catch` en la frontera, la excepción que se escapa de `either`, la traducción a HTTP y optics generadas con KSP | [40 + ⚡](07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/fp/Exercises.md) | — |
| 69 | `architecture` | Hexagonal + DDD en paquetes: el agregado `Account` con invariantes y eventos sellados, `value class` como id, puertos con adaptadores en memoria y JDBC (H2) bajo el mismo contrato y bloqueo optimista, la regla de dependencias comprobada, el outbox con consumidor idempotente y el motor de emparejamiento como núcleo puro | [40 + ⚡](07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/Exercises.md) | — |
| 70 | `gradle` | Kotlin DSL frente a Maven y Groovy, catálogo `libs.versions.toml` (guiones → puntos), `build-logic` incluido con plugins de convención (`learning.kotlin-jvm`…), una tarea perezosa y cacheable (`learning.build-info`), la *configuration cache* y lo que la rompe, probado con Gradle TestKit | [40 + ⚡](08-build/gradle/src/main/kotlin/dev/raul/oskar/learning/kotlin/gradle/Exercises.md) | — |
| 71 | `quality` | detekt (con y sin resolución de tipos: el `!!` solo con `detektMain`), ktlint con `.editorconfig` (también en los scripts), Kover con regla de 80 %, la *baseline* que esconde deuda, cada puerta fallando a propósito en TestKit | [40 + ⚡](08-build/quality/src/main/kotlin/dev/raul/oskar/learning/kotlin/quality/Exercises.md) | — |
| 72 | `docs` | KDoc frente a Javadoc, Dokka 2 con `failOnWarning`, `@sample` que compilan y corren como prueba, `Module.md` (enlaces con nombre completo), lo `internal` fuera del sitio, y el sitio generado revisado por las pruebas | [40 + ⚡](08-build/docs/src/main/kotlin/dev/raul/oskar/learning/kotlin/docs/Exercises.md) | — |
| 73 | `packaging` | El conciliador del Banco como fat jar (Shadow, `META-INF/services` fusionados), distribución de `application`, imagen de jlink (solo `java.base`) y binario nativo de GraalVM (recursos, `kotlin.DeprecationLevel`, metadatos), con tamaños y arranque medidos (6,5 MB / 37 MB / 14,4 MiB) | [40 + ⚡](08-build/packaging/src/main/kotlin/dev/raul/oskar/learning/kotlin/packaging/Exercises.md) | — |
| 74 | `livecoding` | Simulacros de entrevista técnica en Kotlin sobre los casos: ventana de precios (directa O(n·k) frente a colas monótonas O(n), comparadas con datos al azar), top-k por volumen con `PriorityQueue` y el desborde de `Int`, conciliación del extracto como multiconjunto con `getOrPut`, `requireNotNull` frente a `!!`, y la rúbrica con el registro del intento | [40 + ⚡](25-interview/src/main/kotlin/dev/raul/oskar/learning/kotlin/livecoding/Exercises.md) | — |
| 75 | `prreview` | Revisar un PR de Kotlin: seis PRs con errores sembrados (diffs en `resources/prreview`), comentarios anclados con riesgo y pedido, y el PR 01 resuelto: `runCatching` que se traga la cancelación, demostrado con una prueba sobre el código original y sobre la corrección; `data class` con `var` en un `HashSet`, `lateinit` opcional, `!!` | [40 + ⚡](25-interview/src/main/kotlin/dev/raul/oskar/learning/kotlin/prreview/Exercises.md) | — |
| 76 | `android` | Activity y ciclo de vida en Robolectric: la rotación que recrea (un campo se pierde, el `ViewModel` sobrevive), la muerte del proceso (vuelve el `SavedStateHandle`, no la memoria), la fuga de un `Context` en un *singleton*, el hilo principal y el ANR, recursos y permisos (Robolectric niega hasta `INTERNET`), AGP 9 con su Kotlin integrado | [40 + ⚡](12-android/android/src/main/kotlin/dev/raul/oskar/learning/kotlin/android/Exercises.md) | — |
| 77 | `compose` | Compose sobre la lista de tickers: *state hoisting*, `LazyColumn` con y sin `key` (el estado pegado a la posición), recomposiciones contadas (solo la fila del precio; `Quote` estable, una clase con `var` por identidad), `LaunchedEffect` con clave, orden de `Modifier` medido y `remember` | [40 + ⚡](12-android/compose/src/main/kotlin/dev/raul/oskar/learning/kotlin/compose/Exercises.md) | — |
| 78 | `architecture` | `ViewModel` con `StateFlow` y estado sellado, `asStateFlow`, eventos de una vez por `Channel` frente al aviso guardado como estado, `flowWithLifecycle`, Turbine con `Dispatchers.setMain`, y navegación con rutas tipadas probada con `TestNavHostController` | [40 + ⚡](12-android/architecture/src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/Exercises.md) | — |
| 79 | `androiddata` | Room con KSP como fuente de verdad (lectura *offline-first*), la consulta bloqueante en el hilo principal, el `Flow` que emite de más, la migración 1→2 validada con `MigrationTestHelper` contra los esquemas exportados, y DataStore con su instancia única | [40 + ⚡](12-android/androiddata/src/main/kotlin/dev/raul/oskar/learning/kotlin/androiddata/Exercises.md) | — |
| 80 | `di` | El mismo `TransferService` con Hilt (`@HiltAndroidApp`, `@HiltViewModel`, `@BindValue` en Robolectric), con Koin (la dependencia faltante que falla al ejecutar, `verify()`, el *scope* equivocado) y a mano | [40 + ⚡](12-android/di/src/main/kotlin/dev/raul/oskar/learning/kotlin/di/Exercises.md) | — |
| 81 | `background` | WorkManager: `CoroutineWorker` con `success`/`retry`/`failure`, la excepción que no se reintenta, `WorkerFactory` con dependencias, restricciones, espera exponencial, el mínimo de 15 minutos y el trabajo único, con `TestDriver` y `TestListenableWorkerBuilder` | [40 + ⚡](12-android/background/src/main/kotlin/dev/raul/oskar/learning/kotlin/background/Exercises.md) | — |
| 82 | `androidtesting` | La pirámide de pruebas de la pantalla de saldo: unidad, Robolectric (la pantalla con ViewBinding del ⚡ de `android14`), UI de Compose (`testTag` frente a texto traducido, `waitUntil` en vez de `sleep`) e instrumentada en el emulador | [40 + ⚡](12-android/androidtesting/src/main/kotlin/dev/raul/oskar/learning/kotlin/androidtesting/Exercises.md) | — |
| 83 | `kmp` | El dominio común del Banco y el Mercado en `commonMain`: centavos en una `value class` (sin `BigDecimal`), `ACC-…` con mod 97, libro de órdenes sin `TreeMap`, `kotlin.time.Instant`, `expect fun` y `expect class` (Beta) frente a una interfaz inyectada, y la diferencia de `Double.toString` en JS; pruebas en jvm, iOS, js y wasmJs | [40 + ⚡](11-multiplatform/kmp/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/kmp/Exercises.md) | — |
| 84 | `composemp` | El tablero del portafolio con Compose Multiplatform 1.13.0 en escritorio, Wasm e iOS: estado inmutable, recomposición contada fila por fila, `LaunchedEffect` frente a un efecto en el cuerpo, `ViewModel` multiplataforma, recursos tipados y `runComposeUiTest` | [40 + ⚡](11-multiplatform/composemp/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/composemp/Exercises.md) | — |
| 85 | `shared` | El módulo compartido: Ktor client con un motor por plataforma y `MockEngine`, los `.sq` de `04 · sqldelight` en `commonMain` (solo `Watchlist.sq` cambia: `AS Cents`) con `generateAsync`, `distinctUntilChanged` sobre un `Flow` de SQLDelight, el día de mercado en Nueva York con kotlinx-datetime, y lo que falla en el navegador | [40 + ⚡](11-multiplatform/shared/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/shared/Exercises.md) | — |
| 86 | `web` | El motor de comisiones en Kotlin/JS y Kotlin/Wasm: `@JsExport` con `Int` en la frontera, `Long` emulado en JS (medido), `external` y `dynamic` frente a `js(...)` en Wasm, y el tamaño de cada salida (44 KiB / 56 KiB) | [40 + ⚡](11-multiplatform/web/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/web/Exercises.md) | — |
| 87 | `kotlin25` | Kotlin 2.5.0 medido sin subir la base (sección fuera del composite): estable la desestructuración por nombre, `TAU` y `KCallable.container`; experimentales los bloques y extensiones de `companion` (estáticos en la JVM), las clases y objetos `value` completos, `onTrue`/`ifOrNull` y `CodePoint`; diez construcciones nuevas en `version-probes.sh` | [40](26-kotlin-next/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotlin25/Exercises.md) | — |

`jdbc/` (sin subpaquete) tiene lo compartido: el ledger del Banco (`LedgerRepository`), la interfaz `Dialect`, las extensiones
`mapRows` e `inTransaction`, y el recorrido `runDemo`. Las tres bases pasan **la misma batería de pruebas**
(`LedgerRepositoryContract`), así que las diferencias entre motores quedan aisladas en cada `*Dialect`. Por eso
los tres motores comparten un solo `jdbc/Exercises.md`, con cada ejercicio etiquetado por motor (`[todos]`,
`[SQLite]`, `[PG]`, `[MySQL]`).

[↑ Volver al índice](#índice)

## Ejercicios

**3484 ejercicios** en 85 archivos `Exercises.md`, 40 por lección más su ⚡ (fases B2 a B10; `kotlin25`, el radar de 2.5, no lleva ⚡), sin soluciones.

**Semáforo:**

| | Nivel | Qué esperar |
|---|---|---|
| 🟢 | Fácil | Una función, una idea de la lección. 5–15 min |
| 🟡 | Medio | Combina dos o tres ideas o tiene bordes delicados. 15–30 min |
| 🟠 | Difícil | Diseño, algoritmo no trivial o comportamiento que hay que demostrar. 30–90 min |
| 🔴 | Muy difícil | Mini-proyecto o experimento con medición. Una sesión o más |
| 🎯 | Prioritario | Ruta recomendada (ver [Ruta prioritaria](#ruta-prioritaria)). El resto queda para después |

Los tiempos son una estimación, no una medición. En la fase B llegaron las marcas de `java-champion-review`:
⚡ **Saiyajin** (miniproyecto que cierra la lección, con un criterio verificable), 🐉 **jefe final** (cruza
secciones), 🎤 pregunta típica de entrevista y etiquetas de versión (`[2.0]`, `[exp N]`, `[dep N]`, `[rm N]`), con 25
a 40 ejercicios por lección (el 🐉 llega en B10). Las 12 lecciones que ya tenían código las tienen desde B2: los
ejercicios agregados siguen la numeración de los que había y van dentro de su nivel, y el ⚡ es el último número (el
41). Las lecciones nuevas (desde B3) nacen con el mismo formato, numeradas por nivel del 01 al 40.

**Convención para resolverlos:**

- Código en el subpaquete `practice` de la lección: `<sección>/src/main/kotlin/…/<lección>/practice/ExNN<Nombre>.kt`.
- Prueba en el espejo: `<sección>/src/test/kotlin/…/<lección>/practice/ExNN<Nombre>Test.kt`, con `kotlin.test`.
- Cada enunciado trae una **firma sugerida** y los **casos mínimos** que la prueba debe cubrir.
- Si dos ejercicios de la misma lección usan el mismo nombre de función (`describe`, `parse`…), envuelve cada uno
  en un `object ExNN { … }` para que no choquen dentro del paquete `practice`.
- Los ejercicios que dicen "explica en un comentario" se responden en la prueba, junto al caso que lo demuestra.

Ejemplo, para el ejercicio 02 de `basics`:

```kotlin
// 01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/basics/practice/Ex02SafeInt.kt
package dev.raul.oskar.learning.kotlin.basics.practice

fun safeInt(raw: String?): Int? = TODO("ejercicio 02")
```

```kotlin
// 01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/basics/practice/Ex02SafeIntTest.kt
package dev.raul.oskar.learning.kotlin.basics.practice

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class Ex02SafeIntTest {
    @Test
    fun `parses trimmed numbers and rejects garbage`() {
        assertEquals(42, safeInt(" 42 "))
        assertNull(safeInt("4x"))
        assertNull(safeInt(null))
    }
}
```

```bash
./gradlew -p 01-language test --tests '*.basics.practice.*'
```

- Mientras la función tenga `TODO(...)`, la prueba falla con `NotImplementedError`: así se sabe qué falta.
- Gradle no compila los `Exercises.md` aunque estén en `src/main/kotlin`, porque solo toma los `.kt`.

[↑ Volver al índice](#índice)

## Ruta prioritaria

43 ejercicios 🎯, ordenados para seguir los casos de punta a punta ([`docs/Casos.md`](docs/Casos.md)): los bloques 1
a 4 con el feed del Mercado (`ticks.json`: leerlo, limpiar nulos y fechas, agrupar por ticker y día, ventanas y
estadística) y el bloque 5 con una transferencia del Banco (el manejo de errores que se revisa en un PR). Si el tiempo
no alcanza, haz primero los marcados con **★**: son 15 y cubren el recorrido completo. Es la ruta 1 de
[`docs/Rutas.md`](docs/Rutas.md), donde están también las rutas por objetivo (backend, Spring, móvil…) y la completa.

**Bloque 1: leer los datos**

| ★ | Lección | # | Ejercicio |
|---|---|---|---|
| ★ | `json` | 02 | 🟢 Claves con guiones (`bid-price` con `@SerialName`) |
| ★ | `json` | 03 | 🟢 Campo que falta (`explicitNulls`) |
| | `json` | 01 | 🟢 Ida y vuelta |
| | `json` | 08 | 🟡 Cargar `ticks.json` con tolerancia |
| | `io` | 01 | 🟢 Recurso del classpath |
| | `io` | 07 | 🟢 Kermit |
| | `io` | 08 | 🟡 CSV a objetos (el extracto bancario) |
| | `oop` | 01 | 🟢 `data class` de ticks |

**Bloque 2: nulos, cadenas y fechas**

| ★ | Lección | # | Ejercicio |
|---|---|---|---|
| ★ | `basics` | 09 | 🟡 Cadena de nulos (un tick incompleto) |
| ★ | `strings` | 01 | 🟢 Fecha MM/dd/yyyy (sin la trampa de `split`) |
| ★ | `datetime` | 02 | 🟢 Epoch a fecha (el día de mercado) |
| ★ | `datetime` | 03 | 🟢 Fecha de liquidación (T+2) |
| | `basics` | 02 | 🟢 Parseo seguro |
| | `basics` | 05 | 🟢 Dividir la cuenta |
| | `basics` | 14 | 🟡 Modos de redondeo |
| | `basics` | 16 | 🟡 `Nothing` útil |
| | `strings` | 08 | 🟡 Mensaje FIX |
| | `strings` | 09 | 🟡 Dígitos de control de la cuenta |
| | `datetime` | 01 | 🟢 Fecha estricta |

**Bloque 3: categorías y conteos**

| ★ | Lección | # | Ejercicio |
|---|---|---|---|
| ★ | `control` | 02 | 🟢 Tramo de volumen |
| ★ | `oop` | 02 | 🟢 Enum con `of` (tipos de orden) |
| ★ | `functional` | 09 | 🟡 `flatMap` de etiquetas |
| ★ | `collections` | 09 | 🟡 Conteo por ticker y día |
| | `control` | 01 | 🟢 Tramo de monto |
| | `collections` | 01 | 🟢 Contador con mapa |
| | `collections` | 02 | 🟢 Solo lectura no es inmutable |
| | `collections` | 08 | 🟡 Historial por cuenta |
| | `functional` | 01 | 🟢 `map`, `filter`, `sumOf` |
| | `functional` | 02 | 🟢 `mapNotNull` |
| | `functional` | 08 | 🟡 `groupBy` + `mapValues` (precio promedio por ticker) |
| | `functional` | 10 | 🟡 `fold` con acumulador rico |
| | `datetime` | 09 | 🟡 Agrupar por día local |

**Bloque 4: ventanas de tiempo y estadística**

| ★ | Lección | # | Ejercicio |
|---|---|---|---|
| ★ | `datetime` | 08 | 🟡 Ventana de 7 días (¿incluye el día dado?) |
| ★ | `collections` | 10 | 🟡 Volumen de 7 días con `TreeMap` |
| ★ | `functional` | 16 | 🟠 Estadística en una pasada |
| | `control` | 08 | 🟡 Primer índice que cumple |
| | `control` | 11 | 🟡 Ventana deslizante |

**Bloque 5: errores y diseño (lo que más se comenta en una revisión de código)**

| ★ | Lección | # | Ejercicio |
|---|---|---|---|
| ★ | `exceptions` | 02 | 🟢 `!!` en un PR |
| ★ | `exceptions` | 01 | 🟢 `require` y `check` en una transferencia |
| | `exceptions` | 08 | 🟡 Envolver sin perder la causa |
| | `exceptions` | 09 | 🟡 Jerarquía sellada a HTTP |
| | `oop` | 08 | 🟡 `sealed` para resultados |
| | `oop` | 09 | 🟡 Reglas de comisión polimórficas |

**Después:** todo lo 🟠 y 🔴 salvo la estadística en una pasada, y las lecciones `jdbc` y `jpa`. Entre los difíciles,
los que cierran el caso son `functional` 17 (días atípicos de volumen), `collections` 21 (ventana con sumas
acumuladas), `jdbc` 24 (la misma ventana con funciones de ventana SQL), `oop` 24 y `exceptions` 24 (rediseño y
revisión de un `main` monolítico sobre `ticks.json`).

[↑ Volver al índice](#índice)

## Bases de datos con Docker

```bash
docker compose -f docker/postgres/compose.yaml up -d --wait
docker compose -f docker/mysql/compose.yaml up -d --wait
docker compose -f docker/valkey/compose.yaml up -d --wait     # solo para correr 13-spring-api a mano (bootRun)
./gradlew test
docker compose -f docker/postgres/compose.yaml down -v
docker compose -f docker/mysql/compose.yaml down -v
```

- `up -d --wait` arranca en segundo plano y espera a que el `healthcheck` diga que la base acepta conexiones.
- `down -v` borra el contenedor **y su volumen**: la próxima vez la base arranca vacía.
- PostgreSQL 17.2 escucha en `127.0.0.1:25432` y MySQL 8.4.3 en `127.0.0.1:23306`. Son puertos del rango 20000
  para no chocar con otras bases en 5432/3306 ni con los contenedores de otros proyectos, que usan el rango 10000. Base, usuario y clave: `learning`.
- Para usar otra base están las variables `PG_URL`/`PG_USER`/`PG_PASSWORD` y `MYSQL_URL`/`MYSQL_USER`/`MYSQL_PASSWORD`.
- **Si un contenedor no está arriba, sus pruebas salen `SKIPPED`**, no fallidas: `./gradlew test` siempre
  se puede correr. SQLite (en memoria) y JPA (H2 en memoria) no necesitan Docker.
- `./gradlew -p 04-data run -Plesson=jpa --args=postgres` recrea las tablas de JPA en el PostgreSQL del compose
  (`drop-and-create`). No toca la tabla `product` de JDBC.

[↑ Volver al índice](#índice)

## Tracks legacy

Proyectos aparte, **fuera del composite**, cada uno con su wrapper de Gradle, su versión de Kotlin y su `.sdkmanrc`.
`./gradlew test` en la raíz no los incluye. Hoy existen `20-legacy-kotlin14` (Kotlin 1.4.32, Gradle 6.8.3, JDK 11),
`21-legacy-kotlin16` (Kotlin 1.6.21, Gradle 7.6.4, JDK 17) y `22-legacy-kotlin19` (Kotlin 1.9.22, el último K1). Guía completa en [`docs/LegacyKotlin.md`](docs/LegacyKotlin.md).

```bash
cd 22-legacy-kotlin19 && sdk env && ./gradlew test   # en nativo, con el wrapper del track (Gradle 9.2.1)
./scripts/legacy.sh 19                               # en contenedor: eclipse-temurin:21-jdk (arm64 nativo)
./scripts/legacy.sh 19 run --console=plain           # su Main
./scripts/legacy.sh 19 shell                         # bash dentro del contenedor
./scripts/legacy.sh 14                               # el track 1.4: eclipse-temurin:11-jdk (Gradle 6.8.3)
cd 20-legacy-kotlin14 && sdk env && ./gradlew test   # el mismo, en nativo (JDK 11 de SDKMAN)
./scripts/legacy.sh 16                               # el track 1.6: eclipse-temurin:17-jdk (Gradle 7.6.4)
```

Las imágenes van fijadas por digest y comparten la caché de Gradle en un volumen: la primera corrida tarda ~1 minuto,
las siguientes ~4 segundos ([`docker/legacy-kotlin/README.md`](docker/legacy-kotlin/README.md)).

[↑ Volver al índice](#índice)

## Estructura

```text
kotlin-for-java-devs/
├── README.md, CHECKLIST.md, CLAUDE.md
├── settings.gradle.kts         # composite build: includeBuild de las secciones de la base
├── build.gradle.kts            # tareas agregadas build/test/check/clean
├── gradlew, gradle/wrapper/    # Gradle 9.9.1 para todo el composite
├── .sdkmanrc                   # JDK 21 (Zulu) para `sdk env`
├── docs/
│   ├── Temario.md              # temario por lección (88 entradas y la trazabilidad)
│   ├── Decisions.md            # decisiones del curso con su fecha
│   ├── Casos.md                # casos de estudio Banco y Mercado
│   ├── Versions.md             # versiones fijadas y cómo actualizarlas
│   ├── LegacyKotlin.md         # Kotlin 1.0 → 2.x y los tracks legacy
│   └── archive/                # temario anterior (v1)
├── docker/
│   ├── postgres/compose.yaml   # PostgreSQL 17.2 en 25432
│   ├── mysql/compose.yaml      # MySQL 8.4.3 en 23306
│   └── legacy-kotlin/          # compose.yaml (k14, k16, k19) y README: el JDK de cada track legacy
├── scripts/legacy.sh           # ./scripts/legacy.sh <14|16|19> [tareas de Gradle | shell]
├── scripts/version-probes.sh   # en qué versión de Kotlin es estable cada construcción (1.9 a 2.4)
├── 01-language/                # basics, control, strings, oop, collections, functional, exceptions, io, datetime, json; datagen
│   ├── settings.gradle.kts, build.gradle.kts   # Kotlin jvm + serialization, Kermit
│   └── src/
│       ├── main/kotlin/dev/raul/oskar/learning/kotlin/<lección>/Main.kt, *.kt, Exercises.md
│       ├── main/kotlin/…/<lección>/practice/   # tus soluciones (se crea al resolver)
│       ├── main/resources/data/     # ticks.json, bank-statement.csv, ledger-movements.csv, fx-rates.json (los genera datagen)
│       └── test/kotlin/…/<lección>/<Lección>Test.kt y practice/
├── 04-data/                    # jdbc (sqlite, postgres, mysql) y jpa
│   ├── settings.gradle.kts, build.gradle.kts   # Kotlin jvm + jpa + allopen, drivers, Hibernate, H2
│   └── src/
│       ├── main/kotlin/…/jdbc/{sqlite,postgres,mysql}/, jpa/
│       ├── main/resources/META-INF/persistence.xml   # unidad JPA "learning" (H2 por defecto)
│       ├── main/resources/simplelogger.properties    # slf4j-simple solo en WARN
│       └── test/kotlin/…/jdbc/, jpa/
├── 02-coroutines/              # fundamentals … loom (B3); cases/ con las copias mínimas de los casos y el feed con semilla
│   ├── settings.gradle.kts, build.gradle.kts   # Kotlin jvm + plugin de atomicfu, kotlinx-coroutines (core y test), Turbine
│   └── src/main/kotlin/…/<lección>/, src/test/kotlin/…/<lección>/
├── 03-reactive/                # reactor, rxjava, bridges, backpressure (B3); cases/ con su copia del feed y las referencias
│   ├── settings.gradle.kts, build.gradle.kts   # Kotlin jvm, BOM de Reactor, reactor-kotlin-extensions, RxJava 3, RxKotlin, puentes de corrutinas
│   └── src/main/kotlin/…/<lección>/, src/test/kotlin/…/<lección>/
├── 09-spring/                  # Spring Boot 4.2: un subproyecto por lección (boot, springdata, webflux, springtesting); BOM de Boot
├── 10-ktor/                    # Ktor 3.6.2: server (Netty, JWT, WebSockets), client (CIO), ktortesting; cases/ con el modelo compartido
├── 13-spring-api/              # contract (pruebas HTTP compartidas), mvc y reactive: la API de transferencias en dos sabores
├── 20-legacy-kotlin14/         # Kotlin 1.4.32: wrapper propio (Gradle 6.8.3), .sdkmanrc (JDK 11), 4 lecciones
├── 21-legacy-kotlin16/         # Kotlin 1.6.21: wrapper propio (Gradle 7.6.4), .sdkmanrc (JDK 17), language16, migration16 y boot27/ (Boot 2.7)
├── 22-legacy-kotlin19/         # Kotlin 1.9.22: wrapper propio (Gradle 9.2.1), .sdkmanrc, 3 lecciones, prueba de humo, docs/k2-notes.md
├── tutorials/                  # 01-install … 05-debug: README, Exercises.md y check.sh cada uno
└── 05-testing/ … 13-spring-api/, 25-interview/, 26-kotlin-next/
```

[↑ Volver al índice](#índice)

## Trampas encontradas al armarlo

- **Gradle 9 + Kotlin 1.9.22 no corre pruebas tal cual.** `kotlin("test")` 1.9.22 trae JUnit 5.6.3 y Gradle 9 ya
  no inyecta el launcher, así que falla con `Failed to load JUnit Platform`. Se arreglaba con
  `platform("org.junit:junit-bom:…")` y `testRuntimeOnly("org.junit.platform:junit-platform-launcher")`. Con Kotlin
  2.4 ya no hace falta, pero las dos líneas se quedan: el BOM fija la versión de JUnit y Gradle recomienda declarar el
  launcher. Importa para el track `22-legacy-kotlin19`.
- **`split(String)` en Kotlin es literal.** `"03/14/1985".split("\\/")` devuelve la cadena entera; en Java,
  `split` siempre usa regex. Es un error fácil al portar código de Java. Ver `strings/Strings.kt` y su prueba.
- **`explicitNulls` era experimental en kotlinx-serialization 1.6.2** y pedía
  `@file:OptIn(ExperimentalSerializationApi::class)`; en 1.13 ya es estable (`json/Codec.kt`).
- **K2 (Kotlin 2.x) avisa de lo que K1 dejaba pasar:** `!!` innecesario después de `assertNotNull`,
  `java.lang.Long::class.java` (mejor `Long::class.javaObjectType`) y `==` entre arrays. Detalle en
  [`22-legacy-kotlin19/docs/k2-notes.md`](22-legacy-kotlin19/docs/k2-notes.md).
- **Hibernate registra por `java.util.logging`** aunque haya SLF4J: se fuerza con la propiedad de sistema
  `org.jboss.logging.provider=slf4j` (`jpa/Jpa.kt`).
- **Entidades JPA en Kotlin:** nada de `data class`; hacen falta los plugins `jpa` (constructor vacío) y
  `allopen` (proxies lazy).
- **jOOQ y los CHECK de `DDLDatabase`:** el modelo generado guarda los CHECK como los dejó su H2 interno
  (`("balance" >= …)`, con comillas dobles); exportado con `ddl()` a MySQL, `"balance"` es una cadena. `jooq/Jooq.kt`
  traduce `schema.sql` con el parser de jOOQ en vez de exportar el modelo.
- **power-assert en Kotlin 2.4.21** todavía pide `@OptIn(ExperimentalKotlinGradlePluginApi::class)` en el bloque
  `powerAssert { }`, por defecto solo transforma las pruebas (para `main`, `compilationFilter = ALL`) y solo reescribe
  las funciones de su lista.
- **MockK en JDK 21** avisa por la carga dinámica de su agente (JEP 451): `05-testing` agrega
  `-XX:+EnableDynamicAgentLoading` a `test` y `run`. Un mock relajado devuelve `0` para un `BigDecimal`: la
  transferencia acredita 0.00 sin error.
- **Un plugin de K2 (FIR) está atado a una versión exacta de Kotlin:** la API de `kotlin-compiler-embeddable` 2.4.21
  pide `@OptIn(ExperimentalCompilerApi::class)`, *context parameters* en los *checkers* y contenedores de diagnósticos
  propios (`06-compiler/compilerplugins/fir-plugin`). kotlin-compile-testing 0.16.0 ya pide Kotlin 2.5: se queda en 0.15.0.
- **KSP 2.3.x ya no sigue la versión de Kotlin** (KSP2); kctfork 0.15.0 arrastra 2.3.14, así que `06-compiler` fija las
  piezas de KSP en 2.3.15.
- **`runCatching` en una corrutina se traga la cancelación:** en un bucle con `delay`, cancelar el job deja correr las
  iteraciones restantes sin pausa (1000 llamadas frente a 2 con la corrección); kotlinx.coroutines no trae un
  `runCatching` que relance `CancellationException` (`25-interview/prreview`, PR 01).
- **Una excepción dentro de `either { }` no se vuelve `Left`:** el DSL `Raise` de Arrow solo convierte lo que se
  levanta con `raise`/`ensure`; la frontera con código que lanza es `Either.catch` (`07-design/fp`).
- **Shadow 9.6.1 no fusiona `META-INF/services` solo con `mergeServiceFiles()`:** la estrategia de duplicados por defecto
  descarta el segundo archivo antes; hace falta `duplicatesStrategy = INCLUDE` para esos archivos (`08-build/packaging`).
- **GraalVM 21 y Kotlin:** `native-image` falla al inicializar `kotlin.DeprecationLevel` (pide
  `--initialize-at-build-time=kotlin.DeprecationLevel`), los recursos entran solo con `-H:IncludeResources`, y el
  repositorio de metadatos de Native Build Tools 1.1.21 es demasiado nuevo para GraalVM CE 21.0.2.
- **detekt 1.23.8 en un proyecto 2.4.21** usa su propio compilador 2.0.21 y analiza bien guardas y *context parameters*;
  el `!!` (`UnsafeCallOnNullableType`) solo lo ve `detektMain`, con resolución de tipos.
- **SQLDelight en `commonMain`:** un `.sq` con `AS java.math.BigDecimal` no compila fuera de la JVM (`Unresolved
  reference 'java'`), y el driver web es solo asíncrono: con `generateAsync` toda la API pasa a `suspend`
  (`11-multiplatform/shared`).
- **Kotlin/JS no es la JVM:** `1.0.toString()` da `"1"` y `Long` se emula (`jsTypeOf(42L)` es `"object"`)
  (`11-multiplatform/kmp`, `web`).
- **Testcontainers 2.0** movió las clases (`org.testcontainers.postgresql.PostgreSQLContainer`) y renombró los
  artefactos (`testcontainers-postgresql`).
- **`INSERT OR IGNORE` en SQLite también se traga los CHECK:** una fila inválida desaparece sin error
  (`sqldelight/Local.kt`).
- **MySQL gasta ids en los upserts:** cada `ON DUPLICATE KEY UPDATE` que termina en UPDATE consume un valor de
  `AUTO_INCREMENT` (`jdbc/mysql/Main.kt`).

[↑ Volver al índice](#índice)

## Convenciones

- **Código en inglés, comentarios en español.** Identificadores, paquetes, directorios y nombres de prueba en inglés;
  comentarios, KDoc, `Exercises.md` y documentos en español.
- Paquete raíz `dev.raul.oskar.learning.kotlin`; cada lección es un subpaquete (`…kotlin.strings`, `…kotlin.jdbc.mysql`).
- Cada sección es autocontenida (sin parent común): las versiones se repiten a propósito en cada `build.gradle.kts`
  y se mantienen en sincronía con [`docs/Versions.md`](docs/Versions.md).
- Cada lección tiene un `Main.kt` (recorrido corto) y la lógica en archivos aparte, probada en `<Lección>Test.kt`.
- Al terminar algo se actualizan juntos: los conteos de este README, [`CHECKLIST.md`](CHECKLIST.md) (estado y
  bitácora), la guía de la lección en [`docs/lessons/`](docs/lessons/README.md) si cambió su código y, si cambia una
  versión, `docs/Versions.md`.
- **Índice en cada documento.** Todo `.md` lleva al inicio un índice con todos sus encabezados (`#`, `##`, `###`…)
  y un enlace «↑ Volver al índice» al final de cada sección. No se escriben a mano: los genera
  `scripts/toc.py` (después de editar un documento) y `scripts/toc.py --check` lo verifica, junto con las anclas
  internas. Quedan fuera `CLAUDE.md` y `docs/archive/`.

[↑ Volver al índice](#índice)

## Agregar una lección

1. En la sección que corresponda, crear `src/main/kotlin/dev/raul/oskar/learning/kotlin/<tema>/Main.kt` con `package …<tema>` y `fun main()`.
2. Poner la lógica en funciones o clases aparte (no en `main`) para poder probarla.
3. Crear `src/test/kotlin/dev/raul/oskar/learning/kotlin/<tema>/<Tema>Test.kt` con `kotlin.test`.
4. Escribir `<tema>/Exercises.md` con el mismo encabezado que los demás: 25–40 ejercicios con semáforo, firma
   sugerida y casos mínimos, 🎤 en las preguntas de entrevista, 🎯 en la ruta prioritaria y su ⚡ al final.
5. Correr con `./gradlew -p <sección> run -Plesson=<tema>` y `./gradlew -p <sección> test --tests '*.<tema>.*'`.
6. Escribir su guía en `docs/lessons/<sección>/NN-<tema>.md` a partir de
   [`_template.md`](docs/lessons/_template.md) y agregarla al [índice de guías](docs/lessons/README.md).
7. Agregar la fila a la tabla de lecciones y actualizar el índice de secciones y `CHECKLIST.md`.

[↑ Volver al índice](#índice)
