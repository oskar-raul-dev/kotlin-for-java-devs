# Ejercicios: Compose Multiplatform — escritorio, Wasm, iOS (composemp)

<!-- toc -->
## Índice

- [Ejercicios: Compose Multiplatform — escritorio, Wasm, iOS (composemp)](#ejercicios-compose-multiplatform--escritorio-wasm-ios-composemp)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `composemp` · **Dónde se resuelven:** `composemp/src/commonMain/kotlin/.../composemp/practice/ExNN<Nombre>.kt`
> y su prueba de UI en `composemp/src/jvmTest/kotlin/.../composemp/practice/ExNN<Nombre>Test.kt` (con
> `runComposeUiTest`) · **Correr:** `./gradlew -p 11-multiplatform :composemp:jvmTest --tests '*.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`PortfolioScreen`, `PortfolioRowView`, `App`, `PortfolioState`, `RowState`, `portfolioStates`,
> `PriceFeed`, `PortfolioViewModel`, `RecompositionCounter`, `PriceLabel`, `EffectLog`, `samplePositions`,
> `samplePrices`, `Res.string.*`) y el dominio de `:kmp` (`Cents`, `Position`, `PortfolioRow`). Mirar la app:
> `:composemp:run` (escritorio) y `:composemp:wasmJsBrowserDevelopmentRun` (navegador). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es la recomposición?** Contarla.
- Firma: una prueba con `RecompositionCounter` que cambia el precio de una fila tres veces
- Casos: esa fila se recompone tres veces más; las otras, ninguna. Responde en un comentario: Compose vuelve a llamar a
  las funciones `@Composable` que leyeron un estado que cambió y saltea las que reciben parámetros estables e iguales;
  no hay un "repintar todo" como en Swing.

**02 🟢 Un texto de recursos.** `Res.string`.
- Firma: agrega `cash` ("Efectivo") a `strings.xml` y muéstralo en `PortfolioScreen`
- Casos: `onNodeWithText("Efectivo")` existe. Comenta qué genera el plugin (`Res`, tipado) frente a un `ResourceBundle`.

**03 🟢 Una fila sin posiciones.** El estado vacío.
- Firma: `PortfolioScreen(PortfolioState())` muestra "Sin posiciones" en vez de la lista vacía
- Casos: con estado vacío aparece el texto y el total es 0.00; con filas, no aparece.

**04 🟢 El color del P&L.** Verde y rojo.
- Firma: `PortfolioRowView` pinta el P&L en verde si es positivo y en rojo si es negativo (con `testTag("pnl-…")` y una
  semántica propia para el color, o un texto con signo)
- Casos: ACME positivo y NUBE negativo con `samplePrices`.

**05 🟢 `mutableStateOf` y `remember`.** Un contador de clics.
- Firma: un botón "Actualizar" que cuenta cuántas veces se pulsó, con `var clicks by remember { mutableStateOf(0) }`
- Casos: tres clics con `performClick()` muestran 3. Comenta qué pasa si quitas `remember`.

**06 🟢 🎤 `remember` frente a `rememberSaveable`.** Lo que sobrevive.
- Firma: el contador del 05 con `rememberSaveable`, probado con `StateRestorationTester` (si tu versión de `ui-test` lo
  trae) o explicado con la app de Android de `12-android`
- Casos: con `rememberSaveable` el valor sobrevive a la recreación; con `remember`, no. Responde en un comentario: qué
  guarda cada uno, dónde (el `Bundle` en Android) y qué tipos admite.

**07 🟢 Una prueba por texto.** `onNodeWithText`.
- Firma: una prueba que busca "ACME" y verifica que su fila muestra `10 × 100.12`
- Casos: también para NUBE y KAPA; un ticker que no está no tiene nodo.

**08 🟢 Ordenar por P&L.** Otro orden.
- Firma: un parámetro `order: SortOrder` (`VALUE`, `PNL`) en `PortfolioScreen`
- Casos: con `PNL`, ACME arriba y NUBE abajo (compara posiciones `positionInRoot.y`).

**09 🟢 Formato del total.** Miles.
- Firma: el total con separador de miles (`2,239.00`) sin `String.format`
- Casos: 0, 999.99, 1000.00 y 1234567.89.

**10 🟢 Un `Modifier` reutilizable.** La fila resaltada.
- Firma: `fun Modifier.highlight(change: Int): Modifier`
- Casos: el color de fondo cambia según el signo; úsalo en `PortfolioRowView`.

**11 🟢 La ventana de escritorio.** Tamaño y título.
- Firma: en `jvmMain`, `Window(state = rememberWindowState(width = 640.dp, height = 480.dp), title = "Portafolio — ${total}")`
- Casos: corre `:composemp:run` y anota qué pasa al cambiar un precio (el título se actualiza).

**12 🟢 El HTML de la versión web.** El punto de entrada.
- Firma: cambia `index.html` para mostrar un "Cargando…" que desaparece cuando arranca Compose
- Casos: con `:composemp:wasmJsBrowserDevelopmentRun`, el texto se ve un instante; anota qué navegadores probaste.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué hace estable a un parámetro?** Medirlo.
- Firma: una versión de `PortfolioRowView` que recibe una `MutableList<String>` (inestable) y otra con `List<String>` en
  una clase `@Immutable`
- Casos: con `RecompositionCounter`, la inestable se recompone aunque no cambie nada visible y la estable no (o anota
  si el *strong skipping* de Compose 2.x lo evita). Responde en un comentario qué es la estabilidad, `@Stable`,
  `@Immutable` y qué cambió con *strong skipping*.

**14 🟡 `LaunchedEffect` con clave.** Pedir datos al cambiar de ticker.
- Firma: una pantalla de detalle con `LaunchedEffect(symbol) { history = load(symbol) }` y un `load` falso que cuenta
  llamadas
- Casos: cambiar de símbolo llama otra vez; recomponer por otro motivo, no.

**15 🟡 `derivedStateOf`.** Leer menos.
- Firma: un encabezado que muestra "En ganancia" o "En pérdida" según el total del P&L, con `derivedStateOf`
- Casos: cambiar un precio sin cambiar el signo del total no recompone el encabezado (cuéntalo).

**16 🟡 Un `StateFlow` de precios.** `collectAsState`.
- Firma: un `PriceFeed` que emite cada 100 ms en un `TestScope`, y la UI con `collectAsState`
- Casos: con el reloj de la prueba de Compose (`mainClock.advanceTimeBy`) se ven tres precios distintos.

**17 🟡 Resaltado que se apaga.** Una animación de color.
- Firma: el fondo de la fila vuelve a transparente 1 s después del cambio (`animateColorAsState` o `LaunchedEffect`)
- Casos: con `mainClock.autoAdvance = false` y `advanceTimeBy`, el resaltado está a los 0 ms y no a los 1000 ms.

**18 🟡 Lista larga.** `LazyColumn` con claves.
- Firma: 1 000 posiciones inventadas en el tablero
- Casos: `performScrollToNode(hasTestTag("row-T999"))` la encuentra; sin `key`, mover una fila arriba recompone de más
  (cuéntalo).

**19 🟡 Navegación entre pantallas.** Tablero y detalle.
- Firma: Navigation Compose multiplataforma (JetBrains, fijada en la sección: pide la versión) o un estado propio con
  `sealed interface Screen`
- Casos: tocar una fila abre el detalle; "Atrás" vuelve con la lista en el mismo lugar.

**20 🟡 🎤 Compose Multiplatform frente a Jetpack Compose.** Lo que cambia.
- Firma: un comentario y una prueba que use una API que está en los dos (por ejemplo `LazyColumn`) y una que solo está
  en escritorio (`Window`, en `jvmMain`)
- Casos: la prueba de la API común pasa. Responde: el mismo modelo y casi las mismas APIs; cambian los puntos de entrada
  (`Window`, `ComposeViewport`, `ComposeUIViewController`), los recursos y la madurez por plataforma.

**21 🟡 Teclado en escritorio.** Atajos.
- Firma: `Ctrl+R` refresca precios en la ventana (`onPreviewKeyEvent`)
- Casos: una prueba con `performKeyInput` (o el evento a mano) llama al refresco una vez.

**22 🟡 Temas claro y oscuro.** `MaterialTheme`.
- Firma: `App(dark: Boolean)` con dos esquemas de color de Material 3
- Casos: el color de fondo cambia; los colores de ganancia y pérdida se leen en los dos.

**23 🟡 Un `ViewModel` con estado de carga.** `sealed` para la UI.
- Firma: `sealed interface UiState { Loading; Ready(state); Failed(message) }` en `PortfolioViewModel`
- Casos: la UI muestra un indicador, luego la tabla, y un error si el feed falla.

**24 🟡 Accesibilidad.** Semántica.
- Firma: cada fila con `contentDescription` legible ("ACME, 10 acciones, ganancia 51.20")
- Casos: `onNodeWithContentDescription(...)` encuentra las tres filas.

**25 🟡 Una imagen de recursos.** `Res.drawable`.
- Firma: un ícono vectorial por ticker en `composeResources/drawable` y `painterResource`
- Casos: cada fila muestra su ícono (por `testTag`); un ticker sin ícono usa uno genérico.

**26 🟡 Probar sin la UI.** El estado como función pura.
- Firma: pruebas de `portfolioStates` con `flowOf` de varios mapas de precios (sin Compose)
- Casos: el cambio marca +1, -1 y 0; un ticker sin precio usa el costo.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Dónde vive el estado?** *State hoisting*.
- Firma: refactoriza el contador del 05 y el orden del 08 para que el estado viva arriba (`PortfolioScreen(state,
  onSortChange)`), y las filas sean sin estado
- Casos: las pruebas pasan con estados falsos sin `ViewModel`. Responde en un comentario por qué subir el estado facilita
  probar y reusar, y cuándo un `remember` local está bien.

**28 🟠 Un gráfico con `Canvas`.** El precio en el tiempo.
- Firma: `@Composable fun Sparkline(prices: List<Cents>)` dibujado con `Canvas`
- Casos: una prueba de captura (`captureToImage()`) comprueba que el píxel del último punto no es transparente.

**29 🟠 Recomposición de la lista entera.** El error de leer arriba.
- Firma: una versión mala que lee `state.rows` en `PortfolioScreen` para calcular algo de cada fila, frente a la buena
- Casos: con `RecompositionCounter`, la mala recompone todas las filas al cambiar una; la buena, una.

**30 🟠 La misma app en iOS.** El framework y un `UIViewController`.
- Firma: un proyecto de Xcode mínimo (o el *template* de Compose Multiplatform) que muestra `MainViewController()`
- Casos: corre en el simulador; anota los pasos y qué tardó la primera compilación de Kotlin/Native.

**31 🟠 Medir el bundle web.** Lo que pesa Compose en Wasm.
- Firma: corre `:composemp:wasmJsBrowserDistribution` y mide los archivos de `build/dist/wasmJs/productionExecutable`
- Casos: una tabla (el `.wasm` de Skiko, el de la app y el `.js`); compara con el `web` de la lección siguiente y
  explica de dónde sale la diferencia.

**32 🟠 Un `StateFlow` desde Ktor.** Precios por WebSocket.
- Firma: un `PriceFeed` que lee de un WebSocket de Ktor (el servidor de `10-ktor`, si está corriendo, o un `MockEngine`)
- Casos: con el falso, tres mensajes cambian tres filas; al cerrar la conexión, la UI muestra "Desconectado".

**33 🟠 🎤 ¿Compartir la UI?** El costo.
- Firma: un comentario con lo que viste al correr el tablero en escritorio, web e iOS (tamaño, arranque, fuentes,
  desplazamiento) y una prueba por cada diferencia que se pueda probar en la JVM
- Casos: al menos dos pruebas. Responde: cuándo compartir la UI (herramientas internas, apps chicas, equipo único) y
  cuándo solo la lógica (apps de consumo con UI muy nativa).

**34 🟠 Arrastrar para reordenar.** Gestos.
- Firma: la lista de seguimiento ordenable con arrastre (`detectDragGestures`)
- Casos: con `performTouchInput { swipe(...) }`, la fila pasa al primer lugar.

**35 🟠 Pruebas de captura.** Imágenes de referencia.
- Firma: guarda en `src/jvmTest/resources` una captura del tablero con `samplePrices` y compárala con `captureToImage()`
  (tolerancia por píxel)
- Casos: cambiar el color de ganancia hace fallar la prueba; regenerar con una propiedad.

**36 🟠 Internacionalización.** Recursos por idioma.
- Firma: `composeResources/values-en/strings.xml` con los textos en inglés y una forma de forzar el idioma en la prueba
- Casos: el título cambia entre "Portafolio" y "Portfolio".

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un tablero de órdenes en vivo.** El libro de órdenes en pantalla.
- Firma: una pantalla con las cinco mejores compras y ventas del `OrderBook` de `:kmp`, alimentada por órdenes al azar
- Casos: la mejor compra siempre debajo de la mejor venta; las filas que cambian se resaltan; nada recompone de más.

**38 🔴 Un `Composable` propio de bajo nivel.** `Layout`.
- Firma: un `Layout` que acomoda las celdas de una tabla con columnas de ancho igual al contenido más ancho
- Casos: con textos de largo distinto, las columnas quedan alineadas (mide posiciones en la prueba).

**39 🔴 La app de escritorio empaquetada.** `nativeDistributions`.
- Firma: configura `compose.desktop.application.nativeDistributions` (DMG en macOS) y empaqueta
- Casos: el instalador se genera; anota tamaño y qué JRE incluye (relaciona con `08 · packaging`).

**40 🔴 Tres apps, un `ViewModel`.** Compartir hasta el estado.
- Firma: el mismo `PortfolioViewModel` usado por escritorio, Wasm e iOS, con su ciclo de vida en cada uno
- Casos: en escritorio y Wasm se ven los mismos precios; documenta qué hace `viewModelScope` en cada plataforma.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Tablero de portafolio en tres plataformas.** La misma UI de Compose en escritorio, iOS y Wasm, alimentada por un
`StateFlow` de precios.
- Firma: el tablero completo (posiciones, último precio, P&L, total, resaltado al cambiar el precio, orden) en
  `commonMain`, con los tres puntos de entrada y un `StateFlow` de precios que no sabe de plataformas
- **Se verifica con:** pruebas de UI con `runComposeUiTest` (filas, orden, resaltado al cambiar el precio) y los tres
  targets compilando en una tarea de verificación (como `:composemp:compileAllTargets`).

[↑ Volver al índice](#índice)
