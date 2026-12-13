# Ejercicios: Hilt frente a Koin

<!-- toc -->
## Índice

- [Ejercicios: Hilt frente a Koin](#ejercicios-hilt-frente-a-koin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `di` · **Dónde se resuelven:** `di/src/main/kotlin/.../di/practice/ExNN<Nombre>.kt` y su prueba en
> `di/src/test/kotlin/.../di/practice/ExNN<Nombre>Test.kt` ·
> **Correr:** `./gradlew -p 12-android :di:testDebugUnitTest --tests '*.di.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`TransferService`, `KeyGenerator`, `RandomKeys`, `TransferDraft`, `TransferViewModel`, `DiApp`,
> `BankModule`, `KeysModule`, `TransferActivity`, `koinBankModule`, `koinBrokenModule`, `koinWrongScopeModule`,
> `ManualGraph`) y de `:cases` (`FakeBankApi`). Las pruebas de Hilt corren en Robolectric con `@HiltAndroidTest`,
> `HiltTestApplication` y `HiltAndroidRule` (como `HiltTest`); las de Koin, en la JVM pura con `startKoin`/`stopKoin`.
> El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Hilt frente a Koin.** Una respuesta con código.
- Firma: la misma dependencia nueva (`FxRates`) agregada a los dos grafos
- Casos: las dos pruebas la obtienen. Responde en un comentario: Hilt (Dagger) genera el grafo al compilar con KSP y lo
  valida entero; Koin lo arma en runtime con un DSL, sin generación; Hilt arranca más rápido y falla antes, Koin compila
  más rápido y es KMP.

**02 🟢 `@Inject constructor`.** Lo que Hilt construye solo.
- Firma: `class FeeCalculator @Inject constructor(private val clock: Clock)` inyectado en `TransferService`
- Casos: la prueba de Hilt lo recibe sin módulo nuevo.

**03 🟢 `@Binds`.** Interfaz a implementación.
- Firma: `interface Notifier` con `LogNotifier @Inject constructor()` y un `@Binds` en un módulo
- Casos: lo inyectado es un `LogNotifier`.

**04 🟢 `single` frente a `factory` en Koin.** Identidad.
- Firma: dos `get<TransferService>()` y dos `get<BankApi>()` con `koinBankModule`
- Casos: el servicio es distinto cada vez; el `BankApi`, el mismo.

**05 🟢 `@Singleton`.** Una por proceso.
- Firma: dos inyecciones de `BankApi` en la prueba de Hilt
- Casos: son la misma instancia; quita `@Singleton` en una copia del módulo y anota qué cambia.

**06 🟢 🎤 ¿Qué valida Hilt al compilar?** Romperlo.
- Firma: borra (en una rama local) el `@Provides` de `Clock` y compila
- Casos: copia el error de KSP (`MissingBinding`). Responde en un comentario qué revisa Dagger: que cada dependencia
  tenga quién la construya, que no haya ciclos, que los scopes encajen.

**07 🟢 Calificadores.** Dos del mismo tipo.
- Firma: `@Named("utc")` y `@Named("local")` para dos `Clock`
- Casos: cada uno llega donde corresponde (Hilt y Koin con `named("utc")`).

**08 🟢 `ManualGraph` con dobles.** Sin framework.
- Firma: `ManualGraph(api = FakeBankApi().apply { online = false })`
- Casos: el `ViewModel` falla con `IOException`; comenta cuánto código costó comparado con `@BindValue`.

**09 🟢 `parametersOf` en Koin.** Un parámetro al crear.
- Firma: `factory { (accountId: String) -> AccountReader(get(), accountId) }`
- Casos: `get<AccountReader> { parametersOf("ACC-00001234-82") }` lee esa cuenta.

**10 🟢 Inyectar en la `Activity`.** `@AndroidEntryPoint`.
- Firma: una prueba de Robolectric que lanza `TransferActivity` con Hilt de prueba
- Casos: `service` llegó inyectado antes de `onCreate`.

**11 🟢 El `ViewModel` de Hilt.** `@HiltViewModel`.
- Firma: una prueba que obtiene `TransferViewModel` de la Activity
- Casos: sobrevive a `recreate()` (es el mismo) y tiene su servicio.

**12 🟢 `checkModules` / `verify`.** Koin en una prueba.
- Firma: `koinBankModule.verify()` con los tipos extra que pida
- Casos: pasa; agrega una dependencia rota y la prueba falla con el nombre del tipo.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cuándo no usarías un framework de inyección?** Medirlo.
- Firma: la app de la lección armada solo con `ManualGraph` (Activity incluida, sin Hilt)
- Casos: mismas pruebas de comportamiento. Responde en un comentario a partir de qué tamaño o cuántos scopes cambiarías
  de opinión.

**14 🟡 Scopes de Hilt.** `@ViewModelScoped` y `@ActivityRetainedScoped`.
- Firma: un `TransferSession` con `@ViewModelScoped` inyectado en dos clases del mismo `ViewModel`
- Casos: dentro del mismo `ViewModel` es el mismo; en otro `ViewModel`, otro.

**15 🟡 Scopes de Koin.** `scope<…> { scoped { … } }`.
- Firma: un scope de pantalla con `TransferDraft` como `scoped`
- Casos: dos pedidos dentro del scope dan el mismo; cerrar el scope y abrir otro da uno nuevo.

**16 🟡 `@TestInstallIn`.** Reemplazo para todas las pruebas.
- Firma: un módulo de prueba que reemplaza `BankModule` en todo el *source set* de prueba
- Casos: ninguna prueba de Hilt toca el `FakeBankApi` de producción; comenta la diferencia con `@UninstallModules`.

**17 🟡 `loadKoinModules`.** Reemplazo en Koin.
- Firma: `startKoin { modules(koinBankModule) }` y luego `loadKoinModules(module { single<BankApi> { offline } }, allowOverride = true)`
- Casos: el reemplazo gana; sin `allowOverride`, anota qué pasa.

**18 🟡 Proveedores perezosos.** `Lazy<T>` y `Provider<T>`.
- Firma: `class Heavy @Inject constructor()` con un contador de construcciones y un consumidor con `Lazy<Heavy>`
- Casos: no se construye hasta `get()`; `Provider` da una nueva cada vez (sin scope).

**19 🟡 Inyección asistida.** Mezclar parámetros y dependencias.
- Firma: `@AssistedInject constructor(@Assisted accountId: String, api: BankApi)` con su `@AssistedFactory`
- Casos: la fábrica crea lectores de cuentas distintas con el mismo `BankApi`.

**20 🟡 🎤 Inyectar un `Context`.** Cuál y dónde.
- Firma: `@ApplicationContext context: Context` en un repositorio, y el error de pedir el de una Activity en un `@Singleton`
- Casos: el de la `Application` funciona; responde en un comentario por qué el de la Activity en algo de vida más larga
  es una fuga y cómo lo impide Hilt (`@ActivityContext` solo en componentes de Activity).

**21 🟡 Hilt y WorkManager.** `@HiltWorker`.
- Firma: un `CoroutineWorker` con `@HiltWorker @AssistedInject` y `androidx.hilt:hilt-work` (1.4.0)
- Casos: con `TestListenableWorkerBuilder` y la fábrica de Hilt, el worker recibe su servicio (lo verás en `background`).

**22 🟡 Koin en Compose.** `koinViewModel()`.
- Firma: una pantalla de práctica con `koinViewModel<TransferViewModel>()` y `KoinApplication` en la prueba
- Casos: la pantalla obtiene el `ViewModel` y envía una transferencia.

**23 🟡 Multibinding.** Varias implementaciones.
- Firma: `@IntoSet` de tres `Rule` (validaciones) y un validador que recibe `Set<Rule>`
- Casos: el validador aplica las tres; agregar una cuarta no cambia el validador.

**24 🟡 Grafos por variante.** `debug` y `release`.
- Firma: un módulo de Hilt en `src/debug` que agrega un `Interceptor` de registro y no existe en `release`
- Casos: compila en las dos variantes; la prueba de debug lo encuentra.

**25 🟡 Un error de Koin legible.** Diagnóstico.
- Firma: un ciclo `A → B → A` en Koin
- Casos: copia el error (desbordamiento o detección de ciclo, según la versión) y compáralo con el de Dagger para el mismo
  ciclo.

**26 🟡 Constructor con valores por defecto.** Kotlin y Dagger.
- Firma: `class Fees @Inject constructor(private val rate: BigDecimal = BigDecimal("0.01"))`
- Casos: anota qué hace Dagger con el valor por defecto (necesita un binding de `BigDecimal`); comenta la solución
  (`@Provides` o un tipo propio).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 El costo de cada uno.** Medirlo.
- Firma: tiempo de build limpio e incremental del módulo con Hilt y con Koin solo (comenta Hilt en una copia), y tiempo
  hasta el primer `get`
- Casos: una tabla en un comentario. Responde: Hilt paga en compilación (KSP genera el grafo), Koin en el arranque
  (resuelve en runtime); qué pesa más en una app grande.

**28 🟠 Hilt sin Android.** Dagger puro.
- Firma: un `@Component` de Dagger para el dominio (sin Hilt) usado en una prueba JVM
- Casos: el mismo `TransferService` construido por Dagger fuera de Android; comenta qué agrega Hilt encima.

**29 🟠 El grafo dibujado.** Ver las dependencias.
- Firma: un recorrido del grafo de Koin (`koin.instanceRegistry`) que imprime cada definición y sus dependencias
- Casos: la salida coincide con el módulo; compara con lo que genera Dagger (`build/generated/ksp`).

**30 🟠 Fugas por scope.** Medirlas.
- Firma: un objeto de pantalla declarado `@Singleton` que guarda una lista de borradores, y 10 pantallas abiertas y
  cerradas
- Casos: la lista crece a 10 (fuga); con `@ViewModelScoped`, cada pantalla tiene la suya y muere con ella.

**31 🟠 Inicialización perezosa del arranque.** No construir todo al empezar.
- Firma: tres dependencias pesadas con contadores, inyectadas en la `Application` directamente frente a con `Lazy`
- Casos: con `Lazy`, ninguna se construye hasta usarse; mide el tiempo de `onCreate`.

**32 🟠 Koin Annotations.** Lo mejor de los dos mundos (pide la versión antes de agregarlo).
- Firma: el grafo con `@Single`, `@Factory` y el procesador KSP de Koin
- Casos: una dependencia faltante ahora rompe la compilación; compara con Hilt.

**33 🟠 🎤 Inyección de dependencias frente a *service locator*.** La diferencia.
- Firma: `TransferService` que pide sus dependencias a `KoinComponent` (`by inject()`) frente al que las recibe por
  constructor
- Casos: el segundo se prueba sin Koin; el primero necesita arrancarlo. Responde en un comentario por qué Koin se usa
  muchas veces como *service locator* y cómo evitarlo.

**34 🟠 Pruebas de UI con Hilt.** Pantalla con dependencias falsas.
- Firma: una prueba de Compose con `@HiltAndroidTest` y `@BindValue` de un `BankApi` sin red
- Casos: la pantalla muestra el error de red sin tocar el servidor real.

**35 🟠 Componentes propios de Hilt.** Un scope de sesión.
- Firma: `@DefineComponent` de una sesión de usuario con su `@SessionScoped` y un administrador que lo crea y destruye
- Casos: dentro de la sesión, el mismo objeto; al cerrar sesión, se descarta.

**36 🟠 Migrar de Koin a Hilt.** Paso a paso.
- Firma: la mitad del grafo en Hilt y la otra en Koin, con un puente (un `@Provides` que lee de Koin)
- Casos: la app funciona en el estado intermedio; comenta el orden de migración.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini Koin.** El DSL en runtime.
- Firma: `class Container { inline fun <reified T> single(noinline f: Container.() -> T); inline fun <reified T> get(): T }`
  con detección de ciclos y error legible si falta algo
- Casos: arma el grafo de la lección; un ciclo da un mensaje con la cadena completa.

**38 🔴 Un mini Dagger.** Generar el grafo.
- Firma: un procesador KSP de práctica (usa `06 · ksp`) que lee `@Provide` y genera una clase `Graph` con un método por
  tipo
- Casos: el grafo generado construye `TransferService`; un tipo sin proveedor rompe la compilación con un mensaje propio.

**39 🔴 Inyección en KMP.** El mismo grafo en Android y JVM.
- Firma: un módulo Koin en `commonMain` usado por la app Android y por una app de consola JVM
- Casos: las dos envían una transferencia con el mismo grafo; comenta por qué Hilt no sirve en `commonMain`.

**40 🔴 Grafos medidos a escala.** 200 dependencias.
- Firma: genera (con un script) 200 clases encadenadas y móntalas en Hilt y en Koin
- Casos: tiempo de build, tiempo de arranque y memoria de cada uno en una tabla.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ La misma app con Hilt y con Koin.** Las dos variantes del grafo para la misma app.
- Firma: dos *flavors* (o dos módulos de app) con el mismo código de pantallas, `ViewModel` y servicios, uno con Hilt y
  otro con Koin
- **Se verifica con:** las mismas pruebas en las dos, una dependencia faltante que en Hilt rompe la compilación y en Koin
  falla una prueba en runtime, y una tabla con el tiempo de build y de arranque de cada una.

[↑ Volver al índice](#índice)
