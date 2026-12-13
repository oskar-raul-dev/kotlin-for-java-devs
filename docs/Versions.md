# Versiones: Kotlin de 1.4 a 2.5

<!-- toc -->
## Índice

- [Versiones: Kotlin de 1.4 a 2.5](#versiones-kotlin-de-14-a-25)
  - [Versiones fijadas en la base](#versiones-fijadas-en-la-base)
  - [Por sección](#por-sección)
  - [Por qué estas versiones](#por-qué-estas-versiones)
  - [Tracks legacy](#tracks-legacy)
  - [Cómo actualizar](#cómo-actualizar)
  - [Fuentes](#fuentes)
<!-- /toc -->

Versiones fijadas en el curso y de dónde salen. Revisada el **13 de noviembre de 2026** contra Maven Central y
services.gradle.org; lo marcado con ⚠️ está por verificar al desarrollar.

[↑ Volver al índice](#índice)

## Versiones fijadas en la base

| Pieza | Versión | Notas |
|---|---|---|
| Kotlin (plugins `jvm`, `serialization`, `jpa`, `allopen`) | **2.4.21** | Última estable. 2.5.0 está en RC; se espera para diciembre de 2026 |
| JDK (toolchain) | 21 | Zulu 21.0.8 en la máquina (`.sdkmanrc`) |
| Kotlin de línea de comandos | 2.4.21 | Para los tutoriales (`kotlinc`, `kotlin`, scripts); `.sdkmanrc` de la raíz. Gradle no lo usa |
| Herramientas de los tutoriales | — | CFR 0.152, `kotlin-metadata-jvm` 2.4.21, kotlinx-coroutines (core y debug) 1.11.0 con ByteBuddy 1.17.6; se bajan solas al correr cada `check.sh` |
| Gradle (wrapper) | **9.9.1** | Un solo wrapper en la raíz para todo el composite |
| kotlinx-serialization-json | 1.13.0 | `explicitNulls` y `prettyPrintIndent` ya son estables (en 1.6.2 pedían `@OptIn`) |
| Kermit (logging) | 2.2.0 | Compilado con Kotlin 2.3 |
| JSpecify | 1.0.1 | Anotaciones de nulabilidad del Java de `interop` (`src/main/java`); Kotlin 2.4 las trata como errores sin opciones |
| JUnit (BOM) | 5.14.4 | Última de la línea 5; `kotlin-test-junit5` 2.4.21 trae 5.10.1 y el BOM la sube |

[↑ Volver al índice](#índice)

## Por sección

| Sección | Librerías |
|---|---|
| `01-language` | kotlinx-serialization-json 1.13.0, Kermit 2.2.0, JSpecify 1.0.1 (`org.jspecify:jspecify`); `javac` con `-Xlint:all -Werror` |
| `02-coroutines` | kotlinx-coroutines-core 1.11.0; en pruebas, kotlinx-coroutines-test 1.11.0 y Turbine 1.2.1; atomicfu 0.33.0 (plugin de Gradle `org.jetbrains.kotlinx.atomicfu`, para `sync`) |
| `03-reactive` | El BOM de Reactor 2026.0.0 (reactor-core y reactor-test 3.9.0), reactor-kotlin-extensions 1.3.3, kotlinx-coroutines-reactor y -rx3 1.11.0, RxJava 3.1.12, RxKotlin 3.0.1 |
| `04-data` | sqlite-jdbc 3.54.1.0, PostgreSQL JDBC 42.7.14, mysql-connector-j 26.10.0, Hibernate ORM 7.4.15.Final, H2 2.5.252, slf4j-simple 2.0.20; para `r2dbc`: r2dbc-spi 1.0.0.RELEASE, r2dbc-pool 1.0.2.RELEASE, r2dbc-h2 1.1.0.RELEASE (hecho para H2 2.4.240; corre con 2.5.252, medido), r2dbc-postgresql 1.1.3.RELEASE, r2dbc-mysql 1.4.3 (`io.asyncer`), kotlinx-coroutines-reactor 1.11.0; para `exposed`: Exposed 1.6.1 (`exposed-core`, `-jdbc`, `-dao`, `-java-time`; compilado con Kotlin 2.3.20); para `jooq`: jOOQ 3.21.10 (`jooq`, `jooq-kotlin`, plugin `org.jooq.jooq-codegen-gradle` y, solo para generar, `jooq-meta-extensions`); para `sqldelight`: SQLDelight 2.4.1 (plugin `app.cash.sqldelight`, `sqlite-driver`, `coroutines-extensions`, dialecto `sqlite-3-38-dialect`) |
| `05-testing` | Kotest 6.2.7 (`kotest-runner-junit5`, `kotest-assertions-core`, `kotest-property`; compilado con Kotlin 2.2.21), MockK 1.14.13, AssertK 0.28.1, power-assert (plugin `kotlin("plugin.power-assert")` 2.4.21), kotlinx-coroutines-core y -test 1.11.0, Testcontainers 2.0.5 (`testcontainers-postgresql`, `-mysql`, `-junit-jupiter`; imágenes `postgres:17.2` y `mysql:8.4.3`), PostgreSQL JDBC 42.7.14, mysql-connector-j 26.10.0, slf4j-simple 2.0.20; JUnit (BOM) 5.14.4 |
| `06-compiler` | KSP 2.3.15 (plugin `com.google.devtools.ksp` y `symbol-processing-api`; en las pruebas del procesador también `symbol-processing-aa-embeddable`, `-common-deps` y `symbol-processing` en 2.3.15, porque kctfork trae 2.3.14), KotlinPoet 2.4.0 (+ `kotlinpoet-ksp`), kotlin-compile-testing (`dev.zacsweers.kctfork:core` y `:ksp`) 0.15.0 (la 0.16.0 pide Kotlin 2.5.0), kotlin-reflect 2.4.21, kotlin-compiler-embeddable 2.4.21 (`compileOnly` en el plugin FIR), kotlinx-serialization-json 1.13.0; plugins de Kotlin 2.4.21: `allopen`, `noarg`, `serialization`, `power-assert`; JUnit (BOM) 5.14.4 |
| `07-design` | Arrow 2.3.0 (`arrow-core`, `arrow-optics`, y `arrow-optics-ksp-plugin` con el plugin `com.google.devtools.ksp` 2.3.15), kotlinx-coroutines-core y -test 1.11.0, H2 2.5.252 (adaptador JDBC de `architecture`), JUnit (BOM) 5.14.4 con `junit-jupiter-params`; `javac` con `-Xlint:all -Werror` para el Java de `gof` |
| `08-build` | Catálogo `gradle/libs.versions.toml` (la única sección con uno) y `build-logic` incluido; detekt 1.23.8 (su configuración resuelve kotlin-compiler 2.0.21), plugin `org.jlleitschuh.gradle.ktlint` 15.0.1 con ktlint 1.8.0, Kover 0.9.11, Dokka 2.3.1 (modo v2), Shadow 9.6.1 (`com.gradleup.shadow`), GraalVM Native Build Tools 1.1.21 (`org.graalvm.buildtools.native`) con GraalVM CE 21.0.2 (`21.0.2-graalce` por SDKMAN, toolchain con vendor `GRAAL_VM`; no es la JDK por defecto), kotlinx-serialization-json 1.13.0, H2 2.5.252 y PostgreSQL JDBC 42.7.14 (solo para la trampa de `META-INF/services`); JUnit (BOM) 5.14.4 |
| `25-interview` | kotlinx-coroutines-core 1.11.0 (solo el PR 01 de `prreview`); JUnit (BOM) 5.14.4 |
| `26-kotlin-next` | Kotlin 2.5.0 (plugin `kotlin("jvm")` y `kotlin-reflect`; solo esta sección, fuera del composite), opciones experimentales `-Xcompanion-blocks-and-extensions` y `-Xfull-value-classes`, opt-in de `ExperimentalStdlibApi` y `ExperimentalUnicodeApi`; JUnit (BOM) 5.14.4. `kotlinc` 2.5.0 instalado con SDKMAN para `scripts/version-probes.sh` (no es el predeterminado) |
| `11-multiplatform` | Fuera del composite, wrapper propio Gradle 9.9.1; Kotlin 2.4.21 (multiplatform, serialization, compose), `com.android.kotlin.multiplatform.library` 9.5.3, Compose Multiplatform 1.13.0 (material3 1.13.0), lifecycle-viewmodel-compose (JetBrains) 2.11.0, kotlinx-coroutines 1.11.0 (+ `-swing`, `-test`), kotlinx-datetime 0.8.0, kotlinx-serialization 1.13.0, Ktor 3.6.2 (cio, okhttp, darwin, js, mock), SQLDelight 2.4.1 (drivers sqlite, android, native y web-worker; `coroutines-extensions`), Turbine 1.2.1; npm `@cashapp/sqldelight-sqljs-worker` 2.4.1 y `sql.js` 1.13.0 (lockfiles en `kotlin-js-store/`). Targets: jvm, android, iosSimulatorArm64 (Xcode 27.2), js, wasmJs |
| `12-android` | Fuera del composite, wrapper propio Gradle 9.9.1; AGP 9.5.3 (Kotlin integrado; plugins compose y serialization 2.4.21, KSP 2.3.15, Hilt 2.61, `androidx.room` 2.8.5); compileSdk 37.1 (lo pide la Compose BOM 2026.12.00), targetSdk 36, minSdk 26; Compose BOM 2026.12.00, activity-compose 1.13.0, lifecycle 2.11.1, navigation 2.10.2, Room 2.8.5, DataStore 1.3.0, WorkManager 2.12.0, Hilt 2.61, Koin (BOM) 4.2.2, kotlinx-coroutines 1.11.0, kotlinx-serialization-json 1.13.0; en pruebas, Robolectric 4.18.1, Turbine 1.2.1, JUnit 4.13.2, `kotlin-test-junit` 2.4.21, AndroidX Test (`core-ktx` 1.7.0, `runner` 1.7.0, `ext:junit-ktx` 1.3.0), `room-testing`, `work-testing`, `hilt-android-testing`, `koin-test`. Las versiones van una vez como `extra` en el build raíz de la sección |
| `10-ktor` | Ktor 3.6.2 (BOM `io.ktor:ktor-bom`; compilado con Kotlin 2.3.21 y kotlinx-coroutines 1.11.0, compatible con la base): servidor Netty, `ContentNegotiation` con kotlinx-serialization, `StatusPages`, `auth-jwt` (java-jwt transitivo), WebSockets; cliente CIO; en pruebas, `ktor-server-test-host` y `ktor-client-mock`; slf4j-simple 2.0.20 |
| `13-spring-api` | El BOM de Spring Boot 4.2.0 (como `09-spring`), más springdoc-openapi 3.3.0 (`webmvc-ui`/`webflux-ui`), Resilience4j 2.4.0 (`resilience4j-spring-boot4`, `resilience4j-kotlin`), y del BOM: EhCache 3.12.0 (variante `jakarta`) con `javax.cache:cache-api` 1.1.1, Caffeine 3.3.1, Lettuce 7.8.0, r2dbc-postgresql 1.1.3, Flyway con `flyway-database-postgresql`; en pruebas, Testcontainers 2.0.5 (`postgresql`, `r2dbc`, `junit-jupiter`) |
| `09-spring` | Spring Boot 4.2.0 (plugin y BOM): Spring Framework 7.1.0, Spring Security 7.2.0, Spring Data 2026.1.0, Jackson 3.1.8 (`tools.jackson`, con `jackson-module-kotlin`), JUnit 6.1.3, Testcontainers 2.0.5 (módulos `testcontainers-postgresql` y `testcontainers-junit-jupiter`, imagen `postgres:17.2`), Flyway 12.11.0; SpringMockK 5.0.1 (fuera del BOM); coincide con la base en Kotlin 2.4.21, kotlinx-coroutines 1.11.0, Hibernate 7.4.15, Reactor 2026.0.0, H2 y drivers JDBC |

Bases de datos en Docker: PostgreSQL 17.2 y MySQL 8.4.3 (sin cambios en A7); Valkey 9.2.2 (`valkey/valkey:9.2.2-alpine`,
B6′) para la caché distribuida de `13-spring-api`.

[↑ Volver al índice](#índice)

## Por qué estas versiones

- **Móvil (B7).** Fijadas el 13 de diciembre de 2026 en lo último estable, confirmadas con el usuario (lista de la fila
  de B7 en `CHECKLIST.md`). Dos cambios aceptados después: compileSdk 37.1 en vez de 36 (la Compose BOM 2026.12.00 lo
  exige) y las librerías de prueba de JUnit 4 y AndroidX Test (Robolectric y las instrumentadas corren sobre JUnit 4).

- **Kotlin 2.5.0 en `26-kotlin-next` (B10).** Salió estable el 2 de diciembre de 2026; se usa solo en esa sección, que
  vive fuera del composite. Subir la base sigue siendo una decisión aparte (todos los `build.gradle.kts`, este archivo,
  el README y `CLAUDE.md` a la vez).

- **Diseño, build y entrevistas (B9).** Fijadas el 13 de diciembre de 2026 en lo último estable compatible con Kotlin
  2.4.21, confirmadas con el usuario: Arrow 2.3.0 (la 2.4 está en alpha), detekt 1.23.8, ktlint-gradle 15.0.1 (motor
  1.8.0), Kover 0.9.11, Dokka 2.3.1, Shadow 9.6.1, GraalVM Native Build Tools 1.1.21 y GraalVM CE 21.0.2 por SDKMAN para
  `native-image` (no es la JDK por defecto). Medido: las optics de Arrow 2.3.0 se generan con KSP 2.3.15 sobre Kotlin 2.4.21.

- **Datos, pruebas y compilador (B8).** Fijadas el 13 de diciembre de 2026 en lo último estable de Maven Central
  compatible con Kotlin 2.4.21, confirmadas con el usuario: Exposed 1.6.1, jOOQ 3.21.10, SQLDelight 2.4.1, Kotest 6.2.7,
  MockK 1.14.13, AssertK 0.28.1, KSP 2.3.15, KotlinPoet 2.4.0, kotlin-compile-testing 0.15.0 (la última hecha para
  2.4.21); Testcontainers sigue en la 2.0.5 de B6. `05-testing` sigue en JUnit 5.14.4 (la base):
  Kotest 6 corre sobre JUnit Platform y no pide JUnit 6. SQLDelight
  2.4.1 avisa con Gradle 9.9.1 que usa `Configuration.setVisible` (se quita en Gradle 11): es del plugin, no del build.

- **Backend web (B6 y B6′).** Fijadas el 12 de diciembre de 2026 en lo último estable de Maven Central, confirmadas
  con el usuario: Spring Boot 4.2.0, r2dbc-postgresql 1.1.3, r2dbc-mysql 1.4.3, r2dbc-h2 1.1.0, r2dbc-pool 1.0.2,
  SpringMockK 5.0.1, Ktor 3.6.2, springdoc-openapi 3.3.0, Resilience4j 2.4.0 (`resilience4j-spring-boot4`) y la imagen
  `valkey/valkey:9.2.2-alpine`. Dentro de `09-spring` y `13-spring-api` manda el BOM de Boot, que trae JUnit 6.1.3 (la
  base sigue en 5.14.4). `@Retryable` viene del núcleo de Spring Framework 7 (`org.springframework.resilience`): no hace
  falta Spring Retry.

- **JSpecify (B4).** Fijada el 25 de noviembre de 2026 en la última estable de Maven Central (1.0.1). Solo la usa el
  Java de `01-language`; en `03-reactive` llega la misma 1.0.1 como dependencia transitiva de reactor-core 3.9.0 (medido con `dependencyInsight`).
- **Corrutinas y reactivo (B3).** Fijadas el 22 de noviembre de 2026 en lo último estable de Maven Central. Reactor va
  en la línea 2026.0 aunque Spring Boot (B6) traiga otra: cada sección fija la suya, sin parent común.

- **JUnit 5 y no 6.** JUnit 6.1.3 ya existe, pero `kotlin-test-junit5` está hecho para la línea 5. Dentro de `09-spring` y
  `13-spring-api` manda el BOM de Boot (JUnit 6.1.3); el resto sigue en la línea 5.
- **Hibernate 7 y no 6.6.** El salto 6.6.3 → 7.4.15 (JPA 3.2) no rompió nada en `jpa`: mismas pruebas y demos. Solo cambió
  el texto de `LazyInitializationException` (`Cannot lazily initialize collection of role '…' with key '1' (no session)`).
- **mysql-connector-j 26.x.** El conector cambió de numeración después de 9.7.0 (9.7.0 → 26.7.0 → 26.10.0). Funciona
  contra MySQL 8.4.3 sin cambios.

[↑ Volver al índice](#índice)

## Tracks legacy

| Track | Kotlin | Gradle | JDK | Estado |
|---|---|---|---|---|
| `20-legacy-kotlin14` | 1.4.32 | **6.8.3** (wrapper propio; el último 6.x, no arranca en JDK 16+) | 11 | ✅ Build (B5): kotlinx-coroutines 1.4.3 (`-core`, `-test`; la última para 1.4), `kotlin-test-junit5` 1.4.32 con `junit-jupiter-engine` 5.6.3 |
| `21-legacy-kotlin16` | 1.6.21 | **7.6.4** (wrapper propio; el último 7.x) | 17 (`jvmToolchain`) | ✅ Build (B5): kotlinx-coroutines 1.6.4 (la última para 1.6), `kotlin-test-junit5` 1.6.21 con `junit-jupiter-engine` 5.8.2: las versiones que fija Spring Boot 2.7.18; el subproyecto `boot27` usa Spring Boot 2.7.18 (plugin `io.spring.dependency-management` 1.0.15.RELEASE): Spring 5.3.31, Hibernate 5.6.15, Jackson 2.13.5, PostgreSQL JDBC 42.3.8 |
| `22-legacy-kotlin19` | 1.9.22 | **9.2.1** (wrapper propio; no llega a 10) | 21 | Build y prueba de humo listos (A6); notas en [`22-legacy-kotlin19/docs/k2-notes.md`](../22-legacy-kotlin19/docs/k2-notes.md) |

Contenedores (`docker/legacy-kotlin/compose.yaml`, fijados por digest): `k14` Temurin 11.0.33, `k16` Temurin 17.0.21,
`k19` Temurin 21.0.13, todos sobre Ubuntu 26.04 y con variante `arm64`.

Los tracks legacy están **fuera del composite** y traen su propio wrapper y `.sdkmanrc`: se corren desde su carpeta
(`cd 22-legacy-kotlin19 && ./gradlew test`). El plugin de Gradle de Kotlin 1.9.22 corre en Gradle 9.9.1 con avisos de
deprecación que serán errores en Gradle 10, así que el track 1.9 se queda en Gradle 9.2.1 (el que usaba la base antes
de A7). Su BOM de JUnit también queda en 5.10.3.

[↑ Volver al índice](#índice)

## Cómo actualizar

1. Consultar la última estable en Maven Central (`maven-metadata.xml` del artefacto) y en
   `https://services.gradle.org/versions/current`.
2. Cambiar la versión en **cada** `build.gradle.kts` de sección (no hay parent común) y en esta tabla.
3. `./gradlew clean test` con PostgreSQL y MySQL arriba: mismas pruebas, sin SKIPPED.
4. Correr los `Main` de las lecciones y comparar la salida con la versión anterior.
5. Actualizar README ("Versiones"), CLAUDE.md y `CHECKLIST.md` (bitácora) en el mismo cambio.

[↑ Volver al índice](#índice)

## Fuentes

- Maven Central: `org.jetbrains.kotlin:kotlin-gradle-plugin`, `org.jetbrains.kotlinx:kotlinx-serialization-json`,
  `co.touchlab:kermit`, `org.hibernate.orm:hibernate-core`, `org.junit:junit-bom` y los drivers JDBC.
- Gradle: `https://services.gradle.org/versions/current` (9.9.1, 10 de noviembre de 2026).

[↑ Volver al índice](#índice)
