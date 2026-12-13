# 01 · `language16` — Kotlin 1.6 frente a 2.4

<!-- toc -->
## Índice

- [01 · `language16` — Kotlin 1.6 frente a 2.4](#01--language16--kotlin-16-frente-a-24)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Por qué 1.6.21](#1-por-qué-1621)
    - [2. Lo que 1.6 ya tiene](#2-lo-que-16-ya-tiene)
    - [3. Lo que todavía no está](#3-lo-que-todavía-no-está)
    - [4. El `when` que avisa hoy y falla mañana](#4-el-when-que-avisa-hoy-y-falla-mañana)
    - [5. K1: lo que el compilador todavía no infiere](#5-k1-lo-que-el-compilador-todavía-no-infiere)
    - [6. Qué cuidar al tocar un servicio en 1.6](#6-qué-cuidar-al-tocar-un-servicio-en-16)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `21-legacy-kotlin16` (Kotlin 1.6.21, Gradle 7.6.4, JDK 17) · **Paquete:** `dev.raul.oskar.learning.kotlin.language16` · **Caso:** Banco (el dominio de transferencias que porta `boot27`)
**Enlaces:** [temario](../../Temario.md#21--language16--kotlin-16-frente-a-24) · [ejercicios](../../../21-legacy-kotlin16/src/main/kotlin/dev/raul/oskar/learning/kotlin/language16/Exercises.md) · [código](../../../21-legacy-kotlin16/src/main/kotlin/dev/raul/oskar/learning/kotlin/language16/) · [pruebas](../../../21-legacy-kotlin16/src/test/kotlin/dev/raul/oskar/learning/kotlin/language16/Language16Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A trabajar en código Kotlin 1.6 (el de Spring Boot 2.7, todavía muy común): qué trae ya de lo moderno, qué le falta
respecto de la base 2.4 y qué cambia de comportamiento al subir. Corre con el compilador real 1.6.21 (K1); cada
afirmación está medida en el track o con `scripts/version-probes.sh`.

[↑ Volver al índice](#índice)

## Teoría

### 1. Por qué 1.6.21

Spring Boot 2.7.18 (la última 2.x) fija en su gestión de dependencias Kotlin 1.6.21, kotlinx-coroutines 1.6.4 y JUnit
5.8.2. Un servicio en Boot 2.7 tiene, por defecto, exactamente este Kotlin, y subirlo a mano choca con lo que Boot
probó. Por eso tanto código se quedó aquí: el salto que de verdad cuesta es Boot 3 (`javax` → `jakarta`, lección
`migration16`), y Kotlin se sube con él. El track usa las mismas versiones (kotlinx-coroutines 1.6.4 es además la
última compilada con 1.6: la 1.7.0 ya pide Kotlin 1.8). → [Versiones de dependencias de Spring Boot 2.7.18][boot-deps]

[↑ Volver al índice](#índice)

### 2. Lo que 1.6 ya tiene

Comparado con `20-legacy-kotlin14`, el código de 1.6 se parece mucho al de hoy (`Transfers.kt`):

- `@JvmInline value class AccountId` con validación en `init` `[1.5]`.
- `sealed interface TransferError` `[1.5]`, con hijas en otros archivos del mismo paquete.
- `Result<Transfer>` como tipo de retorno `[1.5]` (`validate`).
- `uppercase()`/`lowercase()` con `Locale.ROOT` y `Char.code` `[1.5]`.
- `buildList`, `Duration` (`5.minutes`) y `readln()`, estables en `[1.6]` (`statementLines`, `IDEMPOTENCY_WINDOW`).
- `jvmToolchain`: el track pide JDK 17, y la toolchain fija también el `jvmTarget` en 17 (los `.class` dan versión
  61; prueba `the toolchain sets jvmTarget to 17`). Sin toolchain, el defecto de 1.6 es 1.8.

→ [What's new in Kotlin 1.6.0][whatsnew16]

[↑ Volver al índice](#índice)

### 3. Lo que todavía no está

Medido con `scripts/version-probes.sh` (columnas 1.6.21 y la primera versión que da `ok`):

| Hoy (2.4) | En 1.6.21 | Medido |
|---|---|---|
| `min()`/`max()` no nulos `[1.7]` | Ocultos: `minOrNull()` (`lowestBalance`) | `min-non-null`: no → ok en 1.7.21 |
| `T & Any` `[1.7]` | Experimental (`-language-version 1.7`) | `definitely-non-null`: exp |
| Guion bajo en argumentos de tipo `[1.7]` | No existe | `underscore-type-arg` |
| `data object`, `entries`, `..<` `[1.9]` | `object` sin `toString`, `values()`, `until` | `data-object`, `entries`, `range-until` |
| Smart casts de K2 `[2.0]` | Cast explícito (`describe`) | `smartcast-bool-val`, `smartcast-or` |
| *Context parameters* `[2.4]` | *Context receivers* experimentales (`-Xcontext-receivers`, 1.6.20) | `context-receivers`: exp |
| `measureTime`, `Regex.matchAt` | Experimentales | `measure-time`, `regex-match-at`: exp |

→ [What's new in Kotlin 1.6.20][whatsnew1620], [What's new in Kotlin 1.7][whatsnew17]

[↑ Volver al índice](#índice)

### 4. El `when` que avisa hoy y falla mañana

Un `when` como **sentencia** sobre un `sealed` o un `enum` al que le falta una rama compila en 1.6 con el aviso "Non
exhaustive 'when' statements on sealed class/interface will be prohibited in 1.7" (medido en el build del track). En
1.7 es error. El código de la época a veces lo suprimía con `@Suppress("NON_EXHAUSTIVE_WHEN_STATEMENT")`, como
`auditLine`: el caso `Duplicate` no hace nada, sin error ni aviso (prueba `a non exhaustive when statement silently
ignores the missing branch`). Ese `@Suppress` no salva el build en 1.7: es la clase de cosas que una migración
encuentra de golpe. → [Compatibility guide for Kotlin 1.7][compat17]

[↑ Volver al índice](#índice)

### 5. K1: lo que el compilador todavía no infiere

1.6.21 es K1. No hace smart cast desde un `val` booleano (`val isFunds = error is …; if (isFunds) …`), ni con `x is A
|| x is B` hacia el supertipo común, ni en propiedades de tipo función nullable: hay que castear o repetir el `is`
(`describe` en `K1.kt`). Las lambdas siguen siendo clases (`Function1<…>`; `invokedynamic` solo con
`-Xlambdas=indy`, defecto desde 2.0), y un `object` sin `data` imprime `TransferError$Duplicate@…`. Al pasar a K2, el
mismo código compila igual pero aparecen avisos nuevos (un `!!` o un cast que sobran) y cambian algunas inferencias:
la guía de migración a K2 los lista. → [K2 compiler migration guide][k2-guide]

[↑ Volver al índice](#índice)

### 6. Qué cuidar al tocar un servicio en 1.6

- **No subir Kotlin por fuera de Boot**: `kotlin.version` está gestionado por el BOM de Boot 2.7.
- **Limpiar los avisos que serán error en 1.7**: `when` sin rama, `min()`/`max()` (que vuelven con otro tipo).
- **Las librerías nuevas ya no publican para Kotlin 1.6**: kotlinx-coroutines 1.6.4 y kotlinx-serialization de su
  época son las últimas; una dependencia nueva puede pedir otra metadata (lección `compat` del track 19).
- **JDK 17**: el contenedor `k16` y la toolchain lo fijan; algunas librerías de la época no corren en 21.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./scripts/legacy.sh 16                                    # pruebas del track, JDK 17 en el contenedor k16
./scripts/legacy.sh 16 run --console=plain                # Main de language16
cd 21-legacy-kotlin16 && sdk env && ./gradlew test --tests '*.language16.*'    # en nativo (JDK 17 de SDKMAN)
VERSIONS="1.6.21 1.7.21 2.0.21" scripts/version-probes.sh min-non-null definitely-non-null smartcast-bool-val
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Transfers.kt`: el dominio de transferencias como en 2022; cada comentario dice qué es nuevo y qué falta.
2. `K1.kt`: lo que cambia con el compilador (smart casts, lambdas, `object`, el `.class`).
3. `Language16Test.kt` y `Main.kt`.
4. `build.gradle.kts` del track: `jvmToolchain` de la época y las versiones de Boot 2.7.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Transfers.kt` | Lo de 1.5 y 1.6 ya estable; el `when` sin rama; `minOrNull`, `until`, `values()` | `AccountId`, `Transfer`, `TransferError`, `TransferException`, `validate`, `auditLine`, `lowestBalance`, `statementLines`, `IDEMPOTENCY_WINDOW`, `batches`, `Channel`, `channelOf` | `Language16Test` (`value class validates in init …`, `a non exhaustive when statement …`, `minOrNull because min was hidden …`, `buildList Duration and uppercase …`, `until instead of …`) |
| `K1.kt` | Smart casts de K1, `object` sin `data`, lambdas como clases, versión del `.class` | `describe`, `objectName`, `accountLength`, `classFileMajor` | `Language16Test` (`K1 needs an explicit cast …`, `an object without data …`, `lambdas are still classes in 1_6`, `the toolchain sets jvmTarget to 17`) |
| `../cases/Bank.kt` | Copia mínima del Banco | `Money`, `ACC_USD`, `ACC_EUR`, `ACC_OPS` | `Language16Test` |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [What's new in Kotlin 1.6.0][whatsnew16], [1.6.20][whatsnew1620] (prototipo de *context receivers*, tipos
  definitivamente no nulos) y [1.7][whatsnew17].
- [Compatibility guide for Kotlin 1.7][compat17]: el `when` sin rama como error y lo demás que rompe ese salto.
- [K2 compiler migration guide][k2-guide]: qué cambia de K1 a K2.
- [Versiones de dependencias de Spring Boot 2.7.18][boot-deps]: Kotlin, coroutines, Hibernate y Spring que fija Boot.

**Lecturas**

- En este repo: `20-legacy-kotlin14/language14` (lo que había antes) y `01-language/kotlin2` (lo que vino después).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de B5 (`boot27` y `migration16` son lecciones aparte, después de `09 · boot`).

[boot-deps]: https://docs.spring.io/spring-boot/docs/2.7.18/reference/html/dependency-versions.html
[whatsnew16]: https://kotlinlang.org/docs/whatsnew16.html
[whatsnew1620]: https://kotlinlang.org/docs/whatsnew1620.html
[whatsnew17]: https://kotlinlang.org/docs/whatsnew17.html
[compat17]: https://kotlinlang.org/docs/compatibility-guide-17.html
[k2-guide]: https://kotlinlang.org/docs/k2-compiler-migration-guide.html

[↑ Volver al índice](#índice)
