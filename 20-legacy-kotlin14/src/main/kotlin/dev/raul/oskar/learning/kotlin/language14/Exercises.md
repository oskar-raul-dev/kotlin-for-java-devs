# Ejercicios: Kotlin 1.4, lo que no existía todavía

<!-- toc -->
## Índice

- [Ejercicios: Kotlin 1.4, lo que no existía todavía](#ejercicios-kotlin-14-lo-que-no-existía-todavía)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `language14` (track `20-legacy-kotlin14`, Kotlin 1.4.32, JDK 11) · **Dónde se resuelven:**
> `language14/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../language14/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.language14.practice.*'`
> o, desde la raíz, `./scripts/legacy.sh 14 test --tests '*.language14.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[1.5]` = versión de Kotlin en que es estable · `[dep 1.5]` = deprecado en 1.5.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Se escribe **como en 2020**: el
> compilador es el 1.4.32 real, así que lo moderno no compila (y eso es parte del ejercicio). Usa los tipos de la
> lección (`QuoteResult`, `Cents`, `Exchange`) y el paquete `cases` del track (`TICKERS`, `REFERENCE_PRICES`, `Tick`,
> `tickFeed`). Las etiquetas se miden con `scripts/version-probes.sh <nombre>` (`VERSIONS="1.4.31 1.5.31"` para elegir,
> `VERBOSE=1` para ver el error); SDKMAN trae `kotlinc` 1.4.31, que se comporta igual que 1.4.32 en lo que mide el
> script. No cambies ninguna versión del track: son el objeto de estudio. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué cambió en Kotlin desde 1.4?** Diez cosas, con prueba.
- Firma: una prueba por construcción que hoy usarías y en 1.4 no existe o no es estable: `sealed interface`,
  `value class`, `Result` como retorno, `lowercase()`, `Char.code`, `buildList`, `Duration`, `data object`, `entries`,
  `..<`
- Casos: para cada una, la forma de 1.4 pasando en el track y, en un comentario, el error (o aviso) que da la forma
  moderna en 1.4.32 copiado tal cual. Responde en un comentario cuál de las diez te parece la que más cambió el código.

**02 🟢 `toUpperCase()` y `toLowerCase()`.** Normalizar tickers de un archivo viejo.
- Firma: `fun normalizeAll(lines: List<String>): List<String>` con `toUpperCase()` y `trim()`
- Casos: `" acme"`, `"Nube "`, vacío. Mide con `scripts/version-probes.sh to-lower-case lowercase` en qué versión se
  depreca una y se estabiliza la otra, y anota la tabla en un comentario.

**03 🟢 `Char.toInt()` frente a `Char.code`.** Un dígito de control.
- Firma: `fun luhnDigit(digits: String): Int` (el algoritmo de Luhn, con `toInt() - '0'.toInt()`)
- Casos: `"7992739871"` → 3; un texto con letra → `IllegalArgumentException`. Comenta por qué `toInt()` en un `Char`
  era ambiguo (¿el código o el dígito?) y qué resolvieron `code` y `digitToInt()` `[1.5]`.

**04 🟢 `values()` en un enum.** Buscar un mercado por su código.
- Firma: `fun Exchange.Companion.parse(code: String): Exchange` que lanza si no existe
- Casos: `"XSOU"`, `"xsou"` (no distingue mayúsculas) y uno inexistente. Mide con una prueba que dos llamadas a
  `values()` devuelven arreglos distintos y comenta por qué `entries` `[1.9]` lo arregla.

**05 🟢 `inline class` experimental.** Cantidades de acciones.
- Firma: `inline class Shares(val count: Long)` con `operator fun plus` y `fun times(price: Cents): Cents`
- Casos: sumar, multiplicar 10 acciones por 101.25. Copia el aviso que da el compilador sin `@Suppress` y escribe en
  un comentario la versión de hoy (`@JvmInline value class`) con su etiqueta medida (`value-class`, `inline-class`).

**06 🟢 `sealed class` con hijas en el mismo archivo.** El resultado de una orden.
- Firma: `sealed class OrderResult` con `Filled`, `Rejected(reason)` y `object Pending`
- Casos: un `when` exhaustivo como **expresión**; un `when` como sentencia al que le falta una rama compila **sin
  aviso** en 1.4 (pruébalo y comenta qué pasa en 1.6 y 1.7, `sealed-when-statement`).

**07 🟢 🎤 ¿Por qué `toLowerCase()` ya no compila?** Una prueba y una explicación.
- Firma: `fun legacySlug(name: String): String` con `toLowerCase()` y `replace(' ', '-')`
- Casos: `"Acme Corp"` → `"acme-corp"`. Responde en un comentario: `toLowerCase()` dependía del `Locale` por defecto
  (el problema de la "i" turca), se deprecó en 1.5 a favor de `lowercase()` (que usa `Locale.ROOT`) y es error desde 2.1.

**08 🟢 `maxByOrNull` y `minByOrNull`, nuevos en 1.4.** El ticker más caro.
- Firma: `fun mostExpensive(prices: Map<String, BigDecimal>): String?`
- Casos: con `REFERENCE_PRICES` → `"KAPA"`; vacío → `null`. Copia el aviso que da `maxBy` en 1.4.32 y comenta por qué
  `maxBy` volvió en 1.7 con otro tipo de retorno (no nulo).

**09 🟢 `fun interface` `[1.4]`.** Reglas de validación de precios.
- Firma: `fun interface QuoteRule { fun check(q: QuoteResult.Found): String? }` y `fun validate(q, rules): List<String>`
- Casos: precio cero, ticker desconocido (fuera de `TICKERS`) y uno válido. Comenta qué había que escribir en 1.3
  (`object : QuoteRule { … }`).

**10 🟢 Coma final `[1.4]`.** Una lista de umbrales.
- Firma: `val defaultThresholds: Map<String, Cents>` declarado con coma final en cada línea, y una función con cuatro
  parámetros y coma final
- Casos: el mapa tiene los cinco tickers; comenta por qué la coma final achica los diffs.

**11 🟢 `readLine()` frente a `readln()`.** Leer cotizaciones por consola.
- Firma: `fun readQuotes(input: () -> String? = ::readLine): List<QuoteResult>` hasta `null` o línea vacía
- Casos: con una fuente falsa de tres líneas. Comenta qué hace `readln()` `[1.6]` distinto (lanza al final de la
  entrada) y por qué `readLine()` sigue existiendo.

**12 🟢 `jvmTarget` por defecto.** Medirlo.
- Firma: una prueba que llama a `classFileMajor` sobre una clase tuya y sobre `kotlin.Unit`
- Casos: tu clase da 50; anota lo que da `Unit` (la stdlib se compiló con su propio target). Comenta qué cambia en el
  bytecode con `jvmTarget = "1.8"` (no lo cambies en el build del track: hazlo en una copia en `build/tmp`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué cuidarías al tocar un servicio en Kotlin 1.4?** Una lista con pruebas.
- Firma: cinco pruebas, una por riesgo: `jvmTarget` 1.6, APIs experimentales con opt-in, deprecaciones que hoy son
  error, `inline class` experimental y librerías fijadas a su versión de 1.4
- Casos: cada prueba demuestra el riesgo en el track. Responde en un comentario en qué orden los atacarías antes de
  agregar una funcionalidad nueva.

**14 🟡 Una jerarquía en lugar de `Result`.** Parsear una línea del feed.
- Firma: `sealed class Parsed<out T>` con `Ok(value)` y `Err(message)`, y `fun <T, R> Parsed<T>.map(f: (T) -> R)`
- Casos: encadenar `parseQuote` → validar → convertir a `Tick`; un error en el medio corta la cadena. Copia el error de
  `fun f(): Result<Tick>` en 1.4.32.

**15 🟡 `runCatching` sí existía.** Dentro de una función, no como retorno.
- Firma: `fun safeParse(line: String): Cents?` con `runCatching { … }.getOrNull()`
- Casos: válido, inválido y vacío. Comenta qué permitía 1.4 con `Result` (usarlo localmente) y qué no (devolverlo),
  y por qué lo cambiaron en 1.5.

**16 🟡 `buildList` con dos opt-ins.** Una tabla de precios.
- Firma: `@OptIn(ExperimentalStdlibApi::class) fun table(ticks: List<Tick>): List<String>` con `buildList`
- Casos: encabezado + una fila por tick. Quita la opción `-Xopt-in=kotlin.RequiresOptIn` en una copia del build (en
  `build/tmp`) y copia el aviso nuevo; explica en un comentario los dos niveles de opt-in de la época.

**17 🟡 `kotlin.time.Duration` experimental.** Edad de una cotización.
- Firma: `@OptIn(ExperimentalTime::class) fun age(nowMillis: Long, tick: Tick): Duration`
- Casos: 90 s de diferencia. Comenta qué cambió en la API de `Duration` hasta su versión estable `[1.6]` (por ejemplo,
  `Duration.seconds(90)` frente a `90.seconds`), midiendo con `scripts/version-probes.sh duration`.

**18 🟡 `kotlin.io.path` en 1.4.** Leer un archivo de cotizaciones.
- Firma: una función que lee con `java.nio.file.Files.readAllLines` y otra con `kotlin.io.path.readLines`
- Casos: las dos devuelven lo mismo sobre un archivo temporal. Copia lo que pide 1.4.32 para la segunda (opt-in y
  dependencia `kotlin-stdlib-jdk7`) y su etiqueta medida (`path-api`).

**19 🟡 Inferencia nueva de 1.4.** Un caso que 1.3 no infería.
- Firma: `val rules = mapOf("positivo" to PriceRule { it > 0 }, "tope" to PriceRule { it < 1_000_000 })` y una
  función genérica con un lambda cuyo tipo se infiere del uso
- Casos: compila y funciona en 1.4. Comenta qué hacía el motor de inferencia viejo con conversiones SAM en `mapOf`.

**20 🟡 🎤 Lambdas de 1.4: una clase por lambda.** Medido.
- Firma: una prueba que cuenta cuántas clases `…$…` genera un archivo con tres lambdas (lee `build/classes`)
- Casos: tres lambdas → tres clases sintéticas (o las que midas). Responde en un comentario qué cambió en 2.0
  (`invokedynamic`, `…$$Lambda`) y qué herramientas de bytecode se rompen con eso.

**21 🟡 `ArrayDeque` de Kotlin `[1.4]`.** Media móvil.
- Firma: `class MovingAverage(n: Int) { fun add(price: BigDecimal): BigDecimal }` con `ArrayDeque`
- Casos: ventana de 3 sobre `tickFeed` de ACME; el resultado coincide con un cálculo con `windowed(3)`. Comenta por qué
  `removeFirst()` de Kotlin choca en JDK 21 con el de `SequencedCollection` (ver `01-language/collections`).

**22 🟡 `runningFold` y `scan` `[1.4]`.** P&L acumulado.
- Firma: `fun cumulativePnl(fills: List<Pair<Long, Cents>>): List<Cents>`
- Casos: compras y ventas de ACME; el último valor es el P&L total. Mide con `scripts/version-probes.sh running-fold`.

**23 🟡 Mezclar argumentos con nombre y posicionales `[1.4]`.** Construir alertas.
- Firma: `fun alertOf(ticker: String, threshold: Cents, above: Boolean, note: String)` llamada como
  `alertOf("ACME", threshold = Cents(10000), true, "apertura")`
- Casos: compila en 1.4 (no compilaba en 1.3). Comenta la regla: los posicionales después de uno con nombre solo si
  todos están en su posición.

**24 🟡 `object` con `toString()` a mano.** El `data object` de antes.
- Firma: `sealed class Feed` con `object Closed` y `data class Open(val since: Long)`
- Casos: `Closed.toString()` sin sobrescribir da `Feed$Closed@1a2b3c` (compruébalo con un regex); con `toString()` a
  mano da `"Closed"`. Comenta qué más hace `data object` `[1.9]` (`equals`/`hashCode` estables con serialización).

**25 🟡 Rangos sin `..<`.** Recorrer índices.
- Firma: `fun windows(prices: List<BigDecimal>, size: Int): List<List<BigDecimal>>` con `0 until n`
- Casos: tamaño 2 sobre cinco precios; tamaño mayor que la lista. Comenta por qué `..<` `[1.9]` y `until` producen el
  mismo bytecode.

**26 🟡 Opt-in a la carta.** Marcar tu propia API como experimental.
- Firma: `@RequiresOptIn(level = RequiresOptIn.Level.WARNING) annotation class ExperimentalQuotes` sobre una función
- Casos: llamarla sin opt-in da aviso; con `@OptIn` compila. Copia los dos mensajes de 1.4.32 y comenta qué cambió en
  1.7 (`RequiresOptIn` estable, `-opt-in` sin `X`).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué rompe más al subir desde 1.4?** Un inventario medido.
- Firma: corre `VERBOSE=1 scripts/migration-hops.sh` sobre los archivos de `language14` (y sobre tu ⚡) y lleva la
  salida a una tabla en un comentario de la prueba: por versión, cada aviso o error con su archivo
- Casos: cada uno clasificado (API deprecada que avisa, deprecación con error, cambio del JDK —el `addLast` de 1.7.21
  sobre JDK 21—, cambio de inferencia); explica por qué en 2.1.21 desaparecen los avisos (los tapan los errores).
  Responde la pregunta con la tabla.

**28 🟠 `inline class` en firmas: el *mangling*.** Lo que ve Java.
- Firma: una función pública `fun price(c: Cents): Cents` y una prueba que busca su nombre real por reflexión de Java
  (`javaClass.declaredMethods`)
- Casos: el nombre lleva un sufijo (`price-…`); anota el sufijo medido. Comenta por qué el esquema de *mangling*
  cambió en 1.4.30 y qué pasa al mezclar librerías compiladas con 1.4.0 y 1.4.30.

**29 🟠 `jvmTarget` 1.6 frente a 1.8.** Métodos `default`.
- Firma: una interfaz con un método con cuerpo, y `javap -c` (desde la prueba, con `ToolProvider`) sobre su clase
- Casos: con 1.6 el cuerpo vive en `Interfaz$DefaultImpls`; en una copia con `jvmTarget = "1.8"` y `-Xjvm-default=all`
  queda en la interfaz. Comenta qué ve una clase Java que implementa la interfaz en cada caso.

**30 🟠 `when` sin rama sobre un `sealed`.** Lo que mañana es error.
- Firma: tres `when` como sentencia sobre `QuoteResult`, a los que les falta una rama
- Casos: compilan en 1.4 sin aviso; mide con `scripts/version-probes.sh sealed-when-statement` en qué versión avisa y
  en cuál falla, y agrega `else`/las ramas para que el código sobreviva a la migración.

**31 🟠 Un `Money` como en 2020.** Sin `value class` ni `Result`.
- Firma: `data class Money14(val cents: Long, val currency: String)` con `plus`, `minus` y `allocate(parts: Int)`
  (prorrateo por mayor residuo, como en `01-language/basics`)
- Casos: 100.00 en 3 partes → 33.34, 33.33, 33.33; monedas distintas → excepción. Compara en un comentario con el
  `Money` de la base (qué no podías escribir en 1.4).

**32 🟠 Leer las *release notes* de 1.4 a 1.6.** Un mapa por versión.
- Firma: `docs`-estilo en un comentario de la prueba: para cada versión (1.4.20, 1.4.30, 1.5.0, 1.5.30, 1.6.0) tres
  cambios que afecten a la mini app de cotizaciones
- Casos: cada cambio con un ejemplo que compila en el track (o que no compila, con el error copiado).

**33 🟠 🎤 ¿Por qué el backend IR cambió el bytecode?** Medido con `javap`.
- Firma: compila la misma función con una lambda con `kotlinc` 1.4.31 con y sin `-Xuse-ir`, y con 1.5.31
- Casos: los nombres de las clases sintéticas y los métodos `$lambda` cambian; anota las diferencias. Responde en un
  comentario por qué eso rompe agentes, ofuscadores o *stack traces* guardados.

**34 🟠 Un `Flow` de cotizaciones con la API de 1.4.** Sin los operadores nuevos.
- Firma: `fun quotes(lines: List<String>): Flow<QuoteResult.Found>` con `flow { }`, `filterIsInstance` (si existe en
  1.4.3; si no, `filter` + cast) y `distinctUntilChangedBy`
- Casos: duplicados consecutivos se descartan. Anota qué operadores de la base no existen en 1.4.3.

**35 🟠 Serializar sin `kotlinx-serialization`.** El JSON de la época.
- Firma: `fun toJson(q: QuoteResult.Found): String` y `fun fromJson(text: String): QuoteResult.Found` a mano (regex o
  `org.json` si quieres agregar una dependencia de la época: anótala en el build y en `docs/Versions.md`)
- Casos: ida y vuelta de los cinco tickers. Comenta qué versión de `kotlinx-serialization` correspondía a 1.4 (1.0.x
  o 1.1.x) y por qué no la agregaste (o sí).

**36 🟠 Compatibilidad hacia atrás de la metadata.** Una librería de 1.4 desde 2.4.
- Firma: compila `Quotes.kt` con `kotlinc` 1.4.31 a un jar y úsalo desde un archivo compilado con `kotlinc` 2.4.21
- Casos: compila y corre (2.4 lee metadata vieja); el `inline class` se ve como `value class`. Anota lo que pase con
  `capitalize()` dentro del jar (ya compilado: no falla). Ver `22-legacy-kotlin19` lección `compat`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 La mini app completa, como en 2020.** Un servicio de cotizaciones sin dependencias.
- Firma: `QuoteService` que lee líneas, valida con `QuoteRule`, guarda el último precio por ticker en un
  `ConcurrentHashMap` y emite alertas por callback
- Casos: pruebas con `tickFeed`; concurrencia con 4 hilos publicando. Sin nada de 1.5 en adelante.

**38 🔴 El mismo código en 1.4 y en 2.4.** Fuente compartida.
- Firma: haz con tu `QuoteService` del 37 lo que `migration14/PortableQuotes.kt` hace con la mini app: un archivo
  que compila **sin avisos** con cada `kotlinc` de 1.4.31 a 2.4.21
- Casos: `scripts/migration-hops.sh` con todas las filas en 0 y 0; la lista de construcciones que tuviste que evitar,
  con el motivo. Comenta por qué este subconjunto es lo que usan las librerías que soportan varias versiones.

**39 🔴 Medir `jvmTarget` en dependencias.** Un inventario del classpath.
- Firma: `fun classpathTargets(): Map<String, Int>` que abre cada jar del `java.class.path` y lee la versión del primer
  `.class`
- Casos: la stdlib de 1.4.32, kotlinx-coroutines 1.4.3 y JUnit; anota los valores. Comenta qué pasa si una dependencia
  pide Java 11 y el track corriera en JDK 8.

**40 🔴 Un detector de construcciones `[1.5]+`.** Para revisar un PR que sube a 1.4.
- Firma: `fun modernConstructs(source: String): List<Pair<Int, String>>` (línea y construcción) que detecta con regex
  `lowercase(`, `.code`, `value class`, `sealed interface`, `buildList` sin opt-in, `..<`, `entries`
- Casos: un archivo con cinco construcciones modernas y otro limpio. Comenta los falsos positivos (comentarios,
  cadenas) y por qué compilar con el `kotlinc` real es mejor detector.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Inventario de lo que no existía.** Cada construcción de la referencia con etiqueta `[1.5]` o posterior, escrita
como se escribía en 1.4.
- Firma: `language14/practice/Ex41InventoryTest.kt` con una prueba por construcción (al menos 15: `value class`,
  `sealed interface`, `Result` como retorno, `lowercase`, `Char.code`, `digitToInt`, `buildList`, `Duration`,
  `readln`, `max()` no nulo, `data object`, `entries`, `..<`, `T & Any`, `kotlin.io.path`), cada una con su
  equivalente de 1.4
- Reglas: cada ejemplo usa el Mercado o el Banco; el nombre de la prueba lleva la etiqueta (`1_5 value class …`); la
  forma moderna de cada una va como línea en `PROBES` de `scripts/version-probes.sh` si el script no la tiene.
- **Se verifica con:** las pruebas del track en verde con Kotlin 1.4.32 en el contenedor `k14`
  (`./scripts/legacy.sh 14 test --tests '*.Ex41*'`), y `VERSIONS="1.4.31 2.4.21" scripts/version-probes.sh <nombres>`
  confirmando que la forma moderna de cada ejemplo no compila en 1.4 y sí en 2.4.

[↑ Volver al índice](#índice)
