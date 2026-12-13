# 02 · `quality` — detekt, ktlint, Kover

<!-- toc -->
## Índice

- [02 · `quality` — detekt, ktlint, Kover](#02--quality--detekt-ktlint-kover)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Las tres puertas, comparadas con Java](#1-las-tres-puertas-comparadas-con-java)
    - [2. detekt: reglas, configuración y resolución de tipos](#2-detekt-reglas-configuración-y-resolución-de-tipos)
    - [3. detekt y la versión de Kotlin](#3-detekt-y-la-versión-de-kotlin)
    - [4. La baseline](#4-la-baseline)
    - [5. ktlint y `.editorconfig`](#5-ktlint-y-editorconfig)
    - [6. Kover: cobertura que entiende Kotlin](#6-kover-cobertura-que-entiende-kotlin)
    - [7. Lo que la cobertura no dice](#7-lo-que-la-cobertura-no-dice)
    - [8. Calidad en el build, no en la revisión](#8-calidad-en-el-build-no-en-la-revisión)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-build` · **Paquete:** `dev.raul.oskar.learning.kotlin.quality` · **Caso:** — (el código de la propia sección)
**Enlaces:** [temario](../../Temario.md#08--quality--detekt-ktlint-kover) · [ejercicios](../../../08-build/quality/src/main/kotlin/dev/raul/oskar/learning/kotlin/quality/Exercises.md) · [código](../../../08-build/quality/src/main/kotlin/dev/raul/oskar/learning/kotlin/quality/) · [convención](../../../08-build/build-logic/src/main/kotlin/learning.quality.gradle.kts) · [pruebas](../../../08-build/build-logic/src/test/kotlin/dev/raul/oskar/learning/kotlin/quality/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. Medido con detekt 1.23.8, ktlint
> 1.8.0 (plugin `org.jlleitschuh.gradle.ktlint` 15.0.1), Kover 0.9.11 y Kotlin 2.4.21.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A automatizar el análisis estático (detekt), el formato (ktlint) y la cobertura (Kover) de un proyecto Kotlin, y a
hacer que fallen el build y no la revisión de código. Las tres herramientas están en un plugin de convención,
`learning.quality`, que aplican los cuatro subproyectos de `08-build`; aplicarlo al resto del repo es el ⚡.

[↑ Volver al índice](#índice)

## Teoría

### 1. Las tres puertas, comparadas con Java

| Java | Kotlin | Qué mira |
|---|---|---|
| Checkstyle, PMD, SpotBugs | detekt | Complejidad, olores, malas prácticas propias de Kotlin (`!!`, excepciones genéricas) |
| google-java-format, Spotless | ktlint | Formato, según `.editorconfig` |
| JaCoCo | Kover | Cobertura de líneas, instrucciones y ramas, con reglas que fallan `check` |

Las tres se enganchan a `check`, así que `./gradlew -p 08-build check` las corre junto con las pruebas. Sus fallas se
prueban en builds reales con TestKit (`QualityGatesTest`): un error sembrado por puerta, cada uno con su mensaje.
→ [detekt][detekt], [ktlint][ktlint], [Kover][kover]

[↑ Volver al índice](#índice)

### 2. detekt: reglas, configuración y resolución de tipos

detekt agrupa sus reglas en conjuntos (`complexity`, `style`, `potential-bugs`, `exceptions`…). `learning.quality`
parte de las reglas por defecto (`buildUponDefaultConfig`) y aplica `config/detekt/detekt.yml` de `08-build`, que solo
saca `MagicNumber` de las demos y los ejemplos (ahí un número literal es el punto). Hay dos formas de correrlo:

- `detekt`: analiza el texto (PSI) sin compilar; rápido.
- `detektMain` / `detektTest`: con **resolución de tipos** (compila el módulo). Algunas reglas solo existen así: la del
  `!!` (`UnsafeCallOnNullableType`) no ve nada con `detekt` y falla con `detektMain` (prueba `the double bang is caught
  only by detekt with type resolution`). Por eso la convención agrega las dos a `check`.

`@Suppress("NombreDeRegla")` silencia una regla en un lugar, con nombre (nunca `"all"`). → [Configuración][detekt-config],
[Gradle][detekt-gradle]

[↑ Volver al índice](#índice)

### 3. detekt y la versión de Kotlin

detekt 1.23 trae su propio compilador de Kotlin (2.0.21) para analizar. Medido con este proyecto en 2.4.21:

- Su configuración resuelve `kotlin-compiler-embeddable` 2.0.21 aunque el proyecto use 2.4.21: no hay conflicto. El
  problema aparece si algo sube esas versiones (un BOM de Kotlin, el manejo de dependencias de Spring): detekt no arranca
  ("compiled with Kotlin 2.0.21 but is currently running with …"). `learning.quality` fija lo que detekt espera con
  `resolutionStrategy` (`getSupportedKotlinVersion()`), como recomienda su documentación (ejercicio 19).
- Analiza sin romperse sintaxis de Kotlin 2.2+ (guardas en `when`, parámetros de contexto): `detekt` y `detektMain`
  terminaron y reportaron lo esperado sobre un archivo de prueba.
- El plugin usa APIs que Gradle 10 quita (avisos de deprecación de `ReportingExtension.file` y
  `Configuration.setVisible` con `--warning-mode all`). detekt 2.0 (en alpha) cambia de coordenadas (`dev.detekt`).

[↑ Volver al índice](#índice)

### 4. La baseline

Una baseline (`detekt-baseline.xml`, generada con `detektBaseline`) congela los hallazgos que ya existen: detekt los
ignora y solo falla por lo nuevo (prueba `a baseline hides the old issue`). Sirve para introducir el análisis en un
código viejo sin parar al equipo. El problema: generada una vez y olvidada, **esconde la deuda para siempre**, y como
identifica hallazgos por regla, archivo y firma, un problema nuevo parecido a uno viejo también pasa (ejercicio 13). La
convención usa `detekt-baseline.xml` del módulo si existe; en `08-build` no hay ninguna. → [Baseline][baseline]

[↑ Volver al índice](#índice)

### 5. ktlint y `.editorconfig`

ktlint formatea y revisa según las reglas de estilo de Kotlin, configuradas por `.editorconfig` (que IntelliJ también
lee: si no comparten archivo, el formateo de uno deshace el del otro, y aparecen commits que solo cambian espacios).
`08-build/.editorconfig` fija `max_line_length = 120` y `ktlint_code_style = intellij_idea`. Medido al escribir la
lección:

- Revisa también los scripts **`.gradle.kts`** (`ktlintKotlinScriptCheck`): un `plugins { id("a"); id("b") }` en una línea
  falla, y la lección tuvo que reescribir los `settings.gradle.kts` que genera `TestBuild`.
- No acepta comentarios alineados con varios espacios (`no-multi-spaces`), una costumbre del resto del repo.
- `ktlintFormat` arregla casi todo; una línea larga no se corrige sola.

El código generado (`BuildInfo.kt`) se excluye con `filter { exclude { … "/build/" … } }`. → [ktlint][ktlint],
[ktlint-gradle][ktlint-gradle], [EditorConfig][editorconfig]

[↑ Volver al índice](#índice)

### 6. Kover: cobertura que entiende Kotlin

Kover instrumenta el bytecode al correr las pruebas y entiende lo que Kotlin genera (funciones `inline`, `data class`,
corrutinas, `$default`), donde JaCoCo marcaba como no cubierto código que el programador nunca escribió. Produce
reportes (`koverHtmlReport`, `koverXmlReport` en el formato de JaCoCo) y **reglas**: `learning.quality` exige 80 % de
líneas (`verify { rule { minBound(80) } }`) y `koverVerify` falla `check` con "Rule violated" si baja (prueba `a
function without tests fails the coverage rule`). Las demos (`*.MainKt`) y lo generado (`*.BuildInfo`) no cuentan.
`parseKover` lee los totales del XML, y `meetsBound` repite la regla. → [Kover][kover], [Kover Gradle plugin][kover-gradle]

[↑ Volver al índice](#índice)

### 7. Lo que la cobertura no dice

Una prueba sin aserciones cubre igual: el 100 % de líneas dice que el código corrió, no que se comprobó algo (ejercicio
18). Por eso el umbral se pone como piso que solo sube, se mira junto con la revisión de las pruebas, y para saber si las
pruebas detectan errores existen las pruebas de mutación (ejercicio 39). 80 % de líneas es una convención razonable para
lógica de negocio; las demos y lo generado se excluyen en vez de bajar el umbral.

[↑ Volver al índice](#índice)

### 8. Calidad en el build, no en la revisión

Lo que un revisor señala a mano (formato, `!!`, funciones larguísimas) se automatiza para que la revisión hable de
diseño. El orden importa en CI: ktlint primero (barato, falla rápido), luego detekt, las pruebas y la cobertura al
final. La regla se aplica a todo el código del módulo, también a las pruebas (`detektTest`, `ktlintTestSourceSetCheck`).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 08-build :quality:check                       # detekt, detektMain, ktlint, pruebas y Kover
./gradlew -p 08-build :quality:koverHtmlReport             # quality/build/reports/kover/html/index.html
./gradlew -p 08-build :quality:check :quality:koverXmlReport :quality:run --console=plain   # resumen de los reportes
./gradlew -p 08-build :quality:ktlintFormat                # formatear
./gradlew -p 08-build/build-logic test --tests '*QualityGatesTest*'   # cada puerta fallando a propósito
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `learning.quality.gradle.kts`: las tres herramientas, la baseline, la versión de Kotlin de detekt y `check`.
2. `08-build/.editorconfig` y `08-build/config/detekt/detekt.yml`: lo que se ajusta, y por qué tan poco.
3. `QualityGatesTest.kt`: cada puerta con su error sembrado.
4. `Reports.kt` y `QualityTest.kt`: leer los reportes que dejan las herramientas.
5. `Main.kt`: el resumen.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `learning.quality.gradle.kts` | detekt con y sin tipos, ktlint con su versión y filtro, Kover con regla de 80 % | — | `QualityGatesTest` (`clean and tested code passes check`, `the double bang is caught only by detekt with type resolution`, `a badly formatted file fails ktlint`, `a function without tests fails the coverage rule`, `a baseline hides the old issue`) |
| `.editorconfig`, `config/detekt/detekt.yml` | La configuración compartida con el IDE y el ajuste de detekt | — | `check` de los cuatro subproyectos |
| `Reports.kt` | Leer el reporte checkstyle de detekt y el XML de Kover | `parseDetekt`, `parseKover`, `byRule`, `meetsBound`, `Finding`, `Coverage` | `QualityTest` (`detekt findings come from the checkstyle report`, `rules are ranked by how often they appear`, `only the report totals count …`, `the bound is inclusive like Kover minBound`) |
| `Main.kt` | El resumen de los reportes | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [detekt][detekt]: [con Gradle][detekt-gradle], [configuración][detekt-config] y [baseline][baseline].
- [ktlint][ktlint] (repositorio y documentación) y el plugin [ktlint-gradle][ktlint-gradle].
- [Kover][kover] y su [plugin de Gradle][kover-gradle].
- [EditorConfig][editorconfig] y las [convenciones de código de Kotlin][conventions].

**Lecturas**

- Ninguna verificada todavía: las que se encuentren se agregan después de revisar autor y fecha.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 9 pruebas (4 del subproyecto `quality` y 5 de TestKit en `build-logic`); 40 ejercicios más el ⚡
  (6 🎤; B9, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[detekt]: https://detekt.dev/
[detekt-gradle]: https://detekt.dev/docs/gettingstarted/gradle/
[detekt-config]: https://detekt.dev/docs/introduction/configurations/
[baseline]: https://detekt.dev/docs/introduction/baseline/
[ktlint]: https://github.com/pinterest/ktlint
[ktlint-gradle]: https://github.com/JLLeitschuh/ktlint-gradle
[kover]: https://github.com/Kotlin/kotlinx-kover
[kover-gradle]: https://kotlin.github.io/kotlinx-kover/gradle-plugin/
[editorconfig]: https://editorconfig.org/
[conventions]: https://kotlinlang.org/docs/coding-conventions.html

[↑ Volver al índice](#índice)
