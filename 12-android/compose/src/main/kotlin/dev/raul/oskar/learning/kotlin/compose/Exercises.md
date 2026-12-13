# Ejercicios: Jetpack Compose

<!-- toc -->
## Índice

- [Ejercicios: Jetpack Compose](#ejercicios-jetpack-compose)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `compose` · **Dónde se resuelven:** `compose/src/main/kotlin/.../compose/practice/ExNN<Nombre>.kt` y su
> prueba en `compose/src/test/kotlin/.../compose/practice/ExNN<Nombre>Test.kt` (Robolectric con `createComposeRule()`) ·
> **Correr:** `./gradlew -p 12-android :compose:testDebugUnitTest --tests '*.compose.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`PriceBoard`, `Quote`, `Move`, `LiveQuote`, `TickerRow`, `TickerList`, `FavoriteList`,
> `CandleDetail`, `ModifierOrder`, `Summary`, `PricesScreen`, `Recompositions`) y los casos de `:cases` (`Tick`,
> `Candle`, `priceFeed`, `candleOf`, `referencePrices`). Las pruebas de UI van en `src/test` (JUnit 4 + Robolectric); la
> misma API corre en el emulador (`src/androidTest`). Un texto dentro de una fila `clickable` se busca con
> `useUnmergedTree = true`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es *state hoisting*?** Una respuesta con código.
- Firma: un `@Composable fun TickerFilter(query: String, onQueryChange: (String) -> Unit)` sin estado propio y su
  versión con estado (`var query by remember { … }`)
- Casos: la versión elevada se prueba pasando el estado; la otra no se puede controlar desde afuera. Responde en un
  comentario: el estado sube al que lo necesita y baja como parámetro; los eventos suben como lambdas (como
  `TickerRow`).

**02 🟢 Una fila nueva.** El volumen.
- Firma: `@Composable fun VolumeRow(ticker: String, volume: Long)` con `testTag("volume-$ticker")`
- Casos: muestra el volumen con separador de miles; prueba con `onNodeWithTag`.

**03 🟢 El resaltado.** Del movimiento al color.
- Firma: pruebas de `Move.background()` y de `PriceBoard.moveOf`
- Casos: sube → verde, baja → rojo, igual → transparente; `moveOf(1.00, 1.0)` es `FLAT` (por `compareTo`, no `equals`).

**04 🟢 `Modifier` en orden.** `background` y `padding`.
- Firma: dos `Box` de prueba: `background(...).padding(16.dp)` y `padding(16.dp).background(...)`
- Casos: mide con `getBoundsInRoot()` el área pintada de cada uno; explica por qué cambia.

**05 🟢 `PriceBoard.apply`.** En la JVM, sin Compose.
- Firma: pruebas de `apply` con un tick de un ticker que no está en el tablero
- Casos: el tablero queda igual (mismas instancias: `assertSame`); comenta por qué importa para saltarse filas.

**06 🟢 🎤 ¿Para qué sirve la `key` en una lista perezosa?** Mostrarlo.
- Firma: la prueba de `FavoriteList` con y sin claves, agregando un elemento al principio en vez de invertir
- Casos: sin clave, la estrella queda en la posición; con clave, sigue al ticker. Responde en un comentario qué identifica
  la clave (estado, animaciones, recomposición) y qué pasa con claves repetidas (pruébalo: lanza).

**07 🟢 `LazyColumn` con encabezado.** `item` y `items`.
- Firma: `TickerList` con un `item { Text("Mercado") }` arriba y un pie con la cantidad de tickers
- Casos: el encabezado está antes de la primera fila; el pie dice "5 tickers".

**08 🟢 Un `Text` accesible.** `contentDescription` y semántica.
- Firma: `Modifier.semantics { contentDescription = "NVDA sube a 141.00" }` en `TickerRow`
- Casos: `onNodeWithContentDescription` lo encuentra; comenta cómo lo lee TalkBack.

**09 🟢 `remember` con clave.** Recalcular cuando cambia.
- Firma: `Summary` con `remember(board)` y un cambio de `board` (no de `tick`)
- Casos: `expensiveCalls` sube una vez por cambio de tablero y ninguna por cambio de `tick`.

**10 🟢 Tema.** `MaterialTheme` y colores.
- Firma: un `BankTheme` con su `ColorScheme` claro y oscuro
- Casos: `isSystemInDarkTheme()` simulado con `@Config(qualifiers = "night")` cambia el color de fondo.

**11 🟢 Previsualizaciones.** `@Preview`.
- Firma: tres `@Preview` de `TickerRow` (sube, baja, igual)
- Casos: compilan (no hay prueba de render); comenta para qué sirven y por qué no reemplazan una prueba.

**12 🟢 El texto del precio.** Formato con dos decimales.
- Firma: `fun priceText(price: BigDecimal): String` usado por `TickerRow`
- Casos: `140` → `140.00`; `140.005` → `140.01` con `HALF_EVEN`… mide y explica el resultado.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cuándo usas `LaunchedEffect`?** Y cuándo no.
- Firma: un detalle que carga la vela con `LaunchedEffect(ticker)`, otro con `rememberCoroutineScope` para un clic, y un
  tercero que calcula sin efecto
- Casos: cada uno se comporta como se espera al cambiar el ticker y al recomponer. Responde en un comentario: efectos
  atados a la composición y a una clave; corrutinas por eventos con el scope; nada si es un cálculo puro.

**14 🟡 Leer el estado donde se usa.** El padre que recompone todo.
- Firma: dos versiones de la lista: una lee en el padre un `State<Map<String, BigDecimal>>` y pasa precios; otra pasa a
  cada fila una lambda `() -> BigDecimal` que lee el estado adentro
- Casos: con `Recompositions`, cuenta cuántas filas se recomponen al cambiar un precio en cada versión.

**15 🟡 `derivedStateOf`.** Recomponer solo cuando cambia el resultado.
- Firma: un encabezado "N tickers suben" que deriva del tablero con `derivedStateOf`
- Casos: un tick que no cambia la cuenta no recompone el encabezado; uno que la cambia sí.

**16 🟡 Animar el resaltado.** `animateColorAsState`.
- Firma: el fondo de `TickerRow` animado al cambiar `move`
- Casos: con `rule.mainClock.autoAdvance = false`, el color a mitad de la animación está entre los dos (avanza el reloj a
  mano).

**17 🟡 `collectAsStateWithLifecycle`.** El feed desde un `StateFlow`.
- Firma: un `PricesViewModel` con `StateFlow<PriceBoard>` alimentado por `priceFeed`, y la pantalla que lo recolecta
- Casos: con `StandardTestDispatcher`, emitir tres ticks cambia las filas; comenta qué deja de pasar en segundo plano.

**18 🟡 Lista que no salta.** `LazyListState` y scroll.
- Firma: mantener la posición de scroll al llegar precios nuevos (`rememberLazyListState`)
- Casos: con la lista desplazada, un tick no cambia `firstVisibleItemIndex`.

**19 🟡 Navegar al detalle.** Sin librería todavía.
- Firma: `PricesScreen` con un `selected` elevado a quien la llama y un botón de volver
- Casos: tocar una fila muestra el detalle, volver lo esconde; el estado sobrevive a `recreate()` con `rememberSaveable`.

**20 🟡 🎤 Recomposición, composición y layout.** Las tres fases.
- Firma: un `Box` cuyo desplazamiento sale de un estado leído en `Modifier.offset { }` (fase de layout) frente a
  `Modifier.offset(x.dp)` (composición)
- Casos: cuenta recomposiciones con cada uno al animar el desplazamiento. Responde en un comentario qué fases tiene un
  frame y por qué leer el estado en la lambda lo evita.

**21 🟡 `key` de una fila inestable.** Por identidad.
- Firma: `LiveList` con `LiveQuote` y un cambio de `price` mutando el objeto (sin crear uno nuevo)
- Casos: la UI no se entera (no hubo escritura de estado); con una instancia nueva sí. Explica por qué mutar un `var`
  dentro de un estado es una trampa.

**22 🟡 Marcar una clase como estable.** `@Immutable`.
- Firma: una clase de tercero inestable envuelta, o la configuración de estabilidad del compilador
  (`composeCompiler { stabilityConfigurationFiles … }`)
- Casos: con la marca, una instancia nueva igual se salta; sin ella, no. Comenta el riesgo de marcar mal.

**23 🟡 Pull to refresh.** Refrescar precios.
- Firma: `PullToRefreshBox` alrededor de la lista con un `isRefreshing` elevado
- Casos: el gesto llama a `onRefresh` (prueba con `performTouchInput { swipeDown() }`).

**24 🟡 Una vela dibujada.** `Canvas`.
- Firma: `@Composable fun CandleChart(candle: Candle)` que dibuja cuerpo y mecha
- Casos: el `Canvas` tiene una semántica con la descripción de la vela (lo que se puede probar); comenta qué no se prueba
  sin captura de pantalla.

**25 🟡 Texto con estilo.** `AnnotatedString`.
- Firma: el precio con la variación en verde o rojo dentro del mismo `Text`
- Casos: la prueba lee el texto completo; comenta cómo se probaría el color.

**26 🟡 Errores en la pantalla.** Estado de carga, error y datos.
- Firma: `sealed interface PricesUi { Loading; Error(message); Data(board) }` y una pantalla que muestra cada uno
- Casos: tres pruebas, una por estado, con `testTag` en cada contenedor.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Por qué se recompone de más?** Diagnosticar.
- Firma: los informes del compilador de Compose (`composeCompiler { reportsDestination … metricsDestination … }`) para
  el módulo
- Casos: copia en un comentario qué clases y funciones salen inestables o no saltables y por qué; corrige una. Responde
  qué es *strong skipping* y cómo cambió la regla.

**28 🟠 Mil tickers.** Rendimiento de la lista.
- Firma: 1000 tickers inventados y un tick por segundo a 50 de ellos
- Casos: con `Recompositions`, solo esas 50 filas se recomponen; mide el tiempo de un frame con y sin claves.

**29 🟠 Un `Flow` de ticks bien recolectado.** `snapshotFlow` al revés.
- Firma: guardar el ticker elegido como estado de Compose y convertirlo en `Flow` con `snapshotFlow` para pedir su vela
- Casos: cambiar el ticker dos veces rápido cancela la primera carga (`collectLatest`).

**30 🟠 Compose dentro de Views.** Interoperar.
- Firma: un `ComposeView` dentro de un layout XML y un `AndroidView` (un `TextView`) dentro de Compose
- Casos: prueba de Robolectric que encuentra los dos mundos en la misma pantalla.

**31 🟠 Modificador propio.** `Modifier.Node`.
- Firma: `fun Modifier.flashOnChange(key: Any): Modifier` que resalta un instante cuando cambia la clave
- Casos: cambia el valor y el nodo dibuja el resaltado (prueba con el reloj de la prueba).

**32 🟠 Estado guardado propio.** `Saver`.
- Firma: un `Saver<PriceBoard, Any>` para guardar el tablero con `rememberSaveable`
- Casos: sobrevive a `recreate()`; comenta por qué `BigDecimal` necesita conversión para el `Bundle`.

**33 🟠 🎤 Compose frente a Views.** Qué cambia de verdad.
- Firma: la misma lista hecha con `RecyclerView` + `ListAdapter` + `DiffUtil` y con `LazyColumn`
- Casos: las dos muestran lo mismo en una prueba. Responde en un comentario: imperativo frente a declarativo, quién
  guarda el estado, cómo se calcula qué cambió (DiffUtil frente a recomposición).

**34 🟠 Pruebas de captura.** Que el aspecto no cambie.
- Firma: una prueba de captura de `TickerRow` con Roborazzi o Paparazzi (pide la versión antes de agregarla)
- Casos: la captura dorada se guarda; cambiar un color la hace fallar.

**35 🟠 Diseño adaptable.** Tamaño de ventana.
- Firma: `currentWindowAdaptiveInfo()` para mostrar lista y detalle juntos en pantalla ancha
- Casos: con `@Config(qualifiers = "w900dp")` se ven los dos; en teléfono, uno.

**36 🟠 El detalle con la vela del día.** Datos de un `Flow`.
- Firma: `CandleDetail` que actualiza la vela con cada tick del ticker (no solo los primeros N)
- Casos: tres ticks cambian máximo, mínimo y cierre; la apertura queda fija.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini Compose.** Recomposición desde cero.
- Firma: un árbol de "nodos" con funciones que leen estados observables y un planificador que vuelve a correr solo las
  que leyeron un estado cambiado (sin la librería de Compose)
- Casos: cambiar un estado vuelve a correr solo sus lectores; comenta qué hace además el runtime real (*slot table*,
  *positional memoization*).

**38 🔴 El precio en vivo sin recomponer.** Solo dibujo.
- Firma: el precio de cada fila dibujado con `drawBehind`/`drawWithContent` leyendo el estado en la fase de dibujo
- Casos: con `Recompositions`, un tick no recompone ninguna fila y el valor nuevo se dibuja (comprueba con la semántica).

**39 🔴 Navegación compartida.** Elemento que vuela del listado al detalle.
- Firma: transición de elemento compartido (`SharedTransitionLayout`) del ticker de la fila al título del detalle
- Casos: la prueba avanza el reloj y ve el elemento en ambas pantallas durante la transición.

**40 🔴 Accesibilidad completa.** Un lector de pantalla de verdad.
- Firma: la pantalla de precios con semántica completa (títulos, acciones personalizadas, anuncios de cambios con
  `liveRegion`) y la prueba con el árbol de semántica
- Casos: cada fila anuncia su cambio de precio; en el emulador, con TalkBack, la experiencia se describe en un comentario.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Pantalla de precios en Compose.** Lista de tickers con precio que se actualiza, resaltado al subir o bajar y
detalle con la vela.
- Firma: una `PricesScreen` completa sobre `priceFeed` (en un `ViewModel` o en un estado elevado), con navegación al
  detalle del ticker y su vela del día
- **Se verifica con:** pruebas de UI de Compose (orden, resaltado, navegación al detalle) y un contador de
  recomposiciones que muestra que al cambiar un precio solo se recompone su fila.

[↑ Volver al índice](#índice)
