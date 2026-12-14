# Plan de cierre del curso

<!-- toc -->
## Índice

- [Plan de cierre del curso](#plan-de-cierre-del-curso)
  - [Decisiones](#decisiones)
  - [Fuera de este plan](#fuera-de-este-plan)
  - [Fase C1 · Base a Kotlin 2.5](#fase-c1--base-a-kotlin-25)
  - [Fase C2 · Soluciones (rama `solutions`)](#fase-c2--soluciones-rama-solutions)
  - [Cómo arrancar la sesión nueva](#cómo-arrancar-la-sesión-nueva)
<!-- /toc -->

Lo que falta para cerrar el curso después de la fase B (completa el 13 de diciembre de 2026), con las decisiones del
usuario del 14 de diciembre de 2026 y las tandas para ejecutarlo en una sesión nueva. La propuesta de las secciones
14 a 19 ([`Propuesta-14-19.md`](Propuesta-14-19.md)) **no** entra en este plan: sigue sin aprobar.

El avance de cada tanda se marca en [`CHECKLIST.md`](../CHECKLIST.md#fase-c--cierre-del-curso); las decisiones
quedan también en [`Decisions.md`](Decisions.md) (36 a 38).

---

[↑ Volver al índice](#índice)

## Decisiones

| # | Decisión | Por qué |
|---|---|---|
| 1 | **Fase C1: la base sube a Kotlin 2.5**, siempre que la línea 2.5 siga estable al empezar la sesión (2.5.0 es estable desde el 2 de diciembre de 2026). Se fija el último parche 2.5.x medido ese día | El curso enseña "la última Kotlin estable" (decisión 4); 2.4.21 se queda atrás |
| 2 | **C1 va primero y C2 después**: las soluciones se escriben ya sobre 2.5 | Así no hay que portar 3500 soluciones después |
| 3 | **Fase C2: Claude escribe todas las soluciones**: los ejercicios de cada lección, sus ⚡, los ejercicios de los tutoriales y los dos 🐉 | Pedido del usuario: el curso cierra con una referencia completa |
| 4 | **Las soluciones viven en la rama `solutions`**, nunca en `main`. `main` sigue sin soluciones (los `TODO("ejercicio NN")` y los 🐉 en rojo); en `solutions`, con la convención de siempre (`practice/ExNN<Name>.kt` y su prueba) | La práctica del usuario sigue limpia en `main` y puede comparar con `git diff main solutions` |
| 5 | **Lo móvil pendiente lo hace el usuario cuando estudie móvil**, fuera de este plan: que `12-android` use el dominio de `11 · shared` (hoy usa sus copias en `:cases`) y correr la prueba instrumentada de `12 · androidtesting` con una imagen de AVD completa | Lo quiere hacer él al llegar a esa ruta |
| 6 | **Cómo se trabaja** (lo mismo que en la fase B): tandas corridas, commit y tag por tanda **sin push**, push al final con confirmación; antes de cada commit, pruebas con PostgreSQL y MySQL arriba (0 SKIPPED) y el escaneo de referencias externas vacío; nunca se sube una versión sin preguntar; los tracks legacy no se suben nunca | Decisiones 2, 4 y el flujo de B2–B10 |

[↑ Volver al índice](#índice)

## Fuera de este plan

- **Las secciones 14 a 19** ([`Propuesta-14-19.md`](Propuesta-14-19.md)): pendientes de aprobar.
- **Lo móvil de la decisión 5**: integración `12-android` ↔ `11 · shared` y la prueba instrumentada en el emulador
  (`cd 12-android && ./gradlew :androidtesting:connectedDebugAndroidTest`, después de reinstalar la imagen
  android-36 del AVD `Medium_Phone_2` desde el SDK Manager).

[↑ Volver al índice](#índice)

## Fase C1 · Base a Kotlin 2.5

**Condición para empezar:** la última 2.5.x en Maven Central es estable (no `-Beta`/`-RC`). Si no lo fuera, C1 se
salta y C2 se escribe sobre 2.4.21.

| Tanda | Qué entrega | Cómo se verifica | Tag |
|---|---|---|---|
| C1.1 · Medir y confirmar | La lista de versiones compatibles con el último 2.5.x: Kotlin, KSP (KSP2 tiene versión propia), kctfork 0.16.0 (pide 2.5.0), kotlinx-serialization, kotlinx-coroutines, el plugin de Compose (igual a Kotlin), el Kotlin que trae AGP 9.5.3, Kotest, MockK, Arrow (y su plugin KSP), detekt (su compilador interno), Dokka, Ktor, SQLDelight, jOOQ. **Se le muestra al usuario y se espera su OK** (la única pausa de C1). También se decide qué pasa con `26-kotlin-next` (ver abajo) | La lista confirmada queda en `docs/Versions.md` | — |
| C1.2 · Secciones del composite | `01`–`10`, `13`, `25` en 2.5.x: cada `build.gradle.kts` (no hay padre común), los plugins (`kotlin-spring`, serialization, power-assert, allopen, noarg) y las librerías confirmadas. **El plugin FIR de `06 · compilerplugins` se rompe por diseño** (API interna): se adapta a 2.5 y se anota qué cambió en su guía | `./gradlew test` con las dos bases arriba: 773 pruebas o más, 0 SKIPPED, 0 fallas; `08-build/build-logic test`; `:packaging:verifyNative` | `c1-batch2` |
| C1.3 · Móvil y fuera del composite | `11-multiplatform` y `12-android` (plugin de Compose, KSP de Room y Hilt, Kotlin de AGP), los dos arneses de `27-dragons/` (solo la versión: sus pruebas siguen en rojo en `main`) | `cd 12-android && ./gradlew test`, `cd 11-multiplatform && ./gradlew test` (con iOS), los 🐉 compilan y fallan donde deben (16 de 18 y 8 de 8) | `c1-batch3` |
| C1.4 · Documentos | `docs/Versions.md`, README (versiones y "Estado actual"), `CLAUDE.md` (tabla de versiones y gotchas), las etiquetas `[2.5]` del temario y las guías que dicen "en 2.4" (como el REPL de `kotlinc`), `docs/JavaToKotlin.md`, `docs/LegacyKotlin.md` (la columna 2.5), `scripts/version-probes.sh`, una decisión nueva en `docs/Decisions.md`; Decisión 33 actualizada | `scripts/toc.py --check`, `scripts/check-guide-links.sh` sin rotos, escaneo vacío | `phase-c1` |

**`26-kotlin-next` después de C1** (se decide en C1.1; por defecto, la primera opción): (a) la sección se queda fuera
del composite y pasa a medir la siguiente versión (2.6) cuando haya una preview; mientras, su lección `kotlin25` queda
como historia de lo que trajo 2.5, con su build en la versión de la base; (b) entra al composite como una lección más
de la base.

[↑ Volver al índice](#índice)

## Fase C2 · Soluciones (rama `solutions`)

**Arranque:** `git switch -c solutions main` después de `phase-c1`. Todo C2 se commitea en esa rama; `main` no se
toca salvo para arreglar un error del curso que aparezca al resolver (un enunciado imposible, una prueba provista
mal): ese arreglo va primero a `main` en su propio commit y luego se trae a `solutions` con `git merge main`.

**Reglas de cada solución:**

- La firma y los casos mínimos del enunciado; la solución en `<sección>/src/main/kotlin/.../<lección>/practice/ExNN<Name>.kt`
  y su prueba en el espejo de `src/test`. Si dos ejercicios definen el mismo nombre, cada uno en `object ExNN { … }`.
- El ⚡ es el ejercicio 41, con su criterio verificable del temario como prueba.
- Las respuestas de "Explica en un comentario" y de los 🎤 van como comentario en la prueba, junto al caso que lo
  demuestra.
- Los ejercicios que no se pueden probar en la JVM (la app de iOS en Xcode, lo que pide un emulador, una carga
  medida a mano) se resuelven igual y se verifican compilando; la guía de la lección dice cuáles son.
- Los tracks legacy se resuelven con **su** compilador (1.4, 1.6, 1.9), sin subir nada.
- Los 🐉 se resuelven sin tocar sus pruebas de verificación: en `solutions` quedan en verde.
- Los tutoriales: sus soluciones son comandos y scripts en `tutorials/0N-<nombre>/solutions/`, y su `check.sh` sigue
  pasando.

**Cómo se trabaja cada tanda:** como en la fase B, con un fork por lección en paralelo y la integración (documentos,
conteos, commit) a cargo de la sesión principal. Al cerrar cada tanda: las pruebas de la sección (con las bases
arriba), el escaneo vacío y su tag.

| Tanda | Qué resuelve | Ejercicios (aprox.) |
|---|---|---|
| C2.1 | `tutorials` (los cinco) | 72 |
| C2.2 | `01-language`: `basics`, `control`, `strings`, `oop` | 164 |
| C2.3 | `01-language`: `io`, `collections`, `functional`, `json` | 164 |
| C2.4 | `01-language`: `datetime`, `exceptions`, `generics`, `inline` | 164 |
| C2.5 | `01-language`: `interop`, `delegation`, `dsl`, `kotlin2` | 164 |
| C2.6 | `02-coroutines`: `fundamentals`, `cancellation`, `dispatchers`, `channels` | 164 |
| C2.7 | `02-coroutines`: `flow`, `hotflows`, `sync` | 123 |
| C2.8 | `02-coroutines`: `internals`, `testing`, `loom` | 123 |
| C2.9 | `03-reactive` (4 lecciones) | 164 |
| C2.10 | `04-data`: `jdbc`, `jpa`, `r2dbc` | 123 |
| C2.11 | `04-data`: `exposed`, `jooq`, `sqldelight` | 123 |
| C2.12 | `05-testing` (4) | 164 |
| C2.13 | `06-compiler` (4) | 164 |
| C2.14 | `07-design` (4) | 164 |
| C2.15 | `08-build` (4) | 164 |
| C2.16 | `09-spring` (4) | 164 |
| C2.17 | `10-ktor` (3) y `13-spring-api` (2) | 205 |
| C2.18 | `11-multiplatform` (4) | 164 |
| C2.19 | `12-android`: `android`, `compose`, `architecture`, `androiddata` | 164 |
| C2.20 | `12-android`: `di`, `background`, `androidtesting` | 123 |
| C2.21 | `20-legacy-kotlin14` (4) | 164 |
| C2.22 | `21-legacy-kotlin16` (3) y `22-legacy-kotlin19` (3) | 246 |
| C2.23 | `25-interview` (2) y `26-kotlin-next` (1) | 123 |
| C2.24 | 🐉 1 · mini `kotlinx.coroutines` | 18 pruebas en verde |
| C2.25 | 🐉 2 · producto full-stack | 8 pruebas en verde |
| C2.26 | Cierre: en `solutions`, el README cuenta las pruebas de `practice/`; en `main`, el checklist y la bitácora marcan C2 cerrada | `./gradlew test` en las dos ramas |

Tags: `c2-batchN` por tanda (en `solutions`) y `phase-c2` al cerrar. **Push al final, con confirmación:**
`git push origin main solutions --follow-tags` (la rama `solutions` queda pública, como el resto del repo).

[↑ Volver al índice](#índice)

## Cómo arrancar la sesión nueva

1. Leer este plan, `CLAUDE.md` y la sección [Fase C del checklist](../CHECKLIST.md#fase-c--cierre-del-curso).
2. Comprobar el punto de partida: `git status` limpio, `main` igual a `origin/main`, `./gradlew test` en verde con
   las dos bases arriba.
3. C1.1: medir la última 2.5.x y las versiones compatibles, y pedir el OK de la lista (con las opciones por defecto).
4. Correr C1.2 → C1.4 y C2.1 → C2.26 seguidas, marcando cada tanda en el checklist en el mismo commit.

[↑ Volver al índice](#índice)
