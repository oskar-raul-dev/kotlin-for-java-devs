# Ejercicios: Activity y ciclo de vida

<!-- toc -->
## Índice

- [Ejercicios: Activity y ciclo de vida](#ejercicios-activity-y-ciclo-de-vida)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `android` · **Dónde se resuelven:** `android/src/main/kotlin/.../android/practice/ExNN<Nombre>.kt` y su
> prueba en `android/src/test/kotlin/.../android/practice/ExNN<Nombre>Test.kt` (Robolectric, en la JVM) ·
> **Correr:** `./gradlew -p 12-android :android:testDebugUnitTest --tests '*.android.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`AccountActivity`, `AccountViewModel`, `LifecycleLog`, `LeakyHolder`, `SafeHolder`,
> `MainThread`, `slowRead`, `Permissions`, `BankApp`) y los casos de `:cases` (`FakeBankApi`, `Money`,
> `TransferRules`, `referencePrices`). Las pruebas de Android van en `src/test` con `@RunWith(AndroidJUnit4::class)` (JUnit
> 4, Robolectric); `ActivityScenario.recreate()` simula una rotación y `Robolectric.buildActivity(...).setup(bundle)` la
> muerte del proceso. Las instrumentadas (`src/androidTest`) se corren a mano en el emulador. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué pasa al rotar la pantalla?** Una respuesta con pruebas.
- Firma: una prueba que guarda la instancia de `AccountActivity`, llama a `scenario.recreate()` y compara
- Casos: la instancia es otra; `LifecycleLog` de la primera termina en `onDestroy`. Responde en un comentario: la
  configuración cambió, el sistema destruye y recrea la Activity; lo que vive en sus campos se pierde, el `ViewModel`
  sobrevive (su `ViewModelStore` se retiene) y el estado guardado vuelve en el `Bundle`.

**02 🟢 El orden del ciclo de vida.** Ir y volver de segundo plano.
- Firma: una prueba con `scenario.moveToState(CREATED)` y luego `RESUMED`
- Casos: el registro tiene `onPause`, `onStop`, `onStart`, `onResume` en ese orden (sin `onDestroy`).

**03 🟢 Un `String` con formato.** Recursos.
- Firma: un recurso nuevo `movements_count` con un plural (`<plurals>`) y `fun movementsLabel(context: Context, n: Int): String`
- Casos: 0, 1 y 5 movimientos dan el texto correcto en español.

**04 🟢 El `Context` correcto.** `applicationContext`.
- Firma: `fun appName(context: Context): String`
- Casos: devuelve lo mismo con el `Context` de la Activity y con el de la `Application`; comenta cuál guardarías.

**05 🟢 `rememberSaveable` frente a `remember`.** En Compose.
- Firma: un `@Composable fun DraftField()` con dos campos de texto, uno con `remember` y otro con `rememberSaveable`
- Casos: tras `recreate()`, el de `rememberSaveable` conserva su texto y el otro no (prueba de UI con
  `createAndroidComposeRule`).

**06 🟢 🎤 ¿Por qué no guardar un `Context` en un singleton?** Medirlo.
- Firma: una prueba que llama 10 veces a `recreate()` con una Activity que se registra en `LeakyHolder`
- Casos: `LeakyHolder` retiene la última destruida. Responde en un comentario qué retiene una Activity (vistas,
  recursos, todo su árbol) y por qué con `applicationContext` no pasa.

**07 🟢 Un permiso nuevo.** Declararlo y comprobarlo.
- Firma: agrega `ACCESS_NETWORK_STATE` al manifiesto y `fun canReadNetworkState(context: Context): Boolean`
- Casos: negado hasta concederlo con `shadowOf(app).grantPermissions(...)`; comenta la diferencia con un dispositivo.

**08 🟢 La `Application`.** Lo que vive con el proceso.
- Firma: un contador de arranques en `BankApp` (`onCreate`)
- Casos: rotar no lo incrementa; crear otra Activity tampoco.

**09 🟢 `SavedStateHandle` con valor por defecto.** Leer sin haber guardado.
- Firma: `AccountViewModel(SavedStateHandle(), …)` y `selectedTicker.value`
- Casos: sin estado previo es `"AAPL"`; con `mapOf("selectedTicker" to "NVDA")` es `"NVDA"`.

**10 🟢 Una corrutina atada al ciclo de vida.** `lifecycleScope`.
- Firma: en una Activity de práctica, `lifecycleScope.launch { … }` que cuenta segundos
- Casos: al destruir la Activity, el contador deja de avanzar (la corrutina se canceló); comenta qué pasaría con
  `GlobalScope`.

**11 🟢 Recursos por idioma.** `values-en`.
- Firma: `res/values-en/strings.xml` con la traducción de `balance`
- Casos: con `@Config(qualifiers = "en")` el texto sale en inglés; sin calificador, en español.

**12 🟢 El hilo principal.** Saber dónde estás.
- Firma: `suspend fun whereAmI(): String` que devuelve el nombre del hilo dentro de `withContext(Dispatchers.IO)`
- Casos: no es el hilo principal; `MainThread.isCurrent()` es falso adentro y verdadero afuera.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo sobrevive el estado a la muerte del proceso?** Las tres formas.
- Firma: una prueba con tres valores: uno en un campo, uno en el `ViewModel` y uno en el `SavedStateHandle`, y el ciclo
  `saveInstanceState` → `destroy` → `setup(bundle)`
- Casos: solo el del `SavedStateHandle` vuelve. Responde en un comentario: el sistema guarda el `Bundle` de cada
  pantalla y mata el proceso; al volver recrea la pila de pantallas desde los `Bundle`, no desde la memoria.

**14 🟡 Un `Parcelable` en el estado.** Más que tipos simples.
- Firma: `@Parcelize data class Draft(val to: String, val amount: String) : Parcelable` guardado en el `SavedStateHandle`
- Casos: sobrevive a la muerte del proceso. Comenta qué hace el plugin `kotlin-parcelize` (y pruébalo agregándolo).

**15 🟡 El límite del `Bundle`.** No todo cabe.
- Firma: una prueba que guarda 2 MB en el `SavedStateHandle` y llama a `saveInstanceState`
- Casos: copia lo que pasa en Robolectric y explica la `TransactionTooLargeException` de un dispositivo; qué guardar en
  su lugar (un id, no el objeto).

**16 🟡 Saldo que no se pide dos veces.** El `ViewModel` en la rotación.
- Firma: un `FakeBankApi` envoltorio que cuenta llamadas a `account`
- Casos: abrir la pantalla y rotar tres veces → una llamada; morir el proceso y volver → dos.

**17 🟡 Un `Flow` que respeta el ciclo de vida.** `repeatOnLifecycle`.
- Firma: en una Activity de práctica, `lifecycleScope.launch { repeatOnLifecycle(STARTED) { priceFeed(...).collect { … } } }`
- Casos: al pasar a `CREATED` (segundo plano) deja de recolectar; al volver a `STARTED`, sigue. Cuenta los ticks.

**18 🟡 Una pantalla que pide un permiso.** `registerForActivityResult`.
- Firma: una Activity que pide `POST_NOTIFICATIONS` con `ActivityResultContracts.RequestPermission()`
- Casos: con el permiso concedido por la prueba, muestra "avisos activos"; negado, "avisos apagados".

**19 🟡 Cambiar de pantalla con un `Intent`.** Extras tipados.
- Firma: `MovementsActivity` que recibe el id de cuenta por `Intent` y `fun intentFor(context: Context, accountId: String): Intent`
- Casos: `ActivityScenario.launch(intentFor(...))` muestra el id; sin el extra, la Activity termina sola.

**20 🟡 🎤 Trabajo largo en el hilo principal.** El ANR.
- Firma: una prueba que mide cuánto tarda el hilo principal en atender un `Handler.post` mientras otra tarea lo bloquea
  2 s
- Casos: el `post` espera los 2 s. Responde en un comentario qué es un ANR, cuántos segundos tolera el sistema y cómo lo
  evitan `Dispatchers.IO` y `viewModelScope`.

**21 🟡 StrictMode.** Que el sistema te avise.
- Firma: en `BankApp.onCreate`, `StrictMode.setThreadPolicy(...detectDiskReads().penaltyLog())` solo en debug
- Casos: una lectura de archivo en el hilo principal deja un registro (búscalo con `ShadowLog`).

**22 🟡 La pantalla en primer plano.** `onResume` y `onPause`.
- Firma: un `DefaultLifecycleObserver` que mide el tiempo en primer plano
- Casos: con `moveToState` simulado y un reloj falso, suma solo el tiempo entre `onResume` y `onPause`.

**23 🟡 Configuración que no recrea.** `android:configChanges`.
- Firma: una Activity de práctica con `android:configChanges="orientation|screenSize"` y `onConfigurationChanged`
- Casos: rotar (con `RuntimeEnvironment.setQualifiers("+land")`) no recrea la instancia. Comenta por qué la guía oficial
  desaconseja usarlo como arreglo.

**24 🟡 El ViewModel no conoce la Activity.** Fábrica con `Application`.
- Firma: un `AndroidViewModel` de práctica que lee un recurso con el `Application`
- Casos: funciona tras rotar y no retiene la Activity (compruébalo con `WeakReference` y `System.gc()` en la prueba).

**25 🟡 Procesos y `adb`.** Simular la muerte en un dispositivo.
- Firma: un comentario con los pasos (`adb shell am kill`, o "No conservar actividades" en las opciones de desarrollo)
  y una prueba instrumentada en `src/androidTest` que pasa en el emulador
- Casos: la prueba de Robolectric y la instrumentada dicen lo mismo del `SavedStateHandle`.

**26 🟡 El ticker elegido, validado.** Estado que no se corrompe.
- Firma: `fun select(ticker: String)` que ignora tickers que no están en `referencePrices`
- Casos: un ticker inválido no cambia el estado guardado; uno válido sí, y sobrevive a la muerte del proceso.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Rotación frente a muerte del proceso.** Una tabla probada.
- Firma: una prueba por fila de una tabla: campo, `remember`, `rememberSaveable`, `ViewModel`, `SavedStateHandle`, base
  local, frente a rotación y muerte del proceso
- Casos: cada celda la demuestra una prueba. Responde en un comentario cuál elegir para el formulario, para el saldo y
  para el historial.

**28 🟠 Una fuga encontrada con LeakCanary.** El detector de verdad.
- Firma: agrega LeakCanary (pide la versión antes) en `debugImplementation` y provoca la fuga de `LeakyHolder` en el
  emulador
- Casos: copia la traza de LeakCanary en un comentario y explica cada eslabón.

**29 🟠 Una Activity sin Compose.** Vistas clásicas con ViewBinding.
- Firma: `viewBinding = true` en el módulo y una Activity con `activity_balance.xml` que muestra el saldo
- Casos: prueba de Robolectric que lee el `TextView`; comenta qué reemplazó a `findViewById` y a los *synthetics* de
  `20 · android14`.

**30 🟠 Dos Activities y la pila.** `launchMode` y `FLAG_ACTIVITY_CLEAR_TOP`.
- Firma: tres Activities de práctica y una prueba que revisa la pila con `ShadowApplication.getNextStartedActivity`
- Casos: volver al inicio con `CLEAR_TOP` no deja copias; comenta cuándo usarías `singleTop`.

**31 🟠 Guardar en `onStop`.** Que no se pierda un borrador.
- Firma: un observador que, al pasar por `onStop`, guarda el borrador en un archivo del `filesDir` (en `Dispatchers.IO`)
- Casos: matar el proceso después de `onStop` no pierde el borrador; antes de `onStop` sí (y comenta por qué el sistema
  ya no garantiza `onDestroy`).

**32 🟠 Pantallas grandes.** Recursos por tamaño.
- Firma: `res/values-w600dp/dimens.xml` y una pantalla que muestra lista y detalle lado a lado en tablet
- Casos: con `@Config(qualifiers = "w800dp")` aparecen los dos paneles; en teléfono, uno.

**33 🟠 🎤 El `Context` en Android frente a Java.** Qué es y qué no.
- Firma: un comentario y pruebas que obtienen con el `Context`: un recurso, un archivo privado, un servicio del sistema
  (`ConnectivityManager`) y el `PackageManager`
- Casos: las cuatro funcionan en Robolectric. Responde en un comentario por qué en Java de servidor no existe y qué
  piezas de Java reemplaza (`System.getProperty`, el classpath, JNDI).

**34 🟠 Medir el arranque.** Frío, tibio y caliente.
- Firma: un registro de tiempos en `BankApp.onCreate` y en el primer `onResume`, y su lectura con `adb shell am start -W`
  en el emulador
- Casos: anota los tres tiempos y qué hace a cada uno más lento; comenta qué medirías con Macrobenchmark.

**35 🟠 Un `BroadcastReceiver` de red.** Escuchar al sistema.
- Firma: `ConnectivityManager.registerDefaultNetworkCallback` registrado en `onStart` y quitado en `onStop`
- Casos: sin quitarlo, rotar deja un callback por cada instancia (cuéntalos con un contador estático): la fuga del
  oyente.

**36 🟠 Edge-to-edge.** Las barras del sistema.
- Firma: `enableEdgeToEdge()` en la Activity y `WindowInsets` aplicados al contenido de Compose
- Casos: con `targetSdk = 36` el contenido va detrás de las barras si no se aplican los *insets* (prueba de UI que
  mide el padding superior).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Restaurar una pila entera.** Varias pantallas tras la muerte del proceso.
- Firma: tres pantallas con estado propio y la secuencia guardar → matar → recrear de toda la pila
- Casos: las tres recuperan su estado guardado y ninguna su memoria; el orden de recreación es el esperado.

**38 🔴 Un ciclo de vida propio.** `LifecycleOwner` a mano.
- Firma: `class TransferSession : LifecycleOwner` con su `LifecycleRegistry`, y una corrutina atada a ella
- Casos: al pasar a `DESTROYED`, la corrutina se cancela y los observadores reciben el evento; comenta para qué sirve
  fuera de una Activity.

**39 🔴 Procesos múltiples.** `android:process`.
- Firma: un `Service` de práctica en otro proceso y un singleton compartido
- Casos: el singleton no se comparte (dos procesos, dos copias); prueba instrumentada que lo demuestra. Comenta qué
  usarías para comunicarlos.

**40 🔴 Del `main` de Java a la app.** El arranque, paso a paso.
- Firma: un documento corto (en un comentario) con lo que pasa desde que se toca el ícono hasta el primer frame
  (Zygote, `ActivityThread`, `Application.onCreate`, `onCreate`/`onStart`/`onResume`, `setContent`), con un registro de
  la app que lo confirma
- Casos: el registro de la app sigue el orden descrito; comenta dónde está el "`main`" que no escribiste.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Pantalla a prueba de rotación.** La pantalla de transferencia con el formulario a medio llenar.
- Firma: una `TransferActivity` (Compose) con cuenta de destino, monto y ticker elegido, validados con
  `TransferRules`, cuyo estado vive donde corresponde (lo que escribe el usuario en el `SavedStateHandle` o en
  `rememberSaveable`, los datos cargados en el `ViewModel`)
- **Se verifica con:** pruebas (Robolectric o en el emulador) que rotan y simulan la muerte del proceso, y comprueban que
  el formulario y el ticker elegido sobreviven.

[↑ Volver al índice](#índice)
