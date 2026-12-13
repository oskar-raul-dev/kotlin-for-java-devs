# 01 · `livecoding` — Simulacros en Kotlin

<!-- toc -->
## Índice

- [01 · `livecoding` — Simulacros en Kotlin](#01--livecoding--simulacros-en-kotlin)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué se evalúa en vivo](#1-qué-se-evalúa-en-vivo)
    - [2. Un esqueleto que sirve para casi todo](#2-un-esqueleto-que-sirve-para-casi-todo)
    - [3. La stdlib como pizarra corta (y su límite)](#3-la-stdlib-como-pizarra-corta-y-su-límite)
    - [4. Colas y montículos](#4-colas-y-montículos)
    - [5. Desborde y dinero](#5-desborde-y-dinero)
    - [6. Multiconjuntos: emparejar uno a uno](#6-multiconjuntos-emparejar-uno-a-uno)
    - [7. `!!` en vivo](#7--en-vivo)
    - [8. Practicar como se juega](#8-practicar-como-se-juega)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `25-interview` · **Paquete:** `dev.raul.oskar.learning.kotlin.livecoding` · **Caso:** Ambos (ticks del Mercado, conciliación del Banco)
**Enlaces:** [temario](../../Temario.md#25--livecoding--simulacros-en-kotlin) · [ejercicios](../../../25-interview/src/main/kotlin/dev/raul/oskar/learning/kotlin/livecoding/Exercises.md) · [código](../../../25-interview/src/main/kotlin/dev/raul/oskar/learning/kotlin/livecoding/) · [pruebas](../../../25-interview/src/test/kotlin/dev/raul/oskar/learning/kotlin/livecoding/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A resolver problemas en vivo en Kotlin con soltura, en el tiempo de una entrevista técnica: estructurar la respuesta,
cubrir los casos borde, elegir la herramienta de la stdlib que acorta la pizarra sin esconder el razonamiento, y
explicar en voz alta. Tres problemas resueltos de los casos (ventana de precios, top por volumen, conciliación) son el
modelo; los 40 ejercicios son la práctica.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué se evalúa en vivo

Un problema en vivo no es un examen de respuesta única: se mira **cómo** se llega. La lección lo convierte en una
rúbrica (`rubric`, `score`): entender el problema (repetirlo y preguntar los bordes), una solución correcta, los casos
borde, Kotlin legible, la complejidad dicha y la narración. El tiempo cuenta: `Attempt` registra cuánto tardó y
`score` resta si se pasó de los 35 minutos (prueba `the rubric scores an attempt and penalizes running over time`).
Lo que más se nota, según el temario: olvidar los bordes (vacío, un elemento, empates, desborde) y callarse mientras se
escribe.

[↑ Volver al índice](#índice)

### 2. Un esqueleto que sirve para casi todo

1. **Repetir** el problema con un ejemplo chico y **preguntar**: ¿qué pasa con la lista vacía? ¿hay empates? ¿el orden
   del resultado importa? ¿los montos pueden tener escala distinta?
2. **La versión directa primero**, con su complejidad. En `PriceWindows.kt`, `widestRangeNaive` es `windowed(k)` + máximo
   y mínimo por ventana, O(n·k): se escribe en un minuto y sirve de **referencia** para probar la buena.
3. **Mejorar** si hace falta, diciendo qué cambia: `widestRange` usa dos colas monótonas y baja a O(n).
4. **Probar** con el ejemplo, los bordes y la referencia: `the fast version agrees with the naive one on random feeds`
   compara las dos en 200 casos al azar con semilla. En una entrevista basta con dos o tres casos escritos a mano; en
   la práctica, la comparación contra la versión directa es la red que atrapa los errores de índice.

[↑ Volver al índice](#índice)

### 3. La stdlib como pizarra corta (y su límite)

Lo que en Java eran diez líneas, en Kotlin es una función con nombre:

| Java 21 | Kotlin | En la lección |
|---|---|---|
| `Map<K, List<V>>` con `computeIfAbsent` | `groupBy`, `groupingBy { }.fold`, `getOrPut` | `volumes`, `reconcile` |
| `for (int i = 0; …)` | `withIndex()`, `indices`, `windowed` | `widestRange`, `widestRangeNaive` |
| `Deque`, `PriorityQueue` | `ArrayDeque` de Kotlin, `PriorityQueue` de `java.util` | `widestRange`, `topMoversHeap` |
| `Comparator.comparing(…).reversed().thenComparing(…)` | `compareByDescending { }.thenBy { }` | `byVolumeDesc` |
| `record` | `data class` con nombres | `Volume`, `Reconciliation` |
| `if (x == null) throw …` | `require`, `requireNotNull`, `check` | todas las funciones |

El límite: una línea con cinco operadores encadenados es difícil de explicar y de depurar en vivo. La regla práctica
es una operación por línea con un nombre intermedio cuando el paso no es obvio. → [Colecciones][collections],
[Agrupar][grouping], [Partes de una colección][parts]

[↑ Volver al índice](#índice)

### 4. Colas y montículos

`ArrayDeque` de Kotlin es la cola de dos puntas para pilas, colas y ventanas (las colas monótonas de `widestRange`); un
`java.util.PriorityQueue` con un `Comparator` es el montículo. El truco del top-k: un montículo de tamaño k con el orden
**invertido**, para que arriba quede el peor del top y se descarte cuando llega uno mejor (`topMoversHeap`, O(m log k)).
Con pocos elementos, ordenar todo (`topMoversSorted`) es igual de bueno y más claro: se dice y se elige lo claro, salvo
que pidan lo otro (prueba `top movers by volume with alphabetical ties - heap equals sort`). →
[`ArrayDeque`][arraydeque], [`PriorityQueue`][pq]

[↑ Volver al índice](#índice)

### 5. Desborde y dinero

`Int` desborda igual que en Java y sin aviso: sumar dos cantidades de `Int.MAX_VALUE` da un número negativo
(`volumeAsInt`, prueba `volume summed in Int overflows silently and Long does not`). Volúmenes y centavos van en
`Long`. Los montos son `BigDecimal` (o centavos en `Long`, `toCents`), nunca `Double`; y `BigDecimal.equals` compara la
escala (`10.0` no es `10.00`): `reconcile` normaliza con `stripTrailingZeros` antes de usar el monto como clave (prueba
`amounts with different scale are the same amount`).

[↑ Volver al índice](#índice)

### 6. Multiconjuntos: emparejar uno a uno

La conciliación no es una intersección de conjuntos: dos líneas de 25.00 el mismo día emparejan con dos movimientos,
no con uno. `reconcile` guarda los movimientos en colas por clave (`getOrPut { ArrayDeque() }`) y cada línea consume uno;
lo que queda en las colas no tiene pareja (prueba `reconciliation pairs each line with one movement …`). El resultado es
una `data class` con nombres (`matched`, `onlyInStatement`, `onlyInLedger`), no un `Triple`: el temario lo marca porque
un `Pair` con nombres pobres confunde al que lee.

[↑ Volver al índice](#índice)

### 7. `!!` en vivo

Usar `!!` para ir rápido deja una mala impresión y, peor, un error sin mensaje: la prueba `requireNotNull explains the
failure and !! does not` muestra que la `NullPointerException` de `!!` llega con mensaje `null`, mientras que
`requireNotNull(x) { "no existe la cuenta ACC-2" }` dice qué faltó. Se nota también en la revisión de PRs (lección
`prreview`). → [Excepciones][exceptions], [Null safety][null-safety]

[↑ Volver al índice](#índice)

### 8. Practicar como se juega

Kotlin tiene una guía oficial para programación competitiva (lectura de entrada, estructuras, rendimiento) que sirve
para calentar, y los Koans para soltar la sintaxis. El ⚡ propone el método: escribir primero el enunciado y las pruebas
de un problema en otro archivo, resolver después con cronómetro y narrando, y registrar el intento. →
[Competitive programming][competitive], [Kotlin Koans][koans], [Idioms][idioms]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 25-interview run -Plesson=livecoding
./gradlew -p 25-interview test --tests '*.livecoding.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `PriceWindows.kt`: el esqueleto completo (narración en los comentarios, versión directa, versión O(n)).
2. `TopMovers.kt`: ordenar frente a montículo, y el desborde de `Int`.
3. `Reconciliation.kt`: multiconjunto con `getOrPut` y una `data class` de resultado.
4. `Rubric.kt`: cómo se califica un intento.
5. `LivecodingTest.kt`: los bordes de cada problema y la comparación contra la referencia.
6. `Main.kt`: los tres problemas con datos inventados.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `PriceWindows.kt` | Ventana deslizante: directa O(n·k) y con colas monótonas O(n) | `widestRangeNaive`, `widestRange` | `LivecodingTest` (`widest range on the worked example`, `edge cases - empty, k larger than the list, k equal to one, ties`, `the fast version agrees with the naive one on random feeds`) |
| `TopMovers.kt` | Top-k con orden y con montículo; volumen en `Long` | `Volume`, `byVolumeDesc`, `volumes`, `topMoversSorted`, `topMoversHeap`, `volumeAsInt` | `LivecodingTest` (`top movers by volume with alphabetical ties - heap equals sort`, `volume summed in Int overflows silently and Long does not`) |
| `Reconciliation.kt` | Emparejar como multiconjunto, escala normalizada | `Reconciliation`, `reconcile` | `LivecodingTest` (`reconciliation pairs each line with one movement - repeated amounts are a multiset`, `amounts with different scale are the same amount`) |
| `Rubric.kt` | La rúbrica y el registro de un intento | `Criterion`, `rubric`, `Attempt`, `score` | `LivecodingTest` (`the rubric scores an attempt and penalizes running over time`) |
| `cases/` | Copias mínimas de los casos | `Tick`, `Order`, `LedgerMovement`, `StatementLine`, `money`, `toCents` | `LivecodingTest` (`requireNotNull explains the failure and !! does not`) |
| `Main.kt` | Los tres problemas juntos | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Colecciones][collections], [agrupar][grouping], [partes de una colección][parts] y [secuencias][sequences]
  (kotlinlang.org): las herramientas de la pizarra.
- [`ArrayDeque`][arraydeque] (API de la stdlib) y [`PriorityQueue`][pq] (Java 21).
- [Idioms][idioms] y [Coding conventions][conventions]: lo que se espera de un Kotlin legible.
- [Competitive programming][competitive] y [Kotlin Koans][koans]: práctica.

**Lecturas**

- [Guía de colecciones para quien viene de Java][j2k-collections] (kotlinlang.org): equivalencias directas.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 9 pruebas; 40 ejercicios más el ⚡ (6 🎤; B9, tanda 3); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[collections]: https://kotlinlang.org/docs/collections-overview.html
[grouping]: https://kotlinlang.org/docs/collection-grouping.html
[parts]: https://kotlinlang.org/docs/collection-parts.html
[sequences]: https://kotlinlang.org/docs/sequences.html
[arraydeque]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-array-deque/
[pq]: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html
[exceptions]: https://kotlinlang.org/docs/exceptions.html
[null-safety]: https://kotlinlang.org/docs/null-safety.html
[competitive]: https://kotlinlang.org/docs/competitive-programming.html
[koans]: https://kotlinlang.org/docs/koans.html
[idioms]: https://kotlinlang.org/docs/idioms.html
[conventions]: https://kotlinlang.org/docs/coding-conventions.html
[j2k-collections]: https://kotlinlang.org/docs/java-to-kotlin-collections-guide.html

[↑ Volver al índice](#índice)
