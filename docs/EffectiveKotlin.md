# Effective Kotlin para quien viene de *Effective Java*

<!-- toc -->
## Índice

- [Effective Kotlin para quien viene de *Effective Java*](#effective-kotlin-para-quien-viene-de-effective-java)
  - [Crear y destruir objetos](#crear-y-destruir-objetos)
  - [Métodos comunes a todos los objetos](#métodos-comunes-a-todos-los-objetos)
  - [Clases e interfaces](#clases-e-interfaces)
  - [Genéricos](#genéricos)
  - [Enums y anotaciones](#enums-y-anotaciones)
  - [Lambdas y streams](#lambdas-y-streams)
  - [Métodos](#métodos)
  - [Programación general](#programación-general)
  - [Excepciones](#excepciones)
  - [Concurrencia](#concurrencia)
  - [Serialización](#serialización)
  - [Fuentes](#fuentes)
<!-- /toc -->

Los consejos de *Effective Java* (Joshua Bloch, 3.ª edición) que un desarrollador Java ya aplica, revisados en Kotlin:
cuáles los resuelve el lenguaje, cuáles cambian de forma y cuáles siguen igual, con la lección de este curso que lo
muestra. Los temas se agrupan por capítulo del libro y se resumen con palabras propias (el número entre paréntesis es
el del ítem en esa edición, para buscarlo). La guía de estilo de referencia son las [Coding conventions][conventions],
los [idioms][idioms] y las [API guidelines][api] de kotlinlang.org; para libros con el mismo espíritu escritos para
Kotlin, *Effective Kotlin* (Marcin Moskała) sigue una estructura parecida.

**Cómo leerlo:** ✅ = el lenguaje lo resuelve (ya no hay que acordarse) · 🔁 = sigue valiendo, con otra forma · ⚠️ =
Kotlin agrega una trampa nueva. La columna "En el curso" enlaza la guía de la lección; el temario completo está en
[`Temario.md`](Temario.md) y la chuleta transversal en su sección [Chuleta Java → Kotlin](Temario.md#chuleta-java--kotlin).

[↑ Volver al índice](#índice)

## Crear y destruir objetos

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Fábricas estáticas en vez de constructores (1) | 🔁 Funciones de nivel superior o en el `companion object`; `operator fun invoke` si se quiere sintaxis de constructor | `Money.of(...)` normaliza la escala antes de construir | [`basics`](lessons/01-language/01-basics.md), [`oop`](lessons/01-language/04-oop.md) |
| *Builder* cuando hay muchos parámetros (2) | ✅ Parámetros con nombre y valores por defecto; `apply { }`; un DSL con receptor cuando la estructura es anidada | Un *builder* en Kotlin suele ser ruido; desde Java se recupera con `@JvmOverloads` | [`oop`](lessons/01-language/04-oop.md), [`dsl`](lessons/01-language/14-dsl.md), [`interop`](lessons/01-language/15-interop.md) |
| Singleton con `enum` o campo privado (3) | ✅ `object` | ⚠️ Un `object` con estado mutable es estado global compartido entre hilos | [`oop`](lessons/01-language/04-oop.md), [`prreview`](lessons/25-interview/02-prreview.md) |
| Clases utilitarias no instanciables (4) | ✅ Funciones de nivel superior o de extensión | Se ven desde Java como `ArchivoKt.funcion()` (o `@file:JvmName`) | [`interop`](lessons/01-language/15-interop.md), [`bytecode`](lessons/06-compiler/01-bytecode.md) |
| Inyectar dependencias en vez de fijarlas (5) | 🔁 Igual: por constructor primario; `lateinit` solo cuando el ciclo de vida lo exige | ⚠️ `lateinit` como "valor opcional" | [`boot`](lessons/09-spring/01-boot.md), [`prreview`](lessons/25-interview/02-prreview.md) |
| No crear objetos innecesarios; cuidado con el *autoboxing* (6) | 🔁 `Int` es primitivo salvo que sea nullable o genérico; `value class` envuelve sin costo… casi siempre | ⚠️ `Int?`, `List<Int>` y una `value class` usada como genérico o nullable sí se encajonan | [`basics`](lessons/01-language/01-basics.md), [`inline`](lessons/01-language/12-inline.md), [`bytecode`](lessons/06-compiler/01-bytecode.md) |
| Eliminar referencias obsoletas (7) y evitar finalizadores (8) | 🔁 Igual que en Java (la JVM es la misma) | Las corrutinas que quedan colgadas son la versión moderna de la fuga: concurrencia estructurada | [`fundamentals`](lessons/02-coroutines/01-fundamentals.md), [`cancellation`](lessons/02-coroutines/02-cancellation.md) |
| `try`-with-resources (9) | ✅ `use { }` (y `useLines`) | Funciona con cualquier `AutoCloseable`/`Closeable` | [`io`](lessons/01-language/05-io.md), [`jdbc`](lessons/04-data/01-jdbc.md) |

[↑ Volver al índice](#índice)

## Métodos comunes a todos los objetos

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Respetar el contrato de `equals` (10) y `hashCode` (11) | ✅ `data class` los genera desde el constructor primario; `==` llama a `equals` | ⚠️ Una `data class` con `var` como clave de un `HashSet`; ⚠️ entidades JPA no deben ser `data class`; ⚠️ `BigDecimal` compara la escala | [`oop`](lessons/01-language/04-oop.md), [`jpa`](lessons/04-data/02-jpa.md), [`prreview`](lessons/25-interview/02-prreview.md) |
| Sobrescribir siempre `toString` (12) | ✅ `data class` lo genera | ⚠️ Recorre todas las propiedades: colecciones perezosas o datos sensibles | [`oop`](lessons/01-language/04-oop.md), [`jpa`](lessons/04-data/02-jpa.md) |
| Cuidado con `clone` (13) | ✅ `copy(...)` de `data class` | Copia superficial: una lista mutable adentro se comparte | [`oop`](lessons/01-language/04-oop.md) |
| `Comparable` (14) | 🔁 `Comparable<T>` y `compareBy { }.thenBy { }`; operadores `<`, `>` sobre `compareTo` | `compareValuesBy` para implementar `compareTo` sin restas que desbordan | [`collections`](lessons/01-language/06-collections.md), [`livecoding`](lessons/25-interview/01-livecoding.md) |

[↑ Volver al índice](#índice)

## Clases e interfaces

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Minimizar la accesibilidad (15) | 🔁 `public` por defecto; `internal` = módulo; `private` de archivo; no hay *package-private* | Revisar qué queda público en una librería (modo *explicit API*) | [`oop`](lessons/01-language/04-oop.md), [`interop`](lessons/01-language/15-interop.md) |
| Accesores en vez de campos públicos (16) | ✅ Las propiedades ya son accesores | `@JvmField` solo cuando Java necesita el campo | [`oop`](lessons/01-language/04-oop.md), [`bytecode`](lessons/06-compiler/01-bytecode.md) |
| Minimizar la mutabilidad (17) | 🔁 `val` por defecto, colecciones de solo lectura, `copy` | ⚠️ `List` es una vista de solo lectura, no inmutable: quien tenga la `MutableList` puede cambiarla | [`collections`](lessons/01-language/06-collections.md), [`prreview`](lessons/25-interview/02-prreview.md) |
| Composición antes que herencia (18) | ✅ Clases `final` por defecto; delegación con `by` | ⚠️ Spring y JPA necesitan clases abiertas: plugins `allopen`/`kotlin-spring`/`jpa` | [`delegation`](lessons/01-language/13-delegation.md), [`compilerplugins`](lessons/06-compiler/04-compilerplugins.md) |
| Diseñar para herencia o prohibirla (19) | ✅ `open` explícito | Una clase `open` es un contrato público más | [`oop`](lessons/01-language/04-oop.md) |
| Interfaces antes que clases abstractas (20, 21) | 🔁 Interfaces con métodos por defecto; `fun interface` para lambdas | Desde Java se ven como métodos `default` de la interfaz (opción `-jvm-default` del compilador; revisar en código mezclado) | [`oop`](lessons/01-language/04-oop.md), [`interop`](lessons/01-language/15-interop.md) |
| Clases etiquetadas → jerarquías (23) | ✅ `sealed interface`/`sealed class` y `when` exhaustivo | El compilador avisa si falta un caso | [`oop`](lessons/01-language/04-oop.md), [`exceptions`](lessons/01-language/10-exceptions.md) |
| Clases anidadas estáticas antes que internas (24) | ✅ Anidada = estática por defecto; `inner` para capturar la instancia | — | [`oop`](lessons/01-language/04-oop.md) |

[↑ Volver al índice](#índice)

## Genéricos

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| No usar tipos crudos (26) y atender los avisos *unchecked* (27) | ✅ No hay tipos crudos; `reified` en funciones `inline` evita pasar `Class<T>` | ⚠️ El borrado de tipos sigue existiendo: `is List<String>` no compila | [`generics`](lessons/01-language/11-generics.md), [`inline`](lessons/01-language/12-inline.md) |
| Listas antes que arreglos (28) | 🔁 `List<T>`; `Array<T>` es invariante (a diferencia de Java) | ⚠️ `==` entre arreglos compara referencias | [`collections`](lessons/01-language/06-collections.md) |
| Comodines acotados, PECS (31) | ✅ Varianza en la declaración (`out`, `in`) además de en el uso | `List<out T>` en Kotlin ya es covariante | [`generics`](lessons/01-language/11-generics.md) |
| Genéricos y *varargs* (32) | 🔁 `vararg` con `*` para expandir | — | [`basics`](lessons/01-language/01-basics.md) |

[↑ Volver al índice](#índice)

## Enums y anotaciones

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| `enum` en vez de constantes `int` (34) y `EnumMap`/`EnumSet` (36, 37) | 🔁 `enum class` con propiedades; `entries` en vez de `values()` | Para jerarquías con datos distintos, `sealed` | [`oop`](lessons/01-language/04-oop.md), [`kotlin2`](lessons/01-language/16-kotlin2.md) |
| Anotaciones antes que patrones de nombres (39) | 🔁 Igual; los objetivos de uso (`@field:`, `@get:`, `@param:`) importan | ⚠️ Dónde cae una anotación en una propiedad cambió entre versiones | [`boot`](lessons/09-spring/01-boot.md), [`reflection`](lessons/06-compiler/02-reflection.md) |
| `@Override` siempre (40) | ✅ `override` es obligatorio | — | [`oop`](lessons/01-language/04-oop.md) |

[↑ Volver al índice](#índice)

## Lambdas y streams

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Lambdas antes que clases anónimas (42) y referencias a métodos (43) | ✅ Tipos de función, lambdas con `it`, `::funcion` | `inline` para que una lambda no cueste un objeto | [`functional`](lessons/01-language/07-functional.md), [`inline`](lessons/01-language/12-inline.md) |
| Interfaces funcionales estándar (44) | ✅ `(A) -> B` en vez de `Function`, `Supplier`, `Consumer` | `fun interface` para conversión SAM propia | [`functional`](lessons/01-language/07-functional.md) |
| Usar streams con criterio (45, 46) | 🔁 Operaciones directas sobre colecciones (ansiosas) o `Sequence` (perezosa) | ⚠️ Una cadena larga sobre una lista grande crea una lista por paso: `asSequence()` | [`collections`](lessons/01-language/06-collections.md), [`functional`](lessons/01-language/07-functional.md) |
| Streams paralelos con cuidado (48) | 🔁 Corrutinas y `Flow` en su lugar | — | [`flow`](lessons/02-coroutines/05-flow.md), [`dispatchers`](lessons/02-coroutines/03-dispatchers.md) |

[↑ Volver al índice](#índice)

## Métodos

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Validar los parámetros (49) | 🔁 `require` (argumentos), `check` (estado), `requireNotNull` | ⚠️ `!!` falla sin mensaje | [`exceptions`](lessons/01-language/10-exceptions.md), [`livecoding`](lessons/25-interview/01-livecoding.md) |
| Copias defensivas (50) | 🔁 Igual cuando se recibe o se expone una colección mutable | `toList()` copia | [`collections`](lessons/01-language/06-collections.md) |
| Sobrecarga con criterio (52) | ✅ Valores por defecto en vez de sobrecargas; `@JvmOverloads` para Java | — | [`interop`](lessons/01-language/15-interop.md) |
| No devolver `null` en colecciones (54); `Optional` con criterio (55) | ✅ Tipos nullables (`T?`) en vez de `Optional`; colecciones vacías | `?.`, `?:`, `let`; `Optional` solo en la frontera con Java | [`basics`](lessons/01-language/01-basics.md), [`interop`](lessons/01-language/15-interop.md) |
| Documentar la API pública (56) | 🔁 KDoc y Dokka | — | [Temario: `08 · docs`](Temario.md#08--docs--dokka) |

[↑ Volver al índice](#índice)

## Programación general

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Minimizar el alcance de las variables (57) | 🔁 `val` locales, `if`/`when`/`try` como expresiones | Las *scope functions* acotan, pero anidadas confunden | [`control`](lessons/01-language/02-control.md), [`prreview`](lessons/25-interview/02-prreview.md) |
| `for`-each antes que `for` con índices (58) | ✅ `for (x in xs)`, `withIndex()`, `indices` | — | [`control`](lessons/01-language/02-control.md) |
| Evitar `float`/`double` para dinero (60) | 🔁 `BigDecimal` (o centavos en `Long`) | ⚠️ `BigDecimal.equals` compara la escala; ⚠️ `Int` desborda sin aviso | [`basics`](lessons/01-language/01-basics.md), [`livecoding`](lessons/25-interview/01-livecoding.md) |
| Primitivos antes que *boxed* (61) | 🔁 El compilador elige; cuidado con `Int?` | `==` entre `Int?` grandes compara valores (no referencias), a diferencia de `Integer` en Java | [`basics`](lessons/01-language/01-basics.md) |
| Concatenar cadenas con cuidado (63) | ✅ Plantillas y `buildString { }` | — | [`strings`](lessons/01-language/03-strings.md) |
| Interfaces antes que reflexión (65) | 🔁 Igual; `kotlin-reflect` cuesta (tamaño y tiempo) | KSP o un plugin del compilador en vez de reflexión en tiempo de ejecución | [`reflection`](lessons/06-compiler/02-reflection.md), [`ksp`](lessons/06-compiler/03-ksp.md) |

[↑ Volver al índice](#índice)

## Excepciones

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Excepciones solo para lo excepcional (69) | 🔁 Errores esperados como valores: `sealed` de resultados, `Result`, `Either` de Arrow | — | [`exceptions`](lessons/01-language/10-exceptions.md), [Temario: `07 · fp`](Temario.md#07--fp--arrow-either-raise-optics) |
| Chequeadas para lo recuperable (70, 71) | ✅ No hay excepciones chequeadas; `@Throws` para que Java las vea | Documentar qué lanza una función pública | [`exceptions`](lessons/01-language/10-exceptions.md), [`interop`](lessons/01-language/15-interop.md) |
| No ignorar excepciones (77) | 🔁 Igual | ⚠️ `runCatching` atrapa `Throwable`, incluida la cancelación de corrutinas | [`cancellation`](lessons/02-coroutines/02-cancellation.md), [`prreview`](lessons/25-interview/02-prreview.md) |

[↑ Volver al índice](#índice)

## Concurrencia

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Sincronizar el acceso a datos compartidos (78, 79) | 🔁 `Mutex`, confinamiento en un hilo, atómicos (atomicfu) | ⚠️ `synchronized` no sirve alrededor de un punto de suspensión | [`sync`](lessons/02-coroutines/07-sync.md) |
| Ejecutores y tareas antes que hilos (80) | ✅ Corrutinas con concurrencia estructurada; hilos virtuales también desde Kotlin | — | [`fundamentals`](lessons/02-coroutines/01-fundamentals.md), [`loom`](lessons/02-coroutines/10-loom.md) |
| Utilidades de concurrencia antes que `wait`/`notify` (81) | ✅ `Channel`, `Flow`, `StateFlow` | — | [`channels`](lessons/02-coroutines/04-channels.md), [`hotflows`](lessons/02-coroutines/06-hotflows.md) |
| Inicialización perezosa con criterio (83) | ✅ `by lazy` (sincronizado por defecto) | Elegir el modo (`LazyThreadSafetyMode`) cuando el costo importa | [`delegation`](lessons/01-language/13-delegation.md) |

[↑ Volver al índice](#índice)

## Serialización

| Consejo de Java | En Kotlin | Idiom o trampa | En el curso |
|---|---|---|---|
| Preferir alternativas a la serialización de Java (85–90) | ✅ kotlinx-serialization (plugin del compilador, sin reflexión) o Jackson con su módulo de Kotlin | ⚠️ Sin el módulo de Kotlin, Jackson ignora los valores por defecto | [`json`](lessons/01-language/08-json.md), [`compilerplugins`](lessons/06-compiler/04-compilerplugins.md), [`boot`](lessons/09-spring/01-boot.md) |

[↑ Volver al índice](#índice)

## Fuentes

- [Coding conventions][conventions] y [Idioms][idioms] (kotlinlang.org): el estilo de referencia.
- [API guidelines][api] y [compatibilidad hacia atrás][api-compat]: para librerías.
- Guías para quien viene de Java: [cadenas][j2k-strings], [colecciones][j2k-collections] y [nulabilidad][j2k-null].
- [Data classes][data], [sealed][sealed], [inline (value) classes][value], [delegated properties][delegated] y
  [genéricos][generics].

[conventions]: https://kotlinlang.org/docs/coding-conventions.html
[idioms]: https://kotlinlang.org/docs/idioms.html
[api]: https://kotlinlang.org/docs/api-guidelines-introduction.html
[api-compat]: https://kotlinlang.org/docs/api-guidelines-backward-compatibility.html
[j2k-strings]: https://kotlinlang.org/docs/java-to-kotlin-idioms-strings.html
[j2k-collections]: https://kotlinlang.org/docs/java-to-kotlin-collections-guide.html
[j2k-null]: https://kotlinlang.org/docs/java-to-kotlin-nullability-guide.html
[data]: https://kotlinlang.org/docs/data-classes.html
[sealed]: https://kotlinlang.org/docs/sealed-classes.html
[value]: https://kotlinlang.org/docs/inline-classes.html
[delegated]: https://kotlinlang.org/docs/delegated-properties.html
[generics]: https://kotlinlang.org/docs/generics.html

[↑ Volver al índice](#índice)
