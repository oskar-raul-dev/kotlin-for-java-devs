# Ejercicios: genéricos

<!-- toc -->
## Índice

- [Ejercicios: genéricos](#ejercicios-genéricos)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `generics` · **Dónde se resuelven:** `generics/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../generics/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 01-language test --tests '*.generics.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta recomendada); el resto queda para después.
> **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[1.7]` = versión de Kotlin en que es estable.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Los eventos son los de `json`
> (`MarketEvent`, `Trade`, `Quote`, `Halt`) y las órdenes las de `oop` (`Order`, `LimitOrder`, `MarketOrder`, `Side`):
> impórtalos, no los copies. Lo que "no compila" se deja escrito en un comentario de la prueba, junto al caso que
> lo demuestra, con el mensaje del compilador. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (la ruta corta cubre las 10 lecciones base). **Entrevista (🎤):** 01, 13, 16, 27, 32, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 `out` en una fuente.** Un feed de precios que solo produce.
- Firma: `interface PriceFeed<out T> { fun latest(): T }` y `class FixedFeed<out T>(private val value: T) : PriceFeed<T>`
- Casos: un `FixedFeed<Trade>` se asigna a un `PriceFeed<MarketEvent>`; sin `out`, la misma asignación no compila
  (copia el error). Explica en un comentario por qué `fun publish(t: T)` no compila dentro de `PriceFeed<out T>` y
  cuál es el equivalente en Java (`? extends` en cada uso).

**02 🟢 `in` en un suscriptor.** Una alerta que solo consume.
- Firma: `fun interface Alert<in T> { fun fire(event: T): String }`
- Casos: un `Alert<MarketEvent>` que imprime el ticker se pasa a `fun watchQuotes(quotes: List<Quote>, alert: Alert<Quote>): List<String>`;
  al revés (`Alert<Quote>` donde se pide `Alert<MarketEvent>`) no compila.

**03 🟢 Una función genérica.** El último elemento o un valor por defecto.
- Firma: `fun <T> lastOr(items: List<T>, default: T): T`
- Casos: con `List<Trade>`; lista vacía → el default; con `List<String?>` y default `null` (T es `String?`).

**04 🟢 Cota superior.** Acotar un precio a una banda.
- Firma: `fun <T : Comparable<T>> clamp(value: T, low: T, high: T): T`
- Casos: con `Money` (debajo, adentro y arriba de la banda); con `Int`; `low > high` → `IllegalArgumentException`.

**05 🟢 `typealias` para funciones.** Nombres para tipos función largos.
- Firma: `typealias TickListener = (Tick) -> Unit` y `fun notifyAll(ticks: List<Tick>, listeners: List<TickListener>): Int`
- Casos: dos listeners reciben todos los ticks; devuelve el total de llamadas; una lambda escrita como `(Tick) -> Unit`
  se pasa sin conversión (es el mismo tipo).

**06 🟢 Proyección estrella.** Contar elementos sin saber de qué son.
- Firma: `fun totalSize(collections: List<Collection<*>>): Int`
- Casos: una lista de trades, un set de tickers y un mapa (sus `values`); lista vacía → 0. Explica en un comentario si
  `List<Collection<Any?>>` aceptaría los mismos argumentos (pista: `Collection` es covariante) y con qué tipo sí
  importa la diferencia (`MutableCollection<*>` frente a `MutableCollection<Any?>`).

**07 🟢 `reified` para preguntar el tipo.** ¿Este evento es de tal tipo?
- Firma: `inline fun <reified T : MarketEvent> MarketEvent.isA(): Boolean`
- Casos: un `Trade` es `isA<Trade>()` y no `isA<Quote>()`; todo evento es `isA<MarketEvent>()`.

**08 🟢 `[1.7]` `T & Any`.** Exigir un valor presente.
- Firma: `fun <T> requirePresent(value: T, name: String): T & Any`
- Casos: con `String?` no nulo devuelve `String` (asígnalo a un `val s: String`); con `null` → `IllegalArgumentException`
  con el nombre en el mensaje.

**09 🟢 Clase genérica con cota.** Una banda de precios.
- Firma: `data class Band<T : Comparable<T>>(val low: T, val high: T)` con `operator fun contains(value: T): Boolean`
- Casos: `Money.of("99.90") in Band(Money.of("99.50"), Money.of("100.50"))`; los bordes cuentan; `low > high` falla en `init`.

**10 🟢 El borrado, medido.** Lo que la JVM no sabe.
- Firma: `fun erasedEqual(a: List<*>, b: List<*>): Boolean` (compara `javaClass`)
- Casos: un `ArrayList<Trade>` y un `ArrayList<Quote>` → `true`; `listOf(acme)` (una lista de un elemento) y
  `arrayListOf(acme)` → `false`. Explica por qué `events is List<Trade>` no compila y escribe la alternativa
  (`all { it is Trade }`).

**11 🟢 `filterIsInstance`.** La versión de la stdlib de `only`.
- Firma: `fun quotesOf(events: List<MarketEvent>): List<Quote>` con `filterIsInstance`
- Casos: conserva el orden; sin cotizaciones → vacía. Explica en un comentario por qué `filterIsInstance<Quote>()` no
  necesita un `Class` (mira su declaración en la stdlib: `inline` y `reified`).

**12 🟢 `[1.7]` Argumentos con guion bajo.** Inferir uno y escribir el otro.
- Firma: `inline fun <K, reified V> Map<K, *>.firstOfType(): Pair<K, V>?`
- Casos: `mixed.firstOfType<_, Money>()` sobre un mapa con un `String`, un `Money` y un `null`; sin ningún `Money` →
  `null`. Escribe también la llamada con los dos tipos explícitos.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 Por qué `List` es covariante y `MutableList` no.** El agujero que la invarianza tapa.
- Firma: `fun addQuote(events: MutableList<MarketEvent>)` (agrega una `Quote`)
- Casos: con una `MutableList<MarketEvent>` funciona; explica con el código en un comentario qué pasaría si se pudiera
  pasar una `MutableList<Trade>` (lo que en Java pasa con los arreglos: reproduce la `ArrayStoreException` con un
  `Array<Trade>` visto como `Array<Any?>`); una `List<Trade>` sí se pasa a `fun count(events: List<MarketEvent>)`.

**14 🟡 Varianza en el uso, genérica.** Copiar entre listas de tipos relacionados.
- Firma: `fun <T> copyInto(from: List<out T>, to: MutableList<in T>): Int`
- Casos: de `List<Trade>` a `MutableList<MarketEvent>` y a `MutableList<Any>`; de `MutableList<Trade>` a
  `MutableList<Trade>`; explica qué infiere el compilador para `T` en cada caso.

**15 🟡 Varias cotas con `where`.** Los N mayores, que además se puedan serializar.
- Firma: `fun <T> topN(items: List<T>, n: Int): List<T> where T : Comparable<T>, T : java.io.Serializable`
- Casos: con `BigDecimal` y con `String`; `n` mayor que el tamaño; `n` negativo → `IllegalArgumentException`; con
  `Money` no compila (no es `Serializable`).

**16 🟡 🎤 `Nothing` y `out`.** Un resultado donde el fallo sirve para cualquier tipo.
- Firma: `sealed interface Outcome<out T>`, `data class Success<out T>(val value: T) : Outcome<T>`,
  `data class Failure(val reason: String) : Outcome<Nothing>` y `fun <T, R> Outcome<T>.map(f: (T) -> R): Outcome<R>`
- Casos: un solo `Failure` se asigna a `Outcome<Trade>` y a `Outcome<Money>`; `map` sobre un `Failure` no llama a `f`.
  Explica en un comentario por qué funciona: `Nothing` es subtipo de todo y `out` lleva esa relación al tipo genérico.

**17 🟡 `reified` y recursos.** Leer cualquier archivo JSON del classpath al tipo pedido.
- Firma: `inline fun <reified T> readJson(path: String): T` (con `lenientJson` de `json`)
- Casos: `readJson<List<Tick>>("/data/ticks.json")` da los mismos ticks que `loadTicks`; un recurso que no existe →
  `IllegalArgumentException` con la ruta; un JSON que no encaja → la excepción de kotlinx-serialization.

**18 🟡 `[1.6]` `typeOf` frente a `T::class`.** Lo que `reified` conserva.
- Firma: `inline fun <reified T> fullType(): String = typeOf<T>().toString()` y `inline fun <reified T : Any> rawType(): String`
- Casos: para `List<Tick>`, `fullType` incluye el argumento y `rawType` no; para `String?` el primero conserva el `?`.

**19 🟡 Repositorio genérico.** Un almacén en memoria con la clave que diga quien lo usa.
- Firma: `interface Repository<ID, E : Any> { fun save(e: E); fun find(id: ID): E?; fun all(): List<E> }` y
  `class InMemoryRepository<ID, E : Any>(private val idOf: (E) -> ID) : Repository<ID, E>`
- Casos: órdenes por `id`; guardar dos veces el mismo id reemplaza; `find` de un id que no está → `null`; `E : Any`
  impide un `Repository<String, Order?>` (explica por qué conviene).

**20 🟡 Más libro genérico.** Extiende el `OrderBook<O : Order>` de la lección.
- Firma: `fun <O : Order, R : Comparable<R>> OrderBook<O>.sortedBy(side: Side, selector: (O) -> R): List<O>` y
  `fun OrderBook<LimitOrder>.bestAsk(): Money?`
- Casos: ordenar compras por cantidad devuelve `LimitOrder` sin cast; `bestAsk` es el menor límite de venta; en un
  `OrderBook<Order>` la llamada a `bestAsk` no compila.

**21 🟡 `Comparator<in T>`.** Un comparador de eventos para ordenar trades.
- Firma: `fun <T> List<T>.sortedBoth(primary: Comparator<in T>, then: Comparator<in T>): List<T>`
- Casos: ordenar `List<Trade>` con un `Comparator<MarketEvent>` por `ts` y luego uno por `ticker`; empates resueltos
  por el segundo. Explica por qué la stdlib declara `sortedWith(comparator: Comparator<in T>)`.

**22 🟡 Una pila inmutable covariante.** `push` sin romper la varianza.
- Firma: `class Stack<out T> private constructor(…)` con `val top: T?`, `fun pop(): Stack<T>` y la extensión
  `fun <T> Stack<T>.push(x: T): Stack<T>`
- Casos: apilar una `Quote` en un `Stack<Trade>` da un `Stack<MarketEvent>` (el compilador sube `T`); la pila original
  no cambia; `pop` de la vacía → `NoSuchElementException`. Explica por qué `push` como miembro no compila con `out T`.

**23 🟡 `@UnsafeVariance`.** Preguntar si contiene, en una clase covariante.
- Firma: agrega a tu `Stack<out T>` del 22 `fun contains(x: @UnsafeVariance T): Boolean`
- Casos: busca un trade que está y uno que no. Explica en un comentario por qué es seguro aquí (no se guarda `x`) y
  dónde lo usa la stdlib (`List.contains`, `indexOf`).

**24 🟡 Fuente vacía de tipo `Nothing`.** Una sola instancia para todos.
- Firma: `object EmptySource : Source<Nothing>` (el `Source` de la lección)
- Casos: `EmptySource` se asigna a `Source<Trade>` y a `Source<Quote>`; `drain(EmptySource, handler)` → 0. Compara
  con `emptyList()` de la stdlib.

**25 🟡 Cotas de una extensión.** El último evento por ticker, sin perder el tipo.
- Firma: `fun <T : MarketEvent> List<T>.latestByTicker(): Map<String, T>`
- Casos: sobre `List<Trade>` devuelve `Map<String, Trade>` (sin cast); con `ts` empatados gana el último de la lista;
  lista vacía → mapa vacío.

**26 🟡 Genéricos desde Java.** Lo que Java ve de tus firmas.
- Firma: `fun takeEvents(events: List<MarketEvent>)`, `fun takeTrades(trades: List<Trade>)` y
  `fun takeExact(events: List<@JvmSuppressWildcards MarketEvent>)`
- Casos: con `::takeEvents.javaMethod!!.genericParameterTypes` comprueba que el primero es `List<? extends MarketEvent>`,
  que el segundo no lleva comodín (`Trade` es `final`) y que el tercero tampoco. Explica cuándo una API Java necesita
  `@JvmSuppressWildcards` (o `@JvmWildcard` en un retorno). Necesita `kotlin-reflect`; si no quieres agregarlo, usa
  `Class.forName("…practice.Ex26…Kt").methods`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 PECS en Kotlin.** Reescribe `Collections.max(Collection<? extends T>, Comparator<? super T>)`.
- Firma: `fun <T> maxOf(items: Collection<out T>, comparator: Comparator<in T>): T`
- Casos: el trade más caro de una `List<Trade>` con un `Comparator<MarketEvent>` por `ts` y uno de `Trade` por precio;
  colección vacía → `NoSuchElementException`. Explica *Producer Extends, Consumer Super* con `out`/`in`, y por qué en
  Kotlin muchas veces ni hace falta (la varianza ya está en `List` y `Comparator`).

**28 🟠 Registro de manejadores por tipo.** Un contenedor heterogéneo con claves de clase.
- Firma: `class EventRegistry` con `inline fun <reified T : MarketEvent> on(noinline handler: (T) -> Unit)` y
  `fun publish(event: MarketEvent): Int` (cuántos manejadores corrieron)
- Casos: un manejador de `Trade` recibe solo trades; dos manejadores del mismo tipo corren en orden de registro; un
  `Halt` sin manejadores → 0. Adentro, el mapa es `Map<KClass<*>, List<(Nothing) -> Unit>>` o similar: explica el cast
  que hace falta y por qué es seguro.

**29 🟠 Genéricos recursivos.** Builders con encadenamiento que no pierde el tipo.
- Firma: `abstract class OrderBuilder<B : OrderBuilder<B>>` con `fun ticker(t: String): B`, `fun quantity(q: Long): B`
  y `protected abstract fun self(): B`; `class LimitBuilder : OrderBuilder<LimitBuilder>` con `fun limit(m: Money): LimitBuilder` y `fun build(): LimitOrder`
- Casos: `LimitBuilder().ticker("ACME").quantity(10).limit(…)` compila (sin el truco, `quantity` devolvería el tipo
  base y `limit` no existiría); faltar un campo → `IllegalStateException`. Compara con `Comparable<T>` y `Enum<E : Enum<E>>`.

**30 🟠 Claves tipadas.** Configuración del Mercado sin casts en quien la lee.
- Firma: `class Key<T : Any>(val name: String)`, `class TypedSettings` con `operator fun <T : Any> set(key: Key<T>, value: T)` y `operator fun <T : Any> get(key: Key<T>): T?`
- Casos: `settings[MaxDepth] = 50` y `val d: Int? = settings[MaxDepth]`; `settings[MaxDepth] = "50"` no compila; dos
  claves con el mismo nombre y distinto tipo no se pisan (decide y prueba cómo).

**31 🟠 Tópicos con varianza.** Publicar a suscriptores de un supertipo.
- Firma: `class Topic<T>` con `fun subscribe(handler: Handler<T>): () -> Unit` (devuelve cómo desuscribirse) y `fun publish(event: T): Int`
- Casos: un `Topic<Trade>` acepta un `Handler<MarketEvent>` y un `Handler<Trade>`; después de desuscribirse no recibe
  más; publicar sin suscriptores → 0.

**32 🟠 🎤 Choque de firmas por el borrado.** Dos sobrecargas que la JVM ve iguales.
- Firma: `fun total(trades: List<Trade>): Long` (cantidades) y `fun total(quotes: List<Quote>): Long` (spreads en centavos)
- Casos: sin anotar, no compila ("platform declaration clash": copia el error y explica por qué); con
  `@JvmName("totalQuotes")` en una, las dos funcionan desde Kotlin con el mismo nombre. Cambia el retorno de la segunda
  a `BigDecimal` y quita la anotación: ahora compila (la firma de la JVM incluye el retorno). Explica por qué igual
  conviene el `@JvmName` y cómo se ve cada versión desde Java.

**33 🟠 🎤 Por qué `reified` exige `inline`.** Y qué pasa cuando se encadena.
- Firma: `inline fun <reified T : MarketEvent> countOf(events: List<MarketEvent>): Int` y una versión sin `inline`
  `fun <T : MarketEvent> countOf(events: List<MarketEvent>, type: KClass<T>): Int`
- Casos: las dos dan lo mismo; una función genérica normal `fun <T : MarketEvent> wrapper(e: List<MarketEvent>) = countOf<T>(e)`
  no compila (copia el error) y se arregla haciéndola también `inline` con `reified`. Explica qué hace el compilador en
  cada llamada y por qué desde Java no se puede llamar a la versión `reified`.

**34 🟠 Cargador con varianza en dos parámetros.** Una caché que acepta cargadores más generales.
- Firma: `fun interface Loader<in K, out V> { fun load(key: K): V }` y `class LoadingCache<K, V : Any>(loader: Loader<K, V>)` con `operator fun get(key: K): V`
- Casos: un `Loader<Any, Trade>` sirve para un `LoadingCache<String, MarketEvent>`; cada clave se carga una sola vez;
  un `Loader` que lanza no deja nada en la caché.

**35 🟠 `Either` con varianza.** Validar ticks acumulando el primer error.
- Firma: `sealed interface Either<out L, out R>`, `Left`, `Right`, `fun <L, R, T> Either<L, R>.flatMap(f: (R) -> Either<L, T>): Either<L, T>` (extensión) y `fun validate(tick: Tick): Either<String, Trade>`
- Casos: un tick sin precio → `Left`; uno completo → `Right(Trade)`; una cadena de `flatMap` se corta en el primer
  `Left`. Explica por qué `flatMap` como miembro necesitaría `@UnsafeVariance`.

**36 🟠 Top-K con un comparador contravariante.** Los K trades más grandes de un feed largo.
- Firma: `class TopK<T>(private val k: Int, private val comparator: Comparator<in T>)` con `fun offer(x: T)` y `fun snapshot(): List<T>` (de mayor a menor)
- Casos: con los ticks de `ticks.json` convertidos a trades y `k = 5`, coincide con `sortedWith(...).take(5)`; memoria
  acotada (nunca más de `k` elementos guardados: compruébalo); `k = 0` → `IllegalArgumentException`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Tipos fantasma.** Que el compilador impida sumar dólares con euros.
- Firma: `sealed interface CurrencyTag`, `object Usd : CurrencyTag`, `object Eur : CurrencyTag` y
  `@JvmInline value class Amount<C : CurrencyTag>(val cents: Long)` con `operator fun plus(other: Amount<C>): Amount<C>`
  (un parámetro fantasma, que no es el tipo del valor, ya compila antes de 1.8; envolver un `T` es `[1.8]`)
- Casos: `Amount<Usd>(100) + Amount<Usd>(50)` compila; `Amount<Usd>(100) + Amount<Eur>(50)` no (copia el error); una
  conversión `fun Amount<Usd>.toEur(rate: BigDecimal): Amount<Eur>`. Explica qué queda del tipo fantasma en runtime.

**38 🔴 Pipeline tipado.** Etapas que se componen solo si los tipos encajan.
- Firma: `fun interface Stage<in I, out O> { fun process(input: I): O? }` (`null` = se descarta) y
  `infix fun <I, M, O> Stage<I, M>.then(next: Stage<M, O>): Stage<I, O>`
- Casos: `Tick → Trade` (descarta los ticks sin precio) `then` `Trade → Money` (nocional); componer en el orden
  incorrecto no compila; un `Stage<MarketEvent, String>` sirve como segunda etapa de algo que produce `Trade`.

**39 🔴 *Type tokens* frente a `typeOf`.** El truco de Gson y Jackson, y por qué Kotlin no lo necesita.
- Firma: `abstract class TypeRef<T> { val type: java.lang.reflect.Type }` (leído de `javaClass.genericSuperclass`) y
  `fun <T> decodeWith(text: String, ref: TypeRef<T>): T`
- Casos: `object : TypeRef<List<Tick>>() {}` da `java.util.List<…Tick>`; decodificar `ticks.json` con él (usa
  `serializer(ref.type)` de kotlinx-serialization) da lo mismo que `decode<List<Tick>>`; crear `TypeRef<T>` dentro de
  una función genérica normal pierde el tipo (muéstralo). Explica qué resuelve `reified` + `typeOf`.

**40 🔴 Despacho por jerarquía.** El registro del 28, ahora respetando subtipos.
- Firma: `class HierarchicalRegistry` con `inline fun <reified T : MarketEvent> on(noinline handler: (T) -> Unit)` y
  `fun publish(event: MarketEvent): List<String>` (qué manejadores corrieron, en orden)
- Casos: un manejador de `MarketEvent` recibe todo; para un `Trade` corren primero los de `Trade` y luego los de
  `MarketEvent`; agregar un tipo nuevo a la jerarquía no obliga a tocar el registro; el despacho de 10 000 eventos no
  recorre todos los manejadores cada vez (cachea por clase concreta: pruébalo contando las búsquedas).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Colecciones persistentes covariantes.** `PersistentList<out T>` y `PersistentMap<K, out V>` inmutables con
compartición estructural: cada `plus` devuelve una versión nueva sin copiar todo.
- Firma: `sealed class PersistentList<out T> : Iterable<T>` con `val size: Int`, `operator fun get(index: Int): T` y
  las extensiones `fun <T> PersistentList<T>.plus(x: T): PersistentList<T>` y `fun <T> PersistentList<T>.set(index: Int, x: T): PersistentList<T>`;
  `class PersistentMap<K, out V>` con `operator fun get(key: K): V?`, `val size: Int` y las extensiones
  `fun <K, V> PersistentMap<K, V>.plus(entry: Pair<K, V>): PersistentMap<K, V>` y `fun <K, V> PersistentMap<K, V>.minus(key: K): PersistentMap<K, V>`;
  `persistentListOf(…)` y `persistentMapOf(…)`.
- Reglas: inmutables de verdad (sin `var` expuesto ni colecciones mutables compartidas); `plus` y `set` en
  O(log n) (por ejemplo, un árbol de bits o un trie de 32 ramas para la lista y un HAMT o un árbol balanceado para el
  mapa); `equals` y `hashCode` como los de `List` y `Map`.
- **Se verifica con:** una prueba diferencial contra `List`/`Map` de la stdlib (10 000 operaciones aleatorias con
  semilla fija, comparando después de cada una); una prueba de que una versión vieja no cambia después de un `plus`;
  y una que asigna un `PersistentList<Trade>` a un `PersistentList<MarketEvent>` (varianza) y explica en un comentario
  por qué la versión mutable no compilaría.

[↑ Volver al índice](#índice)
