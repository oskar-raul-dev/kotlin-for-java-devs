# Ejercicios: MockK, incluido `coEvery`

<!-- toc -->
## Índice

- [Ejercicios: MockK, incluido `coEvery`](#ejercicios-mockk-incluido-coevery)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `mockk` · **Dónde se resuelven:** `mockk/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../mockk/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 05-testing test --tests '*.mockk.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa el caso de la sección (`cases`: `TransferService`, `AccountRepository`, `FxRateClient`, `Account`, `Money`,
> `IdGenerator`, `FxUnavailable`) y lo de la lección (`withFee`, `FEES_FILE_CLASS`, `InMemoryAccountRepository`,
> `FixedFxRateClient`, `currencyOf`). Las pruebas `suspend` usan `runTest`. Toda prueba que use `mockkObject` o
> `mockkStatic` termina con `unmockkAll()` (en `@AfterTest`). El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Mock, stub o fake?** Una respuesta con pruebas.
- Firma: la misma prueba de `TransferService` tres veces: con un *stub* (un `mockk` con `every … returns` y sin
  `verify`), con un mock (`verify` de las llamadas) y con los fakes de la lección
- Casos: las tres pasan. Responde en un comentario: un stub da respuestas; un mock además comprueba cómo lo llamaron;
  un fake es una implementación simple y real (en memoria) y se prueba por estado.

**02 🟢 `every … returns`.** El primer mock.
- Firma: un `mockk<AccountRepository>()` con `every { repo.find("ACC-00001234-82") } returns cuenta`
- Casos: devuelve la cuenta; otra id, sin configurar, lanza `MockKException` (mock estricto).

**03 🟢 `relaxUnitFun`.** Solo lo que devuelve `Unit`.
- Firma: un repositorio `mockk(relaxUnitFun = true)` y otro sin la opción
- Casos: `save` pasa en el primero y lanza en el segundo; `find` sin configurar lanza en los dos.

**04 🟢 `verify` y `exactly`.** Contar llamadas.
- Firma: una transferencia en USD y `verify(exactly = 2) { repo.save(any()) }`
- Casos: pasa; con `exactly = 1` falla (envuelve en `assertFailsWith<AssertionError>` y mira el mensaje).

**05 🟢 `coEvery` para `suspend`.** La tasa.
- Firma: `coEvery { fx.rate(Money.USD, Money.EUR) } returns BigDecimal("0.92")`
- Casos: una transferencia de 100.00 USD acredita 92.00 EUR. Comenta por qué `every { fx.rate(…) }` no compila.

**06 🟢 🎤 ¿Cómo se mockea una función `suspend`?** Una respuesta.
- Firma: `coEvery`, `coVerify` y `coAnswers { delay(…); … }` sobre `FxRateClient`
- Casos: `coAnswers` con `delay(1_000)` dentro de `runTest` no tarda un segundo real (mídelo). Responde en un
  comentario: con las variantes `co…`, que graban la llamada dentro de una corrutina.

**07 🟢 `throws`.** El cliente caído.
- Firma: `coEvery { fx.rate(any(), any()) } throws IllegalStateException("503")`
- Casos: la transferencia lanza `FxUnavailable` con la causa original.

**08 🟢 `slot`.** Capturar un argumento.
- Firma: `val saved = slot<Account>()` y `every { repo.save(capture(saved)) } just Runs`
- Casos: después de una transferencia, `saved.captured` es la cuenta de destino (la última guardada).

**09 🟢 Capturar en una lista.** Todas las llamadas.
- Firma: `capture(mutableListOf<Account>())`
- Casos: dos cuentas guardadas, en el orden en que el servicio las guarda (origen, destino).

**10 🟢 Una clase `final`.** Sin `open`.
- Firma: un `mockk<OrderBook>()` con `every { book.isCrossed() } returns true`
- Casos: devuelve `true`. Comenta qué pedía Mockito antes del *inline mock maker* (Mockito 5 lo trae por defecto).

**11 🟢 `confirmVerified`.** Nada más que eso.
- Firma: una transferencia en otra moneda, `coVerify { fx.rate(USD, EUR) }` y `confirmVerified(fx)`
- Casos: pasa; si el servicio pidiera la tasa dos veces, `confirmVerified` con un solo `coVerify` fallaría (simúlalo con
  un servicio propio que la pide dos veces).

**12 🟢 `answers`.** Una respuesta calculada.
- Firma: `every { repo.find(any()) } answers { cuentas[firstArg()] }`
- Casos: devuelve la cuenta de cada id, y `null` para una desconocida (que el servicio convierte en
  `AccountNotFound`).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué Mockito incomoda en Kotlin?** Con pruebas.
- Firma: una prueba que muestre el `NullPointerException` de un valor de plataforma nulo pasado a un parámetro no
  nullable (`currencyOf(System.getProperty("…"))`, como la lección)
- Casos: el mensaje dice `must not be null`. Responde en un comentario: `when` es palabra reservada (comillas
  invertidas), `any()` devuelve `null` como tipo de plataforma y Kotlin lo chequea antes de la llamada, Mockito no
  conoce `suspend` ni `object`, y las clases `final` pedían el *inline mock maker*.

**14 🟡 `mockkObject(IdGenerator)`.** Ids fijos.
- Firma: `every { IdGenerator.next() } returns "TRF-TEST01"` y una transferencia
- Casos: el comprobante trae ese id; después de `unmockkObject(IdGenerator)` vuelve el contador real.

**15 🟡 La contaminación de `mockkObject`.** Sin limpiar.
- Firma: dos clases de prueba: la primera mockea `IdGenerator` y no limpia; la segunda espera ids `TRF-…` reales
- Casos: según el orden, la segunda falla. Arregla con `unmockkAll()` en `@AfterTest` y explica por qué el singleton
  cambiado es de toda la JVM.

**16 🟡 `mockkStatic` y el nombre del archivo.** `FeesKt`.
- Firma: `mockkStatic(FEES_FILE_CLASS)` y `every { any<Money>().withFee(any()) } returns …`
- Casos: la comisión mockeada; renombra `Fees.kt` en una copia y muestra que el código compila y la prueba falla con
  `ClassNotFoundException`. Alternativa sin cadena: `mockkStatic(Money::withFee)` (compruébalo).

**17 🟡 `relaxed = true` esconde un olvido.** La trampa.
- Firma: un `FxRateClient` relajado sin configurar en una transferencia a EUR
- Casos: acredita 0.00 EUR sin error (lo que mide la lección). Escribe la prueba que lo habría atrapado.

**18 🟡 Orden de llamadas.** `verifyOrder` y `verifySequence`.
- Firma: verifica que el servicio busca las dos cuentas antes de pedir la tasa y guarda después
- Casos: `coVerifyOrder { … }` pasa; explica la diferencia con `verifySequence` (todas y solo esas, en orden).

**19 🟡 Matchers.** `match`, `more`, `eq`.
- Firma: `verify { repo.save(match { it.id == "ACC-00001234-82" && it.balance == Money.of("900.00") }) }`
- Casos: pasa; un matcher de saldo mal escrito falla con un mensaje que dice qué llamadas hubo.

**20 🟡 🎤 Nada se guarda si falla.** Verificar la ausencia.
- Firma: tres fallas (cuenta inexistente, saldo insuficiente, tasa caída) con `verify(exactly = 0) { repo.save(any()) }`
- Casos: las tres pasan. Responde en un comentario por qué verificar que algo **no** pasó es tan importante como lo
  que pasó, y cuándo un fake lo dice mejor.

**21 🟡 La cancelación no se traduce.** `CancellationException`.
- Firma: `coEvery { fx.rate(any(), any()) } throws CancellationException()`
- Casos: sale `CancellationException`, no `FxUnavailable`. Explica qué rompería traducirla (la cancelación
  estructurada de `02-coroutines`).

**22 🟡 Un fake que falla a pedido.** Sin MockK.
- Firma: `class FlakyFxRateClient(val failures: Int) : FxRateClient` que falla las primeras `failures` llamadas
- Casos: con `failures = 1`, la primera transferencia lanza `FxUnavailable` y la segunda pasa; compara con escribirlo
  con `coEvery … throws … andThen …`.

**23 🟡 `returnsMany` y `andThen`.** Respuestas en serie.
- Firma: tres tasas distintas para tres llamadas seguidas
- Casos: tres transferencias acreditan tres montos distintos; una cuarta repite la última respuesta (medido).

**24 🟡 `spyk`.** Un objeto real con una parte cambiada.
- Firma: `spyk(InMemoryAccountRepository(…))` con `every { find("ACC-00009999-99") } returns …`
- Casos: lo no configurado usa el código real; `verify` funciona igual que en un mock.

**25 🟡 Mockear lo que no es tuyo.** La trampa.
- Firma: un mock de `java.sql.ResultSet` para probar un mapeo de filas
- Casos: la prueba pasa aunque el mapeo lea la columna equivocada por nombre (el mock responde lo que le digas).
  Escribe el mismo mapeo probado contra H2 o el contenedor de `testcontainers` y muestra que ahí falla.

**26 🟡 `MockKExtension` y `@MockK`.** Anotaciones.
- Firma: una clase con `@ExtendWith(MockKExtension::class)`, `@MockK lateinit var fx` y `@RelaxedMockK`
- Casos: las mismas pruebas del 05 y del 07; comenta qué gana y qué pierde frente a `mockk()` en una propiedad.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cuándo un fake es mejor que un mock?** Refactorizar sin romper.
- Firma: cambia el servicio para que busque las dos cuentas con un `findAll(ids)` nuevo del repositorio
- Casos: las pruebas con mocks que verificaban `find` se rompen aunque el comportamiento es el mismo; las de fakes
  siguen en verde. Responde en un comentario: el mock acopla la prueba a la implementación; el fake, al contrato.

**28 🟠 Probar el reintento.** Con `coEvery` y tiempo virtual.
- Firma: un `RetryingFxRateClient(delegate, attempts = 3, backoff = 100.ms)` y pruebas con un delegado mockeado
- Casos: dos fallas y un éxito → una tasa, tres llamadas y 300 ms virtuales (`currentTime`); tres fallas → la última
  excepción.

**29 🟠 Un `Clock` inyectado frente a `mockkStatic(Instant::class)`.** Dos formas.
- Firma: un comprobante con fecha; una versión que llama a `Instant.now()` (probada con `mockkStatic`) y otra que
  recibe un `java.time.Clock`
- Casos: las dos con la misma fecha fija; explica por qué el curso prefiere inyectar el reloj.

**30 🟠 Constructores mockeados.** `mockkConstructor`.
- Firma: un servicio que crea internamente un `FixedFxRateClient(…)` y una prueba con `mockkConstructor`
- Casos: la tasa mockeada aplica a toda instancia nueva; luego refactoriza a inyección y borra el `mockkConstructor`.

**31 🟠 Funciones de extensión dentro de un `object`.** Otro `mockkStatic`.
- Firma: una extensión `Money.rounded()` declarada dentro de `object MoneyExt` y la prueba que la mockea
- Casos: `mockkObject(MoneyExt)` + `every { with(MoneyExt) { any<Money>().rounded() } }`; compara con la extensión de
  nivel superior.

**32 🟠 Mocks y corrutinas concurrentes.** Varias transferencias a la vez.
- Firma: 100 transferencias en `async` dentro de `runTest` con un `FxRateClient` mockeado que tarda 50 ms
- Casos: `coVerify(exactly = 100)`; con tiempo virtual, el total es 50 ms y no 5 s (mídelo).

**33 🟠 🎤 ¿Qué se verifica y qué no?** Sobre-especificar.
- Firma: dos versiones de la misma prueba: una que verifica cada llamada y otra que solo verifica el resultado y los
  efectos que importan (lo guardado)
- Casos: cambia el orden interno de dos búsquedas y mira cuál se rompe. Responde en un comentario con tu regla.

**34 🟠 Comisión con `mockkStatic` y con inyección.** Dos diseños.
- Firma: un servicio que cobra `withFee()` al origen, probado con `mockkStatic(FEES_FILE_CLASS)`, y otro que recibe
  `fee: (Money) -> Money`
- Casos: los dos cobran lo esperado; cuenta líneas de prueba y explica cuál preferirías mantener.

**35 🟠 Mensajes de MockK cuando falla.** Leerlos.
- Firma: cinco fallas a propósito (llamada que no ocurrió, argumentos distintos, demasiadas llamadas, orden, llamada no
  configurada) capturadas con `assertFailsWith`
- Casos: guarda los cinco mensajes y anota qué dice cada uno de las llamadas que sí hubo.

**36 🟠 Mocks de `Flow`.** Un cliente de precios.
- Firma: una interfaz `QuoteStream { fun quotes(ticker: String): Flow<Money> }` mockeada con `every … returns flowOf(…)`
  y un consumidor que calcula el máximo
- Casos: el máximo correcto; explica por qué para un `Flow` suele bastar un fake (`flowOf` o un `MutableSharedFlow`).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un fake verificado por contrato.** Que no mienta.
- Firma: una clase abstracta `AccountRepositoryContract` corrida contra `InMemoryAccountRepository` y contra un
  repositorio JDBC sobre el PostgreSQL de `testcontainers`
- Casos: las dos implementaciones pasan el mismo contrato; agrega al fake un comportamiento que el JDBC no tiene y
  muestra que el contrato lo atrapa.

**38 🔴 `every { }` no ejecuta el código real.** Demostrarlo.
- Firma: una clase con un método que cuenta sus ejecuciones reales, mockeada con `spyk`; graba un `every { }` sobre ese
  método y mira el contador
- Casos: grabar no ejecuta el método real (el contador sigue en 0). Explica cómo MockK graba: corre la lambda con
  argumentos de mentira contra un objeto que solo registra la llamada.

**39 🔴 Mockear un `value class`.** Medir.
- Firma: un `@JvmInline value class AccountId(val raw: String)` como parámetro del repositorio y pruebas con `any()`,
  `eq(AccountId("…"))` y `slot<AccountId>()`
- Casos: anota cuáles funcionan en MockK 1.14.13 y cuáles no (medido), y cómo se ve el método en el bytecode
  (nombre con sufijo por el *mangling*).

**40 🔴 Pruebas sin mocks para todo el flujo.** Un banco en memoria.
- Firma: un módulo de prueba con todos los fakes (repositorio, tasas con fallas programables, `IdGenerator` inyectado)
  y diez escenarios de transferencias
- Casos: ninguna prueba usa MockK; compara tiempo y líneas con las mismas pruebas con mocks.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Mini MockK.** Una librería mínima con `mock<T>()`, `every { } returns`, `verify { }` y *matchers*, sobre
proxies dinámicos de Java para interfaces.
- Firma: `mockk/practice/Ex41MiniMock.kt` con `inline fun <reified T : Any> mock(): T`, `every(block) returns valor`,
  `verify(exactly) { }`, `any()` y `eq()`; `Ex41MiniMockTest.kt`
- Reglas: solo `java.lang.reflect.Proxy` (interfaces), sin ByteBuddy ni MockK; las funciones `suspend` de
  `FxRateClient` se ven en el proxy con un parámetro `Continuation` extra (resuélvelo o documenta el límite).
- **Se verifica con:** pruebas que usan la mini librería para probar el `TransferService` (mismos casos que con
  MockK) y una prueba de que la grabación de llamadas dentro de `every { }` no ejecuta el código real.

[↑ Volver al índice](#índice)
