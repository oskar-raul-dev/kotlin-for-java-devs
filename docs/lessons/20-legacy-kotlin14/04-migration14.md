# 04 · `migration14` — De 1.4 a 1.6

<!-- toc -->
## Índice

- [04 · `migration14` — De 1.4 a 1.6](#04--migration14--de-14-a-16)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Saltos chicos, medidos](#1-saltos-chicos-medidos)
    - [2. El catálogo: `BREAKAGES`](#2-el-catálogo-breakages)
    - [3. Lo que el compilador no avisa](#3-lo-que-el-compilador-no-avisa)
    - [4. El subconjunto portable](#4-el-subconjunto-portable)
    - [5. Compilador, librerías y Gradle se mueven juntos](#5-compilador-librerías-y-gradle-se-mueven-juntos)
    - [6. Deprecación en tres tiempos](#6-deprecación-en-tres-tiempos)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `20-legacy-kotlin14` (Kotlin 1.4.32) · **Paquete:** `dev.raul.oskar.learning.kotlin.migration14` · **Caso:** Mercado (la mini app de `language14`)
**Enlaces:** [temario](../../Temario.md#20--migration14--de-14-a-16) · [ejercicios](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration14/Exercises.md) · [código](../../../20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration14/) · [pruebas](../../../20-legacy-kotlin14/src/test/kotlin/dev/raul/oskar/learning/kotlin/migration14/Migration14Test.kt) · [script](../../../scripts/migration-hops.sh)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A subir un proyecto de Kotlin 1.4 a 1.6 (y de ahí a 2.x) por saltos chicos, sabiendo qué rompe cada salto **porque se
midió**: `scripts/migration-hops.sh` compila los archivos con cada `kotlinc` de SDKMAN y cuenta errores y avisos, y
`Hops.kt` guarda lo medido como catálogo.

[↑ Volver al índice](#índice)

## Teoría

### 1. Saltos chicos, medidos

Saltar de 1.4 a 2.4 de una vez mezcla los cambios de siete versiones: un error ya no dice de qué salto viene ni qué
aviso lo anunciaba. La migración por saltos recorre `HOP_PATH` (1.4 → 1.5 → 1.6 → 1.7 → 1.9 → 2.0 → 2.1 → 2.4): en
cada salto se compila, se corren las pruebas, se limpian los avisos y recién entonces se sigue. La salida medida del
script sobre `language14` muestra el patrón (con `VERBOSE=1`, cada mensaje):

| `kotlinc` | Errores | Avisos | Qué aparece |
|---|---|---|---|
| 1.4.31 | 0 | 1 | `@OptIn` pide `-Xopt-in=kotlin.RequiresOptIn` (el build del track lo agrega) |
| 1.5.31 – 1.6.21 | 0 | 7 | `inline` → `value`, `toUpperCase`, `toLowerCase`, `capitalize`, `sumBy`, `Char.toInt()` |
| 1.7.21 | 0 | 8 | Lo anterior y el `addLast`/`removeFirst` de `ArrayDeque` (`kotlinc` corrió sobre JDK 21) |
| 1.9.22 – 2.0.21 | 0 | 6 | Los seis de la stdlib |
| 2.1.21 – 2.4.21 | 2 | 0 | `toUpperCase()` y `toLowerCase()` son error; los avisos no se ven porque los errores cortan el análisis |

El dato que importa: **los dos errores de 2.1 llevaban seis versiones avisando**. Quien limpió los avisos en 1.5 no
encuentra nada en 2.1. → [Compatibility guide for Kotlin 1.5][compat15]

[↑ Volver al índice](#índice)

### 2. El catálogo: `BREAKAGES`

`Hops.kt` guarda cada cambio con la versión donde aparece, su severidad (`WARNING`, `ERROR`, `BEHAVIOUR`, `BUILD`), el
arreglo y, si lo hay, el nombre de la prueba en `scripts/version-probes.sh` que lo mide. `breakagesBetween("1.4",
"1.6")` da lo que hay que mirar en ese salto, y `errorsAt("2.4")` lo que impide compilar en 2.4 (prueba `two measured
errors must be fixed before compiling in 2_4`). Las comparaciones de versión son por número (`compareVersions`):
como texto, "1.10" queda antes que "1.9". El `Main` imprime el plan completo.

[↑ Volver al índice](#índice)

### 3. Lo que el compilador no avisa

Las entradas `BEHAVIOUR` son las peligrosas, porque no las marca el compilador:

- **Backend IR por defecto en 1.5**: otros nombres de clases sintéticas y otros `$lambda`. Rompe *stack traces*
  guardados, reglas de ofuscación y agentes que buscan clases por nombre.
- **`jvmTarget` 1.8 por defecto en 1.5** (era 1.6, lección `language14`).
- **`max()`/`min()` en 1.7** vuelven no nulos: el código que hacía `max() ?: 0` cambia de tipo, y con una lista vacía
  pasa a lanzar.
- **Lambdas `invokedynamic` en 2.0**: el `toString()` de una lambda deja de ser `Function1<…>`.

La defensa son las pruebas de caracterización: fijan lo que el código hace hoy, sea o no lo correcto, antes de tocar
nada. → [Kotlin evolution principles][evolution]

[↑ Volver al índice](#índice)

### 4. El subconjunto portable

Antes de subir, se limpia en la versión vieja lo que la nueva va a rechazar. `PortableQuotes.kt` es la mini app
escrita para compilar **sin avisos con cada `kotlinc` de 1.4.31 a 2.4.21** (medido: todas las filas en 0 y 0). No
siempre es gratis: `upper` usa `Character.toUpperCase` carácter por carácter, y "ß" queda "ß" donde
`String.toUpperCase` daba "SS" (prueba `per-character upper case differs on a sharp s`). Para tickers ASCII da lo
mismo, pero el cambio de comportamiento existe y una prueba lo dice. `Migration14Test` compara cada función portable
con su original de `language14`.

[↑ Volver al índice](#índice)

### 5. Compilador, librerías y Gradle se mueven juntos

Subir Kotlin sin subir las librerías falla con errores de metadata: un compilador lee la metadata de su versión y de
una más nueva, no de dos (lección `compat` del track 19). Y cada plugin de Kotlin pide un rango de Gradle: el 1.4.32
corre en el Gradle 6.8.3 del track, pero un plugin moderno no, y Gradle moderno no corre en JDK 11. Por eso cada salto
puede arrastrar el build: Kotlin, kotlinx-coroutines (1.4.3 es la última para 1.4), Gradle y JDK. → [Configure a
Gradle project][gradle], [Compatibility modes][compat-modes]

[↑ Volver al índice](#índice)

### 6. Deprecación en tres tiempos

La stdlib depreca en tres pasos: aviso, error, oculto (`DeprecationLevel.WARNING`, `ERROR`, `HIDDEN`), con
`ReplaceWith` para que el IDE haga el cambio. No todas avanzan igual: `toLowerCase()` avisó de 1.5 a 2.0 y es error
desde 2.1; `capitalize()`, deprecado en el mismo salto, sigue avisando en 2.4 (medido con `scripts/version-probes.sh
capitalize`). Una migración que solo arregla errores llega tarde; una que arregla avisos llega antes de que sean
errores. → [Compatibility guide for Kotlin 1.6][compat16], [1.7][compat17]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./scripts/legacy.sh 14 run -Plesson=migration14 --console=plain       # el plan de saltos del catálogo
./scripts/legacy.sh 14 test --tests '*.migration14.*'
VERBOSE=1 scripts/migration-hops.sh 20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/language14/Quotes.kt
scripts/migration-hops.sh 20-legacy-kotlin14/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration14/PortableQuotes.kt
scripts/version-probes.sh to-lower-case capitalize inline-class sealed-when-statement min-non-null
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `scripts/migration-hops.sh` sobre `language14/Quotes.kt`, con `VERBOSE=1`: la tabla de la sección 1.
2. `Hops.kt`: el catálogo y sus consultas; `Main.kt` imprime el plan.
3. `PortableQuotes.kt` y el mismo script sobre él (todo en 0).
4. `Migration14Test.kt`: la red de seguridad, incluida la diferencia de la "ß".

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Hops.kt` | El catálogo medido de lo que rompe cada salto | `Severity`, `Breakage`, `BREAKAGES`, `HOP_PATH`, `breakagesBetween`, `errorsAt`, `compareVersions` | `Migration14Test` (`versions compare by number …`, `the jump from 1_4 to 1_6 …`, `two measured errors must be fixed …`) |
| `PortableQuotes.kt` | La mini app en el subconjunto que compila sin avisos de 1.4.31 a 2.4.21 | `PortableCents`, `upper`, `lower`, `portableNormalizeTicker`, `portableDisplayName`, `portableChecksum`, `portableBest`, `portableQuoteLines` | `Migration14Test` (`portable string functions match …`, `per-character upper case differs …`, `portable checksum matches …`, `portable best and table match …`) |
| `../../../../scripts/migration-hops.sh` | Errores y avisos por versión de `kotlinc` | — | — (se corre a mano) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- Guías de compatibilidad: [1.5][compat15], [1.6][compat16] y [1.7][compat17]. Cada cambio dice su versión y su ciclo
  de deprecación.
- [What's new in Kotlin 1.7][whatsnew17]: `min()`/`max()` de vuelta, opt-in estable, `when` exhaustivo como error.
- [Compatibility modes][compat-modes] (`-language-version`, `-api-version`) y [Configure a Gradle project][gradle]
  (qué Gradle pide cada plugin).
- [Kotlin evolution principles][evolution]: cómo y en cuánto tiempo se depreca.

**Lecturas**

- [Kotlin 1.5.0 Released][blog15] (blog de JetBrains, mayo de 2021): el backend IR estable y por defecto, `value class`
  y la stdlib nueva de `String` y `Char`.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 2); `scripts/migration-hops.sh`; 0
  resueltos en `practice/`.
- **Falta:** nada de B5.

[compat15]: https://kotlinlang.org/docs/compatibility-guide-15.html
[compat16]: https://kotlinlang.org/docs/compatibility-guide-16.html
[compat17]: https://kotlinlang.org/docs/compatibility-guide-17.html
[whatsnew17]: https://kotlinlang.org/docs/whatsnew17.html
[compat-modes]: https://kotlinlang.org/docs/compatibility-modes.html
[gradle]: https://kotlinlang.org/docs/gradle-configure-project.html
[evolution]: https://kotlinlang.org/docs/kotlin-evolution-principles.html
[blog15]: https://blog.jetbrains.com/kotlin/2021/05/kotlin-1-5-0-released/

[↑ Volver al índice](#índice)
