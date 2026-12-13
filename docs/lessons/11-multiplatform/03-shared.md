# 03 · `shared` — Ktor client + SQLDelight + kotlinx-datetime

<!-- toc -->
## Índice

- [03 · `shared` — Ktor client + SQLDelight + kotlinx-datetime](#03--shared--ktor-client--sqldelight--kotlinx-datetime)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué va en el módulo compartido](#1-qué-va-en-el-módulo-compartido)
    - [2. La red: Ktor client](#2-la-red-ktor-client)
    - [3. La base: los mismos `.sq` de `04-data`](#3-la-base-los-mismos-sq-de-04-data)
    - [4. Un `Flow` que se repite](#4-un-flow-que-se-repite)
    - [5. Fechas: kotlinx-datetime](#5-fechas-kotlinx-datetime)
    - [6. Lo que se midió en el navegador](#6-lo-que-se-midió-en-el-navegador)
    - [7. iOS y el hilo principal](#7-ios-y-el-hilo-principal)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `11-multiplatform` · **Paquete:** `dev.raul.oskar.learning.kotlin.shared` · **Caso:** Ambos (saldo y movimientos del Banco, portafolio del Mercado)
**Enlaces:** [temario](../../Temario.md#11--shared--ktor-client--sqldelight--kotlinx-datetime) · [ejercicios](../../../11-multiplatform/shared/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/shared/Exercises.md) · [código](../../../11-multiplatform/shared/src/) · [pruebas](../../../11-multiplatform/shared/src/commonTest/kotlin/dev/raul/oskar/learning/kotlin/shared/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A armar el módulo compartido de una app real en código común: red con el cliente de Ktor, base local con SQLDelight y
fechas con kotlinx-datetime, detrás de un repositorio que no sabe de plataformas. Los `.sq` son la capa local de
`04 · sqldelight`, copiada, y las pruebas corren en la JVM y en el simulador de iOS.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué va en el módulo compartido

Lo que no depende de la plataforma: modelos, reglas, red, base, fechas, el repositorio que los combina. Lo que sí
depende se crea en cada plataforma y se **pasa**: el motor de Ktor (`platformEngine()`) y el *driver* de SQLDelight
(`openDatabase(...)`, con un `Context` en Android, un nombre en iOS, un Web Worker en el navegador). La lógica
(`PortfolioRepository`) recibe un `BankApi` y un `LocalStore` en el constructor: sin contenedor de inyección, porque los
frameworks basados en reflexión no funcionan en Kotlin/Native (la alternativa multiplataforma es Koin, o generación de
código con KSP). Compartir también la UI y la navegación es posible (`composemp`) pero puede costar más de lo que ahorra.

[↑ Volver al índice](#índice)

### 2. La red: Ktor client

El cliente de `10 · client`, ahora en código común. `bankClient(engine)` instala `ContentNegotiation` con
kotlinx-serialization y `expectSuccess = true` (un 4xx/5xx lanza). Cada plataforma pone su motor, declarado en su
*source set*: CIO en la JVM, OkHttp en Android, Darwin (`NSURLSession`) en iOS, Js (`fetch`) en el navegador. Olvidar
uno compila en la JVM y falla al compilar o enlazar la otra. Los montos viajan como **texto** (`"994.00"`): un `Double`
en JSON pierde precisión. Las pruebas usan `MockEngine` (`fakeBackend`), que está en `commonMain` a propósito: también
lo pueden usar las apps de demostración. → [Ktor multiplataforma][ktor-mpp], [Motores][ktor-engines], [Pruebas con
MockEngine][ktor-testing]

[↑ Volver al índice](#índice)

### 3. La base: los mismos `.sq` de `04-data`

Los `.sq`, la migración `1.sqm` y la foto `1.db` se copiaron de `04-data` (las secciones no dependen entre sí, decisión
22). Lo que se midió al moverlos a código común:

- `Account.sq`, `Movement.sq` y `1.sqm` compilan **sin cambios**, y `verifyCommonMainLocalDbMigration` pasa con la misma
  foto `1.db`.
- `Watchlist.sq` **no**: allá la columna era `TEXT AS java.math.BigDecimal`, y el código generado en `commonMain` falla
  con `Unresolved reference 'java'`. Aquí es `TEXT AS Cents` (la `value class` de `:kmp`) con su `ColumnAdapter`
  (`centsAdapter`). El esquema en SQLite no cambia: la columna sigue siendo texto con el mismo formato (`"150.25"`).
- El Kotlin que usa la base sí cambia: el *driver* del navegador (sql.js en un Web Worker) solo es asíncrono, así que
  el build activa `generateAsync` y **todas** las consultas pasan a esperarse con `awaitAsList()`/`awaitAsOneOrNull()`
  en funciones `suspend`, también en la JVM. A un *driver* síncrono se le pasa `LocalDb.Schema.synchronous()`.

→ [SQLDelight multiplataforma][sqldelight-mpp], [SQLDelight en JS][sqldelight-js]

[↑ Volver al índice](#índice)

### 4. Un `Flow` que se repite

Una consulta como `Flow` (`asFlow().mapToList(dispatcher)`) vuelve a correr con **cualquier** cambio de la tabla, aunque
sea de otra fila o aunque no cambie nada visible: `accountsFlowRaw` emite otra vez al guardar la misma cuenta con el
mismo saldo, y `accountsFlow` lo corta con `distinctUntilChanged()` (prueba `a sqldelight flow re-emits on any change
unless distinctUntilChanged`, con Turbine).

[↑ Volver al índice](#índice)

### 5. Fechas: kotlinx-datetime

`java.time` no existe en código común. kotlinx-datetime 0.8.0 trae `LocalDate`, `LocalTime`, `LocalDateTime`,
`TimeZone` y la aritmética de calendario; el instante es `kotlin.time.Instant` de la stdlib (desde 0.7, kotlinx-datetime
no tiene uno propio). `MarketCalendar` calcula el día de mercado y si está abierto en `America/New_York`, con horario de
verano: el 30 de octubre de 2026 la diferencia es −4 y el 2 de noviembre, −5; las 9:30 de Nueva York son 13:30 UTC antes
del cambio y 14:30 después (prueba `the market day is New York time with daylight saving on every platform`, en la JVM
y en iOS). Las zonas salen de la base de cada sistema; en el navegador hay que cargarla aparte. → [kotlinx-datetime][datetime]

| Java (`java.time`) | kotlinx-datetime / stdlib |
|---|---|
| `Instant` | `kotlin.time.Instant` |
| `Clock.systemUTC()` | `kotlin.time.Clock.System` |
| `LocalDate`, `LocalTime`, `LocalDateTime` | Los mismos nombres en `kotlinx.datetime` |
| `ZoneId.of("America/New_York")` | `TimeZone.of("America/New_York")` |
| `instant.atZone(zone).toLocalDate()` | `instant.toLocalDateTime(zone).date` |
| `zone.getRules().getOffset(instant)` | `zone.offsetAt(instant)` |

[↑ Volver al índice](#índice)

### 6. Lo que se midió en el navegador

Con Chrome headless instalado, `wasmJsBrowserTest` corre (Karma), pero 6 de 7 pruebas fallan sin configuración extra:

- el Web Worker de SQLDelight no encuentra `sql-wasm.wasm`: `WebAssembly.instantiate(): expected magic word 00 61 73 6d,
  found 4e 4f 54 20` (los bytes de "NOT " de un 404);
- kotlinx-datetime en Wasm no conoce las zonas: `IllegalTimeZoneException: Invalid zone ID: America/New_York` (hace falta
  la base de zonas de `@js-joda/timezone`).

Por eso esas pruebas quedan fuera del `check` (corren con `-PbrowserTests`) y arreglarlas son los ejercicios 29 y 30.
`webpack.config.d/sqljs.js` declara vacíos los módulos de Node que sql.js referencia y webpack 5 ya no rellena. Otra
cosa medida: `./gradlew check` en la raíz de la sección corre también el `check` de cada subproyecto (Gradle elige las
tareas por nombre en todos los proyectos), y así fue como entraron estas pruebas la primera vez.

[↑ Volver al índice](#índice)

### 7. iOS y el hilo principal

En iOS, el *driver* nativo enlaza con el SQLite del sistema y el motor Darwin usa `NSURLSession`. Lo que se exponga a
Swift desde corrutinas tiene que reanudar en el hilo principal para tocar la UI (ejercicio 25).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 11-multiplatform :shared:jvmTest :shared:iosSimulatorArm64Test
./gradlew -p 11-multiplatform :shared:jvmRun                             # la demo con la fuente falsa
./gradlew -p 11-multiplatform :shared:verifyCommonMainLocalDbMigration   # la migración contra 1.db
./gradlew -p 11-multiplatform :shared:wasmJsBrowserTest -PbrowserTests   # en Chrome headless (fallan: ver arriba)
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `shared/build.gradle.kts`: un motor y un *driver* por plataforma, y `generateAsync`.
2. `src/commonMain/sqldelight/`: los `.sq` copiados (y el único cambio, en `Watchlist.sq`).
3. `LocalStore.kt`, `Api.kt` y `FakeBackend.kt`: la base, la red y la fuente falsa.
4. `MarketCalendar.kt` y `PortfolioRepository.kt`: fechas y el repositorio que combina red y base.
5. Los `Platform.<plataforma>.kt` de cada *source set* y `SharedTest.kt` (con `TestDatabase` y sus `actual`).

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Api.kt`, `FakeBackend.kt` | La red en común: DTOs, el cliente y la fuente falsa | `AccountDto`, `MovementDto`, `PositionDto`, `PriceDto`, `platformEngine`, `bankClient`, `BankApi`, `fakeBackend` | `SharedTest` (`the api parses json from a MockEngine`) |
| `LocalStore.kt` | La capa local con los `.sq` copiados, `Cents` como columna y consultas `suspend` | `centsAdapter`, `localDb`, `LocalStore`, `CachedAccount`, `CachedMovement`, `accountsFlow`, `accountsFlowRaw` | `SharedTest` (`the copied sq files work - movements do not duplicate and the adapter maps Cents`, `a sqldelight flow re-emits on any change unless distinctUntilChanged`) |
| `PortfolioRepository.kt` | Red con caché y respuesta sin red | `PortfolioRepository`, `balance`, `portfolio` | `SharedTest` (`the repository caches what the network returned`, `without network the repository answers from the cache`, `the portfolio uses the last prices`) |
| `MarketCalendar.kt` | El día y el horario de mercado en Nueva York | `MarketCalendar`, `marketDay`, `isOpen`, `utcOffsetHours` | `SharedTest` (`the market day is New York time with daylight saving on every platform`) |
| `Platform.jvm.kt`, `Platform.android.kt`, `Platform.ios.kt`, `Platform.wasmJs.kt` | Motor y *driver* de cada plataforma | `platformEngine`, `openDatabase` | `SharedTest` (en JVM e iOS) |
| `jvmMain/Main.kt` | El módulo con la fuente falsa en la JVM | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Ktor: crear un cliente multiplataforma][ktor-mpp], [motores][ktor-engines] y [pruebas con MockEngine][ktor-testing].
- [SQLDelight multiplataforma][sqldelight-mpp] y [en el navegador][sqldelight-js] (Web Worker, `generateAsync`).
- [kotlinx-datetime][datetime] (GitHub): tipos, zonas y la configuración para JS/Wasm.

**Lecturas**

- [Project structure][structure] (kotlinlang.org): dónde va cada dependencia de plataforma.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas que corren en la JVM y en el simulador de iOS (en el navegador fallan sin configurar
  sql.js y las zonas: ejercicios 29 y 30); 40 ejercicios más el ⚡ (6 🎤; B7, tanda 4); 0 resueltos en `practice/`.
- **Falta:** las apps de escritorio y web del ⚡.

[ktor-mpp]: https://ktor.io/docs/client-create-multiplatform-application.html
[ktor-engines]: https://ktor.io/docs/client-engines.html
[ktor-testing]: https://ktor.io/docs/client-testing.html
[sqldelight-mpp]: https://sqldelight.github.io/sqldelight/latest/multiplatform_sqlite/
[sqldelight-js]: https://sqldelight.github.io/sqldelight/latest/js_sqlite/multiplatform/
[datetime]: https://github.com/Kotlin/kotlinx-datetime
[structure]: https://kotlinlang.org/docs/multiplatform/multiplatform-discover-project.html

[↑ Volver al índice](#índice)
