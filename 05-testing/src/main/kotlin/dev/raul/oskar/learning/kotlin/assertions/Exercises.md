# Ejercicios: aserciones — kotlin.test, Kotest, AssertK y power-assert

<!-- toc -->
## Índice

- [Ejercicios: aserciones — kotlin.test, Kotest, AssertK y power-assert](#ejercicios-aserciones--kotlintest-kotest-assertk-y-power-assert)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `assertions` · **Dónde se resuelven:** `assertions/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../assertions/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 05-testing test --tests '*.assertions.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`messageOf`, `FailingChecks`) y el caso de la sección (`TransferReceipt`, `Money`, `Tick`,
> `Candle`, `candles`). Una aserción que tiene que fallar a propósito va dentro de `messageOf { }` y la prueba mira el
> mensaje: la suite queda en verde. power-assert reescribe solo `kotlin.assert`, `kotlin.test.assertTrue` y
> `kotlin.test.assertNotNull` (ver `build.gradle.kts`). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué hace bueno el mensaje de una aserción?** Una respuesta con pruebas.
- Firma: la misma comprobación del crédito de `FailingChecks.receipt` escrita como `assertTrue(a == b)` sin plugin
  (con `check`), `assertEquals` y `shouldBe`, con los tres mensajes capturados
- Casos: el primero no dice los valores. Responde en un comentario: un buen mensaje dice qué se comparó, el valor
  esperado y el real, y dónde difieren, sin tener que depurar.

**02 🟢 `assertEquals` con mensaje propio.** El tercer parámetro.
- Firma: `assertEquals(esperado, real, "crédito de la transferencia ${receipt.id}")`
- Casos: el mensaje capturado empieza con tu texto. Anota el formato exacto (medido).

**03 🟢 El orden de los argumentos.** La trampa.
- Firma: `assertEquals` del crédito con los argumentos al derecho y al revés
- Casos: los dos mensajes, uno al lado del otro; explica cuál engaña a quien lee el reporte.

**04 🟢 `shouldBe` sobre un `data class`.** El diff por campo.
- Firma: compara un `TransferReceipt` esperado con el de `FailingChecks`
- Casos: el mensaje de Kotest nombra el campo `credited`. Compara con `assertEquals` del mismo par.

**05 🟢 AssertK básico.** `assertThat(x).isEqualTo(y)`.
- Firma: el crédito con AssertK, y luego con `prop(TransferReceipt::credited)`
- Casos: el segundo mensaje dice `[credited]`; el primero no.

**06 🟢 🎤 ¿Qué es power-assert?** Una respuesta con pruebas.
- Firma: un `assertTrue(receipt.credited == expected)` en tu prueba, sin mensaje
- Casos: el mensaje dibuja cada subexpresión con su valor. Responde en un comentario: es un plugin del compilador de
  Kotlin (desde 2.0) que reescribe las llamadas configuradas para que, al fallar, el mensaje muestre los valores
  intermedios; no cambia nada si la condición se cumple.

**07 🟢 `assertNotNull` y el smart cast.** Sin `!!`.
- Firma: busca una cuenta en un `Map` y usa su saldo después de `assertNotNull`
- Casos: compila sin `!!`. Explica el contrato `returns() implies (actual != null)`.

**08 🟢 `assertFailsWith`.** La excepción y su mensaje.
- Firma: `Money.of("1.00") + Money.of("1.00", Money.EUR)` dentro de `assertFailsWith<IllegalArgumentException>`
- Casos: el mensaje dice las dos monedas; compara con `shouldThrow` de Kotest.

**09 🟢 Colecciones en Kotest.** `shouldContainExactly`, `shouldContainExactlyInAnyOrder`.
- Firma: las velas de tres ticks de dos tickers
- Casos: el orden importa en el primero y no en el segundo; los dos mensajes de falla capturados.

**10 🟢 Colecciones en AssertK.** `containsExactly`, `containsOnly`.
- Firma: las mismas velas del 09
- Casos: anota cómo marca AssertK el índice que difiere.

**11 🟢 Doubles con tolerancia.** `0.1 + 0.2`.
- Firma: tres formas: `assertEquals(0.3, x, absoluteTolerance = 1e-9)`, `x shouldBe (0.3 plusOrMinus 1e-9)` y
  `assertThat(x).isCloseTo(0.3, 1e-9)`
- Casos: las tres pasan; sin tolerancia, las tres fallan.

**12 🟢 `kotlin.assert` y `-ea`.** Cuándo corre.
- Firma: una función de `main` con `assert(false)`, ejecutada con `run` y desde una prueba
- Casos: en la prueba falla (Gradle pone `-ea`); con `run`, no pasa nada. Explica por qué no sirve para validar datos
  de producción.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué AssertK y no AssertJ en Kotlin?** Con pruebas.
- Firma: `assertThat(cuentaNullable).isNotNull().prop(Account::balance)` en AssertK, y el equivalente de AssertJ
  (agrega `org.assertj:assertj-core` solo en tu `practice/`, sin cambiar las versiones fijadas del curso, o explícalo
  con la firma de `isNotNull()` de AssertJ)
- Casos: en AssertK `isNotNull()` devuelve un `Assert<Account>` no nullable; en AssertJ hace falta `!!` después.
  Responde en un comentario: AssertK está escrita para el sistema de tipos de Kotlin (nullables, `KProperty`).

**14 🟡 `assertSoftly`.** Todas las fallas juntas.
- Firma: cuatro comprobaciones sobre una vela mal calculada dentro de `assertSoftly { }`
- Casos: el mensaje dice cuántas fallaron y cuáles; sin `assertSoftly`, solo la primera.

**15 🟡 `assertAll` de AssertK.** Lo mismo.
- Firma: las cuatro comprobaciones del 14 con `assertAll { }`
- Casos: compara los dos mensajes.

**16 🟡 Matchers propios de Kotest.** `Matcher<Money>`.
- Firma: `fun beInCurrency(currency: Currency): Matcher<Money>` y la extensión `infix fun Money.shouldBeIn(c)`
- Casos: pasa con USD; el mensaje de falla dice la moneda esperada y la real.

**17 🟡 Aserciones propias de AssertK.** `Assert<Money>.isIn(currency)`.
- Firma: una extensión con `given { actual -> … }` o `transform`
- Casos: el mensaje sigue el formato de AssertK (`expected … but was …`).

**18 🟡 power-assert sobre otra función.** Configurarlo.
- Firma: agrega `kotlin.require` a la lista de power-assert en una copia del build y escribe un `require` que falle
- Casos: el mensaje cambia (antes plano, después con el diagrama). Explica por qué el curso no lo activa para
  `require` en `main` (cambiaría los mensajes del dominio).

**19 🟡 🎤 Una aserción que no prueba nada.** La trampa.
- Firma: un `candles` roto que devuelve `emptyList()` y tres pruebas: `assertNotNull(resultado)`,
  `shouldNotThrowAny { … }` y `resultado.size shouldBe 1`
- Casos: las dos primeras pasan con la implementación rota. Responde en un comentario qué tiene que decir una
  aserción para que un error la haga fallar.

**20 🟡 `BigDecimal` en cada librería.** La escala otra vez.
- Firma: `BigDecimal("92.0")` contra `BigDecimal("92.00")` con `assertEquals`, `shouldBe`,
  `shouldBeEqualIgnoringScale` y AssertK `isEqualByComparingTo`
- Casos: dos fallan y dos pasan; anota los mensajes.

**21 🟡 `shouldBeEqualToComparingFields`.** Comparar sin `equals`.
- Firma: dos `Account` con saldos `Money` iguales pero construidos distinto, comparadas campo por campo
- Casos: pasa; explica cuándo hace falta (clases sin `data`).

**22 🟡 Excepciones con causa.** Navegar.
- Firma: la `FxUnavailable` de una transferencia con el cliente caído, comprobada con Kotest
  (`shouldThrow<FxUnavailable>().cause.shouldBeInstanceOf<…>()`) y con AssertK (`isFailure().hasCause(…)`)
- Casos: los dos llegan a la causa original y su mensaje.

**23 🟡 `withClue`.** Contexto en el mensaje.
- Firma: un bucle sobre cinco velas con `withClue("vela ${c.startMillis}") { c.low shouldBeLessThanOrEqualTo c.open }`
- Casos: la vela rota aparece nombrada en el mensaje; compara con un `assertTrue` dentro del bucle.

**24 🟡 Strings largos.** El diff.
- Firma: dos extractos de cuenta de diez líneas que difieren en una, comparados con `assertEquals` y `shouldBe`
- Casos: anota cuál muestra la línea que difiere y cómo (medido).

**25 🟡 El `Asserter` de kotlin.test.** Por qué el mensaje cambia.
- Firma: el mismo `assertEquals` corrido desde una prueba y desde `run -Plesson=assertions`
- Casos: en la prueba sale `expected: <…> but was: <…>` (el de JUnit 5) y en `run` `Expected <…>, actual <…>.`
  (medido en la lección). Explica qué es el `Asserter` y cómo lo elige `kotlin.test`.

**26 🟡 Aserciones sobre `Result`.** `runCatching`.
- Firma: `runCatching { service.transfer(…) }` comprobado con `shouldBeFailure<InsufficientFunds>()` y con AssertK
- Casos: los dos tipos de falla del servicio; el mensaje cuando sale éxito y se esperaba falla.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Elegir una librería de aserciones para un equipo.** Con datos.
- Firma: el mismo conjunto de diez pruebas del `TransferService` en `kotlin.test`, Kotest y AssertK, con sus mensajes
  de falla capturados
- Casos: una tabla en el comentario (líneas, dependencias, calidad del mensaje, curva de aprendizaje). Responde en un
  comentario qué elegirías y por qué (no hay una única respuesta: defiéndela).

**28 🟠 Mensajes dorados.** Archivo esperado.
- Firma: una prueba que captura los ocho mensajes de `FailingChecks.all` y los compara con
  `src/test/resources/golden/assertions.txt`
- Casos: la primera corrida escribe el archivo si no existe (y falla avisando); las siguientes comparan. Normaliza lo
  que cambie entre corridas.

**29 🟠 power-assert en una expresión compleja.** Hasta dónde dibuja.
- Firma: `assertTrue(candles(ticks, 60_000).filter { it.ticker == "ACME" }.maxOf { it.high } == esperado)`
- Casos: anota qué subexpresiones aparecen en el diagrama (¿las lambdas?) y cuáles no.

**30 🟠 Un matcher de Kotest para el libro.** `beBalanced`.
- Firma: un `Matcher<OrderBook>` que falle si el libro está cruzado, con el mensaje "mejor compra X >= mejor venta Y"
- Casos: pasa con un libro sano; con el libro con `BookProperties.buggyRule` de la lección kotest, falla con el
  mensaje.

**31 🟠 `assertSoftly` con propiedades.** Combinar.
- Firma: un `checkAll` sobre listas de ticks que dentro hace `assertSoftly` con las tres reglas de una vela
- Casos: al fallar, el mensaje de la propiedad trae las tres fallas del caso reducido.

**32 🟠 Aserciones `suspend`.** `eventually` y `continually`.
- Firma: un saldo que se actualiza en otra corrutina 200 ms después; `eventually(1.seconds) { saldo shouldBe … }`
- Casos: pasa con `runTest`? Mide qué reloj usa `eventually` (real o virtual) y documenta la respuesta.

**33 🟠 🎤 ¿Assert de producción o de prueba?** `require`, `check`, `assert`, `error`.
- Firma: cuatro funciones del dominio que validan con cada una y sus pruebas
- Casos: el tipo de excepción de cada una (`IllegalArgumentException`, `IllegalStateException`, `AssertionError`). Responde en un
  comentario cuándo usar cada una y por qué `assert` no protege datos en producción.

**34 🟠 AssertK con `prop` anidado.** Ruta del campo.
- Firma: `assertThat(receipt).prop(TransferReceipt::credited).prop(Money::amount).isEqualTo(…)`
- Casos: el mensaje dice la ruta `[credited.amount]`; compara con el diff de Kotest del mismo error.

**35 🟠 Comparar `Money` con tolerancia.** Un matcher para conversiones.
- Firma: `infix fun Money.shouldBeWithin(cents: Long): (Money) -> Unit` o un `Matcher<Money>` con tolerancia en
  centavos
- Casos: una conversión ida y vuelta queda dentro de 1 centavo; una de 2 falla con un mensaje claro.

**36 🟠 Medir el costo del plugin.** power-assert.
- Firma: compila la sección con y sin power-assert (o con más funciones configuradas) y compara tamaño de las clases
  de prueba y tiempo de compilación
- Casos: una tabla en el comentario; explica por qué no cuesta nada cuando la aserción pasa.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Tu propia librería de aserciones.** Mínima.
- Firma: `infix fun <T> T.mustBe(expected: T)`, `fun <T> T?.mustNotBeNull(): T` (con contrato) y `softly { }`
- Casos: mensajes con esperado, real y la expresión (usa `kotlin.test.Asserter` o lanza `AssertionFailedError` de
  opentest4j para que el IDE muestre el diff); el contrato hace smart cast.

**38 🔴 Un diff de `data class` propio.** Campo por campo.
- Firma: `fun diff(expected: Any, actual: Any): List<String>` con reflexión de Kotlin (`memberProperties`) para
  `data class` anidadas
- Casos: el diff de `FailingChecks.receipt` dice `credited.amount: 92.00 ≠ 91.99`; compara con el de Kotest.

**39 🔴 Mensajes de falla en el IDE.** `AssertionFailedError`.
- Firma: tres fallas (de `kotlin.test`, Kotest y AssertK) inspeccionadas: ¿lanzan `org.opentest4j.AssertionFailedError`
  con `expected` y `actual`?
- Casos: anota cuáles traen los valores como objetos (el IDE ofrece "Click to see difference") y cuáles solo texto.

**40 🔴 Una regla de revisión.** Sin aserciones débiles.
- Firma: un script o una prueba que recorra `src/test` y marque las pruebas cuyas únicas aserciones son
  `assertNotNull`, `shouldNotBeNull` o "no lanza"
- Casos: lista las que encuentra en el curso; justifica o corrige cada una.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Mensajes de falla comparados.** El mismo conjunto de pruebas que fallan a propósito, escrito con
`kotlin.test`, Kotest, AssertK y power-assert.
- Firma: `assertions/practice/Ex41FailureMessages.kt` con al menos diez comprobaciones del caso (`TransferService` y
  velas) en los cuatro estilos, y `Ex41FailureMessagesTest.kt` que las corre y compara su salida con archivos dorados
  en `src/test/resources/golden/`
- Reglas: cada falla está sembrada a propósito y dentro de una captura (la suite queda en verde); la tabla de la
  lección (`docs/lessons/05-testing/03-assertions.md`, apartado "Los cuatro estilos, lado a lado") se completa con tu
  veredicto.
- **Se verifica con:** los mensajes de cada estilo capturados en archivos dorados (una prueba que corre las demás y
  compara su salida), y una tabla en la lección con cuál ubica la causa en una lectura.

[↑ Volver al índice](#índice)
