# Ejercicios: Effective Kotlin (idioms)

<!-- toc -->
## Índice

- [Ejercicios: Effective Kotlin (idioms)](#ejercicios-effective-kotlin-idioms)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `idioms` · **Dónde se resuelven:** `idioms/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../idioms/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 07-design test --tests '*.idioms.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa el caso de la sección (`cases`: `Money`, `Order`, `Side`, `Tick`) y lo de la lección (`JavaStyle.kt` frente a
> `Idiomatic.kt`, `BankAccount`, `SavingsAccount`, `kind`, `review`, `Smell`, `ReviewReport`, `LegacyTransferService`).
> Los ejercicios de "revisión" se resuelven igual: el código malo va en un archivo, la versión corregida en otro, y la
> prueba compara comportamiento y lo que cuenta `review`. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 12, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Extensión o miembro?** Una respuesta con código.
- Firma: `fun Money.isZero(): Boolean` como extensión y `fun Money.halve(): Money` como extensión que necesita algo
  privado de `Money` (no se puede: anota el error)
- Casos: la extensión funciona sobre `Money.zero()`; la que necesita lo privado no compila. Responde en un comentario:
  extensión para utilidades que solo usan la API pública y para tipos que no son tuyos; miembro para lo que es parte
  del contrato del tipo, necesita su estado privado o debe ser polimórfico.

**02 🟢 De utilidades estáticas a extensiones.** `MoneyUtils` completo.
- Firma: un `object OrderUtils` "de Java" con `notional(o)`, `isBuy(o)` y `describe(o)`, y su versión con extensiones
  sobre `Order` (o propiedades de extensión)
- Casos: mismas salidas para tres órdenes; `review` cuenta `JAVA_UTILS = 1` en el primero y 0 en el segundo.

**03 🟢 `Optional` fuera.** Tres funciones.
- Firma: `findOrder(id: Long): Optional<Order>`, `priceOf(id): Optional<Money>` y `describe(id): String` con
  `map`/`orElse`, reescritas con `Order?`, `?.` y `?:`
- Casos: orden existente y faltante dan lo mismo en las dos versiones.

**04 🟢 `val` antes que `var`.** Contar y reducir.
- Firma: una función "de Java" que suma comisiones de una lista de órdenes con tres `var` y un `for`, y su versión con
  `sumOf`/`fold` sin `var`
- Casos: mismo total; `review` da `VAR = 0` en la nueva.

**05 🟢 `require`, `check`, `requireNotNull`.** Cuál en cada caso.
- Firma: `fun place(order: Order?, marketOpen: Boolean): Order`
- Casos: orden nula → `IllegalArgumentException` (`requireNotNull`); mercado cerrado → `IllegalStateException`
  (`check`); cantidad absurda (> 1 000 000) → `IllegalArgumentException` (`require`). Explica la diferencia para quien
  atrapa.

**06 🟢 🎤 ¿Qué le dirías a un PR lleno de `!!`?** Un caso real.
- Firma: una función con tres `!!` sobre un `Map<String, Account?>` y su reescritura sin `!!`
- Casos: con datos completos dan lo mismo; con un dato faltante la vieja lanza `NullPointerException` sin contexto y la
  nueva un error con mensaje (o un resultado nulo, según decidas). Responde en un comentario: cada `!!` es una decisión
  pendiente (¿puede ser null?); se resuelve en el tipo, con `requireNotNull` y un mensaje, o con un valor por defecto.

**07 🟢 Parámetros por defecto en vez de sobrecargas.** Constructores telescópicos.
- Firma: una clase "de Java" con cuatro constructores para `Alert(symbol, threshold, direction, channel)` y su versión
  con uno solo, valores por defecto y `@JvmOverloads` para Java
- Casos: las cuatro formas de crear la alerta dan lo mismo; llama la versión Kotlin desde una prueba en Java si
  quieres ver lo que genera `@JvmOverloads`.

**08 🟢 La extensión no es polimórfica.** Medirlo.
- Firma: `fun Order.label() = "orden"` y `fun LimitOrder.label() = "límite"` sobre una jerarquía tuya
- Casos: `val o: Order = LimitOrder(…)` → `"orden"`; una lista de órdenes mezcladas muestra todas como `"orden"`.
  Arréglalo con un miembro `open` y compara.

**09 🟢 Colecciones de solo lectura.** Lo que se expone.
- Firma: una clase `Portfolio` con `private val positions = mutableMapOf<String, Long>()` y una propiedad pública
  `positions: Map<String, Long>` que no deja ver los cambios posteriores
- Casos: la foto leída antes de comprar no cambia; el cast a `MutableMap` no modifica el portafolio (porque es una
  copia). Compara con `LeakyWatchlist`.

**10 🟢 `data class` para valores.** Cuándo sí.
- Firma: `data class Quote(val symbol: String, val bid: Money, val ask: Money)` con `val spread`
- Casos: `equals` por valor, `copy` para cambiar un campo, desestructuración `val (symbol, bid) = quote`. Comenta qué
  pasaría si fuera una clase normal.

**11 🟢 `when` como expresión.** Sin `if` encadenados.
- Firma: `fun riskLevel(notional: Money): String` escrita con `if/else if` y con `when` sin argumento
- Casos: los cuatro rangos; el `when` es una expresión que devuelve valor (sin `var result`).

**12 🟢 🎤 `data class`: ¿cuándo sí y cuándo no?** Una entidad.
- Firma: `@Suppress` aparte, una `data class AccountEntity(var id: Long?, var balance: Money)` usada como clave en un
  `HashSet` antes y después de asignarle el id
- Casos: después de cambiar el id, `set.contains(entity)` da `false` (el `hashCode` cambió). Responde en un comentario:
  `data class` para valores inmutables; no para entidades con identidad mutable ni para entidades JPA (proxies,
  `equals` por todos los campos, `toString` que dispara carga perezosa).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 Estados con tipo sellado.** De banderas a `sealed`.
- Firma: una `OrderState` sellada (`New`, `PartiallyFilled(filled)`, `Filled`, `Cancelled(reason)`) que reemplaza
  `filled: Long`, `cancelled: Boolean`, `cancelReason: String?`
- Casos: las transiciones válidas pasan; `Cancelled` → `Filled` no compila o lanza (decide); un `when` exhaustivo sin
  `else` por cada uso.

**14 🟡 `value class` para no mezclar ids.** El compilador como revisor.
- Firma: `@JvmInline value class OrderId(val value: Long)` y `AccountNo(val value: String)` en una API que antes tomaba
  `(Long, String)`
- Casos: pasar los argumentos al revés ya no compila (anota el error); el bytecode usa el tipo de abajo (mira con
  `javap` el nombre alterado de la función, como en `06 · bytecode`).

**15 🟡 Scope functions con medida.** Desenredar.
- Firma: una función con `let`, `also`, `apply` y `run` anidados (cuatro niveles) que arma un reporte de una orden, y su
  versión legible con variables locales con nombre
- Casos: misma salida; la nueva no tiene más de una scope function por expresión. Comenta para qué es cada una
  (`apply` configura, `also` efecto lateral, `let` transforma nulos, `run`/`with` agrupa).

**16 🟡 Propiedades en vez de getters.** Y propiedades calculadas.
- Firma: una clase "de Java" `Position` con `getQuantity()`, `getAveragePrice()`, `getMarketValue(price)` y
  `isEmpty()`, y su versión con propiedades (`val isEmpty get() = …`)
- Casos: mismos valores; decide cuál queda como función (la que recibe un argumento) y explica por qué.

**17 🟡 Fábricas con nombre.** `companion object` frente a constructores.
- Firma: `Money.parse("12.50 USD")` como función de fábrica en un `companion` de una clase propia (`Price`), que valida
  y normaliza
- Casos: entradas válidas e inválidas; el constructor queda `private` para que nadie salte la validación.

**18 🟡 Extensiones sobre nulables.** `String?.orDash()`.
- Firma: `fun Money?.orZero(): Money` y `fun String?.ifBlankDash(): String`
- Casos: con `null`, con valor y con cadena en blanco; explica por qué una extensión puede recibir `null` como
  receptor y un miembro no.

**19 🟡 🎤 Revisar un PR con `review`.** El caso de la lección.
- Firma: un archivo `Pr19.kt` con un servicio de órdenes con los errores sembrados del temario (`!!`, `data class` como
  entidad con `@Entity` simulado, `var` innecesarios, `MutableList` expuesta, `object …Utils`) y su versión corregida
- Casos: `review` cuenta al menos uno de cada `Smell` en el primero y cero en el segundo; las dos pasan las mismas
  pruebas de comportamiento. Responde en un comentario qué escribirías en cada comentario de revisión (en tono de
  sugerencia, no de orden).

**20 🟡 Extensión que esconde un miembro.** El aviso del compilador.
- Firma: una extensión `fun Order.toString(): String` y una `fun Order.copy(): Order`
- Casos: ninguna se llama (gana el miembro); copia el aviso `EXTENSION_SHADOWED_BY_MEMBER`. Comenta por qué el lenguaje
  no deja "sobrescribir" un miembro con una extensión.

**21 🟡 Interfaces funcionales en vez de clases.** Validadores.
- Firma: `fun interface OrderRule { fun check(order: Order): String? }` y tres reglas escritas como lambdas
- Casos: una orden que viola dos reglas devuelve los dos mensajes; agregar una regla es una línea.

**22 🟡 Inmutabilidad con `copy`.** Sin setters.
- Firma: un `Account` inmutable (`data class`) con `fun debit(amount): Account` que devuelve otra instancia
- Casos: el original no cambia; diez débitos encadenados con `fold`; compara con la versión con `var balance`.

**23 🟡 `buildList` y compañía.** Sin `MutableList` a la vista.
- Firma: `fun statementLines(movements: List<Money>): List<String>` con `buildList { }` en vez de un `mutableListOf` que
  se devuelve
- Casos: misma salida; la función devuelve `List` y nadie puede castearla y modificarla con efecto (prueba el cast).

**24 🟡 Resultados con tipo.** De códigos de texto a `sealed`.
- Firma: reemplaza los `"OK:…"`/`"ERROR:…"` de `LegacyTransferService.transfer` por un `sealed interface
  TransferOutcome` en una función envoltorio `fun typedTransfer(legacy, …): TransferOutcome`
- Casos: cada error del legado se traduce a su caso; los números de `OK` quedan como propiedades tipadas.

**25 🟡 Constantes y `const val`.** Dónde viven.
- Firma: los números mágicos de `LegacyTransferService` (`0.5`, `500000`, tasas) como `const val` o propiedades de un
  objeto de configuración, y una explicación de por qué las tasas no pueden ser `const`
- Casos: el comportamiento no cambia; `const val` solo admite primitivos y `String` (anota el error con un `Money`).

**26 🟡 `lateinit` frente a nulable frente a `lazy`.** Elegir.
- Firma: tres clases con una dependencia inicializada tarde de tres formas
- Casos: `lateinit` sin inicializar lanza `UninitializedPropertyAccessException`; `by lazy` se calcula una vez (cuéntalo);
  el nulable obliga a manejar `null`. Comenta cuándo usar cada uno.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Effective Java frente a Effective Kotlin.** Cinco ítems.
- Firma: cinco pares de código (Java en un comentario, Kotlin en el archivo): ítem 1 de Effective Java (fábricas
  estáticas), 2 (Builder), 17 (minimizar la mutabilidad), 55 (devolver `Optional` con criterio) y 69 (excepciones solo
  para casos excepcionales)
- Casos: una prueba por par que muestre el comportamiento en Kotlin. Responde en un comentario qué ítems resuelve el
  lenguaje y cuáles siguen igual de vigentes.

**28 🟠 Características del legado.** Antes de tocar nada.
- Firma: diez pruebas de caracterización de `LegacyTransferService` (una por rama de `transfer`: claves repetidas,
  límites diarios, VIP, tasas, días inválidos, cuentas congeladas…)
- Casos: todas en verde contra el legado tal cual; ninguna "arregla" un error (si algo parece mal, la prueba lo fija
  como está y un comentario lo marca).

**29 🟠 Tu propia regla de revisión.** Ampliar `review`.
- Firma: dos `Smell` nuevos en una copia de `Review.kt`: `NESTED_SCOPE` (más de dos scope functions anidadas en una
  expresión) y `PLATFORM_CALL_NO_TYPE` (una `val` sin tipo explícito asignada desde una llamada a Java, aproximado)
- Casos: tres fragmentos positivos y tres negativos por regla; explica por qué un análisis por texto tiene falsos
  positivos y qué haría detekt (`08 · quality`).

**30 🟠 Extraer una clase de una clase dios.** Un paso del ⚡.
- Firma: saca de `LegacyTransferService` el cálculo de conversión y comisión a una clase pura `FxFeeCalculator` (sin
  estado, con `BigDecimal`), y haz que el legado la use sin cambiar su salida
- Casos: las pruebas del 28 siguen en verde; `FxFeeCalculator` tiene sus propias pruebas unitarias.

**31 🟠 `Double` para dinero.** Medir el error.
- Firma: compara la conversión del legado (`Double` + `Math.round`) con una en `BigDecimal` (HALF_EVEN) sobre 10 000
  montos con semilla fija
- Casos: cuenta cuántas difieren y en cuánto; decide si el refactor del ⚡ puede cambiar a `BigDecimal` o rompería la
  caracterización (y documenta la decisión).

**32 🟠 API pública mínima.** `internal` y `private`.
- Firma: una pequeña librería de alertas con solo dos símbolos públicos (`AlertService` y `Alert`) y el resto
  `internal` o `private`
- Casos: una prueba en el mismo módulo usa lo `internal`; explica por qué `internal` es por módulo de Gradle (lo verás
  en `architecture`).

**33 🟠 🎤 Null-safety con Java.** Platform types.
- Firma: una clase Java en `src/main/java` (con `-Werror`, ver el build) que devuelve `String` que puede ser `null`, y dos
  usos desde Kotlin: `val s = java.name()` (platform type) y `val s: String? = java.name()`
- Casos: el primero lanza NPE lejos de la llamada; el segundo obliga a manejarlo. Responde en un comentario qué es un
  platform type y cómo lo resuelven las anotaciones de nulabilidad (`01 · interop`, JSpecify).

**34 🟠 Secuencias cuando hace falta.** `Sequence` frente a `List`.
- Firma: la primera orden con nocional mayor a X entre 1 000 000 generadas, con `List` (`map`/`filter`/`first`) y con
  `asSequence()`
- Casos: mismo resultado; cuenta cuántas veces se llama `map` en cada una. Comenta por qué no conviene
  `asSequence()` en todo.

**35 🟠 Igualdad de `Money`.** `compareTo` frente a `equals`.
- Firma: dos `Money` con `1.0` y `1.00` construidos sin `Money.of` (salta el `init` con una copia sin validación)
- Casos: `equals` es falso y `compareTo` es 0; un `HashSet` los ve distintos y un `TreeSet` iguales. Explica por qué
  `Money.of` normaliza la escala.

**36 🟠 Errores de dominio sin excepciones genéricas.** Del `RuntimeException` a tipos.
- Firma: reemplaza `legacyDebit` por una jerarquía sellada de excepciones (`DebitException.Frozen`, `.InvalidAmount`)
  y una versión que devuelve un resultado sellado (adelanto de `fp`)
- Casos: quien llama distingue los casos sin leer el mensaje; compara las dos versiones.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Golden master genérico.** Una herramienta reutilizable.
- Firma: `fun <I, O> goldenMaster(inputs: List<I>, file: Path, render: (O) -> String, run: (I) -> O)` que la primera vez
  graba y después compara, con un diff legible de las primeras diferencias
- Casos: un cambio de comportamiento en una función de prueba hace fallar con el diff; `-Dgolden.update=true`
  regraba. La usarás en el ⚡.

**38 🔴 Generador de entradas con semilla.** Para el legado.
- Firma: `fun legacyScript(seed: Long, size: Int): List<LegacyCall>` (`sealed`: `Open`, `Transfer`, `Freeze`,
  `Unfreeze`, `MarkVip`, `MonthlyFee`, `Close`) con datos válidos e inválidos en proporciones fijas y claves repetidas a
  propósito
- Casos: la misma semilla da la misma lista; con 1 000 llamadas aparecen todos los códigos de error de `transfer`
  (cuéntalos).

**39 🔴 Medir el refactor.** Métricas antes y después.
- Firma: un reporte que corre `review` y cuenta líneas, funciones de más de 30 líneas y niveles de anidación máximos
  sobre un archivo
- Casos: aplicado a `LegacyTransferService.kt` da los números de partida (68 `!!` y 55 `var` medidos al escribir la
  lección); el mismo reporte servirá para comparar al final del ⚡.

**40 🔴 Revisión entre pares, en serio.** Una guía de estilo del equipo.
- Firma: un documento corto (en un comentario o un `.md` en `practice/`) con diez reglas de estilo para el Banco y el
  Mercado, cada una con un ejemplo que `review` (o tu regla del 29) detecta o con la razón de por qué no se puede
  automatizar
- Casos: una prueba por regla automatizable. Compara con las convenciones oficiales de Kotlin y con lo que haría ktlint.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Rescate de legado.** `LegacyTransferService` (la clase dios de la lección, portada tal cual de Java, unas 290
líneas) cubierta primero con pruebas de caracterización y refactorizada a Kotlin idiomático.
- Firma: copia `LegacyTransferService` a `practice/` y escribe `TransferService` idiomático (tipos para cuentas, montos y
  estados; resultados sellados en lugar de texto; sin `Optional`, sin `!!`; colecciones de solo lectura hacia afuera)
  detrás de un adaptador que conserve la API de texto del legado para las pruebas
- **Se verifica con:** las pruebas de caracterización (un *golden master* sobre 1 000 entradas generadas con semilla
  fija, ejercicios 37 y 38) en verde contra el legado antes y contra el refactor después, y cero `!!` y menos `var`
  medidos con `review` al final (partida: 68 `!!` y 55 `var`).

[↑ Volver al índice](#índice)
