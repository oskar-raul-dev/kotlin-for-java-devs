# Ejercicios: Simulacros en Kotlin

<!-- toc -->
## Índice

- [Ejercicios: Simulacros en Kotlin](#ejercicios-simulacros-en-kotlin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `livecoding` · **Dónde se resuelven:** `livecoding/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../livecoding/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 25-interview test --tests '*.livecoding.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio es un problema de entrevista técnica sobre los casos (`cases`:
> `Tick`, `Order`, `Side`, `Account`, `LedgerMovement`, `StatementLine`, `money`, `toCents`, `fromCents`) con firma
> sugerida y casos mínimos. **Cómo practicarlos:** con cronómetro (el tiempo de cada nivel del semáforo es la meta),
> en voz alta, primero la versión directa y su complejidad, después la mejor; los casos borde (vacío, un elemento,
> empates, desborde) van en la prueba **antes** de dar el problema por terminado. Califícate con `rubric` y anota el
> intento como un `Attempt`. Los tres problemas resueltos de la lección (`widestRange`, `topMoversHeap`, `reconcile`)
> son el modelo de estructura. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33 (todos lo son; estos además se preguntan
como teoría).

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Saldo final.** El calentamiento de toda entrevista: sumar bien.
- Firma: `fun finalBalance(opening: BigDecimal, movements: List<LedgerMovement>): BigDecimal`
- Casos: sin movimientos → la apertura; entradas y salidas; montos con escala distinta (`10.0` y `10.00`). Responde en
  un comentario por qué no usas `Double` para montos y qué pasa con `0.1 + 0.2`.

**02 🟢 Precio máximo por ticker.** `groupBy` o `associate`.
- Firma: `fun maxPriceBySymbol(ticks: List<Tick>): Map<String, BigDecimal>`
- Casos: tres tickers; lista vacía → mapa vacío; un ticker con un solo tick.

**03 🟢 Validar un número de cuenta.** El formato `ACC-NNNNNNNN-DD`.
- Firma: `fun isValidAccountId(id: String): Boolean` (8 dígitos, guion, 2 dígitos de control = suma de los 8 módulo 97)
- Casos: uno válido, uno con el control mal, uno con letras, uno corto, la cadena vacía.

**04 🟢 Ticks fuera de orden.** ¿Llegó alguno antes que el anterior?
- Firma: `fun firstOutOfOrder(ticks: List<Tick>): Int?` (índice del primer tick con `ts` menor que el anterior)
- Casos: ordenados → `null`; uno fuera de orden; dos ticks con el mismo instante no cuentan.

**05 🟢 Duplicados por referencia.** Movimientos repetidos.
- Firma: `fun duplicateReferences(movements: List<LedgerMovement>): Set<String>`
- Casos: sin duplicados → vacío; una referencia tres veces aparece una sola vez.

**06 🟢 🎤 Variación porcentual.** Del primer al último precio.
- Firma: `fun changePercent(ticks: List<Tick>): BigDecimal?` con 2 decimales HALF_EVEN
- Casos: subida, bajada, un solo tick → 0, vacío → `null`, primer precio 0 → `requireNotNull`/`require` con mensaje.
  Responde en un comentario por qué `require` y no `!!`.

**07 🟢 Las N órdenes más grandes.** Por monto (precio × cantidad).
- Firma: `fun largestOrders(orders: List<Order>, n: Int): List<Order>`
- Casos: empate de monto → la de id menor primero; `n` mayor que la lista; `n = 0`.

**08 🟢 Agrupar por día.** Volumen diario.
- Firma: `fun dailyVolume(ticks: List<Tick>): Map<LocalDate, Long>`
- Casos: dos días; el volumen en `Long` (dos ticks de `Int.MAX_VALUE` no desbordan).

**09 🟢 Mejor compra y mejor venta.** El tope del libro.
- Firma: `fun topOfBook(orders: List<Order>): Pair<BigDecimal?, BigDecimal?>` (mayor precio de compra, menor de venta)
- Casos: libro vacío; solo compras; las dos puntas. Después cámbialo a una `data class` y di por qué es mejor.

**10 🟢 Rachas.** La racha de subidas más larga.
- Firma: `fun longestRise(ticks: List<Tick>): Int` (cantidad de subidas consecutivas)
- Casos: todo sube; nada sube → 0; iguales cortan la racha; vacío → 0.

**11 🟢 Cuentas inactivas.** Sin movimientos desde una fecha.
- Firma: `fun inactiveSince(accounts: List<Account>, movements: List<LedgerMovement>, since: LocalDate): List<String>`
- Casos: una cuenta sin ningún movimiento; una con movimientos viejos; una activa.

**12 🟢 Formatear un monto.** Para un recibo.
- Firma: `fun format(amount: BigDecimal, currency: String): String` → `"1,234.50 USD"`, negativos con `-`
- Casos: cero, negativos, millones, más de dos decimales (redondeo HALF_EVEN).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 Media móvil.** Ventana deslizante sin recalcular todo.
- Firma: `fun movingAverage(prices: List<BigDecimal>, k: Int): List<BigDecimal>` en O(n) con una suma acumulada
- Casos: igual a `windowed(k) { it.average }` (la referencia); `k` mayor que la lista → vacía; `k = 1`. Responde en un
  comentario la complejidad de las dos versiones y cuándo `windowed` basta.

**14 🟡 Dos órdenes que suman.** El clásico *two sum*, en el libro.
- Firma: `fun pairForQty(orders: List<Order>, target: Int): Pair<Long, Long>?` (ids de dos órdenes cuyas cantidades
  suman `target`)
- Casos: hay par; no hay; la misma orden no cuenta dos veces; varias soluciones → la de ids menores. En O(n) con un mapa.

**15 🟡 Emparejar órdenes.** Un motor mínimo.
- Firma: `fun match(orders: List<Order>): List<Triple<Long, Long, Int>>` (compra, venta, cantidad) por prioridad
  precio-tiempo con dos `PriorityQueue`
- Casos: un cruce total, uno parcial que deja remanente, órdenes que no cruzan.

**16 🟡 Intervalos de sesión.** Unir rangos de tiempo.
- Firma: `fun mergeSessions(sessions: List<ClosedRange<LocalTime>>): List<ClosedRange<LocalTime>>`
- Casos: solapados, contiguos (decide y dilo), desordenados, uno dentro de otro, vacío.

**17 🟡 Máxima ganancia con una compra y una venta.** Sobre un día de ticks.
- Firma: `fun maxProfit(prices: List<BigDecimal>): BigDecimal` en O(n) (comprar antes de vender; 0 si nunca conviene)
- Casos: siempre baja → 0; el mínimo después del máximo; un precio.

**18 🟡 Paréntesis de una fórmula.** Validar una regla de comisión escrita en texto.
- Firma: `fun balanced(formula: String): Boolean` con `ArrayDeque` como pila (`()[]{}`)
- Casos: vacía → `true`; anidados; cierre de más; apertura sin cierre.

**19 🟡 Conciliación con tolerancia.** Fechas de ±1 día.
- Firma: `fun reconcileLenient(statement: List<StatementLine>, ledger: List<LedgerMovement>): Reconciliation` (el
  extracto puede llegar un día tarde)
- Casos: misma fecha; un día después; dos días después no empareja; preferir la misma fecha si hay las dos.

**20 🟡 🎤 LRU de cotizaciones.** Una caché de tamaño fijo.
- Firma: `class QuoteCache(capacity: Int) { fun get(symbol: String): BigDecimal?; fun put(symbol: String, price: BigDecimal) }`
- Casos: al pasar la capacidad se va el menos usado; `get` cuenta como uso. Hazlo con `LinkedHashMap(accessOrder =
  true)` y luego sin él. Responde en un comentario la complejidad de cada operación.

**21 🟡 Detectar un salto de precio.** Más de X % contra la media de los últimos N.
- Firma: `fun spikes(ticks: List<Tick>, n: Int, percent: BigDecimal): List<Int>` (índices)
- Casos: sin saltos; un salto; los primeros `n` ticks no se evalúan.

**22 🟡 Agrupar transferencias en lotes.** Sin pasar un monto máximo por lote.
- Firma: `fun batches(amounts: List<Long>, max: Long): List<List<Long>>` (en orden, primero que entra)
- Casos: un monto mayor que `max` → `require` con mensaje; lotes exactos; lista vacía.

**23 🟡 El k-ésimo precio más alto.** Sin ordenar todo.
- Firma: `fun kthHighest(prices: List<BigDecimal>, k: Int): BigDecimal` con un montículo de tamaño k
- Casos: con repetidos (¿el k-ésimo distinto o con repetición? pregunta y elige); `k` fuera de rango.

**24 🟡 Saldos en el tiempo.** El saldo al cierre de cada día.
- Firma: `fun closingBalances(opening: BigDecimal, movements: List<LedgerMovement>): SortedMap<LocalDate, BigDecimal>`
- Casos: días sin movimientos no aparecen; movimientos desordenados; un día con entradas y salidas.

**25 🟡 Ticker más volátil.** Desviación estándar de los retornos.
- Firma: `fun mostVolatile(ticks: List<Tick>): String?`
- Casos: un ticker con un solo tick no tiene retornos; empate → alfabético; vacío → `null`.

**26 🟡 Normalizar un extracto.** Texto libre a líneas.
- Firma: `fun parseStatement(csv: String): List<StatementLine>` (`fecha;monto;texto`, con líneas en blanco y comentarios
  `#`)
- Casos: una línea mala → excepción con número de línea; montos con coma decimal; texto con `;` entre comillas.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Mediana en streaming.** La mediana del precio tras cada tick.
- Firma: `class RunningMedian { fun add(price: BigDecimal); fun median(): BigDecimal? }` con dos montículos
- Casos: igual a ordenar y tomar el medio (referencia) en 500 precios al azar con semilla; cantidad par → promedio de
  los dos centrales. Responde en un comentario la complejidad de `add` y `median`.

**28 🟠 Arbitraje de divisas.** ¿Hay un ciclo que gana?
- Firma: `fun arbitrage(rates: Map<Pair<String, String>, Double>): List<String>?` (un ciclo de monedas cuyo producto de
  tasas es > 1, con Bellman-Ford sobre `-ln(tasa)`)
- Casos: sin ciclo → `null`; un ciclo de tres monedas; aquí `Double` está bien: di por qué (es una búsqueda, no dinero).

**29 🟠 Ventana con más volumen.** Por tiempo, no por cantidad de ticks.
- Firma: `fun busiestWindow(ticks: List<Tick>, width: Duration): Pair<LocalDateTime, Long>?` (inicio y volumen)
- Casos: dos pointers sobre ticks ordenados; ticks en el borde exacto (decide si el extremo entra); vacío.

**30 🟠 Camino de una transferencia.** Cuentas puente.
- Firma: `fun route(links: List<Pair<String, String>>, from: String, to: String): List<String>?` (el camino más corto
  por BFS con `ArrayDeque`)
- Casos: directo; con dos saltos; sin camino; ciclos en el grafo.

**31 🟠 Libro de órdenes con cancelación.** Operaciones en O(log n).
- Firma: `class Book { fun add(o: Order); fun cancel(id: Long): Boolean; fun bestBid(): BigDecimal?; fun bestAsk(): BigDecimal? }`
- Casos: cancelar la mejor actualiza el tope; cancelar una inexistente → `false`. Usa `TreeMap` o borrado perezoso en el
  montículo y explica la elección.

**32 🟠 Fusionar feeds.** k listas ordenadas en una.
- Firma: `fun merge(feeds: List<List<Tick>>): List<Tick>` con un montículo de k cabezas
- Casos: feeds vacíos; empates de instante (orden estable por índice de feed); una sola lista.

**33 🟠 🎤 Detectar el ciclo en un ledger mal cargado.** Asientos que se referencian.
- Firma: `fun hasCycle(next: Map<Long, Long>): Boolean` (cada asiento apunta al que lo corrige)
- Casos: cadena sin ciclo; ciclo de dos; autorreferencia. Hazlo con DFS y con el algoritmo de Floyd para una sola
  cadena. Responde en un comentario cuándo usarías cada uno.

**34 🟠 Repartir una comisión.** Sin perder centavos.
- Firma: `fun split(totalCents: Long, weights: List<Int>): List<Long>` (método del mayor resto)
- Casos: la suma da exactamente el total; pesos iguales con resto; un peso 0; pesos que suman 0 → `require`.

**35 🟠 Rango de suma máxima.** Kadane sobre los movimientos.
- Firma: `fun bestStretch(movements: List<Long>): IntRange?` (el tramo contiguo de mayor suma)
- Casos: todos negativos (decide: el mayor elemento o `null`); todos positivos; empates → el más corto.

**36 🟠 Velas a partir de ticks.** OHLC por minuto, en una pasada.
- Firma: `data class Candle(val minute: LocalDateTime, val open: BigDecimal, val high: BigDecimal, val low: BigDecimal,
  val close: BigDecimal, val volume: Long)` y `fun candles(ticks: List<Tick>): List<Candle>`
- Casos: ticks desordenados (ordena o rechaza: decide), un minuto sin ticks no aparece, un tick solo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Motor de emparejamiento completo.** Prioridad precio-tiempo con órdenes de mercado.
- Firma: `class MatchingEngine { fun submit(o: Order): List<Trade> }` con órdenes límite y de mercado, parciales y
  remanentes
- Casos: la suma de cantidades ejecutadas nunca supera lo pedido; la mejor contraparte siempre primero; propiedades con
  500 órdenes al azar con semilla (lo que hiciste en `05 · kotest`, si lo hiciste).

**38 🔴 Conciliación óptima.** Emparejar sumas.
- Firma: `fun matchSums(statement: List<Long>, ledger: List<Long>): List<Pair<Int, List<Int>>>` (una línea del extracto
  puede ser la suma de hasta 3 movimientos del mismo día)
- Casos: emparejado directo, suma de dos, suma de tres; el problema es exponencial: acota y explica la poda.

**39 🔴 VWAP por intervalos con consultas.** Muchas preguntas sobre el mismo feed.
- Firma: `class VwapIndex(ticks: List<Tick>) { fun vwap(from: LocalDateTime, to: LocalDateTime): BigDecimal? }` con sumas
  prefijas y búsqueda binaria
- Casos: igual a calcularlo directo en 200 consultas al azar; intervalo sin ticks → `null`; construir es O(n log n) y
  cada consulta O(log n).

**40 🔴 Detector de transferencias en anillo.** Dinero que vuelve a su origen.
- Firma: `fun rings(transfers: List<Triple<String, String, Long>>, window: Duration): List<List<String>>` (ciclos de
  cuentas cuyas transferencias ocurren dentro de la ventana)
- Casos: un anillo de tres cuentas; uno fuera de la ventana; un ciclo no se reporta dos veces con otro inicio.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Cinco simulacros cronometrados.** Cinco problemas de 35 minutos cada uno, con enunciado, pruebas ocultas y una
rúbrica.
- Firma: elige cinco problemas de esta lista que no hayas hecho (uno por nivel, más uno 🔴 o el 15) y, para cada uno,
  escribe primero su enunciado y sus pruebas en un archivo aparte que no mires mientras resuelves (las "pruebas
  ocultas": casos normales y borde, mínimo 6 por problema); después resuélvelo con cronómetro, narrando (grábate o
  escribe notas por minuto), y registra el intento como `Attempt` con `score(…)`
- **Se verifica con:** las pruebas de cada simulacro (casos normales y borde) en verde, y el tiempo registrado de cada
  intento (`Attempt.took`, con la meta de 35 minutos y el puntaje de la rúbrica); repite el peor a la semana y compara.

[↑ Volver al índice](#índice)
