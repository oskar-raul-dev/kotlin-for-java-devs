# Chuleta Java → Kotlin

<!-- toc -->
## Índice

- [Chuleta Java → Kotlin](#chuleta-java--kotlin)
  - [Variables, tipos y control](#variables-tipos-y-control)
  - [Clases y visibilidad](#clases-y-visibilidad)
  - [Funciones y colecciones](#funciones-y-colecciones)
  - [Errores y recursos](#errores-y-recursos)
  - [Concurrencia](#concurrencia)
  - [Herramientas y biblioteca estándar](#herramientas-y-biblioteca-estándar)
  - [Fuentes](#fuentes)
<!-- /toc -->

Lo transversal en una página: la construcción de Java 21 a la izquierda, su forma en Kotlin al centro y la lección del
curso que la explica a la derecha. Es para consultar rápido; el porqué, las trampas y el código están en cada guía.
El temario completo está en [`Temario.md`](Temario.md), y los consejos de *Effective Java* revisados en Kotlin, en
[`EffectiveKotlin.md`](EffectiveKotlin.md).

**Cómo leerla:** `[2.2]` es la versión de Kotlin en la que esa construcción quedó estable (la base del curso es 2.4.21,
así que todo lo de la tabla compila). En la columna "En el curso", `01 · basics` es la lección `basics` de la sección
`01-language`, y `T · repl`, el tutorial `03-repl`.

---

[↑ Volver al índice](#índice)

## Variables, tipos y control

| Java | Kotlin | En el curso |
|---|---|---|
| `final var x = …` / `var x = …` | `val x = …` / `var x = …` | [01 · basics](lessons/01-language/01-basics.md) |
| `@Nullable String` | `String?` — `?.`, `?:`, `!!`, `let` | [01 · basics](lessons/01-language/01-basics.md), [01 · interop](lessons/01-language/15-interop.md) |
| `Optional<T>` | `T?` | [07 · idioms](lessons/07-design/01-idioms.md) |
| `x instanceof Foo f` | `x is Foo` (smart cast) / `x as? Foo` | [01 · control](lessons/01-language/02-control.md) |
| `switch` con patrones y `when` (21) | `when (x) { is Foo -> … }`; con guardas `is Foo if x.ok ->` `[2.2]` | [01 · control](lessons/01-language/02-control.md), [01 · kotlin2](lessons/01-language/16-kotlin2.md) |
| `cond ? a : b` | `if (cond) a else b` | [01 · control](lessons/01-language/02-control.md) |
| `for (;;)` | `for (i in 0..<n)` `[1.9]`, `for (i in n downTo 0 step 2)`, `repeat(n)` | [01 · control](lessons/01-language/02-control.md) |
| `Objects.equals(a, b)` | `a == b` (y `===` para la identidad) | [01 · basics](lessons/01-language/01-basics.md) |
| `String.format`, text blocks | Plantillas `"$x"`, raw strings `"""…"""`; `$$"…"` para un `$` literal `[2.2]` | [01 · strings](lessons/01-language/03-strings.md) |

---

[↑ Volver al índice](#índice)

## Clases y visibilidad

| Java | Kotlin | En el curso |
|---|---|---|
| Package-private por defecto | `public` por defecto; `internal` = visible en el módulo; no hay package-private | [01 · oop](lessons/01-language/04-oop.md) |
| `static` / clase utilitaria | Funciones de nivel superior, `object`, `companion object` | [01 · oop](lessons/01-language/04-oop.md), [01 · interop](lessons/01-language/15-interop.md) |
| Getters/setters | Propiedades (`val`, `var`, `get()`, `private set`) | [01 · oop](lessons/01-language/04-oop.md) |
| `record` / Lombok | `data class`; `@JvmRecord` si Java necesita un `record` | [01 · oop](lessons/01-language/04-oop.md) |
| `sealed interface … permits` (17) | `sealed interface` (con target 17+ lleva `PermittedSubclasses`) | [01 · oop](lessons/01-language/04-oop.md), [01 · interop](lessons/01-language/15-interop.md) |
| Builder | Parámetros por defecto + con nombre, o `apply { }` | [01 · functional](lessons/01-language/07-functional.md), [07 · gof](lessons/07-design/02-gof.md) |
| `Foo.class` | `Foo::class` (`KClass`) / `Foo::class.java` | [01 · interop](lessons/01-language/15-interop.md) |

---

[↑ Volver al índice](#índice)

## Funciones y colecciones

| Java | Kotlin | En el curso |
|---|---|---|
| Utilidades `StringUtils.x(s)` | Funciones de extensión `s.x()` | [01 · strings](lessons/01-language/03-strings.md) |
| `Function`, `Supplier`, `Consumer` | `(A) -> B`, `() -> T`, `(T) -> Unit` | [01 · functional](lessons/01-language/07-functional.md) |
| Streams + Collectors | Operaciones directas en colecciones / `Sequence` | [01 · collections](lessons/01-language/06-collections.md), [01 · functional](lessons/01-language/07-functional.md) |

---

[↑ Volver al índice](#índice)

## Errores y recursos

| Java | Kotlin | En el curso |
|---|---|---|
| `try-with-resources` | `use { }` | [01 · io](lessons/01-language/05-io.md) |
| `throws` | Nada (o `@Throws` para Java) | [01 · exceptions](lessons/01-language/10-exceptions.md), [01 · interop](lessons/01-language/15-interop.md) |

---

[↑ Volver al índice](#índice)

## Concurrencia

| Java | Kotlin | En el curso |
|---|---|---|
| `CompletableFuture`, ejecutores | Corrutinas: `suspend`, `launch`/`async`, structured concurrency | [02 · fundamentals](lessons/02-coroutines/01-fundamentals.md) |
| Hilos virtuales (21) | Corrutinas, o hilos virtuales desde Kotlin | [02 · loom](lessons/02-coroutines/10-loom.md) |

---

[↑ Volver al índice](#índice)

## Herramientas y biblioteca estándar

| Java | Kotlin | En el curso |
|---|---|---|
| `jshell`, `java Script.java` | Scripts `.main.kts` (el REPL de `kotlinc` no arranca en 2.4) | [T · repl](../tutorials/03-repl/README.md) |
| `UUID.randomUUID()`, `Instant.now()` | Igual desde Kotlin; o `Uuid.random()` `[2.4]` y `Clock.System.now()` `[2.3]` de la stdlib | [01 · kotlin2](lessons/01-language/16-kotlin2.md) |

---

[↑ Volver al índice](#índice)

## Fuentes

- [Comparison to Java][comparison] — kotlinlang.org: lo que Kotlin resuelve de Java, lo que Java tiene y Kotlin no,
  y lo que Kotlin tiene y Java no.
- Las guías de migración de kotlinlang.org, con ejemplos lado a lado: [nulabilidad][nullability],
  [colecciones][collections] y [cadenas][strings].
- [Idioms][idioms] — kotlinlang.org: las formas habituales de cada construcción.

[comparison]: https://kotlinlang.org/docs/comparison-to-java.html
[nullability]: https://kotlinlang.org/docs/java-to-kotlin-nullability-guide.html
[collections]: https://kotlinlang.org/docs/java-to-kotlin-collections-guide.html
[strings]: https://kotlinlang.org/docs/java-to-kotlin-idioms-strings.html
[idioms]: https://kotlinlang.org/docs/idioms.html

[↑ Volver al índice](#índice)
