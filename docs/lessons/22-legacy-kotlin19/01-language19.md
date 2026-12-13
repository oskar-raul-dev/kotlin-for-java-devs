# 01 · `language19` — Kotlin 1.9 frente a 2.4

<!-- toc -->
## Índice

- [01 · `language19` — Kotlin 1.9 frente a 2.4](#01--language19--kotlin-19-frente-a-24)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. 1.9: el cierre de la línea 1.x](#1-19-el-cierre-de-la-línea-1x)
    - [2. Lo que es de K2 (2.0)](#2-lo-que-es-de-k2-20)
    - [3. Lo que es de 2.1 a 2.4](#3-lo-que-es-de-21-a-24)
    - [4. Experimentales en 1.9](#4-experimentales-en-19)
    - [5. Por qué un track con el compilador real](#5-por-qué-un-track-con-el-compilador-real)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `22-legacy-kotlin19` (Kotlin 1.9.22, el último K1; Gradle 9.2.1, JDK 21) · **Paquete:** `dev.raul.oskar.learning.kotlin.language19` · **Caso:** Mercado
**Enlaces:** [temario](../../Temario.md#22--language19--kotlin-19-frente-a-24) · [ejercicios](../../../22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/language19/Exercises.md) · [código](../../../22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/language19/) · [pruebas](../../../22-legacy-kotlin19/src/test/kotlin/dev/raul/oskar/learning/kotlin/language19/Language19Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A trabajar en código Kotlin 1.9, el último K1: qué trae ya de lo moderno (casi todo lo de uso diario) y qué cambia al
pasar a K2. Es el track más cercano a la base, y por eso el más útil para ver qué es "de K2" y qué es "de 2.x".

[↑ Volver al índice](#índice)

## Teoría

### 1. 1.9: el cierre de la línea 1.x

1.9 estabilizó lo que venía de 1.7 y 1.8: `data object`, `entries` y `..<` `[1.9]`; `min()` no nulo, `T & Any` y el
guion bajo en argumentos de tipo `[1.7]`; `value class` genérica `[1.8]` (medidos con `scripts/version-probes.sh`).
`Market19.kt` los usa sobre el Mercado (`Ticker.parse` con `entries`, `MarketEvent.Halt` como `data object`,
`lowestOfFirst` con `..<` y `min()`, `firstPresent` con `T & Any`, `Id<T>`). Quien viene de 1.6 encuentra aquí el
Kotlin que se escribe hoy, con el compilador viejo. → [What's new in Kotlin 1.9.0][whatsnew19]

[↑ Volver al índice](#índice)

### 2. Lo que es de K2 (2.0)

K2 es otro *frontend* (FIR), y su análisis de flujo infiere más. En 1.9 hay que escribir la forma larga:

- **`||` hacia el supertipo común**: K1 da "unresolved reference" (`tickerOf`, una rama por tipo).
- **Smart cast desde un `val` booleano**: cast explícito (`tradeValue`).
- **Lambdas**: en K1, una clase por lambda (`Function1<…>`, `Legacy19SmokeTest`); en 2.0, `invokedynamic`.

Las cuatro formas K2 están en `01-language/kotlin2` con su prueba en `version-probes.sh` (`smartcast-or`,
`smartcast-bool-val`, `smartcast-fun-property`, `smartcast-inline-lambda`: `no` en 1.9.22, `ok` en 2.0.21). → [K2
compiler migration guide][k2-guide]

[↑ Volver al índice](#índice)

### 3. Lo que es de 2.1 a 2.4

Otras cosas no son "de K2", sino de versiones posteriores, y tampoco están en 1.9:

- **Guardas en `when`** `[2.2]`: la condición va dentro de la rama (`describe`).
- **`$$"…"`** `[2.2]`: el dólar se escribe `${'$'}` (`priceLabel`).
- **`break`/`continue` en lambdas `inline`**, **`Uuid`** `[2.4]`, **`kotlin.time.Instant`** `[2.3]`.
- **Context parameters** `[2.4]`: en 1.9 hay *context receivers* experimentales (`-Xcontext-receivers`), que 2.4
  retiró `[rm 2.4]`.

La distinción importa al migrar: pasar a 2.0 trae K2, pero no las guardas; esas piden 2.2.

[↑ Volver al índice](#índice)

### 4. Experimentales en 1.9

Varias APIs de la stdlib existen en 1.9 detrás de un opt-in: `enumEntries<E>()`, `Base64`, `HexFormat`,
`kotlin.io.path.walk` (medidos: `exp` en 1.9.22). Código de 1.9 con esos `@OptIn` compila igual en 2.x, donde algunos
sobran: un aviso de opt-in innecesario después de migrar es buena señal.

[↑ Volver al índice](#índice)

### 5. Por qué un track con el compilador real

Un `kotlinc` 2.4 no compila "como 1.9": rechaza `-language-version 1.9` (medido: "no longer supported; use version
2.0 or greater", lección `compat`). Y aunque lo aceptara, seguiría siendo K2: otra inferencia, otras lambdas, otros
avisos. El track usa el plugin 1.9.22 en Gradle 9.2.1 (el de 1.9.22 usa APIs que Gradle 10 quita) y su prueba de humo
falla si alguien lo sube. → [Compatibility modes][compat-modes]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
cd 22-legacy-kotlin19 && ./gradlew run -Plesson=language19 && ./gradlew test --tests '*.language19.*'
./scripts/legacy.sh 19 test --tests '*.language19.*'       # en su contenedor (JDK 21)
VERSIONS="1.9.22 2.0.21 2.2.21" scripts/version-probes.sh guard smartcast-or multi-dollar data-object
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Market19.kt`: primero lo que 1.9 ya tiene, después las funciones escritas "a la K1" (`describe`, `tickerOf`,
   `tradeValue`, `priceLabel`).
2. `Language19Test.kt` y `Main.kt`.
3. `legacy19/` (la prueba de humo del track) y, para comparar, `01-language/kotlin2`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Market19.kt` | Lo estable en 1.9; guardas, `$$` y smart casts escritos para K1 | `Ticker`, `MarketEvent`, `lowestOfFirst`, `firstPresent`, `Id`, `describe`, `tickerOf`, `priceLabel`, `tradeValue` | `Language19Test` (`entries and data object …`, `open range, non null min …`, `generic value class …`, `without guards …`, `K1 needs one branch per type …`, `a dollar sign in a template …`) |
| `../legacy19/Legacy19.kt` | La prueba de humo: versión, `data object`, `entries`, lambdas de K1 | `kotlinVersion`, `lambdaDescription` | `Legacy19SmokeTest` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [What's new in Kotlin 1.9.0][whatsnew19] y [2.0.0][whatsnew20].
- [K2 compiler migration guide][k2-guide]: los cambios de K1 a K2, con ejemplos.
- [Compatibility modes][compat-modes]: `-language-version` y `-api-version`.

**Lecturas**

- [Celebrating Kotlin 2.0: Fast, Smart, and Multiplatform][blog20] (blog de JetBrains, mayo de 2024).
- En este repo: [`k2-notes.md`](../../../22-legacy-kotlin19/docs/k2-notes.md) y `01-language/kotlin2`.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 6 pruebas (más las 4 de humo del track); 40 ejercicios más el ⚡ (6 🎤; B5, tanda 3); 0
  resueltos en `practice/`.
- **Falta:** nada de B5.

[whatsnew19]: https://kotlinlang.org/docs/whatsnew19.html
[whatsnew20]: https://kotlinlang.org/docs/whatsnew20.html
[k2-guide]: https://kotlinlang.org/docs/k2-compiler-migration-guide.html
[compat-modes]: https://kotlinlang.org/docs/compatibility-modes.html
[blog20]: https://blog.jetbrains.com/kotlin/2024/05/celebrating-kotlin-2-0-fast-smart-and-multiplatform/

[↑ Volver al índice](#índice)
