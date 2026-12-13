# 04 · `compilerplugins` — all-open, no-arg, serialization, power-assert, uno propio con FIR

<!-- toc -->
## Índice

- [04 · `compilerplugins` — all-open, no-arg, serialization, power-assert, uno propio con FIR](#04--compilerplugins--all-open-no-arg-serialization-power-assert-uno-propio-con-fir)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué es un plugin del compilador](#1-qué-es-un-plugin-del-compilador)
    - [2. El compilador K2 por dentro: FIR e IR](#2-el-compilador-k2-por-dentro-fir-e-ir)
    - [3. all-open y no-arg: la convivencia con frameworks de Java](#3-all-open-y-no-arg-la-convivencia-con-frameworks-de-java)
    - [4. kotlinx-serialization: generado, no reflexivo](#4-kotlinx-serialization-generado-no-reflexivo)
    - [5. power-assert: el mensaje que se escribe solo](#5-power-assert-el-mensaje-que-se-escribe-solo)
    - [6. Vienen con `kotlinc`, pero se declaran](#6-vienen-con-kotlinc-pero-se-declaran)
    - [7. Un plugin propio: las tres capas de registro](#7-un-plugin-propio-las-tres-capas-de-registro)
    - [8. Probar un plugin](#8-probar-un-plugin)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `06-compiler` · **Paquetes:** `dev.raul.oskar.learning.kotlin.compilerplugins` (los oficiales) y `dev.raul.oskar.learning.kotlin.compilerplugins.fir` (el propio) · **Caso:** — (diagnóstico para el Banco)
**Enlaces:** [temario](../../Temario.md#06--compilerplugins--all-open-no-arg-serialization-power-assert-uno-propio-con-fir) · [ejercicios](../../../06-compiler/compilerplugins/src/main/kotlin/dev/raul/oskar/learning/kotlin/compilerplugins/Exercises.md) · [código](../../../06-compiler/compilerplugins/src/main/kotlin/dev/raul/oskar/learning/kotlin/compilerplugins/) · [plugin FIR](../../../06-compiler/compilerplugins/fir-plugin/src/main/kotlin/dev/raul/oskar/learning/kotlin/compilerplugins/fir/) · [pruebas](../../../06-compiler/compilerplugins/src/test/kotlin/dev/raul/oskar/learning/kotlin/compilerplugins/) · [pruebas del plugin](../../../06-compiler/compilerplugins/fir-plugin/src/test/kotlin/dev/raul/oskar/learning/kotlin/compilerplugins/fir/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. **El plugin propio usa API
> interna del compilador**: está compilado y probado contra kotlinc 2.4.21 exacto y no hay garantía de que cargue en
> otra versión.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué plugins del compilador usa todo proyecto Kotlin de backend y por qué (all-open, no-arg, kotlinx-serialization,
power-assert), cuáles vienen con `kotlinc`, y cómo se escribe uno propio sobre el frontend K2 (FIR): un checker que
avisa cuando una entidad JPA se declara como `data class`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué es un plugin del compilador

Un procesador KSP (lección anterior) corre **al lado** del compilador y solo puede escribir archivos nuevos. Un plugin
del compilador corre **dentro**: participa en el análisis (puede reportar errores y avisos como el propio compilador),
puede agregar declaraciones que el código del usuario ve (FIR) y puede cambiar cuerpos y bytecode (IR). Es lo que
hacen Compose, kotlinx-serialization o el Lombok de Java (que en Java es un truco sobre `javac`). El precio: la API es
interna, cambia entre versiones, y cada plugin se publica para una versión exacta de Kotlin. → [K2 compiler migration
guide][k2]

[↑ Volver al índice](#índice)

### 2. El compilador K2 por dentro: FIR e IR

```
fuente .kt ──► PSI (árbol de sintaxis) ──► FIR (frontend K2: resolución de nombres y tipos, checkers)
                                             │   └─ plugins: FirAdditionalCheckersExtension, generación de declaraciones…
                                             ▼
                                            IR (backend: cuerpos, optimizaciones) ──► bytecode JVM / JS / Wasm / nativo
                                                 └─ plugins: IrGenerationExtension
```

**FIR** (*Frontend Intermediate Representation*) es el árbol del frontend K2 (Kotlin 2.0+): cada declaración resuelta,
con sus tipos y anotaciones. Los diagnósticos del compilador (errores de tipos, avisos) son *checkers* que recorren FIR;
un plugin agrega los suyos con el mismo mecanismo. **IR** es la representación compartida por todos los backends. Un
plugin de "solo análisis" vive entero en FIR; uno que genera código usa FIR para declarar lo que existe (para que el IDE
y el resto del código lo vean) e IR para escribir los cuerpos. → [FIR basics][fir-basics], [docs/fir][fir-docs]

[↑ Volver al índice](#índice)

### 3. all-open y no-arg: la convivencia con frameworks de Java

Kotlin cierra todo por defecto (`final`). Spring crea proxies por **subclase** (CGLIB) para `@Transactional`, `@Async`,
`@Cacheable`: con una clase final, el proxy no puede existir. El plugin **all-open** abre las clases con ciertas
anotaciones y sus miembros; `kotlin-spring` es all-open con las anotaciones de Spring ya cargadas (incluidas las
meta-anotaciones como `@Service`). En la lección, `@Proxied` abre `TransferService` y `ReportService` queda final
(prueba `all-open removes final …`). La trampa: al abrir también las propiedades, una `val` puede sobrescribirse en el
proxy y devolver otra cosa (`FakeProxy`, prueba `an opened val can be overridden …`), que es lo que hace Hibernate con
sus proxies perezosos.

JPA instancia entidades por un constructor **sin argumentos**. **no-arg** lo agrega a las clases anotadas (`kotlin-jpa`
con `@Entity`, `@Embeddable`, `@MappedSuperclass`); es sintético: desde Kotlin `AccountEntity()` no compila, solo la
reflexión lo ve. Y por defecto **no corre los inicializadores**: `val status: String = "OPEN"` queda `null` en un tipo
que Kotlin promete no nullable (prueba `the no-arg constructor does not run initializers …`; la opción
`invokeInitializers = true` los corre). `04-data/jpa` usa los dos plugins. → [all-open][allopen], [no-arg][noarg]

[↑ Volver al índice](#índice)

### 4. kotlinx-serialization: generado, no reflexivo

Jackson lee clases por reflexión en runtime (y con Kotlin necesita su módulo y `kotlin-reflect` para entender
constructores, nulabilidad y valores por defecto). El plugin de kotlinx-serialization genera al compilar, para cada
`@Serializable`, un `TransferRequest.$serializer` y `TransferRequest.serializer()`: el código de (de)serialización ya
escrito, sin reflexión (este módulo no tiene `kotlin-reflect`; prueba `serialization works without reflection …`). Los
valores por defecto se respetan (y con `encodeDefaults = false` no se escriben), un campo obligatorio faltante da
`MissingFieldException` con su nombre, y el mismo modelo sirve en JVM, Android, JS, Wasm y nativo. Es la razón por la que
es el estándar en Kotlin Multiplatform (y en `01 · json`). → [Serialization][serialization], [guía de
kotlinx.serialization][kxs]

[↑ Volver al índice](#índice)

### 5. power-assert: el mensaje que se escribe solo

`assert(x > 0)` en Java falla con un mensaje vacío (o el que escribas). El plugin **power-assert** reescribe las llamadas
a las funciones que se le indiquen para que el mensaje dibuje el valor de cada subexpresión:

```
require(balanceCents - amountCents >= 0)
        |            | |           |  |
        1000         | 2500        |  0
                     -1500         false
```

Se configura en el build (`powerAssert { functions = … }`) con funciones cuyo último parámetro sea el mensaje (`String`
o lambda). Medido en 2.4.21: sin `includedSourceSets = listOf("main", "test")`, el `require` de `Checks.kt` (en `main`)
no se transforma y da `Failed requirement.`; las pruebas sí (prueba `power-assert also rewrites the kotlin-test
assertions …`). → [Power-assert][power-assert]

[↑ Volver al índice](#índice)

### 6. Vienen con `kotlinc`, pero se declaran

La distribución de kotlinc 2.4.21 trae en `lib/` (medido): `allopen`, `noarg`, `kotlinx-serialization`,
`power-assert`, `compose`, `lombok`, `sam-with-receiver` y `assignment`. Que estén ahí no los activa: cada uno se declara
en Gradle (`kotlin("plugin.allopen")`…) con la **misma** versión que Kotlin, y se configura con su bloque (`allOpen`,
`noArg`, `powerAssert`). El plugin **lombok** sirve en módulos mixtos para que Kotlin vea lo que Lombok genera en las
clases Java. → [Lombok][lombok], [Compiler options in Gradle][gradle-options]

[↑ Volver al índice](#índice)

### 7. Un plugin propio: las tres capas de registro

`LedgerPlugin.kt` muestra el mínimo de un plugin K2 que solo analiza:

1. **`LedgerPluginRegistrar`** (`CompilerPluginRegistrar`): el punto de entrada. Declara `pluginId` y `supportsK2 = true`
   y registra el `FirExtensionRegistrar`. El compilador lo encuentra por `ServiceLoader`
   (`META-INF/services/org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar`); una prueba lo pasa a mano. Pide
   `@OptIn(ExperimentalCompilerApi::class)`: el propio compilador avisa que no hay garantías.
2. **`LedgerFirRegistrar`** (`FirExtensionRegistrar`): qué extensiones de FIR agrega (`+::LedgerCheckers`) y qué
   diagnósticos (`registerDiagnosticContainers(LedgerDiagnostics)`).
3. **`LedgerCheckers`** (`FirAdditionalCheckersExtension`): los checkers por tipo de declaración; aquí, uno de clases
   (`regularClassCheckers`).

El checker (`DataClassEntityChecker`, un `FirRegularClassChecker`) recibe cada clase ya resuelta y, con los parámetros
de contexto `CheckerContext` y `DiagnosticReporter`, reporta si es `data` y tiene `jakarta.persistence.Entity`. La
anotación se compara por `ClassId` (paquete + nombre resueltos): un alias de import o el nombre completo dan lo mismo
(prueba `the annotation is matched by its resolved symbol …`). El diagnóstico (`LedgerDiagnostics`) es una *factory*
`warning0` en un `KtDiagnosticsContainer`, con su texto en un `BaseDiagnosticRendererFactory` y la posición
`DATA_MODIFIER` (se subraya el `data`). El nombre de la propiedad, `JPA_ENTITY_AS_DATA_CLASS`, es el que se usa en
`@Suppress` (prueba `the diagnostic can be suppressed …`). → [plugin-sandbox (ejemplo oficial)][sandbox]

¿Por qué ese aviso? Una entidad `data class` tiene `equals`/`hashCode` por todas las columnas (incluido el id que JPA
asigna al persistir, así que cambia dentro de un `Set`), y `toString` recorre relaciones perezosas
(`LazyInitializationException`). Es una regla de revisión que el compilador puede hacer cumplir.

[↑ Volver al índice](#índice)

### 8. Probar un plugin

Como `ksp`, con kotlin-compile-testing: `KotlinCompilation` con `compilerPluginRegistrars = listOf(LedgerPluginRegistrar())`,
fuentes en memoria (con una copia mínima de `jakarta.persistence.Entity`) y los mensajes del compilador, que llevan
archivo, línea y columna: `w: …/Ledger.kt:6:1 Una entidad JPA no debería ser 'data class': …` (prueba `an entity
declared as data class gets the warning at the data modifier`). Para usarlo desde Gradle sin publicarlo, el subproyecto
consumidor lo agrega al classpath de plugins del compilador (`kotlinCompilerPluginClasspathMain(project(…))`, ejercicio
27); los oficiales traen además un plugin de Gradle (`KotlinCompilerPluginSupportPlugin`, ejercicio 28).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 06-compiler :compilerplugins:run --console=plain   # el efecto de cada plugin oficial
./gradlew -p 06-compiler :compilerplugins:test
./gradlew -p 06-compiler :compilerplugins:fir-plugin:test       # el plugin propio, con compilaciones en memoria
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `compilerplugins/build.gradle.kts`: cada plugin declarado y configurado (`allOpen`, `noArg`, `powerAssert`).
2. `Annotations.kt`, `Services.kt`, `Entities.kt`, `Serialization.kt`, `Checks.kt`: un archivo por plugin.
3. `CompilerPluginsTest.kt` y `Main.kt`.
4. `fir-plugin`: `LedgerPlugin.kt` (las tres capas), `DataClassEntityChecker.kt`, `LedgerDiagnostics.kt` y el archivo de
   `META-INF/services`.
5. `LedgerPluginTest.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Annotations.kt`, `Services.kt` | all-open: clases y miembros abiertos | `Proxied`, `TransferService`, `ReportService` | `all-open removes final …`, `an opened val can be overridden …` |
| `Annotations.kt`, `Entities.kt` | no-arg: constructor sintético sin inicializadores | `NoArg`, `AccountEntity` | `no-arg adds a constructor …`, `the no-arg constructor does not run initializers …` |
| `Serialization.kt` | kotlinx-serialization sin reflexión | `TransferRequest`, `ledgerJson`, `toJson`, `fromJson` | `serialization works without reflection …`, `a missing required field …` |
| `Checks.kt` | power-assert en `main` | `debit` | `power-assert draws every subexpression …`, `power-assert also rewrites the kotlin-test assertions …` |
| `Main.kt` | La demo | `main` | — |
| `fir/LedgerPlugin.kt` | Registro del plugin K2 | `LedgerPluginRegistrar`, `LedgerFirRegistrar`, `LedgerCheckers` | `LedgerPluginTest` (todas) |
| `fir/DataClassEntityChecker.kt` | Un checker de FIR | `DataClassEntityChecker`, `ENTITY` | `an entity declared as data class …`, `a plain data class or a regular entity is fine`, `the annotation is matched by its resolved symbol …`, `without the plugin …` |
| `fir/LedgerDiagnostics.kt` | Un diagnóstico propio y su texto | `LedgerDiagnostics`, `JPA_ENTITY_AS_DATA_CLASS` | `the diagnostic can be suppressed …` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [All-open][allopen], [No-arg][noarg], [Power-assert][power-assert], [Serialization][serialization] y [Lombok][lombok]
  (kotlinlang.org): configuración de cada plugin y sus presets (`kotlin-spring`, `kotlin-jpa`).
- [K2 compiler migration guide][k2]: qué cambió con K2, incluidos los plugins.
- [FIR basics][fir-basics] y la carpeta [docs/fir][fir-docs] del repositorio de Kotlin: la arquitectura del frontend.
- [plugin-sandbox][sandbox]: el plugin de ejemplo del repositorio de Kotlin, con checkers, generación en FIR e IR y sus
  pruebas.
- [Compiler options in the Kotlin Gradle plugin][gradle-options].

**Lecturas**

- [Guía de kotlinx.serialization][kxs]: serializadores propios, polimorfismo y formatos.
- [kotlin-compile-testing (kctfork)][kct]: compilar y probar plugins en memoria.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (8 de los plugins oficiales y 5 del plugin FIR en memoria); 40 ejercicios más el ⚡
  (6 🎤); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[k2]: https://kotlinlang.org/docs/k2-compiler-migration-guide.html
[fir-basics]: https://github.com/JetBrains/kotlin/blob/master/docs/fir/fir-basics.md
[fir-docs]: https://github.com/JetBrains/kotlin/tree/master/docs/fir
[sandbox]: https://github.com/JetBrains/kotlin/tree/master/plugins/plugin-sandbox
[allopen]: https://kotlinlang.org/docs/all-open-plugin.html
[noarg]: https://kotlinlang.org/docs/no-arg-plugin.html
[serialization]: https://kotlinlang.org/docs/serialization.html
[kxs]: https://github.com/Kotlin/kotlinx.serialization/blob/master/docs/serialization-guide.md
[power-assert]: https://kotlinlang.org/docs/power-assert.html
[lombok]: https://kotlinlang.org/docs/lombok.html
[gradle-options]: https://kotlinlang.org/docs/gradle-compiler-options.html
[kct]: https://github.com/ZacSweers/kotlin-compile-testing

[↑ Volver al índice](#índice)
