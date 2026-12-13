# Ejercicios: Android de 2020 (synthetics, kapt, `AsyncTask`), leído y simulado en la JVM

<!-- toc -->
## Índice

- [Ejercicios: Android de 2020 (synthetics, kapt, `AsyncTask`), leído y simulado en la JVM](#ejercicios-android-de-2020-synthetics-kapt-asynctask-leído-y-simulado-en-la-jvm)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `android14` (track `20-legacy-kotlin14`, Kotlin 1.4.32) · **Dónde se resuelven:**
> `android14/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../android14/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `./scripts/legacy.sh 14 test --tests '*.android14.practice.*'` o, en nativo,
> `cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.android14.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> El track **no compila Android**: los ejercicios leen los fragmentos de 2020 de `src/main/resources/android14/legacy/`
> (`BalanceActivity.kt.txt`, `BalanceFragment.kt.txt`, `build.gradle.txt`, `Movement.kt.txt`) y trabajan sobre el
> Android de juguete de la lección (`View`, `TextView`, `R`, `Layouts`, `SyntheticHost`, `BalanceFragment`,
> `ActivityBalanceBinding`, `BindingBalanceFragment`, `LegacyAsyncTask`, `BalanceScreen`). Los que dicen "lectura"
> se responden en un comentario de la prueba, citando la línea del fragmento. El ⚡ se verifica en `12-android` (fase
> B7): hasta entonces queda el enunciado. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 06, 13, 19, 27, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué eran los synthetics y por qué se quitaron?** Lectura y prueba.
- Firma: una prueba que usa `BalanceFragment` para mostrar las tres fallas: vista nula después de `onDestroyView`, id
  repetido en otro layout y tipo equivocado (`ClassCastException`)
- Casos: cada falla en su prueba. Responde en un comentario: `kotlin-android-extensions` generaba propiedades por id
  con un caché por instancia; no tenían seguridad de nulos ni de tipos entre layouts, y se deprecaron en 1.4.20 a favor
  de ViewBinding (y de `kotlin-parcelize` para `@Parcelize`).

**02 🟢 Leer el `import` mágico.** Lectura.
- Firma: un comentario en la prueba que explica `import kotlinx.android.synthetic.main.activity_balance.*` de
  `BalanceActivity.kt.txt`: qué paquete es, de dónde salen `title`, `refresh` y `balance`
- Casos: una prueba que reproduce con `SyntheticHost` lo que generaba ese `import` para `title` (agrega la propiedad).

**03 🟢 El caché de vistas.** Contar búsquedas.
- Firma: una subclase de `View` que cuenta las llamadas a `findViewById`, y un `SyntheticHost` sobre ella
- Casos: tres accesos a `balance` hacen **una** búsqueda (el caché); después de `clearFindViewByIdCache`, otra.

**04 🟢 `title`: vista o propiedad de la `Activity`.** Lectura.
- Firma: un comentario sobre la línea `title.text = …` de `BalanceActivity.kt.txt`
- Casos: explica el choque de nombres con `Activity.title` y qué ganaba la propiedad sintética; escribe una prueba con
  dos propiedades `title` (miembro y extensión) que demuestra que **gana el miembro**.

**05 🟢 Un layout nuevo.** `item_account.xml` de juguete.
- Firma: `fun Layouts.itemAccount(): View` con `TextView(R.id.title)` y un `TextView` nuevo (agrega su id a `R`)
- Casos: `findViewById` encuentra los dos; un id que no está devuelve `null`.

**06 🟢 🎤 kapt frente a KSP.** Lectura y medición.
- Firma: un comentario sobre las líneas `kapt` de `build.gradle.txt` y una tabla kapt/KSP (qué generan, qué leen, qué
  cuesta)
- Casos: responde en un comentario por qué kapt es lento (genera *stubs* Java de **todo** el módulo para que corran
  los procesadores de anotaciones de Java) y por qué KSP es más rápido (lee el modelo de Kotlin directamente). Ver
  `06 · ksp` cuando exista.

**07 🟢 `@Parcelize` cambió de paquete.** Lectura.
- Firma: un comentario sobre `Movement.kt.txt`: paquete viejo, plugin viejo, paquete y plugin nuevos
- Casos: una prueba con un `data class Movement` (sin Parcelable: es la JVM) que muestra qué `equals`/`hashCode`
  hereda la versión parcelable (todo lo del constructor primario).

**08 🟢 ViewBinding paso a paso.** Inflar y leer.
- Firma: una prueba que infla `ActivityBalanceBinding` y modifica `balance.text` y `progress.visible`
- Casos: los cambios se ven en la vista raíz (`root.findViewById`). Comenta por qué el binding busca todo al inflar.

**09 🟢 `_binding` y `binding`.** El patrón.
- Firma: una prueba con `BindingBalanceFragment` que llama a `showBalance` antes de `onCreateView`
- Casos: falla con `NullPointerException` (el `!!`). Comenta por qué el patrón acepta ese `!!` y dónde no se debe usar.

**10 🟢 `AsyncTask` de juguete.** Ejecutar en orden.
- Firma: una prueba de `LoadBalanceTask` con ejecutores síncronos y la pantalla viva
- Casos: el saldo se muestra una vez, sin "pantalla destruida". Comenta qué hacía `onPreExecute`.

**11 🟢 La referencia oculta.** Lectura.
- Firma: un comentario sobre `inner class LoadBalanceTask` de `BalanceActivity.kt.txt`
- Casos: explica qué referencia guarda una `inner class` (al `this` externo) y escribe una prueba con
  `WeakReference` + `System.gc()` que muestra que la pantalla no se libera mientras la tarea vive (puede ser
  inestable: si lo es, documenta por qué y déjala como `@Disabled` con la explicación).

**12 🟢 `jvmTarget` en Android de 2020.** Lectura.
- Firma: un comentario sobre `kotlinOptions { jvmTarget = '1.8' }` de `build.gradle.txt`
- Casos: relaciónalo con la prueba `default jvmTarget of 1_4 is 1_6 …` de `language14`. Comenta por qué Android
  necesitaba 1.8 (lambdas de Java 8 en librerías, *desugaring*).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo migrarías una app con synthetics?** Un plan con pruebas.
- Firma: un `ScreenMigration` de juguete: una lista de pantallas con su estado (synthetics, ViewBinding) y un método
  que migra una por vez
- Casos: después de cada paso, todas las pantallas siguen pasando sus pruebas. Responde en un comentario: pantalla
  por pantalla, primero las que más fallan en producción, con ViewBinding y sin tocar la lógica en el mismo cambio.

**14 🟡 El NPE después de `onDestroyView`.** Con un callback tardío.
- Firma: `BalanceFragment` + una "API" falsa que llama a un callback después de que el Fragment pierde la vista
- Casos: con synthetics, NPE; con `BindingBalanceFragment.showBalanceIfAlive`, se ignora. Reproduce la secuencia de
  `BalanceFragment.kt.txt`.

**15 🟡 Ids repetidos: detectarlos.** Antes de que exploten.
- Firma: `fun duplicateIds(layouts: Map<String, View>): Map<Int, List<String>>` que recorre cada árbol
- Casos: con `activityBalance` e `itemMovement` → `{2: [activity_balance, item_movement]}`; con layouts sin choques,
  vacío.

**16 🟡 Tipos por layout.** Lo que ViewBinding verifica y los synthetics no.
- Firma: `fun idTypes(layout: View): Map<Int, String>` (id → tipo de la vista) y una comparación entre layouts
- Casos: `balance` es `TextView` en uno y `ProgressBar` en otro; comenta cómo ViewBinding lo evita (una clase por
  layout).

**17 🟡 Generar un binding.** El generador de juguete.
- Firma: `fun generateBinding(name: String, layout: View): String` que produce el código Kotlin de una clase binding
  (como texto) con un campo por id
- Casos: para `activityBalance`, el texto tiene `val balance: TextView`; para un layout sin ids, una clase solo con
  `root`.

**18 🟡 `AsyncTask` a corrutinas.** Con ciclo de vida.
- Firma: `class ScopedBalanceLoader(scope: CoroutineScope)` con `fun load(screen: BalanceScreen, fetch: suspend () -> String)`
  (kotlinx-coroutines 1.4.3) y un `scope` que se cancela en `onDestroy`
- Casos: con `runBlockingTest`, si la pantalla se destruye antes del resultado, **no** se muestra nada; si no, una vez.

**19 🟡 🎤 ¿Por qué se deprecó `AsyncTask`?** Una respuesta con pruebas.
- Firma: tres pruebas con `LegacyAsyncTask`: resultado en pantalla destruida, pantalla retenida, sin cancelación
  útil
- Casos: cada una pasa. Responde en un comentario: no conoce el ciclo de vida, retiene la `Activity`, su ejecutor
  cambió de serial a paralelo y de vuelta entre versiones de Android, y no compone (no hay forma limpia de encadenar).

**20 🟡 Cancelar una `AsyncTask`.** `cancel(true)` de juguete.
- Firma: agrega `cancel()` a `LegacyAsyncTask` (una bandera) y `onCancelled()` en lugar de `onPostExecute`
- Casos: cancelada antes de terminar → `onCancelled`; comenta por qué en Android `cancel(true)` no detenía el trabajo
  si `doInBackground` no revisaba `isCancelled()` (como la cancelación cooperativa de corrutinas).

**21 🟡 RxJava 2 en lugar de `AsyncTask`.** Lectura y comparación.
- Firma: un comentario con la versión RxJava 2 de `LoadBalanceTask` (`Single.fromCallable`, `subscribeOn`,
  `observeOn`, `Disposable` en `onDestroy`) y la misma con corrutinas
- Casos: una prueba de la versión con corrutinas; comenta qué hacía `CompositeDisposable` (ver `03 · rxjava`).

**22 🟡 `ProgressBar` y estado.** Lo que se pierde al rotar.
- Firma: `BalanceScreen` con `progress` visible durante la carga; una "rotación" (nueva pantalla) a mitad de carga
- Casos: la pantalla nueva no muestra el progreso ni recibe el resultado. Comenta qué resolvió `ViewModel` (vive más
  que la `Activity`; `12 · architecture`).

**23 🟡 Leer un `build.gradle` de 2020.** Inventario.
- Firma: `fun legacyPlugins(gradle: String): List<String>` que detecta en el texto los plugins y dependencias que hoy
  se reemplazan (`kotlin-android-extensions`, `kotlin-kapt`, `kotlin-stdlib-jdk7`, `rxandroid`)
- Casos: con `build.gradle.txt` encuentra los cuatro; con un `build.gradle` moderno (escríbelo), ninguno.

**24 🟡 `kotlin-stdlib-jdk7` y `-jdk8`.** Lectura y medición.
- Firma: un comentario sobre `kotlin-stdlib-jdk7:1.4.32` y una prueba que usa algo de `kotlin-stdlib-jdk7` en el track
  (`use` sobre `AutoCloseable`)
- Casos: comenta desde qué versión basta `kotlin-stdlib` (1.8, cuando se fusionaron) y qué pasa si se mezclan versiones
  distintas de stdlib y de sus partes (`NoSuchMethodError`).

**25 🟡 Una pantalla de movimientos.** Synthetics en un adaptador.
- Firma: una "lista" de `itemMovement()` inflados, uno por `Movement`, con su título puesto con el synthetic `title`
- Casos: cinco movimientos → cinco vistas con su título; comenta por qué en un `ViewHolder` el caché de synthetics
  necesitaba `LayoutContainer` (otra pieza del plugin).

**26 🟡 Medir el costo de `findViewById`.** Con y sin caché.
- Firma: un árbol de 1 000 vistas y 10 000 accesos a la última, con `SyntheticHost` y con `findViewById` directo
- Casos: anota los tiempos (con calentamiento); comenta por qué el caché importaba en 2015 y por qué ViewBinding lo
  hace innecesario (cada vista se busca una sola vez, al inflar).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Synthetics, ViewBinding, DataBinding y Compose.** Una comparación.
- Firma: un comentario con una tabla de las cuatro (qué generan, seguridad de nulos y de tipos, costo de build,
  estado hoy) y una prueba por cada propiedad que se pueda demostrar con el Android de juguete
- Casos: responde en un comentario cuál elegirías hoy para una pantalla nueva y para mantener una vieja.

**28 🟠 Un plugin de synthetics de juguete.** Generación de código.
- Firma: `fun generateSynthetics(layoutName: String, layout: View): String` que produce el archivo de propiedades
  sintéticas (como `Synthetics.kt`) para un layout
- Casos: para `activityBalance`, el texto compila si lo pegas en el track (pruébalo pegándolo en `practice/`); comenta
  qué hacía el plugin real en el compilador (no generaba texto: transformaba el IR).

**29 🟠 kapt de juguete.** Un procesador que necesita *stubs*.
- Firma: una anotación `@Screen(name)` y un "procesador" que recorre clases por reflexión y genera un registro de
  pantallas
- Casos: el registro tiene las pantallas anotadas; comenta qué parte de esto hace kapt con *stubs* Java y qué parte
  KSP con símbolos de Kotlin.

**30 🟠 La `Activity` retenida, medida.** Una fuga.
- Firma: 50 "rotaciones" con una `LegacyAsyncTask` lenta cada una (un ejecutor que retiene las tareas) y un
  contador de pantallas vivas con `WeakReference`
- Casos: las 50 siguen vivas mientras las tareas no terminan; con la versión de corrutinas cancelada en `onDestroy`,
  ninguna. Comenta qué herramienta lo detectaba en Android (LeakCanary).

**31 🟠 🎤 ¿Qué cuidarías al tocar una app Android de 2020?** Un plan.
- Firma: un comentario con un plan de cinco pasos (build primero: AGP, Gradle, Kotlin; después synthetics, kapt,
  `AsyncTask`) y una prueba de juguete por paso
- Casos: responde en un comentario por qué el orden importa (AGP fija Gradle y JDK; `kotlin-android-extensions` está
  deprecado desde 1.4.20: averigua en qué versión de Kotlin dejó de funcionar, con la fuente, y anótala).

**32 🟠 Del caché por instancia al binding por pantalla.** Una capa de compatibilidad.
- Firma: `class SyntheticsOnBinding(binding: ActivityBalanceBinding) : SyntheticHost` que sirve las propiedades
  sintéticas desde un binding
- Casos: el código viejo (`showBalance` con synthetics) sigue funcionando sobre el binding; documenta qué falla de los
  synthetics desaparece y cuál no.

**33 🟠 `Fragment` en el back stack.** El ciclo de vida completo.
- Firma: un `Fragment` de juguete con `onCreate`, `onCreateView`, `onDestroyView`, `onDestroy` y una "navegación" que
  lo deja en el back stack y lo trae de vuelta
- Casos: synthetics: NPE en el hueco; ViewBinding: se ignora; al volver, las dos funcionan. Dibuja el ciclo en un
  comentario.

**34 🟠 `Handler` y `Looper` de juguete.** El hilo de UI.
- Firma: un `Looper` (una cola en un hilo propio) y un `Handler.post`, usados como ejecutor `ui` de `LegacyAsyncTask`
- Casos: `onPostExecute` corre en el hilo del `Looper` (compruébalo por nombre de hilo); comenta qué es
  `Dispatchers.Main` en Android.

**35 🟠 `@Parcelize` a mano.** Lo que generaba el plugin.
- Firma: una interfaz `Parcel` de juguete (escribir y leer primitivos en orden) y `Movement` con `writeToParcel` y su
  `CREATOR` escritos a mano
- Casos: ida y vuelta de un movimiento; comenta por qué el orden de escritura y lectura tiene que coincidir y qué
  generaba `@Parcelize`.

**36 🟠 Inventario de una app vieja.** Un script.
- Firma: un script (o prueba) que recorre los fragmentos de `legacy/` y cuenta synthetics usados, `AsyncTask`,
  dependencias `kapt` y `inner class` con referencia a la pantalla
- Casos: los números exactos para los cuatro fragmentos; comenta cómo usarías eso para estimar una migración.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Migrar `BalanceFragment.kt.txt` completo.** En la JVM.
- Firma: la pantalla de saldo con ViewBinding y corrutinas sobre el Android de juguete: botón, progreso, saldo, error
- Casos: las pruebas de las tres fallas de los synthetics pasan a "no falla"; la rotación no pierde el resultado
  (un "ViewModel" de juguete).

**38 🔴 Un generador de ViewBinding desde XML.** Más cerca del real.
- Firma: `fun bindingFromXml(xml: String): String` que lee un layout XML (con `javax.xml`) y genera la clase binding
- Casos: con un `activity_balance.xml` escrito en la prueba, el código generado tiene un campo por `android:id` con su
  tipo; ids con guion bajo pasan a *camelCase* (`balance_label` → `balanceLabel`).

**39 🔴 Las dos versiones, la misma prueba.** Pantalla vieja y nueva.
- Firma: una interfaz `BalanceView` con dos implementaciones (synthetics y ViewBinding) y una batería que corre contra
  las dos
- Casos: las pruebas que fallan solo con synthetics quedan marcadas y explicadas; las demás pasan en las dos. Es el
  ensayo del ⚡.

**40 🔴 kapt a KSP en una librería de juguete.** Dos procesadores.
- Firma: el registro de pantallas del 29 hecho dos veces: con reflexión en runtime y "en compilación" (un generador
  que escribe un archivo `.kt` en `build/generated` antes de compilar, con una tarea de Gradle propia)
- Casos: los dos registros coinciden; comenta qué gana la generación en compilación y qué cuesta en el build.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Guía de migración de una pantalla.** Una pantalla con synthetics y kapt, su versión con ViewBinding y KSP, y
la explicación del cambio.
- Firma: `android14/practice/Ex41Migration.md` (la guía, con el antes y el después de `BalanceFragment.kt.txt` y de
  `build.gradle.txt`) y la pantalla nueva en `12-android` (cuando exista, fase B7)
- Reglas: la pantalla nueva usa ViewBinding (o Compose, explicando la elección), corrutinas con
  `viewLifecycleOwner.lifecycleScope` y KSP para Room; la guía explica cada cambio con la falla que evita.
- **Se verifica con:** la versión nueva compilando en `12-android` y una prueba de Robolectric que pasa con las dos
  versiones de la pantalla (fase B7; hasta entonces, la batería del 39 en la JVM).

[↑ Volver al índice](#índice)
