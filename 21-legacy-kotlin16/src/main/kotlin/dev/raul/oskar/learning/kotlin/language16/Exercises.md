# Ejercicios: Kotlin 1.6 frente a 2.4

<!-- toc -->
## Índice

- [Ejercicios: Kotlin 1.6 frente a 2.4](#ejercicios-kotlin-16-frente-a-24)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `language16` (track `21-legacy-kotlin16`, Kotlin 1.6.21, JDK 17) · **Dónde se resuelven:**
> `language16/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../language16/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `./scripts/legacy.sh 16 test --tests '*.language16.practice.*'` o, en nativo,
> `cd 21-legacy-kotlin16 && sdk env && ./gradlew test --tests '*.language16.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[1.7]` = versión de Kotlin en que es estable · `[exp 1.6]` = experimental en 1.6.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Se escribe como en 2022, con el
> compilador 1.6.21 real (K1). Usa el dominio de la lección (`AccountId`, `Transfer`, `TransferError`, `validate`,
> `auditLine`, `Channel`) y el paquete `cases` del track (`Money`, `ACC_USD`, `ACC_EUR`, `ACC_OPS`). Las etiquetas se
> miden con `scripts/version-probes.sh <nombre>` (`VERSIONS="1.6.21 1.7.21"` para elegir, `VERBOSE=1` para ver el
> error) y los archivos completos con `scripts/migration-hops.sh`. No cambies ninguna versión del track. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué le falta a Kotlin 1.6 que usarías hoy?** Diez cosas, con prueba.
- Firma: una prueba por construcción de 1.7 en adelante, escrita como en 1.6: `min()` no nulo, `T & Any`, guion bajo en
  argumentos de tipo, `data object`, `entries`, `..<`, smart cast desde un `val` booleano, guardas en `when`, `Uuid`,
  *context parameters*
- Casos: para cada una, la forma de 1.6 pasando en el track y, en un comentario, el error de la forma moderna en 1.6.21
  copiado. Responde en un comentario cuáles te harían más falta en un servicio Spring.

**02 🟢 `minOrNull()` y `maxOrNull()`.** El saldo más alto y el más bajo.
- Firma: `fun extremes(balances: Map<AccountId, Money>): Pair<Money, Money>?`
- Casos: tres cuentas; vacío → `null`. Copia el error de `balances.values.min()` en 1.6.21 y mide con
  `scripts/version-probes.sh min-non-null`.

**03 🟢 `when` sin rama, otra vez.** El aviso de 1.6.
- Firma: un `when` como sentencia sobre `Channel` (enum) al que le falta `API`, **sin** `@Suppress`
- Casos: copia el aviso del build; arréglalo con la rama que falta y comprueba que desaparece. Comenta por qué en
  `auditLine` el código de la época lo suprimía.

**04 🟢 `value class` ya estable.** Un `TransferKey`.
- Firma: `@JvmInline value class TransferKey(val value: String)` con validación en `init` (no vacía, máximo 64)
- Casos: válida, vacía y larga. Compara con el `inline class` de `20-legacy-kotlin14/language14` (qué cambió en 1.5).

**05 🟢 `Result` como retorno.** Encadenar validaciones.
- Firma: `fun parseTransfer(line: String): Result<Transfer>` (CSV `from;to;amount;key`) con `runCatching` y `mapCatching`
- Casos: válida, cuenta inválida, monto no numérico. Comenta por qué esto no compilaba en 1.4.

**06 🟢 `buildList` y `buildMap` sin opt-in.** El extracto.
- Firma: `fun totalsByAccount(transfers: List<Transfer>): Map<AccountId, Money>` con `buildMap`
- Casos: dos transferencias desde la misma cuenta suman. Mide con `scripts/version-probes.sh build-list` y comenta
  qué hacía falta en 1.4.

**07 🟢 🎤 ¿Por qué tanto código sigue en 1.6?** Una respuesta con datos.
- Firma: una prueba que lee la versión de Kotlin y la de kotlinx-coroutines del classpath (por ejemplo,
  `KotlinVersion.CURRENT` y el `MANIFEST` del jar de coroutines)
- Casos: 1.6.21 y 1.6.4. Responde en un comentario: Spring Boot 2.7 fija Kotlin 1.6.21 y coroutines 1.6.4 en su
  gestión de dependencias, y subirlo a mano choca con ella; Boot 2.7 fue la línea larga antes del salto a `jakarta`.

**08 🟢 `Duration` estable.** La ventana de idempotencia.
- Firma: `fun isWithinWindow(firstMillis: Long, nowMillis: Long, window: Duration = IDEMPOTENCY_WINDOW): Boolean`
- Casos: 4 min 59 s → `true`, 5 min → borde (decide y documenta), 6 min → `false`.

**09 🟢 `readln()` `[1.6]`.** Una consola de transferencias.
- Firma: `fun readTransfer(input: () -> String = ::readln): Transfer`
- Casos: con una fuente falsa; una entrada vacía da error de validación. Comenta la diferencia con `readLine()`.

**10 🟢 `uppercase()` y `lowercase()`.** Normalizar canales.
- Firma: `fun parseChannel(text: String): Channel` que acepta mayúsculas y minúsculas, y lanza si no existe
- Casos: `"online"`, `"Api"`, `"x"`. Comenta qué `Locale` usa `uppercase()` y por qué eso arregló el problema de 1.4.

**11 🟢 `values()` en 1.6.** Recorrer canales.
- Firma: `fun channelsDescription(): String` con `Channel.values().joinToString()`
- Casos: `"BRANCH, ONLINE, API"`. Mide con `scripts/version-probes.sh entries` en qué versión aparece `entries`.

**12 🟢 `object` sin `data`.** Su `toString()`.
- Firma: pruebas sobre `TransferError.SameAccount.toString()` y `equals`
- Casos: el nombre lleva la clase y el hash (`objectName`); sobrescribe `toString()` en una copia y compara con lo que
  daría `data object` `[1.9]` (mídelo con `scripts/version-probes.sh data-object`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué se rompe al subir de 1.6 a 1.7?** Medido.
- Firma: `scripts/migration-hops.sh` con `VERSIONS="1.6.21 1.7.21"` sobre los archivos de `language16`
- Casos: el error del `when` de `auditLine` (el `@Suppress` no lo salva: compruébalo) y lo que más aparezca; responde
  en un comentario con la tabla y el arreglo de cada uno.

**14 🟡 `T & Any` experimental.** Un parámetro genérico no nulo.
- Firma: `fun <T> firstNonNull(values: List<T>): T & Any` (no compila sin opción en 1.6.21) y su versión de 1.6 con
  `T : Any` y `filterNotNull()`
- Casos: copia el error de la primera y la opción que pedía (`-language-version 1.7`, mídelo con
  `scripts/version-probes.sh definitely-non-null`); la segunda pasa en el track.

**15 🟡 El guion bajo en argumentos de tipo `[1.7]`.** Inferir solo uno.
- Firma: `fun <K, V> convert(m: Map<K, V>): Map<K, V>` llamada como en 1.6 (los dos tipos explícitos)
- Casos: copia el error de `convert<_, Money>(…)` en 1.6.21 (`underscore-type-arg`).

**16 🟡 Smart casts de K1.** Las formas largas.
- Firma: tres funciones escritas como exige K1: smart cast desde un `val` booleano (`describe`), con `x is A || x is B`
  y en una propiedad de tipo función nullable
- Casos: las tres pasan en el track; en un comentario, la versión K2 de cada una y la prueba de `version-probes.sh`
  que la mide (`smartcast-bool-val`, `smartcast-or`, `smartcast-fun-property`).

**17 🟡 *Context receivers* `[exp 1.6]`.** Un registro de auditoría.
- Firma: con `-Xcontext-receivers` en una **copia** del build (en `build/tmp`), `context(AuditLog) fun record(t: Transfer)`
- Casos: compila con la opción; copia el error sin ella. Comenta qué pasó con los *context receivers* después
  (`[rm 2.4]`, reemplazados por *context parameters*: `01-language/kotlin2`).

**18 🟡 `measureTime` experimental.** Cronometrar una validación.
- Firma: `@OptIn(ExperimentalTime::class) fun timeValidation(n: Int): Duration`
- Casos: 1 000 validaciones dan una duración positiva. Copia el aviso sin opt-in y mide con
  `scripts/version-probes.sh measure-time` en qué versión es estable.

**19 🟡 `Regex.matchAt` experimental.** Leer una cuenta en una posición.
- Firma: `@OptIn(ExperimentalStdlibApi::class) fun accountAt(line: String, index: Int): String?`
- Casos: una línea con la cuenta en la posición 5; en otra posición → `null`. Mide con `regex-match-at`.

**20 🟡 🎤 K1 y K2 eligen distinto.** Inferencia.
- Firma: un ejemplo (de la *K2 compiler migration guide* o propio) que compila en 1.6.21 y cambia de comportamiento o
  de tipo con 2.x, comprobado con `kotlinc` 1.6.21 y 2.4.21
- Casos: lo que imprime cada uno; responde en un comentario por qué K2 cambia la inferencia (otro frontend, FIR) y qué
  pruebas lo detectan.

**21 🟡 `sealed interface` con jerarquías cruzadas.** Errores de dos fuentes.
- Firma: `sealed interface BankError`, `sealed interface ValidationError : BankError` y que `TransferError.SameAccount`
  implemente las dos (en una copia)
- Casos: un `when` exhaustivo sobre cada interfaz. Comenta qué permitía `sealed interface` que `sealed class` no.

**22 🟡 La toolchain y el `jvmTarget`.** Medirlo.
- Firma: `classFileMajor` sobre una clase tuya y sobre una de la stdlib
- Casos: 61 la tuya (la toolchain 17 la fija); anota la de la stdlib. Comenta qué daba 1.6 sin toolchain (el defecto
  de 1.6 es 1.8: compruébalo en una copia del build sin `jvmToolchain`).

**23 🟡 Lambdas: clase o `invokedynamic`.** `-Xlambdas=indy`.
- Firma: en una copia del build, `-Xlambdas=indy`, y una prueba del `toString()` de `accountLength`
- Casos: con la opción, `…$$Lambda$…`; sin ella, `Function1<…>`. Comenta por qué 2.0 la hizo el defecto.

**24 🟡 `kotlin.io.path` en 1.6.** Dependencia aparte.
- Firma: leer un extracto con `kotlin.io.path.readLines`
- Casos: copia lo que pide 1.6.21 (`kotlin-stdlib-jdk7` u opt-in; mídelo con `path-api`) y anota desde qué versión basta
  `kotlin-stdlib`.

**25 🟡 `Duration` en la API pública.** Serializar la ventana.
- Firma: `fun windowToConfig(d: Duration): String` (ISO-8601, `toIsoString()`) y `fun configToWindow(s: String): Duration`
- Casos: ida y vuelta de 5 minutos; comenta qué funciones de `Duration` cambiaron de nombre antes de estabilizarse.

**26 🟡 Builder inference.** `buildList` con tipos sin anotar.
- Firma: `buildList { addAll(transfers.map { it.amount }) }` sin tipo explícito, y un caso donde 1.6 pide el tipo
- Casos: comenta qué cambió la "builder inference" en 1.6 (ya sin opción) y en 1.7; copia el error que encuentres.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo convivir con Spring Boot 2.7 sin subir Kotlin?** Un plan.
- Firma: un comentario con las versiones que fija Boot 2.7.18 para Kotlin (1.6.21), coroutines (1.6.4) y JUnit
  (5.8.2), y lo que pasa si se fuerza `kotlin.version` a 1.9 en una copia (compílala y anota lo que veas)
- Casos: responde en un comentario por qué conviene migrar Boot antes que Kotlin (lección `migration16`).

**28 🟠 `when` exhaustivo: la regla completa.** Expresión, sentencia, `sealed`, `enum`, `Boolean`.
- Firma: un `when` de cada tipo (sobre `sealed`, `enum`, `Boolean` y `Any`) como sentencia y como expresión, en 1.6.21
- Casos: una tabla en un comentario de cuáles avisan, cuáles fallan y cuáles nada; compárala con 1.7.21 (script).

**29 🟠 El salto 1.6 → 1.9.** Lo que gana el código.
- Firma: `Transfers.kt` modernizado a 1.9 en una copia (`data object`, `entries`, `..<`, `min()`), compilado con 1.9.22
- Casos: el script sin avisos en 1.9.22; la lista de cambios con su etiqueta. No toques el track.

**30 🟠 Metadata y librerías.** Una librería de 1.9 desde 1.6.
- Firma: compila `cases/Bank.kt` con `kotlinc` 1.9.22 a un jar y úsalo desde un archivo compilado con 1.6.21
- Casos: copia el error ("incompatible version of Kotlin", metadata 1.9); explica qué opción del compilador de 1.9 lo
  arregla (`-language-version 1.6`/`-api-version 1.6`, si la acepta: mídelo). Ver la lección `compat` del track 19.

**31 🟠 `Result` y excepciones de cancelación.** La trampa de `runCatching`.
- Firma: `suspend fun validateRemote(t: Transfer): Result<Transfer>` con `runCatching` sobre una llamada que se cancela
  (kotlinx-coroutines 1.6.4, `runTest`)
- Casos: el `runCatching` atrapa la `CancellationException` (demuéstralo) y la versión correcta la relanza. Ver
  `01-language/exceptions` y `02-coroutines/cancellation`.

**32 🟠 `runTest` de 1.6.** Lo nuevo de kotlinx-coroutines-test.
- Firma: un servicio de transferencias con un `delay` de red simulado, probado con `runTest` y
  `StandardTestDispatcher`
- Casos: el tiempo virtual avanza; compara con `runBlockingTest` de `20-legacy-kotlin14/coroutines14` (qué cambió en
  1.6.0: `runTest` reemplazó a `runBlockingTest`).

**33 🟠 🎤 ¿Por qué un track con el compilador real?** Medido.
- Firma: compila `Transfers.kt` con `kotlinc` 2.4.21 y `-language-version 1.6`
- Casos: copia el error (el compilador 2.4 no acepta versiones de lenguaje viejas); responde en un comentario por qué
  `-language-version` no reproduce K1 aunque lo aceptara.

**34 🟠 `@JvmRecord` en 1.6.** Con JDK 17.
- Firma: `@JvmRecord data class TransferRecord(val from: String, val to: String, val cents: Long)` y una prueba en Java
  (o con reflexión) que lo vea como `record`
- Casos: `TransferRecord::class.java.isRecord` es `true`; comenta qué opción hacía falta y en qué versión se estabilizó
  (`jvm-record`).

**35 🟠 Detectar construcciones 1.7+.** Para revisar un PR que se queda en 1.6.
- Firma: `fun post16Constructs(source: String): List<String>` con regex para `data object`, `entries`, `..<`, `min()`
  sin `OrNull`, `context(`, `when … if` (guardas)
- Casos: un archivo con cinco y uno limpio; compara con compilar con 1.6.21 de verdad.

**36 🟠 Una librería compartida entre la base y el track.** El subconjunto 1.6–2.4.
- Firma: `Bank.kt` del track compilado sin avisos con `kotlinc` 1.6.21 y 2.4.21 (script)
- Casos: todas las filas en 0 y 0 (ajusta lo que haga falta); la lista de lo que tuviste que evitar.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 El dominio de transferencias completo.** Como en 2022.
- Firma: un `TransferService` en memoria con idempotencia por clave (ventana de `IDEMPOTENCY_WINDOW`), límite por
  cuenta y libro de movimientos, todo en 1.6.21
- Casos: la misma clave dentro de la ventana devuelve el mismo resultado sin duplicar; fuera, procesa de nuevo;
  sin fondos, `InsufficientFunds`. Es el núcleo que `boot27` expone por HTTP.

**38 🔴 K1 frente a K2 en tu servicio.** Compilar con los dos.
- Firma: el `TransferService` del 37 compilado con 1.6.21 y con 2.4.21 (adaptando lo mínimo), con la misma prueba
  ejecutable (`main` que verifica)
- Casos: las verificaciones pasan con los dos; la lista de avisos nuevos de K2 y qué significa cada uno (como
  `22-legacy-kotlin19/docs/k2-notes.md`).

**39 🔴 Corrutinas 1.6.4 en hilos reales.** Transferencias concurrentes.
- Firma: el `TransferService` con un `Mutex` por cuenta (orden de bloqueo por `AccountId` para evitar *deadlocks*) y
  100 transferencias cruzadas concurrentes en `Dispatchers.Default`
- Casos: la suma de saldos se conserva; ninguna transferencia queda colgada (con `withTimeout`). Ver `02-coroutines/sync`.

**40 🔴 Inventario de una base de código 1.6.** Un informe.
- Firma: un script que recorre los `.kt` del track y produce un informe: construcciones experimentales usadas, `@Suppress`
  de avisos que serán error, `when` sin rama, APIs deprecadas (con `scripts/migration-hops.sh` y regex)
- Casos: el informe coincide con lo que hay en el track (al menos el `@Suppress` de `auditLine`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Inventario de 1.6.** Las construcciones `[1.7]` a `[2.4]` escritas como en 1.6.
- Firma: `language16/practice/Ex41InventoryTest.kt` con una prueba por construcción (al menos 15, del Banco o del
  Mercado), cada una con su equivalente de 1.6, y el nombre con la etiqueta (`1_7 min not null …`, `2_0 smart cast …`)
- Reglas: la forma moderna de cada una va como línea en `PROBES` de `scripts/version-probes.sh` si el script no la
  tiene; las que en 1.6 existían como experimentales (`T & Any`, `measureTime`, `matchAt`, *context receivers*) dicen
  qué opción u opt-in pedían.
- **Se verifica con:** las pruebas del track en verde con Kotlin 1.6.21 en `k16`
  (`./scripts/legacy.sh 16 test --tests '*.Ex41*'`), y `VERSIONS="1.6.21 2.4.21" scripts/version-probes.sh <nombres>`
  confirmando que cada forma moderna no compila en 1.6 (o pide su opción) y sí en 2.4.

[↑ Volver al índice](#índice)
