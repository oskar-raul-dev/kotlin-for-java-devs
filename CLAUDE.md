# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A Kotlin course for a senior Java developer, aimed at **backend web** (Spring, WebFlux, Ktor) and **mobile**
(Android, Kotlin Multiplatform). **Kotlin 2.4 is the base**; legacy tracks run the real 1.4 / 1.6 / 1.9 compilers.
Each lesson has runnable code, tests, and graded exercises **without solutions**. It follows the format of
`~/Developer/Learning/Java/java-champion-review` and `~/Developer/Learning/Groovy/groovy-for-java-devs`
(monorepo of independent projects).

The repo is **public on GitHub**: never mention specific companies, clients or hiring processes anywhere (code,
docs, tests, exercises, commit messages).

The migration (phase A and B0: monorepo, Kotlin 2.x, legacy track 19, the cases, the syllabus, the guides) is done and
its plan was deleted (tag `migration-closed`). Phase B (new content) is complete (2026-12-13); what remains is in `docs/Plan-Cierre.md`: phase C (base to Kotlin 2.5, then solutions on the `solutions` branch), D (pending mobile work, done by the user) and E (sections 14–19, to be defined).

## Documents and what each one owns

| Document | Source of truth for |
|---|---|
| `README.md` | Section index, lesson table, exercise counts, test count ("Estado actual"), "Ruta prioritaria" |
| `CHECKLIST.md` | Progress per section and lesson, phase B order, dependencies and risks, and the dated log ("Bitácora") |
| `docs/Decisions.md` | Design decisions with their date (they came from the deleted migration plan) |
| `docs/Versions.md` | Every pinned version (base, per section, legacy tracks, container images) and how to bump them |
| `docs/LegacyKotlin.md` | What changed from Kotlin 1.0 to 2.x, the three legacy tracks, how to run them |
| `docs/Casos.md` | The two case studies (Bank: ledger/transfers/reconciliation; Market: ticks/candles/order book/P&L) and which lesson uses which |
| `docs/Rutas.md` | Study paths by goal (short = the 🎯 route, language, backend without Spring, Spring reactive, Spring MVC, mobile, concurrency, legacy, interview, full): lessons, order and how much of each |
| `docs/EffectiveKotlin.md` | Effective Java items mapped to Kotlin idioms, traps and the course lessons that show them |
| `docs/Plan-Cierre.md` | The course-closing plan: phase C (base to Kotlin 2.5, then every solution on the `solutions` branch; `main` never gets solutions), D (pending mobile work) and E (sections 14–19, to be defined) |
| `docs/JavaToKotlin.md` | The cross-cutting Java 21 → Kotlin cheat sheet, by topic, each row linked to the lesson guide that explains it |
| `docs/Temario.md` | Per-lesson syllabus (Java → Kotlin mapping, traps); rewritten in phase B0 |
| `docs/Propuesta-14-19.md` | Draft (not approved) of sections 14–19: planning (phase E of `docs/Plan-Cierre.md`, still to be defined), code per lesson, exercise and project ideas. Once approved it moves into `Temario.md`/`CHECKLIST.md`/`Rutas.md` and this file goes to `docs/archive/` |
| `docs/archive/` | Closed material: syllabus v1, the B0 batch plan `Temario-Plan.md` (lesson template, measured version tags from `scripts/version-probes.sh`) and its prompt |
| `docs/lessons/` | One guide per lesson with code (`<section>/NN-<subpackage>.md`): reading order, file → symbols → test map, how to run, status. Index and rules in `docs/lessons/README.md`, template in `_template.md` |
| `22-legacy-kotlin19/docs/k2-notes.md` | What actually changed when the base moved from 1.9.22 (K1) to 2.4.21 (K2) |

**Sync rules** — update in the same change:

- New or removed tests/exercises → README counts ("Estado actual: N pruebas", per-lesson and total exercises).
- Finished step or lesson → `CHECKLIST.md` (status + log entry); a new design decision → `docs/Decisions.md`.
- Version change → every section's `build.gradle.kts` (no shared parent), `docs/Versions.md`, README "Versiones",
  and this file.
- New section with a build → root `settings.gradle.kts` `includeBuild` list (unless it is a legacy track or Android).
- A lesson that starts to exist, or a phase that closes → its **(Bn)** marks and the "Hoy" column in `docs/Rutas.md`.
- New lesson → new guide in `docs/lessons/<section>/` and its row in `docs/lessons/README.md`; a file added, renamed
  or removed in a lesson, or a cited symbol or test that changes → that lesson's guide (cite symbols, never line
  numbers). A guide is a study guide: theory (deeper where the model differs from Java), code map, and checked
  sources (official first; only English or Spanish, or reliable English subtitles; English first, Spanish marked
  *(es)*; long or hard topics get deeper theory); run `scripts/check-guide-links.sh` after editing.

- Every `.md` (except `CLAUDE.md`, `docs/archive/` and Dokka's `Module.md`/`Package.md`) starts with a table of contents of all its headings (`#`,
  `##`, `###`…) and ends each section with `[↑ Volver al índice](#índice)`. Never write them by hand: after editing
  or creating any Markdown file run `scripts/toc.py` (regenerates, idempotent; the TOC sits between `<!-- toc -->`
  and `<!-- /toc -->` right after the `# title`); `scripts/toc.py --check` fails on a stale document or a broken
  internal `#anchor`. Don't add a heading called «Índice» (that anchor belongs to the TOC) nor «Salto rápido» lines.

## Language rules

- **Code in English, comments and docs in Spanish.** Identifiers, packages, directories, modules and test names in
  English; comments, KDoc, `Exercises.md`, README, checklist and docs in Spanish. Commit messages in English.
- Root package `dev.raul.oskar.learning.kotlin`; one subpackage per lesson (`…kotlin.strings`, `…kotlin.jdbc.mysql`).

## Versions are pinned on purpose

| Where | Kotlin | Gradle | JDK | Notable libraries |
|---|---|---|---|---|
| Base: `01-language`, `04-data` | 2.4.21 | 9.9.1 (root wrapper) | 21 (toolchain, `.sdkmanrc`) | kotlinx-serialization 1.13.0, Kermit 2.2.0, JSpecify 1.0.1, Hibernate 7.4.15, H2 2.5.252, JUnit BOM 5.14.4; `04-data` also r2dbc-spi 1.0.0, r2dbc-pool 1.0.2, r2dbc-h2 1.1.0, r2dbc-postgresql 1.1.3, r2dbc-mysql (io.asyncer) 1.4.3, kotlinx-coroutines-reactor 1.11.0, Exposed 1.6.1 (`org.jetbrains.exposed.v1`), jOOQ 3.21.10 (plugin `org.jooq.jooq-codegen-gradle`, generated from `src/main/resources/jooq/schema.sql` with `DDLDatabase`), SQLDelight 2.4.1 (plugin `app.cash.sqldelight`, `sqlite-3-38-dialect`, `verifyMigrations`) |
| `tutorials/` (no build) | 2.4.21 CLI (`.sdkmanrc`: `kotlin=2.4.21`) | — | 21 | Folders are numbered in reading order (`01-install` … `05-debug`; Kotlin packages keep the bare name, `…tutorials.cli`). Each tutorial has a `check.sh` that re-runs every command in its README; keep them in sync |
| `02-coroutines` | 2.4.21 | 9.9.1 (root wrapper) | 21 | kotlinx-coroutines 1.11.0 (core, test), Turbine 1.2.1, atomicfu 0.33.0 (Gradle plugin) |
| `05-testing` | 2.4.21 | 9.9.1 (root wrapper) | 21 | Kotest 6.2.7 (runner-junit5, assertions-core, property), MockK 1.14.13, AssertK 0.28.1, power-assert plugin 2.4.21 (`compilationFilter = ALL`), kotlinx-coroutines 1.11.0 (core, test), Testcontainers 2.0.5 (`testcontainers-postgresql`, `-mysql`, `-junit-jupiter`; `postgres:17.2`, `mysql:8.4.3`); test libraries are `implementation` because lesson logic lives in `src/main`; `test`/`run` get `-XX:+EnableDynamicAgentLoading` (MockK agent on JDK 21) |
| `06-compiler` | 2.4.21 | 9.9.1 (root wrapper) | 21 | One subproject per lesson (`bytecode`, `reflection`, `ksp:processor` + `ksp:app`, `compilerplugins` + `compilerplugins:fir-plugin`), root registers aggregate `build`/`test`/`check`/`clean`; KSP 2.3.15 (KSP2, own versioning; processor tests pin the KSP artifacts to 2.3.15), KotlinPoet 2.4.0, kctfork 0.15.0 (0.16.0 needs Kotlin 2.5), kotlin-reflect and kotlin-compiler-embeddable 2.4.21, kotlinx-serialization 1.13.0; plugins allopen, noarg, serialization, power-assert 2.4.21; `reflection` has a second JVM test suite (`noReflectTest`) without kotlin-reflect |
| `07-design` | 2.4.21 | 9.9.1 (root wrapper) | 21 | Arrow 2.3.0 (core, optics + `arrow-optics-ksp-plugin` with KSP 2.3.15), kotlinx-coroutines 1.11.0, H2 2.5.252; `gof` has Java in `src/main/java` (`javac -Xlint:all -Werror`, as `interop`) |
| `08-build` | 2.4.21 | 9.9.1 (root wrapper) | 21 (+ GraalVM CE 21.0.2 via SDKMAN `21.0.2-graalce`, toolchain vendor `GRAAL_VM`, only for `:packaging:verifyNative`) | The only section with a version catalog (`gradle/libs.versions.toml`) and an included `build-logic` (convention plugins `learning.*`, TestKit tests); detekt 1.23.8, ktlint-gradle 15.0.1 (ktlint 1.8.0), Kover 0.9.11, Dokka 2.3.1, Shadow 9.6.1, Native Build Tools 1.1.21; quality tools apply only inside 08; `verifyNative` stays out of `test`/`check` |
| `25-interview` | 2.4.21 | 9.9.1 (root wrapper) | 21 | kotlinx-coroutines-core 1.11.0 (only `prreview`'s PR 01); sample PRs as `.diff` files in `src/main/resources/prreview/` |
| `03-reactive` | 2.4.21 | 9.9.1 (root wrapper) | 21 | Reactor BOM 2026.0.0, reactor-kotlin-extensions 1.3.3, kotlinx-coroutines-reactor/-rx3 1.11.0, RxJava 3.1.12, RxKotlin 3.0.1 |
| `09-spring` | 2.4.21 | 9.9.1 (root wrapper) | 21 | Spring Boot 4.2.0 BOM (`platform(SpringBootPlugin.BOM_COORDINATES)`: Spring 7.1, Jackson 3 + `jackson-module-kotlin`, JUnit 6.1.3), `kotlin-spring`; one subproject per lesson (`boot`, `springdata`, `webflux`, `springtesting`), root registers aggregate `build`/`test`/`check`/`clean`; Testcontainers 2.0.5 (`testcontainers-postgresql`, `postgres:17.2`) with `@ServiceConnection`, SpringMockK 5.0.1; `springtesting` has only tests, in two JVM test suites (`test` → `:boot`, `dataTest` → `:springdata`) because both apps on one classpath clash |
| `10-ktor` | 2.4.21 | 9.9.1 (root wrapper) | 21 | Ktor 3.6.2 BOM (server Netty, content negotiation, status pages, auth-jwt, websockets; client CIO, content negotiation, websockets; test-host, client-mock), kotlinx-serialization plugin, slf4j-simple 2.0.20; one module with packages `server`, `client`, `ktortesting` and `cases` (the shared `@Serializable` model) |
| `13-spring-api` | 2.4.21 | 9.9.1 (root wrapper) | 21 | Spring Boot 4.2.0 BOM; modules `contract` (abstract HTTP tests in `src/main`, WebTestClient bound to a real port), `mvc` (JPA + Flyway `validate`, Security resource server with HMAC JWT issued by `/auth/token`, springdoc 3.3.0, Actuator, Resilience4j 2.4.0 `spring-boot4` + `spring-boot-starter-aspectj`, EhCache 3.12 via JCache (`ehcache.xml`, off-heap) + Valkey via `RedisCacheManager`) and `reactive` (WebFlux, R2DBC, Flyway over JDBC, Caffeine async cache, `ReactiveStringRedisTemplate`, `resilience4j-kotlin`); tests use Testcontainers PostgreSQL + Valkey (`valkey/valkey:9.2.2-alpine`, wait for its log line) |
| `26-kotlin-next` | 2.5.0 | 9.9.1 (root wrapper, outside the composite) | 21 | kotlin-reflect 2.5.0; experimental flags `-Xcompanion-blocks-and-extensions`, `-Xfull-value-classes`, opt-in `ExperimentalStdlibApi`/`ExperimentalUnicodeApi`; `kotlinc` 2.5.0 installed with SDKMAN (not the default) for `scripts/version-probes.sh` |
| `11-multiplatform` | 2.4.21 | 9.9.1 (own wrapper) | 21 | One subproject per lesson (`kmp`, `composemp`, `shared`, `web`); targets jvm, android (`com.android.kotlin.multiplatform.library` 9.5.3), iosSimulatorArm64 (works with Xcode 27.2), js, wasmJs; Compose MP 1.13.0, JB lifecycle 2.11.0, kotlinx-datetime 0.8.0, Ktor 3.6.2, SQLDelight 2.4.1 (`generateAsync`, web-worker driver), Turbine 1.2.1; Yarn lockfiles committed in `kotlin-js-store/`; Wasm browser tests only with `-PbrowserTests` (6 of 7 red until `shared` exercises 29–30) |
| `12-android` | 2.4.21 (AGP's built-in Kotlin raised by the compose plugin) | 9.9.1 (own wrapper) | 21 | AGP 9.5.3, compileSdk 37.1 (required by Compose BOM 2026.12.00), targetSdk 36, minSdk 26; one module per lesson + `:cases`; Compose BOM 2026.12.00, lifecycle 2.11.1, navigation 2.10.2, Room 2.8.5 (KSP 2.3.15), DataStore 1.3.0, WorkManager 2.12.0, Hilt 2.61, Koin 4.2.2; tests: Robolectric 4.18.1 on JUnit 4.13.2, Turbine 1.2.1, AndroidX Test 1.7.0; versions declared once as `extra` in 12's root build |
| `22-legacy-kotlin19` | 1.9.22 | 9.2.1 (own wrapper) | 21 | JUnit BOM 5.10.3; lessons `language19`, `k2migration`, `compat` plus the `legacy19` smoke test (default `-Plesson`) |
| `20-legacy-kotlin14` | 1.4.32 | 6.8.3 (own wrapper) | 11 (no toolchain: `.sdkmanrc` or container `k14`) | kotlinx-coroutines 1.4.3 (+ `-test`), `kotlin-test-junit5` 1.4.32 + jupiter-engine 5.6.3; `-Xopt-in=kotlin.RequiresOptIn`; default `jvmTarget` 1.6 on purpose |
| `21-legacy-kotlin16` | 1.6.21 | 7.6.4 (own wrapper) | 17 (`jvmToolchain`, `.sdkmanrc`, container `k16`) | kotlinx-coroutines 1.6.4 (+ `-test`), `kotlin-test-junit5` 1.6.21 + jupiter-engine 5.8.2 (the versions Spring Boot 2.7.18 manages); subproject `boot27`: Spring Boot 2.7.18 with `io.spring.dependency-management` 1.0.15, `javax`, Hibernate 5.6, PostgreSQL (`PG_URL`; in `k16` it points to `host.docker.internal`), contract tests skip via `@EnabledIf` if the DB is down |

Never upgrade a version ad hoc; ask first. Legacy tracks are **never** bumped: their old versions are the subject
of study (`Legacy19SmokeTest` fails on purpose if track 19 stops running Kotlin 1.9.22 / K1).

## Commands

```bash
./gradlew test                                                # base sections (root composite)
./gradlew -p 01-language test                                 # one section
./gradlew -p 01-language test --tests '*.strings.*'           # one lesson (includes its practice/)
./gradlew -p 01-language test --tests '*.strings.practice.*'  # only the user's exercise solutions
./gradlew -p 01-language test --tests '*.StringsTest'         # a single test class
./gradlew -p 01-language run -Plesson=basics                  # run a lesson's Main.kt (default: basics)
./gradlew -p 01-language run -Plesson=io --console=plain      # io reads stdin; plain console avoids progress-bar noise
./gradlew -p 01-language run -Plesson=datagen                 # regenerate the case data files (fixed seed)
./gradlew -p 02-coroutines run -Plesson=cancellation          # default in 02-coroutines: fundamentals
./gradlew -p 05-testing run -Plesson=mockk                     # default in 05-testing: kotest
./gradlew -p 07-design run -Plesson=fp                         # default in 07-design: idioms
./gradlew -p 08-build :packaging:verifyNative                 # GraalVM native image of the reconciler (~30 s; not in check)
./gradlew -p 08-build/build-logic test                         # TestKit tests of the convention plugins
cd 12-android && ./gradlew test                               # Android lessons: JVM + Robolectric (own wrapper)
cd 11-multiplatform && ./gradlew test                          # KMP lessons: jvm, iOS simulator, js, wasmJs (own wrapper; first iOS run is slow)
cd 11-multiplatform && ./gradlew :composemp:run                # desktop app; :composemp:wasmJsBrowserDevelopmentRun for the web
cd 12-android && ./gradlew :android:installDebug               # install a lesson app; :androidtesting:connectedDebugAndroidTest needs an emulator
./gradlew -p 26-kotlin-next test                               # Kotlin 2.5.0 radar (outside the composite)
./gradlew -p 27-dragons/01-mini-coroutines test                # 🐉 1 harness: red until solved (16 of 18 fail by design)
./gradlew -p 27-dragons/02-fullstack test                      # 🐉 2 harness: red until solved (8 of 8; end-to-end needs Docker)
./gradlew -p 06-compiler :bytecode:run --console=plain         # 06 lessons are subprojects (:reflection, :ksp:app, :compilerplugins)
./gradlew -p 03-reactive run -Plesson=bridges                 # default in 03-reactive: reactor
./gradlew -p 04-data run -Plesson=jdbc.postgres               # default in 04-data: jdbc.sqlite
./gradlew -p 04-data run -Plesson=jpa --args=postgres         # JPA against Docker Postgres (drop-and-create)
./gradlew -p 04-data run -Plesson=r2dbc --args=mysql          # R2DBC: h2 (default), postgres or mysql (same for exposed, jooq)
./gradlew -p 04-data jooqCodegen                              # regenerate jOOQ code (also runs before compileKotlin)
./gradlew -p 04-data verifyMainLocalDbMigration               # SQLDelight: migrations vs databases/N.db (runs in check)
./gradlew -p 09-spring :boot:bootRun                          # a Spring lesson is a subproject (port 8080); :boot:test for its tests
./gradlew -p 10-ktor run -Plesson=client                       # default in 10-ktor: server (port 8081)
cd 22-legacy-kotlin19 && ./gradlew test                       # legacy track 19, natively (own wrapper)
./scripts/legacy.sh 19 [gradle args | shell]                  # same, inside its JDK container (default: test)
cd 20-legacy-kotlin14 && sdk env && ./gradlew test            # legacy track 14 (needs JDK 11: Gradle 6.8.3)
./scripts/legacy.sh 14 [gradle args | shell]                  # same, inside container k14 (Temurin 11)
./scripts/legacy.sh 16 [gradle args | shell]                  # legacy track 16 in container k16 (natively: cd 21-legacy-kotlin16 && sdk env)
scripts/migration-hops.sh <files.kt>                          # errors/warnings of stdlib-only files with every SDKMAN kotlinc (migration14)
for t in tutorials/0*/check.sh; do "$t" || break; done       # re-run every tutorial command, in order (after `sdk env`)
scripts/toc.py [--check] [files…]                              # TOC + «volver al índice» in every .md (--check: verify)
scripts/version-probes.sh [name…]                             # in which Kotlin version each construct is stable (all SDKMAN kotlinc)
```

`-Plesson=<subpackage>` sets `mainClass` to `dev.raul.oskar.learning.kotlin.<lesson>.MainKt` (see each section's
`build.gradle.kts`). `run` forwards stdin and uses the **section directory** as working dir. `jdbc` itself has no
`Main` (only `Demo.kt`), so use `jdbc.sqlite`/`jdbc.postgres`/`jdbc.mysql`. `--tests` and `-Plesson` only work
inside a section (`-p <section>`).

Databases (optional):

```bash
docker compose -f docker/postgres/compose.yaml up -d --wait   # PostgreSQL 17.2 on 127.0.0.1:25432
docker compose -f docker/mysql/compose.yaml up -d --wait      # MySQL 8.4.3 on 127.0.0.1:23306
docker compose -f docker/valkey/compose.yaml up -d --wait     # Valkey 9.2.2 on 127.0.0.1:26379 (only for 13-spring-api bootRun)
docker compose -f docker/<db>/compose.yaml down -v            # also wipes the volume
```

DB/user/password are all `learning`; override with `PG_URL`/`PG_USER`/`PG_PASSWORD` and
`MYSQL_URL`/`MYSQL_USER`/`MYSQL_PASSWORD`. If a container is down its tests are **SKIPPED**, not failed, so
`./gradlew test` always runs. SQLite (in-memory) and JPA (H2 in-memory) need no Docker. **Before committing, run
all tests with both databases up** (no SKIPPED).

## Architecture

- **Monorepo of independent projects.** Root `settings.gradle.kts` is a composite build that `includeBuild`s the
  base sections with a build (today `01-language`, `02-coroutines`, `03-reactive`, `04-data`, `05-testing`, `06-compiler`, `07-design`, `08-build`, `09-spring`, `10-ktor`, `13-spring-api` and `25-interview`); root `build.gradle.kts` registers aggregate
  `build`/`test`/`check`/`clean`. Each section has its own `settings.gradle.kts` and `build.gradle.kts`, no shared
  parent; versions are repeated on purpose. Empty sections hold a `.gitkeep`.
- **Outside the composite:** legacy tracks `20`–`22` (own wrapper, Kotlin version and `.sdkmanrc`; open them as
  separate IntelliJ projects), `12-android` and `11-multiplatform` (AGP needs its own wrapper) and `26-kotlin-next`
  (Kotlin 2.5.0 only there; root wrapper with `-p`; the base stays on 2.4.21), and `27-dragons/` (one Gradle project per
  final boss; their verification tests FAIL ON PURPOSE until the user solves them — never "fix" them, never add them to
  the composite).
- **Legacy containers:** `docker/legacy-kotlin/compose.yaml` has services `k14`/`k16`/`k19` (Temurin 11/17/21,
  pinned by multi-arch digest, native arm64), the repo mounted at `/work` and a `gradle-home` volume.
  `scripts/legacy.sh <14|16|19>` wraps `docker compose run --rm`. Only the JDK is containerized.
- **Build levels** (how complex each section's build is): 0 no build (`tutorials`) · 1 simple Gradle (`01`, `02`,
  `07`, `25`) · 2 Gradle + libraries/Docker (`03`–`06`) · 3 framework (`09`, `10`) · 4 multi-module/platforms
  (`11`, `12`) · 5 build tooling (`08`) · 6 legacy in a container (`20`–`22`).
- Lessons: `01-language` has `basics`, `control`, `strings`, `oop`, `collections`, `functional`, `exceptions`, `io`,
  `datetime`, `json`, `generics`, `inline`, `interop`, `delegation`, `dsl`, `kotlin2` (plus `datagen`, the data generator, which is not a lesson); `02-coroutines` has `fundamentals`,
  `cancellation`, `dispatchers`, `channels`, `flow`, `hotflows`, `sync`, `internals`, `testing`, `loom`; `03-reactive` has
  `reactor`, `rxjava`, `bridges`, `backpressure`; `04-data` has `jdbc.*`, `jpa`, `exposed`, `jooq`, `r2dbc` and `sqldelight`
  (`exposed`/`jooq` follow the `r2dbc` pattern: an abstract contract with H2, PostgreSQL and MySQL subclasses); `05-testing` has
  `kotest`, `mockk`, `assertions`, `testcontainers` (Kotest specs and kotlin.test classes run together on JUnit Platform;
  its own `cases` package; Testcontainers tests SKIPPED without Docker); `06-compiler` has `bytecode`, `reflection`, `ksp`,
  `compilerplugins` (subprojects; `javap` through `ToolProvider`; the FIR plugin is pinned to Kotlin 2.4.21 on purpose);
  `07-design` has `idioms`, `gof`, `fp`, `architecture` (own `cases`; `architecture` keeps hexagonal layers as packages and
  a test enforces the dependency rule); `08-build` has `gradle`, `quality`, `docs`, `packaging` (subprojects plus
  `build-logic`, nested `includeBuild` works inside the root composite); `25-interview` has `livecoding` and `prreview`
  (solved examples plus unsolved material for exercises);
  outside the composite: `12-android` has `android`, `compose`, `architecture`, `androiddata`, `di`, `background`,
  `androidtesting` (one module each + `:cases`); `11-multiplatform` has `kmp`, `composemp`, `shared`, `web`; `26-kotlin-next`
  has `kotlin25`; `27-dragons` has the two final-boss harnesses; `09-spring` has `boot`, `springdata`, `webflux`, `springtesting` (subprojects; `webflux` tests use a real Netty port and `runBlocking`; `10-ktor` has `server`, `client`, `ktortesting` (tests run without network: `testApplication` and `MockEngine`); `13-spring-api` has the `mvc` and `reactive` flavors, both extending `contract`'s `TransferApiContract`; DB tests use Testcontainers and are SKIPPED without Docker); track `20-legacy-kotlin14` has
  `language14`, `coroutines14`, `android14` (a toy Android on the JVM plus 2020 code as `.txt` resources),
  `migration14` (its own `cases`, written in 1.4 style; default `-Plesson` is `language14`); track `21-legacy-kotlin16`
  has `language16` and `migration16` (own `cases` with the Bank; default `-Plesson` is `language16`) plus the `boot27`
  subproject (`./gradlew :boot27:test`). Each lesson has a `Main.kt` (demo only), logic in separate
  `.kt` files so it is testable, an `Exercises.md`, and a mirrored `src/test/.../<lesson>/<Lesson>Test.kt` using
  `kotlin.test` on JUnit 5.
- Sections never depend on each other (decision 22): `02-coroutines` and `03-reactive` each have their own `cases/` package with minimal copies
  of the cases (`Money`, the five tickers with reference prices and latencies, `suspend` Bank clients) and generates
  its data in code (`cases/Feed.kt`: `tickFeed(seed)` random walk, `withFlaws` for duplicates and late ticks); `dispatchers` simulates the JDBC repository with `Thread.sleep`. Tests use `runTest` (virtual
  time) except where real threads are the point (`DispatchersTest` uses `runBlocking`).
- `01-language` mixes Java and Kotlin for `interop`: Java in `src/main/java` and `src/test/java` (a JUnit test in Java,
  `InteropJavaTest`), compiled by `javac` after `kotlinc`. `javac` runs with `-Xlint:all -Werror`; Kotlin does **not**
  get `allWarningsAsErrors` (the module has warnings on purpose). JSpecify is strict by default in 2.4 (no flag).
- `basics/Money.kt` is the one `Money` type of `01-language` (data class, scale validated in `init` and normalized by
  `Money.of`/`ofCents`, `HALF_EVEN`); `oop`, `exceptions` and `json` import it instead of redefining it.
- `jdbc/` root holds shared code: the Bank ledger (`LedgerRepository`, rows in `Ledger.kt`), the `Dialect` interface
  (DDL, upsert, default isolation, `refusesLostUpdate`, `sessionSetup`), `mapRows`/`inTransaction` extensions, and
  `runDemo`. `jdbc/{sqlite,postgres,mysql}` each supply only a `*Dialect` and `Main`. Tests subclass the abstract
  `LedgerRepositoryContract`, providing `dialect` and `openConnection()`; returning `null` triggers a JUnit `assumeTrue`
  skip, and `openConnection()` may be called twice (the lost-update test needs a second connection to the same DB, so
  SQLite uses a temp file, not `:memory:`). Engine differences belong in the dialect, not the repository. The three
  engines share one `jdbc/Exercises.md` with exercises tagged `[todos]`/`[SQLite]`/`[PG]`/`[MySQL]`.
- `jpa/` is Hibernate 7 without Spring: `EntityManagerFactory` built by hand from `META-INF/persistence.xml`
  (unit `learning`, H2 by default). `h2Factory(name)` gives each test its own in-memory DB; `postgresFactory()`
  targets Docker; `inTransaction`, `statementCount()` and `resetStatistics()` (for N+1 demos) are extensions in
  `jpa/Jpa.kt`. The model is the ledger (`Account` with `@Version`, `JournalEntry` cascading to `Posting`), seeded in
  code by `jpa/Seed.kt` (there is no `ledger-seed.json`).
- Sample data is on the classpath in `01-language/src/main/resources/data/`: the case files `ticks.json`,
  `bank-statement.csv`, `ledger-movements.csv`, `fx-rates.json` are **generated** by the `datagen` package
  (`run -Plesson=datagen`, fixed seed, `java.util.Random`); order-book orders are not a file: tests call
  `datagen.orderStream(seed, count)` (small cases are written inline in each test). Never edit the data files by hand: change the generator and
  regenerate (`DatagenTest` compares them byte for byte). (The old `sales.csv` and `orders.json` were deleted in
  B0′ batch 6.) The end-to-end example domain is the Bank and Market cases of `docs/Casos.md` (step B0′): code, exercise statements and the README
  priority route are all on them (batches 1–6; the provisional store-orders domain is gone). New examples and exercises must use the cases, all data fictional.

## Exercise conventions

- Solutions go in `<section>/src/main/kotlin/.../<lesson>/practice/ExNN<Name>.kt`, tests in the mirrored
  `<section>/src/test/kotlin/.../<lesson>/practice/ExNN<Name>Test.kt`. Follow the signature and minimum cases from the
  exercise statement.
- If two exercises in the same lesson define the same function name, wrap each in `object ExNN { … }`.
- "Explica en un comentario" answers go in the test, next to the case that demonstrates it.
- Unimplemented stubs use `TODO("ejercicio NN")`. Don't write solutions unless asked; this is the user's practice.
  Tests against a stub fail with `NotImplementedError` on purpose; that is how pending exercises show up.
- `practice/` packages don't exist until the user solves the first exercise in that lesson.
- Legend: 🟢 easy · 🟡 medium · 🟠 hard · 🔴 very hard · ⚡ Saiyajin (mini-project closing a lesson) · 🐉 final boss
  (crosses sections) · 🎤 interview question · 🎯 priority route (★ = do first) · `[2.0]` version where a feature
  became stable · `[exp N]`/`[dep N]`/`[rm N]` experimental/deprecated/removed in N. Today's exercises use only
  🟢🟡🟠🔴🎯; the rest arrive in phase B (target: 25–40 exercises per lesson plus its ⚡).

## Adding a lesson

In the right section, create `<topic>/Main.kt` with `fun main()`, put logic in other files, add `<Topic>Test.kt`,
write `Exercises.md` with the same header as the others (graded exercises with signature and cases), write its guide
from `docs/lessons/_template.md` (and the row in `docs/lessons/README.md`), add the row to the README lessons table
and update `CHECKLIST.md`.

## Known gotchas (already handled — don't "fix" them away)

- Keep `platform("org.junit:junit-bom:…")` and `testRuntimeOnly("org.junit.platform:junit-platform-launcher")`: with
  Kotlin 1.9.22 (the `22-legacy-kotlin19` track) tests fail without them ("Failed to load JUnit Platform").
- The Kotlin 1.9.22 Gradle plugin uses Gradle APIs removed in Gradle 10: track 19 stays on Gradle 9.x.
- Kotlin `split(String)` is literal, not regex (`"03/14/1985".split("\\/")` returns the whole string) — a common bug
  when porting Java code, demonstrated in `strings/`.
- `explicitNulls` needed `@file:OptIn(ExperimentalSerializationApi::class)` in kotlinx-serialization 1.6.2; it is
  stable in 1.13. `kotlin.io.path.deleteRecursively` still needs `@OptIn(ExperimentalPathApi::class)` in 2.4.
- `CollectionsTest` compares arrays with `==` on purpose (with `@Suppress`) to demonstrate the trap; K2 warns about it.
- Lambda `toString()` differs: K1 gives `Function1<…>`, K2 (invokedynamic) gives `…$$Lambda/0x…`. Track 19's smoke
  test relies on it.
- `./gradlew --version` reports Gradle's embedded Kotlin (for build scripts), not the project's Kotlin.
- Hibernate logs via java.util.logging unless `org.jboss.logging.provider=slf4j` is set before Hibernate loads
  (`jpa/Jpa.kt`); `simplelogger.properties` keeps SLF4J at WARN.
- JPA entities must not be `data class`; the `jpa` (no-arg) and `allopen` plugins are configured for
  `@Entity`/`@MappedSuperclass`/`@Embeddable`.
- MySQL `ON DUPLICATE KEY UPDATE` consumes `AUTO_INCREMENT` values even when it updates.
- jOOQ `DDLDatabase` stores CHECK constraints as H2 rendered them (`("balance" >= …)`): exporting them with `ddl()` breaks
  MySQL, so `jooq/Jooq.kt` translates `schema.sql` with jOOQ's parser (names quoted in lower case for H2). Generated
  `TableField`s are nullable even for NOT NULL columns (records are not).
- `06-compiler`: the FIR plugin uses internal compiler API (`@OptIn(ExperimentalCompilerApi::class)`, context parameters
  in checkers, `KtDiagnosticsContainer`): bumping Kotlin breaks it by design. `NoReflectTest` keeps the "reflection API
  not found in compilation classpath" warning on purpose. kctfork 0.15.0 pulls KSP 2.3.14, hence the pinned KSP artifacts.
- `08-build`: Shadow 9.6.1 needs `duplicatesStrategy = INCLUDE` for `META-INF/services/**` besides `mergeServiceFiles()`;
  GraalVM 21 needs `--initialize-at-build-time=kotlin.DeprecationLevel`, `-H:IncludeResources`, and the reachability
  metadata repository off (too new for CE 21.0.2); ktlint also lints `.gradle.kts` and rejects multi-space aligned
  comments (inside 08 only); `project` inside `doLast` breaks the configuration cache (on in 08's `gradle.properties`).
- `11-multiplatform`: the JS/Wasm plugin applies `base` to the root, so aggregate tasks hook in with `tasks.named`; adding
  npm dependencies needs `kotlinUpgradeYarnLock`/`kotlinWasmUpgradeYarnLock` (lockfiles in `kotlin-js-store/`); SQLDelight
  `.sq` files in `commonMain` can't use `java.*` types, and `generateAsync` makes the whole local API `suspend`; Compose
  tests need `waitUntil` because the ViewModel collects on the Swing thread.
- `12-android`: Robolectric runs on JUnit 4 — a test method written `= runBlocking { … }` is not `void` and JUnit 4
  rejects the whole class; `TestLifecycleOwner` deadlocks with `runTest`'s `StandardTestDispatcher` (use
  `UnconfinedTestDispatcher`); Room refuses main-thread access in Robolectric; the AVD `Medium_Phone_2` image was
  incomplete when measured, so instrumented tests were compiled (`assembleDebugAndroidTest`) but not run.
- SQLDelight: a schema change needs its `.sqm` **and** the old-version snapshot (`generateMainLocalDbSchema` before
  editing the `.sq`); SQLDelight 2.4.1 warns on Gradle 9.9 about `Configuration.setVisible` (plugin side). SQLite's
  `INSERT OR IGNORE` also drops rows that violate a CHECK (tested on purpose).
- `*.code-workspace` and `.idea/` are git-ignored on purpose (personal IDE settings).
- kotlinx-coroutines-test 1.11.0: `currentTime`, `runCurrent` and `advanceTimeBy` need
  `@OptIn(ExperimentalCoroutinesApi::class)` (the coroutine tests opt in at file level). Gradle runs tests with `-ea`,
  which turns on coroutine debug mode: thread names get a ` @coroutine#N` suffix (`dispatchers.threadName()` strips it).
- Reactor 3.9 (JSpecify) and RxJava 3 nullability annotations are seen by Kotlin: `Mono.just(nullable)` or `map { null }`
  do not compile; nulls still leak through Java platform types. Tests that cross into Reactor use `runBlocking` or
  `StepVerifier` (Reactor schedulers ignore the `runTest` virtual clock).
- `loom` tests use real threads and the JDK 21 runtime; the pinning test skips itself on JDK 24+ (JEP 491).
- `launch(SupervisorJob())` is deprecated (warning) in kotlinx-coroutines 1.11.0; `cancellation` keeps it under
  `@Suppress("DEPRECATION")` on purpose to show the trap.

## Git

- Don't commit or push unless the user asks. Commit messages in English, with **no `Co-Authored-By` trailer**.
- Each plan step ends in its own commit, usually with an annotated tag; push with `git push origin main --follow-tags`.
- Before every commit and push, scan for external references (company names, the old example domain) over the staged
  diff and `git log -p --all`; the result must be empty.
