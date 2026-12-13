# 03 · `ksp` — KSP frente a kapt

<!-- toc -->
## Índice

- [03 · `ksp` — KSP frente a kapt](#03--ksp--ksp-frente-a-kapt)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Generar código al compilar: de APT a KSP](#1-generar-código-al-compilar-de-apt-a-ksp)
    - [2. Las piezas de un procesador](#2-las-piezas-de-un-procesador)
    - [3. Lo que KSP puede y no puede hacer](#3-lo-que-ksp-puede-y-no-puede-hacer)
    - [4. Errores que apuntan al código del usuario](#4-errores-que-apuntan-al-código-del-usuario)
    - [5. Procesamiento incremental: `isolating` frente a `aggregating`](#5-procesamiento-incremental-isolating-frente-a-aggregating)
    - [6. KSP en Gradle](#6-ksp-en-gradle)
    - [7. Probar un procesador sin Gradle](#7-probar-un-procesador-sin-gradle)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `06-compiler` · **Paquetes:** `dev.raul.oskar.learning.kotlin.ksp.processor` (el procesador) y `dev.raul.oskar.learning.kotlin.ksp` (la app que lo usa) · **Caso:** — (entidades del Banco y del Mercado)
**Enlaces:** [temario](../../Temario.md#06--ksp--ksp-frente-a-kapt) · [ejercicios](../../../06-compiler/ksp/app/src/main/kotlin/dev/raul/oskar/learning/kotlin/ksp/Exercises.md) · [procesador](../../../06-compiler/ksp/processor/src/main/kotlin/dev/raul/oskar/learning/kotlin/ksp/processor/) · [app](../../../06-compiler/ksp/app/src/main/kotlin/dev/raul/oskar/learning/kotlin/ksp/) · [pruebas del procesador](../../../06-compiler/ksp/processor/src/test/kotlin/dev/raul/oskar/learning/kotlin/ksp/processor/) · [pruebas de la app](../../../06-compiler/ksp/app/src/test/kotlin/dev/raul/oskar/learning/kotlin/ksp/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. Versiones: KSP 2.3.15 (API y
> plugin de Gradle), KotlinPoet 2.4.0, kotlin-compile-testing (kctfork) 0.15.0.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A generar código en tiempo de compilación con KSP (el reemplazo de kapt), a entender por qué kapt es lento, y a
escribir y probar un procesador con errores propios que apuntan al código del usuario.

[↑ Volver al índice](#índice)

## Teoría

### 1. Generar código al compilar: de APT a KSP

En Java, los procesadores de anotaciones (APT, `javax.annotation.processing.Processor`, JSR 269) corren dentro de
`javac`: leen elementos anotados y escriben archivos nuevos. Así funcionan Dagger, MapStruct, Room, AutoValue o
Immutables. `javac` no entiende Kotlin, así que para usarlos desde Kotlin apareció **kapt**: genera *stubs* Java de
**todo** el módulo (firmas sin cuerpo), corre APT sobre ellos y compila lo generado. Es un paso de análisis completo
extra, y los procesadores ven Kotlin traducido a Java (sin nulabilidad, sin `data`, sin valores por defecto). kapt sigue
soportado, pero su documentación recomienda KSP cuando la librería lo soporta y kapt solo cuando no. → [kapt][kapt],
[`Processor`][apt]

**KSP** (*Kotlin Symbol Processing*, de Google) es una API de procesadores que se engancha al compilador de Kotlin y
expone **símbolos de Kotlin**: `KSClassDeclaration`, `KSFunctionDeclaration`, `KSValueParameter` con su
nulabilidad y si tiene valor por defecto. Sin stubs no hay ese análisis extra: ahí está la diferencia de velocidad
(cuánta, depende del módulo; el ejercicio 23 la mide). KSP2 está construido sobre el frontend K2 y se publica con su
propia numeración (2.3.15 aquí), desacoplada de la versión exacta de Kotlin (antes, KSP1 iba atado: `1.9.x-1.0.y`). →
[KSP overview][overview], [Why KSP][why], [google/ksp][ksp-gh]

[↑ Volver al índice](#índice)

### 2. Las piezas de un procesador

| Java (APT) | KSP | En la lección |
|---|---|---|
| `Processor` registrado en `META-INF/services` (o `@AutoService`) | `SymbolProcessorProvider` en `META-INF/services/com.google.devtools.ksp.processing.SymbolProcessorProvider` | `BuilderProcessorProvider` |
| `process(annotations, roundEnv)` | `process(resolver): List<KSAnnotated>` (lo que devuelve se reintenta en la ronda siguiente) | `BuilderProcessor.process` |
| `roundEnv.getElementsAnnotatedWith` | `resolver.getSymbolsWithAnnotation(nombre)` | `GENERATE_BUILDER` |
| `Filer.createSourceFile` | `codeGenerator.createNewFile(dependencies, …)` | KotlinPoet `writeTo` |
| `Messager.printMessage(ERROR, msg, element)` | `logger.error(msg, symbol)` | constructor privado, no-clase |
| JavaPoet | KotlinPoet (+ `kotlinpoet-ksp`: `toTypeName()`, `toClassName()`) | `generateBuilder` |

El procesador de la lección genera por cada clase con `@GenerateBuilder` un `<Clase>Builder` con propiedades nullables
y `build()`, y una función `build<Clase> { }`; al final, un registro `GeneratedBuilders` con todas las clases. La
anotación vive en la app (`ksp:app`), no en el procesador: el procesador la busca por nombre. → [KSP quickstart][quickstart],
[KotlinPoet y KSP][poet-ksp]

[↑ Volver al índice](#índice)

### 3. Lo que KSP puede y no puede hacer

- **Solo genera archivos nuevos.** No puede agregar un método a `Transfer` ni cambiar un cuerpo: para eso hace falta un
  plugin del compilador (`04 · compilerplugins`). Lo que sí puede: extensiones, clases hermanas, recursos.
- **Ve lo que existe, no las expresiones.** Sabe que un parámetro tiene valor por defecto (`hasDefault`), pero no cuál
  es: el builder de la lección trata un no nullable con valor por defecto como obligatorio (ejercicio 13).
- **Rondas.** Si una clase anotada usa un tipo que genera otro procesador, en la primera ronda no valida
  (`validate()`); se devuelve y KSP la vuelve a pasar cuando el tipo exista.
- **`finish()`** corre al terminar las rondas; medido: los archivos escritos ahí (el registro) también se compilan.

[↑ Volver al índice](#índice)

### 4. Errores que apuntan al código del usuario

`logger.error("…", symbol)` hace fallar la compilación con un mensaje que lleva archivo y línea del símbolo: `e: [ksp]
…/Ledger.kt:5: @GenerateBuilder necesita un constructor primario no privado en AccountId` (medido: la línea es la de la
declaración `class …`, no la de la anotación; prueba `a private constructor is a compile error that points at the class`).
Un procesador que **lanza** una excepción, en cambio, da algo ilegible: durante esta lección un formato mal escrito de
KotlinPoet dio `e: [ksp] java.lang.IllegalArgumentException: invalid format string` y una traza del worker de Gradle,
sin ninguna pista de qué clase lo provocó.

[↑ Volver al índice](#índice)

### 5. Procesamiento incremental: `isolating` frente a `aggregating`

KSP soporta compilación incremental si cada archivo generado declara de qué archivos fuente depende
(`Dependencies(aggregating, vararg files)`):

- **Aislado** (`aggregating = false`): depende solo de los archivos listados. Cada builder declara el archivo de su
  clase: si cambia `Tick.kt`, se regenera solo `TickBuilder.kt`.
- **Agregado** (`aggregating = true`): puede depender de cualquier archivo, incluso de los nuevos. El registro
  `GeneratedBuilders` lo es: cualquier cambio en una clase anotada (o una nueva) lo regenera.

Declararlo mal rompe el build incremental en silencio: un aislado que en realidad lee otros archivos queda viejo; un
agregado de más regenera siempre. → [Incremental processing][incremental]

[↑ Volver al índice](#índice)

### 6. KSP en Gradle

```kotlin
plugins { id("com.google.devtools.ksp") version "2.3.15" }
dependencies { ksp(project(":ksp:processor")) }
```

`ksp(…)` es una configuración propia: el procesador corre al compilar y **no** viaja en el classpath de la app. Lo
generado queda en `build/generated/ksp/main/kotlin` y el plugin lo agrega al source set `main` (prueba `generated sources
live under build …`); si un IDE no lo ve, compila en Gradle y se ve rojo en IntelliJ. Mezclar kapt y KSP en un módulo
paga los dos costos: conviene confirmar que cada librería tiene versión KSP (Room, Moshi, Dagger/Hilt la tienen). →
[KSP quickstart][quickstart]

[↑ Volver al índice](#índice)

### 7. Probar un procesador sin Gradle

kotlin-compile-testing (el fork mantenido, `dev.zacsweers.kctfork`) compila en memoria: fuentes escritos en la prueba,
KSP2 con el proveedor, y kotlinc sobre todo eso. Se mira `exitCode`, `messages` (con los errores del procesador), el
directorio generado (`kspSourcesDir`) y el `classLoader` para correr el resultado (`BuilderProcessorTest`). La 0.15.0
compila con Kotlin 2.4.21 (la 0.16.0 ya pide 2.5.0) y trae la implementación de KSP 2.3.14, que el build alinea a
2.3.15. → [kotlin-compile-testing][kct]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 06-compiler :ksp:app:run --console=plain   # usa lo que KSP generó al compilar
./gradlew -p 06-compiler :ksp:processor:test            # compilaciones en memoria
./gradlew -p 06-compiler :ksp:app:test
ls 06-compiler/ksp/app/build/generated/ksp/main/kotlin/dev/raul/oskar/learning/kotlin/ksp/
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `ksp:app` → `GenerateBuilder.kt` y `Entities.kt`: qué se anota.
2. `ksp:processor` → `BuilderProcessor.kt`: `BuilderProcessorProvider`, `process`, `generateBuilder`, `finish`, y el
   archivo de `META-INF/services`.
3. Lo generado en `build/generated/ksp/main/kotlin` (`TransferBuilder.kt`, `GeneratedBuilders.kt`).
4. `BuilderProcessorTest.kt` (en memoria) y `KspTest.kt` (lo generado, usado desde Gradle).
5. `Main.kt` de la app.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `processor/BuilderProcessor.kt` | Proveedor, rondas, generación con KotlinPoet, errores, aislado frente a agregado | `GENERATE_BUILDER`, `BuilderProcessorProvider`, `BuilderProcessor` (`process`, `generateBuilder`, `finish`) | `BuilderProcessorTest` (todas) |
| `processor/…/META-INF/services/…SymbolProcessorProvider` | El registro por `ServiceLoader` | — | `BuilderProcessorTest`, y que `ksp:app` genere |
| `app/GenerateBuilder.kt` | La anotación (retención `SOURCE`) | `GenerateBuilder` | `KspTest` |
| `app/Entities.kt` | Las clases anotadas | `Transfer`, `Tick`, `JournalEntry` | `KspTest` (`the generated dsl builds the class`, `a nullable parameter nobody set …`, `a missing required parameter …`, `the builder class can be used directly too`, `the aggregating registry …`, `generated sources live under build …`) |
| `app/Main.kt` | La demo | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [KSP overview][overview], [Why KSP][why] y [KSP quickstart][quickstart] (kotlinlang.org): el modelo, la comparación
  con kapt y cómo se arma un procesador.
- [Incremental processing][incremental] y [Multiple round processing][rounds]: `aggregating`, `isolating` y rondas.
- [KSP: how it models Kotlin code][details]: qué símbolos expone y sus límites.
- [kapt][kapt]: lo que reemplaza KSP y su estado.
- [`javax.annotation.processing.Processor`][apt]: el modelo de Java.

**Lecturas**

- [google/ksp][ksp-gh]: el repositorio (versiones, ejemplos, KSP2).
- [KotlinPoet][poet] y [KotlinPoet y KSP][poet-ksp]: generar Kotlin desde un procesador.
- [kotlin-compile-testing (kctfork)][kct]: compilar y probar en memoria.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas (5 del procesador en memoria y 6 de la app); 40 ejercicios más el ⚡ (6 🎤); 0 resueltos
  en `practice/`.
- **Falta:** nada de esta lección. Room con KSP se usa en `12-android` (B7).

[kapt]: https://kotlinlang.org/docs/kapt.html
[apt]: https://docs.oracle.com/en/java/javase/21/docs/api/java.compiler/javax/annotation/processing/Processor.html
[overview]: https://kotlinlang.org/docs/ksp-overview.html
[why]: https://kotlinlang.org/docs/ksp-why-ksp.html
[quickstart]: https://kotlinlang.org/docs/ksp-quickstart.html
[incremental]: https://kotlinlang.org/docs/ksp-incremental.html
[rounds]: https://kotlinlang.org/docs/ksp-multi-round.html
[details]: https://kotlinlang.org/docs/ksp-kotlin-model.html
[ksp-gh]: https://github.com/google/ksp
[poet]: https://square.github.io/kotlinpoet/
[poet-ksp]: https://square.github.io/kotlinpoet/interop-ksp/
[kct]: https://github.com/ZacSweers/kotlin-compile-testing

[↑ Volver al índice](#índice)
