# 02 · `k2migration` — Lo que cambió en el paso A7 y por qué

<!-- toc -->
## Índice

- [02 · `k2migration` — Lo que cambió en el paso A7 y por qué](#02--k2migration--lo-que-cambió-en-el-paso-a7-y-por-qué)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Cómo se hizo A7](#1-cómo-se-hizo-a7)
    - [2. Nada se rompió; aparecieron avisos](#2-nada-se-rompió-aparecieron-avisos)
    - [3. La medición que corrigió la bitácora](#3-la-medición-que-corrigió-la-bitácora)
    - [4. Mismo módulo o distinto módulo](#4-mismo-módulo-o-distinto-módulo)
    - [5. Lo que no avisa](#5-lo-que-no-avisa)
    - [6. Cómo aplicarlo a otro proyecto](#6-cómo-aplicarlo-a-otro-proyecto)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `22-legacy-kotlin19` (Kotlin 1.9.22) · **Paquete:** `dev.raul.oskar.learning.kotlin.k2migration` · **Caso:** — (este repo: el paso A7)
**Enlaces:** [temario](../../Temario.md#22--k2migration--lo-que-cambió-en-el-paso-a7-y-por-qué-k2-notesmd) · [ejercicios](../../../22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/k2migration/Exercises.md) · [código](../../../22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/k2migration/) · [pruebas](../../../22-legacy-kotlin19/src/test/kotlin/dev/raul/oskar/learning/kotlin/k2migration/K2MigrationTest.kt) · [`k2-notes.md`](../../../22-legacy-kotlin19/docs/k2-notes.md)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

Qué cambió de verdad cuando este repo pasó de Kotlin 1.9.22 (K1) a 2.4.21 (K2) en el paso A7, por qué, y cómo aplicar
el mismo método a otro proyecto. La lección reproduce los avisos de A7 en código del track y los **vuelve a medir**
versión por versión, lo que corrigió una conclusión de la bitácora original.

[↑ Volver al índice](#índice)

## Teoría

### 1. Cómo se hizo A7

Por subpasos, con todas las pruebas (las bases de datos arriba) después de cada uno: Gradle primero (todavía con
1.9.22), después compilador y librerías de Kotlin, después dependencias JDBC y JUnit, por último Hibernate.
`Migration.kt` guarda ese registro como datos (`A7`, `Substep`): 123 pruebas en verde en los cuatro subpasos, avisos
nuevos del compilador solo en A7.2. Hacerlo así sirve para dos cosas: si una prueba cae, se sabe qué subpaso la
tiró (`unsafeSubsteps`), y los avisos del compilador solo pueden venir del subpaso que cambió el compilador
(`compilerSubstep`).

[↑ Volver al índice](#índice)

### 2. Nada se rompió; aparecieron avisos

Los tres avisos nuevos de A7 están en `Warnings.kt`: un `!!` que sobra después de un contrato (`nextId`), nombrar
`java.lang.Long` (`boxedLongClass`) y `==` entre arreglos (`sameDigits`). En ejecución, cada uno hace lo mismo con K1
y con K2 (`K2MigrationTest`): son diagnósticos, no cambios de comportamiento. Suelen señalar código redundante (el
`!!`) o una trampa (el `==` sobre arreglos compara identidad).

[↑ Volver al índice](#índice)

### 3. La medición que corrigió la bitácora

`scripts/migration-hops.sh` sobre `Warnings.kt`, versión por versión:

| `kotlinc` | `!!` innecesario | `java.lang.Long` | `==` entre arreglos |
|---|---|---|---|
| 1.9.22 (K1) | aviso (mismo módulo) | — | — |
| 2.0.21, 2.1.21, 2.2.21 | — | — | — |
| 2.3.21, 2.4.21 | aviso | aviso | aviso |

Los tres avisos **no** son "de K2" desde 2.0: llegaron en 2.3. A7 saltó de 1.9.22 a 2.4.21 de una vez y no podía
distinguirlo. La lección para cualquier migración: un salto grande junta los cambios de varias versiones, y
atribuirlos al cambio más famoso (K2) es tentador y puede ser falso. → [What's new in Kotlin 2.3.0][whatsnew23]

[↑ Volver al índice](#índice)

### 4. Mismo módulo o distinto módulo

El `!!` tiene una vuelta más. En el **mismo módulo**, K1 1.9.22 ya hace el smart cast después de
`checkPresent(account.id)` y avisa que el `!!` sobra (el build del track muestra ese aviso a propósito). Entre módulos
(el caso real de A7: la `data class` en `src/main`, el `!!` en `src/test`, que se compila aparte), K1 no puede: "Smart
cast to 'Long' is impossible, because 'account.id' is a public API property declared in different module" (medido;
prueba `across modules K1 does not smart cast …`). La razón es la estabilidad: una propiedad pública de otro módulo
podría cambiar a un `get()` calculado en otra versión de ese módulo sin recompilar el tuyo. → [K2 compiler migration
guide][k2-guide]

[↑ Volver al índice](#índice)

### 5. Lo que no avisa

El cambio peligroso de A7 no dio ningún aviso: el `toString()` de las lambdas pasó de `Function1<…>` a `…$$Lambda/0x…`
(invokedynamic). Nada en el código del curso imprimía lambdas, así que la comparación de salidas de los `Main` no lo
mostró; lo fija `Legacy19SmokeTest`. Lo mismo vale para herramientas que leen bytecode (agentes, ofuscadores): ven
otras clases. La defensa es la misma de siempre: pruebas de caracterización y no depender de `toString()`.

[↑ Volver al índice](#índice)

### 6. Cómo aplicarlo a otro proyecto

1. Fijar las versiones con una prueba (como `Legacy19SmokeTest`) para que nadie las suba sin querer.
2. Subpasos: build, compilador y librerías de Kotlin, el resto de las dependencias.
3. Todas las pruebas y la salida de los `Main` después de cada subpaso.
4. Cada aviso nuevo con su versión **medida** (el script, versión por versión), su porqué y su arreglo, en una tabla
   como la de `k2-notes.md`.
5. Ojo con `-Werror`/`allWarningsAsErrors`: un aviso nuevo rompe el build aunque no cambie nada (por eso `01-language`
   no lo usa).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
cd 22-legacy-kotlin19 && ./gradlew run -Plesson=k2migration && ./gradlew test --tests '*.k2migration.*'
VERSIONS="1.9.22 2.0.21 2.2.21 2.3.21 2.4.21" VERBOSE=1 scripts/migration-hops.sh \
  22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/k2migration/Warnings.kt
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. [`k2-notes.md`](../../../22-legacy-kotlin19/docs/k2-notes.md), con su medición posterior.
2. `Warnings.kt` y el script sobre él: la tabla de la sección 3.
3. `Migration.kt`, `K2MigrationTest.kt` (incluido el caso entre módulos) y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Warnings.kt` | Los tres avisos de A7, medidos versión por versión | `Account`, `checkPresent`, `nextId`, `boxedLongClass`, `boxedLongClassK2Style`, `sameDigits`, `sameDigitsByContent` | `K2MigrationTest` (`the contract makes the double bang redundant …`, `across modules K1 does not smart cast …`, `java lang Long class …`, `equals on arrays compares references`) |
| `Migration.kt` | El registro de A7 como datos | `Substep`, `A7`, `unsafeSubsteps`, `compilerSubstep` | `K2MigrationTest` (`the A7 log …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [K2 compiler migration guide][k2-guide]: los cambios de comportamiento de K2 y cómo adaptarse.
- [What's new in Kotlin 2.0.0][whatsnew20] y [2.3.0][whatsnew23].

**Lecturas**

- En este repo: [`k2-notes.md`](../../../22-legacy-kotlin19/docs/k2-notes.md) (la bitácora de A7) y
  `20-legacy-kotlin14/migration14` (el mismo método con saltos más viejos).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 5 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 3); la medición nueva anotada en
  `k2-notes.md`; 0 resueltos en `practice/`.
- **Falta:** nada de B5.

[k2-guide]: https://kotlinlang.org/docs/k2-compiler-migration-guide.html
[whatsnew20]: https://kotlinlang.org/docs/whatsnew20.html
[whatsnew23]: https://kotlinlang.org/docs/whatsnew23.html

[↑ Volver al índice](#índice)
