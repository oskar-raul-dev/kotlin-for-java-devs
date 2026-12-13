# Ejercicios: delegación de clase y de propiedades

<!-- toc -->
## Índice

- [Ejercicios: delegación de clase y de propiedades](#ejercicios-delegación-de-clase-y-de-propiedades)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `delegation` · **Dónde se resuelven:** `delegation/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../delegation/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 01-language test --tests '*.delegation.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎯 = prioritario** (ruta recomendada); el resto queda para después.
> **🎤** = pregunta típica de entrevista · **⚡** = miniproyecto que cierra la lección · `[1.4]` = versión de Kotlin en que es estable · `[2.4]` = estable desde 2.4.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Usa los tipos de la lección
> (`Ledger`, `SimpleLedger`, `Entry`, `AccountLimits`, `Account`), el `Money` de `basics`, el `AccountStatus` de `oop`
> y las `BankException` de `exceptions`. Las pruebas con hilos usan un `CountDownLatch` para arrancar todos juntos. El
> ⚡ es el 41.

**Prioritarios (🎯):** ninguno (la ruta corta cubre las 10 lecciones base). **Entrevista (🎤):** 01, 08, 14, 20, 27, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Delegar con `by` o heredar.** Un libro que cuenta movimientos.
- Firma: `class CountingLedger(inner: Ledger) : Ledger by inner` con `val posts: Int`
- Casos: `post` suma uno y reenvía; `balance` llega sin escribirlo. Escribe también la versión con herencia
  (`open class` + `override`) y explica en un comentario qué cambia: con `by` no se hereda la implementación, solo se
  reenvía, y la clase de adentro puede ser `final`.

**02 🟢 Sobrescribir una sola cosa.** Un libro de solo lectura.
- Firma: `class ReadOnlyLedger(inner: Ledger) : Ledger by inner`
- Casos: `post` y `postAll` lanzan `UnsupportedOperationException`; `balance` funciona. Compara con
  `Collections.unmodifiableList` de Java.

**03 🟢 `by lazy`.** Un catálogo de monedas que se carga al primer uso.
- Firma: `class CurrencyCatalog(load: () -> List<String>)` con `val codes: List<String> by lazy { … }` y `val loads: Int`
- Casos: crear el objeto no carga; dos accesos cargan una vez; `isInitialized()` sobre el `Lazy` (guárdalo en un
  `private val`) dice si ya se cargó.

**04 🟢 `Delegates.observable`.** Un saldo que avisa.
- Firma: `class WatchedBalance(onChange: (old: Money, new: Money) -> Unit)` con `var value: Money by Delegates.observable(Money.zero()) { … }`
- Casos: cada asignación avisa con el valor viejo y el nuevo, también si son iguales (`observable` no filtra).

**05 🟢 `Delegates.vetoable`.** Un límite de sobregiro que no baja de cero.
- Firma: `class OverdraftLimit` con `var cents: Long by Delegates.vetoable(0L) { _, _, new -> new >= 0 }`
- Casos: `-1` se ignora en silencio (el valor no cambia); `500` se acepta. Explica en un comentario por qué un
  rechazo silencioso puede esconder un error, y cuándo conviene lanzar en un `set` propio.

**06 🟢 `[1.4]` `by map`.** Una cuenta leída de un `Map`.
- Firma: `class AccountRow(row: Map<String, Any?>)` con `val id: String by row` y `val balanceCents: Long by row`
- Casos: lee los dos; una clave que falta → `NoSuchElementException` al leer, no al construir; un `String` donde se
  esperaba `Long` → `ClassCastException` al leer; un `Int` o un `Double` (`19.99`) se convierten sin error (el
  segundo, truncado). Explica en un comentario por qué (la lectura pasa por `Number`) y cómo lo evitarías.

**07 🟢 `by map` mutable.** Escribir de vuelta en el mapa.
- Firma: `class EditableRow(row: MutableMap<String, Any?>)` con `var memo: String by row`
- Casos: `row.memo = "x"` cambia el mapa; cambiar el mapa cambia lo que se lee.

**08 🟢 🎤 `lateinit` frente a `Delegates.notNull()`.** Cuál sirve para qué.
- Firma: `class ImportJob` con `lateinit var fileName: String` y `var lines: Int by Delegates.notNull()`
- Casos: leer cada una sin asignar lanza (anota el tipo de excepción de cada una); `::fileName.isInitialized`.
  Copia el error de `lateinit var lines: Int` y explica en un comentario por qué existe `notNull()`.

**09 🟢 `[1.4]` Delegar en otra propiedad.** Renombrar sin romper a los llamadores.
- Firma: `class Customer` con `var displayName: String` y `@Deprecated var name: String by this::displayName`
- Casos: escribir `name` cambia `displayName` y al revés; el aviso de deprecación aparece al usar `name`.

**10 🟢 `[2.4]` Campo de respaldo explícito.** Sin la pareja `_items`/`items`.
- Firma: `class PendingTransfers` con `val items: List<String> field = mutableListOf()` y `fun add(id: String)`
- Casos: `add` agrega; afuera `items` es `List`. Copia el error de llamar a `items.add` desde afuera. Escribe la versión
  de antes de 2.4 (con `_items`) y compáralas.

**11 🟢 Delegar en una interfaz de la stdlib.** Un `Map` con valores por defecto.
- Firma: `class RatesWithDefault(inner: Map<String, BigDecimal>, default: BigDecimal) : Map<String, BigDecimal> by inner`
  con `override fun get(key: String): BigDecimal`
- Casos: una clave que falta devuelve el valor por defecto; `containsKey`, `size` y `keys` se reenvían.

**12 🟢 `ReadOnlyProperty` con lambda.** Un delegado en una línea.
- Firma: `fun upper(source: () -> String) = ReadOnlyProperty<Any?, String> { _, _ -> source().uppercase() }`
- Casos: `val code by upper { raw }` devuelve el valor en mayúsculas y lo vuelve a calcular en cada acceso.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 La trampa de `this` en la delegación.** Que la auditoría no se escape por `postAll`.
- Firma: tu `AuditingLedger(inner: Ledger, audit: MutableList<String>) : Ledger by inner`
- Casos: una prueba que falla con solo `post` sobrescrito (lo que llega por `postAll` no se audita) y pasa al
  sobrescribir también `postAll`. Explica en un comentario por qué la herencia sí lo habría auditado (despacho
  virtual) y qué patrón de diseño se rompe así (*template method*).

**14 🟡 🎤 Un delegado propio de clase.** Un campo que guarda un texto recortado.
- Firma: `class Trimmed(private var value: String = "")` con `operator fun getValue` y `operator fun setValue`
- Casos: `memo = "  depósito  "` guarda `"depósito"`; funciona en dos propiedades de la misma clase sin mezclar
  valores (cada `by Trimmed()` es una instancia). Explica en un comentario qué genera el compilador: un campo
  `memo$delegate` y un getter que llama a `getValue(this, property)`.

**15 🟡 `ReadWriteProperty`.** El mismo delegado con la interfaz de la stdlib.
- Firma: `class Clamped(initial: Long, private val range: LongRange) : ReadWriteProperty<Any?, Long>`
- Casos: un valor fuera de rango se lleva al borde (`range.first`/`range.last`); `initial` fuera de rango →
  `IllegalArgumentException` al construir. Compara con `vetoable`, que rechaza en vez de recortar.

**16 🟡 `provideDelegate`.** Validar la clave al construir, no al leer.
- Firma: `fun <T> required(source: Map<String, T>): PropertyDelegateProvider<Any?, ReadOnlyProperty<Any?, T>>`
- Casos: una clase con `val currency by required(m)` falla en el constructor si falta `"currency"`; con la clave, el
  valor se lee. Una prueba que mida la diferencia con `by m` (que falla recién al leer).

**17 🟡 `lazy` que falla y se reintenta.** Una conexión que puede no estar.
- Firma: `class FxConnection(connect: () -> String)` con `val handle: String by lazy { connect() }`
- Casos: si `connect` lanza la primera vez, el segundo acceso vuelve a llamar a `connect` y queda guardado; cuenta las
  llamadas. Explica en un comentario qué esperaría un programador de Java que escribió el doble chequeo a mano.

**18 🟡 Modos de `lazy`.** `SYNCHRONIZED`, `PUBLICATION` y `NONE`, medidos.
- Firma: `fun countInitializations(mode: LazyThreadSafetyMode, threads: Int): Int`
- Casos: con 8 hilos que arrancan juntos y un cálculo que duerme 50 ms: `SYNCHRONIZED` → 1; `PUBLICATION` → puede
  ser más de 1, pero todos ven el mismo valor; `NONE` → sin garantías (no lo afirmes en la prueba, solo anótalo).

**19 🟡 Historial con `observable` y deshacer.** Volver al estado anterior.
- Firma: `class StatusHistory` con `var status: AccountStatus by Delegates.observable(OPEN) { … }` y `fun undo()`
- Casos: `undo` vuelve al estado anterior y no deja un registro nuevo del deshacer; `undo` sin historial →
  `IllegalStateException`. Usa un campo de respaldo explícito `[2.4]` para la pila.

**20 🟡 🎤 ¿Es seguro `by lazy` entre hilos?** Lo que cuesta.
- Firma: dos clases, una con `by lazy` y otra con `by lazy(LazyThreadSafetyMode.NONE)`, y una prueba con 8 hilos
- Casos: la primera calcula una vez; explica en un comentario qué lock usa (el propio `Lazy`, o el que se le pase:
  `lazy(lock) { }`), que después de inicializado ya no bloquea (lee un campo `@Volatile`), y cuándo `NONE` es
  correcto (Android, un solo hilo de UI).

**21 🟡 Delegar dos interfaces.** Un objeto que es libro y registro a la vez.
- Firma: `interface Audit { fun lines(): List<String> }`; `class AuditedBook(ledger: Ledger, audit: Audit) : Ledger by ledger, Audit by audit`
- Casos: los métodos de cada interfaz van a su delegado. Si las dos interfaces declararan el mismo método, copia el
  error que da el compilador y cómo se resuelve (sobrescribirlo).

**22 🟡 `toString`, `equals` y la delegación.** Lo que `by` no reenvía.
- Firma: `class LabeledLedger(inner: Ledger, val label: String) : Ledger by inner`
- Casos: `toString()` no es el de `inner`, y dos `LabeledLedger` sobre el mismo `inner` no son `==`; sobrescribe los
  que necesites. Explica en un comentario por qué los miembros de `Any` no se delegan (`CountingList` de `oop` también
  lo hace).

**23 🟡 Un delegado que se puede cambiar.** Lo que `SwitchableLedger` no hace.
- Firma: `class HotSwapLedger(initial: Ledger) : Ledger` con `fun swap(next: Ledger)`, reenviando a mano con un `@Volatile var`
- Casos: después de `swap`, todo va al nuevo. Una prueba que muestre que `class X(var l: Ledger) : Ledger by l` sigue
  yendo al primero. Explica en un comentario qué campo genera `by l`.

**24 🟡 Validación al construir con `require` y con delegados.** Dónde conviene cada una.
- Firma: `class TransferPolicy(source: Map<String, Any?>)` con `maxCents` y `dailyCount` validados
- Casos: con `init { require(…) }` sobre propiedades `by source`, la validación lee el mapa; con valores copiados en
  `val`, no. Mide cuál falla si el mapa cambia después de construir, y elige una para el Banco con el motivo.

**25 🟡 Delegados locales.** `by lazy` dentro de una función.
- Firma: `fun reconcile(statement: List<Money>, expensive: () -> Money): Money` con `val reference by lazy(expensive)`
- Casos: si el extracto está vacío, `expensive` no se llama; si no, se llama una vez aunque se use dos veces.

**26 🟡 `Delegates.notNull()` y el orden de inicialización.** El campo que se lee antes de tiempo.
- Firma: `abstract class Job { abstract val name: String; init { log(name) } }` y una subclase
- Casos: copia lo que pasa al leer en el `init` de la clase base una propiedad que la subclase inicializa (es `null`
  aunque el tipo diga que no). Explica en un comentario por qué `by lazy` en la subclase lo evita.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo se escribe un delegado de propiedad propio?** Uno que guarda en un almacén externo.
- Firma: `class Store { operator fun <T> get(key: String): T?; operator fun set(key: String, value: Any?) }` y
  `fun <T> Store.field(default: T): ReadWriteProperty<Any?, T>` con la clave = nombre de la propiedad
- Casos: dos objetos que usan el mismo `Store` comparten valores; el valor por defecto aparece hasta que se escribe.
  Responde la pregunta en un comentario: los dos operadores, el `KProperty` y qué genera el compilador.

**28 🟠 Delegados y reflexión.** Ver el delegado desde afuera.
- Firma: `fun delegateOf(obj: Any, property: KProperty1<*, *>): Any?` con `isAccessible = true` y `getDelegate`
- Casos: para `AccountLimits::daily` devuelve el objeto de `vetoable`; para una propiedad sin delegado, `null`. Hace
  falta `kotlin-reflect` en las pruebas: agrégalo solo a `testImplementation` y anótalo en `docs/Versions.md`.

**29 🟠 Un `lazy` propio.** El doble chequeo escrito a mano, en Kotlin.
- Firma: `class MyLazy<T>(init: () -> T) : Lazy<T>` con `@Volatile` y `synchronized`
- Casos: calcula una vez con 8 hilos; si `init` lanza, el siguiente intento vuelve a calcular; suelta la referencia a
  `init` después de calcular (para que no retenga lo que capturó). Compara con el código de `SynchronizedLazyImpl`.

**30 🟠 Registro de cambios por propiedad.** Un delegado que conoce al dueño.
- Firma: `class Audited<T>(initial: T) : ReadWriteProperty<HasLog, T>` con `interface HasLog { val log: MutableList<String> }`
- Casos: el delegado escribe en el `log` del objeto dueño (`thisRef`); usarlo en una clase que no es `HasLog` no
  compila (copia el error).

**31 🟠 🎤 Decorador en Java y en Kotlin.** El mismo decorador, línea por línea.
- Firma: un `ThrottledLedger` en Java (en un comentario o en un archivo `.java` de la lección `interop` cuando
  exista) y en Kotlin con `by`
- Casos: el de Kotlin rechaza más de N `post` por segundo con un reloj inyectado. Cuenta las líneas de cada uno y
  explica en un comentario qué pasa en cada versión cuando la interfaz `Ledger` gana un método nuevo.

**32 🟠 Banderas con tipos.** `provideDelegate` genérico.
- Firma: `inline fun <reified T> config(source: Map<String, String>): PropertyDelegateProvider<Any?, ReadOnlyProperty<Any?, T>>`
  para `Int`, `Long`, `Boolean`, `BigDecimal` y `Duration`
- Casos: cada tipo se convierte al construir; una conversión que falla nombra la propiedad y el texto; un tipo no
  soportado → `IllegalArgumentException` con el nombre del tipo.

**33 🟠 Propiedades derivadas que se invalidan.** Un `lazy` que se puede reiniciar.
- Firma: `class Resettable<T>(compute: () -> T)` con `operator fun getValue` y `fun reset()`
- Casos: un saldo derivado de los movimientos se calcula una vez, se invalida al agregar un movimiento y se recalcula
  al leer otra vez; seguro con 4 hilos que leen mientras uno agrega.

**34 🟠 `observable` con muchos oyentes.** El `PropertyChangeSupport` de Java, en Kotlin.
- Firma: `class Observable<T>(initial: T) : ReadWriteProperty<Any?, T>` con `fun subscribe(listener: (T, T) -> Unit): AutoCloseable`
- Casos: varios oyentes reciben cada cambio en orden; cerrar la suscripción la quita; un oyente que lanza no impide
  avisar a los demás (y la excepción se informa al final).

**35 🟠 Delegar en un objeto que se crea tarde.** `by lazy` como delegado de clase.
- Firma: `class LazyLedger(factory: () -> Ledger) : Ledger by …`
- Casos: copia el error de `: Ledger by lazy(factory)` (un `Lazy<Ledger>` no es un `Ledger`) y resuélvelo
  reenviando a un `val inner by lazy(factory)` a mano. Explica en un comentario por qué la delegación de clase necesita
  la instancia al construir.

**36 🟠 Una `value class` detrás de un delegado.** El costo del boxing.
- Firma: un delegado `ReadWriteProperty<Any?, Cents>` (el `Cents` de `inline`)
- Casos: con `javap`, compara el getter de una propiedad `Cents` normal (`long`) con el de una delegada. Explica en un
  comentario dónde se boxea y si importa.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Configuración por capas.** Variables de entorno sobre un archivo sobre valores por defecto.
- Firma: `class LayeredSettings(vararg layers: Map<String, String>)` con `fun <T> setting(parse: (String) -> T): PropertyDelegateProvider<…>`
- Casos: gana la primera capa que tiene la clave; una clave que no está en ninguna capa ni tiene default falla al
  construir; `describe()` lista cada propiedad con la capa de donde salió.

**38 🔴 Un delegado transaccional.** Cambios que se confirman o se descartan juntos.
- Firma: `class Tx { fun commit(); fun rollback() }` y `fun <T> Tx.field(initial: T): ReadWriteProperty<Any?, T>`
- Casos: dentro de la transacción se ve el valor nuevo; `rollback` vuelve todos los campos a su valor anterior;
  `commit` los fija; usar el campo fuera de una transacción abierta → `IllegalStateException`.

**39 🔴 Delegación de clase con un proxy de Java.** Lo que `by` hace en compilación y `Proxy` en runtime.
- Firma: `fun <T : Any> auditedProxy(iface: KClass<T>, target: T, audit: MutableList<String>): T` con `java.lang.reflect.Proxy`
- Casos: audita todos los métodos de `Ledger`, incluso `postAll`, porque el proxy intercepta en la interfaz (y aun
  así, las llamadas internas de `SimpleLedger` no pasan por él). Mide el costo de 1 000 000 de llamadas con proxy
  y con `by`.

**40 🔴 Delegados con estado en hilos.** Un contador por propiedad sin perder actualizaciones.
- Firma: `class AtomicCounter : ReadWriteProperty<Any?, Long>` y `fun <T> Any.update(property: KMutableProperty0<Long>, f: (Long) -> Long)`
- Casos: con `var n by AtomicCounter()`, `n++` desde 8 hilos PIERDE actualizaciones (es leer + escribir); con una
  operación atómica expuesta por el delegado, no. Explica en un comentario por qué un delegado no vuelve atómico un
  `++`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Configuración tipada con delegados.** Una clase `BankSettings` cuyas propiedades salen de un `Map` (o de las
variables de entorno) con `by setting<Int>("retries", default = 3)`.
- Firma: `class BankSettings(source: Map<String, String>, changes: MutableList<String>)` con propiedades `retries: Int`,
  `timeout: Duration`, `dailyLimit: Money`, `instantTransfers: Boolean`, y `fun <T> setting(key: String, default: T? = null, valid: (T) -> Boolean = { true })`
- Reglas: la conversión según el tipo; las propiedades `var` se validan con `vetoable` (un valor fuera de rango se
  rechaza y queda anotado); cada cambio aceptado deja una línea `"clave: viejo -> nuevo"` en `changes`.
- **Se verifica con:** pruebas de que una clave mal escrita falla **al construir** el objeto (`provideDelegate`) y no
  en el primer acceso, de que un valor fuera de rango se rechaza con `vetoable`, y de que el registro de cambios queda
  en orden.

[↑ Volver al índice](#índice)
