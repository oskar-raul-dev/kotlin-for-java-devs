# Ejercicios: qué patrones desaparecen en Kotlin (gof)

<!-- toc -->
## Índice

- [Ejercicios: qué patrones desaparecen en Kotlin (gof)](#ejercicios-qué-patrones-desaparecen-en-kotlin-gof)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `gof` · **Dónde se resuelven:** `gof/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../gof/practice/ExNN<Nombre>Test.kt` (las versiones Java en `src/main/java/.../gof/practice/`) ·
> **Correr:** `./gradlew -p 07-design test --tests '*.gof.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa el caso de la sección (`cases`: `Money`, `Order`, `Side`, `Tick`) y lo de la lección (`CommissionRule`, `flat`,
> `percentOf`, `tiered`, `NamedCommission`, `OrderCommand`, `apply`, `describe`, `Ledger`, `InMemoryLedger`,
> `AuditedLedger`, `OrderTicket`, `Ticker`, `FeeSchedule`, `feeWith`, `audited`, `PriceFeed`, `alertsAbove` y las clases
> Java de `gof/java`). El Java del módulo compila con `-Xlint:all -Werror`: un aviso rompe el build. Cuando un ejercicio
> pide "las dos versiones", usa una prueba parametrizada contra las dos, como `GofTest`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 12, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué patrones desaparecen en Kotlin y por qué?** Una tabla con pruebas.
- Firma: un comentario con la tabla patrón → construcción de Kotlin (Singleton → `object`, Strategy → lambda, Decorator
  → `by`, Visitor → `sealed` + `when`, Builder → parámetros por defecto, Template method → función de orden superior,
  Iterator → `Sequence`/`iterator { }`, Observer → `Flow`) y una prueba por fila
- Casos: cada prueba usa la construcción y muestra que hace lo del patrón. Responde: no "desaparecen", los absorbe el
  lenguaje; la intención sigue y el código se achica.

**02 🟢 Otra Strategy.** Una regla nueva en una línea.
- Firma: `val minimumFee: CommissionRule` (el máximo entre 1.00 y el 0,1 % del nocional)
- Casos: orden chica → 1.00; orden grande → el porcentaje. Escribe la misma regla en Java como clase y cuenta líneas.

**03 🟢 `fun interface` desde Java.** Implementarla en las dos.
- Firma: una clase Java `CapCommission implements CommissionRule` con un tope
- Casos: se usa desde Kotlin igual que una lambda; una lambda de Kotlin se pasa a un método Java que recibe
  `CommissionRule`.

**04 🟢 Singleton con `object`.** Y su inicialización perezosa.
- Firma: un `object MarketCalendar` que cuenta cuántas veces se inicializa (un contador global en su `init`)
- Casos: nunca usado → 0; usado desde dos hilos a la vez → 1. Compara con `FeeScheduleJava` (inicialización ansiosa).

**05 🟢 🎤 ¿Es `object` un buen singleton?** Probarlo.
- Firma: una función que usa `FeeSchedule` directo y otra que recibe la tasa (`feeWith`)
- Casos: para probar la primera hay que cambiar el estado global y restaurarlo (y dos pruebas en paralelo se pisan);
  la segunda no. Responde en un comentario: `object` es seguro entre hilos y perezoso, pero es estado global;
  inyectarlo (o pasar una interfaz que el `object` implementa) lo hace reemplazable.

**06 🟢 Decorator con `by`.** Otro decorador.
- Firma: `class LimitedLedger(inner: Ledger, limit: Money) : Ledger by inner` que rechaza un `post` mayor al límite
- Casos: debajo del límite pasa; arriba lanza `IllegalArgumentException`; `balance` y `accounts` se reenvían solos.

**07 🟢 Builder fuera.** Valores por defecto.
- Firma: `data class PriceAlert(val symbol: String, val above: BigDecimal? = null, val below: BigDecimal? = null,
  val channel: String = "push")` con validación en `init` (al menos un umbral)
- Casos: tres formas de crearla con nombres; sin umbrales falla. Escribe el Builder Java equivalente y compara.

**08 🟢 Factory method en el `companion`.** Con nombre.
- Firma: `Side.parse(raw: String): Side` en una extensión del `companion`… (pista: `enum` no tiene `companion` por
  defecto: créalo en un tipo tuyo `OrderSide`)
- Casos: `"buy"`, `"B"`, `"Compra"` → `BUY`; algo raro lanza con mensaje.

**09 🟢 Template method como función.** Medir tiempo.
- Firma: `inline fun <T> timed(label: String, log: MutableList<String>, block: () -> T): T`
- Casos: registra el nombre y una duración; si el bloque lanza, registra el fallo y relanza (como `audited`).

**10 🟢 Iterator sin clase.** `iterator { }` y `sequence { }`.
- Firma: `fun ticks(start: BigDecimal, step: BigDecimal): Sequence<BigDecimal>` infinita con `sequence { yield(…) }`
- Casos: `take(5)`; nunca se calcula más de lo que se pide (cuéntalo). Compara con una clase `Iterator` de Java.

**11 🟢 Visitor: otra operación.** Sin tocar las clases.
- Firma: `fun OrderCommand.isRisky(): Boolean` (una `Place` con nocional > 100 000 o una `Amend` cualquiera)
- Casos: cada tipo de comando. En Java, esto sería una clase `RiskVisitor` completa: escríbela y compara.

**12 🟢 🎤 ¿Cómo se escribe un Visitor en Kotlin?** Una respuesta.
- Firma: un comentario y una prueba que agrega un comando nuevo `OrderCommand.Suspend` a una copia de la jerarquía
- Casos: el compilador marca cada `when` que falta cubrir (anota los errores). Responde: `sealed` + `when` exhaustivo,
  sin `accept` ni doble despacho; agregar operaciones es barato, agregar tipos obliga a tocar cada `when` (el problema
  de la expresión).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 Command con deshacer.** Comandos como datos.
- Firma: `fun OrderCommand.inverse(before: Map<Long, Order>): OrderCommand?` y una pila de deshacer
- Casos: `Place` se deshace con `Cancel`; `Amend` con otro `Amend` al precio anterior; `Cancel` con `Place` de la orden
  guardada; deshacer tres veces vuelve al libro vacío.

**14 🟡 Chain of responsibility con funciones.** Validaciones en cadena.
- Firma: `typealias OrderCheck = (Order) -> String?` y `fun chain(vararg checks: OrderCheck): OrderCheck` que devuelve el
  primer error
- Casos: tres chequeos; el orden importa (prueba dos órdenes distintas). Compara con la versión Java con `setNext`.

**15 🟡 Observer con `SharedFlow`.** Varios suscriptores.
- Firma: un `PriceBus` con `MutableSharedFlow<Tick>(replay = 0)` y dos suscriptores (alertas y velas)
- Casos: los dos reciben todos los ticks publicados después de suscribirse; con `StateFlow` uno lento se pierde ticks
  intermedios (conflación): demuéstralo.

**16 🟡 Adapter con extensión.** Sin clase envoltorio.
- Firma: una "librería Java" con `LegacyQuote(double bid, double ask)` y una extensión `fun LegacyQuote.toTick(symbol):
  Tick`
- Casos: conversión correcta; compara con un `QuoteAdapter` de Java. ¿Cuándo sí hace falta una clase adaptadora?
  (cuando hay que implementar una interfaz).

**17 🟡 Proxy con delegación.** Caché de tasas.
- Firma: `interface FxRates { fun rate(from: String, to: String): BigDecimal }` y `class CachedFxRates(inner: FxRates) :
  FxRates by inner` que cachea `rate`
- Casos: dos llamadas iguales → una al interno (cuéntalo); otra moneda → otra llamada.

**18 🟡 State con `sealed`.** El ciclo de vida de una orden.
- Firma: `sealed interface OrderLifecycle` con `fun on(event): OrderLifecycle` en cada estado
- Casos: las transiciones válidas; un evento inválido en un estado devuelve el mismo estado o lanza (decide).
  Compara con el patrón State de Java (una clase por estado con todos los métodos).

**19 🟡 🎤 Strategy: ¿lambda, `enum` u `object`?** Elegir con criterio.
- Firma: las tres formas para las reglas de comisión, con la regla elegida guardada en configuración (`"FLAT"`)
- Casos: con `enum` se lee de un texto (`valueOf`) y se loguea con nombre; con lambda no. Responde en un comentario
  cuándo cada una (identidad, configuración, cantidad de reglas, parámetros).

**20 🟡 Factory con `operator invoke`.** La trampa.
- Firma: una `class Price private constructor(...)` con `companion operator fun invoke(raw: String)` que normaliza
- Casos: `Price("12.5")` y `Price.of("12.50")` dan lo mismo; muestra con `===` que `Ticker("x")` cachea y discute por qué
  un lector espera una instancia nueva.

**21 🟡 Composite con `sealed`.** Carteras dentro de carteras.
- Firma: `sealed interface Holding { data class Position(symbol, qty, price); data class Portfolio(name, items:
  List<Holding>) }` y `fun Holding.value(): Money` recursiva
- Casos: una cartera con dos posiciones y una subcartera; el valor total; una cartera vacía vale cero.

**22 🟡 Decorator apilado.** Orden de los decoradores.
- Firma: `AuditedLedger(LimitedLedger(InMemoryLedger(), …), audit)` y al revés
- Casos: un `post` rechazado aparece en la auditoría en un orden y no en el otro; explica cuál conviene.

**23 🟡 Builder con DSL.** Cuando sí hace falta.
- Firma: `fun orderTicket(block: TicketBuilder.() -> Unit): OrderTicket` con `@DslMarker` (`01 · dsl`) para tickets con
  varias patas (`leg { }`)
- Casos: un ticket de dos patas; una pata sin cantidad falla en `build`. Comenta por qué aquí el builder sí aporta.

**24 🟡 Memento con `copy`.** Guardar y volver.
- Firma: un libro de órdenes inmutable (`Map<Long, Order>`) con un historial de versiones y `restore(n)`
- Casos: tres comandos y volver a la versión 1; con una estructura inmutable el memento es la misma instancia.

**25 🟡 Mediator con un canal.** Componentes desacoplados.
- Firma: un `Channel<OrderCommand>` (`02 · channels`) entre una "pantalla" que manda comandos y el libro que los aplica
- Casos: diez comandos llegan en orden; cerrar el canal termina el consumidor.

**26 🟡 Null object con nulables.** No hace falta.
- Firma: un `NoOpLedger` (patrón Null Object) frente a un `Ledger?` con `?.`
- Casos: los dos evitan el NPE; discute cuándo el Null Object sigue siendo útil (cuando hay que pasar algo no nulo a una
  API que no controlas).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 El problema de la expresión.** Las dos direcciones.
- Firma: la misma jerarquía de comandos en dos diseños: `sealed` + funciones (operaciones abiertas, tipos cerrados) e
  interfaz con métodos (tipos abiertos, operaciones cerradas)
- Casos: agregar una operación nueva y un tipo nuevo a cada diseño, contando archivos tocados. Responde en un
  comentario qué es el problema de la expresión y cuándo prefieres cada lado.

**28 🟠 Visitor clásico en Kotlin.** Para comparar.
- Firma: el `CommandsJava` reescrito en Kotlin con `accept` y `Visitor<R>` (sin `sealed`)
- Casos: misma batería que `apply`; cuenta líneas de las tres versiones (Java, Kotlin con Visitor, Kotlin con `when`).

**29 🟠 Decorator sin `by`: el costo.** Cuando la interfaz crece.
- Firma: agrega un método `history(account)` a una copia de `Ledger` y recompila los decoradores
- Casos: `AuditedLedger` (Kotlin, `by`) sigue compilando y reenvía solo; la versión Java no compila hasta agregar el
  reenvío (anota el error). Comenta el riesgo del `by` cuando el método nuevo sí debía decorarse.

**30 🟠 Strategy con estado.** Cuándo la lambda se queda corta.
- Firma: una regla de comisión con descuento por volumen acumulado del día (guarda estado), en una clase con nombre
- Casos: la cuarta orden del día cobra menos; dos instancias no comparten acumulado. Explica por qué una lambda que
  captura un `var` es una mala idea aquí.

**31 🟠 Observer y fugas.** El listener olvidado.
- Firma: un `ListenerPriceFeed` al estilo Java (`addListener`/`removeListener`) y un suscriptor que se olvida de quitarse
- Casos: el suscriptor sigue recibiendo después de "cerrarse" (y no se libera: demuéstralo con una `WeakReference` y un
  `System.gc()` orientativo); con `Flow`, cancelar la corrutina lo resuelve.

**32 🟠 Abstract factory con interfaces y lambdas.** Dos mercados.
- Firma: `interface MarketFactory { fun book(): …; fun commission(): CommissionRule; fun calendar(): … }` con
  implementaciones `Nasdaq` y `Bmv` (inventadas, sin datos reales)
- Casos: el mismo flujo de órdenes con cada fábrica da comisiones distintas; agregar un tercer mercado es una clase.

**33 🟠 🎤 Inyección de dependencias sin framework.** Constructores y funciones.
- Firma: arma el grafo de la lección (ledger, decoradores, reglas, feed) a mano en una función `fun wire(config):
  App`, sin singletons
- Casos: dos `App` con configuraciones distintas conviven en la misma prueba. Responde en un comentario qué agrega un
  contenedor de DI (Spring, Koin, Hilt: `12 · di`) y qué patrones de este curso reemplaza.

**34 🟠 Interpreter con `sealed`.** Reglas de alerta como expresiones.
- Firma: `sealed interface Expr { data class Price(...), data class Gt(a, b), data class And(a, b) … }` y `fun
  Expr.eval(tick: Tick): Boolean`
- Casos: `precio > 150 y precio < 160` con tres ticks; una expresión anidada de tres niveles.

**35 🟠 Flyweight con `object` y caché.** Tickers compartidos.
- Firma: un `Ticker.of` con caché acotada (LRU de 100) y medición de memoria aproximada con un millón de órdenes
- Casos: un millón de órdenes con cinco tickers crea cinco instancias; con LRU de 2 y siete tickers, crea más (cuéntalas).

**36 🟠 Pipeline de comandos.** Template + Strategy + Command juntos.
- Firma: `fun process(commands: List<OrderCommand>, rule: CommissionRule, log: MutableList<String>): Map<Long, Order>`
  que usa `audited` para cada comando y cobra comisión a cada `Place`
- Casos: la auditoría, el libro final y el total de comisiones para una lista de diez comandos.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Ocho patrones medidos.** El conteo del ⚡, automatizado.
- Firma: una función que cuenta clases, interfaces y líneas no vacías de un archivo Java y uno Kotlin (por texto)
- Casos: aplicada a `gof/java` y a los archivos Kotlin de la lección, da una tabla por patrón; la usarás en el ⚡.

**38 🔴 Event sourcing mínimo.** El ledger como eventos.
- Firma: un ledger cuyo estado es el `fold` de una lista de eventos sellados (`Posted`, `Reversed`) y `fun rebuild(events)`
- Casos: el saldo reconstruido coincide con `InMemoryLedger`; revertir un asiento lo anula; reconstruir hasta el evento
  N da el estado histórico.

**39 🔴 Reactor de patrones.** Un `Ledger` reactivo.
- Firma: un `ObservableLedger` que publica cada `post` en un `SharedFlow` y un suscriptor que mantiene un reporte de
  saldos actualizado
- Casos: 100 `post` concurrentes desde 10 corrutinas: el reporte final coincide con el ledger; no se pierde ninguno
  (`extraBufferCapacity` y `onBufferOverflow`: explica tu elección).

**40 🔴 Un catálogo navegable.** Patrones como datos.
- Firma: un `enum class Pattern` con, por patrón, el archivo Java, el Kotlin, la construcción del lenguaje y una
  función de prueba
- Casos: una prueba parametrizada recorre el `enum` y corre las dos versiones de cada patrón; agregar un patrón es una
  entrada del `enum`.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Catálogo antes y después.** Ocho patrones con su versión Java (en `src/main/java`) y su versión Kotlin, en el
mismo módulo.
- Firma: además de los cuatro que trae la lección (Strategy, Visitor/Command, Decorator, Builder), agrega Singleton,
  Factory method, Template method y Observer en Java (`gof/practice` en `src/main/java`, con `-Werror`) y en Kotlin;
  cada par detrás de una interfaz común o de adaptadores para poder probarlos igual
- **Se verifica con:** la misma batería de pruebas parametrizada corriendo contra las dos implementaciones de cada
  patrón (como `GofTest`), y una tabla de líneas y clases de cada versión (ejercicio 37) en la prueba o en un `.md` de
  `practice/`.

[↑ Volver al índice](#índice)
