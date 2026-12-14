# Checklist del curso

<!-- toc -->
## Índice

- [Checklist del curso](#checklist-del-curso)
  - [Infraestructura del repo](#infraestructura-del-repo)
  - [Migración (fase A)](#migración-fase-a)
  - [Fase B](#fase-b)
    - [Riesgos](#riesgos)
    - [Cuándo una lección está lista (B2 en adelante)](#cuándo-una-lección-está-lista-b2-en-adelante)
    - [B7 en detalle](#b7-en-detalle)
    - [B9 en detalle](#b9-en-detalle)
    - [B8 en detalle](#b8-en-detalle)
    - [B6 en detalle](#b6-en-detalle)
    - [B5 en detalle](#b5-en-detalle)
    - [B4 en detalle](#b4-en-detalle)
    - [B3 en detalle](#b3-en-detalle)
    - [B2 en detalle](#b2-en-detalle)
  - [Cierre del curso](#cierre-del-curso)
  - [Secciones](#secciones)
  - [Lecciones](#lecciones)
    - [tutorials](#tutorials)
    - [01-language](#01-language)
    - [02-coroutines](#02-coroutines)
    - [03-reactive](#03-reactive)
    - [04-data](#04-data)
    - [05-testing](#05-testing)
    - [06-compiler](#06-compiler)
    - [07-design](#07-design)
    - [08-build](#08-build)
    - [09-spring](#09-spring)
    - [10-ktor](#10-ktor)
    - [11-multiplatform](#11-multiplatform)
    - [12-android](#12-android)
    - [13-spring-api](#13-spring-api)
    - [20-legacy-kotlin14](#20-legacy-kotlin14)
    - [21-legacy-kotlin16](#21-legacy-kotlin16)
    - [22-legacy-kotlin19](#22-legacy-kotlin19)
    - [25-interview](#25-interview)
    - [26-kotlin-next](#26-kotlin-next)
    - [🐉 Jefes finales](#-jefes-finales)
  - [Bitácora](#bitácora)
<!-- /toc -->

Bitácora de avance: qué está creado y qué falta, sección por sección y lección por lección. Se actualiza cada vez
que se termina algo. Lo que falta está en [Cierre del curso](#cierre-del-curso) (fases C, D y E; plan en [`docs/Plan-Cierre.md`](docs/Plan-Cierre.md)); las decisiones, en [`docs/Decisions.md`](docs/Decisions.md).

**Leyenda:** ✅ listo · 🟡 en progreso · ⬜️ pendiente · ➖ no aplica

**Estados:** `PENDIENTE` · `EN CREACIÓN` · `LISTO`

[↑ Volver al índice](#índice)

## Infraestructura del repo

| Pieza | Listo | Estado | Notas |
|---|---|---|---|
| Repositorio git | ✅ | `LISTO` | Rama `main`, usuario local; remoto `origin` en GitHub; tags `baseline-1.9.22`, `monorepo-1.9.22`, `monorepo-2.4.21` y `legacy-kotlin19` |
| `.gitignore` del ecosistema Java/JVM | ✅ | `LISTO` | El de `java-champion-review`, con `.idea/` completo ignorado |
| Gradle Wrapper 9.9.1 + composite build | ✅ | `LISTO` | `01-language` a `10-ktor`, `13-spring-api` y `25-interview` (12 secciones); fuera quedan los tracks legacy, `11-multiplatform`, `12-android`, `26-kotlin-next` y `27-dragons`; `./gradlew test` en verde (773 pruebas) |
| Kotlin 2.x en la base | ✅ | `LISTO` | Kotlin 2.4.21, Gradle 9.9.1 (A7) |
| `.sdkmanrc` | ✅ | `LISTO` | Raíz, `22-legacy-kotlin19` (Zulu 21.0.8) `20-legacy-kotlin14` (Zulu 11.0.32) y `21-legacy-kotlin16` (Zulu 17.0.16) listos |
| Proyecto de IntelliJ (`.idea/`) | ✅ | `LISTO` | Ignorado por git; composite importado con `01-language` y `04-data` como builds incluidos |
| Workspace de VS Code | ✅ | `LISTO` | `kotlin-for-java-devs.code-workspace` (ignorado por git) |
| `README.md` (índice general) | ✅ | `LISTO` | Documentos, requisitos, IDE y terminal, índice de secciones, tracks legacy, convenciones (A9) |
| `CHECKLIST.md` | ✅ | `LISTO` | Este archivo |
| `docs/Decisions.md` | ✅ | `LISTO` | Las decisiones del curso con su fecha; reemplaza al plan de migración, cerrado y borrado el 2026-11-22 (tag `migration-closed`) |
| `docs/lessons/` (guías de estudio) | ✅ | `LISTO` | Índice, reglas, plantilla y 85 guías de estudio, una por lección con código (teoría, mapa del código y fuentes verificadas), en `docs/lessons/<sección>/NN-<lección>.md` (B0″); `scripts/check-guide-links.sh` |
| `docs/Temario.md` | ✅ | `LISTO` | Las 88 entradas, los dos 🐉 y la trazabilidad (tandas 0 a 10), revisado con el usuario (B0 cerrado). El anterior, en `docs/archive/Temario-v1.md` |
| `docs/archive/Temario-Plan.md` y `docs/archive/prompts/temario-tanda.md` | ✅ | `LISTO` | Archivados al cerrar B0. Plan de B0 (plantilla, 11 tandas, versiones medidas) y prompt maestro por tanda |
| `docs/Versions.md` | ✅ | `LISTO` | Versiones de la base, por sección y de los tracks; cómo actualizar |
| `docs/LegacyKotlin.md` | ✅ | `LISTO` | Versiones 1.0 → 2.x, los tres tracks, cómo correrlos y trampas |
| `docs/Casos.md` | ✅ | `LISTO` | Diseño de los casos Banco y Mercado y su puente; se revisa al implementar |
| `docs/Rutas.md` | ✅ | `LISTO` | 10 rutas de estudio por objetivo; se actualiza al nacer cada lección (sus marcas **(Bn)**) |
| `docs/EffectiveKotlin.md` | ✅ | `LISTO` | *Effective Java* revisado en Kotlin, con enlaces a las lecciones (B9) |
| `docs/Plan-Cierre.md` | ✅ | `LISTO` | Plan de cierre: fase C (base a 2.5 y soluciones en la rama `solutions`), D (móvil pendiente) y E (secciones 14 a 19, por definir), con sus tandas (2026-12-14) |
| `docs/Propuesta-14-19.md` | 🟡 | `EN CREACIÓN` | Borrador de las secciones 14 a 19, sin aprobar; al aprobarse llena la fase E del plan de cierre |
| `docs/JavaToKotlin.md` | ✅ | `LISTO` | Chuleta Java → Kotlin sacada de `docs/Temario.md`, por tema y con la lección de cada fila (2026-12-14) |
| `CLAUDE.md` | ✅ | `LISTO` | Reescrito en A9: documentos y reglas de sincronía, versiones, arquitectura, niveles, leyenda, git |
| Compose de PostgreSQL 17.2, MySQL 8.4.3 y Valkey 9.2.2 | ✅ | `LISTO` | `docker/postgres`, `docker/mysql`, `docker/valkey` (B6′) |
| Contenedores de los tracks legacy (`docker/legacy-kotlin/`, `scripts/legacy.sh`) | ✅ | `LISTO` | `k14`/`k16`/`k19` con Temurin 11/17/21 por digest; `k19` probado en Apple Silicon |

[↑ Volver al índice](#índice)

## Migración (fase A)

✅ **Cerrada el 13 de noviembre de 2026** (tag `phase-a`).

| Paso | Listo | Notas |
|---|---|---|
| A0 · Línea base en git | ✅ | Tag `baseline-1.9.22` sobre `c33e8d1` |
| A1 · Repo público (sin referencias externas) | ✅ | Escaneo con `grep` antes de cada commit; caso de ejemplo provisional de pedidos |
| A2 · Esqueleto del monorepo | ✅ | `b5b5214` |
| A3 · `01-language` | ✅ | `0d734cd`, 85 pruebas |
| A4 · `04-data` | ✅ | `0d734cd`, 38 pruebas (18 de PostgreSQL y MySQL) |
| A5 · Cierre del movimiento | ✅ | Composite importado en IntelliJ; 123 pruebas en verde sin SKIPPED; tag `monorepo-1.9.22` |
| A7 · Base a Kotlin 2.x | ✅ | 4 subpasos, 123 pruebas en verde; notas en `22-legacy-kotlin19/docs/k2-notes.md` |
| A6 · Track `22-legacy-kotlin19` | ✅ | Wrapper propio 9.2.1, Kotlin 1.9.22, 4 pruebas de humo; fuera del composite |
| A8 · Contenedores legacy | ✅ | `./scripts/legacy.sh 19` = nativo (4 pruebas); `arm64` nativo |
| A9 · Documentación | ✅ | README con índice de secciones, CLAUDE.md reescrito; tag `phase-a` |

[↑ Volver al índice](#índice)

## Fase B

👉 **Fase B completa** (13 de diciembre de 2026): B7 (tag `phase-b7`, [detalle](#b7-en-detalle)) y B10 (tag `phase-b10`) cerradas; los dos 🐉 quedan como arneses sin solución en `27-dragons/`. El orden B8 → B9 → B7 → B10 lo pidió el usuario el 13 de diciembre de 2026. B9 (tag `phase-b9`, [detalle](#b9-en-detalle)) y B8 (tag `phase-b8`, [detalle](#b8-en-detalle)) cerradas. B5 (tag `phase-b5`), B6 (tag `phase-b6`, [detalle](#b6-en-detalle)) y B6′ (tag `phase-b6-prime`) cerradas. B0, B0′, B0″ y B1 están cerrados (tag `phase-b0`); B2 (tag `phase-b2`), B3 (tag `phase-b3`, [detalle](#b3-en-detalle)) y B4 (tag `phase-b4`, [detalle](#b4-en-detalle)), también. El orden va primero por lo pedido explícitamente (corrutinas, reactivo,
legacy, web y móvil) y deja lo transversal al final; las decisiones, en [`docs/Decisions.md`](docs/Decisions.md); el contenido de cada lección, en
[`docs/Temario.md`](docs/Temario.md) (su trazabilidad dice caso, ⚡ y ejercicios de cada una).

| Fase | Qué entrega | Lecciones | Depende de | Versiones a fijar antes de empezar | Estado |
|---|---|---|---|---|---|
| B0 · Temario | 88 entradas, los dos 🐉 y la trazabilidad, revisado | — | — | — | ✅ |
| B0′ · Casos Banco y Mercado | Código, datos (`datagen`), enunciados y ruta 🎯 en los casos | — | B0 (tandas 1 y 2) | — | ✅ |
| B0″ · Guías de estudio | 12 guías con teoría, mapa del código y fuentes verificadas | — | — | — | ✅ |
| B1 · Tutoriales | 5 tutoriales numerados, 72 ejercicios, 136 comprobaciones | — | — | — | ✅ |
| B2 · Ejercicios a la escala nueva | Las 12 lecciones con código: de 25 a 40 ejercicios, 🎤 marcados y su ⚡ ([detalle](#b2-en-detalle)) | 12 (rehacer ejercicios) | B0, B0′ | Ninguna | ✅ |
| **B3 · Corrutinas y reactivo** | `02-coroutines` y `03-reactive`, con su build (y en el `includeBuild` del composite) | 14 | B0 | kotlinx-coroutines 1.11.0 (y `-test`, `-reactor`, `-rx3`), Turbine 1.2.1, atomicfu 0.33.0, Reactor BOM 2026.0.0, reactor-kotlin-extensions 1.3.3, RxJava 3.1.12, RxKotlin 3.0.1 (fijadas) | ✅ |
| B4 · `01-language` nuevas | `generics`, `inline`, `interop`, `delegation`, `dsl`, `kotlin2` | 6 | B0 | JSpecify 1.0.1 (fijada; `interop` agrega Java al módulo) | ✅ |
| B5 · Tracks legacy | `20` y `21` creados y corriendo en sus contenedores; contenido de `22` | 10 | A8 | Track 14: Gradle 6.8.3, JUnit 5, kotlinx-coroutines 1.4.3; track 16: Gradle 7.6.4, Spring Boot 2.7.18 (fijadas) | ✅ |
| B6 · Backend web | `04 · r2dbc` (adelantado), `09-spring` (con WebFlux) y `10-ktor` | 8 | B3 | Spring Boot 4.2.0, r2dbc 1.0 (pool 1.0.2, h2 1.1.0, postgresql 1.1.3, mysql 1.4.3), SpringMockK 5.0.1, Ktor 3.6.2 (fijadas) | ✅ |
| B6′ · API Spring (`13-spring-api`) | La API de transferencias del Banco en dos sabores opcionales, `mvc` y `reactive`, con el mismo contrato de pruebas ([detalle](#13-spring-api)) | 2 proyectos | B6 | Spring Boot 4.2.0, springdoc 3.3.0, Resilience4j 2.4.0, EhCache 3.12.0, Caffeine 3.3.1, Valkey 9.2.2, Testcontainers 2.0.5; `@Retryable` del núcleo de Spring 7 (fijadas) | ✅ |
| B7 · Móvil | `11-multiplatform` y `12-android` (con iOS: Android SDK y Xcode instalados) | 11 | B3 | AGP 9.5.3, compileSdk 37.1 (lo pide la Compose BOM 2026.12.00), Compose Multiplatform 1.13.0, kotlinx-datetime 0.8.0, AndroidX (Room 2.8.5, Navigation 2.10.2, WorkManager 2.12.0, Lifecycle 2.11.1, DataStore 1.3.0), Hilt 2.61, Koin 4.2.2, Robolectric 4.18.1 (fijadas) | ✅ |
| B8 · Datos, pruebas y compilador | `04-data` nuevas (`exposed`, `jooq`, `sqldelight`), `05-testing`, `06-compiler` | 11 | — | Exposed 1.6.1, jOOQ 3.21.10, SQLDelight 2.4.1, Kotest 6.2.7, MockK 1.14.13, AssertK 0.28.1, Testcontainers 2.0.5, KSP 2.3.15, KotlinPoet 2.4.0, kctfork 0.15.0 (fijadas) | ✅ |
| B9 · Diseño, build y entrevistas | `07-design`, `08-build`, `25-interview` y `docs/EffectiveKotlin.md` | 10 | — | Arrow 2.3.0, detekt 1.23.8, ktlint-gradle 15.0.1 (ktlint 1.8.0), Kover 0.9.11, Dokka 2.3.1, Shadow 9.6.1, GraalVM Native Build Tools 1.1.21, GraalVM CE 21.0.2 (fijadas) | ✅ |
| B10 · Cierre | Los dos 🐉 y `26-kotlin-next` cuando Kotlin 2.5 salga estable | 1 + 2 🐉 | B2–B9 | Kotlin 2.5.0 (solo en `26-kotlin-next`; estable desde el 2 de diciembre de 2026) | ✅ |

**Total:** 12 lecciones rehechas (B2), 71 nuevas (B3–B10) y los dos sabores de `13-spring-api`, más los dos 🐉: 88
lecciones con código y 3484 ejercicios (README). Las versiones se fijaron en [`docs/Versions.md`](docs/Versions.md) al
empezar cada fase, sin subir nada que ya estuviera fijado.

[↑ Volver al índice](#índice)

### Riesgos

- ✅ **Versiones de los tracks confirmadas en B5:** Gradle 6.8.3 y JUnit 5 en el 14; Gradle 7.6.4 y las versiones de
  Spring Boot 2.7.18 en el 16.
- **IntelliJ y Gradle viejo**: puede que un IntelliJ actual no importe bien un proyecto con Gradle 6.8. Alternativa:
  abrir el track como proyecto aparte o trabajarlo solo por CLI y contenedor.
- ✅ **Móvil medido en B7:** AGP 9.5.3 acepta Gradle 9.9.1 y el target iOS compila y prueba con Xcode 27.2. Queda
  abierto solo el emulador: la imagen del AVD `Medium_Phone_2` estaba incompleta, así que las pruebas instrumentadas
  compilan pero no se corrieron (fase D, decisión 38: lo hace el usuario al estudiar móvil).
- ✅ **Versiones de `13-spring-api` fijadas en B6′:** Spring Boot 4.2.0 (Spring 7.1), `@Retryable` en el núcleo (sin
  Spring Retry), springdoc 3.3.0, EhCache 3.12.0, Caffeine 3.3.1, Resilience4j 2.4.0 y Valkey 9.2.2. La caché asíncrona
  del sabor `reactive` es Caffeine (EhCache por JCache queda en `mvc`, síncrona).
- **El composite usa el Gradle de la raíz** para todas las secciones incluidas. Si una sección necesita otro Gradle,
  sale del composite (como `12-android`).

[↑ Volver al índice](#índice)

### Cuándo una lección está lista (B2 en adelante)

- [ ] **Código** en el caso del temario (Banco, Mercado o los dos): `Main.kt` solo como demo y la lógica aparte.
- [ ] **Pruebas** en verde (`<Lección>Test.kt`), con PostgreSQL y MySQL arriba y ninguna `SKIPPED`.
- [ ] **`Exercises.md`** con 25 a 40 ejercicios graduados (orientativo: ~30 % 🟢, ~35 % 🟡, ~25 % 🟠, ~10 % 🔴), los 🎤
      marcados y su **⚡** con un criterio verificable (el del temario); sin soluciones.
- [ ] **Guía de estudio** en `docs/lessons/` (teoría, mapa del código, fuentes en inglés o español), con
      `scripts/check-guide-links.sh` sin enlaces rotos; los temas largos o difíciles, con más profundidad.
- [ ] **Documentos al día en el mismo cambio:** estado de la entrada del temario, tabla y conteos del README, esta
      fila del checklist y su bitácora, el plan y, si hay versiones nuevas, `docs/Versions.md`.
- [ ] **Commit** por tanda con el escaneo de referencias externas vacío; tag al cerrar cada fase.

[↑ Volver al índice](#índice)

### B7 en detalle

Las siete lecciones de `12-android` y las cuatro de `11-multiplatform`, más la verificación del ⚡ de `android14`.
Decidido con el usuario (2026-12-13): 11 y 12 fuera del composite con su propio wrapper (Gradle 9.9.1, que AGP 9.5.3
acepta); pruebas en la JVM y Robolectric (las instrumentadas se corren a mano con el emulador); KMP con targets jvm,
android, iosSimulatorArm64 y wasmJs; compileSdk 37.1 en vez de 36 (lo exige la Compose BOM confirmada) y cinco
librerías de prueba de JUnit 4 y AndroidX Test agregadas, aceptadas por el usuario. Las dos secciones se escribieron en
paralelo y se integraron por tanda. Commit y tag por tanda, sin push.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | Build de `12-android` (+ `:cases`), `android`, `compose` | 22 (3 + 8 + 11) | 80 + 2 ⚡ | ✅ |
| 2 | `architecture`, `androiddata`, `di` | 22 (7 + 8 + 7) | 120 + 3 ⚡ | ✅ |
| 3 | `background`, `androidtesting` + el ⚡ de `android14` | 13 (8 + 5) | 80 + 2 ⚡ | ✅ |
| 4 | `11-multiplatform`: `kmp`, `composemp`, `shared`, `web` | 61 (18 + 5 + 14 + 8 ejecuciones por target) | 160 + 4 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B9 en detalle

Las cuatro lecciones de `07-design`, las cuatro de `08-build`, las dos de `25-interview` y `docs/EffectiveKotlin.md`.
Decidido con el usuario (2026-12-13): mismo formato; detekt, ktlint y Kover aplicados solo dentro de `08-build` (al
repo entero es el ⚡); GraalVM CE 21 por SDKMAN, con la imagen nativa verificada por una tarea aparte (fuera de `test`);
en `25-interview`, ejemplos resueltos y material para los ejercicios. Las tres tandas se escribieron en paralelo (cada
una dueña de su sección) y se integraron en orden. Commit y tag por tanda, sin push.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | `07-design`: `idioms`, `gof`, `fp`, `architecture` | 45 (11 + 12 + 9 + 13) | 160 + 4 ⚡ | ✅ |
| 2 | `08-build`: `gradle`, `quality`, `docs`, `packaging` | 35 (10 + 9 + 8 + 8) | 160 + 4 ⚡ | ✅ |
| 3 | `25-interview`: `livecoding`, `prreview` + `docs/EffectiveKotlin.md` | 19 (9 + 10) | 80 + 2 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B8 en detalle

Las tres lecciones nuevas de `04-data`, las cuatro de `05-testing` y las cuatro de `06-compiler`. Decidido con el
usuario al empezar (2026-12-13): B8 y B9 antes que B7; mismo formato (40 + ⚡ como el 41, 6 🎤); versiones medidas y
confirmadas (fila de B8); jOOQ genera desde los DDL (`DDLDatabase`, sin base en el build); `05-testing` un módulo en el
composite; `06-compiler` con subproyectos por lección y un plugin de K2 (FIR) mínimo atado a 2.4.21. Commit y tag por
tanda, sin push.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | `04-data`: `exposed`, `jooq`, `sqldelight` | 62 (27 + 25 + 10) | 120 + 3 ⚡ | ✅ |
| 2 | `05-testing`: `kotest`, `mockk`, `assertions`, `testcontainers` | 63 (23 + 12 + 11 + 17) | 160 + 4 ⚡ | ✅ |
| 3 | `06-compiler`: `bytecode`, `reflection`, `ksp`, `compilerplugins` | 53 (14 + 15 + 11 + 13) | 160 + 4 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B6 en detalle

`04 · r2dbc`, las cuatro lecciones de `09-spring` y las tres de `10-ktor`, con código, pruebas, ejercicios, ⚡ y guía.
Decidido con el usuario (2026-12-12): versiones en lo último estable, confirmadas (fila de B6); `09-spring` con un
subproyecto por lección y Testcontainers con `@ServiceConnection` donde haya base; `10-ktor` en un módulo (Netty en el
servidor, CIO en el cliente, `MockEngine` en pruebas); `r2dbc` con H2, PostgreSQL y MySQL y el mismo contrato. La
tanda 4 de B5 (`boot27`, `migration16`) va justo después de la tanda 1 de B6, porque porta su API.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | `04 · r2dbc`, build de `09-spring`, `boot` | 40 (30 + 10) | 80 + 2 ⚡ | ✅ |
| 2 | `springdata` (Testcontainers), `springtesting` (dos *test suites*) | 21 | 80 + 2 ⚡ | ✅ |
| 3 | `webflux` (Netty, SSE, `coRouter`, `WebClient`; ⚡ achicado) | 10 | 40 + ⚡ | ✅ |
| 4 | `10-ktor`: `server`, `client`, `ktortesting` (sin red: `testApplication` y `MockEngine`) | 18 | 120 + 3 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B5 en detalle

Los tres tracks legacy con sus lecciones, cada una con código, pruebas con el compilador real, ejercicios, ⚡ y guía.
Decidido con el usuario al empezar (2026-12-12): mismo formato que B2–B4 (40 + ⚡ como el 41, 6 🎤); librerías en la
última versión compilada para cada Kotlin y nunca se suben; `android14` es lectura y demo JVM, con su ⚡ verificado en
B7 (necesita `12-android`); `boot27` y `migration16` portan la API de `09 · boot`, así que van después de la tanda 1
de B6; el track 16 llega a PostgreSQL por `host.docker.internal:25432`. Commit y tag por tanda, sin push.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | Build del track 20 (Gradle 6.8.3, JDK 11), `language14`, `coroutines14` | 15 | 80 + 2 ⚡ | ✅ |
| 2 | `android14`, `migration14` (con `scripts/migration-hops.sh`), build del track 21 (Gradle 7.6.4, JDK 17), `language16` | 23 | 120 + 3 ⚡ | ✅ |
| 3 | Track 22: `language19`, `k2migration`, `compat` | 18 | 120 + 3 ⚡ | ✅ |
| 4 | `boot27` (subproyecto con Boot 2.7.18 y PostgreSQL), `migration16` (después de `09 · boot`) | 15 | 80 + 2 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B4 en detalle

Las 6 lecciones nuevas de `01-language`, con código, pruebas, ejercicios, ⚡ y guía (numeradas 29–34 en el README).
Decidido con el usuario al empezar (2026-11-24): 3 tandas de 2, de menos a más riesgo en el build; mismo formato que
B2 y B3 (40 + ⚡ como el 41, 6 🎤, sin prueba provista para el ⚡); commit y tag por tanda, sin push. Para `interop`:
JSpecify fijado en su última versión estable, `-Werror` solo en `javac` (nunca `allWarningsAsErrors` en todo el
módulo, que tiene avisos a propósito) y `javap` desde la prueba con `ToolProvider`. `kotlin2` extiende
`scripts/version-probes.sh`.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | `generics`, `inline` | 27 | 80 + 2 ⚡ | ✅ |
| 2 | `delegation`, `dsl` | 20 | 80 + 2 ⚡ | ✅ |
| 3 | `interop` (Java en el módulo, JSpecify), `kotlin2` (con `version-probes.sh`) | 24 (5 en Java) | 80 + 2 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B3 en detalle

Las 14 lecciones nuevas de corrutinas y reactivo, con código, pruebas, ejercicios, ⚡ y guía. Decidido con el usuario
al empezar (2026-11-22): versiones en lo último estable (ver la fila de B3); cada sección trae **copias mínimas propias**
de los casos (paquete `cases`: `Money`, tickers, clientes `suspend`) y genera sus datos en código, sin depender de otra
sección; `dispatchers` simula el repositorio JDBC en vez de usar el de `04-data`; mismo formato de ejercicios que B2
(40 + ⚡ como el 41, 6 🎤, sin prueba provista para el ⚡); 4 tandas con commit y tag cada una, sin push.

| Tanda | Lecciones | Pruebas | Ejercicios | Estado |
|---|---|---|---|---|
| 1 | Build de `02-coroutines`, `fundamentals`, `cancellation`, `dispatchers` | 37 | 120 + 3 ⚡ | ✅ |
| 2 | `channels`, `flow`, `hotflows` | 33 | 120 + 3 ⚡ | ✅ |
| 3 | `sync`, `internals`, `testing`, `loom` | 39 | 160 + 4 ⚡ | ✅ |
| 4 | Build de `03-reactive`, `reactor`, `rxjava`, `bridges`, `backpressure` | 39 | 160 + 4 ⚡ | ✅ |

[↑ Volver al índice](#índice)

### B2 en detalle

Las 12 lecciones con código ya tienen guía, código y pruebas en los casos; B2 lleva sus ejercicios a la escala nueva.
Los ⚡ son los del temario. Decidido con el usuario al empezar: 4 tandas de 3 en este orden (1: `basics`, `control`,
`strings` · 2: `oop`, `io`, `collections` · 3: `functional`, `json`, `datetime` · 4: `exceptions`, `jdbc`, `jpa`); se
conservan los ejercicios que había y se agregan hasta 40, dentro de su nivel; el ⚡ es el número 41, con su criterio
en el enunciado y sin prueba provista; 🎤 como etiqueta (unos 6 por lección); revisión del usuario antes de cada commit.

| Lección | Ejercicios hoy | Meta | 🎤 | ⚡ | Estado |
|---|---|---|---|---|---|
| `01-language` · `basics` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Calculadora de precisión arbitraria | ✅ |
| `01-language` · `control` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Matcher por búsqueda binaria | ✅ |
| `01-language` · `strings` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Códec estilo FIX | ✅ |
| `01-language` · `oop` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Evaluador de expresiones con `sealed` | ✅ |
| `01-language` · `io` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Conciliador de extracto | ✅ |
| `01-language` · `collections` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ `HashMap` propio | ✅ |
| `01-language` · `functional` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Librería de operadores de `Sequence` | ✅ |
| `01-language` · `json` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Serializador para un formato binario | ✅ |
| `01-language` · `datetime` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Velas por sesión | ✅ |
| `01-language` · `exceptions` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ `TransferService` completo | ✅ |
| `04-data` · `jdbc` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Ledger concurrente en tres motores | ✅ |
| `04-data` · `jpa` | 40 + ⚡ | 25–40 | ✅ 6 | ✅ Ledger en JPA con concurrencia | ✅ |

[↑ Volver al índice](#índice)

## Cierre del curso

⬜️ **Pendiente.** El plan, con decisiones y tandas, está en [`docs/Plan-Cierre.md`](docs/Plan-Cierre.md) (decisiones
36 a 39).

| Fase | Qué entrega | Tandas | Condición | Estado |
|---|---|---|---|---|
| C1 · Base a Kotlin 2.5 | Secciones del composite, móvil y 🐉 en el último 2.5.x, con el plugin FIR adaptado y los documentos al día | C1.1 (medir y confirmar) a C1.4 | La línea 2.5 sigue estable al empezar (2.5.0 lo es desde el 2 de diciembre de 2026) | ⬜️ `PENDIENTE` |
| C2 · Soluciones | Todos los ejercicios, los ⚡, los tutoriales y los dos 🐉 resueltos en la rama `solutions`; `main` sigue sin soluciones | C2.1 a C2.26 | Después de `phase-c1` | ⬜️ `PENDIENTE` |
| D · Móvil pendiente | `12-android` sobre el dominio de `11 · shared` y la prueba instrumentada corrida en el emulador; lo hace el usuario | D1, D2 | Cuando el usuario llegue a la ruta móvil; no depende de C | ⬜️ `PENDIENTE` |
| E · Secciones 14 a 19 | Por definir | Por definir | Que se apruebe [`docs/Propuesta-14-19.md`](docs/Propuesta-14-19.md) | ⬜️ por definir |

**Fase D, paso a paso:**

- [ ] D1 · Que `12-android` use el dominio de `11 · shared` en vez de sus copias en `:cases`.
- [ ] D2 · Correr `cd 12-android && ./gradlew :androidtesting:connectedDebugAndroidTest` con la imagen android-36 del
      AVD `Medium_Phone_2` reinstalada.

**Fase E, por definir** (se llena al aprobar la propuesta):

| Sección | Lecciones | Tandas | Estado |
|---|---|---|---|
| `14-messaging` | Por definir | Por definir | ⬜️ por definir |
| `15-distributed` | Por definir | Por definir | ⬜️ por definir |
| `16-performance` | Por definir | Por definir | ⬜️ por definir |
| `17-native` | Por definir | Por definir | ⬜️ por definir |
| `18-ai` | Por definir | Por definir | ⬜️ por definir |
| `19-concurrency-lab` | Por definir | Por definir | ⬜️ por definir |
| 🐉 de la fase E | Por definir | Por definir | ⬜️ por definir |

---

[↑ Volver al índice](#índice)

## Secciones

| Sección | Estructura | Build base | Código | Pruebas | Ejercicios | Tutorial / docs | Estado |
|---|---|---|---|---|---|---|---|
| [`tutorials`](#tutorials) | ✅ | ➖ | ➖ | ➖ | ✅ 72 | ✅ 5 de 5 | `LISTO` |
| [`01-language`](#01-language) | ✅ | ✅ Gradle (2.4.21) | ✅ 16 de 16 | ✅ 178 | ✅ 656 | ➖ | `LISTO` |
| [`02-coroutines`](#02-coroutines) | ✅ | ✅ Gradle (2.4.21) | ✅ 10 de 10 | ✅ 109 | ✅ 410 | ➖ | `LISTO` |
| [`03-reactive`](#03-reactive) | ✅ | ✅ Gradle (2.4.21) | ✅ 4 de 4 | ✅ 39 | ✅ 164 | ➖ | `LISTO` |
| [`04-data`](#04-data) | ✅ | ✅ Gradle (2.4.21; jOOQ y SQLDelight generan código) | ✅ 6 de 6 | ✅ 142 | ✅ 246 | ➖ | `LISTO` |
| [`05-testing`](#05-testing) | ✅ | ✅ Gradle (2.4.21) | ✅ 4 de 4 | ✅ 63 | ✅ 164 | ➖ | `LISTO` |
| [`06-compiler`](#06-compiler) | ✅ | ✅ Gradle (2.4.21, un subproyecto por lección) | ✅ 4 de 4 | ✅ 53 | ✅ 164 | ➖ | `LISTO` |
| [`07-design`](#07-design) | ✅ | ✅ Gradle (2.4.21, Java en `gof`) | ✅ 4 de 4 | ✅ 45 | ✅ 164 | ➖ | `LISTO` |
| [`08-build`](#08-build) | ✅ | ✅ Gradle (catálogo + `build-logic`) | ✅ 4 de 4 | ✅ 35 | ✅ 164 | ➖ | `LISTO` |
| [`09-spring`](#09-spring) | ✅ | ✅ Gradle (Boot 4.2.0, un módulo por lección) | ✅ 4 de 4 | ✅ 41 | ✅ 164 | ➖ | `LISTO` |
| [`10-ktor`](#10-ktor) | ✅ | ✅ Gradle (2.4.21, Ktor 3.6.2) | ✅ 3 de 3 | ✅ 18 | ✅ 123 | ➖ | `LISTO` |
| [`11-multiplatform`](#11-multiplatform) | ✅ | ✅ Gradle 9.9.1 propio (KMP 2.4.21, AGP 9.5.3, Compose MP 1.13.0) | ✅ 4 de 4 | ✅ 61 | ✅ 164 | ➖ | `LISTO` |
| [`12-android`](#12-android) | ✅ | ✅ AGP 9.5.3 (wrapper propio 9.9.1, un módulo por lección) | ✅ 7 de 7 | ✅ 57 | ✅ 287 | ➖ | `LISTO` |
| [`13-spring-api`](#13-spring-api) | ✅ | ✅ Gradle (Boot 4.2.0; `contract`, `mvc`, `reactive`) | ✅ 2 de 2 | ✅ 31 | ✅ 82 | ➖ | `LISTO` |
| [`20-legacy-kotlin14`](#20-legacy-kotlin14) | ✅ | ✅ Gradle 6.8.3 (1.4.32) | ✅ 4 de 4 | ✅ 28 | ✅ 164 | ➖ | `LISTO` |
| [`21-legacy-kotlin16`](#21-legacy-kotlin16) | ✅ | ✅ Gradle 7.6.4 (1.6.21) | ✅ 3 de 3 | ✅ 25 | ✅ 123 | ➖ | `LISTO` |
| [`22-legacy-kotlin19`](#22-legacy-kotlin19) | ✅ | ✅ Gradle 9.2.1 (1.9.22) | ✅ 3 de 3 + humo | ✅ 22 | ✅ 123 | ✅ `k2-notes.md` | `LISTO` |
| [`25-interview`](#25-interview) | ✅ | ✅ Gradle (2.4.21) | ✅ 2 de 2 | ✅ 19 | ✅ 82 | ✅ `docs/EffectiveKotlin.md` | `LISTO` |
| [`26-kotlin-next`](#26-kotlin-next) | ✅ | ✅ Gradle (2.5.0, fuera del composite) | ✅ 1 de 1 | ✅ 11 | ✅ 40 | ➖ | `LISTO` |

[↑ Volver al índice](#índice)

## Lecciones

Las 88 lecciones con código están `LISTO`: código en los casos, pruebas, 40 ejercicios más su ⚡ y guía de estudio.
La columna **Fase** dice en qué fase nació o se completó cada lección. Sus soluciones llegan en la fase C2, en la rama
`solutions` ([plan](docs/Plan-Cierre.md)).

[↑ Volver al índice](#índice)

### tutorials

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| — | `01-install` | ✅ ejemplos | ✅ `check.sh` (14) | ✅ 12 | ➖ | ➖ (su README) | B1 | `LISTO` |
| — | `02-cli` | ✅ ejemplos | ✅ `check.sh` (30) | ✅ 15 | ➖ | ➖ (su README) | B1 | `LISTO` |
| — | `03-repl` | ✅ ejemplos | ✅ `check.sh` (17) | ✅ 15 | ➖ | ➖ (su README) | B1 | `LISTO` |
| — | `04-decompile` | ✅ ejemplos | ✅ `check.sh` (47) | ✅ 16 | ✅ enunciado | ➖ (su README) | B1 | `LISTO` |
| — | `05-debug` | ✅ ejemplos | ✅ `check.sh` (28) | ✅ 14 | ➖ | ➖ (su README) | B1 | `LISTO` |

[↑ Volver al índice](#índice)

### 01-language

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 1 | `basics` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 2 | `control` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 3 | `strings` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 4 | `oop` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 5 | `io` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 6 | `collections` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 7 | `functional` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 8 | `json` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 9 | `datetime` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 14 | `exceptions` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 29 | `generics` | ✅ | ✅ 13 | ✅ 40 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 30 | `inline` | ✅ | ✅ 14 | ✅ 40 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 31 | `delegation` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 32 | `dsl` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 33 | `interop` | ✅ | ✅ 14 | ✅ 40 | ✅ enunciado | ✅ | B4 | `LISTO` |
| 34 | `kotlin2` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B4 | `LISTO` |

[↑ Volver al índice](#índice)

### 02-coroutines

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 15 | `fundamentals` | ✅ | ✅ 11 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 16 | `cancellation` | ✅ | ✅ 16 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 17 | `dispatchers` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 18 | `channels` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 19 | `flow` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 20 | `hotflows` | ✅ | ✅ 9 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 21 | `sync` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 22 | `internals` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 23 | `testing` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 24 | `loom` | ✅ | ✅ 5 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |

[↑ Volver al índice](#índice)

### 03-reactive

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 25 | `reactor` | ✅ | ✅ 9 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 26 | `rxjava` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 27 | `bridges` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |
| 28 | `backpressure` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B3 | `LISTO` |

[↑ Volver al índice](#índice)

### 04-data

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 10–12 | `jdbc` (SQLite, PostgreSQL, MySQL) | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 13 | `jpa` | ✅ | ✅ | ✅ 40 | ✅ enunciado | ✅ | B2 | `LISTO` |
| 55 | `exposed` | ✅ | ✅ 27 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 56 | `jooq` | ✅ | ✅ 25 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 43 | `r2dbc` | ✅ | ✅ 30 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 57 | `sqldelight` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |

[↑ Volver al índice](#índice)

### 05-testing

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 58 | `kotest` | ✅ | ✅ 23 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 59 | `mockk` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 60 | `assertions` | ✅ | ✅ 11 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 61 | `testcontainers` | ✅ | ✅ 17 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |

[↑ Volver al índice](#índice)

### 06-compiler

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 62 | `bytecode` | ✅ | ✅ 14 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 63 | `reflection` | ✅ | ✅ 15 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 64 | `ksp` | ✅ | ✅ 11 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |
| 65 | `compilerplugins` | ✅ | ✅ 13 | ✅ 40 | ✅ enunciado | ✅ | B8 | `LISTO` |

[↑ Volver al índice](#índice)

### 07-design

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 66 | `idioms` | ✅ | ✅ 11 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 67 | `gof` | ✅ | ✅ 12 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 68 | `fp` | ✅ | ✅ 9 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 69 | `architecture` | ✅ | ✅ 13 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |

[↑ Volver al índice](#índice)

### 08-build

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 70 | `gradle` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 71 | `quality` | ✅ | ✅ 9 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 72 | `docs` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 73 | `packaging` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |

[↑ Volver al índice](#índice)

### 09-spring

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 44 | `boot` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 47 | `springdata` | ✅ | ✅ 11 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 49 | `webflux` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 48 | `springtesting` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |

[↑ Volver al índice](#índice)

### 10-ktor

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 50 | `server` | ✅ | ✅ 6 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 51 | `client` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |
| 52 | `ktortesting` | ✅ | ✅ 4 | ✅ 40 | ✅ enunciado | ✅ | B6 | `LISTO` |

[↑ Volver al índice](#índice)

### 11-multiplatform

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 83 | `kmp` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 84 | `composemp` | ✅ | ✅ 5 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 85 | `shared` | ✅ | ✅ 7 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 86 | `web` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |

[↑ Volver al índice](#índice)

### 12-android

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 76 | `android` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 77 | `compose` | ✅ | ✅ 11 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 78 | `architecture` | ✅ | ✅ 7 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 79 | `androiddata` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 80 | `di` | ✅ | ✅ 7 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 81 | `background` | ✅ | ✅ 8 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |
| 82 | `androidtesting` | ✅ | ✅ 5 | ✅ 40 | ✅ enunciado | ✅ | B7 | `LISTO` |

[↑ Volver al índice](#índice)

### 13-spring-api

La API de transferencias del Banco como proyecto guiado, en dos sabores con el mismo contrato de pruebas. Cada sabor es
opcional: se puede hacer uno, los dos o saltar la sección.

| # | Sabor | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 53 | `mvc` (Spring MVC, JPA, EhCache 3 + Valkey) | ✅ | ✅ 16 | ✅ 40 | ✅ enunciado | ✅ | B6′ | `LISTO` |
| 54 | `reactive` (WebFlux, corrutinas, R2DBC, Caffeine + Valkey) | ✅ | ✅ 15 | ✅ 40 | ✅ enunciado | ✅ | B6′ | `LISTO` |

Los dos llevan Spring Security, springdoc-openapi, Actuator, `@ConfigurationProperties`, beans, reintentos contra el
cliente de tipos de cambio y Testcontainers (PostgreSQL y Valkey). Sus entradas del temario se escribieron al empezar B6′; el
contrato (`contract`) lo pasan los dos sabores.

[↑ Volver al índice](#índice)

### 20-legacy-kotlin14

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 35 | `language14` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 36 | `coroutines14` | ✅ | ✅ 5 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 37 | `android14` | ✅ | ✅ 6 | ✅ 40 | ✅ enunciado (verificado en B7: la versión nueva compila y pasa en Robolectric; la vieja, de lectura) | ✅ | B5 | `LISTO` |
| 38 | `migration14` | ✅ | ✅ 7 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |

[↑ Volver al índice](#índice)

### 21-legacy-kotlin16

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 39 | `language16` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 45 | `boot27` | ✅ | ✅ 9 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 46 | `migration16` | ✅ | ✅ 6 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |

[↑ Volver al índice](#índice)

### 22-legacy-kotlin19

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 40 | `language19` | ✅ | ✅ 6 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 41 | `k2migration` | ✅ | ✅ 5 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |
| 42 | `compat` | ✅ | ✅ 7 | ✅ 40 | ✅ enunciado | ✅ | B5 | `LISTO` |

[↑ Volver al índice](#índice)

### 25-interview

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 74 | `livecoding` | ✅ | ✅ 9 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |
| 75 | `prreview` | ✅ | ✅ 10 | ✅ 40 | ✅ enunciado | ✅ | B9 | `LISTO` |

[↑ Volver al índice](#índice)

### 26-kotlin-next

| # | Lección | Código | Pruebas | Ejercicios | ⚡ | Guía | Fase | Estado |
|---|---|---|---|---|---|---|---|---|
| 87 | `kotlin25` | ✅ | ✅ 11 | ✅ 40 | ➖ | ✅ | B10 | `LISTO` |

[↑ Volver al índice](#índice)

### 🐉 Jefes finales

| Proyecto | Fase | Estado |
|---|---|---|
| Mini `kotlinx.coroutines` (`02` + `06`) — arnés en `27-dragons/01-mini-coroutines` (16 de sus 18 pruebas en rojo a propósito) | B10 | `LISTO` (sin solución, como todo ejercicio) |
| Producto full-stack de finanzas: backend + cliente KMP (`04` + `09`/`10` + `11`/`12` + `08`) — arnés en `27-dragons/02-fullstack` (sus 8 pruebas en rojo a propósito) | B10 | `LISTO` (sin solución, como todo ejercicio) |

[↑ Volver al índice](#índice)

## Bitácora

- **2026-11-10** · Repo git creado (`a45fc23`, `c33e8d1`) con el curso v1: 14 lecciones, 123 pruebas, 289 ejercicios,
  sin referencias externas. Dominio de ejemplo provisional: pedidos de tienda.
- **2026-11-10** · `Plan-Migracion-Monorepo.md` (`003ce5d`): secciones, tracks legacy 1.4 / 1.6 / 1.9, estrategia de
  contenedores, fases A y B, y 10 ideas de caso de finanzas.
- **2026-11-10** · Estructura del monorepo (`b5b5214`) y movimiento de las lecciones a `01-language` y `04-data`
  (`0d734cd`): composite build en la raíz, todo sigue en Kotlin 1.9.22; 123 pruebas en verde con PostgreSQL y MySQL.
  Siguiente sesión: A7, migrar la base a Kotlin 2.x.
- **2026-11-12** · Cierre de A0 y A5: tag `baseline-1.9.22` sobre `c33e8d1`; composite importado en IntelliJ
  (`01-language` y `04-data` como builds incluidos); `./gradlew clean test` en la raíz con 123 pruebas en verde y
  0 SKIPPED (PostgreSQL y MySQL arriba). Tag `monorepo-1.9.22` sobre el commit de cierre. Siguiente: A7.
- **2026-11-13** · A7: base a **Kotlin 2.4.21** en 4 subpasos, cada uno con las 123 pruebas en verde y 0 SKIPPED:
  Gradle 9.9.1; Kotlin 2.4.21 + kotlinx-serialization 1.13.0 + Kermit 2.2.0; drivers, H2, slf4j y JUnit 5.14.4;
  Hibernate 7.4.15. Salida de los 14 `Main` comparada con `monorepo-1.9.22`: solo cambian mensajes de Hibernate y de
  serialization. 3 avisos nuevos de K2 corregidos; `explicitNulls` ya no pide opt-in. Nuevos: `.sdkmanrc`,
  `docs/Versions.md`, `22-legacy-kotlin19/docs/k2-notes.md`. Siguiente: A6.
- **2026-11-13** · A6: `22-legacy-kotlin19` con wrapper propio (Gradle 9.2.1), Kotlin 1.9.22, `.sdkmanrc` y 4 pruebas de
  humo (`data object`, `entries`, `..<`, y el `toString()` de una lambda, que delata si corre K1 o K2). Fuera del
  composite: `cd 22-legacy-kotlin19 && ./gradlew test`. Remoto `origin` en GitHub. Siguiente: A8.
- **2026-11-13** · A8: `docker/legacy-kotlin/compose.yaml` con `k14`, `k16` y `k19` (Temurin 11.0.33, 17.0.21 y 21.0.13,
  fijadas por digest, `arm64` nativo), `scripts/legacy.sh` y `docs/LegacyKotlin.md`. `./scripts/legacy.sh 19` pasa las
  4 pruebas igual que en nativo; caché en el volumen `gradle-home`. Siguiente: A9.
- **2026-11-13** · A9 y **cierre de la fase A**: README con documentos, requisitos, uso en IDE y terminal, índice de
  las 18 secciones con nivel de build y estado, tracks legacy y convenciones; CLAUDE.md reescrito (qué documento
  manda en qué, reglas de sincronía, versiones, niveles de build, leyenda completa, reglas de git). Tag `phase-a`.
  Siguiente: B0′, elegir el caso de finanzas.
- **2026-11-13** · B0′, diseño: dos casos con puente, Banco (ledger de doble partida, transferencias idempotentes,
  conciliación) y Mercado (feed de ticks, velas OHLC, libro de órdenes, P&L), escritos en `docs/Casos.md` con
  entidades, invariantes, datos sintéticos, uso por lección, nueva ruta 🎯 y plan de reemplazo en 6 tandas.
- **2026-11-13** · B1, tutoriales `cli` y `repl` con ejemplos del caso Banco y Mercado, 15 ejercicios cada uno y un
  `check.sh` que verifica cada comando del texto (30 y 17 comprobaciones). Medido con Kotlin 2.4.21: bytecode por
  defecto Java 8, `-include-runtime` mete también `kotlin-reflect` (5.7 MB), `-language-version`/`-api-version` 1.9
  ya no se aceptan, y el REPL de `kotlinc` no arranca (2.1.21 lo corría con lenguaje 1.9). `.sdkmanrc` de la raíz con
  `kotlin=2.4.21`.
- **2026-11-13** · B1 cerrado: tutoriales `install` (14 comprobaciones), `decompile` (47, con el ⚡ del catálogo de 20
  construcciones como ejercicio) y `debug` (28). Medido: `jvmToolchain(17)` compila con el 17 aunque Gradle corra en
  21; con target 21 el `when` sobre `sealed` es `typeSwitch` y la `sealed` lleva `PermittedSubclasses`; el campo de un
  `lateinit` es público; `filter { }` no crea lambda; `jdb` no entiende operadores de Kotlin; `DebugProbes` solo
  funcionó como `-javaagent`. 5 tutoriales, 72 ejercicios, 136 comprobaciones.
- **2026-11-13** · B0, plan de trabajo: `docs/Temario-Plan.md` (plantilla de lección, 88 entradas en 9 tandas de
  contenido más la base y el cierre, reglas, referencia de versiones medida con `kotlinc` 1.9.22, 2.1.21 y 2.4.21) y el
  prompt maestro parametrizable `docs/prompts/temario-tanda.md`.
- **2026-11-13** · B0, tanda 0: `kotlinc` 2.2.21 y 2.3.21 instalados con SDKMAN (sin cambiar el default); referencia de
  versiones con cinco compiladores en `docs/Temario-Plan.md`, reproducible con `scripts/version-probes.sh` (20
  construcciones; p. ej. guardas en `when` y `$$` `[2.2]`, `Instant`/`Clock` `[2.3]`, *context parameters* `[2.4]`,
  *context receivers* `[rm 2.4]`). `docs/Temario.md` nuevo: leyenda, mapa general, 88 entradas pendientes por tanda,
  chuleta, idioms y trampas consolidadas al día; el anterior pasó a `docs/archive/Temario-v1.md`.
- **2026-11-13** · B0, tanda 1: `docs/Temario.md` con los 5 tutoriales (versión corta) y `basics`, `control`,
  `strings`, `oop` e `io` en la plantilla nueva, descritas con Banco y Mercado y una nota "Hoy → B0′" de lo que
  cambia frente al código de pedidos. `kotlinc` 1.4.31, 1.5.31, 1.6.21, 1.7.21, 1.8.20 y 2.0.21 instalados con
  SDKMAN (sin cambiar el default; los 1.4 corren con JDK 11); `scripts/version-probes.sh` acepta opciones por probe,
  distingue deprecación con aviso y con error, y mide 47 construcciones con once compiladores (p. ej. `sealed
  interface` y `value class` `[1.5]`, `readln` `[1.6]`, `when` no exhaustivo como error `[1.7]`, `path.walk` `[2.1]`,
  `toLowerCase()` error desde 2.1). Medido aparte: `MutableList.removeFirst()` contra JDK 21 llama a
  `java.util.List.removeFirst` sin aviso. ⚡ nuevos: matcher por búsqueda binaria, códec estilo FIX, conciliador.
- **2026-11-13** · B0, tanda 2: `collections`, `functional`, `json`, `datetime` y `exceptions` en la plantilla nueva,
  con la ruta 🎯 por bloque (Mercado en 1 a 4, Banco en 5). Medido con el jar de kotlinx-serialization 1.13.0:
  `explicitNulls` y `namingStrategy` estables; `decodeToSequence` y `classDiscriminatorMode` todavía piden opt-in.
  ⚡ nuevos: velas por sesión (`datetime`) y `TransferService` completo (`exceptions`); los de `collections`,
  `functional` y `json` son los del plan, con datos del Mercado.
- **2026-11-22** · Revisión de estado y verificación de la base en Kotlin 2.x: `./gradlew clean test --rerun-tasks
  --warning-mode=all` en verde y sin avisos (85 de 85 en `01-language`; 38 en `04-data` con las 18 de PostgreSQL y
  MySQL `SKIPPED` porque sus puertos estaban tomados por contenedores de otro proyecto); los 12 `Main` corren;
  `22-legacy-kotlin19` en verde con 1.9.22. Sección de estado del plan reescrita (B1 ✅, B0 en la tanda 2, B0′ con el
  diseño hecho) y README al día. Propuesta nueva en el plan (sección 12, paso B0″): guías de lección en
  `docs/lessons/<sección>/NN-<lección>.md`, pendiente de revisión.
- **2026-11-22** · Decisiones de la revisión: guías de lección en carpetas por sección (`docs/lessons/<sección>/NN-<lección>.md`),
  escritas antes de B0′; nuevo orden de la fase B: B0″ → B0′ tandas 1 a 4 → B0 tandas 3, 4, 6 y 5 → B0′ tandas 5 y 6
  → B0 tandas 7 a 10 y revisión. Tag `b0-status-review` en el commit de la revisión de estado.
- **2026-11-22** · **B0″ cerrado:** `docs/lessons/` con `README.md` (reglas e índice), `_template.md` y 12 guías que
  describen el código tal como está (10 de `01-language`, `jdbc` y `jpa`), con recorrido sugerido, mapa archivo →
  símbolos → prueba y estado. Cada símbolo, archivo y nombre de prueba citado se comprobó contra el código con un
  script, y todos los enlaces resuelven. Regla de sincronía nueva en CLAUDE.md y README ("Agregar una lección").
  Pruebas sin cambios: 123 de 123 con PostgreSQL y MySQL arriba (0 `SKIPPED`).
- **2026-11-22** · **B0′, tanda 1 (datos y generador):** paquete `datagen` en `01-language` (`MarketData.kt`,
  `BankData.kt`, `Datasets.kt`, `Main.kt`; `-Plesson=datagen`) con semilla fija y `java.util.Random`. Genera
  `ticks.json` (2,005 ticks de 5 tickers en 10 días hábiles que cruzan el fin del horario de verano, con nulos, clave
  desconocida, duplicados, desorden, un hueco y un tick fuera de horario), `bank-statement.csv` y su contraparte
  `ledger-movements.csv` (nuevo: hace falta para conciliar), y `fx-rates.json` (con un día sin tasa). `DatagenTest`
  (7 pruebas) comprueba determinismo, que los recursos coinciden byte a byte con el generador y cada imperfección.
  `orders.json` y `sales.csv` siguen hasta la tanda 6. 130 pruebas (92 + 38), 0 `SKIPPED`.
- **2026-11-22** · **B0′, tanda 2 (`json` e `io`):** `json` lee `ticks.json` como `Tick` (`@SerialName` para `ts`,
  `bid-price`, `ask-price`; precios `BigDecimal` como cadena; `explicitNulls` para los campos que faltan) y
  `MarketEvent` sellado (`Trade`, `Quote`, `Halt`) reemplaza a `Payment`; `DailyClose` reemplaza a `Invoice`.
  `io` lee `bank-statement.csv` y `ledger-movements.csv` con un CSV que respeta comillas (`splitCsvLine`, porque
  `split(",")` parte las descripciones) y concilia exacto (`reconcileExact`: 21 conciliadas, 6 y 6 sin pareja, que es
  lo que resuelve el ⚡ con tolerancias). Ejercicios `json` 08 e `io` 07 y 08 apuntan a los datos nuevos (el resto de
  los enunciados, en la tanda 6). Guías `05-io` y `08-json` reescritas. 134 pruebas (96 + 38), 0 `SKIPPED`.
- **2026-11-22** · **B0′, tanda 3 (`basics`, `oop`, `exceptions`):** `basics/Money.kt` con el `Money` de `Casos.md`
  (`data class`; el `init` valida la escala y `Money.of`/`ofCents` la normalizan, porque un `init` no puede reasignar
  un `val`; `HALF_EVEN`; operadores que exigen la misma moneda), que importan `oop`, `exceptions` y `json`. `oop`:
  cuentas con `Money` y `AccountStatus`, `EscrowAccount`, `AccountType` con cuerpo por constante, `Side`, `Order`
  sellado (`LimitOrder`, `MarketOrder`), `Position`, `Ticker`, `TransferId` (`value class` con `init`).
  `exceptions`: `BankException` sellada (las cinco de `Casos.md` más `FxUnavailable` para envolver la causa),
  `TransferService` con `require`/`check`, `checkBalanced`, `httpStatusFor` y `TransferRequest` validada acumulando
  errores. `json`: `MoneyAsString` y `Fee`. Guías `01`, `04`, `08` y `10` al día. 140 pruebas (102 + 38), 0 `SKIPPED`.
- **2026-11-22** · **B0′, tanda 4 (`control`, `strings`, `collections`, `functional`, `datetime`):** `control` con
  tramos de comisión (`commissionRate`, `..<` sobre `Long`) y búsqueda binaria sobre precios en centavos; `strings`
  con la forma de las cuentas `ACC-…` (grupos con nombre, `findAll`, lookbehind) y `parseFix`, y la trampa de `split`
  también con FIX; `collections` con `OrderBook` (`TreeMap` + `ArrayDeque`, sin emparejar) y cierres por fecha;
  `functional` con `Tick`, `OrderTicket` y `candleOf` (`fold`), y sus enunciados pasados de `Txn` a `Tick` (también el
  02 y el 09, que conservaban el sabor del caso viejo); `datetime` con el calendario del Mercado de Nueva York
  (`marketDateOf`, `sessionBounds`, `isMarketOpen`, feriados ficticios, `isOpenNow` con `Clock`, `monthClose`).
  Con esto el código de `01-language` ya no usa pedidos; faltan `04-data` (tanda 5) y los enunciados y la ruta 🎯
  (tanda 6). Guías `02`, `03`, `06`, `07` y `09` al día. 141 pruebas (103 + 38), 0 `SKIPPED`.
- **2026-11-22** · **B0, tanda 3 (`01-language` nuevas):** entradas de `generics`, `inline`, `interop`, `delegation`,
  `dsl` y `kotlin2` en la plantilla, con Banco y Mercado. Doce construcciones nuevas medidas con
  `scripts/version-probes.sh` (`underscore-type-arg` `[1.7]`, `value class` genérica y `@JvmSerializableLambda`
  `[1.8]`, smart cast con `||` `[2.0]`, y ocho `[≤ 1.4]`); la prueba de `||` se reescribió con De Morgan porque el
  script separa los campos con `|`. Medidos a mano: los `@Nullable` de JSpecify (ignorados en 1.7, aviso de 1.8 a 2.0,
  error desde 2.1) y los métodos con cuerpo en interfaces, que desde 2.2 compilan como `default` de Java (`javap`).
  ⚡ nuevos en las cinco lecciones que el plan no traía. Quedan 67 de 88 entradas.
- **2026-11-22** · **B0, tanda 4 (`02-coroutines`):** las 10 entradas (`fundamentals`, `cancellation`, `dispatchers`,
  `channels`, `flow`, `hotflows`, `sync`, `internals`, `testing`, `loom`) comparadas con Java 21 (`CompletableFuture`,
  `StructuredTaskScope` y `ScopedValue` en vista previa, hilos virtuales), con el feed y el `OrderBook` como actor del
  Mercado y las transferencias concurrentes del Banco. Medido contra kotlinx-coroutines 1.11.0 qué API pide opt-in
  (`debounce`/`sample` `FlowPreview`; `chunked`, `flatMapMerge`, `flatMapLatest`, `produce` experimentales; `actor` y
  `ticker` obsoletas; `GlobalScope` delicada), que un `suspend` dentro de `synchronized` no compila y que `withContext`
  dentro de `flow { }` lanza `IllegalStateException`. Turbine, atomicfu y la versión de coroutines de la sección
  quedan ⚠️ hasta B3. Quedan 57 de 88 entradas.
- **2026-11-22** · **B0, tanda 6 (`05-testing`, `06-compiler`, `07-design`):** 12 entradas: `kotest`, `mockk`,
  `assertions`, `testcontainers`, `bytecode`, `reflection`, `ksp`, `compilerplugins`, `idioms`, `gof`, `fp`,
  `architecture`, con Banco (ledger, `TransferService`, DDD y outbox) y Mercado (propiedades del `OrderBook`, motor
  hexagonal). Medido: power-assert y el compilador de Compose vienen en `kotlinc/lib` desde 2.0, power-assert dibuja
  el diagrama de un `require` en 2.4.21, y sin `kotlin-reflect` funcionan `simpleName` y las referencias a propiedades
  pero `members` lanza `KotlinReflectionNotSupportedError`. Las librerías de las tres secciones quedan ⚠️ hasta fijar
  sus versiones. Quedan 45 de 88 entradas.
- **2026-11-22** · **B0, tanda 5 (`03-reactive` y `04-data`):** `reactor`, `rxjava`, `bridges` y `backpressure` con
  el pipeline del feed del Mercado en los tres modelos; `jdbc` y `jpa` pasados a la plantilla con el ledger del Banco
  (aislamiento por motor, actualización perdida, `FOR UPDATE`, `@Version`, N+1) y su nota "Hoy → B0′"; `exposed`,
  `jooq` (velas y medias con funciones de ventana), `r2dbc` (con el ⚡ de la sección: la misma app con cinco
  accesos) y `sqldelight` (la capa local de `11-multiplatform`). Librerías sin versión fijada quedan ⚠️. Quedan 35
  de 88 entradas.
- **2026-11-22** · **B0′, tanda 5 (`04-data`):** `jdbc` pasa de productos al ledger del Banco: `LedgerRepository`
  (cuentas con saldo materializado y `CHECK`, transferencia como asiento de doble partida con UPDATE relativos en
  `inTransaction`, clave de idempotencia `UNIQUE`, `unbalancedEntries`, foreign keys a nivel de tabla porque MySQL
  ignora las de columna, upsert de tasas) y `LedgerRepositoryContract` con 13 pruebas por motor, dos nuevas: el
  aislamiento por defecto (READ COMMITTED, REPEATABLE READ, SERIALIZABLE) y la actualización perdida con dos
  conexiones (PostgreSQL y MySQL la dejan pasar; SQLite la rechaza). SQLite pasa a un archivo temporal en las pruebas.
  `jpa` pasa a `Account` con `@Version`, `JournalEntry` y `Posting`, con `LedgerQueries` y siembra en código (se decide
  que no hace falta `ledger-seed.json`). Probado también contra PostgreSQL. Cuatro enunciados de `jdbc`/`jpa` apuntan
  al código nuevo. Guías `04-data` reescritas. 153 pruebas (103 + 50), 0 `SKIPPED`.
- **2026-11-22** · **B0′, tanda 6 (ejercicios y ruta 🎯) — B0′ cerrado:** los enunciados que usaban pedidos, clientes,
  envíos, estados de EE. UU., zips, edades o ventas pasan al Banco y al Mercado en `oop`, `collections`, `strings`,
  `json`, `io`, `exceptions`, `datetime`, `control`, `basics`, `jdbc` y `jpa` (mismos números, firmas y dificultad;
  `strings` 08 y 09 pasan a mensaje FIX y dígitos de control de la cuenta; `control` 02 a tramos de volumen; `datetime`
  03 a fecha de liquidación T+2 y 14 a antigüedad de la cuenta). Ruta prioritaria del README rehecha (43 🎯, 15 ★, los
  mismos ejercicios con los títulos nuevos), presentación y estado del README al día, y `orders.json` y `sales.csv`
  borrados. 153 pruebas (103 + 50), 0 `SKIPPED`.
- **2026-11-22** · **B0, tanda 7 (`08-build`, `09-spring`, `10-ktor`):** 11 entradas: `gradle` (catálogo de
  versiones, `build-logic`, y la trampa de `--version` que muestra el Kotlin embebido), `quality`, `docs`,
  `packaging` (el conciliador como fat jar, jlink y binario nativo), `boot` (`@field:` en la validación, JSpecify),
  `springdata`, `webflux`, `springtesting`, `server` (precios y alertas por WebSocket), `client` y `ktortesting`, con la
  API de transferencias del Banco y el feed del Mercado. Librerías sin versión fijada quedan ⚠️. Quedan 24 de 88
  entradas.
- **2026-11-22** · **B0, tanda 8 (`11-multiplatform`, `12-android`):** 11 entradas: `kmp` (y la trampa de que el `Money`
  con `BigDecimal` no compila en `commonMain`), `composemp`, `shared`, `web`, `android`, `compose`, `architecture`,
  `androiddata` (con el ⚡ del plan: app offline-first), `di`, `background` y `androidtesting`, sobre la app del cliente
  (saldo, transferencias, portafolio y precios). Medido: Android SDK y Xcode 27.2 instalados (alcance con iOS, pregunta
  4 del plan) y las clases `expect`/`actual` todavía en Beta en 2.4.21. Quedan 13 de 88 entradas.
- **2026-11-22** · **B0, tanda 9 (tracks legacy, `25-interview`, `26-kotlin-next`, 🐉):** 13 entradas y los dos jefes
  finales (mini `kotlinx.coroutines`; producto full-stack con el puente de liquidación). Medido: `kotlinc` 2.4.21
  rechaza `-language-version 1.9` y `-api-version 1.9`, avisa la deprecación de 2.0 y 2.1 y marca 2.5 como
  experimental; una librería compilada con 2.4.21 se puede usar desde 2.3.21 pero no desde 2.2.21 ni antes (la
  metadata se lee una versión hacia adelante), y 2.4.21 usa librerías de 1.9.22; `BroadcastChannel` y
  `ConflatedBroadcastChannel` están deprecados con error en kotlinx-coroutines 1.11.0. Con esto están escritas las 88
  entradas; queda la tanda 10.
- **2026-11-22** · **B0, tanda 10 (parte mecánica):** matriz de trazabilidad (lección → caso → estado → ⚡ → ejercicios)
  al final del temario, y revisión de consistencia con scripts: las 83 lecciones tienen todas las partes de la
  plantilla, cada etiqueta `[x.y]` existe en la referencia medida y todos los enlaces y anclas resuelven. Cabecera del
  temario, README y plan al día. Falta la revisión juntos, que cierra B0.
- **22 de noviembre de 2026** · **B0 cerrado:** revisión del temario aprobada. Decisiones de la revisión: se mantienen los tres tracks
  legacy (1.4.32, 1.6.21, 1.9.22), la numeración de secciones con sus huecos, e `io`/`datetime`/`json` en
  `01-language`; las órdenes del libro se generan en código (`datagen`), sin `orders.ndjson`. No quedan preguntas
  abiertas en el plan.
- **2026-11-22** · **Generador de órdenes:** `datagen/OrderData.kt` con `orderStream(seed, count, ticker, midCents)`, una
  secuencia perezosa y determinista de comandos `Place` (con límite o a mercado) y `Cancel` (siempre de una orden con
  límite anterior), con precios que se cruzan alrededor del medio y cantidades que dejan ejecuciones parciales. Sin
  archivo: las pruebas lo llaman al vuelo. `OrderDataTest` (4 pruebas). 157 pruebas (107 + 50), 0 `SKIPPED`.
- **2026-11-22** · **Tutoriales numerados:** las carpetas pasan a `01-install`, `02-cli`, `03-repl`, `04-decompile` y
  `05-debug` (el orden de lectura); los paquetes de Kotlin de los ejemplos siguen sin número (`…tutorials.cli`). Rutas
  actualizadas en los tutoriales, el temario, las guías, el README y CLAUDE.md; el bucle que corre todos los
  `check.sh` pasa a `for t in tutorials/0*/check.sh`. Las 136 comprobaciones pasan con las carpetas nuevas.
- **2026-11-22** · **Propuesta de guías de estudio (sección 13 del plan):** que cada guía de `docs/lessons/` sume la
  teoría de la lección (concepto, contraste con Java 21, por qué del diseño, símbolo del código, fuente) y un bloque
  "Para profundizar" con documentación oficial, lecturas y videos verificados. Muestra: `01-basics.md`, con 14 enlaces
  (13 responden 200; Baeldung bloquea clientes automáticos) y una trampa nueva medida (la división `/` de Kotlin sobre
  `BigDecimal` redondea con `HALF_EVEN` a la escala del dividendo). Pendiente de revisión.
- **2026-11-22** · **Guías de estudio aprobadas:** formato de `01-basics.md` como base, con más teoría y comparación con
  Java donde el tema lo pide; fuentes en inglés y en español (prioridad inglés, *(es)* marcado); las 11 guías del
  código hecho en una primera tanda y, desde B2, código y guía juntos. Plantilla y reglas de `docs/lessons/`
  actualizadas, regla en CLAUDE.md y `scripts/check-guide-links.sh` (enlaces rotos frente a sitios que bloquean bots).
- **2026-11-22** · **Guías de estudio, entrega 1 (`control`, `strings`, `oop`):** teoría, fuentes oficiales, lecturas y
  videos (inglés y español) en cada una, con más profundidad en `oop` (herencia cerrada por defecto, propiedades, orden
  de inicialización, `data class` frente a `record`, `sealed` frente a `enum`, `object` y visibilidad). Medido para la
  guía: llamar a un miembro `open` desde el constructor no da aviso del compilador en 2.4.21 y termina en
  `NullPointerException`. 36 enlaces responden; 3 sitios bloquean clientes automáticos (revisados en las búsquedas).
- **2026-11-22** · **Puertos de las bases en el rango 20000:** PostgreSQL pasa de 15432 a 25432 y MySQL de 13306 a
  23306, para no chocar con los contenedores de otro proyecto que usan el rango 10000. Cambia en los `compose.yaml`, en
  los valores por defecto del código (`postgresConfig`, `mysqlConfig`, `postgresFactory`) y en la documentación.
  Contenedores recreados; 157 pruebas en verde con las dos bases arriba, 0 `SKIPPED`.
- **2026-11-22** · **Guías de estudio, entrega 2 (`io`, `collections`, `functional`, `json`):** `io` a fondo (NIO
  debajo de `kotlin.io.path`, UTF-8 frente a JEP 400, cargar todo frente a `useLines`, `use` y suprimidas, CSV, recursos y
  consola testeable, Kermit); `collections` con lo medido para la guía (qué clase de Java hay debajo de `listOf`,
  `mapOf`, `setOf`; un cast a `MutableList` permite `set` sobre `listOf`; covarianza de `List`) y la trampa de JEP 431;
  `functional` con la tabla `List`/`Sequence`/`Stream` y la de scope functions; `json` comparado con Jackson. 41 enlaces
  responden; Baeldung bloquea clientes automáticos.
- **2026-11-22** · **Guías de estudio, entrega 3 (`datetime`, `exceptions`, `jdbc`, `jpa`):** `jdbc` y `jpa` a fondo
  (atomicidad frente a aislamiento, el nivel por defecto de cada motor, la actualización perdida y sus tres arreglos;
  los plugins de JPA, por qué no `data class`, el contexto de persistencia, relaciones, N+1 y `@Version`), con
  Hibernate 7.4 (la versión fijada). Las 12 guías tienen teoría. Reglas nuevas: fuentes solo en inglés o español (o con
  subtítulos fiables en inglés), por eso sale la charla en ruso de `json`; y más apartados en los temas largos o
  difíciles. Tres enlaces que `curl` no pudo comprobar (403) se confirmaron con búsquedas; uno que no se pudo confirmar
  se quitó.
- **2026-11-22** · **Más profundidad en `io`, `collections` y `functional`** (12 apartados de teoría cada una). `io`: las
  capas de `java.io` y el buffer de 8192 bytes, errores de E/S (`NoSuchFileException`), escritura atómica con
  `ATOMIC_MOVE`, recorrido de directorios, memoria y E/S bloqueante. `collections`: tabla de costos, claves mutables
  (medido: un elemento mutado deja de encontrarse en un `HashSet`), lectura de mapas (medido: `withDefault` solo
  responde a `getValue`), orden estable (medido), concurrencia e interoperabilidad. `functional`: referencias ligadas y
  no ligadas (medido), lambdas con receptor, pureza, `sequence { }`, puente con `Stream` (medido: `asSequence` y
  `asStream` en la stdlib) y costos.
- **2026-11-22** · **Checklist reorganizado para la fase B:** sección "Fase B" con la tabla de B0 a B10 (qué entrega
  cada fase, cuántas lecciones, de qué depende, qué versiones hay que fijar antes de empezar y su estado), la definición
  de "lección lista" que vale para B2 en adelante, y el detalle de B2 lección por lección con sus ⚡. Las tablas de
  lecciones suman las columnas **Guía** y **Fase**. Antes: commit, tag `phase-b0` y push de lo avanzado.
- **2026-11-22** · **Plan: sección `13-spring-api`.** La API de transferencias del Banco como proyecto guiado en dos
  sabores opcionales, `mvc` y `reactive`, con el mismo contrato de pruebas (Security, OpenAPI, Actuator, propiedades,
  beans, reintentos, caché, Testcontainers). Caché: EhCache 3 por JCache en `mvc`, Caffeine asíncrona en `reactive`,
  Valkey en los dos. Fase nueva B6′; `04 · r2dbc` se adelanta de B8 a B6.
- **2026-11-22** · **Plan de migración cerrado y borrado.** Las decisiones pasan a `docs/Decisions.md` (con las de esta
  fase: generador de órdenes, tutoriales numerados, guías de estudio, idioma de las fuentes, puertos); el orden de la
  fase B, su tamaño y los riesgos, a la sección "Fase B" de este checklist; el origen de las secciones y `13-spring-api`,
  a `docs/Temario.md`. `docs/Temario-Plan.md` y su prompt pasan a `docs/archive/`. Tag `migration-closed`.
- **2026-11-22** · **B2, tanda 1 (`basics`, `control`, `strings`):** cada lección pasa a 40 ejercicios más su ⚡ (el
  41), conservando los que había y agregando los nuevos dentro de su nivel; 6 🎤 por lección y etiquetas de versión
  donde aplica (`[1.5]`, `[1.7]`, `[1.9]`, `[2.2]`). Ejercicios nuevos en los casos: dinero por moneda (centavos,
  cambio, prorrateo por mayor residuo, depósito a plazo), algoritmos sobre precios (lower bound, pila monótona, arbitraje),
  y textos del Banco y del Mercado (IBAN, montos por país, monto en letras, tokenizer con `matchAt`). Los ⚡: `BigNum`
  contra `BigInteger`, `ArrayOrderBook` contra `datagen.orderStream` y `FixCodec` con longitud y checksum. README:
  339 ejercicios. Sin código nuevo (no hizo falta).
- **2026-11-22** · **B2, tanda 2 (`oop`, `io`, `collections`):** 40 ejercicios más su ⚡ en cada una, con 6 🎤.
  Nuevos en los casos: `final` por defecto, `entries`, `data object`, `sealed` frente a `enum`, `@ConsistentCopyVisibility`,
  `@JvmRecord`, posición con costo promedio, cuentas selladas, entidad frente a valor y decoradores con `by` (`oop`);
  `use` y suprimidas, `readlnOrNull`, la secuencia de `useLines` que se escapa, BOM, fines de línea, procesos externos y
  lectura incremental del ledger (`io`); `removeFirst` y JDK 21, `buildList`, `min()` de 1.7, niveles de precio con
  `TreeMap`, `hashCode` malo, el matcher de `control` rehecho con `TreeMap`, unión-búsqueda y `BitSet` (`collections`).
  En `oop` se corrigieron dos restos del dominio viejo (casos del 02 y el resultado sellado del 08). README: 391 ejercicios.
- **2026-11-22** · **B2, tanda 3 (`functional`, `json`, `datetime`):** 40 ejercicios más su ⚡ en cada una, con 6 🎤.
  Nuevos: `List`/`Sequence`/`Stream` con traza, lambdas con receptor, `var` capturadas, VWAP, `runningFold` y caída
  máxima, P&L con lotes FIFO, lentes y trampolín (`functional`); descriptor del plugin, `@Required`, `Money` y
  `value class` en JSON, `data object` sellado, JSON Lines, claves estructuradas, sobre genérico, polimorfismo abierto,
  diff y JSONPath (`json`); qué tipo de fecha guardar, `kotlin.time.Duration`, fin de mes anclado, corte con `Clock`,
  convenciones de días, feriados por reglas, fecha valor entre plazas y reloj monotónico (`datetime`).
- **2026-11-22** · **B2, tanda 4 (`exceptions`, `jdbc`, `jpa`) — B2 cerrado:** 40 ejercicios más su ⚡ en cada una,
  con 6 🎤. Nuevos: `TODO()` es un `Error`, `require` frente a `check`, idempotencia, `Result` encadenado,
  excepciones al inicializar un `object`, backoff con *jitter*, saga con compensación, excepciones por capa y plazos
  cooperativos (`exceptions`); `PreparedStatement`, `SUM` de nada, la afinidad de SQLite, saldo acumulado con
  funciones de ventana, `EXPLAIN`, huecos de `AUTO_INCREMENT`, streaming por driver, bloqueos ordenados y
  consultivos, conciliación en SQL y un contrato propio (`jdbc`); `@Version`, UPDATE masivo y contexto, la
  nulabilidad que Kotlin no protege, `LazyInitializationException`, entity graphs, `Tuple`, paginación por clave,
  `OPTIMISTIC_FORCE_INCREMENT`, `@SoftDelete`, filtros, outbox y H2 frente a PostgreSQL (`jpa`). En `jpa`, el 08 pasa
  de autores y libros a titulares y cuentas. Las 12 lecciones: 40 ejercicios + ⚡ (12 🟢, 14 🟡, 10 🟠 y 4 🔴 en
  todas salvo `control`, con 9 🟠 y 5 🔴), 6 🎤 cada una; la ruta 🎯 no cambió. README: 492 ejercicios. Tag `phase-b2`.
- **2026-11-22** · **Rutas de estudio:** `docs/Rutas.md` con 10 rutas (corta, lenguaje completo, backend sin Spring
  Boot, Spring reactivo, Spring MVC, móvil, concurrencia, legacy, entrevista y completa), cada una con sus lecciones en
  orden, cuánto hacer de cada una (🎯, núcleo, ⚡ o todo) y las que faltan marcadas con su fase. La corta es la ruta 🎯
  del README, la misma desde la versión inicial del curso (43 ejercicios, 15 ★), ahora sobre los casos.
- **2026-11-22** · **B3, tanda 1 (build de `02-coroutines`, `fundamentals`, `cancellation`, `dispatchers`):** la
  sección nace con su build (en el composite) y el paquete `cases` con las copias mínimas de los casos. Tres lecciones
  con código, 37 pruebas (tiempo virtual con `runTest`; hilos de verdad en `dispatchers`), 40 ejercicios más el ⚡ y 6 🎤
  cada una, y su guía. Medido en kotlinx-coroutines 1.11.0: `launch(Job)` ya está deprecado (warning: "Passing a Job to
  coroutine builders breaks structured concurrency"); `newSingleThreadContext` pide `ExperimentalCoroutinesApi` **y**
  `DelicateCoroutinesApi`; el nombre de `limitedParallelism(n, "db")` sale en `toString()` y no en el hilo;
  `Default.limitedParallelism(n)` con n mayor que su paralelismo devuelve el mismo `Default`; en
  kotlinx-coroutines-test, `currentTime`, `runCurrent` y `advanceTimeBy` piden `ExperimentalCoroutinesApi`; las
  pruebas de Gradle corren con `-ea`, que activa el modo debug (` @coroutine#N` en el nombre del hilo). README: 615
  ejercicios y 194 pruebas. Tag `b3-batch1`.
- **2026-11-22** · **B3, tanda 2 (`channels`, `flow`, `hotflows`):** tres lecciones con código, 33 pruebas (Turbine en
  `flow` y `hotflows`), 40 ejercicios más el ⚡ y 6 🎤 cada una, y su guía. `cases/Feed.kt` agrega el feed sintético con
  semilla (`tickFeed`, caminata de ±0.5 % sobre los precios de referencia) y sus defectos (`withFlaws`: duplicados y
  ticks fuera de orden por ticker). El libro de órdenes de `channels` es un actor escrito a mano (`actor { }` sigue
  `@ObsoleteCoroutinesApi`). Medido en 1.11.0: `Channel.BUFFERED` = 64; `produce`, `onTimeout`, `flatMapMerge`,
  `flatMapConcat`, `flatMapLatest` y `chunked` piden `ExperimentalCoroutinesApi`; `debounce`, `sample` y `timeout`
  piden `FlowPreview`; `callbackFlow` y `channelFlow`, nada; `tryEmit` sin buffer y con un suscriptor devuelve `false`.
  Corregido antes de commitear: `alerts` tenía su estado fuera del `flow { }` (dos colecciones lo compartían). README:
  738 ejercicios y 227 pruebas. Tag `b3-batch2`.
- **2026-11-22** · **B3, tanda 3 (`sync`, `internals`, `testing`, `loom`) — `02-coroutines` completa:** cuatro
  lecciones con código, 39 pruebas, 40 ejercicios más el ⚡ y 6 🎤 cada una, y su guía; el build suma el plugin de
  atomicfu 0.33.0. Medido: `suspend` dentro de `synchronized` no compila ("The 'delay' suspension point is inside a
  critical section"); los atómicos de la stdlib exigen opt-in como **error** en 2.4.21 y en la JVM son las clases de
  `java.util.concurrent.atomic` con extensiones (`incrementAndFetch`); `resume` dos veces lanza "Already resumed"; una
  lambda `suspend` guarda sus locales vivas como campos (`I$0`) junto a `label`; en kotlinx-coroutines-test también
  `advanceUntilIdle`, `setMain`, `resetMain` y `UnconfinedTestDispatcher` piden opt-in; el pinning de `synchronized` en
  el JDK 21 (64 tareas de 50 ms: ~435 ms contra ~55 ms con `ReentrantLock` en 8 núcleos). Dos hallazgos que cambiaron
  la lección: el confinamiento con `limitedParallelism(1)` no protege a través de un punto de suspensión (la primera
  versión de `ConfinedBank` dejaba saldos negativos), y Turbine **sí** ve los valores intermedios de un `StateFlow`
  asignados desde la prueba (recolecta sin confinar); la trampa del temario se corrigió. README: 902 ejercicios y 266
  pruebas. Tag `b3-batch3`.
- **2026-11-22** · **B3, tanda 4 (build de `03-reactive`, `reactor`, `rxjava`, `bridges`, `backpressure`) — B3
  cerrado:** la sección nace con su build (en el composite: BOM de Reactor 2026.0.0, reactor-kotlin-extensions 1.3.3,
  RxJava 3.1.12, RxKotlin 3.0.1, kotlinx-coroutines-reactor y -rx3 1.11.0) y su paquete `cases` (copia del feed y
  referencias con colecciones para comparar los pipelines). Cuatro lecciones con código, 39 pruebas, 40 ejercicios más el
  ⚡ y 6 🎤 cada una, y su guía. Medido: Reactor 3.9 trae JSpecify y RxJava 3 sus propias anotaciones, y Kotlin rechaza
  en compilación `Mono.just(nullable)`, `Observable.just(nullable)` y un `map { null }`; el `null` se cuela por platform
  types de Java sin anotar (`System.getProperty`: `NullPointerException: value` en Reactor, "The mapper function
  returned a null value." en RxJava); ante un buffer acotado desbordado, Reactor entrega lo guardado y después
  `OverflowException`, RxJava corta en el acto con `MissingBackpressureException` (salvo `delayError`); `flow.asFlux()`
  produce exactamente lo pedido (5 de 1 000 con demanda 5); el contexto de Reactor y la cancelación cruzan los puentes
  en las dos direcciones. Las trampas de `null` del temario se corrigieron. B3 completo: 14 lecciones, 148 pruebas, 574
  ejercicios. README: 1066 ejercicios y 305 pruebas. Tags `b3-batch4` y `phase-b3`.
- **2026-11-24** · **B3 verificado y pusheado** (305 pruebas en verde con las dos bases arriba, 0 enlaces rotos) y
  **B4, tanda 1 (`generics`, `inline`):** dos lecciones con código, 27 pruebas, 40 ejercicios más el ⚡ y 6 🎤 cada
  una, y su guía. Reusan `MarketEvent` de `json`, `Order` de `oop` y `FxRateClient` de `exceptions`. Medido con
  `kotlinc` 2.4.21: la proyección estrella prohíbe `add`, `is List<String>` no compila, un alias anidado no ve los
  parámetros de tipo de su clase, `reified` fuera de `inline` no compila; `break`/`continue` en lambdas falla en 2.1.21
  y compila en 2.2.21; los contratos siguen pidiendo `@OptIn`; `===` y `vararg` sobre una `value class` no compilan; una
  `value class` genérica que envuelve `T` se borra a `Object`; un `sumOf` propio tapa al de la stdlib aunque lleve
  `@OverloadResolutionByLambdaReturnType`; dos sobrecargas con `List<…>` chocan solo si el retorno también coincide;
  Java ve `List<? extends MarketEvent>` pero `List<Trade>` sin comodín (`Trade` es `final`). Un tipo fantasma en una
  `value class` ya compila en 1.7 (el `[1.8]` es para envolver un `T`). Enunciados corregidos con esas mediciones antes
  de cerrarlos. README: 1148 ejercicios y 332 pruebas. Tag `b4-batch1`.
- **2026-11-25** · **B4, tanda 2 (`delegation`, `dsl`):** dos lecciones con código, 20 pruebas, 40 ejercicios más el ⚡
  y 6 🎤 cada una, y su guía. Reusan `Money` de `basics`, `AccountStatus` y `Position` de `oop` y `UnbalancedEntry` de
  `exceptions`. Medido con `kotlinc` 2.4.21: lo que entra por `postAll` en un decorador con `by` no pasa por el `post`
  sobrescrito; `by map` lee un `5.9` como `Long` `5` sin error (pasa por `Number`) y un `Int` como `Long` sin error;
  `observable` avisa aunque el valor no cambie; `lateinit` sobre un `Int` no compila; con dos interfaces que declaran el
  mismo método hay que sobrescribirlo; sin `@DslMarker`, un `entry` anidado compila y agrega un asiento de más, y con la
  marca no compila; la marca en un tipo función pide `@Target(TYPE)`; los parámetros de contexto y los campos de
  respaldo explícitos compilan sin opciones solo en 2.4 (de 2.1 a 2.3 pedían `-X…`), los context receivers sin nombre
  ya no compilan en 2.4 y `$$` es estable desde 2.2. Enunciados corregidos con esas mediciones (`by map` con números,
  `Validation` en vez de un `Either` que `exceptions` no tiene). README: 1230 ejercicios y 352 pruebas. Tag `b4-batch2`.
- **2026-11-25** · **B4, tanda 3 (`interop`, `kotlin2`) y cierre de B4:** dos lecciones con código, 24 pruebas (5 de
  ellas en Java, `InteropJavaTest`), 40 ejercicios más el ⚡ y 6 🎤 cada una, y su guía. `01-language` pasa a mezclar
  Java y Kotlin: `src/main/java` y `src/test/java`, JSpecify 1.0.1 fijado (`docs/Versions.md`, decisión 23), `javac`
  con `-Xlint:all -Werror` (medido: un tipo crudo rompe el build) y `javap` desde la prueba con `ToolProvider`. Medido
  con `kotlinc`: declarar `String` en el borde **sí** comprueba un platform type ("currencyName(...) must not be
  null"); el NPE lejano es el del tipo inferido (se corrigió la trampa del temario); `@Nullable` de JSpecify es aviso en
  2.0 y error en 2.1 y 2.4, y `-Xnullability-annotations=@org.jspecify.annotations:warn` lo baja a aviso; un miembro
  `internal` sale `member$módulo` pero una función `internal` de nivel superior no se altera; `-Xjvm-default` está
  deprecada desde 2.2; `listOf` acepta `set` desde Java; el constructor `private` con companion tiene un gemelo público
  sintético. `kotlin2` agregó cuatro pruebas a `scripts/version-probes.sh` (smart casts desde un `val` booleano, de una
  propiedad función y en una lambda `inline` `[2.0]`; `when` exhaustivo por flujo de datos `[2.3]`) y sus filas a la
  referencia medida. `k2-notes.md` apunta a la lección. B4 completo: 6 lecciones, 71 pruebas, 246 ejercicios. README:
  1312 ejercicios y 376 pruebas. Tags `b4-batch3` y `phase-b4`.
- **2026-12-12** · **B5, tanda 1 (build del track 20, `language14`, `coroutines14`):** decidido con el usuario el plan de
  B5, B6 y B6′ (ver "B5 en detalle"). El track `20-legacy-kotlin14` nace con su wrapper (Gradle 6.8.3, el último 6.x),
  `.sdkmanrc` con JDK 11 y sin `jvmToolchain` (llegó en 1.5.30); corre igual en nativo y en `k14` (Temurin 11.0.33).
  Medido: `kotlin-test-junit5` 1.4.32 existe (JUnit 5, con `junit-jupiter-engine` 5.6.3 declarado a mano);
  kotlinx-coroutines 1.4.3 es la última para 1.4; con 1.4.32, `Result` como retorno es error, `inline class` da aviso
  de experimental, `lowercase`/`Char.code` no existen, `buildList` pide `ExperimentalStdlibApi` y `@OptIn` mismo pide
  `-Xopt-in=kotlin.RequiresOptIn` (el build la agrega), `max()`/`minBy` están deprecados, el `jvmTarget` por defecto es
  1.6 (los `.class` dan versión 50) y una lambda imprime `Function1<…>`; en coroutines 1.4.3, `BroadcastChannel` y
  `ConflatedBroadcastChannel` piden `ExperimentalCoroutinesApi` (y su `asFlow()`, `FlowPreview`), mientras que
  `StateFlow` y `SharedFlow` ya son estables. `coroutines14` pasa la misma batería sobre el tablero de 2020 y su
  migración, con la diferencia de valores repetidos fijada en una prueba. 15 pruebas, 80 ejercicios + 2 ⚡, guías
  `20-legacy-kotlin14/01-language14` y `02-coroutines14`. README: 1394 ejercicios. Tag `b5-batch1`.
- **2026-12-12** · **B5, tanda 2 (`android14`, `migration14`, build del track 21, `language16`):** `android14` lee
  fragmentos de 2020 (en `src/main/resources/android14/legacy/`, como `.txt`) y reproduce en un Android de juguete
  en la JVM las fallas de los synthetics (vista nula después de `onDestroyView`, ids repetidos entre layouts) y de
  `AsyncTask` (resultado a una pantalla destruida); su ⚡ se verifica en B7. `migration14` agrega
  `scripts/migration-hops.sh` (errores y avisos con cada `kotlinc` de SDKMAN) y un catálogo medido de lo que rompe cada
  salto. Medido: los dos errores de 2.1 (`toUpperCase`/`toLowerCase`) avisaban desde 1.5; `capitalize()` sigue siendo
  solo aviso en 2.4; `lowercase` y `Char.code` ya existían en 1.4 como experimentales; `kotlinc` 1.7.21 sobre JDK 21
  avisa por el `addLast` de `ArrayDeque`; la versión portable (`Character.toUpperCase`) difiere en la "ß". El track
  `21-legacy-kotlin16` nace con Gradle 7.6.4, JDK 17 por `jvmToolchain` (que fija el `jvmTarget` en 17) y las versiones
  que gestiona Spring Boot 2.7.18 (Kotlin 1.6.21, coroutines 1.6.4, JUnit 5.8.2); corre en nativo y en `k16` (Temurin
  17.0.21). `language16` mide en 1.6.21 el aviso del `when` sin rama, `T & Any`/`measureTime`/`matchAt`/*context
  receivers* experimentales y los smart casts de K1. 23 pruebas, 120 ejercicios + 3 ⚡, tres guías. README: 1517
  ejercicios. Tag `b5-batch2`.
- **2026-12-12** · **B5, tanda 3 (track 22: `language19`, `k2migration`, `compat`):** las tres lecciones del último K1,
  con 18 pruebas nuevas (22 con la de humo) y 120 ejercicios + 3 ⚡. `language19` separa lo que es "de K2" (smart
  casts, lambdas `invokedynamic`) de lo que es "de 2.1 a 2.4" (guardas, `$$`, `Uuid`). `k2migration` reproduce los tres
  avisos de A7 en `Warnings.kt` y los mide con `scripts/migration-hops.sh`: **aparecen desde 2.3.21**, no en 2.0.21–2.2.21
  (A7 saltó de una vez y no podía verlo); el `!!` depende del módulo (en el mismo módulo, 1.9.22 ya avisa; entre
  módulos, K1 no puede hacer el smart cast). Anotado en `k2-notes.md` como medición posterior. `compat` lee `@Metadata`
  y `.kotlin_module` sin `kotlin-reflect` (metadata 1.9.0 en el track y en la stdlib) y muestra en la fachada
  `QuotesApi` el `quote$default` sintético y las sobrecargas de `@JvmOverloads`. Corre en nativo y en `k19`. README:
  1640 ejercicios. Tag `b5-batch3`.
- **2026-12-13** · **B6, tanda 1 (`04 · r2dbc`, build de `09-spring`, `boot`):** versiones de B6 y B6′ medidas en Maven
  Central y confirmadas con el usuario (Spring Boot 4.2.0, cuyo BOM coincide con la base en Kotlin, coroutines,
  Hibernate, Reactor y drivers; `@Retryable` está en el núcleo de Spring 7.1). `r2dbc`: el ledger con R2DBC y
  corrutinas en H2, PostgreSQL y MySQL con el mismo contrato (30 pruebas); el marcador de parámetros cambia por driver,
  la transacción vive en la conexión y `Flux.usingWhen` devuelve la conexión al cancelar un `Flow`; r2dbc-h2 1.1.0
  corre con H2 2.5.252. `09-spring` entra al composite con un subproyecto por lección y tareas agregadas en su raíz.
  `boot`: la API de transferencias con `ProblemDetail` (10 pruebas). Medido: en YAML `5000.00` llega como `5000.0` al
  `BigDecimal`; **sin `@field:`, de Kotlin 2.1.21 a 2.3.21 la anotación queda solo en el parámetro (Bean Validation no
  valida nada) y desde 2.4.21 va también al campo** (2.4.0 estabilizó las reglas nuevas); Jackson 3 sin
  `jackson-module-kotlin` construye la `data class` (el plugin de Boot compila con `-java-parameters`) pero ignora los
  valores por defecto. README: 1722 ejercicios y 416 pruebas en la base. Tag `b6-batch1`.
- **2026-12-13** · **B5, tanda 4 (`boot27`, `migration16`) — B5 cerrada:** `boot27` porta la API de `09 · boot` a Spring
  Boot 2.7.18 (subproyecto del track 21, con `io.spring.dependency-management` y `-Xjsr305=strict`): JPA con Hibernate
  5.6 y `javax`, PostgreSQL, el `Problem` RFC 7807 escrito a mano (Spring 5.3 no tiene `ProblemDetail`) y el mismo
  contrato HTTP que `09-spring/boot`, en verde en nativo y en `k16` (el compose de `k16` define `PG_URL` con
  `host.docker.internal` y `extra_hosts: host-gateway`). Medido: sin `@ConstructorBinding` el bean de propiedades no
  arranca ("No qualifying bean of type 'java.math.BigDecimal'"), aunque el `Binder` suelto sí enlaza la clase.
  `migration16`: el plan por pasos con las versiones de cada BOM (Boot 3.0.0 fija Kotlin 1.7.21 e Hibernate 6.1.5),
  `decide`/`migrateImports`/`inventory` (qué `javax` pasa a `jakarta` y cuál es del JDK). 15 pruebas, 80 ejercicios + 2
  ⚡. B5 completo: los tres tracks con sus 10 lecciones, 75 pruebas en total (28 + 25 + 22), 410 ejercicios. README:
  1804 ejercicios. Tags `b5-batch4` y `phase-b5`.
- **2026-12-13** · **B6, tanda 2 (`springdata`, `springtesting`):** `springdata` lleva el ledger a Spring Data JPA contra
  PostgreSQL en Testcontainers 2 (`@ServiceConnection`, imagen `postgres:17.2`): 11 pruebas. Medido: N+1 de 6 sentencias
  frente a 1 con `@EntityGraph`; `@Retryable` del núcleo de Spring 7 resolvió 20 transferencias concurrentes en 91
  intentos sin perder saldo; `save()` con id asignado hace SELECT + INSERT salvo con `@Version` (1 sentencia);
  `kotlin-spring` abre también los miembros y Kotlin prohíbe un setter privado en una propiedad abierta; `JdbcClient`
  da `List<T?>` por JSpecify. `springtesting` solo tiene pruebas (10): con `:boot` y `:springdata` en un mismo
  classpath las apps se pisan (dos `application.yml`, `DataSource` que la app web no tiene), así que usa dos JVM Test
  Suites; `@WebMvcTest` no corre `@ConfigurationPropertiesScan`; `RestTestClient` de Spring 7 con `expectBody<T>()`;
  la caché de contextos medida con `TestContextManager`. README: 1886 ejercicios y 437 pruebas en la base. Tag
  `b6-batch2`.
- **2026-12-13** · **B6, tanda 3 (`webflux`) — `09-spring` completa:** WebFlux con corrutinas sobre Netty (10 pruebas):
  handlers `suspend` y `Flow`, el feed del Mercado por SSE frente al mismo `Flow` como JSON (que Spring junta entero),
  `coRouter`, `WebClient` con `awaitBody` y el contexto de Reactor (escrito por un `WebFilter`) que llega a la corrutina
  como `ReactorContext`. Pruebas con `WebTestClient` contra el servidor real (`RANDOM_PORT`) y `runBlocking`; el feed
  solo, con `runTest`. Medido: en Boot 4.2 el *event loop* se llama `webflux-http-nio-N`. El ⚡ se achicó (feed
  compartido, cancelación y `WebClient` con tiempo límite); la API completa y la prueba de carga frente a MVC pasan a
  `13-spring-api`, como estaba previsto. README: 1927 ejercicios y 447 pruebas en la base. Tag `b6-batch3`.
- **2026-12-13** · **B6, tanda 4 (`10-ktor`) — B6 cerrada:** la sección entra al composite con Ktor 3.6.2 (BOM) en un solo
  módulo: `server` (el servidor de precios del Mercado: módulo, `StatusPages`, JWT con rol, WebSocket por suscriptor sobre
  un `SharedFlow` con `DROP_OLDEST`, alertas por cruce), `client` (CIO, `expectSuccess`, reintentos exponenciales solo
  para GET o POST con clave de idempotencia, tiempos límite) y `ktortesting` (el cliente real sobre `client.engine` contra
  el módulo real en `testApplication`, el modelo `@Serializable` de `cases` como contrato). 18 pruebas, todas sin red.
  Medido: una ruta WebSocket que solo hace `collect` no se entera del cierre del cliente (el colector seguía suscrito;
  ahora envía en una corrutina hija y consume `incoming`); Ktor envuelve el error de kotlinx-serialization en
  `JsonConvertException`. B6 completo: `r2dbc`, las 4 lecciones de `09-spring` y las 3 de `10-ktor`: 99 pruebas, 328
  ejercicios. README: 2050 ejercicios y 465 pruebas en la base. Tags `b6-batch4` y `phase-b6`.
- **2026-12-13** · **B6′ (`13-spring-api`) — cerrada:** primero las entradas del temario de los dos sabores. Un build con
  tres módulos: `contract` (11 pruebas HTTP abstractas con `WebTestClient` contra un puerto real), `mvc` y `reactive`,
  los dos en verde con el mismo contrato contra PostgreSQL y Valkey en Testcontainers (31 pruebas). `docker/valkey`
  nuevo (puerto 26379). Medido: Flyway con `validate` no deja arrancar con `CHAR(3)` frente a un `String` (se usa
  `VARCHAR(3)`); sin esperar su log, el contenedor de Valkey se daba por listo antes de aceptar comandos; en `reactive`,
  `@Version val version: Long` (primitivo) hace que `save` tome la versión 0 por "nueva" e intente un INSERT
  (`DuplicateKeyException`), con `Long?` no; `@Retryable` del núcleo de Spring 7.1 no reintenta una función `suspend`
  (una llamada); `CaffeineCache.nativeCache` es una vista síncrona; el handler reactivo trata la cabecera faltante en
  `handleMissingRequestValueException`; hace falta `testcontainers-r2dbc` para la conexión R2DBC. Decisiones 24 a 26.
  README: 2132 ejercicios y 496 pruebas en la base. Tag `phase-b6-prime`.
- **2026-12-13** · **Índice en todos los documentos:** `scripts/toc.py` agrega al inicio de cada `.md` (127, menos
  `CLAUDE.md` y `docs/archive/`) un índice con todos sus encabezados y un enlace «↑ Volver al índice» al final de
  cada sección; `--check` falla si un documento está desactualizado o si un enlace `#ancla` interno no existe. Los
  «Salto rápido» hechos a mano se quitaron, y los dos encabezados «Índice» que ya había pasaron a «Tutoriales»
  (`tutorials/README.md`) y «Guías por sección» (`docs/lessons/README.md`). Decisión 27.
- **2026-12-13** · **Validación de B0–B6′ y arranque de B8:** todo en verde antes de seguir (496 pruebas de la base, 28 +
  25 + 22 de los tracks legacy, ninguna SKIPPED; 41 ejercicios por lección; 136 comprobaciones de los tutoriales; índices
  y enlaces sin errores). El usuario pidió B8 y B9 antes que B7 y todas las tandas seguidas; versiones de B8 medidas y
  confirmadas (Kotlin 2.5.0 ya es estable: habilita `26-kotlin-next` en B10).
- **2026-12-13** · **B8, tanda 1 (`exposed`, `jooq`, `sqldelight`):** `04-data` suma tres lecciones con código,
  pruebas, 40 ejercicios + ⚡ y guía. `exposed`: el ledger con el DSL de Exposed 1.6.1 y la capa DAO, contrato en H2,
  PostgreSQL y MySQL (27 pruebas). `jooq`: código generado desde `schema.sql` con `DDLDatabase` y el ledger y la
  analítica del Mercado (VWAP, media móvil) comparados con el cálculo en memoria en los tres motores (25). `sqldelight`:
  la capa local en SQLite con migración verificada (10). Medido: los CHECK que guarda `DDLDatabase` llevan las comillas
  de su H2 interno y `ddl()` los rompe en MySQL (se traduce `schema.sql` con el parser); `verifyMigrations` atrapó un
  índice olvidado en `1.sqm`; `INSERT OR IGNORE` de SQLite también descarta una fila que viola un CHECK; un decimal con
  escala de más se redondea sin aviso en H2 (10.005 → 10.01); los `TableField` generados son nullables aunque la columna
  sea NOT NULL. Decisión 28. README: 2255 ejercicios y 558 pruebas en la base. Tag `b8-batch1`.
- **2026-12-13** · **B8, tanda 2 (`05-testing`):** la sección nace en el composite con su paquete `cases` (el
  `TransferService` del Banco con un cliente `suspend` de tasas, y el libro de órdenes del Mercado) y cuatro lecciones
  con código, pruebas, 40 ejercicios + ⚡ y guía: `kotest` (23), `mockk` (12), `assertions` (11) y `testcontainers`
  (17, con Docker). Medido: power-assert en 2.4.21 todavía pide `@OptIn`, por defecto solo transforma las pruebas y
  `includedSourceSets` está deprecado (`compilationFilter`); Kotest 6.2.7 aísla con una sola instancia por
  especificación y su *shrinker* de listas no llega al mínimo (13 → 6 órdenes, el mínimo es 2); el mensaje de
  `kotlin.test` depende del `Asserter` del classpath; MockK en JDK 21 pide `-XX:+EnableDynamicAgentLoading` y un mock
  relajado devuelve 0 para un `BigDecimal`; Testcontainers 2.0 movió sus clases de paquete; con el aislamiento por
  defecto ni PostgreSQL ni MySQL impiden la actualización perdida (`FOR UPDATE` sí). Decisión 29. README: 2419 ejercicios
  y 621 pruebas en la base. Tag `b8-batch2`.
- **2026-12-13** · **B8, tanda 3 (`06-compiler`) — B8 cerrada:** la sección entra al composite con un subproyecto por
  lección: `bytecode` (14 pruebas con `javap`), `reflection` (15, cinco en una *suite* sin `kotlin-reflect`), `ksp` (un
  procesador de builders con KotlinPoet probado en memoria y una app que lo usa, 11) y `compilerplugins` (los cuatro
  plugins oficiales medidos y un *checker* FIR propio, 13). Medido con kotlinc 2.4.21: el campo de un `lateinit` es
  público; `deposit(Money, Money)` con `value class` compila a `deposit-dL3Y59s(long, long)`; tres llamadas `inline`
  ocupan 86 instrucciones frente a 18; reflexión ~400 ns por fila frente a ~50 a mano, y la primera llamada en una JVM
  nueva tarda 220–300 ms; sin `kotlin-reflect`, `KClass.members` compila con un aviso y lanza al correr; power-assert no
  transforma `main` por defecto; KSP 2.3.15 depreca `validate()` sin `apiFeatures`. Decisión 30. README: 2583
  ejercicios y 674 pruebas en la base. Tags `b8-batch3` y `phase-b8`.
- **2026-12-13** · **B9, tanda 1 (`07-design`):** versiones de B9 medidas y confirmadas (y las de B7, para más adelante);
  GraalVM CE 21.0.2 instalada por SDKMAN sin cambiar la JDK por defecto. `07-design` entra al composite con su paquete
  `cases` y cuatro lecciones: `idioms` (11 pruebas; la clase dios del ⚡ como material, unas 290 líneas con 68 `!!` y 55
  `var`), `gof` (12; Java en `src/main/java` y Kotlin contra la misma batería parametrizada), `fp` (9; Arrow 2.3.0 con
  `Raise`, acumulación y optics generadas por KSP, que funcionan con Kotlin 2.4.21) y `architecture` (13; dominio sin
  dependencias comprobado por una prueba, contrato del puerto en memoria y H2, outbox idempotente). Medido: una
  excepción dentro de `either { }` no se vuelve `Left` (la frontera es `Either.catch`); una Strategy hecha con lambda
  pierde su nombre en `toString()` y un `enum` que delega con `by` lo conserva. Decisión 31. README: 2747 ejercicios y
  719 pruebas en la base. Tag `b9-batch1`.
- **2026-12-13** · **B9, tanda 2 (`08-build`):** la sección entra al composite (su `includeBuild("build-logic")` anidado
  funciona) con catálogo de versiones, plugins de convención probados con TestKit y un subproyecto por lección:
  `gradle` (10 pruebas), `quality` (9; cada puerta fallando a propósito), `docs` (8; Dokka con `failOnWarning` y
  `@sample` que corren) y `packaging` (8; fat jar, distribución y jlink corridos de verdad, más `verifyNative` aparte).
  Medido: fat jar 6,5 MB, imagen jlink 37 MB (arranca más lento que el JDK instalado: sin CDS), binario nativo 14,4 MiB
  en 24–28 s de `native-image` (~11 ms de arranque en caliente); Shadow 9.6.1 necesita `INCLUDE` para fusionar
  `META-INF/services`; GraalVM 21 pide inicializar `kotlin.DeprecationLevel` al construir; detekt 1.23.8 corre con su
  compilador 2.0.21 y solo `detektMain` ve el `!!`; ktlint revisa también los `.gradle.kts`; Dokka 2.3.1 no resuelve
  enlaces cortos en `Module.md` y deja pasar el HTML del KDoc; aplicar plugins versionados en un subproyecto carga el
  plugin de Kotlin varias veces (`apply false` en la raíz). Decisión 32. README: 2911 ejercicios y 754 pruebas en la
  base. Tag `b9-batch2`.
- **2026-12-13** · **B9, tanda 3 (`25-interview` y `docs/EffectiveKotlin.md`) — B9 cerrada:** `25-interview` entra al
  composite con su paquete `cases`: `livecoding` (9 pruebas; tres problemas resueltos como demostración y una rúbrica) y
  `prreview` (10; seis PRs con errores sembrados como diffs y el PR 01 resuelto, con una prueba que falla sobre el código
  original). `docs/EffectiveKotlin.md` revisa los consejos de *Effective Java* en Kotlin con enlaces a las lecciones.
  Medido: `runCatching` alrededor de un `delay` se traga la cancelación y el bucle sigue sin pausa (1000 llamadas
  frente a 2); el `!!` lanza una `NullPointerException` con mensaje `null` y `requireNotNull` dice qué faltó; una
  `data class` con `var` cambiada dentro de un `HashSet` deja de encontrarse. README: 2993 ejercicios y 773 pruebas en
  la base. `scripts/toc.py` deja fuera los `Module.md`/`Package.md` de Dokka (deben empezar con `# Module …`). Tags
  `b9-batch3` y `phase-b9`.
- **2026-12-13** · **B10, tanda 1 (`26-kotlin-next`):** con Kotlin 2.5.0 estable (2 de diciembre de 2026) y `kotlinc`
  2.5.0 instalado por SDKMAN (no es el predeterminado), la sección nace fuera del composite con el wrapper de la raíz y
  `kotlin("jvm") version "2.5.0"` solo para ella: `kotlin25` con lo estable (desestructuración por nombre, `TAU`,
  `KCallable.container`) y lo experimental (bloques y extensiones de `companion`, clases y objetos `value`, `onTrue`/
  `ifOrNull`, `CodePoint`), 11 pruebas, 40 ejercicios sin ⚡ (es un radar) y guía. `scripts/version-probes.sh` suma 10
  construcciones. Medido: los bloques de `companion` y las clases `value` completas ya estaban en 2.4.21 tras una opción;
  un miembro de un bloque `companion` sale `static` en la clase, sin `Money$Companion`; la propiedad de `CodePoint` es
  `size`. Mientras, los forks de B7 escriben `11-multiplatform` y `12-android`. La tabla de secciones del checklist se
  puso al día (`01-language`, `04-data` y las de B8 y B9 seguían como pendientes). Decisión 33. README: 3033
  ejercicios. Tag `b10-batch1`.
- **2026-12-13** · **B10, tanda 2 (🐉 1):** `27-dragons/` nace fuera del composite, con su README. El 🐉 1 trae enunciado
  (reglas, criterio, pistas), la API de la mini librería (`runMini`, `MiniJob`, `MiniScope`, `delay`, `yieldNow`,
  `MiniChannel`, `MiniFlow`) con `TODO("🐉 1")`, el feed con semilla y la referencia de velas, y 18 pruebas de
  verificación: 16 fallan a propósito hasta resolverlo (incluida la que pide `STATE-MACHINE.md` con la máquina de estados
  comentada) y 2 pasan (la referencia contra kotlinx y la regla de no usar kotlinx en `main`). Decisión 34. Tag
  `b10-batch2`.
- **2026-12-13** · **B7, tanda 1 (build de `12-android`, `android`, `compose`):** la sección nace fuera del composite con
  su wrapper (Gradle 9.9.1, que AGP 9.5.3 acepta), un módulo por lección y `:cases`. `android` (8 pruebas en
  Robolectric) y `compose` (11 de UI de Compose). El usuario aceptó compileSdk 37.1 (la Compose BOM 2026.12.00 lo exige)
  y cinco librerías de prueba sobre JUnit 4. Medido: AGP 9.5.3 trae su Kotlin (2.2.10) y el plugin de Compose 2.4.21
  lo sube; los módulos ya no aplican `kotlin-android`; Robolectric niega hasta `INTERNET`; el compilador de Compose
  2.4.21 trata `BigDecimal` como estable (instancias nuevas con datos iguales no recomponen); `TestLifecycleOwner` con
  el `StandardTestDispatcher` de `runTest` se traba. Decisión 35. README: 3115 ejercicios. Tag `b7-batch1`.
- **2026-12-13** · **B7, tanda 2 (`architecture`, `androiddata`, `di`):** `architecture` (7 pruebas: `StateFlow` con
  Turbine, eventos de una vez, navegación tipada con `TestNavHostController`), `androiddata` (8: Room con KSP, migración
  1→2 validada con `MigrationTestHelper` contra los esquemas exportados en `schemas/`, DataStore) y `di` (7: Hilt en
  Robolectric, Koin y el grafo a mano). Medido: Room rechaza el hilo principal en Robolectric; un `Flow` de Room vuelve
  a emitir por cambios de otra cuenta; dos DataStore sobre el mismo archivo lanzan "multiple DataStores"; una
  dependencia faltante en Koin 4.2.2 llega como `InstanceCreationException`; Hilt 2.61 corre con KSP. README: 3238
  ejercicios. Tag `b7-batch2`.
- **2026-12-13** · **B7, tanda 3 (`background`, `androidtesting`, ⚡ de `android14`):** `background` (8 pruebas con
  `work-testing`) y `androidtesting` (5 en la JVM y una instrumentada que compila con `assembleDebugAndroidTest`). El ⚡ de
  `android14` queda verificado: la pantalla nueva con ViewBinding (sin kapt ni KSP) compila en `12-android` y pasa en
  Robolectric; la vieja con *synthetics* es de lectura (el último `kotlin-android-extensions` publicado es el 2.2.10).
  Medido: tras un `retry` hay que volver a marcar las restricciones en el `TestDriver`; un período de 5 minutos queda en
  15 sin aviso; la imagen del AVD `Medium_Phone_2` estaba incompleta, así que la instrumentada no se corrió. `12-android`
  completa: 57 pruebas. README: 3320 ejercicios. Tag `b7-batch3`.
- **2026-12-13** · **B10, tanda 3 (🐉 2):** `27-dragons/02-fullstack` con cuatro módulos: `domain` (el modelo compartido
  en centavos y las interfaces `LedgerStore` y `Exchange`), `backend` (la firma de las rutas Ktor), `client` (la cola sin
  red y el cliente *offline-first*) y `verification` (8 pruebas: liquidación, idempotencia, carga con conservación,
  sincronización exactamente una vez, punta a punta con PostgreSQL en Testcontainers y el pipeline de CI en
  `ci/workflow.yml`), todas en rojo a propósito. Tag `b10-batch3`.
- **2026-12-13** · **B7, tanda 4 (`11-multiplatform`) — B7 y B10 cerradas:** la sección nace fuera del composite con su
  wrapper (Gradle 9.9.1) y un subproyecto por lección: `kmp` (pruebas comunes en jvm, simulador de iOS, js y wasmJs),
  `composemp` (UI en la JVM; compilan escritorio, Wasm e iOS), `shared` (Ktor + los `.sq` de `04 · sqldelight` + kotlinx-
  datetime, en JVM e iOS) y `web` (JS y Wasm): 61 ejecuciones. iOS funciona con Kotlin 2.4.21 y Xcode 27.2 (la primera
  corrida tardó ~56 minutos en bajar Kotlin/Native y el simulador). Medido: los `.sq` de `04-data` compilan en
  `commonMain` salvo `AS java.math.BigDecimal` (pasa a `AS Cents`); el driver web es solo asíncrono (`generateAsync`
  vuelve `suspend` toda la API); `1.0.toString()` da `"1"` en JS; la web de Compose pesa ~10 MiB (7,1 de Skiko) y la de
  `web`, 44 KiB en JS y 56 KiB en Wasm; las pruebas de Wasm en el navegador quedan detrás de `-PbrowserTests`. El
  `.gitignore` deja pasar las fotos de SQLDelight de `commonMain`. Con esto la fase B queda completa: 88 lecciones con
  código, los dos 🐉 como arneses. README: 3484 ejercicios. Tags `b7-batch4`, `phase-b7` y `phase-b10`.
- **2026-12-13** · Borrador [`docs/Propuesta-14-19.md`](docs/Propuesta-14-19.md): seis secciones para los números
  libres (`14-messaging`, `15-distributed`, `16-performance`, `17-native`, `18-ai`, `19-concurrency-lab`; 23
  lecciones y 2 🐉) con orden propuesto como fase B11, código por lección e ideas de ejercicios. Sin aprobar: no
  entra todavía al temario, la checklist ni las rutas.
- **2026-12-14** · [`docs/JavaToKotlin.md`](docs/JavaToKotlin.md): la chuleta Java → Kotlin sale de `docs/Temario.md`
  (que ahora la enlaza), agrupada en seis temas y con una columna que enlaza la guía de la lección de cada fila, más
  fuentes de kotlinlang.org. README, `CLAUDE.md` y `docs/EffectiveKotlin.md` apuntan al documento nuevo.
- **2026-12-14** · **Plan de cierre:** [`docs/Plan-Cierre.md`](docs/Plan-Cierre.md) con las decisiones del usuario
  (36 a 38): fase C1, la base sube a Kotlin 2.5 si sigue estable; fase C2, Claude escribe todas las soluciones en la
  rama `solutions` (`main` sigue sin ellas); lo móvil pendiente lo hace el usuario al estudiar móvil. Checklist al día:
  la sección [Cierre del curso](#cierre-del-curso), las filas del composite y de las guías (85), los riesgos de móvil,
  la introducción de «Lecciones» y el conteo de pruebas en rojo del 🐉 1.
- **2026-12-14** · **Plan de cierre, fases D y E:** lo móvil pendiente pasa a ser la fase D (D1: `12-android` sobre
  el dominio de `11 · shared`; D2: la prueba instrumentada en el AVD `Medium_Phone_2`), que hace el usuario al estudiar
  móvil (decisión 38), y las secciones 14 a 19 entran como fase E por definir (decisión 39): se llena al aprobar la
  propuesta, cuyo orden sugerido pasa de B11 a E. La sección del checklist ahora se llama
  [Cierre del curso](#cierre-del-curso).

[↑ Volver al índice](#índice)
