# Ejercicios: detekt, ktlint, Kover (quality)

<!-- toc -->
## Índice

- [Ejercicios: detekt, ktlint, Kover (quality)](#ejercicios-detekt-ktlint-kover-quality)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `quality` · **Dónde se resuelven:** el código Kotlin común en `quality/practice/ExNN<Nombre>.kt`
> (subproyecto `08-build/quality`) con su prueba en `quality/src/test/kotlin/.../quality/practice/ExNN<Nombre>Test.kt`;
> lo que configura las herramientas, en `build-logic` (el script `learning.quality.gradle.kts`, uno nuevo o
> `config/detekt/detekt.yml`) con su prueba de Gradle TestKit en `build-logic/src/test/kotlin/.../quality/practice/`,
> usando `TestBuild` como `QualityGatesTest` · **Correr:** `./gradlew -p 08-build :quality:test --tests '*.quality.practice.*'`
> y `./gradlew -p 08-build/build-logic test --tests '*.quality.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección: `parseDetekt`, `parseKover`, `byRule`, `meetsBound`, `Finding`, `Coverage`, el plugin
> `learning.quality` (detekt 1.23.8, ktlint 1.8.0 por el plugin 15.0.1, Kover 0.9.11), `.editorconfig` y
> `config/detekt/detekt.yml` de `08-build`. Si arreglas código de la sección para que pase una regla nueva, anótalo.
> "Explica en un comentario" va en la prueba, junto al caso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué mira detekt que no mire el compilador?** Cinco hallazgos.
- Firma: un archivo de TestKit que compila sin avisos y tiene cinco hallazgos de detekt de cinco reglas distintas
- Casos: `detekt` falla con las cinco reglas en el reporte (léelo con `parseDetekt`). Responde en un comentario:
  complejidad, estilo, malas prácticas de Kotlin (`!!`, excepciones genéricas, `lateinit` sin necesidad), olores de
  diseño; el compilador solo mira tipos y lo que el lenguaje prohíbe.

**02 🟢 Un hallazgo en el reporte.** Léelo con la lección.
- Firma: una prueba que corre `:quality:detekt` sobre una copia con un número mágico y lee `detekt.xml` con `parseDetekt`
- Casos: un `Finding("MagicNumber", …)` con la línea correcta.

**03 🟢 `@Suppress` con nombre.** Silenciar una sola cosa.
- Firma: el mismo archivo del 02 con `@Suppress("MagicNumber")` en la función
- Casos: `detekt` pasa; con `@Suppress("all")` también (explica por qué es mala idea).

**04 🟢 Formatear solo.** `ktlintFormat`.
- Firma: un archivo mal formateado en un build de TestKit, `ktlintFormat` y después `ktlintCheck`
- Casos: el segundo pasa; muestra el diff antes/después; un error que ktlint no corrige solo (línea demasiado larga) sigue
  fallando: cópialo.

**05 🟢 `.editorconfig` manda.** Cambiar una regla sin tocar el build.
- Firma: un `.editorconfig` con `max_line_length = 80` en un build de TestKit
- Casos: una línea de 100 caracteres falla en ktlint con el límite nuevo; detekt sigue usando su 120 (explica por qué no
  leen lo mismo y cómo alinearlos con `MaxLineLength` en `detekt.yml`).

**06 🟢 🎤 ¿Qué umbral de cobertura pondrías?** Una respuesta con números.
- Firma: corre `:quality:koverXmlReport` y `:packaging:koverXmlReport` y lee las coberturas con `parseKover`
- Casos: anota las de cada contador. Responde en un comentario por qué 80 % de líneas y no 100 %, qué contador mirarías
  (líneas, ramas, instrucciones) y por qué el umbral se sube con el tiempo y no se baja.

**07 🟢 Excluir código de la cobertura.** Lo que no cuenta.
- Firma: un filtro de Kover por anotación (`annotatedBy("…Generated")`) además del de clases de la lección
- Casos: una función anotada no cuenta en el porcentaje; quitar la anotación lo baja.

**08 🟢 El reporte HTML de Kover.** Dónde mirar.
- Firma: un comentario con lo que muestra `build/reports/kover/html/index.html` de `quality`
- Casos: la prueba comprueba que el archivo existe tras `koverHtmlReport` y nombra la clase con menos cobertura.

**09 🟢 `byRule` con empates.** El orden estable.
- Firma: amplía las pruebas de `byRule` con tres reglas empatadas
- Casos: a igual cantidad, orden alfabético; lista vacía → vacía.

**10 🟢 Un hallazgo por archivo.** Agrupar de otra forma.
- Firma: `fun byFile(findings: List<Finding>): Map<String, List<Int>>` (archivo → líneas ordenadas)
- Casos: el reporte de ejemplo de `QualityTest` da dos archivos; un archivo sin hallazgos no aparece.

**11 🟢 Severidades.** `warning` frente a `error`.
- Firma: extiende `Finding` con la severidad del reporte checkstyle y `fun failing(findings, minSeverity)`
- Casos: con `minSeverity = "error"`, solo las de error; la lección deja todas en `warning` (míralo en el XML).

**12 🟢 ktlint sobre scripts.** También los `.gradle.kts`.
- Firma: una prueba de TestKit con un `build.gradle.kts` en una sola línea (`plugins { id("a"); id("b") }`)
- Casos: `ktlintKotlinScriptCheck` falla (como le pasó a la lección con su propio `TestBuild`); el formato multilínea pasa.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué problema tiene una baseline?** Mostrarlo.
- Firma: un build de TestKit con una baseline generada (como `a baseline hides the old issue`) y un segundo hallazgo de
  la misma regla en la misma función
- Casos: el segundo hallazgo también pasa si detekt lo identifica igual (anota cómo arma la clave de la baseline: regla,
  archivo, función); un hallazgo en otra función falla. Responde en un comentario: la baseline congela la deuda y, si
  nadie la achica, esconde problemas para siempre.

**14 🟡 Una regla con configuración.** `LongParameterList`.
- Firma: en `config/detekt/detekt.yml`, `complexity.LongParameterList.functionThreshold: 5`
- Casos: una función de 6 parámetros falla; una de 5 pasa; un constructor de `data class` con 8 no (por
  `constructorThreshold`): explica por qué detekt los separa.

**15 🟡 Tipos para detekt.** `detekt` frente a `detektMain`.
- Firma: tres archivos con hallazgos de reglas que necesitan resolución de tipos (`UnsafeCallOnNullableType`,
  `UnnecessaryNotNullOperator`, `RedundantSuspendModifier`)
- Casos: `detekt` no ve ninguno; `detektMain` los tres (como la prueba `the double bang is caught only by detekt with
  type resolution`). Explica qué cuesta (`detektMain` compila el módulo).

**16 🟡 Kover con varias reglas.** Ramas además de líneas.
- Firma: agrega a `learning.quality` una regla de ramas (`bound { coverageUnits = BRANCH; minValue = 70 }`)
- Casos: una función con un `if` sin probar la rama `else` pasa la de líneas y falla la de ramas.

**17 🟡 Cobertura agregada.** Toda la sección en un reporte.
- Firma: Kover en la raíz de `08-build` con una dependencia `kover(project(":…"))` por cada uno de los cuatro subproyectos
- Casos: `koverXmlReport` de la raíz suma los cuatro; su porcentaje queda entre el menor y el mayor.

**18 🟡 Una prueba sin aserciones.** La cobertura engaña.
- Firma: una función de `quality` con una prueba que la llama pero no comprueba nada
- Casos: Kover la marca cubierta al 100 %; cambiar la función para que devuelva algo mal no rompe esa prueba. Explica qué
  medirías además (mutación: el 39).

**19 🟡 🎤 detekt y la versión de Kotlin.** El compilador embebido.
- Firma: un build de TestKit que agrega `detekt(platform("org.jetbrains.kotlin:kotlin-bom:2.4.21"))` y quita (en una copia
  de la convención) el bloque `resolutionStrategy` de `learning.quality`
- Casos: copia el error con que detekt no arranca; con el bloque, vuelve a pasar. Responde en un comentario por qué detekt
  1.23 trae su propio Kotlin (2.0.21) y qué cambia con detekt 2.

**20 🟡 Una regla propia.** `NoDoubleForMoney`.
- Firma: un módulo `detekt-rules` (en un build de TestKit) con un `RuleSetProvider` y una regla que marca propiedades
  `Double` cuyo nombre contiene `amount`, `price` o `balance`
- Casos: `val balance: Double` da un hallazgo; `val balance: BigDecimal` no. Lo verás de nuevo, como plugin del
  compilador, en `06 · compilerplugins`.

**21 🟡 ktlint con reglas desactivadas.** Por archivo y por regla.
- Firma: en `.editorconfig`, `ktlint_standard_function-naming = disabled` solo para `**/test/**`
- Casos: una función de prueba con nombre raro pasa; la misma en `main` falla.

**22 🟡 El formato del IDE y el de ktlint.** Que no se peleen.
- Firma: un comentario con los pasos para que IntelliJ use `.editorconfig` (y `ktlint_code_style = intellij_idea`)
- Casos: un archivo formateado con "Reformat Code" del IDE pasa `ktlintCheck` (pruébalo copiando un archivo así).

**23 🟡 Reportes SARIF.** Para el revisor de código.
- Firma: activa `reports { sarif.required.set(true) }` en detekt y lee el SARIF (JSON) con una función propia
- Casos: el SARIF tiene los mismos hallazgos que el XML.

**24 🟡 Calidad en un hook de git.** Antes de commitear.
- Firma: un script `pre-commit` (en `src/test/resources`) que corre `ktlintCheck` y `detekt` solo sobre lo cambiado
- Casos: la prueba lo ejecuta sobre un repo temporal con un archivo mal formateado y comprueba que termina con error.

**25 🟡 Lo que no hace Kover.** Funciones `inline`.
- Firma: una función `inline` usada desde una prueba y su versión no `inline`
- Casos: anota la cobertura que da Kover a cada una; explica en un comentario qué hace Kover con el código copiado en el
  llamador (y por qué JaCoCo solo se confundía).

**26 🟡 Un resumen en la consola.** `Main` mejorado.
- Firma: `fun summary(findings: List<Finding>, coverage: List<Coverage>, minPercent: Int): String`
- Casos: "OK" si no hay hallazgos y la cobertura alcanza; la lista de las tres reglas más repetidas si no.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Calidad de un repo existente.** Introducirla sin parar al equipo.
- Firma: aplica `learning.quality` a una copia de `04-data` (con TestKit o a mano en un directorio temporal) con baseline
- Casos: `check` pasa con la baseline; cuenta los hallazgos congelados por regla. Responde en un comentario cómo
  reducirías esa deuda (por regla, por archivo tocado, umbral que sube) y qué no meterías en la baseline.

**28 🟠 Un reporte de tendencias.** La deuda que baja.
- Firma: `fun trend(before: List<Finding>, after: List<Finding>): Map<String, Int>` (regla → diferencia)
- Casos: dos reportes de detekt de ejemplo dan las diferencias; una regla nueva aparece con su número positivo.

**29 🟠 Una regla de complejidad sobre el ledger.** `CognitiveComplexMethod`.
- Firma: activa la regla en `detekt.yml` y escribe una función de conciliación con anidamiento que la dispara
- Casos: la refactorizas (funciones chicas, `when`) hasta que pasa, con las mismas pruebas en verde.

**30 🟠 ktlint como regla propia.** Una regla de estilo.
- Firma: un `RuleSetProviderV3` de ktlint (en un build de TestKit) que prohíbe `println` fuera de `Main.kt`
- Casos: `println` en `Fees.kt` falla; en `Main.kt` no.

**31 🟠 Cobertura de las pruebas con Docker.** Excluir o separar.
- Firma: un módulo de TestKit con dos suites (`test` y `integrationTest`) y Kover configurado para medir las dos o solo una
- Casos: el porcentaje cambia según la variante; explica qué conviene para el umbral del build.

**32 🟠 Calidad en la configuration cache.** Que no la rompa.
- Firma: corre `./gradlew -p 08-build check --configuration-cache` dos veces y analiza el reporte de problemas
- Casos: la segunda reusa la caché; si un plugin de calidad la rompe, identifícalo y explica la alternativa.

**33 🟠 🎤 Las tres puertas en CI.** El orden y el costo.
- Firma: un archivo de workflow de GitHub Actions (en `src/test/resources`) que corre ktlint, detekt, pruebas y Kover, y
  publica los reportes como artefactos
- Casos: la prueba lee el YAML como texto y comprueba que los cuatro pasos están y en ese orden.
  Responde en un comentario por qué ktlint va primero (barato) y la cobertura al final.

**34 🟠 detekt contra la versión 2.** Lo que cambia.
- Firma: un build de TestKit con detekt 2.0.0-alpha (pide la versión antes: no está fijada) sobre el mismo código
- Casos: anota las reglas nuevas o renombradas y si analiza sintaxis de Kotlin 2.2+ (guardas en `when`, parámetros de
  contexto) mejor que 1.23.8 (que las analiza sin romperse, medido en la lección).

**35 🟠 Kover y el `koverVerify` por paquete.** Reglas por grupo.
- Firma: una regla de Kover con `groupBy = PACKAGE` y mínimo 60 %
- Casos: un paquete sin pruebas falla aunque el total pase.

**36 🟠 Supresiones auditadas.** Que no se escondan.
- Firma: `fun suppressions(sources: List<File>): Map<String, Int>` que cuenta `@Suppress("…")` por regla en el código
- Casos: sobre `08-build`, el número por regla; una prueba que falla si aparece `@Suppress("all")`.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un plugin de calidad configurable.** Extensión propia.
- Firma: `learning.quality` con una extensión `quality { minCoverage.set(80); typeResolution.set(true); baseline.set(…) }`
- Casos: TestKit: cada opción cambia el comportamiento (umbral, `detektMain` en `check` o no, baseline); los valores por
  defecto son los de la lección.

**38 🔴 Análisis estático propio con PSI.** Sin detekt.
- Firma: una función que usa `kotlin-compiler-embeddable` (2.4.21) para parsear un archivo y contar `!!` y funciones de
  más de 30 líneas
- Casos: mismos números que detekt para esas dos cosas en tres archivos de ejemplo.

**39 🔴 Pruebas de mutación.** ¿Las pruebas detectan errores?
- Firma: un mutador mínimo que cambia `>` por `>=` (y `+` por `-`) en una copia de `Reports.kt`, corre las pruebas y
  cuenta mutantes vivos
- Casos: con las pruebas de la lección, anota los vivos; agrega pruebas hasta matarlos (compara con PIT, que no es para
  Kotlin de forma nativa).

**40 🔴 Un tablero de calidad.** Las cuatro lecciones.
- Firma: una tarea en la raíz de `08-build` que junta detekt y Kover de los cuatro subproyectos en un HTML con
  `parseDetekt`/`parseKover`
- Casos: el HTML lista cada subproyecto con hallazgos y cobertura; la tarea es compatible con la configuration cache.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Calidad del repo en el build.** detekt, ktlint y Kover configurados con un plugin de convención y aplicados a
las secciones.
- Firma: un plugin de convención (en un build incluido compartido o copiado en cada sección: decide y justifica contra la
  decisión 22) que aplica las tres herramientas a `01-language` … `13-spring-api`, con las reglas ajustadas a lo que
  cada lección muestra a propósito (las trampas que se demuestran no son errores: suprímelas con nombre y comentario)
- **Se verifica con:** `./gradlew check` en verde con la baseline vacía, y tres errores sembrados (un `!!`, un archivo
  mal formateado y una función sin pruebas) que hacen fallar `check` cada uno con su mensaje.

[↑ Volver al índice](#índice)
