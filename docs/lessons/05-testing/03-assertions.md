# 03 · `assertions` — Kotest, AssertK, power-assert

<!-- toc -->
## Índice

- [03 · `assertions` — Kotest, AssertK, power-assert](#03--assertions--kotest-assertk-power-assert)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué hace bueno un mensaje](#1-qué-hace-bueno-un-mensaje)
    - [2. `kotlin.test`: lo que usa el curso](#2-kotlintest-lo-que-usa-el-curso)
    - [3. Kotest: matchers infix y diff por campo](#3-kotest-matchers-infix-y-diff-por-campo)
    - [4. AssertK: AssertJ pensada para Kotlin](#4-assertk-assertj-pensada-para-kotlin)
    - [5. power-assert: el compilador dibuja los valores](#5-power-assert-el-compilador-dibuja-los-valores)
    - [6. Igualdad y números](#6-igualdad-y-números)
    - [7. Aserciones que no prueban nada](#7-aserciones-que-no-prueban-nada)
    - [8. Los cuatro estilos, lado a lado](#8-los-cuatro-estilos-lado-a-lado)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-testing` · **Paquete:** `dev.raul.oskar.learning.kotlin.assertions` · **Caso:** Ambos (`TransferService` del Banco y velas del Mercado)
**Enlaces:** [temario](../../Temario.md#05--assertions--kotest-assertk-power-assert) · [ejercicios](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/assertions/Exercises.md) · [código](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/assertions/) · [pruebas](../../../05-testing/src/test/kotlin/dev/raul/oskar/learning/kotlin/assertions/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A escribir aserciones que dicen qué falló sin tener que depurar, y a elegir entre `kotlin.test`, los matchers de
Kotest, AssertK y el plugin power-assert del compilador, comparando sus mensajes sobre los mismos dos errores del caso.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué hace bueno un mensaje

Una prueba que falla es un informe para alguien que no escribió el código. Un buen mensaje dice **qué** se comparó,
el valor **esperado** y el **real**, y **dónde** difieren. `assertTrue(a == b)` sin más solo dice "Expected value to be
true." (lo que mide la lección sin power-assert). La lección siembra dos errores del caso en `FailingChecks` — una
transferencia que acreditó 91.99 EUR en vez de 92.00 y una vela con el mínimo mal calculado — y los cuenta en los
cuatro estilos; la demo (`run -Plesson=assertions`) los imprime uno debajo del otro.

[↑ Volver al índice](#índice)

### 2. `kotlin.test`: lo que usa el curso

`assertEquals(expected, actual)`, con el mismo orden que JUnit. Invertirlo da un mensaje al revés que engaña al que
lee el reporte (prueba `swapping expected and actual…`). Un detalle medido: `kotlin.test` delega en un `Asserter` que
busca en el classpath. En las pruebas encuentra el de JUnit 5 (`kotlin-test-junit5`) y el mensaje es el de JUnit,
`expected: <92.00 EUR> but was: <91.99 EUR>`; en `run`, sin JUnit, sale `Expected <92.00 EUR>, actual <91.99 EUR>.`
(prueba `kotlin test says expected and actual…`). `assertNotNull` tiene un contrato
(`returns() implies (actual != null)`) que hace *smart cast* después: no hace falta `!!` (prueba
`assertNotNull of kotlin test smart casts…`). → [kotlin.test][kotlin-test]

[↑ Volver al índice](#índice)

### 3. Kotest: matchers infix y diff por campo

`x shouldBe y`, `lista shouldContainExactly otra`, `shouldThrow<T> { }`. Con `data class`, Kotest arma un diff
**campo por campo** (`└ amount: expected:<92.00> but was:<91.99>`), y con colecciones dice qué elementos faltan, cuáles
sobran y, para el más parecido, qué campos no coinciden (`low expected: 98.00 USD`, prueba
`kotest diffs data classes…`). `assertSoftly { }` junta todas las fallas de un bloque en un solo mensaje ("The
following 2 assertions failed"). Los matchers de Kotest se usan también fuera de sus especificaciones, en una clase de
`kotlin.test`. → [Kotest assertions][kotest-assert]

[↑ Volver al índice](#índice)

### 4. AssertK: AssertJ pensada para Kotlin

`assertThat(x).isEqualTo(y)`, encadenada como AssertJ, pero escrita para el sistema de tipos de Kotlin:
`assertThat(nullable).isNotNull()` devuelve un `Assert<T>` **no nullable** y se sigue encadenando sin `!!`, y
`prop(TransferReceipt::credited)` nombra el campo en el mensaje: `expected [credited]:<9[2.00] EUR> but
was:<9[1.99] EUR>`, con los caracteres que difieren entre corchetes (prueba `assertk names the property…`). En AssertJ,
`isNotNull()` no le dice nada al compilador. `assertAll { }` es su versión de aserciones blandas. → [AssertK][assertk],
[AssertJ][assertj]

[↑ Volver al índice](#índice)

### 5. power-assert: el compilador dibuja los valores

Desde Kotlin 2.0 viene con `kotlinc` un plugin que reescribe las llamadas configuradas para que, al fallar, el mensaje
muestre el valor de **cada subexpresión**:

```text
assertTrue(receipt.credited == expectedCredit)
           |       |        |  |
           |       |        |  92.00 EUR
           |       |        false
           |       91.99 EUR
           TransferReceipt(id=TRF-000001, …)
```

Se configura en `build.gradle.kts` (`powerAssert { functions = … }`, que en 2.4.21 todavía pide
`@OptIn(ExperimentalKotlinGradlePluginApi::class)`). Dos cosas medidas en 2.4.21: solo transforma las funciones de la
lista (aquí `kotlin.assert`, `kotlin.test.assertTrue` y `kotlin.test.assertNotNull`: un `check` sigue diciendo "Check
failed.", prueba `power-assert only rewrites…`), y por defecto solo las compilaciones de **prueba**; la sección pone
`compilationFilter = PowerAssertCompilationFilter.ALL` porque `FailingChecks` vive en `main` (el viejo
`includedSourceSets` está deprecado en 2.4.21). Cuando la aserción pasa no cuesta nada: el dibujo se
arma solo en la rama de falla. `kotlin.assert` solo corre con `-ea` (Gradle lo pone en las pruebas, `run` no). →
[Power-assert compiler plugin][power-assert]

[↑ Volver al índice](#índice)

### 6. Igualdad y números

`BigDecimal.equals` compara la escala: `92.0` no es `92.00` en ninguna de las librerías que usan `equals`
(`assertEquals`, `shouldBe`, `isEqualTo`); se compara por valor con `compareTo`, `shouldBeEqualIgnoringScale` o
normalizando como `Money.of`. Los `Double` necesitan tolerancia: `0.1 + 0.2 != 0.3`, y se escribe
`assertEquals(0.3, x, absoluteTolerance = 1e-9)` o `x shouldBe (0.3 plusOrMinus 1e-9)` (prueba
`BigDecimal equality trips on scale…`).

[↑ Volver al índice](#índice)

### 7. Aserciones que no prueban nada

`assertNotNull(resultado)` o "no lanza" pasan con casi cualquier implementación: un `candles` que devuelve una lista
vacía las pasa las dos (prueba `a not-null or does-not-throw assertion…`). Una aserción tiene que distinguir la
implementación correcta de las incorrectas plausibles: comparar el resultado esperado, no su existencia.

[↑ Volver al índice](#índice)

### 8. Los cuatro estilos, lado a lado

| Estilo | Crédito (91.99 en vez de 92.00) | Vela (mínimo mal calculado) |
|---|---|---|
| `kotlin.test` | Esperado y real, sin decir el campo | Las dos listas enteras: hay que buscar la diferencia |
| Kotest | Diff del `data class`: `amount` | Elementos que faltan y sobran, y el campo `low` |
| AssertK | `[credited]` y los caracteres distintos marcados | Índice del elemento que difiere |
| power-assert | Cada subexpresión con su valor | El valor de `low` a cada lado de la comparación |

La tabla de qué estilo ubica la causa en una lectura la completa el ⚡ con los mensajes dorados.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 05-testing run -Plesson=assertions
./gradlew -p 05-testing test --tests '*.assertions.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `FailingChecks.kt`: los dos errores sembrados en los cuatro estilos.
2. `FailureMessages.kt`: `messageOf`, que deja la suite en verde.
3. `Main.kt`: los ocho mensajes impresos.
4. `AssertionsTest.kt`: cada mensaje y cada trampa, medidos.
5. `build.gradle.kts`: la configuración de power-assert.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `FailingChecks.kt` | El mismo error en los cuatro estilos | `FailingChecks`, `kotlinTestCredit`, `kotestCredit`, `assertkCredit`, `powerAssertCredit`, `…Candles`, `all` | `AssertionsTest` (`kotlin test says…`, `kotest diffs…`, `assertk names…`, `power-assert draws…`, `every style in the catalogue…`) |
| `FailureMessages.kt` | Capturar el mensaje de una aserción que falla | `messageOf` | `AssertionsTest` (todas) |
| `cases/Market.kt` | Las velas de los ticks | `candles`, `Candle`, `Tick` | `AssertionsTest` (`a not-null or does-not-throw…`) |
| `Main.kt` | Los ocho mensajes | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [kotlin.test][kotlin-test] y [Test code using JUnit in JVM][junit-kotlin].
- [Power-assert compiler plugin][power-assert]: configuración y funciones soportadas.
- [Kotest assertions][kotest-assert]: matchers, `assertSoftly`, `withClue`.
- [AssertK][assertk]: la API y su comparación con AssertJ.

**Lecturas**

- [AssertJ][assertj]: la librería de Java que AssertK imita.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 11 pruebas; 40 ejercicios más el ⚡ (6 🎤; B8, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[kotlin-test]: https://kotlinlang.org/api/core/kotlin-test/
[junit-kotlin]: https://kotlinlang.org/docs/jvm-test-using-junit.html
[power-assert]: https://kotlinlang.org/docs/power-assert.html
[kotest-assert]: https://kotest.io/docs/assertions/assertions.html
[assertk]: https://github.com/assertk-org/assertk
[assertj]: https://assertj.github.io/doc/

[↑ Volver al índice](#índice)
