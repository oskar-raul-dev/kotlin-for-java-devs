# Ejercicios: Pruebas de Compose y Robolectric

<!-- toc -->
## Índice

- [Ejercicios: Pruebas de Compose y Robolectric](#ejercicios-pruebas-de-compose-y-robolectric)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `androidtesting` · **Dónde se resuelven:** `androidtesting/src/main/kotlin/.../androidtesting/practice/ExNN<Nombre>.kt`
> y su prueba en `androidtesting/src/test/kotlin/.../androidtesting/practice/ExNN<Nombre>Test.kt` (las instrumentadas, en
> `src/androidTest/.../practice/`) · **Correr:** `./gradlew -p 12-android :androidtesting:testDebugUnitTest --tests '*.androidtesting.practice.*'`
> (instrumentadas: `:androidtesting:connectedDebugAndroidTest` con un emulador arriba)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`BalanceViewModel`, `BalanceUi`, `BalanceScreen`, `BalanceActivity`, `BalanceViewActivity` con
> su `ActivityBalanceBinding`) y de `:cases` (`FakeBankApi`, `Money`). Los cuatro niveles: unidad en la JVM
> (`UnitLevelTest`), Robolectric (`RobolectricLevelTest`), UI de Compose en Robolectric (`ComposeLevelTest`) e
> instrumentadas en el emulador (`BalanceInstrumentedTest`). Todo en JUnit 4. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué pruebas en la JVM y qué en el dispositivo?** Una respuesta con pruebas.
- Firma: la misma comprobación ("muestra el saldo") en los cuatro niveles
- Casos: las cuatro pasan; anota el tiempo de cada una. Responde en un comentario: en la JVM, la lógica y la mayoría de
  la UI (rápido, determinista); en el dispositivo, lo que depende del sistema real (permisos, rendimiento, hardware,
  integraciones).

**02 🟢 Un estado más.** El de carga.
- Firma: una prueba de `BalanceScreen` con `BalanceUi.Loading`
- Casos: aparece el nodo `loading` y no el `balance`.

**03 🟢 `Dispatchers.setMain`.** Sin él.
- Firma: copia `UnitLevelTest` sin `setMain`
- Casos: copia el error y explica por qué en la JVM no hay hilo principal.

**04 🟢 Buscar por texto frente a `testTag`.** Los dos.
- Firma: dos pruebas del botón: por `onNodeWithText("Actualizar")` y por `onNodeWithTag("refresh")`
- Casos: con `@Config(qualifiers = "en")`, la primera falla y la segunda no.

**05 🟢 Una vista con ViewBinding.** Un campo más.
- Firma: agrega un `TextView` `owner` a `activity_balance.xml` y muéstralo en `BalanceViewActivity`
- Casos: `binding.owner` existe (generado) y la prueba de Robolectric lee "Ana".

**06 🟢 🎤 Robolectric frente a pruebas instrumentadas.** Una diferencia medida.
- Firma: la prueba de permisos de `12 · android` en Robolectric y en el emulador
- Casos: en Robolectric, `INTERNET` está negado hasta concederlo; en el emulador, concedido. Responde en un comentario qué
  simula Robolectric y qué no.

**07 🟢 Afirmaciones de semántica.** Más allá del texto.
- Firma: `assertIsEnabled`, `assertHasClickAction` y `assertContentDescriptionEquals` sobre el botón
- Casos: el botón está habilitado y es clickeable; agrega una descripción y compruébala.

**08 🟢 Imprimir el árbol.** Depurar una prueba.
- Firma: `rule.onRoot().printToLog("arbol")` y el registro con `ShadowLog`
- Casos: el árbol tiene los nodos con sus `testTag`; comenta para qué sirve `useUnmergedTree`.

**09 🟢 `ActivityScenario`.** Ciclo de vida en la prueba.
- Firma: `ActivityScenario.launch(BalanceViewActivity::class.java)` y `moveToState(CREATED)`
- Casos: tras volver a `RESUMED`, el saldo sigue en pantalla.

**10 🟢 Turbine con un error.** `awaitError`.
- Firma: un `Flow` del repositorio que falla y su prueba
- Casos: `awaitError()` devuelve la excepción esperada.

**11 🟢 El reloj de Compose.** Avanzar a mano.
- Firma: `rule.mainClock.autoAdvance = false` y un indicador animado
- Casos: con `advanceTimeBy(500)`, el estado intermedio se ve; comenta cuándo hace falta.

**12 🟢 Nombres de prueba.** Lo que dice el informe.
- Firma: una prueba con nombre entre comillas invertidas y otra en *camelCase* (como la instrumentada)
- Casos: las dos aparecen en el informe; comenta por qué las instrumentadas evitan espacios (nombres de método en el
  dispositivo, versiones viejas de Android).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo pruebas una pantalla de Compose?** De punta a punta.
- Firma: la pantalla sola (estado a mano) y la Activity entera (con `ViewModel` y servidor falso)
- Casos: las dos pruebas pasan; responde en un comentario qué gana cada una y por qué separar `BalanceScreen` del
  `ViewModel`.

**14 🟡 `waitUntil` frente a `Thread.sleep`.** La prueba que falla a veces.
- Firma: un servidor falso con latencia de 300 ms y dos pruebas: una con `Thread.sleep(200)` y otra con `waitUntil`
- Casos: la de `sleep` falla (o pasa de casualidad: córrela 20 veces y cuenta); la de `waitUntil`, siempre pasa.

**15 🟡 `IdlingResource` de Compose.** Que Compose espere tu trabajo.
- Firma: un `IdlingResource` registrado con `rule.registerIdlingResource` que está ocupado mientras el servidor responde
- Casos: sin `waitUntil`, la prueba espera sola a que termine la carga.

**16 🟡 Probar con el reloj virtual en la UI.** `StandardTestDispatcher` en la pantalla.
- Firma: inyecta el dispatcher del `ViewModel` y avanza el tiempo desde la prueba de UI
- Casos: el estado de carga se ve hasta que la prueba avanza el reloj.

**17 🟡 Pruebas de captura.** Que el aspecto no cambie.
- Firma: una prueba de captura de `BalanceScreen` con Roborazzi (pide la versión antes de agregarla)
- Casos: la captura dorada se guarda; cambiar el tamaño de letra la hace fallar.

**18 🟡 Espresso para la pantalla con vistas.** El nivel instrumentado clásico.
- Firma: una prueba en `src/androidTest` con `onView(withId(R.id.refresh)).perform(click())` (agrega `espresso-core` 3.7.0)
- Casos: corre en el emulador; comenta la diferencia con las pruebas de Compose.

**19 🟡 Robolectric con otra versión de Android.** `@Config(sdk = …)`.
- Firma: la misma prueba con `sdk = [26]` y con `sdk = [35]`
- Casos: pasan las dos; prueba algo que cambia entre versiones (los permisos de notificaciones).

**20 🟡 🎤 Pruebas frágiles.** Encontrarlas y arreglarlas.
- Firma: tres pruebas frágiles a propósito (orden, tiempo, estado compartido entre pruebas por un `object`) y sus arreglos
- Casos: cada arreglo pasa 20 veces seguidas. Responde en un comentario de dónde viene la fragilidad en Android.

**21 🟡 Estado global entre pruebas.** `BalanceActivity.api`.
- Firma: dos pruebas que cambian `BalanceActivity.api` sin restaurarlo
- Casos: el orden importa (muéstralo); arréglalo con una regla que lo restaure, o mejor con inyección (`di`).

**22 🟡 Pantalla rotada en la prueba.** `StateRestorationTester`.
- Firma: `StateRestorationTester` con una pantalla que usa `rememberSaveable`
- Casos: `emulateSavedInstanceStateRestore()` conserva el valor.

**23 🟡 Accesibilidad automática.** `enableAccessibilityChecks`.
- Firma: los chequeos de accesibilidad de Compose o de Espresso activados en una prueba
- Casos: un botón sin descripción ni texto hace fallar la prueba; arreglarlo la hace pasar.

**24 🟡 Pruebas parametrizadas.** Varios saldos.
- Firma: `@RunWith(ParameterizedRobolectricTestRunner::class)` con tres saldos
- Casos: cada saldo se muestra con su formato.

**25 🟡 Cobertura.** Qué se probó.
- Firma: `enableUnitTestCoverage = true` en el `buildType` debug y el informe de Jacoco (`createDebugUnitTestCoverageReport`)
- Casos: anota la cobertura de `BalanceViewModel`; comenta por qué las instrumentadas van en otro informe.

**26 🟡 Un servidor falso en la red.** MockWebServer.
- Firma: un `BankApi` sobre HTTP (Ktor cliente o `HttpURLConnection`) contra MockWebServer (pide las versiones)
- Casos: la pantalla muestra el saldo que responde el servidor falso; un 500 muestra el error.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 La pirámide de pruebas.** Medida.
- Firma: 20 pruebas de unidad, 5 de Robolectric, 5 de Compose y 2 instrumentadas para la app de la lección
- Casos: una tabla con cantidad y tiempo de cada nivel. Responde en un comentario por qué la pirámide y no el "cono de
  helado" (muchas instrumentadas, pocas de unidad).

**28 🟠 Errores sembrados.** Uno por nivel.
- Firma: un error en el `ViewModel` (unidad), uno en el manifiesto (Robolectric), uno en la pantalla (Compose) y uno que
  solo se ve en el dispositivo
- Casos: cada uno lo atrapa su nivel y no los de abajo; anota cuál te costó más sembrar.

**29 🟠 Pruebas en CI.** Emulador sin pantalla.
- Firma: un workflow de CI (en un comentario o un archivo de práctica) que corre las de la JVM y las instrumentadas en un
  emulador con aceleración por hardware
- Casos: describe cuánto tarda cada paso y qué pasa sin aceleración (KVM).

**30 🟠 Gradle Managed Devices.** El emulador lo maneja Gradle.
- Firma: un dispositivo administrado en el build (`testOptions.managedDevices`) y su tarea (`<nombre>DebugAndroidTest`)
- Casos: corre las instrumentadas sin abrir el emulador a mano; anota el tiempo.

**31 🟠 Probar la navegación con la UI.** Dos pantallas.
- Firma: agrega una pantalla de movimientos y la navegación (lección `architecture`) a la app de la lección
- Casos: una prueba de UI que toca, navega, vuelve y comprueba la pila.

**32 🟠 Datos de prueba.** Constructores claros.
- Firma: funciones `anAccount(balance = …)`, `aMovement(…)` para las pruebas de la lección
- Casos: las pruebas se leen mejor y no repiten datos; comenta el patrón *test data builder*.

**33 🟠 🎤 ¿Qué no probarías?** Costo y valor.
- Firma: una lista de lo que la app de la lección no prueba (y por qué) en un comentario, con una prueba de lo que sí
  vale la pena aunque parezca trivial
- Casos: la prueba pasa. Responde en un comentario cómo decides qué probar en cada nivel.

**34 🟠 Pruebas de rendimiento.** Macrobenchmark (pide las versiones antes).
- Firma: un módulo `:benchmark` que mide el arranque en frío de la app de la lección
- Casos: anota la mediana y la variación; comenta por qué no se mide en la JVM.

**35 🟠 Probar un `BroadcastReceiver`.** Con Robolectric.
- Firma: un receptor de "cambio de idioma" que refresca el saldo
- Casos: `context.sendBroadcast(...)` en la prueba dispara el refresco.

**36 🟠 Pruebas de UI sin Compose.** La pantalla con vistas en Robolectric.
- Firma: más pruebas de `BalanceViewActivity`: sin red muestra el error, rotar conserva el saldo
- Casos: pasan en Robolectric; comenta qué cambia con ViewBinding frente a los *synthetics* de `20 · android14`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini Robolectric.** Qué hace un *shadow*.
- Firma: una clase "de Android" de práctica que lanza `RuntimeException("Stub!")` (como el `android.jar`) y un cargador
  de clases propio que la reemplaza por una versión de prueba
- Casos: el código que la usa corre en la prueba; comenta cómo lo hace Robolectric con el `android-all`.

**38 🔴 Pruebas por contrato del servidor.** Que el falso se parezca al real.
- Firma: un contrato de pruebas que corre contra `FakeBankApi` y contra un servidor de `10-ktor` levantado en la prueba
  (en la JVM)
- Casos: los dos pasan el mismo contrato; un cambio en uno solo rompe el contrato.

**39 🔴 Mutación.** ¿Las pruebas atrapan errores?
- Firma: aplica mutaciones a mano (o con una herramienta, pidiendo la versión) sobre `BalanceViewModel` y corre las pruebas
- Casos: anota qué mutaciones sobrevivieron y agrega la prueba que las mata.

**40 🔴 La app del cliente probada completa.** Saldo, transferencia y precios.
- Firma: las pantallas de las lecciones `android`, `compose` y `architecture` en una app, con su pirámide de pruebas
- Casos: la suite completa en la JVM corre en menos de un minuto; las instrumentadas, documentadas.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Pirámide de pruebas de la app.** Pruebas de unidad, Robolectric, UI de Compose e instrumentadas para la app del
cliente.
- Firma: la app del cliente (saldo, transferencia, precios) con pruebas en los cuatro niveles
- **Se verifica con:** una tabla con la cantidad y el tiempo de cada nivel, y cuatro errores sembrados, uno por nivel,
  cada uno atrapado por el nivel que corresponde.

[↑ Volver al índice](#índice)
