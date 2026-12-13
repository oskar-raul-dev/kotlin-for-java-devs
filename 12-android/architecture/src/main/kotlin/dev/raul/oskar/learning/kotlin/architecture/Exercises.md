# Ejercicios: ViewModel, `StateFlow` y navegación

<!-- toc -->
## Índice

- [Ejercicios: ViewModel, `StateFlow` y navegación](#ejercicios-viewmodel-stateflow-y-navegación)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `architecture` · **Dónde se resuelven:** `architecture/src/main/kotlin/.../architecture/practice/ExNN<Nombre>.kt`
> y su prueba en `architecture/src/test/kotlin/.../architecture/practice/ExNN<Nombre>Test.kt` ·
> **Correr:** `./gradlew -p 12-android :architecture:testDebugUnitTest --tests '*.architecture.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`MovementsViewModel`, `MovementsUi`, `MovementsEvent`, `LeakyStateViewModel`,
> `MessageAsStateViewModel`, `AccountsRoute`, `MovementsRoute`, `BankNavHost`, `MovementsScreen`) y de `:cases`
> (`FakeBankApi`, `TransferRules`, `Money`). Las pruebas de `ViewModel` corren en la JVM con `runTest`, Turbine y la regla
> `MainDispatcherRule` (copia su idea); las de navegación y UI, con Robolectric (`@RunWith(AndroidJUnit4::class)`). El ⚡
> es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es flujo unidireccional?** Una respuesta con código.
- Firma: un `CounterViewModel` con `StateFlow<Int>` y una función `increment()`, y su pantalla
- Casos: la pantalla nunca escribe el estado; solo llama a `increment`. Responde en un comentario: el estado baja del
  `ViewModel` a la UI, los eventos suben de la UI al `ViewModel`, y hay una sola fuente de verdad.

**02 🟢 Estados como `sealed interface`.** Uno más.
- Firma: agrega `MovementsUi.Empty` cuando la cuenta no tiene movimientos
- Casos: una cuenta sin movimientos emite `Loading` → `Empty`; con uno, `Content`.

**03 🟢 `asStateFlow`.** Cerrar el estado.
- Firma: arregla `LeakyStateViewModel` para exponer `StateFlow<String>` y una función `reset()`
- Casos: la prueba ya no puede asignar el valor desde afuera (no compila: déjalo en un comentario) y `reset()` funciona.

**04 🟢 Turbine paso a paso.** La secuencia exacta.
- Firma: una prueba de `MovementsViewModel` con `awaitItem()` y `expectNoEvents()`
- Casos: tras `Content` no llega nada más; comenta qué hace `cancelAndIgnoreRemainingEvents`.

**05 🟢 `Dispatchers.Main` en la JVM.** Sin la regla.
- Firma: una prueba que crea `MovementsViewModel` sin `MainDispatcherRule`
- Casos: copia el error ("Module with the Main dispatcher is missing") y explica por qué en la JVM no hay hilo principal.

**06 🟢 🎤 `StateFlow` frente a `LiveData`.** Lado a lado.
- Firma: el mismo estado expuesto como `LiveData` y como `StateFlow` (agrega `lifecycle-livedata-ktx`, pidiendo la versión)
- Casos: los dos llegan a la pantalla. Responde en un comentario: `StateFlow` es Kotlin puro (se prueba sin Android, tiene
  valor inicial y operadores de `Flow`), `LiveData` es de Android y sabe del ciclo de vida; con
  `collectAsStateWithLifecycle` el `StateFlow` lo sabe también.

**07 🟢 Un evento de la vista.** Refrescar.
- Firma: un botón "Refrescar" en `MovementsScreen` que llama a `vm.refresh()`
- Casos: prueba de UI que toca el botón y ve el movimiento nuevo (agrégalo al servidor falso antes).

**08 🟢 Ruta con dos argumentos.** Tipada.
- Firma: `@Serializable data class MovementRoute(val accountId: String, val entryId: Long)` y su destino
- Casos: navegar a ella deja los dos argumentos en la entrada de la pila.

**09 🟢 Volver.** `popBackStack`.
- Firma: el botón "Volver" de `MovementsScreen` con `TestNavHostController`
- Casos: tras volver, la ruta actual es `AccountsRoute`; volver otra vez desde el inicio devuelve `false`.

**10 🟢 El `ViewModel` de cada destino.** Vive con su entrada.
- Firma: una prueba que navega a los movimientos de dos cuentas seguidas y compara los `ViewModel`
- Casos: son distintos; volver a la primera conserva el suyo mientras su entrada siga en la pila.

**11 🟢 Validación en el `ViewModel`.** Las reglas del Banco.
- Firma: `FormViewModel` con `StateFlow<List<RuleViolation>>` que valida con `TransferRules` en cada cambio
- Casos: un monto inválido y una cuenta inválida dan dos errores; corregidos, ninguno.

**12 🟢 `SavedStateHandle` en el `ViewModel`.** El borrador.
- Firma: `FormViewModel(savedState: SavedStateHandle)` que guarda el monto escrito
- Casos: un `ViewModel` nuevo con el mismo `SavedStateHandle` recupera el borrador (la muerte del proceso de `android`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo manejas un evento de una sola vez?** Tres formas.
- Firma: el aviso "Transferencia enviada" con un `Channel`, con un `SharedFlow(replay = 0)` y como estado que la vista
  confirma (`onMessageShown()`)
- Casos: ninguno se repite tras "rotar" (un colector nuevo); el `SharedFlow` lo pierde si no hay nadie escuchando
  (muéstralo). Responde en un comentario qué recomienda hoy la guía oficial y por qué.

**14 🟡 Combinar flujos.** Cuenta y movimientos.
- Firma: un estado que combina dos `Flow` del repositorio con `combine` y se expone con `stateIn(viewModelScope,
  WhileSubscribed(5_000), Loading)`
- Casos: sin colectores, el flujo de arriba se detiene a los 5 s (reloj virtual); con uno, sigue.

**15 🟡 `WhileSubscribed` y la rotación.** Por qué 5 segundos.
- Firma: la prueba del 14 con un colector que se va y vuelve a los 2 s (una rotación) y otro a los 10 s (segundo plano)
- Casos: tras 2 s no se reinició la carga; tras 10 s sí. Explica el número.

**16 🟡 Reintento con espera.** Ante errores de red.
- Firma: `load()` que reintenta 3 veces con espera exponencial (`delay`) antes de `Error`
- Casos: con el reloj virtual, el tiempo total es 1 + 2 + 4 s; si la tercera funciona, termina en `Content`.

**17 🟡 Cancelar lo que ya no importa.** `collectLatest`.
- Firma: buscar movimientos por texto: cada letra nueva cancela la búsqueda anterior (`flatMapLatest`) y espera 300 ms
  (`debounce`)
- Casos: escribir "pago" rápido hace una sola búsqueda (cuéntalas en el servidor falso).

**18 🟡 Navegar desde el `ViewModel`.** Sin que conozca la navegación.
- Firma: un evento `NavigateToReceipt(entryId)` por `Channel` que la pantalla convierte en `nav.navigate(...)`
- Casos: prueba de navegación que termina en el recibo con el id correcto.

**19 🟡 El límite del `Bundle`.** Argumentos grandes.
- Firma: una ruta con la lista de movimientos como argumento (serializada) frente a una con el id
- Casos: mide el tamaño del `Bundle` de cada una; comenta el límite (~1 MB de la transacción) y por qué se pasan ids.

**20 🟡 🎤 ¿Por qué el `ViewModel` no debe tener el `Context` de la `Activity`?** Medirlo.
- Firma: un `ViewModel` de práctica que guarda la Activity y una prueba con `recreate()`
- Casos: tras rotar, el `ViewModel` sigue apuntando a la Activity destruida. Responde en un comentario qué usar si hace
  falta un `Context` (`AndroidViewModel` con `Application`, o mejor inyectar lo que se necesita).

**21 🟡 `collectAsState` frente a `collectAsStateWithLifecycle`.** En segundo plano.
- Firma: una pantalla con cada una sobre `priceFeed` y un `LifecycleOwner` de prueba
- Casos: en `CREATED`, la primera sigue recolectando y la segunda no (cuenta ticks).

**22 🟡 Gráfico anidado.** Un flujo dentro de otro.
- Firma: un `navigation<TransferGraph>(startDestination = …)` con formulario y confirmación
- Casos: salir del gráfico con `popBackStack<TransferGraph>(inclusive = true)` vuelve a la cuenta.

**23 🟡 Resultado de una pantalla.** Volver con un valor.
- Firma: la pantalla de elegir cuenta de destino que devuelve el id por `previousBackStackEntry?.savedStateHandle`
- Casos: al volver, el formulario tiene la cuenta elegida.

**24 🟡 Deep link.** Entrar directo a los movimientos.
- Firma: `deepLinks = listOf(navDeepLink<MovementsRoute>(basePath = "banco://movimientos"))`
- Casos: `nav.navigate(Uri.parse("banco://movimientos/ACC-00005678-39"))` abre la cuenta correcta.

**25 🟡 Un repositorio entre el `ViewModel` y el servidor.** Una capa.
- Firma: `MovementsRepository(api)` con `refresh()` y `movements(): Flow`, y el `ViewModel` que solo habla con él
- Casos: las pruebas del `ViewModel` usan un repositorio falso, sin servidor.

**26 🟡 Errores tipados.** Del servidor a la pantalla.
- Firma: `sealed interface LoadError { Network; NotFound }` mapeado desde las excepciones del servidor falso
- Casos: sin red → `Network`; cuenta inexistente → `NotFound`; cada uno con su texto en la pantalla.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 MVVM, MVI y MVP.** El mismo flujo, tres patrones.
- Firma: la pantalla de movimientos con un presentador que llama a la vista (MVP), con `ViewModel` + `StateFlow`
  (MVVM) y con un `reduce(state, intent)` puro (MVI)
- Casos: las tres pasan las mismas pruebas de comportamiento. Responde en un comentario qué cambia en pruebas, estado y
  fugas.

**28 🟠 Un reductor puro.** El estado como función.
- Firma: `fun reduce(state: MovementsUi, event: Event): MovementsUi` sin corrutinas, y el `ViewModel` que solo lo aplica
- Casos: pruebas del reductor sin `runTest` para cada transición; una transición inválida no cambia el estado.

**29 🟠 Estado guardado sin perder la carga.** Mezclar `SavedStateHandle` y red.
- Firma: el filtro de movimientos en el `SavedStateHandle` y los datos en el `ViewModel`
- Casos: tras la muerte del proceso, el filtro vuelve y los datos se recargan ya filtrados.

**30 🟠 Navegación probada de punta a punta.** Con UI.
- Firma: una prueba de UI (Robolectric) que toca la cuenta, ve los movimientos, refresca y vuelve
- Casos: cada paso con `testTag`; sin `Thread.sleep`.

**31 🟠 Concurrencia en el `ViewModel`.** Dos refrescos a la vez.
- Firma: `refresh()` llamado dos veces seguidas con latencia en el servidor
- Casos: con un `Mutex` (o cancelando el anterior) solo se hace una carga; sin protección, dos. Mide con el contador del
  servidor.

**32 🟠 `SavedStateHandle` con tipos propios.** Un `Parcelable` o JSON.
- Firma: el filtro como `data class` guardada con kotlinx-serialization en el `SavedStateHandle`
- Casos: sobrevive a la muerte del proceso; comenta el costo frente a guardar campos sueltos.

**33 🟠 🎤 ¿Dónde vive cada estado?** Una tabla con pruebas.
- Firma: para la pantalla de transferencia, decide dónde vive: lo escrito, la validación, el saldo, el aviso, la pila de
  navegación
- Casos: una prueba por decisión (rotación y muerte del proceso). Responde en un comentario por qué el saldo no va en el
  `SavedStateHandle`.

**34 🟠 Multi-ventana.** Dos instancias de la pantalla.
- Firma: dos `ViewModelStoreOwner` distintos con el mismo repositorio
- Casos: un refresco en una pantalla se ve en la otra porque las dos observan la misma fuente (`StateFlow` compartido en
  el repositorio).

**35 🟠 Pruebas de pantalla con un `ViewModel` falso.** Sin red.
- Firma: `MovementsScreen` recibiendo `StateFlow<MovementsUi>` y lambdas en vez del `ViewModel`
- Casos: una prueba de UI por estado, sin corrutinas ni servidor; comenta qué ganas al separar la pantalla del `ViewModel`.

**36 🟠 La navegación como estado.** Sin Navigation Compose.
- Firma: una pila de rutas propia (`StateFlow<List<Route>>`) en un `ViewModel` raíz y un `when` que dibuja la cima
- Casos: navegar, volver y sobrevivir a la muerte del proceso (pila serializada); compara con Navigation Compose.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini `ViewModel`.** Lo que hace la librería.
- Firma: `MyViewModelStore`, `MyViewModel` con su `CoroutineScope` y un `MyStoreOwner` que sobrevive a una "rotación"
  simulada
- Casos: el `ViewModel` sobrevive a la rotación y su scope se cancela al limpiar el store; comenta cómo lo hace
  `ComponentActivity` de verdad (`NonConfigurationInstances`).

**38 🔴 Un `Flow` de pantalla probado con reloj virtual.** Todo determinista.
- Firma: el feed de precios con `debounce`, `sample` y reintento, probado con `runTest` y `advanceTimeBy`
- Casos: la secuencia exacta de estados con tiempos exactos; sin `delay` real.

**39 🔴 Arquitectura en módulos.** `feature` y `core`.
- Firma: separa la lección en módulos de Gradle (`:architecture:core`, `:architecture:feature-movements`) con la
  dependencia en un solo sentido
- Casos: el módulo `core` no depende de Android UI; una prueba de arquitectura (o el build) lo verifica.

**40 🔴 La app del cliente, flujo completo.** Saldo, movimientos y transferencia.
- Firma: un gráfico de navegación con las tres pantallas sobre `FakeBankApi`, con UDF en cada una
- Casos: una prueba de UI de punta a punta (transferir y ver el movimiento nuevo y el saldo nuevo).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Flujo de transferencia con UDF.** `ViewModel`, estados (`Editing`, `Confirming`, `Done`, `Failed`) y navegación.
- Firma: un `TransferViewModel` con `StateFlow<TransferUi>` y eventos de la vista (`onAmountChange`, `onContinue`,
  `onConfirm`, `onBack`), validación con `TransferRules`, envío al `BankApi` con clave de idempotencia, y la navegación
  formulario → confirmación → resultado
- **Se verifica con:** pruebas del `ViewModel` con `runTest` y Turbine (la secuencia exacta de estados, también ante un
  error de red) y una prueba de navegación.

[↑ Volver al índice](#índice)
