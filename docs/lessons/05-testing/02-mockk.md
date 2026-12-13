# 02 · `mockk` — MockK, incluido `coEvery`

<!-- toc -->
## Índice

- [02 · `mockk` — MockK, incluido `coEvery`](#02--mockk--mockk-incluido-coevery)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Mock, stub y fake](#1-mock-stub-y-fake)
    - [2. Por qué MockK y no Mockito](#2-por-qué-mockk-y-no-mockito)
    - [3. `every` graba una llamada](#3-every-graba-una-llamada)
    - [4. Funciones `suspend`: `coEvery` y `coVerify`](#4-funciones-suspend-coevery-y-coverify)
    - [5. Capturar argumentos: `slot` y listas](#5-capturar-argumentos-slot-y-listas)
    - [6. `object` y funciones de nivel superior](#6-object-y-funciones-de-nivel-superior)
    - [7. La trampa del mock relajado](#7-la-trampa-del-mock-relajado)
    - [8. No mockear lo que no es tuyo](#8-no-mockear-lo-que-no-es-tuyo)
    - [9. MockK en el JDK 21](#9-mockk-en-el-jdk-21)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `05-testing` · **Paquete:** `dev.raul.oskar.learning.kotlin.mockk` · **Caso:** Banco (el `TransferService`)
**Enlaces:** [temario](../../Temario.md#05--mockk--mockk-incluido-coevery) · [ejercicios](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/mockk/Exercises.md) · [código](../../../05-testing/src/main/kotlin/dev/raul/oskar/learning/kotlin/mockk/) · [pruebas](../../../05-testing/src/test/kotlin/dev/raul/oskar/learning/kotlin/mockk/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A aislar el `TransferService` del Banco de sus dependencias con MockK — incluidas funciones `suspend`, un `object` y
una función de extensión de nivel superior — y a saber cuándo un *fake* escrito a mano es mejor que un mock.

[↑ Volver al índice](#índice)

## Teoría

### 1. Mock, stub y fake

Los tres son *dobles de prueba* (Gerard Meszaros), y la diferencia importa en una entrevista y en el diseño:

- **Stub:** da respuestas preparadas (`every { repo.find(id) } returns cuenta`) y no se le pregunta nada después.
- **Mock:** además se **verifica** cómo lo llamaron (`verify(exactly = 1) { … }`): la prueba comprueba comportamiento.
- **Fake:** una implementación de verdad, simple (en memoria): `InMemoryAccountRepository` y `FixedFxRateClient`. Se
  prueba por **estado** (qué quedó guardado), no por el guion de llamadas.

Un mock acopla la prueba a cómo el código usa su dependencia: si mañana el servicio busca las dos cuentas con una sola
llamada, las pruebas con `verify(find)` se rompen aunque el comportamiento sea el mismo. Un fake acopla al contrato.
Por eso los puertos propios y chicos suelen probarse mejor con fakes (prueba `the same rules with fakes…`), y los
mocks quedan para lo que es caro o imposible de reproducir (una falla del proveedor, un número exacto de llamadas
remotas). → [Mocks Aren't Stubs][fowler]

[↑ Volver al índice](#índice)

### 2. Por qué MockK y no Mockito

Mockito es de Java y se nota desde Kotlin:

- `when` es palabra reservada: hay que escribir `` `when`(fx.rate(…)).thenReturn(…) ``.
- `any()` devuelve `null`. Desde Kotlin ese `null` llega como tipo de plataforma (`T!`), y al pasarlo a un parámetro
  no nullable Kotlin inserta un chequeo **antes** de la llamada: `NullPointerException` sin llegar al mock. La prueba
  `Mockito's any() trap…` reproduce el mecanismo con un método Java cualquiera que devuelve `null`
  (`currencyOf(System.getProperty(…))`): el mensaje dice `must not be null`.
- Mockito no conoce `suspend` (el parámetro `Continuation` oculto), ni `object`, ni funciones de nivel superior.
- Todas las clases de Kotlin son `final`: Mockito necesitaba el *inline mock maker* (por defecto desde Mockito 5).

MockK está escrito para Kotlin: DSL con lambdas, `co…` para `suspend`, `mockkObject`, `mockkStatic`, y mockea clases
`final` (prueba `final classes are mocked…`, sobre `OrderBook`). → [MockK][mockk], [Mockito][mockito]

[↑ Volver al índice](#índice)

### 3. `every` graba una llamada

`every { fx.rate(USD, EUR) } returns BigDecimal("0.92")` no llama al cliente real: MockK corre la lambda contra el
mock en modo grabación, con los argumentos (o *matchers* como `any()`, `eq()`, `match { }`) que se le dieron, y
registra la respuesta. `verify { }` hace lo mismo para comprobar. Un mock **estricto** (el defecto) lanza
`MockKException` ante una llamada que nadie configuró (prueba `a strict mock fails…`); `relaxUnitFun = true` acepta
las que devuelven `Unit` (el `save` del repositorio de `MockkTest`). → [MockK: DSL][mockk-gh]

[↑ Volver al índice](#índice)

### 4. Funciones `suspend`: `coEvery` y `coVerify`

`FxRateClient.rate` es `suspend`. `every { }` recibe una lambda normal y no puede llamarla: no compila. `coEvery { }`,
`coVerify { }`, `coAnswers { }` reciben lambdas `suspend` y graban dentro de una corrutina (pruebas
`another currency - the rate is requested exactly once…` y `a client failure becomes FxUnavailable…`, con `runTest`).
`confirmVerified(fx)` asegura que no hubo otras llamadas además de las verificadas.

La cancelación no se trata como una falla del proveedor: `TransferService.rateOf` relanza la `CancellationException`
en vez de envolverla en `FxUnavailable` (prueba `cancellation is not translated…`), por la cancelación estructurada
de `02-coroutines`.

[↑ Volver al índice](#índice)

### 5. Capturar argumentos: `slot` y listas

El `ArgumentCaptor` de Mockito es `slot<T>()` + `capture(slot)` (guarda el **último** valor) o `capture(lista)`
(guarda todos, en orden). La prueba `slot and capture…` comprueba que el servicio guarda origen y luego destino. Para
comprobar un argumento sin capturarlo, `match { it.id == … }`.

[↑ Volver al índice](#índice)

### 6. `object` y funciones de nivel superior

- `mockkObject(IdGenerator)` reemplaza un singleton: `every { IdGenerator.next() } returns "TRF-FIXED"`. El cambio es
  de **toda la JVM**: sin `unmockkAll()` (en `@AfterTest`), la siguiente prueba que use ids reales los recibe falsos
  según el orden de ejecución (prueba `mockkObject replaces a singleton…`).
- Una función de extensión de nivel superior (`Money.withFee` en `Fees.kt`) es, en el bytecode, un método estático
  de la clase `FeesKt`. `mockkStatic(FEES_FILE_CLASS)` la encuentra **por nombre**: si el archivo se renombra, el
  código compila y la prueba falla en ejecución con `ClassNotFoundException` (prueba `mockkStatic on a top-level
  extension…`). `mockkStatic(Money::withFee)` evita la cadena.

En los dos casos la mejor salida suele ser no necesitarlo: inyectar un generador de ids o una función de comisión.

[↑ Volver al índice](#índice)

### 7. La trampa del mock relajado

`mockk(relaxed = true)` responde a todo con valores "vacíos": 0, `""`, listas vacías, otro mock. Medido con MockK
1.14.13: un `BigDecimal` sin configurar sale como 0, y la transferencia a EUR acredita 0.00 sin ningún error (prueba
`a relaxed mock answers everything…`). Un olvido de configuración pasa en silencio. Relajado solo para dependencias
cuya respuesta no importa (un *logger*), nunca para la que decide el resultado.

[↑ Volver al índice](#índice)

### 8. No mockear lo que no es tuyo

Un mock de `ResultSet`, de un cliente HTTP o de un SDK responde lo que la prueba le dice, no lo que hace el sistema
real: la prueba pasa y producción falla (una columna mal nombrada, un código de estado inesperado). Para tipos ajenos
conviene un fake propio detrás de un puerto propio, o una prueba de integración contra el sistema real
(`testcontainers`). Es el consejo de *Growing Object-Oriented Software, Guided by Tests* ("only mock types you own").

[↑ Volver al índice](#índice)

### 9. MockK en el JDK 21

MockK instala ByteBuddy como agente de la JVM en caliente. El JDK 21 avisa (JEP 451) y una versión futura lo
prohibirá por defecto; el `build.gradle.kts` de la sección pasa `-XX:+EnableDynamicAgentLoading` a las pruebas y a
`run` (medido: con la opción, el aviso desaparece). → [JEP 451][jep451]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 05-testing run -Plesson=mockk
./gradlew -p 05-testing test --tests '*.mockk.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `cases/Bank.kt`: el `TransferService`, sus puertos (`AccountRepository`, `FxRateClient`) e `IdGenerator`.
2. `Fakes.kt`: los fakes y `currencyOf` (el mecanismo del `any()` de Mockito).
3. `Fees.kt`: la extensión de nivel superior y el nombre de su clase.
4. `MockkTest.kt`: cada regla del servicio y cada trampa.
5. `Main.kt`: un fake y un mock en la misma transferencia.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `cases/Bank.kt` | El servicio que se aísla y sus puertos | `TransferService`, `AccountRepository`, `FxRateClient`, `IdGenerator`, `FxUnavailable`, `TransferReceipt` | `MockkTest` (todas) |
| `Fakes.kt` | Fakes en memoria y el NPE de un valor de plataforma | `InMemoryAccountRepository`, `FixedFxRateClient`, `currencyOf` | `MockkTest` (`the same rules with fakes…`, `Mockito's any() trap…`) |
| `Fees.kt` | Una extensión de nivel superior y su clase `FeesKt` | `withFee`, `FEES_FILE_CLASS` | `MockkTest` (`mockkStatic on a top-level extension…`) |
| `Main.kt` | Fake y mock en la demo | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [MockK][mockk] (guía) y [su repositorio][mockk-gh]: `every`, `coEvery`, `slot`, `mockkObject`, `mockkStatic`,
  `relaxed`, `confirmVerified`.
- [Mockito][mockito]: para comparar con lo que se usa en Java.
- [JEP 451: Prepare to Disallow the Dynamic Loading of Agents][jep451].

**Lecturas**

- [Mocks Aren't Stubs][fowler] (Martin Fowler): pruebas de estado frente a pruebas de comportamiento.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 12 pruebas; 40 ejercicios más el ⚡ (6 🎤; B8, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[mockk]: https://mockk.io/
[mockk-gh]: https://github.com/mockk/mockk
[mockito]: https://site.mockito.org/
[fowler]: https://martinfowler.com/articles/mocksArentStubs.html
[jep451]: https://openjdk.org/jeps/451

[↑ Volver al índice](#índice)
