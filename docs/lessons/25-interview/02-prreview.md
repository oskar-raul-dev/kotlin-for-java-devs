# 02 · `prreview` — Leer un PR: `!!`, `lateinit` abusado, scope functions anidadas, `data class` mutables, `runCatching`

<!-- toc -->
## Índice

- [02 · `prreview` — Leer un PR: `!!`, `lateinit` abusado, scope functions anidadas, `data class` mutables, `runCatching`](#02--prreview--leer-un-pr--lateinit-abusado-scope-functions-anidadas-data-class-mutables-runcatching)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué se mira primero](#1-qué-se-mira-primero)
    - [2. Un comentario que se puede accionar](#2-un-comentario-que-se-puede-accionar)
    - [3. `runCatching` y la cancelación (el PR 01 resuelto)](#3-runcatching-y-la-cancelación-el-pr-01-resuelto)
    - [4. `!!`: decidir la nulabilidad](#4--decidir-la-nulabilidad)
    - [5. `lateinit` abusado](#5-lateinit-abusado)
    - [6. Scope functions anidadas](#6-scope-functions-anidadas)
    - [7. `data class` con `var` como clave](#7-data-class-con-var-como-clave)
    - [8. Entidades JPA como `data class`](#8-entidades-jpa-como-data-class)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `25-interview` · **Paquete:** `dev.raul.oskar.learning.kotlin.prreview` · **Caso:** Ambos (`TransferService` y tasas del Banco, velas del Mercado)
**Enlaces:** [temario](../../Temario.md#25--prreview--leer-un-pr--lateinit-abusado-scope-functions-anidadas-data-class-mutables-runcatching) · [ejercicios](../../../25-interview/src/main/kotlin/dev/raul/oskar/learning/kotlin/prreview/Exercises.md) · [código](../../../25-interview/src/main/kotlin/dev/raul/oskar/learning/kotlin/prreview/) · [PRs](../../../25-interview/src/main/resources/prreview/) · [pruebas](../../../25-interview/src/test/kotlin/dev/raul/oskar/learning/kotlin/prreview/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A revisar un PR de Kotlin como lo haría alguien con experiencia: encontrar lo que cambia el comportamiento (`!!`,
`lateinit` que puede no asignarse, `data class` mutables como claves, `runCatching` que se traga la cancelación),
escribir comentarios que dicen el riesgo concreto, y demostrarlo con una prueba que falla mientras el error siga. Seis
PRs con errores sembrados son el material; el PR 01 está resuelto y comentado.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué se mira primero

Una revisión útil va de lo grave a lo cosmético: **comportamiento** (nulabilidad, errores tragados, concurrencia,
mutabilidad compartida), después **diseño** (responsabilidades, API pública, estado), y al final **estilo** (nombres,
formato; eso lo hace mejor una herramienta, `08 · quality`). El temario lo marca como trampa: comentar espacios y no
ver el error. Por eso `Severity` ordena `BLOCKER`, `MAJOR`, `MINOR`, `NIT`, y la prueba `the review comments of PR 01 are
anchored to its code and blockers come first` exige ese orden. → [Coding conventions][conventions]

[↑ Volver al índice](#índice)

### 2. Un comentario que se puede accionar

"No uses `runCatching`" es una regla; "esto se traga la `CancellationException` y el bucle sigue llamando al proveedor
después de cancelar" es un riesgo. Un buen comentario dice **dónde** (anclado a una línea), **qué puede pasar** y **qué
se pide**, y si puede, trae el código sugerido. `ReviewComment(anchor, severity, risk, request)` es esa forma; el ancla
debe existir en las líneas agregadas del diff (`PullRequest.adds`). Las etiquetas de [Conventional Comments][cc]
(*issue*, *suggestion*, *nitpick*, *question*) son una convención extendida para lo mismo.

[↑ Volver al índice](#índice)

### 3. `runCatching` y la cancelación (el PR 01 resuelto)

En una corrutina, la cancelación viaja como una `CancellationException` que lanzan los puntos de suspensión (`delay`,
`await`, la llamada `suspend` al proveedor). `runCatching` atrapa `Throwable`, así que **se la traga**. En el PR 01,
`RatePollerAsSubmitted.poll` mete `delay` dentro del `runCatching`: al cancelar el job, cada `delay` lanza al instante,
`runCatching` lo convierte en `null` y el bucle sigue. La prueba `the code as submitted keeps calling after cancellation -
the seeded bug` cuenta las 1000 llamadas que se hacen sin pausa después de cancelar; `cancelling the poller stops it - the
fix passes` muestra que `RatePoller` (que atrapa solo `FxUnavailable` y deja el `delay` afuera) se detiene. Lo mismo pasa
con `latestOrNull`: un llamador cancelado recibe `null` y sigue ejecutando código (prueba `latestOrNull in a cancelled
coroutine …`). Si de verdad hay que atrapar todo, se relanza la cancelación (`runCatchingCancellable`); la librería no
trae esa función, y su *issue* explica por qué es delicado. → [Cancelación][cancellation], [Excepciones en
corrutinas][coroutine-exceptions], [`runCatching`][runcatching], [kotlinx.coroutines #1814][issue-1814]

El patrón de la prueba es el del ⚡: la misma verificación (`callsAfterCancel`) corre sobre el código tal como llegó (y
demuestra el error) y sobre la corrección (y pasa). Una prueba feliz, sin cancelar, pasa con las dos: por eso el error
se escapa.

[↑ Volver al índice](#índice)

### 4. `!!`: decidir la nulabilidad

El PR 02 encadena `customer!!.mainAccountId!!` y `account!!.balance!!`. Cada `!!` es una decisión postergada: ¿ese
`null` es un caso normal (se responde con `?:`, `?.let`) o un dato corrupto (se falla con `requireNotNull`/`checkNotNull`
y un mensaje)? La `NullPointerException` de `!!` no dice qué faltaba. El PR además borra el `?: return "cliente
desconocido"` que existía: un cambio de comportamiento escondido en un "refactor". → [Null safety][null-safety],
[Nulabilidad para quien viene de Java][j2k-null]

[↑ Volver al índice](#índice)

### 5. `lateinit` abusado

`lateinit` sirve cuando un ciclo de vida asigna el valor antes del primer uso y no hay constructor que pueda hacerlo
(inyección por *setter*, `@BeforeTest`, `onCreate` en Android). En el PR 03 está en todo, incluso en un valor que
**puede no asignarse nunca** (`feePolicy` si las comisiones están apagadas): el error de diseño aparece como
`UninitializedPropertyAccessException` en tiempo de ejecución, lejos de la causa. `LateinitFeeConfig` lo reproduce y
`FeeConfig` muestra la corrección: un valor opcional es `T?` y se decide al construir (prueba `lateinit that may never be
set fails at runtime far from the cause`). Si hace falta preguntar `::x.isInitialized`, la propiedad debía ser nullable.
→ [Propiedades: `lateinit`][properties]

[↑ Volver al índice](#índice)

### 6. Scope functions anidadas

`let`, `run`, `apply`, `also` y `with` son útiles de a una; anidadas, cada nivel cambia qué es `this` e `it` y el
lector tiene que llevar la cuenta. El PR 04 arma una vela con cinco niveles (`?.let { apply { also { let { run { …`). La
regla de la [documentación oficial][scope] es no abusar del encadenamiento y preferir variables con nombre cuando el
contexto cambia; la corrección (ejercicio 14) baja a un nivel. El mismo PR guarda dinero en `Double`
(`0.0.toBigDecimal()`) y una `Candle` mutable: dos comentarios más.

[↑ Volver al índice](#índice)

### 7. `data class` con `var` como clave

El `hashCode` de una `data class` sale de sus propiedades. Si una propiedad es `var` y cambia mientras el objeto está en
un `HashSet` o es clave de un `HashMap`, el objeto queda en el "cajón" equivocado: `contains` dice que no está, pero
sigue ocupando lugar. En el PR 05, `onMovement` cambia `lastBalance` **antes** de preguntar si ya se notificó: cada
movimiento manda otra notificación y el set crece. `MutableAccountRef` lo reproduce y `AccountKey` (inmutable, solo el
id) lo corrige (prueba `a data class with var disappears from a HashSet when a field changes`). → [Data classes][data],
[Igualdad][equality]

[↑ Volver al índice](#índice)

### 8. Entidades JPA como `data class`

El PR 06 declara las entidades como `data class`: el `toString` y el `hashCode` generados recorren todas las
propiedades, incluida la colección perezosa (`postings`), lo que dispara cargas o `LazyInitializationException`; y el
`hashCode` cambia cuando Hibernate asigna el `id`. La lección `04 · jpa` explica la forma correcta (clase normal,
`equals` por id, plugins `jpa` y `allopen`). En una revisión basta reconocerlo y citar el riesgo.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 25-interview run -Plesson=prreview
./gradlew -p 25-interview test --tests '*.prreview.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. Los diffs de `src/main/resources/prreview/` (`pr01` … `pr06`): léelos como en una revisión, antes de mirar nada más,
   y anota lo que marcarías.
2. `Pr01.kt`: el código del PR 01 tal como llegó, la corrección y `pr01Review`.
3. `PrReviewTest.kt`: la prueba de cancelación sobre las dos versiones y las otras trampas.
4. `PullRequests.kt` y `Traps.kt`: el arnés para leer diffs y las trampas reducidas.
5. `Main.kt`: los seis PRs y la revisión del PR 01 con sus anclas verificadas.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `prreview/*.diff`, `index.txt` | Seis PRs con errores sembrados | — | `PrReviewTest` (`every PR in the index loads …`, `each PR carries the problem it was seeded with`) |
| `PullRequests.kt` | Leer un diff y anclar comentarios | `PullRequest`, `adds`, `Severity`, `ReviewComment`, `pullRequestNames`, `loadPullRequest`, `allPullRequests` | `PrReviewTest` (`every PR in the index loads with a title, files and added lines`) |
| `Pr01.kt` | El PR 01 tal como llegó, la corrección y su revisión | `FxClient`, `FxUnavailable`, `Poller`, `RatePollerAsSubmitted`, `RatePoller`, `runCatchingCancellable`, `pr01Review` | `PrReviewTest` (`the review comments of PR 01 are anchored …`, `cancelling the poller stops it - the fix passes`, `the code as submitted keeps calling after cancellation - the seeded bug`, `latestOrNull in a cancelled coroutine …`, `the fixed poller survives a failing provider and keeps the pause`, `runCatchingCancellable rethrows cancellation and wraps the rest`) |
| `Traps.kt` | `data class` mutable como clave y `lateinit` opcional, con sus correcciones | `MutableAccountRef`, `AccountKey`, `LateinitFeeConfig`, `FeeConfig` | `PrReviewTest` (`a data class with var disappears from a HashSet when a field changes`, `lateinit that may never be set fails at runtime far from the cause`) |
| `Main.kt` | Los PRs y la revisión del PR 01 | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Coding conventions][conventions] y las [API guidelines][api-guidelines] (kotlinlang.org): la base de lo que se marca.
- [Null safety][null-safety], [propiedades y `lateinit`][properties], [scope functions][scope], [data classes][data] e
  [igualdad][equality].
- [Cancelación][cancellation] y [excepciones en corrutinas][coroutine-exceptions]; [`runCatching`][runcatching].

**Lecturas**

- [kotlinx.coroutines #1814][issue-1814] (GitHub): la discusión sobre un `runCatching` que no atrape la cancelación.
- [Conventional Comments][cc]: etiquetas para que un comentario de revisión diga qué tipo de pedido es.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código, 6 PRs de material (uno resuelto) y 10 pruebas; 40 ejercicios más el ⚡ (6 🎤; B9, tanda 3); 0
  resueltos en `practice/`.
- **Falta:** nada de esta lección.

[conventions]: https://kotlinlang.org/docs/coding-conventions.html
[api-guidelines]: https://kotlinlang.org/docs/api-guidelines-introduction.html
[null-safety]: https://kotlinlang.org/docs/null-safety.html
[j2k-null]: https://kotlinlang.org/docs/java-to-kotlin-nullability-guide.html
[properties]: https://kotlinlang.org/docs/properties.html
[scope]: https://kotlinlang.org/docs/scope-functions.html
[data]: https://kotlinlang.org/docs/data-classes.html
[equality]: https://kotlinlang.org/docs/equality.html
[cancellation]: https://kotlinlang.org/docs/cancellation-and-timeouts.html
[coroutine-exceptions]: https://kotlinlang.org/docs/exception-handling.html
[runcatching]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/run-catching.html
[issue-1814]: https://github.com/Kotlin/kotlinx.coroutines/issues/1814
[cc]: https://conventionalcomments.org/

[↑ Volver al índice](#índice)
