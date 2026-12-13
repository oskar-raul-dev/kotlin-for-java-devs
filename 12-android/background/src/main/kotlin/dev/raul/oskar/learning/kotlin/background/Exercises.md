# Ejercicios: WorkManager

<!-- toc -->
## Índice

- [Ejercicios: WorkManager](#ejercicios-workmanager)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `background` · **Dónde se resuelven:** `background/src/main/kotlin/.../background/practice/ExNN<Nombre>.kt`
> y su prueba en `background/src/test/kotlin/.../background/practice/ExNN<Nombre>Test.kt` ·
> **Correr:** `./gradlew -p 12-android :background:testDebugUnitTest --tests '*.background.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`PriceRefreshWorker`, `ThrowingWorker`, `PriceWorkerFactory`, `PriceSource`, `PriceStore`,
> `referenceSource`, `refreshConstraints`, `periodicRefresh`, `refreshNow`, `scheduleRefresh`, `UNIQUE_NAME`, `TAG`) y de
> `:cases` (`FakeBankApi`, `referencePrices`). Las pruebas van en `src/test` con Robolectric y `work-testing`:
> `TestListenableWorkerBuilder` para un worker solo y `WorkManagerTestInitHelper` + `TestDriver` para restricciones y
> esperas (como `BackgroundTest`). Un método de prueba de JUnit 4 tiene que devolver `Unit`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 WorkManager frente a un servicio en primer plano.** Una respuesta con código.
- Firma: un comentario con el mismo refresco hecho con WorkManager y con un `Service` en primer plano (con su
  notificación), y una prueba del primero
- Casos: la prueba pasa. Responde en un comentario: WorkManager es para trabajo diferible que tiene que terminar aunque
  la app se cierre o el teléfono se reinicie; un servicio en primer plano, para algo que el usuario ve y espera ahora
  (una descarga en curso, música).

**02 🟢 Un worker nuevo.** Descargar el extracto.
- Firma: `StatementWorker(context, params, api: BankApi)` que pide los movimientos y devuelve su cantidad como salida
- Casos: con `TestListenableWorkerBuilder`, `success` con la cantidad; sin red, `retry`.

**03 🟢 Datos de entrada.** El id de cuenta.
- Firma: `setInputData(workDataOf("accountId" to …))` y `inputData.getString("accountId")` en el worker
- Casos: sin el dato, `failure`; con el dato, lee esa cuenta.

**04 🟢 Restricciones.** Solo cargando.
- Firma: unas `Constraints` con `setRequiresCharging(true)`
- Casos: el trabajo queda `ENQUEUED` hasta `setAllConstraintsMet`.

**05 🟢 Etiquetas.** Agrupar trabajos.
- Firma: dos trabajos con `addTag("market")` y uno con `addTag("bank")`
- Casos: `getWorkInfosByTag("market")` da dos; `cancelAllWorkByTag("market")` los deja `CANCELLED`.

**06 🟢 🎤 ¿Cómo evitas trabajos duplicados?** Mostrarlo.
- Firma: la prueba de `scheduleRefresh` con `KEEP`, `UPDATE` y `CANCEL_AND_REENQUEUE`
- Casos: `KEEP` deja el primero; `UPDATE` cambia la configuración sin perder el horario; `CANCEL_AND_REENQUEUE` cancela y
  encola otro. Responde en un comentario por qué sin nombre único cada arranque encola otra copia.

**07 🟢 La salida de un trabajo.** Leerla.
- Firma: leer `outputData` de un `WorkInfo` terminado
- Casos: `KEY_COUNT` vale la cantidad de tickers.

**08 🟢 El mínimo de 15 minutos.** Con flex.
- Firma: `PeriodicWorkRequestBuilder<…>(1, HOURS, 15, MINUTES)` (intervalo y ventana flexible)
- Casos: `workSpec.intervalDuration` y `workSpec.flexDuration`; pide una ventana de 1 minuto y anota a cuánto la sube.

**09 🟢 Cancelar.** Por id y por nombre.
- Firma: `cancelWorkById` y `cancelUniqueWork(UNIQUE_NAME)`
- Casos: los dos terminan en `CANCELLED`; un trabajo terminado no cambia.

**10 🟢 Espera inicial.** Diferir.
- Firma: `setInitialDelay(Duration.ofMinutes(10))`
- Casos: queda `ENQUEUED` hasta `setInitialDelayMet`.

**11 🟢 `Result.retry()` frente a lanzar.** Las dos salidas.
- Firma: dos pruebas con `TestListenableWorkerBuilder` de `PriceRefreshWorker` y `ThrowingWorker` sin red
- Casos: el primero devuelve `Retry`; el segundo lanza (y encolado, termina `FAILED`).

**12 🟢 Observar un trabajo.** `getWorkInfoByIdFlow`.
- Firma: un `Flow<WorkInfo?>` del trabajo con Turbine (agrégalo pidiendo la versión, o recolecta a mano)
- Casos: `ENQUEUED` → `RUNNING` → `SUCCEEDED` al cumplir las restricciones.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué limita el trabajo en segundo plano en Android?** Una tabla.
- Firma: un comentario con Doze, App Standby Buckets, restricciones de fabricantes, límites de servicios en segundo plano
  y alarmas exactas, y una prueba por cada cosa que se pueda simular (restricciones, demoras)
- Casos: las pruebas pasan. Responde por qué WorkManager no promete la hora exacta.

**14 🟡 Espera exponencial.** Cuánto espera cada reintento.
- Firma: `setBackoffCriteria(EXPONENTIAL, 30 s)` y tres reintentos simulados con el `TestDriver`
- Casos: `runAttemptCount` sube de a uno; comenta la espera de cada intento (30, 60, 120 s) y el tope.

**15 🟡 Cadenas.** Uno después de otro.
- Firma: `beginWith(refrescarPrecios).then(calcularPortafolio).enqueue()`
- Casos: si el primero falla, el segundo queda `CANCELLED` (o `BLOCKED`, anótalo); los datos de salida del primero
  llegan como entrada al segundo.

**16 🟡 Trabajo en paralelo y unión.** `beginWith(listOf(…))`.
- Firma: refrescar Banco y Mercado a la vez y después un resumen
- Casos: el resumen corre solo cuando terminan los dos; con `ArrayCreatingInputMerger` recibe las dos salidas.

**17 🟡 Progreso.** `setProgress`.
- Firma: un worker que descarga 5 páginas de movimientos y publica el avance
- Casos: con `TestListenableWorkerBuilder` y un `ProgressUpdater` propio, se reciben 20, 40, 60, 80 y 100.

**18 🟡 Trabajo urgente.** `setExpedited`.
- Firma: un `OneTimeWorkRequest` con `setExpedited(RUN_AS_NON_EXPEDITED_WORK_REQUEST)`
- Casos: se encola y corre en la prueba; comenta qué pasa cuando se acaba la cuota de trabajos urgentes.

**19 🟡 Fábrica con dependencias.** Una `WorkerFactory` delegante.
- Firma: `DelegatingWorkerFactory` con dos fábricas (Mercado y Banco)
- Casos: cada worker recibe sus dependencias; uno desconocido cae a la fábrica por defecto.

**20 🟡 🎤 El worker no puede depender de un `ViewModel`.** Por qué.
- Firma: un worker de práctica que intenta usar un `ViewModel` (por un singleton) y la prueba que lo corre con la app
  cerrada
- Casos: el `ViewModel` no existe; responde en un comentario de dónde saca sus datos un worker (repositorio, base local,
  red) y cómo avisa a la UI (base local que la UI observa, o `WorkInfo`).

**21 🟡 Hilt en workers.** `@HiltWorker`.
- Firma: el worker del 02 con `@HiltWorker` y `@AssistedInject` (lección `di`)
- Casos: con la `HiltWorkerFactory` de prueba, recibe un `BankApi` sin red y devuelve `retry`.

**22 🟡 Notificar al terminar.** Con el permiso.
- Firma: el worker publica una notificación "Precios actualizados" si tiene `POST_NOTIFICATIONS`
- Casos: sin permiso, no publica nada (y no lanza); con permiso concedido en Robolectric, `ShadowNotificationManager` la
  ve.

**23 🟡 Trabajo largo.** `setForeground`.
- Firma: un worker que pasa a primer plano con `ForegroundInfo` para una descarga larga
- Casos: con `TestListenableWorkerBuilder` y un `ForegroundUpdater` propio, se llama con la notificación correcta.

**24 🟡 Reintentos con tope propio.** No para siempre.
- Firma: el tope de `MAX_ATTEMPTS` configurable por dato de entrada
- Casos: con tope 1, el primer error es `failure`; con 5, reintenta 4 veces.

**25 🟡 Inicialización a demanda.** Sin el inicializador automático.
- Firma: quita el `WorkManagerInitializer` del manifiesto (`tools:node="remove"`) y configura WorkManager desde la
  `Application` con `Configuration.Provider`
- Casos: la fábrica propia se usa en la app; comenta por qué hace falta para inyectar dependencias.

**26 🟡 El refresco de precios del Mercado.** Con la base local.
- Firma: un worker que guarda los precios en la Room de `androiddata` (copia lo mínimo: las secciones no dependen entre sí
  en el curso, pero los módulos de 12 sí pueden)
- Casos: tras correr, la consulta de la base devuelve los cinco tickers.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Trabajo único y periódico, sin duplicar ni perder.** Política en el arranque.
- Firma: `scheduleRefresh` llamado en cada arranque con `UPDATE` y un cambio de restricciones entre versiones de la app
- Casos: tras "actualizar la app", el trabajo tiene las restricciones nuevas y sigue siendo uno. Responde en un
  comentario cuándo usar `KEEP` y cuándo `UPDATE`.

**28 🟠 Simular Doze.** Demoras de verdad.
- Firma: en el emulador, `adb shell dumpsys deviceidle force-idle` y un trabajo periódico
- Casos: anota cuánto se demora el trabajo en Doze y cuándo corre (ventana de mantenimiento); compara con la prueba.

**29 🟠 Idempotencia del trabajo.** Correr dos veces no duplica.
- Firma: un worker que envía transferencias pendientes con su clave de idempotencia y el `FakeBankApi`
- Casos: si el worker corre dos veces (reintento después de enviar), `FakeBankApi.applied` cuenta una sola vez cada
  transferencia.

**30 🟠 Cancelación cooperativa.** `onStopped`.
- Firma: un `CoroutineWorker` que procesa 1000 movimientos y respeta la cancelación (`isStopped`, corrutina cancelada)
- Casos: cancelar a la mitad deja de procesar y no deja la base a medias (transacción por lote).

**31 🟠 Probar el horario periódico.** `setPeriodDelayMet`.
- Firma: un trabajo periódico y el `TestDriver` para cumplir el período tres veces
- Casos: corre tres veces; `PriceStore.refreshes` vale 3.

**32 🟠 Trabajos con restricciones de contenido.** URI observada.
- Firma: `addContentUriTrigger` sobre un `ContentProvider` de práctica
- Casos: un cambio en el URI dispara el trabajo; comenta para qué serviría en la app.

**33 🟠 🎤 WorkManager frente a `AlarmManager` y corrutinas.** Elegir.
- Firma: tres versiones de "recordar revisar la cuenta a las 9": `AlarmManager` exacta, WorkManager periódico y una
  corrutina en un `ViewModel`
- Casos: prueba lo que se pueda de cada una. Responde qué sobrevive a cerrar la app, al reinicio y a Doze.

**34 🟠 Medir cuántas veces corre de verdad.** En el emulador.
- Firma: el refresco periódico con un registro en archivo y 2 horas de emulador con la app cerrada
- Casos: anota cuántas veces corrió y con qué intervalos reales.

**35 🟠 Migrar de `JobScheduler` o `AsyncTask`.** El código viejo.
- Firma: el código de `20 · android14` que usaba `AsyncTask` (en sus `.txt`) portado a un `CoroutineWorker`
- Casos: el trabajo sobrevive a cerrar la pantalla (lo que el `AsyncTask` no hacía).

**36 🟠 Base de WorkManager.** Lo que guarda.
- Firma: inspecciona la base `androidx.work.workdb` del emulador (`adb` + `sqlite3`) tras encolar trabajos
- Casos: encuentra el trabajo único y sus restricciones; comenta por qué sobrevive al reinicio.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini WorkManager.** Lo que hace por dentro.
- Firma: una cola persistente (archivo o SQLite) con reintentos con espera exponencial, restricciones simuladas y nombre
  único, sobre corrutinas
- Casos: las mismas pruebas de la lección pasan contra tu versión; comenta qué no puedes hacer sin el sistema (despertar
  el proceso, Doze).

**38 🔴 Sincronización con conflicto.** Worker y pantalla a la vez.
- Firma: el usuario edita mientras el worker sincroniza la misma cuenta
- Casos: con la regla de conflicto de `androiddata` (ejercicio 28), ningún cambio se pierde; prueba con dos corrutinas.

**39 🔴 Trabajo en varios procesos.** `work-multiprocess`.
- Firma: un `RemoteCoroutineWorker` en otro proceso (pide la versión antes de agregarlo)
- Casos: prueba instrumentada que lo corre en el proceso declarado.

**40 🔴 Observabilidad.** Saber qué pasó en producción.
- Firma: un registro de cada intento (inicio, fin, resultado, motivo de parada `stopReason`) guardado en la base local
- Casos: tras un reintento y una cancelación, el registro tiene los tres eventos con su causa.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Sincronización periódica confiable.** El `SyncWorker` de las transferencias pendientes con restricciones,
reintentos y nombre único.
- Firma: un `SyncWorker` que envía las transferencias pendientes de la base local (las del ⚡ de `androiddata`) con su
  clave de idempotencia, con `Constraints` de red, espera exponencial y `enqueueUniquePeriodicWork`
- **Se verifica con:** pruebas con las herramientas de prueba de WorkManager (restricciones simuladas, reintento con
  espera, trabajo único que no se duplica) y la integración con el ⚡ de `androiddata`.

[↑ Volver al índice](#índice)
