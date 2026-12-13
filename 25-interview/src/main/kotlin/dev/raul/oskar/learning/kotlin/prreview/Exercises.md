# Ejercicios: Leer un PR de Kotlin

<!-- toc -->
## Índice

- [Ejercicios: Leer un PR de Kotlin](#ejercicios-leer-un-pr-de-kotlin)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `prreview` · **Dónde se resuelven:** `prreview/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../prreview/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 25-interview test --tests '*.prreview.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos mínimos. El material son los PRs de
> `src/main/resources/prreview/` (`pr01` … `pr06`, diffs unificados con errores sembrados) y lo de la lección
> (`PullRequest`, `loadPullRequest`, `allPullRequests`, `ReviewComment`, `Severity`, `pr01Review`, `RatePoller`,
> `RatePollerAsSubmitted`, `runCatchingCancellable`, `MutableAccountRef`, `LateinitFeeConfig`, `FeeConfig`). **Cómo se
> resuelve un PR:** (1) la lista de `ReviewComment` anclados a líneas del diff, con riesgo concreto y pedido; (2) el
> código del PR reproducido en `practice/` tal cual llegó y una prueba que **falla** por el error sembrado; (3) la
> corrección y la misma prueba en verde, como hace `PrReviewTest` con el PR 01. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué buscas primero en un PR de Kotlin?** Tu lista, ordenada.
- Firma: `val firstPass: List<String>` (lo que miras en los primeros dos minutos) y una prueba que la aplica a los seis
  PRs contando cuántos puntos encuentra en cada uno con `PullRequest.adds`
- Casos: cada PR dispara al menos un punto de tu lista. Responde en un comentario: comportamiento antes que estilo
  (nulabilidad, concurrencia, errores tragados, mutabilidad compartida), después diseño, al final nombres.

**02 🟢 Contar `!!`.** Un detector mínimo.
- Firma: `fun bangCount(pr: PullRequest): Int`
- Casos: `pr02` tiene más de 5; `pr01` ninguno; `!!` dentro de un comentario o de un texto (`"¡¡"`) no debería contar
  (decide qué tan lejos llegas y dilo).

**03 🟢 PR 02: el primer `!!`.** Reproducirlo.
- Firma: el `summary` de `pr02` en `practice/` con un repositorio en memoria
- Casos: un cliente que no existe → `NullPointerException` sin mensaje (la prueba lo muestra); compáralo con lo que
  hacía el código antes del PR (`"cliente desconocido"`).

**04 🟢 PR 02: corregir `summary`.** Decidir la nulabilidad.
- Firma: `fun summary(customerId: String): String` sin un solo `!!`
- Casos: cliente inexistente, cliente sin cuenta principal, cuenta sin moneda (decide si es dato corrupto →
  `checkNotNull` con mensaje, o caso normal → texto). Escribe un comentario de revisión por cada `!!` quitado.

**05 🟢 PR 03: `lateinit` que nunca se asigna.** El caso que explota.
- Firma: el `TransferService` de `pr03` en `practice/` y una prueba con `fees.enabled=false`
- Casos: `transfer` lanza `UninitializedPropertyAccessException` (copia el mensaje); `describeLastError()` también, si
  nunca hubo error.

**06 🟢 🎤 ¿Cuándo está bien `lateinit`?** Una respuesta con ejemplos.
- Firma: tres clases chicas: inyección por *setter* de un framework, una prueba con `@BeforeTest` y un campo que se
  asigna en `onCreate` de Android (simulado)
- Casos: las tres funcionan. Responde en un comentario: cuando el ciclo de vida lo asigna antes del primer uso y no hay
  constructor que pueda hacerlo; nunca para "valor opcional" (eso es `T?`) ni para tipos primitivos (no se puede).

**07 🟢 PR 05: el set que no recuerda.** Reproducirlo.
- Firma: el `Notifier` de `pr05` en `practice/` con un `Sender` falso que cuenta envíos
- Casos: dos movimientos de la misma cuenta el mismo día mandan **dos** notificaciones (debería ser una) y el set queda
  con dos elementos. Explica en un comentario por qué (`hashCode` de una `data class` con `var`).

**08 🟢 PR 05: la corrección mínima.** Claves inmutables.
- Firma: el `Notifier` con un `HashSet<String>` de ids (o `AccountKey`) y el saldo fuera de la clave
- Casos: la prueba del 07 pasa; `resetDay()` permite volver a notificar.

**09 🟢 PR 06: la entidad como `data class`.** Qué se rompe.
- Firma: una prueba (sin JPA: simula la carga perezosa con una lista que lanza al leerla) que llama `toString()` y
  `hashCode()` de la `AccountEntity` del PR
- Casos: `toString()` recorre `postings` (en JPA dispararía la carga perezosa o un `LazyInitializationException`);
  `hashCode()` cambia al asignar el `id` (la entidad "desaparece" de un `Set` después de `persist`). Revisa `04 · jpa`.

**10 🟢 Comentar estilo frente a comportamiento.** Clasificar comentarios.
- Firma: una lista de 10 comentarios de revisión (los escribes) y `fun classify(c: ReviewComment): Severity`
- Casos: "falta un espacio" es `NIT`; "esto se traga la cancelación" es `BLOCKER`; ordenados por severidad, los de
  comportamiento quedan primero.

**11 🟢 Leer un diff.** Qué cambió y qué se borró.
- Firma: `fun removed(name: String): List<String>` (las líneas que empiezan con `-`, sin `---`) siguiendo
  `loadPullRequest`
- Casos: `pr02` borra la línea con `?: return "cliente desconocido"`; un PR de archivo nuevo no borra nada.

**12 🟢 `requireNotNull` frente a `!!`.** El mensaje que llega al log.
- Firma: dos funciones que buscan una cuenta en un mapa, una con `!!` y otra con `requireNotNull(…) { "…" }`
- Casos: compara los mensajes de las dos excepciones; escribe el comentario de revisión que pedirías.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué tiene de malo `runCatching` en una corrutina?** Explicarlo con el PR 01.
- Firma: una prueba propia (no copies `PrReviewTest`) que cancele `RatePollerAsSubmitted.poll` y mida cuántas llamadas
  hace después de cancelar, con `runTest` y tiempo virtual
- Casos: con el código del PR, las llamadas siguen; con `RatePoller`, se detienen. Responde en un comentario:
  `runCatching` atrapa `Throwable`, la cancelación viaja como `CancellationException`, y tragarla rompe la concurrencia
  estructurada sin que lo noten las pruebas felices.

**14 🟡 PR 04: aplanar las *scope functions*.** De cinco niveles a uno.
- Firma: el `buildCandle` de `pr04` reescrito con variables con nombre y como mucho un nivel de `let`/`apply`
- Casos: mismas velas que el original para 5 listas de ticks (incluidas `null` y vacía); el `require` de símbolo vacío
  sigue fallando. Cuenta los niveles de anidamiento antes y después.

**15 🟡 PR 04: la `Candle` mutable.** Una `data class` de valores.
- Firma: `data class Candle(val symbol: String, val open: BigDecimal, val high: BigDecimal, val low: BigDecimal, val
  close: BigDecimal, val volume: Long)`
- Casos: se construye en una expresión; `volume` en `Long`; el chequeo `high >= low` va en `init` con `require`.

**16 🟡 PR 03: constructor en vez de `configure`.** Diseño.
- Firma: `class TransferService(ledger: Ledger, limits: Limits, feePolicy: FeePolicy?)` y una fábrica `fromProperties`
- Casos: sin comisión → `feePolicy = null` y la transferencia no suma nada; propiedades mal escritas fallan al construir,
  no en la primera transferencia.

**17 🟡 PR 03: el error como valor.** Sin `lastError`.
- Firma: `sealed interface TransferResult { data class Ok(val entryId: Long) : TransferResult; data class Rejected(val
  reason: String) : TransferResult }`
- Casos: un límite superado devuelve `Rejected`; ya no hay estado compartido entre llamadas (dos transferencias seguidas
  no se pisan el error). Relaciónalo con `01 · exceptions`.

**18 🟡 PR 02: `total` sin `reduce`.** La lista vacía.
- Firma: `fun total(customerIds: List<String>): BigDecimal`
- Casos: lista vacía → `reduce` lanza; con `fold(BigDecimal.ZERO)` o `sumOf` → cero. Escribe el comentario de revisión.

**19 🟡 Un detector de *code smells*.** Sobre las líneas agregadas.
- Firma: `fun smells(pr: PullRequest): List<String>` que reconoce `!!`, `lateinit var`, `runCatching`, `data class` con
  `var` y más de dos *scope functions* en una línea
- Casos: cada PR del material da al menos uno; `pr01` da `runCatching`; un PR limpio que escribes tú no da ninguno.

**20 🟡 🎤 Escribir un buen comentario de revisión.** Riesgo concreto y pedido.
- Firma: `fun isActionable(c: ReviewComment): Boolean` (riesgo y pedido no vacíos, el riesgo menciona una consecuencia y
  no solo una regla) y los comentarios de `pr05` escritos por ti
- Casos: "no uses var" → no accionable; "el `hashCode` cambia y la cuenta se notifica dos veces" → accionable.
  Responde en un comentario cómo pedirías un cambio sin sonar a orden (preguntas, sugerencias con código).

**21 🟡 `runCatching` en código no `suspend`.** ¿Siempre está mal?
- Firma: dos funciones: parsear un monto de texto con `runCatching { BigDecimal(text) }.getOrNull()` y lo mismo con
  `toBigDecimalOrNull()`
- Casos: mismos resultados; explica cuándo `runCatching` es aceptable (código síncrono, errores esperados) y por qué
  igual atrapa `Error` como `OutOfMemoryError`.

**22 🟡 `CancellationException` atrapada y relanzada.** El patrón correcto a mano.
- Firma: `suspend fun <T> retry(times: Int, block: suspend () -> T): T` que reintenta ante `IOException` y nunca ante
  cancelación
- Casos: tres fallas y un éxito; una cancelación a mitad no se reintenta; `times` agotado relanza la última.

**23 🟡 Mutabilidad expuesta.** `MutableList` en la API.
- Firma: un PR propio (diff en `src/test/resources`) donde una clase devuelve su `MutableList` interna, y la prueba que
  muestra a un llamador modificándola
- Casos: el estado interno cambia desde afuera; la corrección devuelve `List` (o una copia) y la prueba pasa.

**24 🟡 `!!` después de un `if`.** Lo que el compilador ya sabe.
- Firma: tres fragmentos con `if (x != null) x!!.foo()`, con una propiedad `var` de clase y con una `val` local
- Casos: en la `val` local el `!!` sobra (el *smart cast* alcanza; K2 avisa); en la `var` de clase el *smart cast* no
  aplica: muestra por qué (otro hilo puede cambiarla) y corrígelo con `?.let` o una copia local.

**25 🟡 Igualdad de `BigDecimal` en el PR.** `==` y la escala.
- Firma: un PR propio con `if (balance == BigDecimal.ZERO)` y la prueba que falla con `0.00`
- Casos: `compareTo` o normalizar la escala corrige; escribe el comentario de revisión.

**26 🟡 Un `object` con estado.** Singleton mutable.
- Firma: un PR propio con `object RateCache { val rates = mutableMapOf<String, BigDecimal>() }` usado desde dos
  corrutinas
- Casos: una prueba con 1000 escrituras concurrentes pierde o rompe datos (o lanza `ConcurrentModificationException`);
  la corrección inyecta una dependencia con `ConcurrentHashMap` o un `Mutex`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Revisar el PR 02 completo.** Como en una entrevista: 15 minutos.
- Firma: la lista de `ReviewComment` para `pr02` (al menos 4, ordenados por severidad) y la versión corregida con sus
  pruebas
- Casos: cada ancla existe en el diff; las pruebas del código corregido cubren cliente inexistente, sin cuenta y lista
  vacía en `total`. Responde en un comentario qué dirías primero si solo tuvieras un minuto.

**28 🟠 Revisar el PR 03 completo.** `lateinit` en todo.
- Firma: comentarios + corrección + pruebas, como el PR 01
- Casos: la prueba que falla con el PR original (fees deshabilitadas) pasa con la corrección; `lastError` desaparece;
  el archivo de propiedades se cierra (el PR no lo cierra: `reader()` sin `use`).

**29 🟠 Revisar el PR 04 completo.** Legibilidad medible.
- Firma: comentarios + corrección + pruebas; y una métrica simple: máxima profundidad de llaves por función
- Casos: misma salida que el original en 20 entradas generadas con semilla; la profundidad baja de 5 a 2 o menos; el
  `0.0.toBigDecimal()` (un `Double` para dinero) está marcado.

**30 🟠 Revisar el PR 05 completo.** Con concurrencia.
- Firma: comentarios + corrección + pruebas, considerando que `onMovement` se llama desde varios hilos
- Casos: con la corrección y 100 movimientos concurrentes de 10 cuentas, cada cuenta se notifica exactamente una vez
  (`ConcurrentHashMap.newKeySet()` y `add` como chequeo atómico).

**31 🟠 Revisar el PR 06 completo.** La entidad bien hecha.
- Firma: la entidad corregida (clase normal, `equals`/`hashCode` por id con la regla de Hibernate para ids generados) y
  pruebas sin base
- Casos: la entidad sigue en un `HashSet` antes y después de asignar el id; `toString` no recorre `postings`. Cita la
  lección `04 · jpa` y los plugins `jpa`/`allopen`.

**32 🟠 Un PR sobre `Flow`.** Escríbelo tú.
- Firma: un diff propio en `src/test/resources` con un `Flow` de ticks que hace `catch { emit(…) }` alrededor de todo,
  incluido el colector, y un `flowOn` mal puesto
- Casos: la prueba con Turbine o `toList` muestra el error tragado; la corrección y su comentario. Revisa `02 · flow`.

**33 🟠 🎤 El PR más peligroso.** Priorizar.
- Firma: un ranking de los seis PRs del material por riesgo en producción, con un párrafo por PR
- Casos: una prueba que verifica que el ranking contiene los seis y que `pr01` está entre los dos primeros (o justifica
  en el comentario por qué no). Responde en un comentario qué errores no se ven en las pruebas felices y por qué son los
  que más importan.

**34 🟠 Un revisor automático.** Comentarios generados.
- Firma: `fun autoReview(pr: PullRequest): List<ReviewComment>` que convierte cada *smell* del 19 en un comentario con
  ancla, severidad, riesgo y pedido
- Casos: en `pr01` produce el comentario `BLOCKER` del `runCatching`; en `pr05` el de `data class` con `var`; ninguna
  ancla inventada (todas pasan `pr.adds`).

**35 🟠 Pruebas que fallan mientras el error siga.** El arnés del ⚡.
- Firma: `abstract class PrContract<T>` con `abstract fun subject(): T` y pruebas que describen el comportamiento
  correcto; dos subclases: `AsSubmitted` (marcada `@Disabled` o esperando falla con `assertFails`) y `Fixed`
- Casos: aplícalo al PR 05 y al PR 01; correr la subclase `AsSubmitted` sin la marca falla con un mensaje claro.

**36 🟠 Revisión de API pública.** Compatibilidad.
- Firma: un PR propio que cambia la firma de una función pública (agrega un parámetro sin valor por defecto y cambia
  `List` por `MutableList`) en una librería del Banco
- Casos: un consumidor escrito en Kotlin y otro en Java dejan de compilar o cambian de comportamiento (muéstralo con
  dos archivos de prueba); la corrección mantiene la compatibilidad (`@JvmOverloads`, valor por defecto). Revisa
  `01 · interop` y las [API guidelines](https://kotlinlang.org/docs/api-guidelines-backward-compatibility.html).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un PR grande en partes.** Dividir para revisar.
- Firma: junta `pr02`, `pr03` y `pr05` en un solo diff "monstruo" y escribe cómo lo partirías en PRs revisables
  (orden, dependencias, qué va primero)
- Casos: cada PR resultante compila solo (sobre el código de `practice/`) y trae su prueba; el orden respeta las
  dependencias.

**38 🔴 Detector de `runCatching` peligroso.** Con el árbol de sintaxis.
- Firma: un analizador que, dado código Kotlin (no un diff), encuentra `runCatching` dentro de funciones `suspend` o de
  lambdas pasadas a `launch`/`async` (usa el PSI de `kotlin-compiler-embeddable` si lo agregas pidiendo la versión, o
  un analizador de texto con llaves balanceadas)
- Casos: encuentra los dos del PR 01; no marca un `runCatching` en una función normal. Relaciónalo con `06 ·
  compilerplugins` y `08 · quality` (detekt tiene reglas parecidas).

**39 🔴 Revisión de concurrencia.** Una carrera escondida.
- Firma: un PR propio con un `check-then-act` sobre el saldo (`if (balance >= amount) balance -= amount`) en un servicio
  usado por corrutinas en `Dispatchers.Default`
- Casos: una prueba de estrés (1000 débitos concurrentes, semilla) deja el saldo negativo con el código del PR; la
  corrección con `Mutex` o `AtomicReference` no; explica por qué la prueba feliz de una sola corrutina no lo ve.

**40 🔴 El PR de una migración de versión.** Kotlin 1.9 → 2.4.
- Firma: un diff propio que sube Kotlin en un módulo y cambia lo que K2 marca (lo de `22-legacy-kotlin19/k2migration`)
- Casos: la lista de comentarios distingue cambios de comportamiento (por ejemplo, `toString` de lambdas, resolución de
  sobrecargas) de cambios de sintaxis; las pruebas del módulo pasan antes y después.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Diez PRs para revisar.** Diez PRs con errores sembrados, cada uno con pruebas que fallan mientras el error siga.
- Firma: los seis del material más cuatro que escribes tú (uno de `Flow`, uno de concurrencia, uno de API pública y uno
  de lo que más te cueste ver); para cada uno, en `practice/`: el código tal como llegó, una prueba que falla por el
  error (por ejemplo, la de cancelación del PR 01 sobre `RatePollerAsSubmitted`), la corrección con la misma prueba en
  verde, y su lista de `ReviewComment` anclada al diff
- **Se verifica con:** las pruebas de cada PR (fallan contra el código original, pasan después de la corrección; usa el
  arnés del 35) y comentarios de revisión escritos como en un PR real: cada ancla existe en el diff (`pr.adds`), cada
  comentario dice riesgo y pedido, y los de comportamiento van antes que los de estilo.

[↑ Volver al índice](#índice)
