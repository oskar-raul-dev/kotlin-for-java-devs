# Plan de trabajo del temario (paso B0)

> **Archivado** al cerrar B0 (22 de noviembre de 2026). Sigue siendo la referencia de la plantilla de lección y de
> las versiones medidas que usa `docs/Temario.md`.

Cómo se escribe [`docs/Temario.md`](../Temario.md) completo: el formato de cada lección, las tandas en que se reparte el
trabajo, lo que tiene que cumplir cada tanda y su estado. Cada tanda se ejecuta con el prompt maestro de
[`docs/prompts/temario-tanda.md`](prompts/temario-tanda.md), rellenando sus parámetros con la fila de la tanda.

Escrito el **13 de noviembre de 2026**. El paso B0 está en el [plan](../Decisions.md)
("cada lección con mapeo Java → Kotlin, trampas, etiquetas de versión y su ⚡") y termina con una revisión juntos
antes de escribir el código de las fases B2 a B10.

**Salto rápido:** [Alcance](#alcance) · [Plantilla](#plantilla-de-una-lección) · [Reglas](#reglas-para-todas-las-tandas) ·
[Tandas](#tandas) · [Versiones medidas](#referencia-de-versiones-medida) · [Estado](#estado)

## Alcance

| | Hoy | Al terminar B0 |
|---|---|---|
| Lecciones | 14 (las que tienen código) | **88 entradas**: 5 tutoriales + 83 lecciones en 17 secciones, según la [sección 5 del plan](../Decisions.md) |
| Por lección | Mapeo Java → Kotlin y trampas | Además: objetivo, caso (Banco o Mercado), etiquetas de versión, su ⚡ y los temas 🎤 |
| Etiquetas de versión | 0 | Todas sacadas de la [referencia medida](#referencia-de-versiones-medida) |
| ⚡ | 0 | Uno por lección (los tutoriales solo `decompile`) |
| Casos | Pedidos de tienda (provisional) | Banco y Mercado ([`Casos.md`](../Casos.md)) |
| "Huecos" y "Para la discusión" | Preguntas de antes del plan | Quitadas: las responde el plan (cada hueco quedó como lección) |

El temario es un documento: **no** se escribe código de lecciones en B0. Lo que sí se escribe y se corre son las pruebas
de compilación que fijan las etiquetas de versión (en el scratchpad, no en el repo).

## Plantilla de una lección

```markdown
### <n>. `<lección>` — <título corto>

**Objetivo:** <qué sabe hacer al terminar, 1–2 líneas>.
**Sección:** `<sección>` · **Build:** nivel <0–6> · **Caso:** Banco | Mercado | Ambos | — · **Estado:** existe | nueva

| Java | Kotlin | Nota |
|---|---|---|
| <construcción de Java> | <equivalente en Kotlin> `[versión]` | <diferencia que importa> |
(4 a 8 filas; cuando no hay equivalente en Java, la columna Java dice "—")

**Trampas:** <2 a 5 viñetas; cada una, una frase con la causa>.

**Caso:** <qué parte de Banco o Mercado usa, con nombres de Casos.md: Money, Tick, OrderBook…>.

**🎤 Entrevista:** <2 a 3 preguntas típicas que la lección prepara>.

**⚡ <nombre>:** <el miniproyecto en 1–2 líneas> · **Se verifica con:** <criterio comprobable: prueba, benchmark, salida>.
```

- Los tutoriales llevan una versión corta (objetivo, qué cubre, enlace a su `README.md`), porque ya están escritos.
- Una lección que ya existe conserva lo que tiene hoy en el temario, pasado a esta plantilla y a los casos nuevos.

## Reglas para todas las tandas

1. **Fuentes, en este orden:** la sección 5 del plan (qué lecciones hay y su ⚡ de sección), [`Casos.md`](../Casos.md)
   (qué caso usa cada lección), [`Versions.md`](../Versions.md), la [referencia de versiones](#referencia-de-versiones-medida)
   y, para las lecciones que ya existen, [`archive/Temario-v1.md`](Temario-v1.md) (tablas, trampas y la
   sección "Huecos") junto con su código y su `Exercises.md`.
2. **Etiquetas de versión solo medidas.** Una etiqueta `[x.y]` sale de la referencia de este documento. Si una tanda
   necesita una que no está, la agrega a [`scripts/version-probes.sh`](../../scripts/version-probes.sh), la mide y suma la
   fila a la referencia en la misma tanda. Lo que no se pueda medir lleva ⚠️.
3. **Librerías con versión, no con etiqueta de lenguaje:** kotlinx-coroutines, Spring, Ktor, Exposed… se citan con
   la versión de [`Versions.md`](../Versions.md) o, si aún no está fijada, con ⚠️ ("se fija al escribir la sección").
4. **Español en el texto, inglés en el código** (identificadores, nombres de lección). Repo público: nada de
   empresas ni procesos de selección; datos y entidades ficticios.
5. **Cada tanda reemplaza sus bloques `⬜️ pendiente` del temario** y no toca los de otras tandas, salvo el mapa
   general y la trazabilidad (tanda 10).
6. **Al cerrar una tanda:** revisar enlaces y anclas, hacer el escaneo de referencias externas, actualizar la tabla
   [Estado](#estado) de este documento y la bitácora de `CHECKLIST.md`. Commit solo si el usuario lo pide.

## Tandas

| Tanda | Contenido | Entradas | Depende de | Nota |
|---|---|---|---|---|
| **0** ✅ | Base: esqueleto nuevo de `Temario.md` (encabezado, leyenda, mapa general, un bloque `⬜️ pendiente` por lección), migración de la chuleta, los idioms y las trampas consolidadas, retiro de "Huecos" y "Para la discusión" (el temario anterior queda en [`archive/Temario-v1.md`](Temario-v1.md)); referencia de versiones con `kotlinc` 2.2 y 2.3 | — | — | Es la que habilita el resto |
| **1** | `tutorials` (5, versión corta) y `01-language` existentes I: `basics`, `control`, `strings`, `oop`, `io` | 10 | 0 | Pasar a los casos y a la plantilla |
| **2** | `01-language` existentes II: `collections`, `functional`, `json`, `datetime`, `exceptions` | 5 | 0 | Ídem; aquí vive la ruta 🎯 del Mercado |
| **3** | `01-language` nuevas: `generics`, `inline`, `interop`, `delegation`, `dsl`, `kotlin2` | 6 | 0 | `kotlin2` usa toda la referencia de 2.x |
| **4** | `02-coroutines` (10) | 10 | 0 | La sección más grande y la más pedida |
| **5** | `03-reactive` (4) y `04-data` (6: `jdbc`, `jpa`, `exposed`, `jooq`, `r2dbc`, `sqldelight`) | 10 | 4 | `r2dbc` y los puentes reactivos usan lo de corrutinas |
| **6** | `05-testing` (4), `06-compiler` (4), `07-design` (4) | 12 | 0 | `06-compiler` se apoya en el tutorial `decompile` |
| **7** | `08-build` (4), `09-spring` (4), `10-ktor` (3) | 11 | 4, 5 | Backend web |
| **8** | `11-multiplatform` (4), `12-android` (7) | 11 | 4 | Móvil; alcance según Android SDK y Xcode (pregunta abierta del plan) |
| **9** | Tracks `20` (4), `21` (3), `22` (3), `25-interview` (2), `26-kotlin-next` (1) y los dos 🐉 | 13 | 0–8 | `22` usa `k2-notes.md`; los 🐉 cruzan secciones |
| **10** | Cierre: mapa general y trazabilidad (lección → caso → ⚡ → ejercicios), revisión de consistencia (etiquetas contra la referencia, enlaces), README, plan y `CHECKLIST.md` | — | 1–9 | Termina con la revisión juntos |

Total: 88 entradas en 9 tandas de contenido, más la base y el cierre. Las tandas 1, 2, 3, 4 y 6 no dependen entre sí
(solo de la 0) y se pueden sacar en cualquier orden.

## Referencia de versiones (medida)

Medida el 13 de noviembre de 2026 compilando un ejemplo mínimo de cada construcción, sin opciones (salvo donde se
indica), con los `kotlinc` instalados con SDKMAN: 1.4.31, 1.5.31, 1.6.21, 1.7.21, 1.8.20, 1.9.22, 2.0.21, 2.1.21,
2.2.21, 2.3.21 y 2.4.21 (SDKMAN no tiene 1.4.32 ni 1.8.22; los 1.4 no arrancan en JDK 21 y se corren con JDK 11).
**ok** = compila sin avisos · **exp** = pide habilitarla (`-X…`) u opt-in · **dep** = compila con aviso de
deprecación · **dep!** = deprecación con error · **no** = no existe o no compila; **aviso**/**error** cuando el
resultado es un diagnóstico propio de la construcción. `[2.2]` quiere decir "estable a más tardar en 2.2.21 y no
estable en la versión anterior medida"; `[≤ 1.4]` = ya estable en la versión más vieja medida.

| Construcción | 1.4 | 1.5 | 1.6 | 1.7 | 1.8 | 1.9 | 2.0 | 2.1 | 2.2 | 2.3 | 2.4 | Etiqueta |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| `fun interface` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `ArrayDeque` de `kotlin.collections` | ok | dep | dep | dep | dep | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` (el `dep` de 1.5 a 1.8 es el choque con `addLast` de `SequencedCollection` en JDK 21) |
| `sumOf { }` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `runningFold` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `typealias` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `inline fun <reified T>` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| Proyección estrella `List<*>` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `crossinline` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| Delegar en otra propiedad (`var b by this::a`) | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| Propiedades `by map` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `@DslMarker` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| `@JvmOverloads` | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[≤ 1.4]` |
| Contratos propios (`contract { returns() implies … }`) | exp | exp | exp | exp | exp | exp | exp | exp | exp | exp | exp | `[exp 2.4]` (experimental desde 1.3) |
| `UInt`, `ULong` (`1u + 2u`) | exp | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `Int.mod` | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `Char.code` | exp | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `lowercase()`, `replaceFirstChar` | exp | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `capitalize()` | ok | dep | dep | dep | dep | dep | dep | dep | dep | dep | dep | `[dep 1.5]` (en 2.4 sigue siendo aviso) |
| `toLowerCase()` | ok | dep | dep | dep | dep | dep | dep | dep! | dep! | dep! | dep! | `[dep 1.5]`, error desde 2.1 |
| `sealed interface` | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `@JvmInline value class` | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `inline class` | exp | dep | dep | dep | dep | dep | dep | dep | dep | dep | dep | `[dep 1.5]` |
| `@JvmRecord` (con `-jvm-target 16`) | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `Result<T>` como tipo de retorno | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` |
| `kotlin.io.path` (`readText`) | exp | ok | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.5]` (hasta 1.7 en `kotlin-stdlib-jdk7`, que `kotlinc` no agrega solo; se midió con ese jar) |
| `readln()` | no | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.6]` |
| `buildList { }` | exp | exp | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.6]` |
| `kotlin.time.Duration` (`5.minutes`) | no | no | ok | ok | ok | ok | ok | ok | ok | ok | ok | `[1.6]` |
| `T & Any` | no | no | exp | ok | ok | ok | ok | ok | ok | ok | ok | `[1.7]` |
| `min()`/`max()` no nulos | no | no | no | ok | ok | ok | ok | ok | ok | ok | ok | `[1.7]` (deprecados en 1.4, ocultos en 1.5 y 1.6) |
| `when` no exhaustivo sobre `sealed` como sentencia | ok | ok | aviso | error | error | error | error | error | error | error | error | `[1.7]` (desde 1.7 es error) |
| `Regex.matchAt` | no | exp | exp | ok | ok | ok | ok | ok | ok | ok | ok | `[1.7]` |
| Guion bajo como argumento de tipo (`pick<_, Int>()`) | no | no | no | ok | ok | ok | ok | ok | ok | ok | ok | `[1.7]` |
| `value class` genérica (`Box<T>(val v: T)`) | no | no | no | no | ok | ok | ok | ok | ok | ok | ok | `[1.8]` |
| `@JvmSerializableLambda` | no | no | no | no | ok | ok | ok | ok | ok | ok | ok | `[1.8]` |
| `data object` | no | no | no | exp | exp | ok | ok | ok | ok | ok | ok | `[1.9]` |
| `Enum.entries` | no | no | no | no | exp | ok | ok | ok | ok | ok | ok | `[1.9]` |
| `..<` (rango abierto) | no | no | no | exp | exp | ok | ok | ok | ok | ok | ok | `[1.9]` |
| `a..<b` sobre un `Comparable` (`LocalDate`) | no | no | no | exp | exp | ok | ok | ok | ok | ok | ok | `[1.9]` |
| `measureTime { }` | exp | exp | exp | exp | exp | ok | ok | ok | ok | ok | ok | `[1.9]` |
| `enumEntries<T>()` | no | no | no | no | no | exp | ok | ok | ok | ok | ok | `[2.0]` |
| `copy()` de una `data class` con constructor `private` | ok | ok | ok | ok | ok | ok | aviso | aviso | aviso | aviso | aviso | `[2.0]` avisa que `copy()` expone el constructor; `@ConsistentCopyVisibility` lo alinea |
| Smart cast al supertipo común con `x is B \|\| x is C` | no | no | no | no | no | no | ok | ok | ok | ok | ok | `[2.0]` (K1: "unresolved reference") |
| Smart cast desde un `val` booleano (`val isText = x is String; if (isText) x.length`) | no | no | no | no | no | no | ok | ok | ok | ok | ok | `[2.0]` (medido en B4, tanda 3) |
| Smart cast de una propiedad de tipo función comprobada contra `null` (`if (p.f != null) p.f()`) | no | no | no | no | no | no | ok | ok | ok | ok | ok | `[2.0]` (K1 pedía `?.invoke()`) |
| Smart cast de una variable asignada en la lambda de una `inline` (`run { s = … }`) | no | no | no | no | no | no | ok | ok | ok | ok | ok | `[2.0]` (K1: "captured by a changing closure") |
| `@SubclassOptInRequired` | no | no | no | no | ok | ok | exp | ok | ok | ok | ok | `[2.1]` (1.8 y 1.9 la aceptaban sin opt-in; 2.0 pidió `@ExperimentalSubclassOptIn`) |
| `kotlin.io.path.walk` | no | no | no | no | exp | exp | exp | ok | ok | ok | ok | `[2.1]` |
| `@Nullable` de JSpecify usado sin `?.` (desde Java) | — | — | — | ok | aviso | aviso | aviso | error | error | error | error | `[2.1]` como error (ignorado en 1.7; aviso de 1.8 a 2.0); medido a mano con `jspecify-1.0.0` |
| `break`/`continue` en lambdas inline | no | no | no | no | exp | exp | exp | exp | ok | ok | ok | `[2.2]` |
| `when` con guardas (`is Int if x > 0 ->`) | no | no | no | no | no | no | exp | exp | ok | ok | ok | `[2.2]` |
| `$$"…"` (plantillas con varios `$`) | no | no | no | no | no | no | exp | exp | ok | ok | ok | `[2.2]` |
| `kotlin.io.encoding.Base64` | no | no | no | no | exp | exp | exp | exp | ok | ok | ok | `[2.2]` |
| `HexFormat` (`toHexString()`) | no | no | no | no | no | exp | exp | exp | ok | ok | ok | `[2.2]` |
| Clases `expect`/`actual` (multiplataforma) | — | — | — | — | — | aviso | aviso | — | aviso | — | aviso | Beta en 2.4 (medido a mano con `-Xmulti-platform -Xcommon-sources`: aviso "are in Beta", se calla con `-Xexpect-actual-classes`); las funciones `expect` no avisan |
| Plugins `power-assert` y `compose-compiler` en `kotlinc/lib` | — | — | — | — | — | no | sí | sí | sí | sí | sí | `[2.0]` (medido listando `lib/`; `allopen`, `noarg`, `serialization`, `lombok`, `assignment` y `sam-with-receiver` ya estaban en 1.9). power-assert probado en 2.4.21 sobre un `require` |
| Método con cuerpo en una interfaz → `default` de Java | — | — | — | — | — | abstracto | abstracto | abstracto | default | default | default | `[2.2]` (medido a mano con `javap`; `DefaultImpls` se sigue generando) |
| Alias de tipo anidados | no | no | no | no | no | no | no | no | exp | ok | ok | `[2.3]` |
| `when` exhaustivo por flujo de datos (sin la rama que un `return` anterior descartó) | no | no | no | no | no | no | no | no | no | ok | ok | `[2.3]` (medido en B4, tanda 3) |
| `kotlin.time.Instant` y `Clock` | no | no | no | no | no | no | no | exp | exp | ok | ok | `[2.3]` |
| *Context parameters* (`context(log: …) fun`) | no | no | no | no | no | no | no | exp | exp | exp | ok | `[2.4]` |
| *Explicit backing fields* (`val x: List<T> field = …`) | no | no | no | no | no | no | exp | exp | exp | exp | ok | `[2.4]` |
| `kotlin.uuid.Uuid` | no | no | no | no | no | no | exp | exp | exp | exp | ok | `[2.4]` |
| *Context receivers* (`context(Log) fun`, sin nombre) | no | no | exp | exp | exp | exp | exp | exp | exp | exp | no | `[rm 2.4]` ("context parameters must be named") |
| Atómicos de la stdlib (`kotlin.concurrent.atomics`) | no | no | no | no | no | no | no | exp | exp | exp | exp | `[exp 2.4]` |
| `kotlin.io.path.deleteRecursively` | no | no | no | no | exp | exp | exp | exp | exp | exp | exp | `[exp 2.4]` (pide `@OptIn(ExperimentalPathApi::class)`) |
| `@JvmExposeBoxed` | no | no | no | no | no | no | no | no | exp | exp | exp | `[exp 2.4]` |
| Lambdas con `invokedynamic` | — | — | — | — | — | clase | — | — | — | — | indy | `[2.0]` (tutorial `decompile`, `k2-notes`) |
| `-language-version 1.9` en un `kotlinc` 2.4 | — | — | — | — | — | — | — | — | — | — | rechazado | (tutorial `cli`). Tanda 9: 2.0 y 2.1 con aviso de deprecación, 2.2 a 2.4 sin aviso, 2.5 "experimental"; `-api-version 1.9` también rechazada |
| Usar una librería compilada con 2.4.21 (metadata 2.4.0) | — | — | — | — | — | error | error | — | error | ok | ok | Un compilador lee la metadata de **una** versión más nueva (2.3 sí, 2.2 no); 2.4.21 usa sin problema una librería de 1.9.22 (tanda 9) |
| REPL de `kotlinc` | — | — | — | — | — | ok | — | deprecado, lenguaje 1.9 | — | — | no arranca | (tutorial `repl`) |
| `MutableList.removeFirst()` compilado contra JDK 21 | — | — | — | — | — | `List.removeFirst` | — | — | — | — | `List.removeFirst` | Sin aviso: llama al método de Java 21 (`javap`; lección `collections`) |

Lo medido en los tutoriales y en `k2-notes.md` (smart casts de K2, `typeSwitch` con target 21, avisos nuevos de K2)
también vale como referencia. La tabla sale de [`scripts/version-probes.sh`](../../scripts/version-probes.sh): un ejemplo de
una línea por construcción, compilado con cada `kotlinc` instalado. Para medir una construcción nueva, se agrega una
línea al script y se corre `scripts/version-probes.sh <nombre>`.

### Librerías: qué pide opt-in (medido)

Las librerías no llevan etiqueta de lenguaje (regla 3): se cita su versión. Lo que sí se mide es qué API compila
limpia y cuál pide opt-in en esa versión, compilando un ejemplo de una línea con `kotlinc` 2.4.21 contra el jar.

**kotlinx-coroutines 1.11.0** (medido el 22 de noviembre de 2026, tanda 4; la versión de la sección se fija en B3 ⚠️):

| Compila sin opt-in | Pide opt-in |
|---|---|
| `runBlocking`, `launch`, `async`/`awaitAll`, `coroutineScope`, `supervisorScope`, `withTimeoutOrNull`, `ensureActive`, `yield` | `GlobalScope` (`@DelicateCoroutinesApi`) |
| `Dispatchers.IO.limitedParallelism(n)` y `limitedParallelism(n, "nombre")`, `Executor.asCoroutineDispatcher()` | `newSingleThreadContext` (`@ExperimentalCoroutinesApi`; además delicada) |
| `Channel`, `select { onReceive }` | `produce` (`@ExperimentalCoroutinesApi`); `actor` y `ticker` (`@ObsoleteCoroutinesApi`) |
| `buffer`, `conflate`, `flowOn`, `callbackFlow` | `debounce`, `sample` (`@FlowPreview`); `chunked`, `flatMapMerge`, `flatMapLatest` (`@ExperimentalCoroutinesApi`) |
| `MutableStateFlow.update`, `stateIn`, `shareIn`, `Mutex.withLock`, `Semaphore.withPermit` | `BroadcastChannel`, `ConflatedBroadcastChannel`: deprecados **con error** (tanda 9) |

**Reflexión sin `kotlin-reflect`** (stdlib 2.4.21, tanda 6): `simpleName`, `qualifiedName` y las referencias a
propiedades (`Tick::price.name`, `.get(…)`) funcionan; `Tick::class.members` lanza `KotlinReflectionNotSupportedError`
en runtime. `kotlin-reflect.jar` pesa ≈ 3.8 MB.

Comportamientos medidos con kotlinx-coroutines: un `suspend` dentro de `synchronized` **no compila** ("the 'delay'
suspension point is inside a critical section"); `withContext` dentro de `flow { }` lanza `IllegalStateException`
("Flow invariant is violated").

## Estado

| Tanda | Estado | Fecha | Notas |
|---|---|---|---|
| 0 | ✅ | 2026-11-13 | Referencia medida con cinco `kotlinc` (1.9 a 2.4); esqueleto de 88 entradas pendientes; temario anterior en `archive/Temario-v1.md`; chuleta, idioms y trampas migradas y puestas al día |
| 1 | ✅ | 2026-11-13 | 5 tutoriales (versión corta) y `basics`, `control`, `strings`, `oop`, `io`. Referencia ampliada a once `kotlinc` (1.4.31 a 2.4.21) con 27 construcciones nuevas; `path.walk` pasa a `[2.1]` y `T & Any`, `enumEntries` y `@SubclassOptInRequired` quedan sin ⚠️. ⚡ nuevos (no están en la sección 5 del plan): `control` matcher por búsqueda binaria, `strings` códec estilo FIX, `io` conciliador de extracto |
| 2 | ✅ | 2026-11-13 | `collections`, `functional`, `json`, `datetime`, `exceptions`, con la ruta 🎯 del Mercado (bloques 1 a 4) y del Banco (bloque 5) en cada entrada. kotlinx-serialization 1.13.0 medida aparte: `explicitNulls` y `namingStrategy` estables, `decodeToSequence` y `classDiscriminatorMode` con opt-in. ⚡ nuevos (no están en la sección 5 del plan): `datetime` velas por sesión, `exceptions` `TransferService` completo |
| 3 | ✅ | 2026-11-22 | `generics`, `inline`, `interop`, `delegation`, `dsl`, `kotlin2`. 12 construcciones nuevas en `version-probes.sh` (la de `\|\|` se reescribió con De Morgan: el script separa con `\|`) y dos medidas a mano: JSpecify (error desde 2.1) y métodos `default` en interfaces (desde 2.2, con `javap`). ⚡ nuevos (solo el de `dsl` está en la sección 5 del plan): colecciones persistentes covariantes, utilidades sin asignaciones, módulo mixto Java + Kotlin, configuración tipada con delegados, catálogo ejecutable de 2.x |
| 4 | ✅ | 2026-11-22 | `02-coroutines` completa (10 entradas), con el feed y el libro del Mercado y las transferencias concurrentes del Banco. Sin etiquetas de lenguaje nuevas (es librería): se midió qué API de kotlinx-coroutines 1.11.0 pide opt-in ([tabla](#librerías-qué-pide-opt-in-medido)). ⚡ nuevos además de los tres del plan (`flow`, `internals`, `loom`): fan-out de cotizaciones, transferencia con compensación, dimensionar dispatchers, motor como actor, tablero en vivo, transferencias concurrentes, sesión en un segundo |
| 5 | ✅ | 2026-11-22 | `03-reactive` (4) y `04-data` (6). `jdbc` y `jpa` conservan lo del temario anterior, pasado a la plantilla y al ledger del Banco, con una nota "Hoy → B0′" (tanda 5 del reemplazo). Reactor, RxJava, Exposed, jOOQ, R2DBC y SQLDelight sin versión fijada (⚠️). El ⚡ de la sección del plan (la misma app con cinco accesos) va en `r2dbc`; los demás son nuevos |
| 6 | ✅ | 2026-11-22 | `05-testing` (4), `06-compiler` (4), `07-design` (4). Kotest, MockK, AssertK, Testcontainers, KSP y Arrow sin versión fijada (⚠️ hasta B8/B9). Medido: qué plugins trae `kotlinc/lib` por versión (power-assert y Compose desde 2.0), power-assert funcionando en 2.4.21, y qué reflexión anda sin `kotlin-reflect`. ⚡ del plan: Mini MockK (`mockk`), generador KSP (`ksp`), rescate de legado (`idioms`); el resto, nuevos |
| 7 | ✅ | 2026-11-22 | `08-build` (4), `09-spring` (4), `10-ktor` (3). Solo Gradle tiene versión fijada (9.9.1); Spring Boot, Ktor, detekt, ktlint, Kover, Dokka y los plugins de empaquetado quedan ⚠️ hasta B9/B10. ⚡ del plan: el plugin de convención que genera el índice del README (`gradle`), la API reactiva frente a MVC (`webflux`) y el chat por WebSockets, aquí precios y alertas (`server`); el resto, nuevos |
| 8 | ✅ | 2026-11-22 | `11-multiplatform` (4) y `12-android` (7). Medido: Android SDK (con emulador) y Xcode 27.2 instalados, así que el alcance incluye iOS; las clases `expect`/`actual` siguen en Beta en 2.4.21. AGP, Compose Multiplatform, kotlinx-datetime y las librerías de AndroidX quedan ⚠️. ⚡ del plan: módulo compartido (`shared`) y app offline-first con sincronización (`androiddata`); el resto, nuevos |
| 9 | ✅ | 2026-11-22 | Tracks `20` (4), `21` (3), `22` (3), `25-interview` (2), `26-kotlin-next` (1) y los dos 🐉. En las lecciones de lenguaje de los tracks la tabla compara con la base 2.4, no con Java. Medido: el rango de `-language-version` de `kotlinc` 2.4.21, la compatibilidad de la metadata entre versiones (una versión hacia adelante) y `BroadcastChannel` deprecado con error en coroutines 1.11.0. ⚡ del plan: migración paso a paso (`migration14`), ida y vuelta de la API (`migration16`), matriz de compatibilidad (`compat`), cinco simulacros (`livecoding`); `kotlin25` no lleva ⚡ |
| 10 | ✅ | 2026-11-22 | Revisión juntos aprobada. Parte mecánica: matriz de trazabilidad en el temario, revisión de consistencia con scripts (las 83 lecciones con todas sus partes, cada etiqueta en la referencia, enlaces y anclas), cabecera del temario, README, plan y `CHECKLIST.md`. B0 cerrado |
