# Ejercicios: el módulo compartido — Ktor client, SQLDelight y kotlinx-datetime (shared)

<!-- toc -->
## Índice

- [Ejercicios: el módulo compartido — Ktor client, SQLDelight y kotlinx-datetime (shared)](#ejercicios-el-módulo-compartido--ktor-client-sqldelight-y-kotlinx-datetime-shared)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `shared` · **Dónde se resuelven:** `shared/src/commonMain/kotlin/.../shared/practice/ExNN<Nombre>.kt` y su
> prueba en `shared/src/commonTest/kotlin/.../shared/practice/` · **Correr:**
> `./gradlew -p 11-multiplatform :shared:jvmTest :shared:iosSimulatorArm64Test` (o `:shared:jvmTest --tests '*.practice.*'`)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`BankApi`, `bankClient`, `platformEngine`, `fakeBackend`, `AccountDto`, `MovementDto`,
> `PositionDto`, `PriceDto`, `LocalStore`, `CachedAccount`, `CachedMovement`, `localDb`, `centsAdapter`,
> `PortfolioRepository`, `MarketCalendar`, `testDatabase`) y lo generado por SQLDelight (`LocalDb`, `AccountQueries`,
> `MovementQueries`, `WatchlistQueries`). Las consultas nuevas van en los `.sq` de `src/commonMain/sqldelight`; con
> `generateAsync`, cada una se espera con `awaitAsList()`/`awaitAsOneOrNull()`. Un cambio de esquema necesita su `.sqm` y
> la foto `.db` de la versión vieja (`verifyCommonMainLocalDbMigration`). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué pondrías en el módulo compartido y qué no?** Una respuesta con el código.
- Firma: un comentario que clasifique cada archivo de `shared` (común o de plataforma) y una prueba que use
  `PortfolioRepository` solo con piezas comunes (`fakeBackend`, `testDatabase`)
- Casos: la prueba pasa en JVM e iOS. Responde: red, base, fechas, reglas y modelos van en común; permisos, UI, el
  `Context` de Android y los *drivers* concretos se crean en la plataforma.

**02 🟢 Un endpoint más.** El tipo de cambio.
- Firma: `@Serializable data class RateDto(val currency: String, val rate: String)` y `BankApi.rate(currency)`; agrega la
  respuesta a `fakeBackend`
- Casos: `"EUR"` devuelve la tasa; una moneda desconocida lanza `ClientRequestException` (404).

**03 🟢 `ignoreUnknownKeys`.** Una clave nueva del servidor.
- Firma: una prueba con un `MockEngine` que devuelve la cuenta con un campo extra (`"branch"`)
- Casos: con la configuración de `bankClient` decodifica; con `Json` por defecto falla (copia el error).

**04 🟢 Montos como texto.** Por qué no `Double`.
- Firma: un DTO con `balance: Double` y una respuesta `"balance": 0.1` sumada diez veces
- Casos: el `Double` no da 1.0; `Cents.parse` del texto sí. Comenta qué hace el JSON con los números.

**05 🟢 Una consulta nueva en `.sq`.** Cuentas por moneda.
- Firma: `selectByCurrency:` en `Account.sq` y `suspend fun LocalStore.accountsIn(currency: String)`
- Casos: dos USD y un EUR; una moneda sin cuentas → lista vacía; corre en JVM e iOS.

**06 🟢 🎤 ¿Qué cambia con las fechas en multiplataforma?** kotlinx-datetime.
- Firma: pruebas de `MarketCalendar.marketDay` con un instante a las 01:00 UTC (todavía el día anterior en Nueva York)
- Casos: el día de mercado es el anterior. Responde en un comentario: `java.time` no existe en común; kotlinx-datetime
  trae `LocalDate`, `TimeZone` y la aritmética de calendario, sobre la base de zonas de cada plataforma (en el navegador
  hay que cargarla aparte).

**07 🟢 El horario de mercado.** Bordes.
- Firma: pruebas de `MarketCalendar.isOpen` a las 9:29:59, 9:30:00, 15:59:59 y 16:00:00 de Nueva York
- Casos: solo los dos del medio están abiertos; un sábado a las 11:00, cerrado.

**08 🟢 La caché vacía.** Sin red y sin datos.
- Firma: `PortfolioRepository.balance` con la red caída y la base vacía
- Casos: devuelve `(null, true)`; la app puede mostrar "Sin datos".

**09 🟢 `INSERT OR IGNORE`.** Sincronizar dos veces.
- Firma: `LocalStore.saveMovements` tres veces con listas que se pisan
- Casos: no hay duplicados; `movementCount()` cuenta las distintas.

**10 🟢 El adaptador de `Cents`.** Lo que queda en la base.
- Firma: una prueba que guarda una alerta de 150.25 y la lee con SQL crudo (`driver.executeQuery`) como texto
- Casos: la columna dice `"150.25"`, el mismo formato que el `BigDecimal` de `04-data`.

**11 🟢 El motor de cada plataforma.** `platformEngine()`.
- Firma: una prueba en `jvmTest` y otra en `iosTest` que comprueban el tipo del motor (CIO y Darwin)
- Casos: cada plataforma ve el suyo. Comenta qué pasa si olvidas el motor de iOS en las dependencias.

**12 🟢 Errores HTTP.** `expectSuccess`.
- Firma: un `MockEngine` que devuelve 500
- Casos: con `expectSuccess = true` lanza `ServerResponseException`; sin él, `body()` falla al decodificar (copia el
  error) y conviene revisar el código a mano.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo manejas la red y la base en KMP?** El patrón del repositorio.
- Firma: `PortfolioRepository.positionsFlow(): Flow<List<PortfolioRow>>` que emite primero lo guardado y después lo que
  llega de la red (y lo guarda)
- Casos: con red, dos emisiones (caché vacía y luego datos); sin red, una con la caché. Responde en un comentario qué es
  *single source of truth* y por qué la UI debería leer siempre de la base.

**14 🟡 Una tabla para el portafolio.** Migración nueva.
- Firma: una tabla `position (symbol, quantity, average_cost_cents)` con su `2.sqm` y la foto `2.db` generada antes de
  cambiar los `.sq` (`generateCommonMainLocalDbSchema`)
- Casos: `verifyCommonMainLocalDbMigration` pasa; guardar y leer posiciones en JVM e iOS.

**15 🟡 Reintentos con Ktor.** `HttpRequestRetry`.
- Firma: instala el plugin en `bankClient` con 2 reintentos y un `MockEngine` que falla una vez y después responde
- Casos: la llamada termina bien; con tres fallas seguidas, lanza. Cuenta las llamadas al motor.

**16 🟡 Tiempo de espera.** `HttpTimeout`.
- Firma: un `MockEngine` que tarda (`delay`) más que el tiempo configurado, con `runTest`
- Casos: lanza `HttpRequestTimeoutException` en tiempo virtual; con más tiempo, responde.

**17 🟡 Un `Flow` de una cuenta.** `mapToOneOrNull`.
- Firma: `fun LocalStore.accountFlow(id: String, dispatcher: CoroutineDispatcher): Flow<CachedAccount?>`
- Casos: con Turbine: `null`, la cuenta al guardarla y el saldo nuevo; guardar otra cuenta no emite gracias a
  `distinctUntilChanged`.

**18 🟡 Días hábiles.** El próximo día de mercado.
- Firma: `fun MarketCalendar.nextMarketDay(day: LocalDate): LocalDate` (sin feriados)
- Casos: viernes → lunes; sábado → lunes; martes → miércoles.

**19 🟡 El cambio de hora.** Una sesión que dura distinto.
- Firma: `fun MarketCalendar.openInstant(day: LocalDate): Instant`
- Casos: el 30 de octubre de 2026 abre a las 13:30 UTC y el 2 de noviembre a las 14:30 UTC.

**20 🟡 🎤 ¿Inyección de dependencias sin reflexión?** Armar a mano.
- Firma: `class AppGraph(engine: HttpClientEngine, driver: SqlDriver)` que arma `BankApi`, `LocalStore` y
  `PortfolioRepository`; una versión con Koin (pide la versión si la agregas)
- Casos: la prueba arma el grafo con `fakeBackend` y `testDatabase`. Responde por qué en Kotlin/Native no hay frameworks
  basados en reflexión y qué hacen Koin (registro en tiempo de ejecución) o kotlin-inject (generación con KSP).

**21 🟡 Paginación por clave.** Movimientos de a 10.
- Firma: `suspend fun LocalStore.page(accountId: String, afterEntryId: Long, limit: Long)` con `byAccountAfter`
- Casos: 25 movimientos en páginas de 10: 10, 10 y 5, sin repetir.

**22 🟡 Serializar fechas.** `Instant` en JSON.
- Firma: `PriceDto` con `at: Instant` (el serializador de kotlinx-serialization para `kotlin.time.Instant`)
- Casos: el texto ISO de `fakeBackend` se decodifica; uno inválido falla.

**23 🟡 Sin red de verdad.** Un `HttpClient` real contra un servidor local.
- Firma: una prueba en `jvmTest` contra el servidor de `10-ktor` si está corriendo (o un `MockWebServer` simple),
  saltándola si no responde
- Casos: el mismo `BankApi` funciona con CIO contra un puerto real; anota qué cambia frente a `MockEngine`.

**24 🟡 Mensajes de error para la UI.** De excepción a estado.
- Firma: `sealed interface LoadResult { Fresh; Cached; Unavailable }` devuelto por el repositorio
- Casos: red bien → `Fresh`; red mal con caché → `Cached`; sin nada → `Unavailable`.

**25 🟡 Corrutinas que tocan la UI en iOS.** El hilo principal.
- Firma: una prueba en `iosTest` que colecta un `Flow` del repositorio en `Dispatchers.Main` y anota
  `NSThread.isMainThread`
- Casos: las emisiones llegan en el hilo principal. Comenta por qué lo que se expone a Swift tiene que reanudar ahí.

**26 🟡 La base en archivo.** Persistir de verdad.
- Firma: `openDatabase("jdbc:sqlite:$tmp")` en la JVM y un `NativeSqliteDriver` con nombre en iOS
- Casos: los datos sobreviven a cerrar y abrir el driver.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué compartirías en una app de finanzas real?** Un diseño.
- Firma: un comentario con el diseño de módulos (dominio, datos, presentación) y una prueba de punta a punta del módulo
  compartido: sincronizar saldo, movimientos y portafolio con `fakeBackend` y leer todo de la base
- Casos: la prueba pasa en JVM e iOS. Responde qué dejarías en la plataforma y por qué compartir demasiado (UI,
  navegación) puede costar más de lo que ahorra.

**28 🟠 Sincronización sin red.** La cola de operaciones.
- Firma: una tabla `pending_transfer` (con su migración) y `suspend fun PortfolioRepository.transfer(...)` que guarda la
  operación si no hay red y la manda cuando vuelve
- Casos: sin red, queda pendiente; con red, se envía una vez (cuenta las llamadas) y se borra; repetir la
  sincronización no la duplica (clave de idempotencia).

**29 🟠 La versión web de la base.** Arreglar las pruebas del navegador.
- Firma: configura webpack para copiar `sql-wasm.wasm` (por ejemplo, con `copy-webpack-plugin` en
  `webpack.config.d`) y Karma para servirlo, y corre `./gradlew -p 11-multiplatform :shared:wasmJsBrowserTest -PbrowserTests`
- Casos: las pruebas de la base pasan en Chrome headless. Medido sin arreglar: `WebAssembly.instantiate(): expected
  magic word 00 61 73 6d, found 4e 4f 54 20` (el servidor devolvió un 404 en vez del `.wasm`).

**30 🟠 Las zonas en el navegador.** `America/New_York` en Wasm.
- Firma: agrega `@js-joda/timezone` (npm) y lo que pide kotlinx-datetime para cargar la base de zonas en `wasmJs`
- Casos: la prueba del horario de verano pasa también en el navegador. Medido sin arreglar: `IllegalTimeZoneException:
  Invalid zone ID: America/New_York`.

**31 🟠 Un repositorio con caché en memoria.** Tres niveles.
- Firma: `class TieredRepository` que lee de memoria, luego de la base y luego de la red, con vencimiento por tiempo
  (`TimeSource` de `:kmp`)
- Casos: la segunda lectura no toca la base ni la red; vencido el tiempo, vuelve a la red.

**32 🟠 Probar migraciones en iOS.** La misma base vieja.
- Firma: una prueba en `iosTest` que crea una base de la versión 1 con SQL crudo y la abre con el driver nativo
- Casos: el driver migra a la 2 y los datos siguen; compara con la prueba de `04-data`.

**33 🟠 🎤 ¿SQLDelight o Room en KMP?** Comparar.
- Firma: un comentario con lo que cambia (SQL primero frente a anotaciones, *drivers*, migraciones, async en web) y una
  prueba que muestre el `generateAsync` (una consulta esperada con `awaitAsList` que funciona igual con un *driver*
  síncrono)
- Casos: la prueba pasa en JVM. Responde cuándo elegirías cada uno.

**34 🟠 Logging de Ktor.** Ver las peticiones.
- Firma: el plugin `Logging` en `bankClient` con un `Logger` propio que guarda las líneas
- Casos: una llamada registra método, URL y código; las cabeceras de autorización no aparecen (filtro).

**35 🟠 Autenticación.** Un token que vence.
- Firma: el plugin `Auth` con `bearer { loadTokens; refreshTokens }` y un `MockEngine` que responde 401 la primera vez
- Casos: el cliente refresca el token y repite la llamada una vez.

**36 🟠 Precios en vivo.** WebSockets en común.
- Firma: `fun BankApi.prices(): Flow<PriceDto>` con el plugin `WebSockets` (prueba con el servidor de `10-ktor` o un
  falso)
- Casos: tres mensajes llegan como tres emisiones; al cerrar, el `Flow` termina.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 La misma lógica, cuatro clientes.** Escritorio, web, Android e iOS.
- Firma: usa `PortfolioRepository` desde la app de escritorio de `composemp`, una página web (Wasm), la app de
  `12-android` y un *framework* para iOS
- Casos: las cuatro muestran los mismos datos de `fakeBackend`; anota qué tuvo que hacer cada plataforma (driver, motor,
  hilo principal).

**38 🔴 Conflictos de sincronización.** Último en escribir gana… o no.
- Firma: `updated_at` en las cuentas y una regla de fusión entre la caché y el servidor
- Casos: servidor más nuevo → gana; local más nuevo con una operación pendiente → se conserva hasta enviarla.

**39 🔴 Un cliente generado desde OpenAPI.** El contrato de `13-spring-api`.
- Firma: genera (o escribe a mano) un cliente Ktor multiplataforma para la API de transferencias de `13-spring-api`
  desde su documento OpenAPI
- Casos: las pruebas con `MockEngine` cubren crear y consultar una transferencia; anota qué tipos no se tradujeron bien.

**40 🔴 Medir el costo del módulo.** Tamaño y tiempo.
- Firma: mide el tamaño del framework de iOS, del bundle Wasm y del jar con y sin `shared`, y el tiempo de compilación
  de cada target
- Casos: una tabla en un comentario; propone qué dependencia sacarías primero si hubiera que achicar.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Módulo compartido consumido desde escritorio y web.** El módulo con red, base y fechas usado por una app de
escritorio y una web (Wasm).
- Firma: completa `shared` (saldo, movimientos y portafolio con caché local, día de mercado) y dos apps nuevas que lo
  consumen: una de escritorio y una web en Wasm (con la base del navegador y las zonas funcionando: ejercicios 29 y 30)
- **Se verifica con:** pruebas del módulo con `MockEngine` y SQLDelight en memoria, y las dos apps compilando y
  mostrando los mismos datos de una fuente falsa (`fakeBackend`).

[↑ Volver al índice](#índice)
