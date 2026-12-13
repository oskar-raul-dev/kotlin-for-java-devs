# 01 · `kotest` — Estilos, property-based

<!-- toc -->
## Índice

- [01 · `kotest` — Estilos, property-based](#01--kotest--estilos-property-based)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Kotest corre sobre JUnit Platform](#1-kotest-corre-sobre-junit-platform)
    - [2. Estilos de especificación](#2-estilos-de-especificación)
    - [3. El modo de aislamiento: la diferencia con JUnit](#3-el-modo-de-aislamiento-la-diferencia-con-junit)
    - [4. Pruebas guiadas por datos con `withData`](#4-pruebas-guiadas-por-datos-con-withdata)
    - [5. Pruebas basadas en propiedades](#5-pruebas-basadas-en-propiedades)
    - [6. Generadores: el rango es una decisión](#6-generadores-el-rango-es-una-decisión)
    - [7. *Shrinking*: del contraejemplo al caso mínimo](#7-shrinking-del-contraejemplo-al-caso-mínimo)
    - [8. La semilla: reproducir una falla](#8-la-semilla-reproducir-una-falla)
    - [9. `shouldBe` y `BigDecimal`](#9-shouldbe-y-bigdecimal)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-testing` · **Paquete:** `dev.raul.oskar.learning.kotlin.kotest` · **Caso:** Ambos (el `OrderBook` del Mercado y `Money` del Banco)
**Enlaces:** [temario](../../Temario.md#05--kotest--estilos-property-based) · [ejercicios](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotest/Exercises.md) · [código](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/kotest/) · [pruebas](../../../05-testing/src/test/kotlin/dev/raul/oskar/learning/kotlin/kotest/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir pruebas con Kotest 6 (estilos de especificación, pruebas guiadas por datos) y, sobre todo, pruebas
basadas en propiedades: reglas que valen para toda entrada, con generadores que buscan el contraejemplo y lo achican
hasta un caso legible. Todo sobre el libro de órdenes del Mercado y el `Money` del Banco.

[↑ Volver al índice](#índice)

## Teoría

### 1. Kotest corre sobre JUnit Platform

JUnit 5 no es un solo framework: es una **plataforma** (el lanzador que usan Gradle y el IDE) y un **motor**
(Jupiter, el de `@Test`). Kotest es otro motor sobre la misma plataforma (`kotest-runner-junit5`), así que una clase
de `kotlin.test` y una especificación de Kotest corren juntas en la misma tarea `test` (`JUnitAlongsideTest` y
`KotestTest` en el mismo paquete). La condición es `useJUnitPlatform()` en Gradle: sin ella, Gradle usa el lanzador de
JUnit 4, no encuentra nada y el build **sale verde con cero pruebas** (la trampa más cara de la lección). El filtro
`--tests '*.kotest.*'` funciona con las especificaciones (medido: corre solo las del paquete). → [Kotest: el
framework][framework], [JUnit 5 User Guide][junit]

[↑ Volver al índice](#índice)

### 2. Estilos de especificación

En Java una prueba es un método con `@Test`. En Kotest es una lambda registrada dentro del constructor de una clase
que extiende un estilo: `FunSpec` (`test("…") { }`, el más parecido a JUnit), `StringSpec` (`"…" { }`),
`DescribeSpec` (`describe`/`it`, como Jest o RSpec) o `BehaviorSpec` (`given`/`when`/`then`). Todos generan lo mismo:
un árbol de contenedores y pruebas con nombres legibles. `KotestTest`, `OrderBookDescribeSpec`,
`OrderBookStringSpec` y `OrderBookBehaviorSpec` muestran los cuatro sobre el mismo libro. En `BehaviorSpec`, `when` es
palabra reservada de Kotlin: se escribe `` `when` `` o se usa `When`. → [Testing styles][styles]

[↑ Volver al índice](#índice)

### 3. El modo de aislamiento: la diferencia con JUnit

JUnit Jupiter crea **una instancia de la clase por método** `@Test`: un campo mutable empieza limpio en cada prueba.
Kotest, por defecto, crea **una sola instancia por especificación** (`IsolationMode.SingleInstance`) y corre sus
pruebas en orden de declaración: un `val` mutable del cuerpo se comparte (medido en Kotest 6.2.7 con
`SharedStateSpec`: la segunda prueba ve lo que agregó la primera). `isolationMode = IsolationMode.InstancePerRoot` da
una instancia por prueba de primer nivel (`IsolatedSpec`); los modos de Kotest 5 `InstancePerTest` e
`InstancePerLeaf` siguen en 6.2.7 pero marcados `@SoftDeprecated` ("InstancePerRoot is recommended", medido en el
bytecode). Regla práctica: el estado mutable va dentro de cada prueba, no en
el cuerpo de la especificación. → [Isolation modes][isolation]

[↑ Volver al índice](#índice)

### 4. Pruebas guiadas por datos con `withData`

El equivalente de `@ParameterizedTest` + `@MethodSource` es `withData(…)`: cada dato se registra como una prueba
**con su nombre** (el `toString` del dato, o uno propio con `WithDataTestName`), así que el reporte dice cuál falló
sin leer índices (`OrderBookDescribeSpec`: tres pares de precios con su resultado). En Kotest 6 viene en el framework,
sin módulo aparte. → [Data driven testing][data]

[↑ Volver al índice](#índice)

### 5. Pruebas basadas en propiedades

Una prueba de ejemplos fija entradas y salidas: "100 + 50 − 50 = 100". Una **propiedad** fija una regla que tiene que
valer para toda entrada — "`a + b − b == a`" — y deja que un generador (`Arb`) produzca cientos de entradas al azar,
incluidos los bordes que uno no piensa (cero, negativos, extremos del rango: los *edge cases* que Kotest agrega).
`checkAll(arb) { … }` corre aserciones; `forAll(arb) { … }` espera un `Boolean`. En Java esto es jqwik; en Kotlin,
`kotest-property`, que no necesita el framework de Kotest (la demo de `Main.kt` corre `checkAll` en un `main`
común). Los generadores de la lección están en `Generators` (`cents`, `usd`, `orderSequence`). → [Property-based
testing][prop], [generadores][gens], [What is property based testing?][hypothesis]

Las buenas propiedades dicen algo del **dominio**: invariantes ("el libro nunca queda cruzado"), conservación ("la
cantidad enviada = 2 × la ejecutada + la que queda"), ida y vuelta (`ofCents(c).cents == c`), modelos de referencia
(el resultado coincide con una implementación tonta pero obvia). Una propiedad trivial — "no lanza" — pasa con casi
cualquier implementación: `BookProperties.doesNotThrow` pasa también con el libro roto (prueba
`una propiedad trivial…`).

[↑ Volver al índice](#índice)

### 6. Generadores: el rango es una decisión

`Generators.orderSequence` genera precios entre 95.00 y 105.00 (en centavos) a propósito: con precios entre 1 y un
millón, dos órdenes casi nunca se cruzarían y la propiedad "nunca queda cruzado" pasaría sin probar nada. Un generador
se diseña mirando qué casos tiene que producir; la prueba `cada lado aparece…` comprueba que salen los dos lados. Los
`Arb` se componen con `bind`, `map`, `flatMap` y `list`.

[↑ Volver al índice](#índice)

### 7. *Shrinking*: del contraejemplo al caso mínimo

Cuando una propiedad falla con una entrada grande, Kotest prueba **candidatos más chicos** de esa entrada (para un
número, valores más cercanos a cero; para una lista, listas con menos elementos) y se queda con el más chico que
sigue fallando. Lo que se lee en el reporte es `Arg 0: <reducido> (shrunk from <original>)`. Medido con Kotest 6.2.7:

- Con el error sembrado en el libro (`BookProperties.buggyRule`: `>` en vez de `>=`), la secuencia de 13 órdenes se
  reduce a 6, aunque el mínimo son 2 (una venta y una compra al mismo precio). El *shrinker* de `Arb.list` quita del
  principio y del final, no del medio (prueba `la propiedad lo encuentra y lo achica…`). Por eso el ⚡ pide un `Arb`
  propio con su `Shrinker`.
- Con la ida y vuelta por `Double` de un monto (`0.29 × 100 = 28.999…`), falla en 7399 y lo reduce a 1849, aunque el
  mínimo es 29: el *shrinker* de `Long` prueba algunos candidatos, no todos.

El *shrinking* ayuda mucho, pero no garantiza el mínimo: un buen `Arb` propio lo acerca. → [Shrinking][shrink]

[↑ Volver al índice](#índice)

### 8. La semilla: reproducir una falla

Los datos son aleatorios, así que una falla puede no repetirse en la siguiente corrida. Kotest imprime la semilla
(`Repeat this test by using seed 20261013`); fijándola con `PropTestConfig(seed = …)` la falla se repite siempre igual
(prueba `la misma semilla da los mismos datos…`). En Kotest 6.2.7, `PropTestConfig(seed = …)` pide
`@OptIn(ExperimentalKotest::class)` (medido: sin él, aviso). Se fija para investigar, no para dejarla en la suite: una
semilla fija convierte la propiedad en una prueba de ejemplos.

[↑ Volver al índice](#índice)

### 9. `shouldBe` y `BigDecimal`

`shouldBe` usa `equals`, y `BigDecimal.equals` compara también la escala: `1.0` no es `1.00` (prueba
`shouldBe sobre BigDecimal…`). `shouldBeEqualIgnoringScale` compara por valor; `Money` normaliza la escala en
`Money.of` y así sus `equals` funcionan. Las aserciones de Kotest se ven a fondo en `assertions`.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 05-testing run -Plesson=kotest
./gradlew -p 05-testing test --tests '*.kotest.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `cases/Market.kt`: el `OrderBook` (precio y luego llegada) y su parámetro `crosses`, por donde se siembra el error.
2. `Generators.kt`: los `Arb` y por qué el rango de precios es angosto.
3. `BookProperties.kt`: las tres propiedades del caso, la regla rota y la propiedad trivial.
4. `KotestTest.kt`: `Money`, las propiedades, el error sembrado y su *shrinking*, la semilla y `BigDecimal`.
5. `StylesTest.kt` e `IsolationTest.kt`: los estilos, `withData` y el aislamiento frente a JUnit.
6. `Main.kt`: las propiedades fuera de una prueba y el mensaje de una falla.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `cases/Market.kt` | El libro de órdenes con prioridad precio-tiempo | `OrderBook`, `submit`, `isCrossed`, `restingQuantity`, `resting`, `Order`, `Trade`, `Side` | `KotestTest`, `OrderBookDescribeSpec`, `OrderBookStringSpec`, `OrderBookBehaviorSpec` |
| `cases/Money.kt` | El `Money` mínimo de la sección | `Money.of`, `Money.ofCents`, `cents`, `plus`, `minus` | `KotestTest` (`Money` › …) |
| `Generators.kt` | Generadores del caso | `Generators.cents`, `Generators.usd`, `Generators.orderSequence` | `KotestTest` (`cada lado aparece…`) |
| `BookProperties.kt` | Las tres propiedades, la regla rota y la trivial | `neverCrossed`, `quantityConserved`, `fifoWithinPrice`, `buggyRule`, `doesNotThrow`, `replay` | `KotestTest` (`OrderBook: las tres propiedades…`, `el error sembrado…`) |
| `Main.kt` | `checkAll` y `forAll` fuera de una prueba | `main` | — |
| `IsolationTest.kt` (prueba) | El aislamiento de Kotest y el de JUnit | `SharedStateSpec`, `IsolatedSpec`, `JUnitAlongsideTest` | sí mismo |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Kotest: el framework][framework] y [la configuración del proyecto][setup]: el runner sobre JUnit Platform.
- [Testing styles][styles], [Isolation modes][isolation] y [Data driven testing][data].
- [Property-based testing][prop], [generadores][gens] y [shrinking][shrink].
- [JUnit 5 User Guide][junit]: la plataforma, el motor y el ciclo de vida de una instancia por método.

**Lecturas**

- [What is property based testing?][hypothesis] (David R. MacIver, Hypothesis): qué es y qué no es una propiedad.
- [jqwik][jqwik]: el equivalente en Java, para comparar.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 23 pruebas (Kotest y `kotlin.test` juntas); 40 ejercicios más el ⚡ (6 🎤; B8, tanda 2); 0
  resueltos en `practice/`.
- **Falta:** nada de esta lección.

[framework]: https://kotest.io/docs/framework/framework.html
[setup]: https://kotest.io/docs/framework/project-setup.html
[styles]: https://kotest.io/docs/framework/testing-styles.html
[isolation]: https://kotest.io/docs/framework/isolation-mode.html
[data]: https://kotest.io/docs/framework/datatesting/data-driven-testing.html
[prop]: https://kotest.io/docs/proptest/property-based-testing.html
[gens]: https://kotest.io/docs/proptest/property-test-generators.html
[shrink]: https://kotest.io/docs/proptest/property-test-shrinking.html
[junit]: https://docs.junit.org/current/user-guide/
[hypothesis]: https://hypothesis.works/articles/what-is-property-based-testing/
[jqwik]: https://jqwik.net/

[↑ Volver al índice](#índice)
