# Guías de lección

<!-- toc -->
## Índice

- [Guías de lección](#guías-de-lección)
  - [Reglas](#reglas)
  - [Guías por sección](#guías-por-sección)
    - [`tutorials` (sin guía: el README de cada tutorial es el recorrido)](#tutorials-sin-guía-el-readme-de-cada-tutorial-es-el-recorrido)
    - [`01-language`](#01-language)
    - [`02-coroutines`](#02-coroutines)
    - [`03-reactive`](#03-reactive)
    - [`04-data`](#04-data)
    - [`05-testing`](#05-testing)
    - [`06-compiler` (un subproyecto por lección)](#06-compiler-un-subproyecto-por-lección)
    - [`07-design`](#07-design)
    - [`08-build` (catálogo, `build-logic` y un subproyecto por lección)](#08-build-catálogo-build-logic-y-un-subproyecto-por-lección)
    - [`25-interview`](#25-interview)
    - [`09-spring` (un subproyecto por lección)](#09-spring-un-subproyecto-por-lección)
    - [`10-ktor`](#10-ktor)
    - [`11-multiplatform` (wrapper propio, fuera del composite; un subproyecto por lección)](#11-multiplatform-wrapper-propio-fuera-del-composite-un-subproyecto-por-lección)
    - [`12-android` (fuera del composite, un módulo por lección)](#12-android-fuera-del-composite-un-módulo-por-lección)
    - [`13-spring-api` (dos sabores con el mismo contrato)](#13-spring-api-dos-sabores-con-el-mismo-contrato)
    - [`26-kotlin-next` (Kotlin 2.5.0, fuera del composite)](#26-kotlin-next-kotlin-250-fuera-del-composite)
    - [`20-legacy-kotlin14` (Kotlin 1.4.32, fuera del composite)](#20-legacy-kotlin14-kotlin-1432-fuera-del-composite)
    - [`21-legacy-kotlin16` (Kotlin 1.6.21, fuera del composite)](#21-legacy-kotlin16-kotlin-1621-fuera-del-composite)
    - [`22-legacy-kotlin19` (Kotlin 1.9.22, fuera del composite)](#22-legacy-kotlin19-kotlin-1922-fuera-del-composite)
<!-- /toc -->

Una guía por lección **con código**: la guía de estudio de la lección. Explica la teoría que hay detrás (para quien
viene de Java), dice qué archivo leer primero, qué muestra cada uno, qué prueba lo demuestra y cómo correrlo, y
junta las fuentes para profundizar: documentación oficial, lecturas y videos. El temario es el resumen; la guía es lo
que se lee para aprender.

| Documento | Responde |
|---|---|
| [`docs/Temario.md`](../Temario.md) | **Qué** se aprende: mapeo Java → Kotlin, trampas, caso, 🎤 y ⚡ |
| `<lección>/Exercises.md` | **Qué** se practica: enunciados graduados |
| `docs/lessons/…` (esto) | **Por qué** funciona así (teoría), **dónde** está y **por dónde** leerlo, y **qué leer o ver** después |
| [`CHECKLIST.md`](../../CHECKLIST.md) | **Cuánto** falta, en una tabla para todo el curso |

[↑ Volver al índice](#índice)

## Reglas

- **Una carpeta por sección**, con el nombre exacto del directorio de la raíz (`01-language`, `02-coroutines`, `03-reactive`, `04-data`, `20-legacy-kotlin14`…).
- **Un archivo por lección, `NN-<subpaquete>.md`**, con `NN` en el orden del temario dentro de la sección. El número
  solo vive en `docs/`: paquetes, directorios de código y nombres de prueba no cambian.
- Se citan **símbolos, no números de línea**, y cada fila del mapa apunta a una prueba que existe.
- **Partes:** qué vas a aprender, teoría (de 4 a 8 apartados), cómo correrla, recorrido, mapa del código, para
  profundizar y estado. La profundidad depende del tema: los temas largos o difíciles (`oop`, `io`, `collections`,
  `functional`, corrutinas, reactivo, JPA…) llevan más apartados, más detalle de lo que hay debajo y más comparación con
  Java; los temas cortos, donde Kotlin solo cambia la sintaxis, menos.
- **Fuentes:** primero la documentación oficial (en la versión fijada), luego lecturas y videos reconocidos. Solo en
  inglés o en español (o con subtítulos fiables en inglés); inglés primero, español cuando hay material de la misma
  calidad, marcado *(es)*. Cada enlace se comprueba con
  `scripts/check-guide-links.sh` y la guía dice la fecha de revisión. Lo que la teoría afirma y no está en las
  fuentes, se mide antes de escribirlo.
- La guía nace con el código, no con el temario: una lección sin código no tiene guía. Los tutoriales tampoco: su
  `README.md` ya es el recorrido.
- Cuando cambia el código de una lección (archivo nuevo, renombrado o borrado, símbolos que cambian), su guía se
  actualiza en el mismo cambio. Lección nueva → guía nueva y fila en este índice.
- Índice: cada guía empieza con el índice de sus encabezados y cierra cada sección con «↑ Volver al índice». No se
  escribe a mano: después de editar, `scripts/toc.py` (y `scripts/toc.py --check` para verificar).
- Plantilla: [`_template.md`](_template.md).

[↑ Volver al índice](#índice)

## Guías por sección

### `tutorials` (sin guía: el README de cada tutorial es el recorrido)

[`install`](../../tutorials/01-install/README.md) · [`cli`](../../tutorials/02-cli/README.md) ·
[`repl`](../../tutorials/03-repl/README.md) · [`decompile`](../../tutorials/04-decompile/README.md) ·
[`debug`](../../tutorials/05-debug/README.md)

[↑ Volver al índice](#índice)

### `01-language`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`basics`](01-language/01-basics.md) — Tipos, números, identidad | Banco | 12 | 40 + ⚡ |
| 02 | [`control`](01-language/02-control.md) — `if`/`when` como expresiones, rangos, bucles | Ambos | 6 | 40 + ⚡ |
| 03 | [`strings`](01-language/03-strings.md) — Plantillas, extensiones de `String`, regex | Ambos | 7 | 40 + ⚡ |
| 04 | [`oop`](01-language/04-oop.md) — Clases, herencia, `sealed`, enums, objetos | Ambos | 10 | 40 + ⚡ |
| 05 | [`io`](01-language/05-io.md) — Archivos, recursos, consola, logging | Banco | 10 | 40 + ⚡ |
| 06 | [`collections`](01-language/06-collections.md) — Solo lectura frente a mutable, estructuras | Mercado | 9 | 40 + ⚡ |
| 07 | [`functional`](01-language/07-functional.md) — Funciones, lambdas, scope functions, pipelines | Mercado | 9 | 40 + ⚡ |
| 08 | [`json`](01-language/08-json.md) — kotlinx-serialization | Mercado | 9 | 40 + ⚡ |
| 09 | [`datetime`](01-language/09-datetime.md) — `java.time` correcto | Ambos | 8 | 40 + ⚡ |
| 10 | [`exceptions`](01-language/10-exceptions.md) — Sin checked exceptions, errores como valores | Banco | 16 | 40 + ⚡ |
| 11 | [`generics`](01-language/11-generics.md) — Varianza, `*`, `reified`, `T & Any`, `typealias` | Mercado | 13 | 40 + ⚡ |
| 12 | [`inline`](01-language/12-inline.md) — `noinline`, `crossinline`, contratos, `value class` | Banco | 14 | 40 + ⚡ |
| 13 | [`delegation`](01-language/13-delegation.md) — Delegados propios, `by map`, delegación de clase | Banco | 12 | 40 + ⚡ |
| 14 | [`dsl`](01-language/14-dsl.md) — `@DslMarker`, builders | Ambos | 8 | 40 + ⚡ |
| 15 | [`interop`](01-language/15-interop.md) — Platform types, `@Jvm*`, Java y Kotlin en el mismo módulo | Banco | 14 (9 en Kotlin, 5 en Java) | 40 + ⚡ |
| 16 | [`kotlin2`](01-language/16-kotlin2.md) — Lo de 2.0 a 2.4, con su etiqueta | Ambos | 10 | 40 + ⚡ |

`datagen` no es una lección y no tiene guía: genera los datos de los casos y las órdenes del libro (`orderStream`) (ver
[`Casos.md`](../Casos.md#datos)).

[↑ Volver al índice](#índice)

### `02-coroutines`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`fundamentals`](02-coroutines/01-fundamentals.md) — `suspend`, structured concurrency, `Job` | Ambos | 11 | 40 + ⚡ |
| 02 | [`cancellation`](02-coroutines/02-cancellation.md) — Cooperativa, `withTimeout`, excepciones, `SupervisorJob` | Ambos | 16 | 40 + ⚡ |
| 03 | [`dispatchers`](02-coroutines/03-dispatchers.md) — `withContext`, `limitedParallelism`, bloquear hilos | Ambos | 10 | 40 + ⚡ |
| 04 | [`channels`](02-coroutines/04-channels.md) — `Channel`, `select`, productores | Mercado | 12 | 40 + ⚡ |
| 05 | [`flow`](02-coroutines/05-flow.md) — Operadores, `flowOn`, buffer, conflate | Mercado | 12 | 40 + ⚡ |
| 06 | [`hotflows`](02-coroutines/06-hotflows.md) — `StateFlow`, `SharedFlow` | Ambos | 9 | 40 + ⚡ |
| 07 | [`sync`](02-coroutines/07-sync.md) — `Mutex`, `Semaphore`, atomicfu, `@Volatile` y el JMM | Banco | 12 | 40 + ⚡ |
| 08 | [`internals`](02-coroutines/08-internals.md) — CPS, máquina de estados decompilada, `Continuation` a mano | Mercado | 10 | 40 + ⚡ |
| 09 | [`testing`](02-coroutines/09-testing.md) — `runTest`, tiempo virtual, Turbine | Ambos | 12 | 40 + ⚡ |
| 10 | [`loom`](02-coroutines/10-loom.md) — Corrutinas frente a hilos virtuales | Mercado | 5 | 40 + ⚡ |

`cases` no es una lección y no tiene guía: son las copias mínimas de los casos que usa la sección (`Money`, tickers,
clientes `suspend` del Banco, el feed sintético con semilla); se presentan en las guías de `fundamentals` y `channels`.

[↑ Volver al índice](#índice)

### `03-reactive`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`reactor`](03-reactive/01-reactor.md) — `Mono`/`Flux` desde Kotlin, extensiones | Mercado | 9 | 40 + ⚡ |
| 02 | [`rxjava`](03-reactive/02-rxjava.md) — RxJava desde Kotlin | Mercado | 10 | 40 + ⚡ |
| 03 | [`bridges`](03-reactive/03-bridges.md) — `kotlinx-coroutines-reactor`, `awaitSingle`, `asFlow`, `asFlux` | Mercado | 8 | 40 + ⚡ |
| 04 | [`backpressure`](03-reactive/04-backpressure.md) — Backpressure en los tres modelos | Mercado | 12 | 40 + ⚡ |

Como en `02-coroutines`, `cases` trae copias mínimas de los casos y las referencias con colecciones (`cleanReference`,
`candlesReference`) contra las que se comparan los pipelines; se presentan en la guía de `reactor`.

[↑ Volver al índice](#índice)

### `04-data`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`jdbc`](04-data/01-jdbc.md) — JDBC idiomático, tres motores | Banco | 39 (13 × 3 motores) | 40 + ⚡ |
| 02 | [`jpa`](04-data/02-jpa.md) — Hibernate 7 sin Spring | Banco | 11 | 40 + ⚡ |
| 03 | [`r2dbc`](04-data/03-r2dbc.md) — R2DBC con corrutinas | Banco | 30 (10 × 3 motores) | 40 + ⚡ |
| 04 | [`exposed`](04-data/04-exposed.md) — Exposed (DSL y DAO) | Banco | 27 (7 × 3 motores + 6) | 40 + ⚡ |
| 05 | [`jooq`](04-data/05-jooq.md) — jOOQ desde Kotlin | Ambos | 25 (7 × 3 motores + 4) | 40 + ⚡ |
| 06 | [`sqldelight`](04-data/06-sqldelight.md) — SQLDelight | Ambos | 10 | 40 + ⚡ |

[↑ Volver al índice](#índice)

### `05-testing`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`kotest`](05-testing/01-kotest.md) — Estilos, property-based | Mercado | 23 | 40 + ⚡ |
| 02 | [`mockk`](05-testing/02-mockk.md) — MockK, incluido `coEvery` | Banco | 12 | 40 + ⚡ |
| 03 | [`assertions`](05-testing/03-assertions.md) — Kotest, AssertK, power-assert | Ambos | 11 | 40 + ⚡ |
| 04 | [`testcontainers`](05-testing/04-testcontainers.md) — Testcontainers | Banco | 17 (con Docker) | 40 + ⚡ |

Como `02-coroutines`, la sección trae su paquete `cases` (copias mínimas de `Money`, del `TransferService` del Banco y
del libro de órdenes del Mercado). Las librerías de prueba van en `implementation`: la lógica de cada lección (generadores,
*fakes*, contenedores) vive en `src/main`.

[↑ Volver al índice](#índice)

### `06-compiler` (un subproyecto por lección)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`bytecode`](06-compiler/01-bytecode.md) — Lambdas, `companion`, `value class`, propiedades | — | 14 | 40 + ⚡ |
| 02 | [`reflection`](06-compiler/02-reflection.md) — `KClass`, `KProperty`, `kotlin-reflect` y su costo | — | 15 (10 + 5 sin `kotlin-reflect`) | 40 + ⚡ |
| 03 | [`ksp`](06-compiler/03-ksp.md) — KSP frente a kapt | — | 11 (5 del procesador + 6 de la app) | 40 + ⚡ |
| 04 | [`compilerplugins`](06-compiler/04-compilerplugins.md) — all-open, no-arg, serialization, power-assert, uno propio con FIR | — | 13 (8 + 5 del plugin FIR) | 40 + ⚡ |

Los ejemplos usan el vocabulario de los casos (`Money` como `value class`, cuentas, ticks) aunque la lección no tenga
caso. `ksp` tiene dos subproyectos (`ksp:processor` y `ksp:app`) y `compilerplugins`, uno más (`compilerplugins:fir-plugin`).

[↑ Volver al índice](#índice)

### `07-design`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`idioms`](07-design/01-idioms.md) — Effective Kotlin | Ambos | 11 | 40 + ⚡ |
| 02 | [`gof`](07-design/02-gof.md) — Qué patrones desaparecen en Kotlin | Ambos | 12 | 40 + ⚡ |
| 03 | [`fp`](07-design/03-fp.md) — Arrow: `Either`, `Raise`, optics | Banco | 9 | 40 + ⚡ |
| 04 | [`architecture`](07-design/04-architecture.md) — Hexagonal + DDD | Ambos | 13 | 40 + ⚡ |

Con su propio paquete `cases`; `gof` mezcla Java (`src/main/java`, `javac -Werror`) y Kotlin como `interop`.

[↑ Volver al índice](#índice)

### `08-build` (catálogo, `build-logic` y un subproyecto por lección)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`gradle`](08-build/01-gradle.md) — Kotlin DSL, version catalogs, convention plugins en `build-logic` | — | 10 (4 + 6 TestKit) | 40 + ⚡ |
| 02 | [`quality`](08-build/02-quality.md) — detekt, ktlint, Kover | — | 9 (4 + 5 TestKit) | 40 + ⚡ |
| 03 | [`docs`](08-build/03-docs.md) — Dokka | Ambos | 8 (6 + 2 TestKit) | 40 + ⚡ |
| 04 | [`packaging`](08-build/04-packaging.md) — Fat jar, jlink, GraalVM native image | Banco | 8 (+ `verifyNative`) | 40 + ⚡ |

La única sección con catálogo de versiones (`gradle/libs.versions.toml`) y plugins de convención: el resto del repo
repite las versiones a propósito. La imagen nativa se verifica aparte (`:packaging:verifyNative`), fuera de `check`.

[↑ Volver al índice](#índice)

### `25-interview`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`livecoding`](25-interview/01-livecoding.md) — Simulacros en Kotlin | Ambos | 9 | 40 + ⚡ |
| 02 | [`prreview`](25-interview/02-prreview.md) — Leer un PR: `!!`, `lateinit` abusado, scope functions anidadas, `data class` mutables, `runCatching` | Ambos | 10 | 40 + ⚡ |

Los problemas resueltos de `livecoding` y el PR 01 de `prreview` muestran la técnica; el resto es material sin
solución para los ejercicios y los ⚡.

[↑ Volver al índice](#índice)

### `09-spring` (un subproyecto por lección)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`boot`](09-spring/01-boot.md) — Plugin `kotlin-spring`, constructor injection, `@ConfigurationProperties`, validación | Banco | 10 | 40 + ⚡ |
| 02 | [`springdata`](09-spring/02-springdata.md) — Spring Data desde Kotlin | Banco | 11 (Testcontainers) | 40 + ⚡ |
| 03 | [`webflux`](09-spring/03-webflux.md) — Corrutinas, `Flow`, `coRouter`, `WebClient` | Ambos | 10 | 40 + ⚡ |
| 04 | [`springtesting`](09-spring/04-springtesting.md) — MockMvc DSL, `RestTestClient`, SpringMockK | Banco | 10 (7 + 3 con Testcontainers) | 40 + ⚡ |

[↑ Volver al índice](#índice)

### `10-ktor`

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`server`](10-ktor/01-server.md) — Routing, plugins, auth, WebSockets | Mercado | 6 | 40 + ⚡ |
| 02 | [`client`](10-ktor/02-client.md) — Cliente HTTP de Ktor | Ambos | 8 | 40 + ⚡ |
| 03 | [`ktortesting`](10-ktor/03-ktortesting.md) — Pruebas de Ktor | Mercado | 4 | 40 + ⚡ |

`cases` tiene el modelo `@Serializable` que comparten el servidor y el cliente (el contrato de `ktortesting`).

[↑ Volver al índice](#índice)

### `11-multiplatform` (wrapper propio, fuera del composite; un subproyecto por lección)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`kmp`](11-multiplatform/01-kmp.md) — `expect`/`actual`, source sets, targets | Ambos | 10 (8 × jvm, iOS, js y wasmJs + 2 JVM) | 40 + ⚡ |
| 02 | [`composemp`](11-multiplatform/02-composemp.md) — Compose Multiplatform: desktop, wasm, iOS | Mercado | 5 (UI en la JVM) | 40 + ⚡ |
| 03 | [`shared`](11-multiplatform/03-shared.md) — Ktor client + SQLDelight + kotlinx-datetime | Ambos | 7 (× JVM e iOS) | 40 + ⚡ |
| 04 | [`web`](11-multiplatform/04-web.md) — Kotlin/JS y Wasm | Mercado | 5 en JS, 3 en Wasm | 40 + ⚡ |

Las pruebas de Wasm en el navegador (Chrome sin ventana) quedan fuera del agregado: se corren con `-PbrowserTests` y
6 de 7 fallan a propósito hasta los ejercicios 29 y 30 de `shared`.

[↑ Volver al índice](#índice)

### `12-android` (fuera del composite, un módulo por lección)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`android`](12-android/01-android.md) — Activity, ciclo de vida | Ambos | 8 | 40 + ⚡ |
| 02 | [`compose`](12-android/02-compose.md) — Jetpack Compose | Mercado | 11 | 40 + ⚡ |
| 03 | [`architecture`](12-android/03-architecture.md) — ViewModel, `StateFlow`, navegación | Banco | 7 | 40 + ⚡ |
| 04 | [`androiddata`](12-android/04-androiddata.md) — Room, DataStore | Banco | 8 | 40 + ⚡ |
| 05 | [`di`](12-android/05-di.md) — Hilt frente a Koin | Banco | 7 | 40 + ⚡ |
| 06 | [`background`](12-android/06-background.md) — WorkManager | Mercado y Banco | 8 | 40 + ⚡ |
| 07 | [`androidtesting`](12-android/07-androidtesting.md) — Pruebas de Compose, Robolectric | Ambos | 5 (+ 1 instrumentada) | 40 + ⚡ |

Un módulo por lección más `:cases` (copias mínimas de los casos, 3 pruebas). Las pruebas de `test` corren en la JVM
(unidad y Robolectric, sobre JUnit 4); las instrumentadas (`androidTest`) se corren a mano con el emulador.

[↑ Volver al índice](#índice)

### `13-spring-api` (dos sabores con el mismo contrato)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`mvc`](13-spring-api/01-mvc.md) — La API de transferencias con Spring MVC, JPA, seguridad y caché | Banco | 16 (11 del contrato) | 40 + ⚡ |
| 02 | [`reactive`](13-spring-api/02-reactive.md) — La misma API con WebFlux, corrutinas, R2DBC y caché asíncrona | Banco | 15 (11 del contrato) | 40 + ⚡ |

`contract` no tiene guía propia: es la clase `TransferApiContract`, presentada en la guía de `mvc`.

[↑ Volver al índice](#índice)

### `26-kotlin-next` (Kotlin 2.5.0, fuera del composite)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`kotlin25`](26-kotlin-next/01-kotlin25.md) — Lo nuevo de 2.5 cuando salga estable | — | 11 | 40 (sin ⚡: es un radar) |

[↑ Volver al índice](#índice)

### `20-legacy-kotlin14` (Kotlin 1.4.32, fuera del composite)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`language14`](20-legacy-kotlin14/01-language14.md) — Lo que no existía todavía | Mercado | 10 | 40 + ⚡ |
| 02 | [`coroutines14`](20-legacy-kotlin14/02-coroutines14.md) — `BroadcastChannel`, `ConflatedBroadcastChannel` | Mercado | 5 | 40 + ⚡ |
| 03 | [`android14`](20-legacy-kotlin14/03-android14.md) — Synthetics y kapt (solo lectura y demo JVM) | Banco | 6 | 40 + ⚡ |
| 04 | [`migration14`](20-legacy-kotlin14/04-migration14.md) — De 1.4 a 1.6 | Mercado | 7 | 40 + ⚡ |

Como en las demás secciones, `cases` trae una copia mínima del Mercado, aquí escrita con lo que había en 1.4.

[↑ Volver al índice](#índice)

### `21-legacy-kotlin16` (Kotlin 1.6.21, fuera del composite)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`language16`](21-legacy-kotlin16/01-language16.md) — Kotlin 1.6 frente a 2.4 | Banco | 10 | 40 + ⚡ |
| 02 | [`boot27`](21-legacy-kotlin16/02-boot27.md) — Spring Boot 2.7 con `javax` | Banco | 9 (5 contra PostgreSQL) | 40 + ⚡ |
| 03 | [`migration16`](21-legacy-kotlin16/03-migration16.md) — Boot 2.7 → 3, `javax` → `jakarta` | Banco | 6 | 40 + ⚡ |

[↑ Volver al índice](#índice)

### `22-legacy-kotlin19` (Kotlin 1.9.22, fuera del composite)

| # | Guía | Caso | Pruebas | Ejercicios |
|---|---|---|---|---|
| 01 | [`language19`](22-legacy-kotlin19/01-language19.md) — Kotlin 1.9 frente a 2.4 | Mercado | 6 | 40 + ⚡ |
| 02 | [`k2migration`](22-legacy-kotlin19/02-k2migration.md) — Lo que cambió en el paso A7 y por qué | — | 5 | 40 + ⚡ |
| 03 | [`compat`](22-legacy-kotlin19/03-compat.md) — `apiVersion`, `languageVersion`, compatibilidad binaria y `@Metadata` | Mercado | 7 | 40 + ⚡ |

`legacy19` no es una lección: es la prueba de humo del track (4 pruebas), que falla si deja de correr Kotlin 1.9.22.

El caso es el **destino** según [`Casos.md`](../Casos.md); mientras dure el reemplazo (paso B0′), cada guía dice en
"Estado" si su código ya pasó al caso o sigue con el dominio provisional de pedidos.

[↑ Volver al índice](#índice)
