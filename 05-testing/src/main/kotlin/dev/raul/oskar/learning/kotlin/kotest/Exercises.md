# Ejercicios: Kotest — estilos y pruebas basadas en propiedades

<!-- toc -->
## Índice

- [Ejercicios: Kotest — estilos y pruebas basadas en propiedades](#ejercicios-kotest--estilos-y-pruebas-basadas-en-propiedades)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `kotest` · **Dónde se resuelven:** `kotest/practice/ExNN<Nombre>.kt` y su prueba en
> `src/test/kotlin/.../kotest/practice/ExNN<Nombre>Test.kt` · **Correr:** `./gradlew -p 05-testing test --tests '*.kotest.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección (`Generators`, `BookProperties`) y el caso de la sección (`cases`: `Money`, `OrderBook`,
> `Order`, `Trade`, `Side`, `candles`). Las pruebas pueden ser especificaciones de Kotest (`FunSpec`, `StringSpec`…) o
> clases de `kotlin.test`: corren juntas. Cuando una propiedad tiene que fallar a propósito, la prueba la envuelve en
> `shouldThrow<AssertionError>` y mira el mensaje. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 13, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué es una prueba basada en propiedades?** Una respuesta con pruebas.
- Firma: dos pruebas de `Money.plus`: una con tres ejemplos fijos y otra con `checkAll(Generators.usd, Generators.usd)`
  que comprueba la conmutatividad
- Casos: las dos pasan. Responde en un comentario: una prueba de ejemplos fija entradas y salidas; una propiedad fija
  una regla que vale para **toda** entrada y deja que el generador busque el contraejemplo (bordes, negativos, cero).

**02 🟢 Tu primer `FunSpec`.** El libro vacío.
- Firma: `class EmptyBookSpec : FunSpec({ … })` con tres `test(…)`
- Casos: sin órdenes, `bestBid()` y `bestAsk()` son `null`, `isCrossed()` es `false` y `restingQuantity()` es 0.

**03 🟢 El mismo caso en `StringSpec`.** Comparar la sintaxis.
- Firma: `class EmptyBookStringSpec : StringSpec({ "…" { } })` con los casos del 02
- Casos: los mismos. Comenta qué estilo leerías mejor en un PR y por qué el curso no exige ninguno.

**04 🟢 `withData`.** El `@ParameterizedTest` de Kotest.
- Firma: un `withData` de tres `Money.of(texto)` con su `cents` esperado (`"0.01"` → 1, `"12.34"` → 1234,
  `"-5.00"` → -500)
- Casos: cada dato aparece como una prueba con su propio nombre en el reporte (míralo en
  `build/reports/tests/test/index.html`).

**05 🟢 🎤 Kotest frente a JUnit 5.** Una respuesta con pruebas.
- Firma: la misma prueba del libro escrita como clase de `kotlin.test` y como `FunSpec`, en el mismo paquete
- Casos: las dos corren con `./gradlew -p 05-testing test`. Responde en un comentario: Kotest corre **sobre** JUnit
  Platform (es otro motor del mismo lanzador), trae estilos, matchers, propiedades y datos; JUnit 5 trae la extensión
  más usada en Java y lo que asumen las herramientas.

**06 🟢 `shouldBe` y `BigDecimal`.** La escala.
- Firma: tres aserciones sobre `BigDecimal("2.5")` y `BigDecimal("2.50")`: `shouldBe`, `shouldBeEqualIgnoringScale` y
  `Money.of` de los dos
- Casos: la primera falla (envuélvela en `shouldThrow`), las otras dos pasan. Explica por qué `Money` normaliza en
  `of` y no en cada `equals`.

**07 🟢 Un `Arb` de montos.** Con el rango que importa.
- Firma: `val smallUsd: Arb<Money>` entre 0.01 y 100.00
- Casos: 1 000 muestras dentro del rango y todas con escala 2 (`checkAll`).

**08 🟢 `forAll` frente a `checkAll`.** Booleano frente a aserciones.
- Firma: la propiedad "`ofCents(c).cents == c`" escrita con los dos
- Casos: las dos pasan. Haz que fallen cambiando la regla y compara los mensajes: ¿cuál dice qué esperaba?

**09 🟢 La semilla.** Reproducir.
- Firma: dos llamadas a `Generators.orderSequence().take(10, RandomSource.seeded(…))` con la misma semilla
- Casos: dan las mismas secuencias; con otra semilla, no. Explica por qué una prueba que falla imprime su semilla.

**10 🟢 `beforeTest` y el aislamiento.** Medirlo.
- Firma: un `FunSpec` con un contador de la clase, un `beforeTest { }` que lo incrementa y tres pruebas que lo leen
- Casos: el contador llega a 1, 2 y 3 (una sola instancia, `SingleInstance`). Cambia `isolationMode` a
  `InstancePerRoot` y anota lo que cambia.

**11 🟢 Contar las muestras.** ¿Cuántas corre `checkAll`?
- Firma: un contador dentro de `checkAll(Generators.cents) { }` sin número de iteraciones
- Casos: anota el número por defecto (medido, no de memoria) y cámbialo con `checkAll(5_000, …)`.

**12 🟢 `Arb.enum` y `Arb.bind`.** Una orden suelta.
- Firma: `val anyOrder: Arb<Order>` con id fijo en 1
- Casos: aparecen los dos lados en 200 muestras; ninguna orden con precio o cantidad no positivos (si `Order` lanza
  en `init`, el generador está mal).

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué es el *shrinking*?** Verlo en acción.
- Firma: la propiedad falsa "`a + b` nunca pasa de 1 000.00" sobre dos `Arb` de montos positivos, con
  `PropTestConfig(seed = 1)`
- Casos: el mensaje trae el valor original y el reducido (`shrunk from`). Responde en un comentario: al fallar, Kotest
  prueba candidatos más chicos del mismo valor hasta el mínimo que sigue fallando, para que leas un caso pequeño.

**14 🟡 `a + b - b == a`.** Y lo que no es.
- Firma: la propiedad con `Generators.usd`, y otra con `Money.convert` ida y vuelta (`USD → EUR → USD` a 0.92 y
  1/0.92)
- Casos: la primera pasa siempre; la segunda falla por redondeo. Documenta el contraejemplo mínimo que encontró
  Kotest y por qué es esperable.

**15 🟡 Una propiedad del dominio, no "no lanza".** Corregir una.
- Firma: reemplaza `BookProperties.doesNotThrow` por una propiedad que falle con `BookProperties.buggyRule`
- Casos: pasa con el libro correcto y falla con el roto. Explica qué no decía la original.

**16 🟡 El precio de ejecución.** Una propiedad nueva.
- Firma: "toda ejecución ocurre al precio de la orden que estaba en el libro" sobre `Generators.orderSequence()`
- Casos: 1 000 secuencias en verde. Siembra un error (ejecutar al precio de la orden entrante) y comprueba que falla.

**17 🟡 La ejecución no supera ninguna orden.** Otra propiedad.
- Firma: para cada orden, la suma de lo que ejecutó no pasa de su cantidad
- Casos: en verde con el libro correcto; un libro que no descuenta lo ejecutado la rompe.

**18 🟡 `DescribeSpec` con `withData` anidado.** Una tabla de cruces.
- Firma: `describe` por lado y `withData` de pares (precio entrante, precio en el libro, ¿ejecuta?)
- Casos: al menos seis filas, con el precio igual en las dos direcciones.

**19 🟡 🎤 ¿Qué encuentra una propiedad que no encuentra un ejemplo?** Con un error real.
- Firma: un `candles` con un error sembrado en el borde del intervalo (`atMillis / bucket` mal redondeado para tiempos
  justo en el límite) y dos pruebas: tres ejemplos a mano y una propiedad ("cada tick cae en la vela cuyo intervalo lo
  contiene")
- Casos: los ejemplos pasan y la propiedad falla. Responde en un comentario con el contraejemplo.

**20 🟡 `Arb` con dependencia entre campos.** Ventas por encima de las compras.
- Firma: un `Arb<List<Order>>` donde toda venta tiene precio mayor que toda compra (`flatMap` o `bind`)
- Casos: con esas secuencias no hay ninguna ejecución (propiedad); explica para qué sirve un generador así.

**21 🟡 `Exhaustive`.** Cuando los casos son pocos.
- Firma: `checkAll(Exhaustive.enum<Side>(), Exhaustive.collection(listOf(9_999L, 10_000L, 10_001L)))` contra una venta
  a 10 000 en el libro
- Casos: corre exactamente 6 combinaciones (cuéntalas); explica cuándo conviene `Exhaustive` en vez de `Arb`.

**22 🟡 Bordes asegurados.** `edgecases`.
- Firma: un `Arb<Long>` de cantidades con `Arb.long(1L..1_000L)` e imprime los *edge cases* que Kotest agrega
- Casos: anota cuáles aparecen (1, 1 000…) y en qué proporción de las muestras.

**23 🟡 Clasificar las muestras.** ¿Qué está probando de verdad?
- Firma: en la propiedad "nunca queda cruzado", cuenta cuántas secuencias tuvieron al menos una ejecución
  (`collect` o `classify` de Kotest, o un contador propio)
- Casos: más del 50 % con ejecución; si baja de eso al ensanchar el rango de precios, explícalo.

**24 🟡 Una propiedad sobre `Money.ofCents`.** El signo.
- Firma: `Money.ofCents(-c) == Money.zero() - Money.ofCents(c)` para todo `c`
- Casos: 10 000 valores; incluye `Long.MIN_VALUE`? Explica qué pasa con él (o restringe el rango y di por qué).

**25 🟡 `BehaviorSpec` para el caso.** Given/When/Then.
- Firma: dado un libro con dos ventas al mismo precio, cuando llega una compra que cubre una y media, entonces…
- Casos: dos `then` (las ejecuciones y lo que queda en el libro), sin repetir la preparación.

**26 🟡 Sin `useJUnitPlatform()`.** Reproducir la trampa.
- Firma: copia el `build.gradle.kts` a un directorio temporal sin `useJUnitPlatform()` y corre una especificación que
  falla
- Casos: el build sale verde y el reporte dice 0 pruebas. Anota el mensaje (o la ausencia de mensaje) de Gradle.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 El aislamiento de Kotest frente a JUnit.** Con pruebas.
- Firma: una lista mutable en la clase, en `SingleInstance` y en `InstancePerRoot`, y una clase de `kotlin.test` igual
- Casos: los tres comportamientos medidos. Responde en un comentario: JUnit crea una instancia por método; Kotest, por
  defecto, una por especificación; `InstancePerTest` e `InstancePerLeaf` quedaron con `@SoftDeprecated` en Kotest 6 (compruébalo en la versión fijada).

**28 🟠 Un `Arb` propio con su *shrinker*.** Montos.
- Firma: `arbitrary(shrinker) { rs -> … }` para `Money` en USD, con un `Shrinker<Money>` que divide los centavos por 2
  y prueba también 0.01
- Casos: la propiedad falsa del 13 se reduce a un valor menor que con `Generators.usd`; compara los dos.

**29 🟠 La semilla en el error.** Fijarla al investigar.
- Firma: una propiedad que falla con datos al azar; copia la semilla del mensaje a `PropTestConfig(seed = …)`
- Casos: con la semilla fijada falla siempre en el mismo valor (dos corridas); sin semilla, el valor cambia.

**30 🟠 Una propiedad con estado: modelo de referencia.** El libro contra uno tonto.
- Firma: un `NaiveBook` (lista de órdenes que busca la mejor en cada paso, sin `TreeMap`) y la propiedad "las
  ejecuciones de `OrderBook` y de `NaiveBook` son iguales para toda secuencia"
- Casos: 2 000 secuencias en verde; siembra un error en uno y comprueba que la propiedad lo encuentra.

**31 🟠 Propiedades de `candles`.** Tres.
- Firma: un `Arb<List<Tick>>` de un ticker y las propiedades: `low <= open, close <= high`; la suma de `ticks` de las
  velas = número de ticks; las velas están ordenadas por inicio
- Casos: 5 000 listas cada una.

**32 🟠 Datos con nombre legible.** `WithDataTestName`.
- Firma: un `withData` sobre órdenes cuyo nombre en el reporte sea `"BUY 5 @ 100.00"` y no el `toString`
- Casos: los nombres aparecen así en el reporte; dos datos con el mismo nombre: ¿qué hace Kotest? (medido).

**33 🟠 🎤 ¿Cuándo no usar pruebas basadas en propiedades?** Con un ejemplo.
- Firma: una regla de negocio con una sola salida esperada (la comisión de 25 puntos básicos de `100.00` es `0.25`) en
  propiedad y en ejemplo
- Casos: la propiedad termina reimplementando el cálculo. Responde en un comentario: cuando la única forma de decir
  "lo correcto" es repetir el algoritmo, un ejemplo con el valor conocido es mejor; las propiedades brillan con
  invariantes, ida y vuelta y modelos de referencia.

**34 🟠 Tiempo de las propiedades.** Medir.
- Firma: la propiedad "nunca queda cruzado" con 1 000, 10 000 y 100 000 secuencias, midiendo cada una
- Casos: una tabla en el comentario; elige cuántas iteraciones van en la suite normal y cuántas en una corrida larga
  (una tarea de Gradle o una variable de entorno).

**35 🟠 El shrinking de listas.** Por qué se queda en 6.
- Firma: reproduce la prueba `la propiedad lo encuentra y lo achica…` de la lección e imprime los pasos de shrinking
  (`PropertyTesting.shouldPrintShrinkSteps = true`)
- Casos: describe qué candidatos prueba el *shrinker* de `Arb.list` (del principio, del final, mitades) y por qué no
  quita órdenes del medio.

**36 🟠 Propiedades `suspend`.** Con corrutinas.
- Firma: un `FxRateClient` falso con demora (`delay`) y la propiedad "convertir y volver con la tasa inversa no se
  aleja más de 0.01" dentro de `checkAll`
- Casos: `checkAll` acepta la lambda `suspend`; con `runTest` y tiempo virtual tarda milisegundos (mídelo).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Pruebas de estado con comandos.** Secuencias de operaciones.
- Firma: un `Arb<List<Command>>` (`Submit(order)`, `CancelBest(side)`) y una función `cancelBest` agregada a tu copia
  del libro; la propiedad "el libro nunca queda cruzado y la cantidad se conserva contando lo cancelado"
- Casos: 5 000 secuencias; el *shrinking* reduce una falla sembrada en `cancelBest`.

**38 🔴 Un generador de ticks realista.** Paseo aleatorio.
- Firma: un `Arb<List<Tick>>` que haga un paseo aleatorio del precio (cada tick cambia ±1 %) con tiempos crecientes
- Casos: la propiedad del 31 en verde; el *shrinking* devuelve listas que siguen siendo paseos válidos (sin tiempos
  desordenados).

**39 🔴 Configuración global de Kotest.** `ProjectConfig`.
- Firma: un `AbstractProjectConfig` (busca cómo lo detecta Kotest 6) que fije las iteraciones por defecto y el modo
  de aislamiento
- Casos: una propiedad sin número de iteraciones corre las que dice la configuración; una especificación que no dice
  nada usa el modo configurado (medido).

**40 🔴 Propiedades de `TransferService`.** Con fakes.
- Firma: un `Arb` de transferencias entre tres cuentas (montos y monedas al azar) aplicado con los fakes de la lección
  `mockk`
- Casos: la suma de saldos en USD se conserva cuando todo es USD; nunca queda un saldo negativo; una transferencia que
  falla no cambia ningún saldo.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Propiedades del motor de emparejamiento.** Generadores de secuencias de órdenes (`Arb` propio) contra el motor.
- Firma: `kotest/practice/Ex41MatchingProperties.kt` con un `Arb<List<Order>>` propio (con su `Shrinker` que quite
  órdenes de cualquier posición y renumere los ids) y `Ex41MatchingPropertiesTest.kt`
- Reglas: el motor es `OrderBook` de `cases` (la copia de esta sección del motor de `02 · channels`); el error
  sembrado puede ser el de `BookProperties.buggyRule` u otro tuyo.
- **Se verifica con:** las tres propiedades del caso con 10 000 secuencias cada una, y un error sembrado a propósito
  en el motor que Kotest encuentra y reduce a una secuencia de dos o tres órdenes.

[↑ Volver al índice](#índice)
