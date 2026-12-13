# 02 · `reflection` — `KClass`, `KProperty`, `kotlin-reflect` y su costo

<!-- toc -->
## Índice

- [02 · `reflection` — `KClass`, `KProperty`, `kotlin-reflect` y su costo](#02--reflection--kclass-kproperty-kotlin-reflect-y-su-costo)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Dos reflexiones sobre la misma clase](#1-dos-reflexiones-sobre-la-misma-clase)
    - [2. Lo que trae la stdlib y lo que pide `kotlin-reflect`](#2-lo-que-trae-la-stdlib-y-lo-que-pide-kotlin-reflect)
    - [3. `KClass` frente a `Class`](#3-kclass-frente-a-class)
    - [4. Referencias: `KProperty1` y `KFunction`](#4-referencias-kproperty1-y-kfunction)
    - [5. Constructores y `callBy`](#5-constructores-y-callby)
    - [6. `reified` y `typeOf`: los genéricos en runtime](#6-reified-y-typeof-los-genéricos-en-runtime)
    - [7. El costo, medido](#7-el-costo-medido)
    - [8. Lo que rompe la reflexión de Kotlin](#8-lo-que-rompe-la-reflexión-de-kotlin)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `06-compiler` · **Paquete:** `dev.raul.oskar.learning.kotlin.reflection` · **Caso:** — (filas del ledger y ticks del Mercado)
**Enlaces:** [temario](../../Temario.md#06--reflection--kclass-kproperty-kotlin-reflect-y-su-costo) · [ejercicios](../../../06-compiler/reflection/src/main/kotlin/dev/raul/oskar/learning/kotlin/reflection/Exercises.md) · [código](../../../06-compiler/reflection/src/main/kotlin/dev/raul/oskar/learning/kotlin/reflection/) · [pruebas](../../../06-compiler/reflection/src/test/kotlin/dev/raul/oskar/learning/kotlin/reflection/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A usar la reflexión de Kotlin cuando hace falta (mappers, serialización, frameworks), a saber qué funciona solo con la
stdlib y qué pide `kotlin-reflect`, y a medir cuánto cuesta. El ejemplo es un mapper genérico de filas
(`Map<String, Any?>`) a `data class`, el corazón de cualquier ORM o cliente JSON.

[↑ Volver al índice](#índice)

## Teoría

### 1. Dos reflexiones sobre la misma clase

Java tiene una reflexión: `Class`, `Field`, `Method`, `Constructor`. Sobre una clase Kotlin funciona, pero ve la
traducción a la JVM (lección `bytecode`): campos privados, getters, el campo estático `Companion`, ninguna propiedad y
ninguna nulabilidad (`javaView` en `Introspection.kt`). Kotlin agrega su propia reflexión, `kotlin.reflect`: `KClass`,
`KProperty`, `KFunction`, `KParameter`, `KType`, que ven el modelo de Kotlin (`kotlinView`: `memo: kotlin.String?`).
Esa información no está en el bytecode "normal": sale de la anotación `@kotlin.Metadata` que kotlinc escribe en cada
clase. → [Reflection][reflection]

[↑ Volver al índice](#índice)

### 2. Lo que trae la stdlib y lo que pide `kotlin-reflect`

La API (`kotlin.reflect.*`) está en la stdlib; la **implementación completa** es otra librería, `kotlin-reflect`
(3.8 MB en 2.4.21, medido), que lee y decodifica `@Metadata`. Sin ella, funciona lo que el compilador puede resolver
solo (medido en la suite `noReflectTest`, que corre sin `kotlin-reflect` en el classpath):

| Operación | Sin `kotlin-reflect` | Prueba |
|---|---|---|
| `Quote::class.simpleName`, `qualifiedName`, `::class.java` | funciona | `class names work with the stdlib alone` |
| `Quote::priceCents.name`, `.get(quote)`, referencias como funciones | funciona | `property references can be read without kotlin-reflect` |
| `Quote::class.members`, `memberProperties`, `primaryConstructor`, `callBy` | **compila** (con un aviso: *Call uses reflection API which is not found in compilation classpath*) **y lanza** `KotlinReflectionNotSupportedError` | `members compile but throw at runtime` |
| Reflexión de Java (`declaredFields`) | funciona | `java reflection keeps working on a kotlin class` |

Por eso frameworks como Spring o Jackson piden `kotlin-reflect` explícitamente, y por eso un error así aparece en
runtime: al compilar solo queda un aviso, fácil de perder entre otros (medido). → [Reflection: JVM dependency][reflection]

[↑ Volver al índice](#índice)

### 3. `KClass` frente a `Class`

`Tick::class` es un `KClass<Tick>`; `Tick::class.java` el `Class<Tick>` de siempre, y `.kotlin` vuelve. `KClass` sabe
de propiedades (`memberProperties`), constructor primario, `isData`, `isSealed`/`sealedSubclasses`, `objectInstance`,
`companionObject`. Un detalle de la JVM: `Long::class.java` es el primitivo `long`, y `Long::class.javaObjectType` el
`java.lang.Long`. → [`kotlin.reflect`][api]

[↑ Volver al índice](#índice)

### 4. Referencias: `KProperty1` y `KFunction`

`TickRow::priceCents` es un `KProperty1<TickRow, Long>`: tiene `name`, `get(receiver)` y, con `kotlin-reflect`,
`returnType` y `javaGetter`. `TickRow::notionalCents` es un `KFunction1<TickRow, Long>` con `call`. Una referencia
**ligada** (`tick::priceCents`) ya trae su receptor. Lo práctico: las referencias son funciones, así que
`list.map(TickRow::priceCents)` funciona sin reflexión real (prueba `callable references are reflection objects too`).

[↑ Volver al índice](#índice)

### 5. Constructores y `callBy`

El mapper (`RowMapper` en `RowMapper.kt`) usa `KClass.primaryConstructor` y sus `KParameter`: nombre, tipo
(`isMarkedNullable`, `jvmErasure`) e `isOptional` (tiene valor por defecto). La diferencia con Java está en `callBy`:
recibe un `Map<KParameter, Any?>` y los parámetros **ausentes** del mapa toman su valor por defecto (por dentro llama
al constructor sintético con la máscara de bits de la lección `bytecode`). Así `currency = "USD"` se respeta sin saber
cuál es el valor (prueba `a missing column with a default value uses the constructor default through callBy`). La
reflexión **no puede** decir cuál es el valor por defecto: solo que existe.

Reglas del mapper: columna presente → valor con su tipo comprobado; ausente con valor por defecto → no se pasa;
ausente y nullable → `null`; ausente y obligatoria → `IllegalArgumentException` con el nombre de la columna.

[↑ Volver al índice](#índice)

### 6. `reified` y `typeOf`: los genéricos en runtime

En Java, `List<Tick>` se borra al compilar y para recuperarlo hace falta un `TypeToken` o un `ParameterizedType`.
Kotlin tiene el mismo borrado, pero una función `inline` con `reified T` copia el tipo concreto en cada llamador:
`rowMapper<JournalEntryRow>()` es `RowMapper(JournalEntryRow::class)` sin escribir la clase. `typeOf<List<TickRow?>>()`
conserva argumentos y nulabilidad (`fullType`, prueba `typeOf keeps the generic arguments …`). `T::class` sin `reified`
no compila: no hay nada que pasar. → [Reified type parameters][reified]

[↑ Volver al índice](#índice)

### 7. El costo, medido

Medido en un Apple M1 Pro con JDK 21, `./gradlew -p 06-compiler :reflection:run` (un millón de filas, tres rondas de
calentamiento, mejor de cinco; varía entre corridas):

| Variante | ns por fila |
|---|---|
| Mapper a mano (`journalEntryByHand`) | ≈ 42–55 |
| Reflexión con la metadata guardada (`RowMapper`) | ≈ 400–435 |
| Reflexión buscando constructor en cada fila (`mapRow`) | ≈ 375–900 |
| **Primera** llamada en una JVM nueva | ≈ 220–300 **ms** (la segunda, ≈ 60 µs) |

Tres lecturas: la reflexión es un orden de magnitud más lenta que el código a mano; lo más caro por fila es `callBy`
(arma un mapa y resuelve los valores por defecto), no buscar el constructor, porque `kotlin-reflect` ya guarda
internamente lo que leyó (por eso guardar la metadata propia gana poco y con mucha varianza); y la primera llamada paga
cargar `kotlin-reflect` y decodificar `@Metadata`, así que en un camino caliente o en el arranque (Android, funciones
serverless) se nota. La salida de fondo: generar el código al compilar (`03 · ksp`, kotlinx-serialization en
`04 · compilerplugins`).

[↑ Volver al índice](#índice)

### 8. Lo que rompe la reflexión de Kotlin

- **Sin `kotlin-reflect`:** compila y falla en runtime (apartado 2).
- **Sin `@Metadata`:** R8/ProGuard sin reglas de conservación la borran o la renombran en Android; la reflexión de
  Kotlin trata la clase como Java o falla, en producción y no en las pruebas (que corren sin minificar). → [Shrink
  code (R8)][r8]
- **Visibilidad:** leer algo `private` pide `isAccessible = true` (y en clases del JDK choca con el sistema de módulos).
- **Clases locales y anónimas:** `qualifiedName` es `null`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 06-compiler :reflection:run --console=plain                 # incluye la medición (un millón de filas)
./gradlew -p 06-compiler :reflection:run --console=plain --args=100000   # medición más corta
./gradlew -p 06-compiler :reflection:test                                # corre también la suite noReflectTest
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Rows.kt`: las filas del caso y el mapper a mano (`journalEntryByHand`).
2. `RowMapper.kt`: `RowMapper`, `rowMapper`, `mapRow` y las reglas por parámetro.
3. `Introspection.kt`: `kotlinView` frente a `javaView`, y `fullType`.
4. `Benchmark.kt` y `Main.kt`: la medición.
5. `ReflectionTest.kt` y, en `src/noReflectTest`, `NoReflectTest.kt` (sin `kotlin-reflect`).

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Rows.kt` | Las filas y el mapper a mano | `JournalEntryRow`, `TickRow`, `journalEntryByHand` | `ReflectionTest` (`the cached mapper keeps its metadata …`, `the same mapper works for the market ticks`) |
| `RowMapper.kt` | Mapper genérico con `primaryConstructor` y `callBy` | `RowMapper`, `rowMapper`, `mapRow` | `the mapper fills the primary constructor …`, `a missing column with a default value …`, `a missing nullable column …`, `a value of the wrong type …`, `a class without a primary constructor …` |
| `Introspection.kt` | Kotlin frente a Java; genéricos en runtime | `kotlinView`, `javaView`, `fullType` | `KClass knows properties and nullability …`, `typeOf keeps the generic arguments …` |
| `Benchmark.kt` | Medición casera con calentamiento | `ledgerRows`, `nanosPerRow` | `the cached mapper keeps its metadata …` (usa `ledgerRows`) |
| `NoReflectTest.kt` (suite `noReflectTest`) | Qué funciona sin `kotlin-reflect` | `Quote` | `NoReflectTest` (todas) |
| `Main.kt` | Primera llamada, vistas y la tabla de costos | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Reflection][reflection] (kotlinlang.org): referencias, `KClass`, dependencia de `kotlin-reflect`.
- [API de `kotlin.reflect`][api]: `KClass`, `KCallable`, `KParameter`, `typeOf`.
- [Reified type parameters][reified]: por qué `T::class` necesita `reified`.
- [Kotlin Metadata JVM library][metadata]: leer `@Metadata` sin `kotlin-reflect`.
- [Shrink, obfuscate, and optimize your app][r8] (Android): reglas de R8 y la metadata.

**Lecturas**

- [kotlinx.serialization guide][kxs]: la alternativa sin reflexión (serializadores generados al compilar).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 15 pruebas (10 con `kotlin-reflect` y 5 en la suite `noReflectTest`); 40 ejercicios más el ⚡
  (6 🎤); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[reflection]: https://kotlinlang.org/docs/reflection.html
[api]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.reflect/
[reified]: https://kotlinlang.org/docs/inline-functions.html
[metadata]: https://kotlinlang.org/docs/metadata-jvm.html
[r8]: https://developer.android.com/build/shrink-code
[kxs]: https://github.com/Kotlin/kotlinx.serialization/blob/master/docs/serialization-guide.md

[↑ Volver al índice](#índice)
