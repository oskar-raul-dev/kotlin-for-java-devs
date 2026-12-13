# Ejercicios: KSP frente a kapt

<!-- toc -->
## Índice

- [Ejercicios: KSP frente a kapt](#ejercicios-ksp-frente-a-kapt)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `ksp` · **Dónde se resuelven:** los procesadores en `ksp/processor/src/main/kotlin/.../ksp/processor/practice/ExNN<Nombre>.kt`
> con su prueba de compilación en memoria en `ksp/processor/src/test/kotlin/.../ksp/processor/practice/ExNN<Nombre>Test.kt`
> (como `BuilderProcessorTest`: `KotlinCompilation` + `configureKsp { symbolProcessorProviders += … }`); lo que use el
> código generado desde Gradle, en `ksp/app/src/main/kotlin/.../ksp/practice/` y `ksp/app/src/test/kotlin/.../ksp/practice/`
> · **Correr:** `./gradlew -p 06-compiler :ksp:processor:test --tests '*.practice.*'` y
> `./gradlew -p 06-compiler :ksp:app:test --tests '*.ksp.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Parte de `BuilderProcessor` (el procesador de la lección, que genera `<Clase>Builder`, `build<Clase> { }` y el registro
> `GeneratedBuilders`) y de las entidades de `ksp:app` (`Transfer`, `Tick`, `JournalEntry`). Un procesador nuevo se
> registra en su propio archivo `META-INF/services/com.google.devtools.ksp.processing.SymbolProcessorProvider` (una línea
> por proveedor). Los errores van por `logger.error(mensaje, símbolo)`, nunca con `throw`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 09, 15, 23, 30.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Por qué KSP es más rápido que kapt?** Una respuesta con pruebas.
- Firma: una prueba que compila en memoria una clase anotada con `BuilderProcessor` y mide el tiempo; un comentario con
  el pipeline de kapt
- Casos: compila y genera. Responde en un comentario: kapt genera **stubs Java de todo el módulo** (un paso de análisis
  extra) y corre APT sobre ellos; KSP lee los símbolos del compilador de Kotlin directamente, sin stubs.

**02 🟢 Leer lo generado.** Dónde queda.
- Firma: una prueba en `ksp:app` que lea `build/generated/ksp/main/kotlin/.../TickBuilder.kt`
- Casos: contiene `public class TickBuilder` y `fun buildTick`; explica por qué esa carpeta no se commitea.

**03 🟢 Un nullable en el builder.** Sin asignar.
- Firma: `@GenerateBuilder data class FxQuote(val pair: String, val rateMicros: Long, val source: String?)` en `ksp:app`
- Casos: `buildFxQuote { pair = "USD/EUR"; rateMicros = 920_000 }` deja `source` en `null`; sin `pair`, el mensaje
  `falta 'pair' para construir FxQuote`.

**04 🟢 Un símbolo que no es clase.** El error de la lección.
- Firma: una prueba de compilación con `@GenerateBuilder object Clearing`
- Casos: `COMPILATION_ERROR` con "solo se aplica a clases"; anota la línea que reporta.

**05 🟢 🎤 ¿Qué puede y qué no puede hacer un procesador KSP?** Con un intento.
- Firma: un procesador `Ex05Processor` que intente agregar un método a la clase anotada (no hay API: escribe lo que sí
  puede, una función de extensión en un archivo nuevo)
- Casos: la extensión `fun Transfer.describe(): String` generada compila y funciona. Responde en un comentario: KSP solo
  genera archivos nuevos; modificar clases existentes es trabajo de un plugin del compilador (`compilerplugins`).

**06 🟢 Contar símbolos.** Un procesador que solo informa.
- Firma: `Ex06CountingProcessor` que haga `logger.warn("N clases anotadas")` y no genere nada
- Casos: el aviso aparece en `result.messages` con el número correcto; la compilación termina `OK`.

**07 🟢 Opciones del procesador.** `ksp { arg(…) }`.
- Firma: un procesador que lea `environment.options["builder.suffix"]` (por defecto `Builder`)
- Casos: con `kspProcessorOptions = mutableMapOf("builder.suffix" to "Factory")` genera `TransferFactory`; en Gradle, con
  `ksp { arg("builder.suffix", "Factory") }`.

**08 🟢 KDoc generado.** Con la fuente.
- Firma: un cambio en el procesador de práctica para que el KDoc del builder copie el KDoc de la clase (`docString`)
- Casos: una clase con KDoc lo propaga; una sin KDoc, solo la línea "Generado por…".

**09 🟢 🎤 `META-INF/services`.** El registro.
- Firma: una prueba que lea con `ServiceLoader.load(SymbolProcessorProvider::class.java)` los proveedores del classpath del
  procesador
- Casos: aparece `BuilderProcessorProvider`. Responde en un comentario qué pasa si falta la línea (KSP no lo encuentra y
  no genera nada, sin error) y compáralo con `@AutoService` de Java.

**10 🟢 Paquete del archivo generado.** El de la clase.
- Firma: dos clases anotadas en paquetes distintos en la misma compilación
- Casos: cada builder queda en el paquete de su clase; el registro, en el paquete de la primera (anota esta debilidad).

**11 🟢 `@Retention(SOURCE)`.** Medirlo.
- Firma: una prueba en `ksp:app` que busque `GenerateBuilder` en las anotaciones de `Transfer::class.java`
- Casos: no está (retención `SOURCE`); explica por qué KSP la ve igual (lee el fuente) y APT también.

**12 🟢 Tipos de Kotlin.** `List<String>` en un parámetro.
- Firma: `@GenerateBuilder class Watchlist(val name: String, val symbols: List<String>)`
- Casos: el builder tiene `var symbols: List<String>?` (con el tipo genérico completo, gracias a `toTypeName()`); compila
  y construye.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 Valores por defecto.** Lo que KSP no ve.
- Firma: `@GenerateBuilder class Limit(val accountId: String, val dailyCents: Long = 500_000)`
- Casos: con el builder de la lección, omitir `dailyCents` lanza aunque tenga valor por defecto; tu versión lo respeta
  generando dos llamadas (con y sin el argumento) según esté asignado (`hasDefault` lo dice; el valor, no). Explica por qué
  KSP no puede leer la expresión del valor por defecto.

**14 🟡 Constructor `internal`.** ¿Error o no?
- Firma: `@GenerateBuilder class Ledger internal constructor(val id: String)` en la misma compilación
- Casos: decide (genera en el mismo módulo; error si el builder fuera público en otro) y prueba los dos caminos.

**15 🟡 🎤 ¿Qué es el procesamiento incremental?** `isolating` frente a `aggregating`.
- Firma: en `ksp:app`, un cambio en `Tick` y `./gradlew :ksp:app:kspKotlin --info`; luego cambia `Transfer`
- Casos: anota qué archivos se regeneraron en cada caso (los builders aislados solo de lo tocado; el registro agregado,
  siempre). Responde en un comentario qué declara `Dependencies(aggregating, files)` y qué se rompe si se declara mal.

**16 🟡 Diferir símbolos.** `validate()`.
- Firma: un segundo procesador que genere una clase `TickId` y una clase anotada que la use en su constructor
- Casos: en la primera ronda la clase no valida y se devuelve; en la segunda se genera su builder. Explica por qué
  devolver los símbolos diferidos (y qué pasa si se ignoran).

**17 🟡 Errores apuntando al parámetro.** No a la clase.
- Firma: un error "tipo `Any` no soportado" reportado sobre el `KSValueParameter`
- Casos: el mensaje lleva la línea del parámetro (mídelo frente a la de la clase).

**18 🟡 Mapper desde `Map`.** Una función generada.
- Firma: un procesador que genere `fun Map<String, Any?>.toTransfer(): Transfer` con casts por tipo
- Casos: ida y vuelta con un mapa; una clave faltante obligatoria → error con el nombre. Es medio ⚡.

**19 🟡 Clases genéricas.** `@GenerateBuilder class Page<T>(…)`.
- Firma: genera `PageBuilder<T>` con el parámetro de tipo (`toTypeVariableName`)
- Casos: `PageBuilder<Tick>().apply { … }.build()` compila; documenta qué hiciste con las restricciones (`T : Any`).

**20 🟡 Clases anidadas.** El nombre del builder.
- Firma: `class Market { @GenerateBuilder class Order(val side: String, val qty: Long) }`
- Casos: genera `Market_OrderBuilder` (o el nombre que elijas, documentado) sin chocar con otra `Order`.

**21 🟡 Un procesador que lee otro módulo.** `getClassDeclarationByName`.
- Firma: un procesador que, para cada `@GenerateBuilder`, compruebe que la clase no extiende `java.io.Serializable`
- Casos: avisa si la extiende; usa `resolver.getClassDeclarationByName` y `isAssignableFrom`.

**22 🟡 `@JvmStatic` en el generado.** Para Java.
- Firma: genera además `TransferBuilder.Companion.create()` anotado `@JvmStatic`
- Casos: una prueba Java (en `ksp:app/src/test/java`) usa `TransferBuilder.create()`.

**23 🟡 🎤 Mezclar kapt y KSP.** Lo que cuesta.
- Firma: un comentario con el `build.gradle.kts` de un módulo que tenga los dos (Room con KSP y una librería solo con kapt)
- Casos: mide (o cita con fuente) el tiempo de compilación de `ksp:app` con y sin agregar `kotlin("kapt")` y un
  procesador APT trivial. Responde: se pagan los stubs de kapt y además KSP.

**24 🟡 Logs útiles.** `logger.info` y `logger.logging`.
- Firma: un procesador que informe qué generó, solo con la opción `builder.verbose=true`
- Casos: sin la opción, sin mensajes; con ella, una línea por archivo.

**25 🟡 Builders inmutables.** `toBuilder()`.
- Firma: genera además `fun Transfer.toBuilder(): TransferBuilder`
- Casos: `transfer.toBuilder().apply { amountCents = 0 }.build()` cambia solo ese campo.

**26 🟡 El IDE y el código generado.** Source sets.
- Firma: un comentario con lo que hace el plugin de KSP 2.3.15 con `build/generated/ksp/main/kotlin` (mídelo con
  `./gradlew :ksp:app:sourceSets` o leyendo la configuración)
- Casos: confirma que el directorio está en el source set `main`; explica el síntoma de cuando no lo está (compila en
  Gradle, rojo en IntelliJ).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 Validación al compilar.** Constraints en anotaciones.
- Firma: `@GenerateBuilder` con `@Positive` en parámetros, y que el builder genere `require(amountCents > 0)`
- Casos: construir con 0 lanza con el nombre; un `@Positive` sobre un `String` es un error de compilación propio.

**28 🟠 Registro por `ServiceLoader`.** Lo generado como servicio.
- Firma: el procesador genera además `META-INF/services/…` (con `codeGenerator.createNewFileByPath`) para que una
  interfaz `EntityInfo` se cargue en runtime
- Casos: `ServiceLoader.load(EntityInfo::class.java)` encuentra una implementación por clase anotada.

**29 🟠 Pruebas de incrementalidad.** Con kctfork.
- Firma: dos compilaciones seguidas con `kspIncremental = true` sobre el mismo directorio, cambiando un archivo
- Casos: la segunda no regenera los builders de los archivos sin cambios (compara fechas o contenidos del
  `kspSourcesDir`); documenta lo que viste.

**30 🟠 🎤 KSP frente a plugin del compilador.** El mismo objetivo.
- Firma: un comentario largo (con código) que compare generar `toBuilder()` con KSP (archivo nuevo, extensión) frente a
  agregarlo como miembro con un plugin de FIR/IR
- Casos: lista qué gana cada uno (estabilidad de la API, IDE, mantenimiento) y responde cuándo elegirías cada uno.

**31 🟠 Un DSL tipado.** Con `@DslMarker`.
- Firma: el builder generado lleva una anotación `@LedgerDsl` marcada con `@DslMarker` y builders anidados
- Casos: dentro de `buildTransfer { }` no se puede llamar por error al receptor de afuera (comentario con el error).

**32 🟠 Procesar Java.** Clases Java anotadas.
- Firma: una clase Java `LegacyAccount` con `@GenerateBuilder` en la compilación en memoria (`SourceFile.java`)
- Casos: KSP también la ve; los tipos plataforma aparecen como nullables en el builder (anota cómo lo decidiste).

**33 🟠 Medir el costo de un procesador.** En Gradle.
- Firma: 200 clases anotadas generadas por un script en un módulo de prueba y `--profile` (o `--scan` local) de
  `kspKotlin`
- Casos: anota el tiempo de `kspKotlin` frente a `compileKotlin`; con y sin el registro agregado.

**34 🟠 Room con KSP.** Leer lo que genera.
- Firma: un comentario con lo que genera Room (o Moshi) con KSP para una entidad simple, leído de su salida (se usa en
  `12-android`)
- Casos: identifica el `_Impl`, las consultas validadas al compilar y qué parte es `aggregating`.

**35 🟠 Mensajes de error con sugerencia.** Como el compilador.
- Firma: el error de constructor privado sugiere "hazlo internal o agrega un constructor secundario público"
- Casos: el texto exacto en la prueba; un segundo error en otra clase en la misma compilación (los dos se reportan, no
  solo el primero).

**36 🟠 Generación determinista.** Mismo orden siempre.
- Firma: el registro `GeneratedBuilders` ordenado por nombre
- Casos: compilar dos veces con las fuentes en distinto orden da el mismo archivo byte a byte (importa para cachés de
  build).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini Moshi.** Adaptadores JSON generados.
- Firma: `@JsonModel` que genere `object TransferJsonAdapter { fun toJson(t: Transfer): String; fun fromJson(s: String): Transfer }`
  sin reflexión, para `Long`, `String`, nullables y valores por defecto
- Casos: ida y vuelta; compara con kotlinx-serialization (lección `compilerplugins`) en un comentario.

**38 🔴 Un mini Dagger.** Grafo de dependencias al compilar.
- Firma: `@Injectable` en clases y `@Component interface App { fun transferService(): TransferService }`, y un procesador
  que genere `DaggerApp` con las construcciones en orden
- Casos: un grafo de tres niveles se arma; un ciclo o una dependencia faltante da un error de compilación con la cadena.

**39 🔴 Builders multiplataforma.** KSP en KMP.
- Firma: un comentario (o un módulo de prueba fuera del composite) con la configuración de KSP para `commonMain` en un
  proyecto KMP (`kspCommonMainMetadata`), pensado para `11-multiplatform`
- Casos: explica dónde queda el código generado de `commonMain` y por qué hay una configuración de KSP por target.

**40 🔴 KSP2 por dentro.** Leer su código.
- Firma: un documento corto en `ksp/processor/practice/KSP2.md` con el recorrido de una ronda (cómo se crean el
  `Resolver`, las rondas, `finish()`), citando archivos del repositorio de KSP en la versión 2.3.15
- Casos: confirma con una prueba que los archivos escritos en `finish()` se compilan (como el registro de la lección).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Generador de builders y mappers.** Un procesador KSP que, para cada clase anotada, genera un builder y un mapper
desde `Map<String, Any?>`, con errores de compilación propios.
- Firma: `ksp/processor/practice/Ex41BuilderMapperProcessor.kt` (anotación `@GeneratedModel` en el código de prueba),
  `Ex41BuilderMapperProcessorTest.kt` con compilaciones en memoria, y su uso desde `ksp:app` (`ksp(project(":ksp:processor"))`
  ya está) con `Transfer`, `Tick` y `JournalEntry`
- Reglas: builder con valores por defecto respetados (13) y `toBuilder()`; mapper con conversión de `Int` a `Long` y
  errores con el nombre de la clave; errores de compilación para constructor privado, tipo no soportado (por ejemplo,
  `Any`, funciones o genéricos sin resolver) y clase que no es `class`, cada uno apuntando al símbolo; archivos
  aislados por clase y un registro agregado.
- **Se verifica con:** pruebas de compilación en memoria donde el código generado compila y funciona, y donde cada uso
  incorrecto da exactamente el error esperado, apuntando al símbolo.

[↑ Volver al índice](#índice)
