# 06 · `background` — WorkManager

<!-- toc -->
## Índice

- [06 · `background` — WorkManager](#06--background--workmanager)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué no un hilo o un `ScheduledExecutorService`](#1-por-qué-no-un-hilo-o-un-scheduledexecutorservice)
    - [2. El worker y sus tres salidas](#2-el-worker-y-sus-tres-salidas)
    - [3. Dependencias: una `WorkerFactory`](#3-dependencias-una-workerfactory)
    - [4. Restricciones, espera y periodicidad](#4-restricciones-espera-y-periodicidad)
    - [5. Trabajo único](#5-trabajo-único)
    - [6. Probar WorkManager en la JVM](#6-probar-workmanager-en-la-jvm)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `12-android` · **Módulo:** `:background` · **Paquete:** `dev.raul.oskar.learning.kotlin.background` · **Caso:** Mercado (refresco de precios) y Banco (el ⚡: sincronización de transferencias)
**Enlaces:** [temario](../../Temario.md#12--background--workmanager) · [ejercicios](../../../12-android/background/src/main/kotlin/dev/raul/oskar/learning/kotlin/background/Exercises.md) · [código](../../../12-android/background/src/main/kotlin/dev/raul/oskar/learning/kotlin/background/) · [pruebas](../../../12-android/background/src/test/kotlin/dev/raul/oskar/learning/kotlin/background/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A hacer trabajo en segundo plano confiable en Android con WorkManager: un `CoroutineWorker` que refresca precios del
Mercado, con restricciones (red, batería), reintentos con espera exponencial, trabajo periódico y nombre único para no
duplicarlo. Y a probarlo todo en la JVM con las herramientas de `work-testing`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué no un hilo o un `ScheduledExecutorService`

En un servidor Java, un `ScheduledExecutorService` corre tareas periódicas mientras el proceso vive. En Android el proceso
de la app **no** vive: el sistema lo mata cuando quiere, el teléfono se reinicia, y con la pantalla apagada entra en Doze
y congela casi todo. WorkManager guarda cada trabajo en su propia base (sobrevive al reinicio), elige el mecanismo del
sistema según la versión de Android (`JobScheduler` por debajo) y lo corre cuando se cumplen sus condiciones. Es para
trabajo **diferible que tiene que terminar**; lo que el usuario espera ahora va en una corrutina de la pantalla o, si es
largo y visible, en un servicio en primer plano. → [WorkManager][workmanager], [Trabajo persistente][persistent]

[↑ Volver al índice](#índice)

### 2. El worker y sus tres salidas

`PriceRefreshWorker` es un `CoroutineWorker`: `doWork()` es `suspend` (corre en `Dispatchers.Default`). Devuelve:

- `Result.success(datos)`: terminó, con datos de salida (`KEY_COUNT`);
- `Result.retry()`: un error pasajero (sin red); WorkManager lo vuelve a encolar con la espera configurada, y
  `runAttemptCount` dice cuántos intentos van (el worker se rinde tras `MAX_ATTEMPTS`);
- `Result.failure()`: no tiene sentido reintentar.

La trampa del temario: una excepción que se **escapa** de `doWork` cuenta como `failure()`, no se reintenta.
`ThrowingWorker` lo hace y la prueba `an exception that escapes doWork is a failure, not a retry` lo ve terminar
`FAILED`. Los errores reintentables se atrapan y se convierten en `retry()`.

[↑ Volver al índice](#índice)

### 3. Dependencias: una `WorkerFactory`

WorkManager crea los workers por reflexión, con un constructor `(Context, WorkerParameters)`. Para pasarles un
`PriceSource` o un repositorio hace falta una `WorkerFactory` propia (`PriceWorkerFactory`), registrada en la
`Configuration` de WorkManager (y quitando su inicializador automático en la app), o `@HiltWorker` con Hilt (lección
`di`). El worker nunca depende de un `ViewModel`: corre con la app cerrada, sin pantalla; lee de repositorios y escribe en
la base local, que la UI observa.

[↑ Volver al índice](#índice)

### 4. Restricciones, espera y periodicidad

- **Restricciones** (`refreshConstraints`): red conectada, batería no baja. El trabajo queda `ENQUEUED` hasta que se
  cumplen (prueba `the work waits for its constraints`).
- **Espera exponencial** (`setBackoffCriteria(EXPONENTIAL, 30 s)`): cada reintento espera el doble.
- **Periodicidad**: el mínimo es **15 minutos**. Pedir 5 no falla: WorkManager lo sube a 15 en silencio (prueba `the
  periodic minimum is 15 minutes`, que lee `workSpec.intervalDuration`). Para "cada minuto" no sirve.
- **Doze y los fabricantes** demoran el trabajo: WorkManager no promete la hora exacta, promete que corre. →
  [Doze y App Standby][doze]

[↑ Volver al índice](#índice)

### 5. Trabajo único

Si la app encola el refresco en cada arranque sin nombre, cada arranque agrega otra copia: tres arranques, tres trabajos
periódicos (prueba `without a unique name every start enqueues another copy`). `scheduleRefresh` usa
`enqueueUniquePeriodicWork(UNIQUE_NAME, KEEP, …)`: con `KEEP`, si ya existe, no hace nada (prueba `a unique name keeps a
single copy across app starts`). `UPDATE` cambia la configuración conservando el horario; `CANCEL_AND_REENQUEUE` empieza de
nuevo. → [Administrar el trabajo][manage]

[↑ Volver al índice](#índice)

### 6. Probar WorkManager en la JVM

`work-testing` trae dos herramientas, las dos sobre Robolectric:

- `TestListenableWorkerBuilder` construye un worker suelto (con la fábrica y el número de intento que se quiera) y llama
  a `doWork()` directo: las pruebas de las tres salidas.
- `WorkManagerTestInitHelper.initializeTestWorkManager` arma un WorkManager de prueba con `SynchronousExecutor`, y su
  `TestDriver` cumple restricciones (`setAllConstraintsMet`), esperas iniciales y de reintento (`setInitialDelayMet`) y
  períodos (`setPeriodDelayMet`) a mano.

Medido: tras un reintento, el trabajo vuelve a `ENQUEUED` con `runAttemptCount = 1`, y además de cumplir la espera hay que
volver a marcar las restricciones como cumplidas para que corra (prueba `a retry goes back to ENQUEUED …`). Y un detalle
de JUnit 4 con Kotlin: un método `= runBlocking { … }` que termina en `assertIs` devuelve un valor, y JUnit 4 rechaza la
clase entera ("should be void"); se cierra con `Unit`. → [Probar WorkManager][wm-testing]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 12-android :background:testDebugUnitTest
```

Es un módulo de librería: el ⚡ (el `SyncWorker` de las transferencias pendientes) se conecta con el de `androiddata`.

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `PriceRefresh.kt`: el worker, sus tres salidas, el que lanza y la fábrica.
2. `Schedules.kt`: restricciones, periodicidad, espera y nombre único.
3. `BackgroundTest.kt`: una prueba por trampa del temario.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PriceRefresh.kt` | `CoroutineWorker` con `success`/`retry`/`failure`, el worker que lanza, la fábrica con dependencias | `PriceRefreshWorker`, `ThrowingWorker`, `PriceWorkerFactory`, `PriceSource`, `PriceStore`, `referenceSource` | `BackgroundTest` (`success saves the prices …`, `a transient error asks for a retry …`, `an exception that escapes doWork …`) |
| `Schedules.kt` | Restricciones, periódico con su mínimo, espera exponencial, trabajo único | `refreshConstraints`, `periodicRefresh`, `refreshNow`, `scheduleRefresh`, `UNIQUE_NAME`, `TAG` | `BackgroundTest` (`the work waits for its constraints`, `a retry goes back to ENQUEUED …`, `the periodic minimum is 15 minutes`, `a unique name keeps a single copy …`, `without a unique name …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [WorkManager][workmanager], [trabajo persistente][persistent] y [administrar el trabajo][manage].
- [Doze y App Standby][doze]: por qué el trabajo se demora.
- [Probar WorkManager][wm-testing]: `TestDriver` y `TestListenableWorkerBuilder`.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (Robolectric + `work-testing`); 40 ejercicios más el ⚡ (6 🎤; B7, tanda 3); 0
  resueltos en `practice/`.
- **Falta:** nada de esta lección.

[workmanager]: https://developer.android.com/topic/libraries/architecture/workmanager
[persistent]: https://developer.android.com/develop/background-work/background-tasks/persistent
[manage]: https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work
[doze]: https://developer.android.com/training/monitoring-device-state/doze-standby
[wm-testing]: https://developer.android.com/develop/background-work/background-tasks/testing/persistent/integration-testing

[↑ Volver al índice](#índice)
