# Ejercicios: `KClass`, `KProperty`, `kotlin-reflect` y su costo

<!-- toc -->
## Índice

- [Ejercicios: `KClass`, `KProperty`, `kotlin-reflect` y su costo](#ejercicios-kclass-kproperty-kotlin-reflect-y-su-costo)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `reflection` · **Dónde se resuelven:** `reflection/practice/ExNN<Nombre>.kt` (en
> `06-compiler/reflection/src/main/kotlin/...`) y su prueba en `reflection/src/test/kotlin/.../reflection/practice/ExNN<Nombre>Test.kt`;
> lo que debe correr **sin** kotlin-reflect va en `reflection/src/noReflectTest/kotlin/.../reflection/practice/` · **Correr:**
> `./gradlew -p 06-compiler :reflection:test --tests '*.reflection.practice.*'` (y `:reflection:noReflectTest`)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa las filas de la lección (`JournalEntryRow`, `TickRow`, `journalEntryByHand`), el mapper (`RowMapper`,
> `rowMapper<T>()`, `mapRow`), `kotlinView`, `javaView`, `fullType` y, para medir, `ledgerRows` y `nanosPerRow`. Las
> mediciones son caseras (calentamiento + mejor de varias): sirven para comparar órdenes de magnitud; anota la máquina y
> el JDK. "Explica en un comentario" va en la prueba, junto al caso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 13, 17, 25, 31.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué aporta `KClass` sobre `Class`?** Con una prueba.
- Firma: una prueba que describe `JournalEntryRow` con `kotlinView` y con `javaView`
- Casos: Kotlin ve `memo: kotlin.String?` (nulabilidad) y propiedades; Java ve campos y getters. Responde en un
  comentario de dónde saca Kotlin lo que Java no tiene (`@Metadata`).

**02 🟢 `::class` y `::class.java`.** Ida y vuelta.
- Firma: `fun javaAndBack(): Boolean` con `TickRow::class.java.kotlin == TickRow::class`
- Casos: `true`; `Long::class.java` es `long` y `Long::class.javaObjectType` es `java.lang.Long`. Explica la diferencia.

**03 🟢 `simpleName` y `qualifiedName`.** Sin kotlin-reflect.
- Firma: en `noReflectTest`, nombres de una clase anidada, de una local y de un objeto anónimo
- Casos: la anidada tiene los dos; la local, `simpleName` pero `qualifiedName` `null`; la anónima, los dos `null` (mídelo).

**04 🟢 Referencias a propiedades.** `KProperty1`.
- Firma: `fun <T, R> column(prop: KProperty1<T, R>, rows: List<T>): List<R> = rows.map { prop.get(it) }`
- Casos: `column(TickRow::priceCents, ticks)`; también corre en `noReflectTest` con su propia clase.

**05 🟢 🎤 ¿Qué necesita `kotlin-reflect` y qué no?** Una tabla con pruebas.
- Firma: en `noReflectTest`, un caso por operación: `simpleName`, `isInstance`, referencia a propiedad (`name`, `get`),
  referencia a función (`invoke`), `members`, `primaryConstructor`, `typeOf<T>()`
- Casos: cada uno funciona o lanza `KotlinReflectionNotSupportedError` (o no compila sin `kotlin-reflect` en el
  classpath: anótalo). Responde con la tabla en un comentario.

**06 🟢 `isInstance` y `cast`.** Sin `as`.
- Firma: `fun <T : Any> pick(type: KClass<T>, values: List<Any>): List<T>`
- Casos: elige solo los `TickRow` de una lista mezclada; `safeCast` devuelve `null` para el resto.

**07 🟢 `memberProperties` ordenadas.** Por el constructor.
- Firma: `fun columnsInConstructorOrder(type: KClass<*>): List<String>`
- Casos: `JournalEntryRow` → `id, description, bookedOn, memo, currency` (no alfabético). Explica por qué
  `memberProperties` no garantiza orden.

**08 🟢 Valores por defecto.** `isOptional`.
- Firma: `fun optionalColumns(type: KClass<*>): List<String>`
- Casos: `JournalEntryRow` → `memo, currency`; `TickRow` → vacía. Explica por qué la reflexión no puede decirte **cuál**
  es el valor por defecto.

**09 🟢 Referencia a función.** `KFunction`.
- Firma: `val notional: KFunction1<TickRow, Long> = TickRow::notionalCents`
- Casos: `notional(tick)` y `notional.call(tick)` dan lo mismo; `notional.name` es `notionalCents`.

**10 🟢 Referencia ligada.** El receptor dentro.
- Firma: `val price = tick::priceCents`
- Casos: `price()` sin argumentos; `price.get()`; compara con `TickRow::priceCents` (no ligada) en un comentario.

**11 🟢 `typeOf` con nullables.** Lo que guarda.
- Firma: `inline fun <reified T> describe(): String = typeOf<T>().toString()`
- Casos: `List<TickRow?>`, `Map<String, List<Long>>` y `TickRow?` conservan argumentos y `?`.

**12 🟢 `objectInstance` y `companionObject`.** Los singletons.
- Firma: `fun companionConstant(): Any?` que lee `SOURCE` del companion de `TickRow` por reflexión
- Casos: `"feed-demo"`; `TickRow::class.companionObjectInstance` no es `null`; una clase sin companion da `null`.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué `T::class` necesita `reified`?** Con pruebas.
- Firma: `fun <T : Any> broken(): KClass<T>` (comentado, con el error) y `inline fun <reified T : Any> works(): KClass<T>`
- Casos: `works<TickRow>()` es `TickRow::class`; responde en un comentario qué es el borrado de tipos y cómo lo resuelve
  `reified` (copia el tipo en cada llamador).

**14 🟡 Mapper inverso.** De objeto a fila.
- Firma: `fun <T : Any> toRow(value: T): Map<String, Any?>` con `memberProperties`
- Casos: `toRow(journalEntryByHand(row))` vuelve a dar la fila (con los valores por defecto incluidos); ida y vuelta con
  `RowMapper` da el mismo objeto.

**15 🟡 Nombres de columnas.** Una anotación propia.
- Firma: `@Target(AnnotationTarget.VALUE_PARAMETER) annotation class Column(val name: String)` y un mapper que la respete
- Casos: `@Column("booked_on") val bookedOn` se llena desde `booked_on`; sin anotación, el nombre del parámetro.
  Explica por qué hace falta `VALUE_PARAMETER` y no `PROPERTY`.

**16 🟡 Conversión de tipos.** `Int` a `Long`, `String` a `LocalDate`.
- Firma: un `RowMapper` con un mapa de conversores `Map<KClass<*>, (Any) -> Any>`
- Casos: un `id` que llega como `Int` se convierte; una fecha como `"2026-10-07"`; un tipo sin conversor da el error de la
  lección.

**17 🟡 🎤 ¿Cómo se evita el costo de la reflexión en un camino caliente?** Medirlo.
- Firma: con `nanosPerRow` y `ledgerRows(200_000)`: a mano, `RowMapper` (caché) y `mapRow` (sin caché)
- Casos: anota la tabla. Responde en un comentario: se guarda la metadata (constructor, parámetros) o, mejor, se genera
  el código al compilar (KSP, kotlinx-serialization); kotlin-reflect ya cachea por dentro parte de lo que buscas.

**18 🟡 `call` frente a `callBy`.** Qué cuesta el mapa.
- Firma: un mapper que use `constructor.call(*args)` cuando la fila trae todas las columnas y `callBy` si falta alguna
- Casos: mismos resultados; mide las dos variantes y anota cuánto se gana.

**19 🟡 La primera llamada.** En frío.
- Firma: una prueba en una JVM nueva (un `Test` con `forkEvery = 1` o un `ProcessBuilder` sobre `java`) que mide la
  primera llamada a `rowMapper<TickRow>()` y la segunda
- Casos: anota los dos tiempos; la primera es órdenes de magnitud más lenta (la lección midió cientos de ms frente a
  decenas de µs en este Mac).

**20 🟡 Visibilidad.** `isAccessible`.
- Firma: `class Vault(private val pin: String)` y una lectura de `pin` por reflexión de Kotlin
- Casos: sin `isAccessible = true` lanza `IllegalCallableAccessException`; con ella, se lee. Explica por qué esto choca
  con el sistema de módulos de Java para clases del JDK.

**21 🟡 Setters por reflexión.** `KMutableProperty1`.
- Firma: `fun <T> setAll(target: T, values: Map<String, Any?>)` que asigne solo `var`
- Casos: en una clase con `var status` y `val id`, `status` cambia e `id` se reporta como no asignable.

**22 🟡 `sealed` por reflexión.** Las subclases.
- Firma: `sealed interface LedgerEvent` con tres implementaciones y `fun eventTypes(): List<String>` con `sealedSubclasses`
- Casos: las tres, en orden; agregar una cuarta cambia el resultado sin tocar `eventTypes`.

**23 🟡 Enumeraciones.** `enumValueOf` genérico.
- Firma: `inline fun <reified E : Enum<E>> parseEnum(text: String): E?`
- Casos: `parseEnum<Side>("BUY")`; mayúsculas y minúsculas; desconocido → `null`. Sin kotlin-reflect: ¿funciona? (mídelo
  en `noReflectTest`).

**24 🟡 Anotaciones en runtime.** `RUNTIME` frente a `BINARY`.
- Firma: dos anotaciones con distinta retención sobre una clase y `findAnnotation<T>()`
- Casos: solo la `RUNTIME` se encuentra; explica qué hace cada retención en el bytecode.

**25 🟡 🎤 La reflexión de Java sobre Kotlin.** Lo que confunde.
- Firma: `javaView` de una clase con `companion object`, propiedad `lateinit`, `@JvmField` y propiedad de extensión
- Casos: aparecen `Companion`, el campo público del `lateinit`, el campo `@JvmField` sin getter, y la extensión no está.
  Responde en un comentario por qué Jackson sin su módulo de Kotlin se confunde con esto.

**26 🟡 Constructores secundarios.** Cuál elige el mapper.
- Firma: una clase con constructor primario y uno secundario, y un mapper que elija el constructor con más parámetros
  que la fila puede llenar
- Casos: una fila parcial usa el secundario; una completa, el primario. Explica por qué la lección solo usa el primario.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 Clases anidadas.** Un mapper recursivo.
- Firma: `data class Transfer(val id: Long, val from: AccountRef, val to: AccountRef)` con
  `data class AccountRef(val id: String, val currency: String)` y filas con claves `from.id`, `from.currency`…
- Casos: arma los objetos anidados; una clave faltante en un anidado nombra la ruta completa (`from.currency`).

**28 🟠 Colecciones genéricas.** El argumento de tipo.
- Firma: un mapper que llene `val tags: List<String>` desde un valor `"a,b,c"`, leyendo `p.type.arguments`
- Casos: `List<String>` y `Set<Long>`; un `List<TickRow>` da un error claro.

**29 🟠 `value class` por reflexión.** El tipo de adentro.
- Firma: `@JvmInline value class Cents(val v: Long)` en un parámetro del constructor y un mapper que la acepte desde `Long`
- Casos: funciona con `callBy`; anota qué devuelve `p.type.classifier` y cómo se construye la caja (mídelo:
  `primaryConstructor` de `Cents`).

**30 🟠 Caché por clase.** Concurrente.
- Firma: `object Mappers { fun <T : Any> of(type: KClass<T>): RowMapper<T> }` con un `ConcurrentHashMap`
- Casos: 8 hilos pidiendo el mismo tipo reciben la misma instancia (o al menos una por hilo sin errores); explica
  `computeIfAbsent` y su trampa con recursión.

**31 🟠 🎤 R8 y la metadata.** Simularlo.
- Firma: una prueba que carga `JournalEntryRow` con un `ClassLoader` que le quita la anotación `@Metadata` (ASM en las
  pruebas, o el 36 de `bytecode`)
- Casos: `kotlinView` falla o devuelve otra cosa; responde en un comentario qué reglas de R8/ProGuard conservan la
  metadata en Android y por qué el error aparece en producción y no en las pruebas.

**32 🟠 `MethodHandle` frente a `KFunction`.** Medido.
- Firma: llamar a `TickRow::notionalCents` un millón de veces con `call`, con `javaMethod.invoke` y con un `MethodHandle`
  (`MethodHandles.lookup().unreflect`)
- Casos: anota la tabla con calentamiento; explica por qué el `MethodHandle` gana en caliente.

**33 🟠 Validación declarativa.** Anotaciones propias.
- Firma: `@Positive`, `@MaxLength(n)` en parámetros y `fun validate(value: Any): List<String>`
- Casos: una transferencia con monto negativo y descripción larga da dos errores con el nombre de la propiedad.

**34 🟠 Un `toString` genérico.** Con nulos y anidados.
- Firma: `fun describe(value: Any): String` que imprima propiedades en orden de constructor y oculte las anotadas `@Secret`
- Casos: `JournalEntryRow` con `memo` null; una clase con `@Secret val token` muestra `token=***`.

**35 🟠 Mapper sin kotlin-reflect.** Solo Java.
- Firma: en `noReflectTest`, un mapper con `Class.getDeclaredConstructors()` y los nombres de parámetros del bytecode
  (`-java-parameters` en el compilador de las pruebas)
- Casos: funciona para una clase sin valores por defecto; explica por qué no puede respetar los valores por defecto ni
  la nulabilidad.

**36 🟠 Diferencias de `equals` entre referencias.** `KProperty` como clave.
- Firma: un `Map<KProperty1<TickRow, *>, String>` con etiquetas por columna
- Casos: `TickRow::priceCents` creado en dos sitios es la misma clave (mídelo: `==` y `hashCode`); explica por qué
  importa para cachés.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un mini Jackson.** Serializar a JSON por reflexión.
- Firma: `fun toJson(value: Any?): String` y `fun <T : Any> fromJson(type: KClass<T>, json: String): T` para clases con
  `Long`, `String`, nullables, valores por defecto, `List` y anidadas
- Casos: ida y vuelta de `JournalEntryRow` y de una transferencia anidada; mide frente a kotlinx-serialization de la
  lección `compilerplugins` (sin reflexión) y anota la diferencia.

**38 🔴 Inyección de dependencias por reflexión.** Un contenedor mínimo.
- Firma: `class Container { fun <T : Any> get(type: KClass<T>): T }` que construya por el constructor primario,
  recursivamente, con singletons
- Casos: `TransferService(repo, clock)` se arma solo; un ciclo da un error con la cadena; compara con Koin/Hilt en un
  comentario (`12-android`).

**39 🔴 Un mapper generado en runtime.** Sin `callBy` en el camino caliente.
- Firma: un `RowMapper` que la primera vez arme una lambda que llame al constructor por `MethodHandle` con los
  argumentos en orden (resolviendo los valores por defecto con el método sintético del constructor `…, int, DefaultConstructorMarker`)
- Casos: mismos resultados que `RowMapper`; mide con un millón de filas y compara con el mapper a mano.

**40 🔴 Costo de memoria.** Lo que retiene kotlin-reflect.
- Firma: medir el heap usado antes y después de reflejar 200 clases generadas (por ejemplo, con KSP o escritas por un
  script) usando `MemoryMXBean` y un `System.gc()` en el medio
- Casos: anota cuánto ocupa la metadata en caché y qué pasa con `SoftReference` bajo presión de memoria (`-Xmx` chico).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Mapper por reflexión frente a uno escrito a mano.** El mapper genérico completo y su versión a mano, medidos.
- Firma: `reflection/practice/Ex41Mappers.kt` con `ReflectiveMapper<T>` (constructor primario, nombres, valores por
  defecto con `callBy`, nullables, conversión básica de tipos) y los mappers a mano de `JournalEntryRow` y `TickRow`;
  `Ex41MappersTest.kt`; `Ex41Benchmark.kt` con un `main` y su tabla en `reflection/practice/BENCHMARK.md`
- Reglas: errores con el nombre de la columna; caché de la metadata activable (`cache = true/false`); el benchmark
  calienta, repite y reporta mediana con un millón de filas.
- **Se verifica con:** pruebas de valores por defecto, nulos y claves faltantes, y una medición con calentamiento (un
  millón de filas) guardada en la lección, con y sin caché de la metadata.

[↑ Volver al índice](#índice)
