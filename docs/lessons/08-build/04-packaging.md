# 04 · `packaging` — Fat jar, jlink, GraalVM native image

<!-- toc -->
## Índice

- [04 · `packaging` — Fat jar, jlink, GraalVM native image](#04--packaging--fat-jar-jlink-graalvm-native-image)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Las cuatro formas, medidas](#1-las-cuatro-formas-medidas)
    - [2. Fat jar con Shadow y `META-INF/services`](#2-fat-jar-con-shadow-y-meta-infservices)
    - [3. La distribución de `application`](#3-la-distribución-de-application)
    - [4. jlink: un runtime propio](#4-jlink-un-runtime-propio)
    - [5. GraalVM native image: el mundo cerrado](#5-graalvm-native-image-el-mundo-cerrado)
    - [6. Lo que costó compilarlo (medido)](#6-lo-que-costó-compilarlo-medido)
    - [7. Probar los paquetes](#7-probar-los-paquetes)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-build` · **Paquete:** `dev.raul.oskar.learning.kotlin.packaging` · **Caso:** Banco (el conciliador de extracto)
**Enlaces:** [temario](../../Temario.md#08--packaging--fat-jar-jlink-graalvm-native-image) · [ejercicios](../../../08-build/packaging/src/main/kotlin/dev/raul/oskar/learning/kotlin/packaging/Exercises.md) · [código](../../../08-build/packaging/src/main/kotlin/dev/raul/oskar/learning/kotlin/packaging/) · [build](../../../08-build/packaging/build.gradle.kts) · [pruebas](../../../08-build/packaging/src/test/kotlin/dev/raul/oskar/learning/kotlin/packaging/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. Medido en macOS arm64 con JDK 21,
> Shadow 9.6.1, GraalVM CE 21.0.2 y Native Build Tools 1.1.21.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A empaquetar una aplicación Kotlin para distribuirla de cuatro formas (jar con dependencias, distribución con scripts,
runtime propio con jlink y binario nativo con GraalVM) y a medir qué cambia en tamaño y arranque. La aplicación es el
conciliador de extracto del Banco como herramienta de línea de comandos.

[↑ Volver al índice](#índice)

## Teoría

### 1. Las cuatro formas, medidas

| Paquete | Tarea | Qué entrega | Tamaño | Arranque (CLI corta) |
|---|---|---|---|---|
| Fat jar | `shadowJar` | Un jar con la app, la stdlib y todas las dependencias | 6,5 MB | ~0,09 s (con un JDK 21 instalado) |
| Distribución | `installDist`, `distZip` | `bin/reconcile` (+ `.bat`) y `lib/` con un jar por dependencia | 6,5 MB | ~0,10 s |
| Imagen de jlink | `jlinkImage` | Un JRE recortado (solo `java.base`) y la app al lado | 37 MB (31 MB de runtime) | ~0,14 s |
| Binario nativo | `nativeCompile` | Un ejecutable sin JVM | 14,4 MiB | ~10 ms |

Medido con tres corridas de la CLI sobre los CSV de muestra; varía entre máquinas. La compilación nativa tardó unos 28
segundos y casi 1 GB de memoria. La imagen de jlink arranca más lento que el JDK instalado: este trae un archivo CDS
(*Class Data Sharing*) y la imagen recortada no lo genera si no se pide (ejercicio 22). → [application][application]

[↑ Volver al índice](#índice)

### 2. Fat jar con Shadow y `META-INF/services`

Un fat jar junta todo en un jar ejecutable con `java -jar` (Shadow pone el `Main-Class` desde `application`). La trampa
del temario: varias librerías traen archivos con el mismo nombre, y los de `META-INF/services` (el registro del
`ServiceLoader`, que usan por ejemplo los drivers JDBC) se pisan: queda uno y el `ServiceLoader` deja de ver los demás.
`mergeServiceFiles()` los fusiona. Medido con Shadow 9.6.1: **solo no alcanza**. La estrategia de duplicados por defecto
(`EXCLUDE`) descarta el segundo archivo antes de que llegue al transformador; hay que dejar pasar los duplicados de esa
carpeta (`filesMatching("META-INF/services/**") { duplicatesStrategy = INCLUDE }`). La lección lo muestra con dos
drivers que nadie usa (H2 y PostgreSQL): el jar fusionado registra los dos y `shadowJarWithoutMerge` solo el de H2 (prueba
`the fat jar merges META-INF services only when told to`). → [Shadow][shadow], [Merging][shadow-merging]

[↑ Volver al índice](#índice)

### 3. La distribución de `application`

El plugin `application` (el mismo que usa `run` en todo el repo) arma una distribución con scripts de arranque para Unix
y Windows y los jars sin fusionar en `lib/`: nada se pisa, y el classpath queda visible. Es lo más simple cuando el
destino tiene Java (prueba `the application distribution has a start script and its jars`). → [application][application]

[↑ Volver al índice](#índice)

### 4. jlink: un runtime propio

`jlink` arma un JRE con solo los módulos que hacen falta. `jdeps --print-module-deps` dice cuáles (aquí, `java.base`:
la stdlib de Kotlin y kotlinx-serialization no piden más). La trampa del temario: `jlink` solo acepta módulos con
`module-info`, y la stdlib de Kotlin y casi todas las librerías son **módulos automáticos**. La salida de la lección
(`JlinkImage`, una tarea propia en `build-logic`) usa jlink solo para el runtime y deja la app en el classpath, con un
script que arranca `runtime/bin/java -cp app/*` (prueba `the jlink image brings its own runtime with only java base`).
`jpackage` toma esa imagen y arma un instalador por sistema operativo (ejercicio 21). → [jlink][jlink], [jdeps][jdeps],
[jpackage][jpackage]

[↑ Volver al índice](#índice)

### 5. GraalVM native image: el mundo cerrado

`native-image` compila la aplicación por adelantado (AOT) a un ejecutable: analiza desde `main` todo lo alcanzable y deja
afuera el resto. Arranca en milisegundos y usa poca memoria, pero:

- **Mundo cerrado:** lo que se carga por reflexión, recursos o `ServiceLoader` tiene que saberse al compilar
  (configuración `reflect-config.json`, `resource-config.json`, o el agente de trazado que la genera corriendo la app en
  la JVM). Los CSV de muestra de la CLI son recursos: sin `-H:IncludeResources=sample/.*`, el binario no los encuentra.
- **Kotlin y la reflexión:** `kotlin-reflect` y las librerías basadas en reflexión (Jackson) piden configuración;
  kotlinx-serialization no, porque el plugin del compilador genera el serializador (`Reconciliation.serializer()`).
- **Sin JIT:** un proceso largo puede rendir menos que en la JVM (salvo la optimización guiada por perfiles de Oracle
  GraalVM).
- **Por plataforma:** el binario es para el sistema y la arquitectura donde se compiló (aquí, Mach-O arm64).

→ [Native Image][native-image], [Metadata][metadata]

[↑ Volver al índice](#índice)

### 6. Lo que costó compilarlo (medido)

Dos fallas reales al armar la lección, ahora documentadas en `packaging/build.gradle.kts`:

1. **El repositorio de metadatos.** Native Build Tools 1.1.21 enciende por defecto el *GraalVM Reachability Metadata
   Repository* (configuración de reflexión para librerías conocidas), y su esquema es más nuevo que el que entiende
   GraalVM CE 21.0.2: `nativeCompile` falla pidiendo actualizar GraalVM. Esta app no lo necesita, así que se apaga
   (`metadataRepository { enabled.set(false) }`; ejercicio 36). → [Metadata repository][metadata-repo]
2. **`kotlin.DeprecationLevel`.** native-image lee al compilar las anotaciones de las clases que analiza; el valor por
   defecto de `@Deprecated` de Kotlin (`level = DeprecationLevel.WARNING`) es un enum, y leerlo lo **inicializa**.
   GraalVM 21 inicializa en tiempo de ejecución por defecto y corta con "Classes that should be initialized at run time
   got initialized during image building"; `--trace-class-initialization` mostró la cadena (`AnnotationParser` →
   `Enum.valueOf`). Se permite con `--initialize-at-build-time=kotlin.DeprecationLevel` (ejercicio 15). →
   [Class initialization][class-init]

El toolchain de GraalVM se pide por fabricante (`vendor.set(JvmVendorSpec.GRAAL_VM)`): Gradle encuentra el
`21.0.2-graalce` de SDKMAN sin cambiar el JDK por defecto, y solo lo resuelve si `nativeCompile` corre.

[↑ Volver al índice](#índice)

### 7. Probar los paquetes

`PackagingTest` corre los artefactos de verdad: `test` depende de `shadowJar`, `shadowJarWithoutMerge`, `installDist` y
`jlinkImage`, y recibe sus rutas como propiedades del sistema (`jvmArgumentProviders`, perezoso). El binario nativo
tarda medio minuto en compilarse, así que no está en `test` ni en `check`: `verifyNative` (`VerifyCli`) lo compila, lo
corre con `--json`, comprueba la salida y anota tamaño y tiempo. → [Native Build Tools][nbt]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 08-build :packaging:run --args="--json" --console=plain
./gradlew -p 08-build :packaging:shadowJar :packaging:installDist :packaging:jlinkImage
java -jar 08-build/packaging/build/libs/packaging-1.0-SNAPSHOT-all.jar
08-build/packaging/build/install/reconcile/bin/reconcile
08-build/packaging/build/jlink/reconcile/bin/reconcile
./gradlew -p 08-build :packaging:test                      # prueba de humo de tres paquetes
./gradlew -p 08-build :packaging:verifyNative              # el binario nativo (GraalVM 21 de SDKMAN; ~30 s)
08-build/packaging/build/native/nativeCompile/reconcile --json
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Reconciler.kt` y `Main.kt`: la CLI (emparejar extracto y ledger por monto y fecha) y sus recursos de muestra.
2. `packaging/build.gradle.kts`: las cuatro formas, una por bloque, con lo medido en comentarios.
3. `JlinkImage.kt` (en `build-logic`): una tarea propia con un toolchain, `ExecOperations` y entradas perezosas.
4. `PackagingTest.kt`: la lógica y la prueba de humo de cada paquete.
5. `./gradlew -p 08-build :packaging:verifyNative` y la salida de `native-image`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Reconciler.kt` | CSV con comillas, emparejar con tolerancia, el resultado serializable | `StatementLine`, `LedgerLine`, `Reconciliation`, `splitCsv`, `parseStatement`, `parseLedger`, `reconcile`, `report` | `PackagingTest` (`quoted csv fields keep their commas`, `lines match by amount within the date tolerance …`, `the bundled sample reconciles …`) |
| `Main.kt` | La CLI: archivos o recursos de muestra, texto o JSON | `main` | `PackagingTest` (las de cada paquete), `verifyNative` |
| `packaging/build.gradle.kts` | Shadow con y sin fusión de servicios, `application`, `jlinkImage`, `graalvmNative`, `verifyNative`, las rutas para las pruebas | `shadowJarWithoutMerge`, `jlinkImage` | `PackagingTest` (`the fat jar runs alone with java -jar`, `the fat jar merges META-INF services only when told to`, `the application distribution has …`, `the jlink image brings its own runtime …`, `sizes of each package`) |
| `JlinkImage.kt` (build-logic) | El runtime de jlink con la app en el classpath, y la verificación de un ejecutable | `JlinkImage`, `VerifyCli` | `PackagingTest` (`the jlink image …`), `verifyNative` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Shadow][shadow] y su página de [fusión de archivos][shadow-merging].
- El plugin [application][application] de Gradle.
- [jlink][jlink], [jdeps][jdeps] y [jpackage][jpackage] (JDK 21).
- [Native Image][native-image], [metadata de alcance][metadata], [inicialización de clases][class-init] y el
  [repositorio de metadatos con Gradle][metadata-repo] (GraalVM).
- [Native Build Tools: plugin de Gradle][nbt].
- [kotlinx.serialization][kx-serialization]: por qué no necesita reflexión.

**Lecturas**

- Ninguna verificada todavía: las que se encuentren se agregan después de revisar autor y fecha.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (con los artefactos reales), más `verifyNative` fuera de `check`; 40 ejercicios más el ⚡
  (6 🎤; B9, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[application]: https://docs.gradle.org/9.9.1/userguide/application_plugin.html
[shadow]: https://gradleup.com/shadow/
[shadow-merging]: https://gradleup.com/shadow/configuration/merging/
[jlink]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/jlink.html
[jdeps]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/jdeps.html
[jpackage]: https://docs.oracle.com/en/java/javase/21/docs/specs/man/jpackage.html
[native-image]: https://www.graalvm.org/latest/reference-manual/native-image/
[metadata]: https://www.graalvm.org/latest/reference-manual/native-image/metadata/
[class-init]: https://www.graalvm.org/latest/reference-manual/native-image/optimizations-and-performance/ClassInitialization/
[metadata-repo]: https://www.graalvm.org/latest/reference-manual/native-image/guides/use-reachability-metadata-repository-gradle/
[nbt]: https://graalvm.github.io/native-build-tools/latest/gradle-plugin.html
[kx-serialization]: https://github.com/Kotlin/kotlinx.serialization

[↑ Volver al índice](#índice)
