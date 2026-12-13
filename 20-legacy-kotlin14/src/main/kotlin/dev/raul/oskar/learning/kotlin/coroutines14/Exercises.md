# Ejercicios: corrutinas de la época de 1.4 (`BroadcastChannel`, `ConflatedBroadcastChannel`)

<!-- toc -->
## Índice

- [Ejercicios: corrutinas de la época de 1.4 (`BroadcastChannel`, `ConflatedBroadcastChannel`)](#ejercicios-corrutinas-de-la-época-de-14-broadcastchannel-conflatedbroadcastchannel)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `coroutines14` (track `20-legacy-kotlin14`, Kotlin 1.4.32, kotlinx-coroutines 1.4.3) · **Dónde se
> resuelven:** `coroutines14/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../coroutines14/practice/ExNN<Nombre>Test.kt`, dentro del track · **Correr:**
> `cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.coroutines14.practice.*'` o
> `./scripts/legacy.sh 14 test --tests '*.coroutines14.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo. Las pruebas usan
> `runBlockingTest` (el tiempo virtual de 1.4.3; hoy `runTest`) salvo que el ejercicio diga otra cosa. Usa el
> `PriceBoard` de la lección (`LegacyPriceBoard`, `ModernPriceBoard`, `Alert`, `crossing`) y el paquete `cases`
> (`TICKERS`, `Tick`, `tickFeed`, `usd`). Lo que hoy es error en kotlinx-coroutines 1.11.0 se escribe aquí tal cual: es
> lo que vas a encontrar en código de 2020. Cuando un ejercicio pide "la versión de hoy", va en
> `02-coroutines/src/main/kotlin/.../hotflows/practice/` (con su prueba en la base). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 06, 13, 18, 27, 32.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué se deprecó `BroadcastChannel`?** Una respuesta con pruebas.
- Firma: tres pruebas sobre `LegacyPriceBoard`: una suscripción que hay que cancelar a mano, un `send` que suspende si
  un suscriptor lento llenó su buffer, y un valor repetido que el canal conflado no descarta
- Casos: cada una pasa en el track. Responde en un comentario: `SharedFlow` y `StateFlow` resuelven lo mismo sin
  suscripciones explícitas, sin `close()` y con un modelo más simple (no hay "canal" que cerrar).

**02 🟢 `ConflatedBroadcastChannel.value`.** El último precio.
- Firma: `fun lastPrice(board: LegacyPriceBoard, ticker: String): BigDecimal?`
- Casos: sin publicaciones → `null`; después de dos publicaciones de ACME, la segunda. Comenta qué pasa al leer
  `value` de un `ConflatedBroadcastChannel` creado **sin** valor inicial (pruébalo).

**03 🟢 `openSubscription()` y `cancel()`.** Leer tres actualizaciones.
- Firma: `suspend fun firstUpdates(board: LegacyPriceBoard, n: Int): List<Map<String, BigDecimal>>` con
  `openSubscription()` y `try`/`finally { cancel() }`
- Casos: n = 3 con tres publicaciones; la suscripción queda cerrada al final (`isClosedForReceive`).

**04 🟢 `consumeEach`.** La forma de la época de leer una suscripción.
- Firma: `suspend fun printAll(sub: ReceiveChannel<Alert>, out: MutableList<String>)` con `consumeEach`
- Casos: tres alertas y luego el canal se cierra; comenta qué hace `consumeEach` al terminar (cancela el canal).

**05 🟢 `BroadcastChannel(capacity)`.** Capacidades válidas.
- Firma: pruebas que crean `BroadcastChannel<Int>(1)`, `(Channel.BUFFERED)` y `(Channel.CONFLATED)`
- Casos: copia la excepción de `BroadcastChannel<Int>(Channel.UNLIMITED)` y de `(Channel.RENDEZVOUS)`. Comenta por qué
  `CONFLATED` devuelve un `ConflatedBroadcastChannel`.

**06 🟢 🎤 `ConflatedBroadcastChannel` frente a `StateFlow`.** Una tabla.
- Firma: pruebas lado a lado con `LegacyPriceBoard` y `ModernPriceBoard`: valor inicial, lectura de `value`, valor
  repetido, cierre
- Casos: la diferencia de valores repetidos (la de `Coroutines14Test`) y que `StateFlow` no se cierra. Responde en un
  comentario cuándo esa diferencia rompe a un consumidor (por ejemplo, si cuenta eventos).

**07 🟢 `MutableStateFlow` ya existía.** Un contador de publicaciones.
- Firma: `class TickCounter { val count: StateFlow<Int>; fun record(t: Tick) }`
- Casos: cinco ticks → 5. Comprueba que `StateFlow` no da aviso de experimental en 1.4.3 (compila sin `@OptIn`).

**08 🟢 `MutableSharedFlow` sin suscriptores.** Emisiones perdidas.
- Firma: `suspend fun lostEmissions(): List<Int>` que emite 1, 2, 3 sin suscriptores y luego suscribe y emite 4
- Casos: el suscriptor ve solo `[4]`. Comenta qué valores de `replay` lo cambian.

**09 🟢 `tryEmit` en 1.4.3.** Sin suspender.
- Firma: pruebas de `tryEmit` sobre `MutableSharedFlow<Int>()` y sobre `MutableSharedFlow<Int>(extraBufferCapacity = 1)`
- Casos: sin buffer y con un suscriptor, `false`; con buffer, `true`. Compara con lo medido en `02-coroutines/hotflows`.

**10 🟢 `asFlow()` sobre un canal de broadcast.** Con `FlowPreview`.
- Firma: `fun alertsFlow(ch: BroadcastChannel<Alert>): Flow<Alert>`
- Casos: dos colectores ven las mismas alertas. Copia el aviso que da sin `@OptIn(FlowPreview::class)`.

**11 🟢 `runBlockingTest` y `advanceTimeBy`.** Tiempo virtual de 1.4.3.
- Firma: un publicador que emite un tick cada segundo con `delay(1_000)`, probado con `advanceTimeBy(3_000)`
- Casos: después de 3 s virtuales hay 3 publicaciones (o 4: anota cuál y por qué). Comenta qué reemplazó
  `runBlockingTest` (`runTest`, 1.6) y qué cambió en el manejo del tiempo.

**12 🟢 `crossing`.** Umbrales con borde.
- Firma: pruebas de `crossing` con un precio igual al umbral, uno que cruza hacia arriba y uno sin precio previo
- Casos: igual al umbral no es "por encima"; documenta la regla en un comentario.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué cuidarías al migrar a `SharedFlow`?** Decisiones explícitas.
- Firma: tres configuraciones de `MutableSharedFlow<Alert>` (`replay = 0`, `replay = 1`, `extraBufferCapacity = 16`
  con `BufferOverflow.DROP_OLDEST`) probadas con un suscriptor tardío y uno lento
- Casos: qué ve cada suscriptor en cada configuración. Responde en un comentario: `replay`, buffer y política de
  desborde reemplazan la `capacity` del canal, y hay que elegirlos a propósito.

**14 🟡 `broadcastIn`.** La forma de la época de compartir un flow.
- Firma: `fun CoroutineScope.sharedTicks(feed: Flow<Tick>): BroadcastChannel<Tick>` con `broadcastIn`
- Casos: dos suscripciones reciben los mismos ticks. Copia el aviso que da `broadcastIn` en 1.4.3 y escribe en un
  comentario su reemplazo (`shareIn`).

**15 🟡 `shareIn` y `stateIn` en 1.4.3.** El reemplazo, ya disponible.
- Firma: `fun CoroutineScope.lastPrices(feed: Flow<Tick>): StateFlow<Map<String, BigDecimal>>` con `scan` + `stateIn`
- Casos: con `tickFeed(steps = 3)` el último mapa tiene los cinco tickers. Anota qué `SharingStarted` existían en 1.4.3.

**16 🟡 Suscriptor lento con `BroadcastChannel`.** El publicador se frena.
- Firma: un `BroadcastChannel<Tick>(2)` con un suscriptor que nunca lee y un publicador que manda 5 ticks
- Casos: el publicador queda suspendido en el tercer `send` (compruébalo con `runBlockingTest` y un `Job` que no
  termina). Haz lo mismo con `MutableSharedFlow(extraBufferCapacity = 2)` y compara.

**17 🟡 Una suscripción olvidada.** Fuga medida.
- Firma: abre 100 suscripciones con `openPriceSubscription()` sin cancelarlas y cuenta cuántas siguen abiertas
- Casos: las 100 siguen abiertas; después de cancelarlas, ninguna. Comenta qué retiene cada una (su buffer) y cómo lo
  evita `Flow` (la suscripción vive lo que vive el `collect`).

**18 🟡 🎤 Valores repetidos: ¿bug o característica?** Un consumidor que cuenta eventos.
- Firma: `class UpdateCounter(board: PriceBoard)` que cuenta actualizaciones del tablero
- Casos: con la misma secuencia (con repetidos), cuenta distinto en `LegacyPriceBoard` y en `ModernPriceBoard`.
  Responde en un comentario cómo migrar sin cambiar el comportamiento (un `SharedFlow` con `replay = 1` en lugar de
  `StateFlow`, o un contador en el valor).

**19 🟡 `close()` frente a cancelar el colector.** Fin de sesión.
- Firma: `suspend fun endOfSession(board: PriceBoard)` que termina la sesión de mercado en las dos implementaciones
- Casos: en `LegacyPriceBoard`, los colectores terminan solos al cerrar; en `ModernPriceBoard`, hay que cancelarlos (o
  emitir un evento de fin). Comenta qué patrón usar con `SharedFlow` (un `sealed class` con `SessionClosed`).

**20 🟡 `Channel` frente a `BroadcastChannel`.** Uno a uno y uno a muchos.
- Firma: el mismo productor de alertas con `Channel<Alert>` y con `BroadcastChannel<Alert>`, dos consumidores
- Casos: con `Channel` cada alerta la recibe **un** consumidor; con broadcast, los dos. Comenta qué usarías hoy para
  cada caso.

**21 🟡 `ConflatedBroadcastChannel` sin valor inicial.** Esperar el primero.
- Firma: `suspend fun awaitFirst(ch: ConflatedBroadcastChannel<Tick>): Tick` con `openSubscription().receive()`
- Casos: suspende hasta la primera publicación (prueba con `runBlockingTest` y `launch`). Compara con `StateFlow`, que
  siempre tiene valor (y con `MutableSharedFlow(replay = 1)` + `first()`).

**22 🟡 `actor` de la época.** Un tablero con estado privado.
- Firma: `fun CoroutineScope.boardActor(): SendChannel<Tick>` con `actor { }` que mantiene el último precio
- Casos: 10 ticks concurrentes desde 4 corrutinas; el estado final es el último de cada ticker. Comenta por qué
  mezclar este `actor` con un `StateFlow` duplica el estado (una trampa del temario).

**23 🟡 `Flow` estable, operadores no.** Medir opt-ins en 1.4.3.
- Firma: una prueba por operador: `debounce`, `sample`, `flatMapLatest`, `flatMapMerge`, `transformLatest`, `scan`,
  `buffer`, `conflate`
- Casos: anota cuáles piden `@OptIn` (y cuál) en 1.4.3 y compáralo con lo medido en 1.11.0 en `02-coroutines/flow`.

**24 🟡 Alertas con histéresis.** Sin ruido alrededor del umbral.
- Firma: `fun crossingWithBand(ticker, previous, current, threshold, band: BigDecimal): Alert?`
- Casos: oscilar dentro de la banda no alerta; salir de ella sí. Úsala en un `PriceBoard` propio.

**25 🟡 Un `PriceBoard` con `Channel.CONFLATED` por suscriptor.** Otra forma de 2020.
- Firma: `class PerSubscriberBoard` que guarda una lista de `Channel<Map<…>>(Channel.CONFLATED)`, uno por suscriptor
- Casos: un suscriptor lento solo ve el último mapa; uno rápido ve todos. Pasa la batería de `Coroutines14Test` (las
  que apliquen).

**26 🟡 `Mutex` en 1.4.3.** Publicar sin carreras.
- Firma: `class SafeBoard` con un `Mutex` alrededor de leer el mapa previo y publicar el nuevo
- Casos: 4 corrutinas en `Dispatchers.Default` publicando 1 000 ticks cada una (con `runBlocking`, hilos de verdad);
  no se pierde ninguna actualización. Comenta por qué `LegacyPriceBoard.publish` no es seguro sin el `Mutex`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Migrar un tablero sin cambiar el comportamiento.** Con pruebas que lo fijan.
- Firma: una batería de 8 pruebas escrita primero contra `LegacyPriceBoard`, y un `MigratedPriceBoard` con
  `SharedFlow`/`StateFlow` que la pasa entera
- Casos: incluida la de valores repetidos (decide: replicar el comportamiento viejo o cambiarlo y documentarlo).
  Responde en un comentario por qué la batería va primero.

**28 🟠 `BroadcastChannel` a `SharedFlow` con `replay` y buffer equivalentes.** Una tabla de equivalencias.
- Firma: para cada `capacity` de `BroadcastChannel` (1, 16, `BUFFERED`, `CONFLATED`), la configuración de
  `MutableSharedFlow` que se comporta igual con un suscriptor lento
- Casos: una prueba por fila; anota la que no tiene equivalente exacto.

**29 🟠 Cancelación y suscripciones.** Quién cierra qué.
- Firma: un colector en un `launch` que se cancela a mitad de `consumeEach` sobre `openSubscription()`
- Casos: la suscripción queda cerrada después de cancelar el `Job`; con un `for (x in sub)` sin `consume`, comprueba si
  queda abierta. Comenta la diferencia.

**30 🟠 `TestCoroutineDispatcher` de 1.4.3.** Inyectar el dispatcher.
- Firma: un `QuotePoller(dispatcher: CoroutineDispatcher)` que pide cotizaciones cada 5 s, probado con
  `TestCoroutineDispatcher` y `advanceTimeBy`
- Casos: 3 sondeos en 15 s virtuales; `cleanupTestCoroutines()` falla si queda trabajo pendiente (provócalo). Comenta
  qué reemplazó a `TestCoroutineDispatcher` (`StandardTestDispatcher`, 1.6).

**31 🟠 Errores en un `BroadcastChannel`.** `close(cause)`.
- Firma: `LegacyPriceBoard` cerrado con `close(IllegalStateException("feed caído"))`
- Casos: los colectores de `prices` reciben la excepción; los de `ModernPriceBoard` no tienen equivalente directo.
  Diseña cómo propagar el error del feed en la versión migrada (un `sealed class` de eventos o un `Flow` con
  `catch`).

**32 🟠 🎤 ¿Por qué el código de 1.4 no compila con kotlinx-coroutines 1.11.0?** Medido.
- Firma: copia `LegacyPriceBoard` a `02-coroutines/.../hotflows/practice/` y compila
- Casos: copia los errores ("deprecated … level ERROR") y la sugerencia de reemplazo de cada uno. Responde en un
  comentario cómo deprecan las librerías de Kotlin (aviso → error → oculto) y qué significa para una migración.

**33 🟠 Alertas por WebSocket como en 2020.** Un puente a callbacks.
- Firma: `fun LegacyPriceBoard.onAlert(scope: CoroutineScope, listener: (Alert) -> Unit): Job`
- Casos: dos listeners; cancelar el `Job` de uno no afecta al otro. Escribe la versión con `SharedFlow` y compara.

**34 🟠 Estado derivado.** El ticker con más cruces.
- Firma: `fun CoroutineScope.mostActive(board: PriceBoard): StateFlow<String?>` contando alertas por ticker
- Casos: con un feed armado a mano, el ticker con más cruces. Funciona igual con las dos implementaciones.

**35 🟠 Corrutinas de 1.4.3 en hilos reales.** `Dispatchers.Default` y JDK 11.
- Firma: el tablero alimentado por 5 productores (uno por ticker) en `Dispatchers.Default`, con `runBlocking`
- Casos: al final, el mapa tiene los cinco tickers y su último precio. Mide con `System.nanoTime` y anota el tiempo;
  comenta por qué esta prueba no usa `runBlockingTest`.

**36 🟠 `native-mt`.** Una rama de la época.
- Firma: un comentario de investigación (con enlaces) sobre las versiones `1.4.x-native-mt` de Maven Central y una
  prueba que demuestra que la JVM no las necesita
- Casos: comenta qué problema resolvían en Kotlin/Native y por qué desaparecieron con el nuevo modelo de memoria.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un `ConflatedBroadcastChannel` hecho con `StateFlow`.** Una capa de compatibilidad.
- Firma: `class CompatConflated<T>(initial: T)` con `value`, `send`, `offer`, `openSubscription()` y `close()`,
  implementada con `MutableStateFlow` por dentro
- Casos: la batería de `Coroutines14Test` sobre un `LegacyPriceBoard` que usa `CompatConflated`; documenta qué
  comportamiento no se puede igualar (valores repetidos) y cómo lo resolviste.

**38 🔴 Migración en dos pasos.** Sin romper a los consumidores.
- Firma: un `PriceBoard` que expone a la vez la API vieja (`openPriceSubscription`) y la nueva (`prices: Flow`), con
  la vieja implementada sobre la nueva y marcada `@Deprecated`
- Casos: consumidores viejos y nuevos conviven en la misma prueba; el aviso de deprecación aparece en los viejos.

**39 🔴 Carrera entre `value` y `send`.** Encontrarla.
- Firma: `LegacyPriceBoard.publish` leído y escrito desde 8 hilos sin `Mutex`
- Casos: una prueba (con repeticiones) que demuestra la actualización perdida, y la versión con
  `MutableStateFlow.update` (si existe en 1.4.3; si no, `compareAndSet` en bucle) que la corrige.

**40 🔴 El feed completo de 2020.** De punta a punta.
- Firma: lectura de ticks → tablero (`LegacyPriceBoard`) → alertas → un "cliente" que imprime, todo con la API de
  1.4.3
- Casos: con `tickFeed(steps = 100)`, el número exacto de alertas para umbrales fijos; las suscripciones quedan
  cerradas al final. Base del ⚡.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Migración del feed de la época.** El tablero de precios con `BroadcastChannel` y `ConflatedBroadcastChannel`
migrado a `SharedFlow` y `StateFlow`.
- Firma: `coroutines14/practice/Ex41Feed.kt` (versión 2020, en el track) y su migración en
  `02-coroutines/.../hotflows/practice/Ex41Feed.kt` (base 2.4); una batería de pruebas copiada en los dos lados
- Reglas: la misma batería, con tiempo virtual (`runBlockingTest` en el track, `runTest` en la base); la diferencia
  de valores repetidos documentada en una prueba con nombre explícito en los dos lados.
- **Se verifica con:** la batería en verde antes (`./scripts/legacy.sh 14 test --tests '*.Ex41*'`) y después
  (`./gradlew -p 02-coroutines test --tests '*.hotflows.practice.Ex41*'`), con el mismo número de pruebas.

[↑ Volver al índice](#índice)
