# Ejercicios: lo nuevo de Kotlin 2.5

<!-- toc -->
## Índice

- [Ejercicios: lo nuevo de Kotlin 2.5](#ejercicios-lo-nuevo-de-kotlin-25)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
<!-- /toc -->

> **Lección:** `kotlin25` · **Dónde se resuelven:** `kotlin25/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../kotlin25/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 26-kotlin-next test --tests '*.kotlin25.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista. Esta sección
> corre con **Kotlin 2.5.0** (fuera del composite; la base sigue en 2.4.21) y con las opciones experimentales de su
> `build.gradle.kts` (`-Xcompanion-blocks-and-extensions`, `-Xfull-value-classes`, opt-in de `ExperimentalStdlibApi` y
> `ExperimentalUnicodeApi`). Las etiquetas `[2.5]` (estable desde 2.5) y `[exp 2.5]` (experimental en 2.5) se miden con
> `scripts/version-probes.sh <nombre>` (instala el `kotlinc` 2.5.0 con SDKMAN). Usa lo de la lección (`Tick`,
> `describeByName`, `fractionOfTurn`, `ownerName`, `Money`, `OneCent`, `Quote`, `Lookup`, `Found`, `Unknown`, `watch`,
> `marketBanner`, `codePoints`, `utf16Size`). **Sin ⚡:** la lección es un radar; el trabajo que cierra es medir y
> sumar la columna 2.5 (ejercicio 40).

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo sigues la evolución de un lenguaje?** Una respuesta con fuentes.
- Firma: un comentario con las cuatro fuentes que usarías (notas de versión, KEEP, YouTrack, el blog) y una prueba que
  imprime `KotlinVersion.CURRENT`
- Casos: la versión es 2.5.0 o más. Responde: qué miras en un *changelog* (estable, experimental, deprecado), qué es un
  KEEP y por qué no subes la base el día del lanzamiento.

**02 🟢 [2.5] Desestructuración por nombre.** El orden no importa.
- Firma: `fun spreadOf(q: QuoteRow): Long` con `data class QuoteRow(val ticker: String, val bid: Long, val ask: Long)` y
  `(val ask, val bid) = q`
- Casos: `QuoteRow("ACME", 100, 102)` → 2; mide con `scripts/version-probes.sh name-destructuring` que 2.4.21 la rechaza.

**03 🟢 La trampa de la posición.** Lo que la por nombre arregla.
- Firma: la misma función con `val (ask, bid) = q` (por posición)
- Casos: devuelve un valor absurdo (resta el ticker… no compila: anota el error) o, con dos `Long` seguidos, el signo
  cambiado. Explica por qué la desestructuración por posición es frágil al reordenar propiedades.

**04 🟢 [2.5] `TAU`.** Una vuelta completa.
- Firma: `fun degreesToRadians(deg: Double): Double` con `TAU`
- Casos: 360 → `TAU`; 90 → `TAU / 4`; compara con `2 * PI`.

**05 🟢 [2.5] `KCallable.container`.** Quién declara qué.
- Firma: `fun declaringClasses(vararg callables: KCallable<*>): List<String?>`
- Casos: `Account::id` → "Account"; una función de nivel superior → la clase del archivo (anota su nombre); una
  función local → `null`.

**06 🟢 🎤 ¿Usarías una característica experimental en producción?** Una respuesta.
- Firma: una prueba que compila (o falla) un uso de `companion { }` y un comentario
- Casos: responde con los riesgos (cambia o desaparece, como los *context receivers*), cuándo sí (una librería
  interna aislada, con prueba que la fija) y cómo encerrarla detrás de una API tuya.

**07 🟢 [exp 2.5] Un bloque `companion`.** Constantes del tipo.
- Firma: `data class Ticker(val symbol: String) { companion { val Acme: Ticker get() = Ticker("ACME") } }`
- Casos: `Ticker.Acme`; quita la opción `-Xcompanion-blocks-and-extensions` del build en una copia y anota el error.

**08 🟢 [exp 2.5] Una extensión de `companion`.** Sobre un tipo ajeno.
- Firma: `companion fun Money.parse(text: String): Money` (por ejemplo `"12.34"` → `Money(1234)`)
- Casos: `Money.parse("12.34")`; un texto inválido lanza. Comenta qué hacía falta antes (un `companion object` en
  `Money` o una función suelta `parseMoney`).

**09 🟢 [exp 2.5] Clase `value` completa.** Igualdad sin identidad.
- Firma: `value class Range(val low: Long, val high: Long)` con `init { require(low <= high) }`
- Casos: `Range(1, 2) == Range(1, 2)`; `Range(3, 1)` lanza; no tiene `copy()` (anota el error).

**10 🟢 [exp 2.5] Objeto `value`.** "Sin datos" sin identidad.
- Firma: `sealed interface Fill; value class Partial(val qty: Long) : Fill; value object Empty : Fill`
- Casos: un `when` exhaustivo sobre `Fill` sin `else`; `Empty` como valor por defecto.

**11 🟢 [exp 2.5] `onTrue` y `onFalse`.** Registrar sin perder el resultado.
- Firma: `fun freeze(frozen: MutableSet<String>, id: String, audit: MutableList<String>): Boolean`
- Casos: la primera vez registra "congelada", la segunda "ya estaba"; el `Boolean` sale igual que `add`.

**12 🟢 [exp 2.5] `ifOrNull`.** Un valor o nada.
- Firma: `fun discount(vip: Boolean): Int?` con `ifOrNull`
- Casos: `true` → 10; `false` → `null` sin evaluar el bloque (cuéntalo con un contador).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 Clase `value` completa frente a `data class`.** Cuándo cada una.
- Firma: la misma `Quote` como `data class` y como `value class`, y una prueba con `===`, `copy`, `componentN`
- Casos: la `data class` tiene identidad (dos instancias iguales son distintas por referencia), `copy` y `component1`;
  la `value` no. Responde: qué promete una clase `value` (el valor es la identidad), qué gana la JVM con Valhalla y por
  qué no puedes sincronizar sobre ella.

**14 🟡 El bytecode de un bloque `companion`.** Estático de verdad.
- Firma: una prueba con `javap -p` (por `ToolProvider`, como en `06 · bytecode`) sobre `Money`
- Casos: `getZero` y `ofUnits` son `static` en `Money` y no hay clase `Money$Companion`; compáralo con un
  `companion object` con `@JvmStatic` (dos métodos: el estático y el de instancia en `Companion`).

**15 🟡 Llamar desde Java.** Lo que ve Java.
- Firma: una clase Java en `src/test/java` que use `Money.getZero()` y `Money.ofUnits(5)` (agrega el *source set* Java)
- Casos: compila sin `Money.Companion`; anota cómo se ve una extensión de `companion` desde Java.

**16 🟡 Una clase `value` abstracta.** La invariante en el padre.
- Firma: `sealed value class Interval protected constructor(start: Long, end: Long) { init { require(start <= end) } }` y
  `value class DayRange(val start: Long, val end: Long) : Interval(start, end)`
- Casos: un rango inválido lanza desde el padre; dos `DayRange` iguales son iguales.

**17 🟡 La igualdad estricta entre clases estructurales.** Un error que el compilador ve.
- Firma: compila con `-Xstrict-equality-for-structural-classes` una comparación `Money(1) == Quote(1, 1)`
- Casos: copia el diagnóstico ("always false"); sin la opción, anota qué dice 2.5.0.

**18 🟡 El chequeo de valor de retorno sin usar.** Estable en 2.5.
- Firma: una función `fun applyFee(m: Money): Money` llamada sin usar su resultado
- Casos: mide qué avisa 2.5.0 por defecto y con la propiedad de Gradle del chequeo (lee "New DSL properties for the
  unused return value checker" en las notas); anótalo. Comenta el error clásico de `BigDecimal.add` sin asignar.

**19 🟡 `@IntroducedAt`.** Sobrecargas por versión.
- Firma: una función con un parámetro opcional nuevo marcado `@IntroducedAt` (busca su uso exacto en las notas de 2.5)
- Casos: el bytecode tiene la sobrecarga vieja y la nueva (`javap`); explica qué problema de compatibilidad binaria
  resuelve en una librería.

**20 🟡 🎤 `Char` frente a punto de código.** Contar bien.
- Firma: `fun visibleLength(text: String): Int` con `codePoints`
- Casos: "ACME" → 4; "Pago 💸" → 6 (y `length` 7); una bandera (dos puntos de código) → anota qué cuenta y explica
  que un "grafema" es otra cosa. Responde: por qué `String.length` en Kotlin y Java cuenta unidades UTF-16.

**21 🟡 Truncar sin romper un emoji.** Un error real.
- Firma: `fun truncate(text: String, maxCodePoints: Int): String`
- Casos: cortar "💸💸💸" a 2 da dos emojis, no medio par sustituto (compara con `take(3)`).

**22 🟡 `CodePoint` y categorías.** Validar un ticker.
- Firma: `fun isValidTicker(s: String): Boolean` (solo letras mayúsculas ASCII, de 1 a 5) usando la API de `CodePoint`
- Casos: "ACME" sí; "acme", "AC ME" y "ÄCME" no. Anota qué propiedades de categoría trae `CodePoint` en 2.5.0.

**23 🟡 Medirlo tú.** Una construcción nueva en el script.
- Firma: una línea nueva en `PROBES` de `scripts/version-probes.sh` para `strict-equality` (con su opción de `kotlinc`
  en el tercer campo)
- Casos: la tabla con 2.3.21, 2.4.21 y 2.5.0; anota el resultado.

**24 🟡 `-language-version 2.5` en 2.4.21.** No es lo mismo.
- Firma: compila `describeByName` con el `kotlinc` 2.4.21 y `-language-version 2.5`
- Casos: anota el aviso ("experimental, no backwards compatibility guarantees") y si compila; compara con 2.5.0.
  Explica por qué no es Kotlin 2.5.

**25 🟡 Lo experimental de 2.4, en 2.5.** Qué cambió.
- Firma: corre `scripts/version-probes.sh` con `VERSIONS="2.4.21 2.5.0"` sobre las construcciones `[exp 2.4]` de
  `01 · kotlin2` (contratos, atómicos, `deleteRecursively`, `explicit-backing-fields`, `context-parameters`…)
- Casos: una tabla con las que siguen experimentales y las que se estabilizaron.

**26 🟡 Una API detrás de tu fachada.** Encerrar lo experimental.
- Firma: `object Unicode { fun length(s: String): Int }` que usa `codePoints` por dentro, con `@OptIn` solo ahí
- Casos: el resto del código no ve el opt-in; si la API cambia, se toca un archivo. Prueba con tres textos.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Subirías la base del curso a 2.5?** Un plan.
- Firma: una rama local (sin commitear) que cambia `kotlin("jvm")` a 2.5.0 en `01-language` y corre sus pruebas
- Casos: anota qué falla o avisa (deprecaciones, la igualdad estricta, librerías compiladas con 2.4). Responde qué
  pasos pide `CLAUDE.md` para un cambio de versión y por qué los tracks legacy no se tocan.

**28 🟠 Valor y colecciones.** `Quote` en un `HashSet`.
- Firma: un `HashSet<Quote>` con 10 000 cotizaciones repetidas
- Casos: el tamaño es el de las distintas; mide memoria y tiempo frente a la `data class` equivalente (calentamiento y
  repeticiones). Comenta qué cambiaría con Valhalla y qué no cambia hoy en la JVM 21.

**29 🟠 Desestructuración por nombre en lambdas y bucles.** Hasta dónde llega.
- Firma: `ticks.map { (val price, val ticker) -> … }` y `for ((val ticker, val price) in ticks)`
- Casos: mide con 2.5.0 qué formas compilan (anota los errores de las que no) y escribe la tabla.

**30 🟠 Migrar un `companion object`.** Antes y después.
- Firma: toma `Money.of`/`ofCents` de `01-language/basics/Money.kt` (cópialo aquí) y pásalo a un bloque `companion`
- Casos: las pruebas que copies pasan igual; el bytecode pierde `Money$Companion`; anota qué rompería a un consumidor
  Java que llamaba `Money.Companion.of(...)`.

**31 🟠 Reflexión con `container`.** Un mapper que sabe de dónde viene cada propiedad.
- Firma: `fun describe(props: List<KProperty1<*, *>>): Map<String, List<String>>` (clase → nombres)
- Casos: propiedades de `Account` y `Tick` mezcladas se agrupan bien; compara con el truco viejo de castear a
  `PropertyReference1Impl` (no lo uses: explica por qué era frágil).

**32 🟠 `CodePoint` en ida y vuelta.** Mayúsculas correctas.
- Firma: `fun upperFirst(text: String): String` que pone en mayúscula el primer punto de código
- Casos: "ñandú" → "Ñandú"; "💸pago" queda igual; compáralo con `replaceFirstChar { it.uppercase() }`.

**33 🟠 🎤 Compatibilidad binaria de una librería.** Lo que 2.5 trae para autores.
- Firma: una librería mínima compilada con 2.5.0 consumida desde un módulo compilado con 2.4.21 (dos builds aparte)
- Casos: anota qué funciona (Kotlin lee metadatos de una versión más nueva) y qué no (lo experimental). Responde: qué
  garantiza Kotlin entre versiones (compatibilidad hacia adelante de una versión) y para qué sirve `-api-version`.

**34 🟠 Objetos `value` frente a `data object`.** Diferencias medidas.
- Firma: `value object Unknown` y `data object Missing` lado a lado
- Casos: `toString`, `equals`, `hashCode`, `===` y el bytecode de cada uno; escribe la tabla.

**35 🟠 Una novedad de Kotlin/Wasm o JS.** Fuera de la JVM.
- Firma: con `11-multiplatform` (B7) o un proyecto aparte, prueba una novedad de 2.5 para Wasm (Wasm estable, el nuevo
  DSL de pruebas en navegador) con el plugin 2.5.0
- Casos: anota qué cambió respecto de 2.4.21 (tamaño del binario de una lambda `suspend`, configuración sin webpack).

**36 🟠 El plugin de *settings* nuevo.** Gradle.
- Firma: aplica el "Kotlin settings plugin" de 2.5 (lee las notas) en una copia de este proyecto
- Casos: qué configura y qué evita repetir; ¿tendría sentido en este monorepo de secciones independientes?

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un radar automático.** Las notas de versión contra el script.
- Firma: un script (Kotlin `.main.kts` o bash) que lista los encabezados de "What's new" de una versión y marca cuáles
  tienen una línea en `PROBES`
- Casos: con 2.5.0, la lista de novedades de lenguaje y stdlib sin medir; agrega las que falten.

**38 🔴 La matriz de versiones de una librería.** 2.3, 2.4 y 2.5.
- Firma: una librería con una clase `value` de una propiedad, un `sealed interface` y una función `inline`, compilada
  con 2.3.21, 2.4.21 y 2.5.0 y consumida desde cada una (9 combinaciones, como el ⚡ de `22 · compat`)
- Casos: la tabla de qué compila y qué corre; explica cada celda roja.

**39 🔴 Valhalla, de cerca.** Lo que se puede medir hoy.
- Firma: con un JDK de acceso temprano de Valhalla (si lo instalas aparte; nunca como JDK por defecto) compara la
  disposición en memoria de un `Array<Quote>` de clases `value` completas frente a la JVM 21
- Casos: anota si Kotlin 2.5.0 emite algo distinto para ese JDK (léelo en el blog de clases `value` completas); si no
  puedes instalarlo, escribe qué medirías y cómo.

**40 🔴 La columna 2.5 de la referencia.** El trabajo del radar.
- Firma: corre `scripts/version-probes.sh` completo con todas las versiones instaladas (2.5.0 incluida) y escribe la
  tabla en un `practice/Reference25.md` con las construcciones que cambiaron de estado entre 2.4.21 y 2.5.0
- Casos: cada fila con su estado en las dos versiones y la fuente (nota de versión o KEEP); las etiquetas de
  `01 · kotlin2` que habría que actualizar si la base subiera a 2.5.

[↑ Volver al índice](#índice)
