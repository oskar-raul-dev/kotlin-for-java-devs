# Ejercicios: Kotlin/JS y Kotlin/Wasm (web)

<!-- toc -->
## Índice

- [Ejercicios: Kotlin/JS y Kotlin/Wasm (web)](#ejercicios-kotlinjs-y-kotlinwasm-web)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `web` · **Dónde se resuelven:** `web/src/commonMain/kotlin/.../web/practice/ExNN<Nombre>.kt` (o
> `jsMain`/`wasmJsMain` si el ejercicio es de un solo target) y su prueba en `web/src/commonTest/…/practice/` (o
> `jsTest`/`wasmJsTest`) · **Correr:** `./gradlew -p 11-multiplatform :web:allTests` (JS y Wasm en Node)
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`commissionBps`, `commission`, `MINIMUM_FEE`, `commissionCents`, `tierLabel`, `formatUsd`,
> `Intl`, `readDynamic`, la tarea `bundleSizes`) y `Cents` de `:kmp`. Las salidas de producción quedan en
> `web/build/compileSync/{js,wasmJs}/main/productionLibrary/kotlin`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Kotlin/JS frente a Kotlin/Wasm.** Una respuesta con el build.
- Firma: una prueba en común que llame a `commission` y un comentario con la diferencia
- Casos: la prueba pasa en los dos targets. Responde: Kotlin/JS genera JavaScript (llega a todos los navegadores, usa
  npm, `dynamic`); Kotlin/Wasm genera WebAssembly con GC (más rápido en cálculo, navegadores recientes, frontera con JS
  más estricta). En 2.4.21 Wasm sigue en Beta (es estable desde 2.5).

**02 🟢 Un tramo más.** Clientes institucionales.
- Firma: un tramo de 1 pb desde 1 000 000 de títulos en `commissionBps`
- Casos: 999 999 → 2 pb, 1 000 000 → 1 pb; corre en JS y Wasm.

**03 🟢 El mínimo.** Bordes de la comisión.
- Firma: pruebas de `commission` alrededor de `MINIMUM_FEE`
- Casos: una operación que da 0.99 cobra 1.00; una que da 1.01 cobra 1.01.

**04 🟢 `@JsExport` de una función nueva.** El tramo siguiente.
- Firma: `@JsExport fun sharesToNextTier(monthlyShares: Int): Int` en `jsMain` y `wasmJsMain`
- Casos: 5 000 → 5 000; 50 000 → 50 000; 200 000 → 0. Mira el `.d.ts` generado y copia la firma.

**05 🟢 `jsTypeOf`.** Lo que ve JavaScript.
- Firma: una prueba en `jsTest` con `jsTypeOf` de `Int`, `Long`, `Double`, `String`, `Boolean` y una `List`
- Casos: anota cada resultado (el `Long` es un `object`, medido); comenta qué cuesta.

**06 🟢 🎤 ¿Qué cuesta un `Long` en JS?** Medirlo.
- Firma: sumar 10 000 000 de números como `Int` y como `Long` en `jsTest`, midiendo con `Date.now()`
- Casos: anota los dos tiempos. Responde: en Kotlin/JS (target ES5) el `Long` se emula con un objeto de dos enteros de 32
  bits; en la frontera conviene `Int`, `Double` o texto. Mira en las notas de 2.5 qué cambia con el target ES2020.

**07 🟢 `external` de una API del navegador.** `Math`.
- Firma: `external object Math { fun round(x: Double): Double }` en `jsMain` (o el equivalente con `js()` en Wasm)
- Casos: `Math.round(2.5)` da 3 en los dos; comenta en qué se diferencia del redondeo HALF_EVEN de `Cents`.

**08 🟢 `dynamic` y un error de nombre.** Medirlo.
- Firma: con `readDynamic`, lee `price` y `prise` de un objeto de JS
- Casos: el bueno da el precio; el mal escrito da `undefined` sin error de compilación.

**09 🟢 Formatear dinero con `Intl`.** Otro *locale*.
- Firma: `@JsExport fun formatEur(cents: Int): String` con `de-DE`
- Casos: `123456` → `1.234,56 €` (con el espacio que use el motor: cópialo); corre en JS y Wasm.

**10 🟢 El tamaño de la salida.** `bundleSizes`.
- Firma: corre `./gradlew -p 11-multiplatform :web:bundleSizes`
- Casos: anota la tabla (medido al escribir la lección: JS 44 KiB, la mayor parte la stdlib; Wasm 56 KiB, 48 KiB el
  `.wasm`); explica de dónde sale cada archivo.

**11 🟢 Una prueba que corre solo en JS.** `jsTest`.
- Firma: una prueba en `jsTest` que use `js("typeof window")` para saber si corre en Node o en un navegador
- Casos: en Node da `"undefined"`; comenta cómo correrla en un navegador (`browser()` en el build).

**12 🟢 Las definiciones de TypeScript.** `generateTypeScriptDefinitions`.
- Firma: abre el `.d.ts` generado para JS y Wasm
- Casos: copia la firma de `commissionCents` de los dos; ¿qué tipo tiene en TypeScript un `Int`?

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo llamas a una librería de npm desde Kotlin?** Una dependencia real.
- Firma: agrega una librería pequeña de npm (pide la versión) con `implementation(npm("…", "…"))` y declárala con
  `@JsModule` + `external`
- Casos: una prueba en `jsTest` que la usa. Responde: `npm(...)` en Gradle, `@JsModule` para el módulo, `external` para
  los tipos (a mano o con Dukat/`karakum`), y el *lockfile* en `kotlin-js-store`.

**14 🟡 Lo que `@JsExport` no exporta.** Medirlo.
- Firma: intenta exportar una función que recibe `Cents`, una con genéricos y una `suspend`
- Casos: copia el error o el aviso de cada una; diseña la versión exportable (con `Int`, `String` y `Promise`).

**15 🟡 Una clase exportada.** Estado en JS.
- Firma: `@JsExport class FeeCalculator(monthlyShares: Int) { fun fee(priceCents: Int, quantity: Int): Int }`
- Casos: desde Kotlin se usa normal; en el `.d.ts` aparece como clase. ¿Funciona igual en Wasm? Anótalo.

**16 🟡 `suspend` hacia JS.** Una `Promise`.
- Firma: `@JsExport fun quoteAsync(symbol: String): Promise<Int>` con `GlobalScope.promise { … }` (kotlinx-coroutines en
  `jsMain`, pide la versión de la sección)
- Casos: la prueba espera la promesa con `await()`; un símbolo desconocido la rechaza.

**17 🟡 La frontera de Wasm.** `JsAny` y `JsString`.
- Firma: en `wasmJsMain`, una función que recibe un `JsAny` y lee una propiedad con una función `js(...)`
- Casos: un objeto con la propiedad la devuelve; sin ella, `null`. Compara con `dynamic` de JS.

**18 🟡 Llamar a Kotlin desde JavaScript.** Una prueba en JS.
- Firma: un archivo `.mjs` que importa la librería compilada (`productionLibrary`) y llama a `commissionCents`, corrido
  con Node desde una tarea de Gradle (`Exec`)
- Casos: imprime 501 para `(10012, 50, 2000)`; la tarea falla si el resultado no coincide.

**19 🟡 Eliminación de código muerto.** Medir.
- Firma: agrega una función grande que nadie exporta y mide `bundleSizes` antes y después
- Casos: en producción no crece (la quitó el compilador); en desarrollo sí. Anota los números.

**20 🟡 🎤 ¿Dónde corre el código de la frontera?** Diseñar la API.
- Firma: una API exportada de tres funciones para una calculadora (`tiers()`, `fee(...)`, `explain(...)`) que use solo
  tipos simples, y un comentario con por qué
- Casos: pruebas en los dos targets. Responde por qué la API exportada se diseña aparte del dominio interno.

**21 🟡 El DOM.** Una página mínima.
- Firma: con `browser()` en el build, una función en `jsMain` que agrega una tabla de tramos al `document.body`
  (`kotlinx.browser.document`)
- Casos: corre con `jsBrowserDevelopmentRun` y anota qué ves; una prueba en el navegador si tienes Chrome headless.

**22 🟡 Números en el borde.** `Int` que desborda.
- Firma: `commissionCents` con un precio y una cantidad cuyo producto no entra en `Int`
- Casos: decide (lanzar o devolver un `Double`) y pruébalo en JS y Wasm; comenta por qué JS no avisa del desborde de un
  `number` igual que Kotlin.

**23 🟡 Fechas en el navegador.** `kotlin.time.Instant`.
- Firma: una función común que formatee la hora de una operación en ISO con `kotlin.time`
- Casos: el mismo texto en JS y Wasm; comenta qué haría falta para la hora local (kotlinx-datetime y la base de zonas,
  ver `shared`).

**24 🟡 Un Web Worker.** El cálculo fuera del hilo principal.
- Firma: un worker en `jsMain` que calcula 100 000 comisiones y devuelve el total por `postMessage`
- Casos: la página no se congela (mídelo con un contador que sigue avanzando); anota cómo se empaqueta el worker.

**25 🟡 `js()` en Wasm.** Las reglas.
- Firma: tres funciones con `js(...)` en `wasmJsMain`: una que devuelve `String`, una `Boolean` y una que intenta
  devolver una `List`
- Casos: las dos primeras compilan; copia el error de la tercera.

**26 🟡 Probar en los dos targets lo que difiere.** `Double.toString`.
- Firma: una prueba común con `1.0.toString()` (de `:kmp`, la JVM escribe `1.0` y JS `1`)
- Casos: anota qué escribe Wasm; arma una función de formato propia que dé lo mismo en los dos.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Kotlin/JS frente a TypeScript.** ¿Cuándo vale?
- Firma: la misma calculadora de comisiones escrita en TypeScript (un archivo `.ts` o `.mjs`) y en Kotlin/JS, con las
  mismas pruebas
- Casos: los mismos resultados; compara tamaño y tiempo de compilación. Responde: Kotlin en la web conviene cuando se
  comparte lógica con la JVM o el móvil; para una web sola, TypeScript suele ser más directo.

**28 🟠 Una librería npm publicable.** `binaries.library()` y `package.json`.
- Firma: genera el paquete npm de `web` (`jsProductionLibraryDistribution`) y consúmelo desde un proyecto de Node aparte
- Casos: `import { commissionCents } from "…"` funciona; anota el `package.json` generado.

**29 🟠 El motor de comisiones con historial.** Tramos por mes.
- Firma: `fun monthlyStatement(trades: List<Pair<Int, Int>>): List<Int>` que recalcula el tramo a medida que crece el
  volumen del mes
- Casos: la operación que cruza 10 000 títulos cambia de tramo para la siguiente; mismos resultados en JS y Wasm.

**30 🟠 Rendimiento: JS frente a Wasm.** Medir con cuidado.
- Firma: calcular 1 000 000 de comisiones en `jsTest` y en `wasmJsTest` con calentamiento y tres repeticiones
- Casos: una tabla en un comentario; explica por qué Wasm gana en cálculo con enteros y qué cuesta cruzar la frontera.

**31 🟠 La frontera cuesta.** Muchas llamadas pequeñas.
- Firma: desde JS, llamar 100 000 veces a `commissionCents` frente a una sola llamada que recibe un arreglo
- Casos: mide las dos en Wasm y en JS; explica la diferencia.

**32 🟠 Compose en la web.** El tablero de `composemp`.
- Firma: compara el tamaño de la salida de `composemp` en Wasm (medido: ~10 MiB, 7 MiB de Skiko) con la de `web`
- Casos: una tabla; explica cuándo conviene Compose en el navegador y cuándo una UI HTML.

**33 🟠 🎤 ¿Qué navegadores soporta?** Wasm GC.
- Firma: un comentario con las versiones mínimas de navegador que pide Wasm GC (de la documentación oficial) y una
  página que detecta si el navegador lo soporta antes de cargar el `.wasm` (y si no, carga la versión JS)
- Casos: en un navegador actual carga Wasm; forzando el "no", carga JS.

**34 🟠 Exportar un `enum` y una `data class`.** Lo que llega a JS.
- Firma: `@JsExport enum class Tier` y `@JsExport data class Quote(val symbol: String, val priceCents: Int)`
- Casos: desde una prueba en `jsTest`, mira cómo se ven en JS (propiedades, `copy`, `equals`); anota qué cambia en Wasm.

**35 🟠 Errores que cruzan.** Excepciones hacia JS.
- Firma: `commissionCents` con volumen negativo, llamada desde el `.mjs` del 18
- Casos: JavaScript recibe un error; anota su tipo y mensaje en JS y en Wasm.

**36 🟠 Minificar.** Webpack en producción.
- Firma: un ejecutable de navegador (`browser()` + `binaries.executable()`) y `jsBrowserProductionWebpack`
- Casos: compara el tamaño minificado con el de `bundleSizes`; anota qué hace el minificador con los nombres exportados.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Una calculadora completa en la página.** Formulario y resultado.
- Firma: una página (HTML + Kotlin/JS o Wasm) con precio, cantidad y volumen del mes, que muestra la comisión y el tramo
- Casos: pruebas en el navegador (Chrome headless) que llenan el formulario y leen el resultado.

**38 🔴 El mismo motor, tres salidas.** JVM, JS y Wasm.
- Firma: mueve el motor a un módulo con `jvm()` además de `js` y `wasmJs`, y pruébalo en los tres
- Casos: los mismos resultados; una tabla de tiempo de compilación por target.

**39 🔴 Interoperar con una librería grande.** Un gráfico.
- Firma: una librería de gráficos de npm (pide la versión) declarada con `external` y usada para dibujar el precio de un
  ticker
- Casos: la página muestra el gráfico; anota qué partes de la API tuviste que declarar y cuáles dejaste como `dynamic`.

**40 🔴 Wasm fuera del navegador.** WASI.
- Firma: un target `wasmWasi` con el motor de comisiones y Node como *runtime* (o Wasmtime)
- Casos: las pruebas corren en `wasmWasiNodeTest`; explica qué no existe en WASI (DOM, `js()`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Calculadora de comisiones en el navegador.** El mismo motor compilado a JS y a Wasm, con una API `@JsExport`.
- Firma: el motor completo en `commonMain` (tramos, mínimo, historial del mes) con una API exportada pensada para JS
  (solo tipos simples), en `jsMain` y `wasmJsMain`
- **Se verifica con:** pruebas que corren en los dos targets (`:web:allTests`), una prueba en JavaScript que llama a la
  API exportada (un `.mjs` corrido con Node desde Gradle) y una tabla con el tamaño del bundle de cada uno.

[↑ Volver al índice](#índice)
