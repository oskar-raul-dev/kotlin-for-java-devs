# Ejercicios: lo de Kotlin 2.0 a 2.4

<!-- toc -->
## Índice

- [Ejercicios: lo de Kotlin 2.0 a 2.4](#ejercicios-lo-de-kotlin-20-a-24)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `kotlin2` · **Dónde se resuelven:** `kotlin2/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../kotlin2/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 01-language test --tests '*.kotlin2.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta recomendada); el resto queda para después.
> **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[2.2]` = versión de Kotlin en que es estable · `[rm 2.4]` = retirado en 2.4.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa los eventos de `json`
> (`MarketEvent`, `Trade`, `Quote`, `Halt`, `Tick`), el `Side` de `oop`, el `Money` de `basics` y los tipos de la
> lección. Las etiquetas se miden, no se copian: `scripts/version-probes.sh <nombre>` compila un ejemplo de una línea
> con cada `kotlinc` instalado (`VERSIONS="2.1.21 2.2.21"` para elegir y `VERBOSE=1` para ver el error). Para agregar
> una construcción, una línea más en el bloque `PROBES` del script. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (la ruta corta cubre las 10 lecciones base). **Entrevista (🎤):** 01, 08, 14, 20, 27, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué cambió con K2 y cómo se nota al migrar?** Un resumen con pruebas.
- Firma: cinco pruebas, una por cambio: smart cast con `||`, smart cast desde un `val` booleano, lambdas con
  `invokedynamic`, un aviso nuevo de K2 (ver `22-legacy-kotlin19/docs/k2-notes.md`) y un
  error de JSpecify que en 2.0 era aviso
- Casos: cada prueba pasa en 2.4; responde la pregunta en un comentario: K2 es otro compilador (otra inferencia, otro
  análisis de flujo), no una versión del mismo.

**02 🟢 `[2.2]` Guardas en `when`.** Clasificar órdenes.
- Firma: `fun classify(order: Order): String` (el `Order` de `oop`) con `is LimitOrder if …`
- Casos: una orden límite grande, una chica y una de mercado; una rama con guarda sin la rama sin guarda del mismo
  tipo no es exhaustiva (copia el error).

**03 🟢 `[2.2]` Guarda con `else if`.** Una cadena de condiciones.
- Firma: `fun tickLabel(tick: Tick): String` con `when (tick.price) { null -> …; else if tick.volume == null -> …; else -> … }`
- Casos: sin precio, sin volumen y completo. Mide con `scripts/version-probes.sh guard` en qué versión compila.

**04 🟢 `[2.2]` Plantillas con `$$`.** Un mensaje con precios en dólares.
- Firma: `fun priceLine(ticker: String, price: BigDecimal): String` que produce `ACME: $101.25`
- Casos: la salida exacta; escribe la versión de antes de 2.2 (`${'$'}`) y compáralas.

**05 🟢 `[2.4]` `Uuid`.** Una clave de idempotencia para cada transferencia.
- Firma: `fun newTransferKey(): Uuid` y `fun parseKey(text: String): Uuid?`
- Casos: dos claves nuevas son distintas; un texto inválido → `null` (`Uuid.parseOrNull`); la conversión de ida y
  vuelta con `java.util.UUID`.

**06 🟢 `[2.3]` `kotlin.time.Instant`.** La hora de un tick.
- Firma: `fun Tick.at(): Instant` y `fun Tick.utcMinuteOfDay(): Int`
- Casos: un tick de las 09:30 UTC da 570; la conversión a `java.time.Instant` da lo mismo. Explica en un comentario
  qué falta en la stdlib (zonas horarias: eso es `kotlinx-datetime`).

**07 🟢 `[2.3]` Un `Clock` inyectado.** Cotizaciones vencidas.
- Firma: `fun isExpired(quoteTs: Long, clock: Clock, ttl: Duration): Boolean`
- Casos: con un `Clock` propio que devuelve un instante fijo, justo en el borde, antes y después.

**08 🟢 🎤 ¿Por qué cambió el `toString()` de las lambdas?** Medido.
- Firma: una prueba que imprime el `toString()` de una lambda, de una con `@JvmSerializableLambda` y de una referencia
  a función (`::describe`)
- Casos: la primera contiene `$$Lambda`; anota las otras dos. Responde en un comentario: desde 2.0 las lambdas usan
  `invokedynamic` y `LambdaMetafactory` (como Java 8), así que no hay una clase por lambda.

**09 🟢 `[2.0]` `enumEntries`.** Un parser genérico de enums.
- Firma: `inline fun <reified E : Enum<E>> parseOrDefault(text: String, default: E): E`
- Casos: con `Side` y con `AccountStatus` de `oop`; un texto desconocido devuelve el `default`. Compara con
  `enumValueOf` (que lanza).

**10 🟢 `[2.2]` Hexadecimal.** Un número de cuenta en hex.
- Firma: `fun Long.toAccountHex(): String` con `HexFormat`
- Casos: `255L` → `"00000000000000ff"`; con un `HexFormat { upperCase = true }`; la vuelta con `hexToLong()`.

**11 🟢 `[2.2]` Base64.** El extracto como texto.
- Firma: `fun encodeStatement(lines: List<String>): String` y su inversa
- Casos: ida y vuelta; `Base64.UrlSafe` para un texto que va en una URL (sin `+` ni `/`).

**12 🟢 `[2.0]` Smart cast al supertipo común.** El ticker de dos tipos.
- Firma: `fun tradedOrQuoted(x: Any): String?` con `x is Trade || x is Quote`
- Casos: un `Trade`, una `Quote` y un `Halt`. Mide con `scripts/version-probes.sh smartcast-or` que en 1.9 no compila.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 `[2.0]` Smart casts de K2, uno por uno.** Los cuatro que mide el script.
- Firma: una función por caso (`||`, `val` booleano, propiedad de tipo función, variable asignada en una lambda
  `inline`)
- Casos: cada una compila en 2.4; con `VERSIONS="1.9.22 2.0.21" VERBOSE=1 scripts/version-probes.sh smartcast-or
  smartcast-bool-val smartcast-fun-property smartcast-inline-lambda`, copia el error de 1.9 de cada una.

**14 🟡 🎤 ¿Qué son los *context parameters* y qué reemplazaron?** Un registro de auditoría del Banco.
- Firma: `context(log: EventLog) fun transfer(from: String, to: String, amount: Money)`
- Casos: dentro de `with(log)` deja una línea; afuera no compila. Escribe el mismo código con *context receivers*
  (`context(EventLog)`) y copia el error de 2.4. Responde la pregunta en un comentario.

**15 🟡 `[2.4]` Campo de respaldo explícito.** Un libro de órdenes sin `_bids`.
- Firma: `class Book { val bids: List<LimitOrder> field = mutableListOf(); fun add(order: LimitOrder) }`
- Casos: `add` ordena por precio; afuera `bids` es `List`. Con `scripts/version-probes.sh explicit-backing-fields`,
  copia lo que pedía 2.3.

**16 🟡 `[2.3]` Exhaustividad por flujo de datos.** Un `when` que ya sabe lo que descartaste.
- Firma: `fun settle(event: MarketEvent): Money?` que sale temprano con `Halt`
- Casos: el `when` de después no lleva la rama `Halt` ni `else`; con `scripts/version-probes.sh
  when-dataflow-exhaustive`, copia el error de 2.2.

**17 🟡 `[2.1]` `@SubclassOptInRequired`.** Una interfaz del ledger que solo se implementa a propósito.
- Firma: tu `@RequiresOptIn annotation class UnsafeLedger` y `@SubclassOptInRequired(UnsafeLedger::class) interface Journal`
- Casos: usar `Journal` no pide nada; implementarla sin `@OptIn` no compila (copia el error: "requires opt-in to be
  implemented"). Compara con `@RequiresOptIn` en la interfaz entera.

**18 🟡 `[2.2]` `break` y `continue` en lambdas.** Recorrer ticks hasta el primero vacío.
- Firma: `fun volumeUntilGap(ticks: List<Tick>): Long` con `for` y `tick.volume?.let { … }`
- Casos: `continue` salta los ticks sin volumen dentro del `let`; `break` corta en el primer tick sin precio. Mide con
  `scripts/version-probes.sh non-local-break` que en 2.1 no compila.

**19 🟡 `[2.3]` Alias de tipo anidados.** Un alias dentro del libro.
- Firma: `class Market { typealias Ladder = Map<BigDecimal, Long>; fun ladder(): Ladder }`
- Casos: se usa como `Market.Ladder` desde afuera; copia el error de usar un parámetro de tipo de la clase en el
  alias (lección `generics`).

**20 🟡 🎤 Migrar de 1.9 a 2.4: qué revisar.** Un plan con pruebas.
- Firma: una prueba por punto de la lista: avisos nuevos (`!!` innecesario), `toString()` de lambdas, JSpecify como
  error, métodos `default` en interfaces `[2.2]`, `-language-version` que ya no se acepta
- Casos: cada prueba documenta en un comentario qué se rompe y cómo se arregla. Responde en un comentario el orden en
  que migrarías un proyecto real (primero el plugin de Gradle, después los avisos, después los cambios de
  comportamiento).

**21 🟡 `@OptIn` en cascada.** Propagar o consumir el opt-in.
- Firma: una función que usa la `PostingRule` de la lección marcada con `@LedgerInternals` (propaga) y otra con
  `@OptIn(LedgerInternals::class)` (consume)
- Casos: el llamador de la primera también necesita el opt-in; el de la segunda, no. Copia el error de implementar
  `PostingRule` sin opt-in.

**22 🟡 `[2.0]` `copy` y el constructor privado.** El aviso de `@ConsistentCopyVisibility`.
- Firma: `data class Cents private constructor(val value: Long)` con una fábrica
- Casos: copia el aviso de K2 sobre `copy()` que expone el constructor; con `@ConsistentCopyVisibility`, `copy()` se
  vuelve privado (copia el error de llamarlo desde afuera). Mide desde qué versión aparece con `scripts/version-probes.sh copy-visibility`.

**23 🟡 Lambdas serializables.** Cuándo hace falta una clase por lambda.
- Firma: una lambda que se guarda en un `ObjectOutputStream`
- Casos: sin `@JvmSerializableLambda` falla al serializar (copia la excepción); con la anotación, ida y vuelta.
  Explica en un comentario qué librerías de Java serializan lambdas (Spark, Flink) y por eso el cambio les importa.

**24 🟡 Instantes y duraciones.** Velas de un minuto con `kotlin.time`.
- Firma: `fun minuteBucket(ts: Long): Instant` y `fun gaps(ticks: List<Tick>, max: Duration): List<Pair<Instant, Instant>>`
- Casos: ticks a las 10:00:59 y 10:01:00 caen en velas distintas; un hueco de más de 5 minutos aparece. Usa los
  ticks de `data/ticks.json` y encuentra el hueco de `LUMA` del 29 de octubre.

**25 🟡 `Uuid` como clave en un mapa concurrente.** Idempotencia con hilos.
- Firma: `class ConcurrentRegistry` con `ConcurrentHashMap<Uuid, String>` y `fun register(key: Uuid, transfer: String): Boolean`
- Casos: 8 hilos con la misma clave: solo uno registra. Explica en un comentario por qué `Uuid` sirve de clave
  (`equals`/`hashCode` por valor).

**26 🟡 `[2.2]` Métodos `default` en interfaces.** Lo que ve Java.
- Firma: `interface Pricing { fun price(t: Trade): BigDecimal = t.price }`
- Casos: `Pricing::class.java.getMethod("price", Trade::class.java).isDefault` es `true` en 2.4; con `javap`, si
  existe `Pricing$DefaultImpls` (anota lo que encuentres). Compara con la lección `interop`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 K2 por dentro: FIR.** Por qué K2 infiere más.
- Firma: tres ejemplos donde K2 infiere un tipo que K1 no (smart casts del 13) y uno donde K2 rechaza algo que K1
  aceptaba (mide; por ejemplo, avisos nuevos)
- Casos: cada uno con su salida de 1.9.22 y 2.4.21 (`scripts/version-probes.sh` o `kotlinc` a mano). Responde en un
  comentario qué es FIR (el árbol intermedio de K2), por qué permite análisis de flujo más fino, y por qué K2 compila
  más rápido.

**28 🟠 Un catálogo de etiquetas medido.** Las de la lección, reproducidas.
- Firma: `fun probe(name: String): Map<String, String>` que corre `scripts/version-probes.sh <name>` con
  `ProcessBuilder` y lee la tabla
- Casos: para `guard`, `multi-dollar`, `uuid` y `when-dataflow-exhaustive`, la primera versión `ok` coincide con la
  etiqueta de la lección. La prueba se salta (`assumeTrue`) si SDKMAN no está instalado.

**29 🟠 `-language-version` en un compilador 2.x.** Hasta dónde llega hacia atrás.
- Firma: una prueba que corre `kotlinc` 2.4.21 con `-language-version 2.0`, `1.9` y `2.5`
- Casos: copia la salida de cada uno (aceptado, rechazado, experimental). Compara con lo medido en el tutorial `cli` y
  explica por qué el curso usa compiladores viejos de verdad para los tracks legacy.

**30 🟠 Metadata y compatibilidad.** Usar una librería compilada con una versión más nueva.
- Firma: una librería mínima compilada con `kotlinc` 2.4.21 y usada desde `kotlinc` 2.2.21 y 2.3.21
- Casos: 2.3 la lee y 2.2 da error (copia el mensaje); 2.4 usa una compilada con 1.9.22 sin problema. Explica la
  regla (un compilador lee la metadata de una versión más) y qué significa para publicar librerías.

**31 🟠 🎤 Context parameters o receptor de extensión.** Cuándo cada uno, con el Banco.
- Firma: la misma operación de ledger como extensión de `Transaction`, como función con `context(tx: Transaction)` y
  como función con un parámetro normal
- Casos: las tres funcionan; muestra cuál se puede llamar con `tx.post(…)`, cuál con `with(tx)` y cuál pasando `tx`.
  Responde en un comentario con la regla de la lección `dsl` y un caso donde el parámetro normal es la mejor opción.

**32 🟠 Guardas y exhaustividad juntas.** Un `when` que se mantiene solo.
- Firma: `fun route(event: MarketEvent): String` con guardas en las tres subclases y salida temprana con `Halt`
- Casos: agrega una subclase nueva a una jerarquía sellada propia y muestra qué `when` deja de compilar (el que no
  tiene `else`). Explica por qué evitar `else` en un `when` sobre `sealed`.

**33 🟠 `Instant` de Kotlin y de Java en la misma API.** Una frontera limpia.
- Firma: un servicio Kotlin que usa `kotlin.time.Instant` por dentro y expone `java.time.Instant` a Java
- Casos: las conversiones en el borde (`toJavaInstant`, `toKotlinInstant`); la precisión de nanosegundos se
  conserva; una prueba Java (lección `interop`) que lo usa.

**34 🟠 Lambdas e `invokedynamic` en el bytecode.** Contar clases.
- Firma: un archivo con diez lambdas compilado con 2.4.21 y con `-Xlambdas=class`
- Casos: con `javap -c`, cuenta los `invokedynamic` y las clases `$lambda`; mide el tamaño del jar en cada caso.
  Explica qué cambia para el arranque y para las herramientas que leen bytecode.

**35 🟠 `kotlin.concurrent.atomics` `[exp 2.4]`.** Un contador experimental.
- Firma: `@OptIn(ExperimentalAtomicApi::class) class Sequencer { fun next(): Long }` con `AtomicLong` de la stdlib
- Casos: 8 hilos, ningún número repetido. Copia el error sin el opt-in y explica qué significa usar una API
  experimental en código de producción.

**36 🟠 Advertencias de K2 en el repo.** Las de `k2-notes.md`, reproducidas.
- Firma: tres archivos pequeños que reproducen los tres avisos de la tabla de `k2-notes.md`
- Casos: compilan con 2.4.21 dando cada aviso (copia el texto) y sin avisos con 1.9.22 (`scripts/legacy.sh 19` o el
  `kotlinc` de SDKMAN). Explica cuál arreglarías y cuál suprimirías.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Una prueba que falla con la versión anterior.** Las etiquetas como regresión.
- Firma: un `Gradle` de prueba en `build/tmp` (o un `ProcessBuilder` con `kotlinc`) que compila cada ejemplo del ⚡
  con la versión anterior a su etiqueta
- Casos: cada ejemplo no compila con su versión anterior y sí con la suya; si alguno compila antes, la prueba falla
  y nombra la etiqueta equivocada.

**38 🔴 Migrar un archivo de 1.9 a 2.4.** De `22-legacy-kotlin19` a `01-language`.
- Firma: copia un archivo del track 19 a `kotlin2/practice/` y modernízalo con lo que trajo 2.x (guardas, smart casts
  nuevos, `entries`, `Uuid`, `Instant`)
- Casos: las mismas pruebas pasan antes y después; en un comentario, cada cambio con su etiqueta y por qué mejora el
  código. No toques el track 19 (sus versiones se estudian tal cual).

**39 🔴 Context parameters y genéricos.** Un contexto con tipo.
- Firma: `context(repo: Repository<T>) fun <T : Any> saveAll(items: List<T>)`
- Casos: con dos repositorios de tipos distintos en el contexto, se elige el del tipo correcto; copia el error cuando
  hay dos del mismo tipo (ambigüedad). Explica en un comentario qué limita a los context parameters frente a la
  inyección de dependencias.

**40 🔴 Kotlin 2.5 en `26-kotlin-next`.** Lo que viene.
- Firma: con el `kotlinc` 2.5 RC (si está en SDKMAN; si no, documenta cómo instalarlo sin tocar las versiones del
  repo), los ejemplos del ⚡ más uno de una novedad de 2.5
- Casos: los de 2.4 siguen compilando; la novedad no compila en 2.4. No cambies ninguna versión fijada del repo:
  `26-kotlin-next` queda fuera del composite hasta que 2.5 sea estable.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Catálogo ejecutable de 2.x.** Una prueba por construcción de 2.0 a 2.4, con su etiqueta en el nombre
(`2_2 when guards …`), y los mismos ejemplos como pruebas del script de versiones.
- Firma: `kotlin2/practice/Ex41CatalogTest.kt` con una prueba por construcción de la tabla de la lección (al menos
  12), y una línea en `PROBES` de `scripts/version-probes.sh` por cada una que el script no tenga
- Reglas: cada ejemplo usa los casos (Mercado o Banco); los nombres de las pruebas llevan la etiqueta medida.
- **Se verifica con:** `./gradlew test` en verde con 2.4.21 y `scripts/version-probes.sh` (con los ejemplos agregados)
  reproduciendo exactamente las etiquetas de la referencia, incluido que cada ejemplo **no** compila con la versión
  anterior a su etiqueta.

[↑ Volver al índice](#índice)
