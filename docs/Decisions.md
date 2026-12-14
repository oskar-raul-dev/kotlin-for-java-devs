# Decisiones del curso

<!-- toc -->
## Índice

- [Decisiones del curso](#decisiones-del-curso)
  - [Decisiones](#decisiones)
  - [Preguntas de la revisión de B0, ya respondidas](#preguntas-de-la-revisión-de-b0-ya-respondidas)
<!-- /toc -->

Las decisiones de diseño del curso, con su estado y fecha. Vienen del plan de migración al monorepo (fases A y B0),
que se cerró el 22 de noviembre de 2026; el plan completo se puede leer en git (`git show migration-closed^:Plan-Migracion-Monorepo.md`).
El avance y el orden de lo que falta están en [`CHECKLIST.md`](../CHECKLIST.md#fase-b).

[↑ Volver al índice](#índice)

## Decisiones

| # | Decisión | Estado |
|---|---|---|
| 1 | Un solo repo git con varios proyectos (monorepo), como `java-champion-review` y `groovy-for-java-devs` | ✅ acordado |
| 2 | **Repo público**: sin referencias a empresas ni procesos de selección; 🎯 pasa a significar "prioritario" | ✅ hecho en el curso v1 |
| 3 | Ejercicios con la escala de `java-champion-review`: 🟢 🟡 🟠 🔴 ⚡ 🐉 🎤 🎯, de 25 a 40 por lección más su ⚡ | ✅ acordado |
| 4 | Proyecto base en la **última Kotlin estable** y tracks legacy aparte, cada uno con su compilador real | ✅ acordado |
| 5 | Los tracks legacy corren en **contenedores** (idea de `groovy-for-java-devs/docs/LegacyJdks.md`) y también en nativo | ✅ probado con el track 19 (A8), en contenedor y en nativo |
| 6 | El repo se sigue llamando `kotlin-for-java-devs`, igual que `groovy-for-java-devs` | ✅ acordado |
| 7 | Primero se **mueve sin cambiar comportamiento** (Kotlin 1.9.22) y se prueba, corrigiendo solo lo necesario; la migración a 2.x va en otra sesión | ✅ acordado |
| 8 | **Código en inglés, comentarios y documentos en español**, como en `java-champion-review` | ✅ revisado en el curso v1 |
| 9 | Git con `user.name` y `user.email` locales del repo; mensajes de commit en inglés | ✅ hecho |
| 10 | `kotlin-for-java-devs.code-workspace` copiado de `java-champion-review` e ignorado por git (ajustes personales de VS Code) | ✅ hecho |
| 11 | El caso de punta a punta pasa a **dos casos de finanzas con un puente**: Banco (ledger de doble partida, transferencias, conciliación) y Mercado (feed de precios, velas, libro de órdenes, P&L); cada ejecución se liquida en el ledger. USD como base, sin derivados ni cortos | ✅ acordado el 13 nov 2026; diseño en [`docs/Casos.md`](Casos.md) |
| 12 | Nueva sección **`13-spring-api`**: la API de transferencias del Banco como proyecto guiado en **dos sabores**, `mvc` (Spring MVC, bloqueante) y `reactive` (WebFlux + corrutinas + R2DBC), con el mismo contrato de pruebas. Se puede hacer uno, los dos o ninguno. Cubre Spring Security, springdoc-openapi, Actuator, `@ConfigurationProperties`, beans, reintentos, caché y Testcontainers | ✅ acordado el 22 nov 2026 |
| 13 | Caché: **EhCache 3 por JCache** (con nivel *off-heap*) en `mvc` y **Caffeine asíncrona** en `reactive` (la caché de Spring con `suspend`/`Mono` necesita una caché asíncrona); **Valkey** como caché distribuida en los dos (Spring Data Redis con Lettuce, Docker en el puerto 26379) | ✅ acordado el 22 nov 2026 |
| 14 | `04 · r2dbc` se adelanta de B8 a **B6**, porque `13-spring-api/reactive` lo usa | ✅ acordado el 22 nov 2026 |
| 15 | Las órdenes del libro no son un archivo: `datagen.orderStream(seed, count)` las genera con semilla; los casos chicos van escritos en cada prueba | ✅ 22 nov 2026 |
| 16 | Los tutoriales se numeran en orden de lectura (`tutorials/01-install` … `05-debug`); los paquetes de Kotlin conservan el nombre sin número | ✅ 22 nov 2026 |
| 17 | Las guías de `docs/lessons/` son **guías de estudio**: teoría (más profunda en los temas largos o difíciles), comparación con Java 21, mapa del código y fuentes verificadas; desde B2, cada lección nueva nace con código y guía | ✅ 22 nov 2026 |
| 18 | Fuentes de las guías solo en inglés o español (o con subtítulos fiables en inglés); inglés primero, español marcado *(es)* | ✅ 22 nov 2026 |
| 19 | Puertos de las bases en el rango 20000 (PostgreSQL 25432, MySQL 23306, Valkey 26379) para no chocar con otros proyectos locales | ✅ 22 nov 2026 |
| 20 | El plan de migración (`Plan-Migracion-Monorepo.md`) se cierra y se borra: las decisiones viven aquí, el orden de la fase B en `CHECKLIST.md` y el contenido de cada lección en `docs/Temario.md`. El plan completo queda en el tag `migration-closed^` | ✅ 22 nov 2026 |
| 21 | **Rutas de estudio** en `docs/Rutas.md`: la corta (la ruta 🎯 del curso desde su primera versión, en el README), lenguaje completo, backend sin Spring Boot (Ktor), Spring reactivo, Spring MVC, móvil, concurrencia, legacy, entrevista y completa; las lecciones que faltan se marcan con su fase | ✅ 22 nov 2026 |
| 22 | Cada sección trae **copias mínimas propias** de los casos (paquete `cases`: `Money` reducido, tickers, clientes) y genera sus datos en código: ninguna sección depende de otra. `02-coroutines/dispatchers` simula el repositorio JDBC de `04-data` | ✅ 22 nov 2026 (B3) |
| 23 | `01-language` mezcla Java y Kotlin para `interop` (`src/main/java`, `src/test/java`): JSpecify 1.0.1 fijado; `javac` con `-Xlint:all -Werror` y **nunca** `allWarningsAsErrors` en el Kotlin del módulo (tiene avisos a propósito); JSpecify en el modo estricto por defecto de 2.4; `javap` desde las pruebas con `ToolProvider.findFirst("javap")`, sin lanzar procesos. `kotlin2` mide sus etiquetas agregando líneas a `scripts/version-probes.sh` | ✅ 24 nov 2026 (B4) |
| 24 | Tracks legacy (B5): cada track con su wrapper y JDK de la época (14: Gradle 6.8.3 + JDK 11; 16: Gradle 7.6.4 + JDK 17 por `jvmToolchain`); las librerías en la última versión compilada para ese Kotlin (kotlinx-coroutines 1.4.3 y 1.6.4; Spring Boot 2.7.18 en `boot27`) y nunca se suben; `android14` es lectura y demo JVM (su ⚡ se verifica en B7); `boot27` llega a PostgreSQL desde `k16` por `host.docker.internal`; `scripts/migration-hops.sh` mide cada salto con los `kotlinc` reales | ✅ 12 dic 2026 (B5) |
| 25 | Backend web (B6): `09-spring` con un subproyecto por lección (MVC y WebFlux no conviven) sobre el BOM de Spring Boot 4.2.0, Testcontainers con `@ServiceConnection` donde hay base (SKIPPED sin Docker) y, en `springtesting`, dos *test suites* porque dos apps en un classpath se pisan; `10-ktor` en un módulo con paquetes, sin red en las pruebas (`testApplication`, `MockEngine`); `04 · r2dbc` con H2, PostgreSQL y MySQL y el mismo contrato | ✅ 12 dic 2026 (B6) |
| 26 | `13-spring-api` (B6′): un build con `contract` (pruebas HTTP abstractas en `src/main`, `WebTestClient` contra un puerto real), `mvc` y `reactive`; JWT HMAC emitido por la propia API (*resource server*); reintentos con `@Retryable` del núcleo de Spring 7 (en `reactive`, a mano: medido que no reintenta un `suspend`) y circuit breaker de Resilience4j; EhCache 3 por JCache en `mvc`, Caffeine asíncrona en `reactive`, Valkey en los dos (`docker/valkey`, puerto 26379) | ✅ 12 dic 2026 (B6′) |
| 28 | `04-data` nuevas (B8): `exposed` y `jooq` con H2 (siempre), PostgreSQL y MySQL y un contrato por lección como `r2dbc`; jOOQ genera su código desde `src/main/resources/jooq/schema.sql` con `DDLDatabase` (el build no necesita base ni Docker) y crea el esquema de cada motor traduciendo ese mismo SQL con su parser; `sqldelight` en SQLite (la capa local de `11-multiplatform`) con `verifyMigrations` y la foto `databases/1.db` versionada | ✅ 13 dic 2026 (B8) |
| 29 | `05-testing` (B8): un módulo en el composite con su paquete `cases`; las librerías de prueba (Kotest, MockK, AssertK, Testcontainers) van en `implementation` porque la lógica de cada lección vive en `src/main`; Kotest corre sobre JUnit Platform junto a `kotlin.test` (el filtro `--tests` funciona); power-assert con `compilationFilter = ALL`; Testcontainers con PostgreSQL 17.2 y MySQL 8.4.3, SKIPPED sin Docker | ✅ 13 dic 2026 (B8) |
| 30 | `06-compiler` (B8): un build con un subproyecto por lección como `09-spring` (`bytecode`, `reflection`, `ksp:processor` + `ksp:app`, `compilerplugins` + `compilerplugins:fir-plugin`); `javap` por `ToolProvider` como en `interop`; `reflection` con una segunda *test suite* sin `kotlin-reflect`; el procesador KSP se prueba en memoria con kotlin-compile-testing; el plugin FIR propio es mínimo (un aviso) y queda atado a Kotlin 2.4.21 a propósito | ✅ 13 dic 2026 (B8) |
| 31 | Diseño, build y entrevistas (B9): `07-design` y `25-interview` son un módulo cada uno en el composite con su paquete `cases`; `gof` mezcla Java y Kotlin como `interop`; `architecture` separa dominio, aplicación y adaptadores en paquetes con la regla de dependencias comprobada por una prueba (los módulos de Gradle son el ⚡); cuando un ⚡ necesita material (la clase dios de `idioms`, los PRs de `prreview`) la lección lo trae, sin la solución | ✅ 13 dic 2026 (B9) |
| 32 | `08-build` (B9): la única sección con catálogo de versiones y `build-logic` (plugins de convención probados con Gradle TestKit), incluida en el composite con su `includeBuild` anidado; detekt, ktlint y Kover se aplican solo ahí (al repo entero es el ⚡); la imagen nativa (GraalVM CE 21.0.2 por SDKMAN) se verifica con `:packaging:verifyNative`, fuera de `test`/`check` | ✅ 13 dic 2026 (B9) |
| 33 | `26-kotlin-next` (B10) usa Kotlin 2.5.0 solo para sí, fuera del composite y con el wrapper de la raíz; la base no sube por esto. Lo estable y lo experimental van en archivos separados, y lo experimental se habilita con opciones explícitas en su `build.gradle.kts`. Sin ⚡: la lección es un radar y su cierre es la columna 2.5 de `version-probes.sh` | ✅ 13 dic 2026 (B10) |
| 34 | Los 🐉 viven en `27-dragons/`, un proyecto Gradle por jefe, **fuera del composite**: traen enunciado, esqueleto con `TODO("🐉 …")` y pruebas de verificación que fallan a propósito hasta resolverlos (sin solución en el repo); `./gradlew test` de la raíz no los corre | ✅ 13 dic 2026 (B10) |
| 35 | Móvil (B7): `12-android` y `11-multiplatform` fuera del composite, cada una con su wrapper (Gradle 9.9.1, aceptado por AGP 9.5.3) y un módulo por lección más `:cases`; las pruebas que valen para el commit son las de la JVM y Robolectric (JUnit 4); las instrumentadas se escriben y se corren a mano con el emulador; compileSdk 37.1 porque lo exige la Compose BOM confirmada | ✅ 13 dic 2026 (B7) |
| 27 | Todo documento `.md` (menos `CLAUDE.md` y `docs/archive/`) empieza con un índice de todos sus encabezados y cierra cada sección con «↑ Volver al índice»; lo genera `scripts/toc.py` entre `<!-- toc -->` y `<!-- /toc -->` (anclas como las de GitHub) y `--check` lo verifica, con las anclas internas. Reemplaza los «Salto rápido» hechos a mano | ✅ 13 dic 2026 |
| 36 | **Fase C1 (cierre):** la base sube a Kotlin 2.5 (el último parche 2.5.x medido al empezar, si sigue estable) antes de escribir soluciones; la lista de versiones compatibles se confirma con el usuario. Plan en [`Plan-Cierre.md`](Plan-Cierre.md) | 🗓️ planeado 14 dic 2026 |
| 37 | **Fase C2 (cierre):** Claude escribe las soluciones de todos los ejercicios, los ⚡, los tutoriales y los dos 🐉, en la rama `solutions` (convención `practice/ExNN<Name>.kt`); `main` sigue sin soluciones, así que la regla «sin soluciones» (decisión 3) vale para `main` | 🗓️ planeado 14 dic 2026 |
| 38 | **Fase D (cierre):** lo móvil pendiente (que `12-android` use el dominio de `11 · shared` y correr la prueba instrumentada en el emulador) lo hace el usuario al estudiar móvil, en `main`; no depende de C | 🗓️ planeado 14 dic 2026 |
| 39 | **Fase E (cierre):** las secciones 14 a 19 entran al plan como por definir; se llenan (tandas, versiones, conteos) cuando se apruebe [`Propuesta-14-19.md`](Propuesta-14-19.md), cuyo orden sugerido pasa a llamarse E.1 a E.12 | 🗓️ por definir, 14 dic 2026 |

El punto 7 importa: si mover y actualizar van juntos, cuando algo falle no se sabe si fue el movimiento o la
versión. Además, la lista de lo que se rompe al pasar de 1.9.22 a 2.x sirve de contenido para el track de 1.9.

[↑ Volver al índice](#índice)

## Preguntas de la revisión de B0, ya respondidas

1. ¿Los tres tracks legacy (**1.4.32**, **1.6.21** con Boot 2.7, **1.9.22**) o prefieres otro corte? Los tres (22 de noviembre de 2026).
2. ¿Numeración y nombres de secciones como estaban en el plan? Como están, con los huecos 13–19 (22 de noviembre de 2026); el `13` lo toma después `13-spring-api` (decisión 12).
3. ¿`io`, `datetime` y `json` se quedan en `01-language`, como `02-language` del repo de Java, o van a una sección
   `02-stdlib` aparte? Se quedan en `01-language` (22 de noviembre de 2026).
4. ¿Tienes Android SDK y Xcode instalados? Define el alcance de B7. Sí (medido el 22 de noviembre de 2026: Android
   SDK con emulador en `~/Library/Android/sdk` y Xcode 27.2): el alcance incluye iOS.
5. ¿Qué caso de finanzas reemplaza al dominio provisional? Dos casos, Banco y Mercado, con puente: [`docs/Casos.md`](Casos.md).
6. ¿Arranco con A2–A5? → Hecho el 10 de noviembre de 2026.
7. **Guías de lección**: ¿carpetas por sección o lista plana? ¿Antes de B0′ o dentro de cada tanda? Carpetas por
   sección (`docs/lessons/01-language/01-basics.md`), escritas antes de B0′ (22 de noviembre de 2026).

[↑ Volver al índice](#índice)
