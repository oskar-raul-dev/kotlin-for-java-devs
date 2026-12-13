# Ejercicios: Kotlin Multiplatform — `expect`/`actual`, source sets, targets (kmp)

<!-- toc -->
## Índice

- [Ejercicios: Kotlin Multiplatform — `expect`/`actual`, source sets, targets (kmp)](#ejercicios-kotlin-multiplatform--expectactual-source-sets-targets-kmp)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `kmp` · **Dónde se resuelven:** `kmp/src/commonMain/kotlin/.../kmp/practice/ExNN<Nombre>.kt` (o el
> *source set* de la plataforma que pida el ejercicio) y su prueba en `kmp/src/commonTest/kotlin/.../kmp/practice/` ·
> **Correr:** `./gradlew -p 11-multiplatform :kmp:allTests` (las cuatro plataformas) o `:kmp:jvmTest --tests '*.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`Cents`, `AccountId`, `Tick`, `LimitOrder`, `Execution`, `OrderBook`, `Position`,
> `PortfolioRow`, `portfolioRows`, `TimeSource`, `systemTime`, `platformName`, `NumberStyle`, `describe`). Una prueba en
> `commonTest` corre en `jvm`, `iosSimulatorArm64`, `js` y `wasmJs`: si pasa en una y falla en otra, esa diferencia es
> la lección. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué comparte KMP y qué no?** Una respuesta con el build de la lección.
- Firma: un comentario en una prueba que liste, mirando `kmp/build.gradle.kts` y `src/`, qué *source sets* existen y qué
  va en cada uno
- Casos: la prueba llama a `platformName()` y comprueba que es uno de los cinco valores. Responde en un comentario: se
  comparte la lógica (dominio, validación, red, base), no la plataforma (UI nativa, permisos, ciclo de vida); el código
  común solo ve la stdlib común y librerías multiplataforma.

**02 🟢 `Cents.parse` estricto.** Montos de texto.
- Firma: pruebas de `Cents.parse` con `"0"`, `"-0.5"`, `" 12.30 "`, `"1,000.00"`, `"12."` y `""`
- Casos: los tres primeros dan 0, -50 y 1230; los otros lanzan `IllegalArgumentException`. Explica por qué no se
  redondea en silencio un tercer decimal.

**03 🟢 `Cents.toString` sin `String.format`.** Formatear en común.
- Firma: `fun Cents.withThousands(): String` (`1,234,567.89`)
- Casos: 0, 5, -5, 123456789, `Long.MAX_VALUE`. Comenta por qué `String.format` no está en `commonMain`.

**04 🟢 Validar `ACC-…`.** El control mod 97.
- Firma: pruebas de `AccountId.parse` con diez cuentas generadas por `AccountId.of` y con cada una alterada en un dígito
- Casos: las generadas son válidas; cambiar un dígito del número o del control las invalida en las diez.

**05 🟢 Un `Tick` inválido.** El `init` de una `data class`.
- Firma: pruebas con precio 0, volumen negativo y `copy(price = Cents(-1))`
- Casos: las tres lanzan; anota que `copy` también pasa por el `init`.

**06 🟢 🎤 `expect`/`actual` frente a interfaces.** Dos maneras de lo mismo.
- Firma: `interface DecimalSource { val separator: Char }` con una implementación inyectada, al lado de `NumberStyle`
- Casos: una prueba en común que usa la interfaz con un falso (`','`) y otra que usa `NumberStyle()`. Responde en un
  comentario: `expect` cuando la API es pequeña y estable por plataforma (una función); una interfaz cuando querés
  probar con falsos, cambiar la implementación o evitar las clases `expect` (Beta en 2.4.21).

**07 🟢 Una función `expect` nueva.** La memoria disponible.
- Firma: `expect fun availableProcessors(): Int` con su `actual` en cada *source set* (`Runtime` en JVM y Android,
  `NSProcessInfo` en iOS, `navigator.hardwareConcurrency` o 1 en JS/Wasm)
- Casos: en las cuatro plataformas de prueba devuelve al menos 1.

**08 🟢 `kotlin.time.Instant`.** Sin java.time.
- Firma: `fun minutesBetween(a: Tick, b: Tick): Long`
- Casos: dos ticks separados por 90 minutos; el orden inverso da negativo; corre en las cuatro plataformas.

**09 🟢 El libro vacío.** Bordes.
- Firma: pruebas de `OrderBook` sin órdenes y con una sola compra
- Casos: `bestBid()`/`bestAsk()` nulos; una venta que no cruza queda en espera y no genera ejecuciones.

**10 🟢 El P&L de una posición.** Ganancia y pérdida no realizadas.
- Firma: pruebas de `Position.unrealizedPnl` con precio igual, mayor y menor al costo
- Casos: 0, positivo y negativo; con cantidad 0, siempre 0.

**11 🟢 `describe(1.0)` en cada plataforma.** La diferencia de la lección.
- Firma: una prueba con `describe` de `1.0`, `0.1 + 0.2`, `1e21` y `Double.NaN`
- Casos: anota en un comentario qué escribe cada plataforma (corre `allTests`); arma la aserción con `platformName()`.

**12 🟢 Un `actual` con la API de Foundation.** iOS desde Kotlin.
- Firma: `expect fun deviceModel(): String` con `actual` en iOS usando `UIDevice.currentDevice.model` y un texto fijo en
  las demás
- Casos: en el simulador devuelve algo no vacío. Comenta cómo se ve un *import* de `platform.UIKit`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo se ve una función `suspend` desde Swift?** Medirlo en el *header*.
- Firma: una función `suspend fun latestPrice(symbol: String): Long` en `commonMain` y un framework (`binaries.framework`
  en `iosSimulatorArm64`) para mirar su *header* de Objective-C
- Casos: copia la firma generada en un comentario (un *completion handler* `(KotlinLong?, NSError?)`). Responde en un
  comentario qué cambia con `async`/`await` de Swift y por qué los errores de Kotlin no declarados con `@Throws` cierran
  la app.

**14 🟡 El libro con varias órdenes por precio.** FIFO dentro del nivel.
- Firma: pruebas de `OrderBook` con cuatro ventas al mismo precio y una compra que se come tres y media
- Casos: las ejecuciones respetan el orden de llegada; la cuarta queda con la mitad.

**15 🟡 El libro nunca queda cruzado.** Una propiedad con datos al azar.
- Firma: una prueba en común que envía 1 000 órdenes al azar (`Random(seed)`) y comprueba después de cada una que
  `bestBid < bestAsk` (cuando existen)
- Casos: tres semillas; la cantidad ejecutada de compras es igual a la de ventas.

**16 🟡 `Cents` y la aritmética que desborda.** `Long` en el borde.
- Firma: `Math.multiplyExact` no existe en común: escribe `fun Cents.timesExact(quantity: Long): Cents` que lanza al
  desbordar
- Casos: `Cents(Long.MAX_VALUE / 2).timesExact(3)` lanza; uno normal no.

**17 🟡 Una `sealed class` común.** Órdenes límite y de mercado.
- Firma: `sealed interface Order` con `Limit` y `Market` y un `when` exhaustivo que calcula el precio máximo a pagar
- Casos: las dos variantes; comenta qué ve Swift de esta jerarquía (no es un `enum` exhaustivo).

**18 🟡 Un `TimeSource` falso.** Probar el tiempo.
- Firma: `class ManualTime(start: Instant) : TimeSource` con `advance(duration: Duration)`
- Casos: `isStale(tick, time, maxAge)` con un tick viejo y uno nuevo; ningún `Clock.System` en la prueba.

**19 🟡 Velas en común.** De ticks a OHLC.
- Firma: `data class Candle(...)` y `fun candles(ticks: List<Tick>, minutes: Int): List<Candle>`
- Casos: tres intervalos con ticks desordenados; `low ≤ open, close ≤ high`; corre en las cuatro plataformas.

**20 🟡 🎤 ¿Por qué `BigDecimal` no compila en común?** Las opciones.
- Firma: un comentario con el error de mover `import java.math.BigDecimal` a `commonMain` (pruébalo y vuelve atrás) y
  una prueba de una alternativa (centavos `Long`, como `Cents`)
- Casos: la prueba muestra que `Cents` y `BigDecimal` (en `jvmTest`) dan lo mismo en diez operaciones. Responde en un
  comentario: centavos, una librería decimal multiplataforma o `expect class` con `actual` en cada plataforma, con sus
  costos.

**21 🟡 La jerarquía de *source sets*.** Un intermedio propio.
- Firma: agrega `macosArm64()` al build y una función en `appleMain` usada por iOS y macOS
- Casos: compila en los dos; explica qué es la jerarquía por defecto y cuándo armar una propia.

**22 🟡 Las zonas horarias en común.** Sin kotlinx-datetime.
- Firma: `fun utcDay(tick: Tick): Int` (días desde la época) solo con `kotlin.time`
- Casos: un tick a las 23:59 y otro a las 00:01 UTC caen en días distintos. Comenta por qué el día de mercado (Nueva
  York) necesita kotlinx-datetime (`shared`).

**23 🟡 Un `Map` ordenado sin `TreeMap`.** El libro por precio.
- Firma: `class SortedLevels<K : Comparable<K>, V>` con `put`, `first`, `removeFirst` sobre una lista con búsqueda
  binaria
- Casos: insertar en desorden y sacar en orden; claves repetidas reemplazan.

**24 🟡 `commonTest` que falla solo en una plataforma.** Detectarlo.
- Firma: una prueba que formatea `0.1 + 0.2` y compara con `"0.30000000000000004"`
- Casos: anota en qué plataformas pasa y en cuáles no; arréglala sin `if (platformName() == …)` (formateando tú).

**25 🟡 Strings y Unicode.** Lo que cambia por plataforma.
- Firma: pruebas de `"ñandú".uppercase()`, `"Straße".uppercase()` y `"İ".lowercase()`
- Casos: anota si alguna plataforma da otro resultado; comenta qué parte depende del *locale*.

**26 🟡 Un `expect object` con configuración.** Constantes por plataforma.
- Firma: `expect object PlatformDefaults { val maxBookLevels: Int }` con un valor menor en JS/Wasm
- Casos: la prueba lee el valor en cada plataforma; compara con una `interface` inyectada.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Dónde pondrías la validación de una transferencia?** Dominio común.
- Firma: `fun validateTransfer(from: String, to: String, amount: String, balance: Cents): List<String>` en `commonMain`
  (errores acumulados: cuenta inválida, misma cuenta, monto inválido, saldo insuficiente)
- Casos: cada error solo y todos juntos, en las cuatro plataformas. Responde en un comentario por qué conviene que la app
  y el backend usen la MISMA validación y qué no se puede compartir (mensajes localizados, reglas que cambian en el
  servidor).

**28 🟠 El motor de emparejamiento y las cancelaciones.** Más reglas.
- Firma: `fun cancel(id: Long): Boolean` en una copia de `OrderBook`
- Casos: cancelar una orden en espera la saca; cancelar una ejecutada devuelve `false`; el libro sigue sin cruzarse.

**29 🟠 Un framework para Swift con una API pensada para Swift.** Lo que conviene exportar.
- Firma: un archivo `iosMain/SwiftApi.kt` con funciones que devuelven tipos simples (no `Cents`, no genéricos) y un
  `@Throws(IllegalArgumentException::class)`
- Casos: genera el framework y copia en un comentario cómo se ven en el *header*; explica qué hace `@ObjCName`.

**30 🟠 Concurrencia en Kotlin/Native.** El modelo de memoria nuevo.
- Firma: una prueba en `iosTest` que actualiza un `AtomicLong` (de `kotlin.concurrent.atomics`, si tu versión lo trae
  como estable u `@OptIn`) desde varios hilos con `Worker` o corrutinas en `Dispatchers.Default`
- Casos: el total es exacto; comenta qué cambió con el modelo de memoria nuevo (ya no hace falta `freeze`).

**31 🟠 Medir cuánto tarda cada target.** Compilar solo lo que uses.
- Firma: mide con `--profile` o `--scan` el tiempo de `:kmp:allTests` frente a `:kmp:jvmTest`, en frío y en caliente
- Casos: una tabla en un comentario; explica por qué conviene una propiedad para apagar targets en el día a día.

**32 🟠 Un `actual typealias`.** Reusar una clase de la plataforma.
- Firma: `expect class AtomicCounter()` con `actual typealias AtomicCounter = java.util.concurrent.atomic.AtomicLong` en
  la JVM y una clase propia en las demás
- Casos: compila en las cuatro; explica por qué el `typealias` tiene que coincidir en miembros con el `expect`.

**33 🟠 🎤 ¿Qué cuesta mantener cuatro plataformas?** Un informe.
- Firma: un comentario con lo que encontraste en esta lección (diferencias de `Double`, *locale*, tiempos de build,
  APIs que faltan) y una prueba por cada diferencia
- Casos: al menos cuatro pruebas que documentan diferencias. Responde: cuándo vale KMP (lógica compartida grande, equipo
  chico) y cuándo no (app solo Android, UI muy nativa).

**34 🟠 Serialización común.** kotlinx-serialization en `commonMain`.
- Firma: agrega el plugin y `@Serializable` a `Tick` (con un serializador para `Cents` como texto `"100.12"`)
- Casos: ida y vuelta a JSON en las cuatro plataformas; un precio `100.123` falla al decodificar.

**35 🟠 Guardar y restaurar el libro.** Sin librerías.
- Firma: `fun OrderBook.snapshot(): String` (una orden en espera por línea: id, lado, precio, cantidad restante) y
  `fun restore(text: String): OrderBook`
- Casos: un libro con diez órdenes restaurado da las mismas ejecuciones ante la misma orden nueva, en las cuatro
  plataformas; una línea corrupta lanza con el número de línea.

**36 🟠 Pruebas en Android.** El target que falta.
- Firma: habilita las pruebas de host del target Android (`withHostTest {}` en el bloque `android`) y corre `commonTest`
  ahí
- Casos: las pruebas de la lección pasan también en Android (JVM de host); anota qué `platformName()` ve.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Una app de iOS mínima.** De Kotlin a SwiftUI.
- Firma: un proyecto de Xcode (o `swift` con un *package* que enlaza el framework) que muestra la lista de
  `portfolioRows` del dominio común
- Casos: compila y corre en el simulador; anota los pasos (framework, *embed*, `import Kmp`) y qué tipos llegaron
  incómodos a Swift.

**38 🔴 Un decimal multiplataforma propio.** Más allá de los centavos.
- Firma: `class Decimal(unscaled: Long, scale: Int)` con suma, multiplicación, división con `RoundingMode.HALF_EVEN` y
  `toString`
- Casos: compara contra `BigDecimal` en `jvmTest` con 10 000 operaciones al azar; los mismos resultados en las cuatro
  plataformas.

**39 🔴 El libro de órdenes como actor.** Corrutinas en común.
- Firma: el `OrderBook` detrás de un `Channel` (un solo escritor) con kotlinx-coroutines en `commonMain`
- Casos: 10 productores concurrentes no lo cruzan nunca, en JVM e iOS; compara con `02 · channels`.

**40 🔴 Publicar el dominio como librería.** `maven-publish` multiplataforma.
- Firma: publica `:kmp` en un repositorio local (`build/repo`) y consúmelo desde un proyecto aparte que solo declara la
  coordenada
- Casos: el proyecto aparte resuelve el artefacto correcto para JVM y JS; mira el archivo `.module` de Gradle y explica
  cómo elige la variante.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Dominio común en cuatro plataformas.** El dominio de los casos en `commonMain` con sus pruebas en `commonTest`.
- Firma: completa el dominio de los dos casos en `commonMain` (cuentas y transferencias del Banco con validación;
  ticks, velas, órdenes `sealed`, libro de órdenes, posiciones y portafolio del Mercado), con un `TimeSource` inyectado
  y sin `expect class`
- **Se verifica con:** las pruebas en verde en `jvm`, `iosSimulatorArm64`, `js` y `wasmJs` (`:kmp:allTests`), y una
  comprobación que falla si `commonMain` importa algo de `java.*` (una prueba que lee las fuentes o una tarea de Gradle
  enganchada a `check`).

[↑ Volver al índice](#índice)
