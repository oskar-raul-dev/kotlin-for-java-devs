# Ejercicios: Kotlin 1.9 frente a 2.4

<!-- toc -->
## Índice

- [Ejercicios: Kotlin 1.9 frente a 2.4](#ejercicios-kotlin-19-frente-a-24)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `language19` (track `22-legacy-kotlin19`, Kotlin 1.9.22, el último K1) · **Dónde se resuelven:**
> `language19/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../language19/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `cd 22-legacy-kotlin19 && ./gradlew test --tests '*.language19.practice.*'` o
> `./scripts/legacy.sh 19 test --tests '*.language19.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[2.2]` = versión de Kotlin en que es estable · `[rm 2.4]` = retirado en 2.4.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa el Mercado de la lección
> (`Ticker`, `MarketEvent`, `Id`) y escribe como lo exige K1. Las etiquetas se miden con
> `scripts/version-probes.sh <nombre>` y los archivos con `scripts/migration-hops.sh` (`VERSIONS="1.9.22 2.4.21"`).
> No cambies ninguna versión del track (`Legacy19SmokeTest` falla a propósito si deja de correr 1.9.22). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué tiene 1.9 que no tenía 1.6?** Diez cosas, con prueba.
- Firma: una prueba por construcción de 1.7 a 1.9, usada en el Mercado: `min()` no nulo, `T & Any`, guion bajo en
  argumentos de tipo, `..<`, `data object`, `entries`, `value class` genérica, `@JvmRecord`, `RequiresOptIn` estable,
  `Regex.matchAt`
- Casos: cada una pasa en el track. Responde en un comentario cuál habría ahorrado más código en `21-legacy-kotlin16`.

**02 🟢 `entries` frente a `values()`.** Medido.
- Firma: una prueba que compara `Ticker.entries` y `Ticker.values()`: tipo, identidad entre llamadas y mutabilidad
- Casos: `entries` es la misma `EnumEntries` en cada llamada (`===`); `values()` es un arreglo nuevo. Comenta qué cuesta.

**03 🟢 `data object` en una jerarquía.** `equals` y `toString`.
- Firma: pruebas de `MarketEvent.Halt`: `toString()`, `equals` y `hashCode`
- Casos: `"Halt"`; compara con un `object` común (escríbelo) y explica qué agrega `data`.

**04 🟢 `..<` y `until`.** El mismo rango.
- Firma: `fun windows(prices: List<BigDecimal>, size: Int): List<List<BigDecimal>>` con `..<`
- Casos: tamaño 2 sobre cinco precios; comprueba que `0..<n` y `0 until n` son iguales (`==`).

**05 🟢 `min()` no nulo `[1.7]`.** Con lista vacía.
- Firma: `fun lowestReference(): BigDecimal = Ticker.entries.map { it.reference }.min()`
- Casos: `NUBE`; una lista vacía lanza `NoSuchElementException`. Comenta qué devolvía en 1.4 y en 1.6.

**06 🟢 Guardas, a la K1.** La condición dentro de la rama.
- Firma: `fun size(event: MarketEvent): String` (bloque, normal, cotización ancha `ask - bid > 0.10`, detenido) sin
  guardas
- Casos: los cuatro; escribe en un comentario la versión con guardas `[2.2]` y mídela con `scripts/version-probes.sh guard`.

**07 🟢 🎤 ¿Qué cambia K2?** Una respuesta con pruebas.
- Firma: tres pruebas en el track que muestran límites de K1: smart cast desde un `val` booleano (`tradeValue`), `||`
  hacia el supertipo (`tickerOf`) y el `toString()` de una lambda (`Legacy19SmokeTest`)
- Casos: cada una pasa en K1. Responde en un comentario: K2 es otro *frontend* (FIR), con otro análisis de flujo, y
  genera lambdas con `invokedynamic`.

**08 🟢 `$` en plantillas.** Sin `$$`.
- Firma: `fun fixLine(ticker: Ticker, price: BigDecimal): String` que produce `"55=ACME|44=$101.25"`
- Casos: la salida exacta con `${'$'}`; mide `multi-dollar` con `scripts/version-probes.sh`.

**09 🟢 `T & Any`.** Un mapa sin nulos.
- Firma: `fun <K, V> compactValues(m: Map<K, V>): List<V & Any>`
- Casos: un mapa con valores nulos; el tipo del resultado no admite `null` (compruébalo asignando a `List<BigDecimal>`).

**10 🟢 `value class` genérica.** Ids tipados.
- Firma: `Id<Ticker>` e `Id<MarketEvent>` en una función `fun <T> label(id: Id<T>): String`
- Casos: los dos funcionan; comenta qué queda del parámetro de tipo en el bytecode (nada: borrado).

**11 🟢 `@JvmRecord`.** Un tick como record de Java.
- Firma: `@JvmRecord data class TickRecord(val ticker: String, val cents: Long)`
- Casos: `TickRecord::class.java.isRecord`; accesores `ticker()` vistos desde Java (reflexión).

**12 🟢 *Context receivers* experimentales.** Lo que ya no existe.
- Firma: en una copia del build con `-Xcontext-receivers`, `context(StringBuilder) fun log(e: MarketEvent)`
- Casos: compila con la opción en 1.9.22; mide `context-receivers` y `context-parameters` con `version-probes.sh` y
  comenta qué pasó en 2.4 (`[rm 2.4]`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué un track con el compilador real y no `-language-version`?** Medido.
- Firma: compila `Market19.kt` con `kotlinc` 2.4.21 y `-language-version 1.9`
- Casos: copia el error; responde en un comentario por qué, aunque lo aceptara, no reproduciría K1 (otro frontend,
  otras lambdas, otros avisos).

**14 🟡 Smart casts de K2, escritos para K1.** Cuatro casos.
- Firma: las cuatro formas de `01-language/kotlin2` (`||`, `val` booleano, propiedad de tipo función, variable
  asignada en una lambda `inline`), escritas para que compilen en 1.9.22
- Casos: cada una pasa en el track; en un comentario, la forma K2 y su prueba en `version-probes.sh`.

**15 🟡 Una interfaz común para el `||`.** Rediseñar en K1.
- Firma: `sealed interface HasTicker { val ticker: Ticker }` implementada por `Trade` y `Quote` (en una copia)
- Casos: con la interfaz, K1 resuelve `(event as? HasTicker)?.ticker`; comenta por qué en K2 el `||` alcanza sin
  rediseñar.

**16 🟡 `enumEntries<E>()` experimental.** Un parser genérico.
- Firma: `inline fun <reified E : Enum<E>> parseOr(text: String, default: E): E` con `enumValues<E>()` (1.9) y una
  versión con `enumEntries<E>()` y su opt-in
- Casos: con `Ticker`; mide `enum-entries-fun` y copia lo que pide 1.9.22.

**17 🟡 `Base64` y `HexFormat` experimentales.** La huella de un extracto.
- Firma: `@OptIn(ExperimentalEncodingApi::class) fun digest(text: String): String` (SHA-256 en Base64) y la versión
  hexadecimal con `@OptIn(ExperimentalStdlibApi::class)`
- Casos: un texto fijo da una huella fija; mide `base64` y `hex-format`.

**18 🟡 `kotlin.io.path.walk` experimental.** Recorrer un directorio de extractos.
- Firma: `@OptIn(ExperimentalPathApi::class) fun statements(root: Path): List<Path>`
- Casos: con un directorio temporal de tres archivos; mide `path-walk`.

**19 🟡 `break` dentro de lambdas.** Lo que 1.9 no permite.
- Firma: buscar el primer tick fuera de rango en un `forEach` sin `break` (con `run` y etiqueta, o con `firstOrNull`)
- Casos: copia el error de `break` dentro del `forEach` en 1.9.22 (`non-local-break`) y escribe la versión K1.

**20 🟡 🎤 ¿Qué rompe K2 en un proyecto real?** Con datos de este repo.
- Firma: lee `docs/k2-notes.md` y reproduce en el track los tres avisos (lección `k2migration`)
- Casos: responde en un comentario con lo medido: nada se rompió en A7; hubo avisos nuevos (que llegaron en 2.3, no en
  2.0) y un cambio de comportamiento (`toString()` de lambdas).

**21 🟡 `sealed` y exhaustividad.** Expresiones y sentencias.
- Firma: un `when` como sentencia sobre `MarketEvent` al que le falta `Halt`
- Casos: copia el error de 1.9.22; compara con lo que pasaba en 1.6 (aviso) y explica la exhaustividad por flujo de
  datos de 2.3 (`when-dataflow-exhaustive`).

**22 🟡 `Duration` y `measureTime`.** Estables en 1.9.
- Firma: `fun timeParse(lines: List<String>): Duration` con `measureTime`
- Casos: duración positiva; mide `measure-time` (en qué versión dejó de pedir opt-in).

**23 🟡 Lambdas como clases.** Contarlas.
- Firma: una prueba que cuenta las clases generadas para un archivo con tres lambdas en `build/classes`
- Casos: el número medido; compara con lo que da 2.4.21 (`kotlinc` y `ls`). Comenta `-Xlambdas=indy` en 1.9.

**24 🟡 `@JvmSerializableLambda`.** Ya existe en 1.9.22.
- Firma: una lambda con `@JvmSerializableLambda` y su `toString()`
- Casos: mide `jvm-serializable-lambda`; comenta para qué sirve en 2.x (volver a una clase por lambda).

**25 🟡 `Uuid` y `Instant`.** Lo que la stdlib de 1.9 no tiene.
- Firma: una clave de idempotencia con `java.util.UUID` y un instante con `java.time.Instant`
- Casos: escribe en un comentario la versión con `kotlin.uuid.Uuid` `[2.4]` y `kotlin.time.Instant` `[2.3]`; mide
  `uuid` e `instant-clock`.

**26 🟡 Opt-in para implementar.** `@SubclassOptInRequired`.
- Firma: una interfaz con `@SubclassOptInRequired` en 1.9.22
- Casos: copia lo que pasa (mide `subclass-opt-in`: en 1.9.22 da `ok`, en 2.0.21 `exp`; explica la rareza con la
  fuente).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo planificarías el paso a K2?** Un plan con pruebas.
- Firma: un comentario con los pasos de A7 (Gradle primero, después compilador y librerías, después dependencias) y
  una prueba de juguete por paso sobre el track
- Casos: responde en un comentario por qué cada subpaso corre todas las pruebas y qué te dice si una baja.

**28 🟠 El catálogo de `kotlin2` en el track.** Lo que no compila.
- Firma: para cada construcción de la tabla de `01-language/kotlin2`, una línea en un archivo que **no** se compila
  (`practice/modern.kt.txt`) y un script que lo compila con `kotlinc` 1.9.22 línea por línea
- Casos: cada línea falla; anota el error de cada una. Es el ensayo del ⚡.

**29 🟠 Inferencia de builders.** K1 frente a K2.
- Firma: un `buildMap` que K1 no infiere sin tipos explícitos y K2 sí (búscalo en la guía de migración a K2)
- Casos: la versión K1 compila en el track; la otra, compilada con 2.4.21, también. Si no encuentras uno, documenta los
  intentos.

**30 🟠 Resolución de sobrecargas.** Un cambio de K2.
- Firma: un caso de la *K2 compiler migration guide* sobre sobrecargas o propiedades Java/Kotlin con el mismo nombre,
  compilado con 1.9.22 y 2.4.21
- Casos: qué imprime cada uno (con `kotlin -cp`); comenta el riesgo en una migración.

**31 🟠 `when` con `else` muerto.** Avisos nuevos.
- Firma: un `when` exhaustivo con un `else` que sobra, compilado con 1.9.22 y 2.4.21
- Casos: qué avisa cada uno; comenta por qué K2 detecta más código muerto.

**32 🟠 *Context receivers* a *context parameters*.** La migración que 2.4 obliga.
- Firma: el `log` del 12 con *context receivers* (1.9 con opción) y con *context parameters* (2.4, en `01-language`)
- Casos: los dos producen la misma salida; comenta qué cambió de sintaxis y de semántica (nombre obligatorio).

**33 🟠 🎤 ¿Qué no te avisa el compilador al pasar a K2?** Cambios de comportamiento.
- Firma: tres pruebas en el track que dependen de cosas que K2 cambia sin aviso (el `toString()` de una lambda, el
  nombre de las clases sintéticas, uno que encuentres)
- Casos: cada una pasa en K1 y falla (o cambia) con 2.4.21 compilando la misma fuente. Responde en un comentario cómo
  protegerse.

**34 🟠 Un archivo que compila igual en K1 y K2.** Sin avisos.
- Firma: `Market19.kt` (o una copia) que compila sin avisos con 1.9.22 y 2.4.21 (script)
- Casos: todas las filas en 0; la lista de lo que evitaste.

**35 🟠 Kotlin/JVM 1.9 sobre JDK 21.** Lo que el JDK nuevo cambia.
- Firma: el `addLast`/`removeFirst` de `ArrayDeque` (JDK 21 `SequencedCollection`) compilado con 1.9.22 y 1.7.21
- Casos: qué avisa cada uno (script con `VERBOSE=1`); comenta por qué depende del JDK con el que corre el compilador.

**36 🟠 El track 19 en su contenedor.** Igual que en nativo.
- Firma: `./scripts/legacy.sh 19` y `cd 22-legacy-kotlin19 && ./gradlew test`, comparando salidas
- Casos: el mismo número de pruebas y la misma salida de `Main`; anota la versión del JDK de cada uno.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un detector de construcciones 2.x.** Para un PR que debe quedarse en 1.9.
- Firma: `fun post19Constructs(source: String): List<Pair<Int, String>>` con regex para guardas, `$$"`, `context(…)` con
  nombre, `Uuid`, `kotlin.time.Instant`, `break` en lambdas
- Casos: un archivo con seis y uno limpio; compara con compilar de verdad con 1.9.22.

**38 🔴 Una librería para 1.9 y 2.4.** Publicable.
- Firma: el Mercado de la lección como librería compilada con 2.4.21 y `-language-version`/`-api-version` lo más bajo
  que acepte, consumida desde 1.9.22
- Casos: qué combinación compila; copia los errores de las que no (ver `compat`).

**39 🔴 Medir el tiempo de compilación K1 frente a K2.** Con calentamiento.
- Firma: un script que compila el track con 1.9.22 y la misma fuente con 2.0.21 y 2.4.21, cinco veces cada uno
- Casos: una tabla con medianas; comenta qué dice JetBrains de K2 y qué mediste tú.

**40 🔴 Migrar el track a 2.4.** En una rama.
- Firma: una copia del track en Kotlin 2.4.21 (Gradle 9.9.1), en una rama propia, con un commit por subpaso como A7
- Casos: las 22 pruebas en verde en cada subpaso salvo las que fijan K1 a propósito (documenta cuáles y por qué); un
  registro como el de `k2-notes.md`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Lo de 2.x que 1.9 no compila.** El catálogo de `01 · kotlin2` corrido en el track.
- Firma: `language19/practice/Ex41CatalogTest.kt` con una prueba por construcción de 2.0 a 2.4 (al menos 12): cada una
  compila su ejemplo con `kotlinc` 1.9.22 (con `ProcessBuilder` sobre el `kotlinc` de SDKMAN o el de la distribución
  del compilador) y espera el error, y su equivalente escrito para 1.9 pasa como prueba normal
- Reglas: los ejemplos son los de `01-language/kotlin2` (Mercado o Banco); el nombre de cada prueba lleva la etiqueta
  (`2_2 guard fails in 1_9 …`); si `kotlinc` no está instalado, la prueba se salta con `assumeTrue`.
- **Se verifica con:** cada ejemplo de 2.x fallando al compilar en el track (la prueba que espera el error) y su
  versión 1.9 pasando, en `./scripts/legacy.sh 19 test --tests '*.Ex41*'` o en nativo.

[↑ Volver al índice](#índice)
