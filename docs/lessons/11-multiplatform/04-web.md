# 04 · `web` — Kotlin/JS y Wasm

<!-- toc -->
## Índice

- [04 · `web` — Kotlin/JS y Wasm](#04--web--kotlinjs-y-wasm)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Dos compiladores al navegador](#1-dos-compiladores-al-navegador)
    - [2. `Long` no es un `number`](#2-long-no-es-un-number)
    - [3. Exportar a JavaScript: `@JsExport`](#3-exportar-a-javascript-jsexport)
    - [4. Llamar a JavaScript: `external`, `dynamic` y `js(...)`](#4-llamar-a-javascript-external-dynamic-y-js)
    - [5. npm y el *lockfile*](#5-npm-y-el-lockfile)
    - [6. El tamaño de la salida](#6-el-tamaño-de-la-salida)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `11-multiplatform` · **Paquete:** `dev.raul.oskar.learning.kotlin.web` · **Caso:** Mercado (el motor de comisiones)
**Enlaces:** [temario](../../Temario.md#11--web--kotlinjs-y-wasm) · [ejercicios](../../../11-multiplatform/web/src/commonMain/kotlin/dev/raul/oskar/learning/kotlin/web/Exercises.md) · [código](../../../11-multiplatform/web/src/) · [pruebas](../../../11-multiplatform/web/src/commonTest/kotlin/dev/raul/oskar/learning/kotlin/web/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A llevar Kotlin al navegador con Kotlin/JS y Kotlin/Wasm, a interoperar con JavaScript (`external`, `dynamic`,
`js(...)`, `@JsExport`) y a medir qué cuesta cada uno. Sobre el motor de comisiones del Mercado (los tramos de
`01 · control`), en código común, con pruebas en los dos targets.

[↑ Volver al índice](#índice)

## Teoría

### 1. Dos compiladores al navegador

En Java no hay una forma estándar de correr en el navegador (GWT, TeaVM o J2CL son herramientas aparte). Kotlin tiene
dos targets oficiales:

| | Kotlin/JS (`js`) | Kotlin/Wasm (`wasmJs`) |
|---|---|---|
| Genera | JavaScript (compilador IR) | WebAssembly con recolector de basura del navegador (*Wasm GC*) |
| Navegadores | Todos | Los que soportan Wasm GC (los actuales) |
| Interop con JS | Amplia: `external`, `dynamic`, paquetes npm | Más estricta: tipos que cruzan la frontera, `js(...)` en funciones |
| Estado en 2.4.21 | Estable | Beta (estable desde Kotlin 2.5) |

El motor (`Commissions.kt`) está en `commonMain` y corre igual en los dos; las pruebas comunes (`WebTest`) corren en
Node para JS y para Wasm. → [Kotlin/JS][js], [Kotlin/Wasm][wasm]

[↑ Volver al índice](#índice)

### 2. `Long` no es un `number`

JavaScript tiene un solo tipo numérico (`number`, un *double*). Kotlin/JS representa `Int`, `Short`, `Byte`, `Float` y
`Double` con `number`, pero `Long` (64 bits) no entra: con el target por defecto de 2.4.21 se **emula** con un objeto.
Medido: `jsTypeOf(42)` es `"number"` y `jsTypeOf(42L)` es `"object"` (prueba `a Kotlin Long is not a JavaScript number`).
Cada operación con `Long` es una llamada a función. Por eso la API exportada usa `Int` (centavos) y `String`, y el
`Long` de `Cents` queda adentro. Las notas de Kotlin 2.5 traen un target ES2020 con `BigInt`. El mismo dominio da otra
diferencia: `1.0.toString()` es `"1"` en JS (lección `kmp`).

[↑ Volver al índice](#índice)

### 3. Exportar a JavaScript: `@JsExport`

Lo marcado con `@JsExport` queda visible para JavaScript con su nombre, y `generateTypeScriptDefinitions()` escribe un
`.d.ts`. No todo se puede exportar: la `value class` `Cents`, los genéricos, las funciones `suspend` y varias colecciones
no cruzan tal cual. La API exportada se **diseña aparte**, con tipos simples: `commissionCents(priceCents, quantity,
monthlyShares)`, `tierLabel` y `formatUsd`, en `jsMain` y en `wasmJsMain` (prueba `the exported api uses Int at the
border`). → [Usar Kotlin desde JavaScript][js-to-kotlin]

[↑ Volver al índice](#índice)

### 4. Llamar a JavaScript: `external`, `dynamic` y `js(...)`

En Kotlin/JS, una API de JavaScript se declara con `external` (`external class Intl { class NumberFormat(…) }`) y el
compilador confía en esa declaración. `dynamic` apaga el sistema de tipos: `obj.prise` compila aunque la propiedad se
llame `price`, y falla (o da `undefined`) al correr (prueba `dynamic compiles a typo and fails only at run time`). En
Kotlin/Wasm no hay `dynamic`: el código JavaScript va en una función de nivel superior cuyo cuerpo es `js("…")`
(`intlUsd`), y solo cruzan tipos permitidos (números, `String`, `Boolean`, `JsAny`). Las dos versiones de `formatUsd`
dan `$1,234.56`. → [Interop de JS][js-interop], [`dynamic`][dynamic], [Interop de Wasm con JS][wasm-interop]

[↑ Volver al índice](#índice)

### 5. npm y el *lockfile*

Las dependencias de npm se declaran en Gradle (`implementation(npm("paquete", "versión"))`) y el plugin descarga Node y
Yarn. El *lockfile* queda en `kotlin-js-store/` y se versiona: si cambia una dependencia de npm (como las de `shared`),
la tarea `kotlinStoreYarnLock` falla con "Lock file was changed" hasta correr `kotlinUpgradeYarnLock` (y
`kotlinWasmUpgradeYarnLock`). → [Configurar un proyecto Kotlin/JS][js-setup]

[↑ Volver al índice](#índice)

### 6. El tamaño de la salida

`bundleSizes` mide las salidas de producción de la librería (sin minificar con webpack). Medido al escribir la lección:

| Target | Total | Detalle |
|---|---|---|
| `js` | 44 KiB | 34 KiB de la stdlib, 4 KiB de `:kmp`, 4 KiB de `web` |
| `wasmJs` | 56 KiB | 48 KiB del `.wasm`, el resto en los `.mjs` de carga |

La eliminación de código muerto deja solo lo alcanzable desde lo exportado. Una UI con Compose en Wasm (lección
`composemp`) pesa unos 10 MiB, casi todo Skiko: una calculadora no lo necesita.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 11-multiplatform :web:allTests       # jsNodeTest y wasmJsNodeTest
./gradlew -p 11-multiplatform :web:jsNodeTest     # solo JS
./gradlew -p 11-multiplatform :web:bundleSizes    # tamaños de producción
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `web/build.gradle.kts`: los dos targets en Node, `binaries.library()` y `generateTypeScriptDefinitions()`.
2. `Commissions.kt`: el motor común.
3. `jsMain/Exports.kt` y `wasmJsMain/Exports.kt`: la misma API exportada, con las reglas de cada target.
4. `WebTest.kt` (los dos targets) y `JsOnlyTest.kt` (solo JS: `jsTypeOf`, `dynamic`).
5. Los `.d.ts` generados en `web/build/compileSync/…/productionLibrary`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Commissions.kt` | El motor de comisiones en común | `commissionBps`, `commission`, `MINIMUM_FEE` | `WebTest` (`tiers go down with volume`, `commission is notional times tier with a minimum fee`) |
| `jsMain/Exports.kt` | API exportada, `external`, `dynamic` | `commissionCents`, `tierLabel`, `formatUsd`, `Intl`, `readDynamic` | `WebTest` (`the exported api uses Int at the border`), `JsOnlyTest` (`dynamic compiles a typo and fails only at run time`) |
| `wasmJsMain/Exports.kt` | La misma API con las reglas de Wasm (`js(...)` en una función) | `commissionCents`, `tierLabel`, `formatUsd` | `WebTest` (`the exported api uses Int at the border`) |
| `JsOnlyTest.kt` | La representación de `Long` en JS | — | `a Kotlin Long is not a JavaScript number` |
| `build.gradle.kts` | Los tamaños de salida | `bundleSizes` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Kotlin/JS][js] y [Kotlin/Wasm][wasm]: qué es cada uno y su estado.
- [Usar Kotlin desde JavaScript][js-to-kotlin] (`@JsExport`) e [interop de JavaScript][js-interop] (`external`).
- [El tipo `dynamic`][dynamic] y la [interop de Wasm con JavaScript][wasm-interop].
- [Configurar un proyecto Kotlin/JS][js-setup]: npm, Yarn, Node y el *lockfile*.

**Lecturas**

- [Estado de las funciones de WebAssembly][wasm-features] (webassembly.org): qué navegadores soportan Wasm GC.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (3 comunes en JS y Wasm, más 2 solo de JS); 40 ejercicios más el ⚡ (6 🎤; B7, tanda 4);
  0 resueltos en `practice/`.
- **Falta:** la prueba en JavaScript que llama a la API exportada (ejercicio 18 y el ⚡).

[js]: https://kotlinlang.org/docs/js-overview.html
[wasm]: https://kotlinlang.org/docs/wasm-overview.html
[js-to-kotlin]: https://kotlinlang.org/docs/js-to-kotlin-interop.html
[js-interop]: https://kotlinlang.org/docs/js-interop.html
[dynamic]: https://kotlinlang.org/docs/dynamic-type.html
[wasm-interop]: https://kotlinlang.org/docs/wasm-js-interop.html
[js-setup]: https://kotlinlang.org/docs/js-project-setup.html
[wasm-features]: https://webassembly.org/features/

[↑ Volver al índice](#índice)
