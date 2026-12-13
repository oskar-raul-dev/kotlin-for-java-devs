# 02 · `gof` — Qué patrones desaparecen en Kotlin

<!-- toc -->
## Índice

- [02 · `gof` — Qué patrones desaparecen en Kotlin](#02--gof--qué-patrones-desaparecen-en-kotlin)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Los patrones no desaparecen: los absorbe el lenguaje](#1-los-patrones-no-desaparecen-los-absorbe-el-lenguaje)
    - [2. Strategy: una función](#2-strategy-una-función)
    - [3. Decorator: delegación con `by`](#3-decorator-delegación-con-by)
    - [4. Visitor: `sealed` + `when`, y el problema de la expresión](#4-visitor-sealed--when-y-el-problema-de-la-expresión)
    - [5. Builder y factorías](#5-builder-y-factorías)
    - [6. Singleton: `object` es estado global](#6-singleton-object-es-estado-global)
    - [7. Template method y Observer](#7-template-method-y-observer)
    - [8. Cuándo escribir el patrón completo](#8-cuándo-escribir-el-patrón-completo)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `07-design` · **Paquete:** `dev.raul.oskar.learning.kotlin.gof` (Java en `gof.java`) · **Caso:** Ambos (comisiones y libro de órdenes del Mercado, ledger del Banco)
**Enlaces:** [temario](../../Temario.md#07--gof--qué-patrones-desaparecen-en-kotlin) · [ejercicios](../../../07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/gof/Exercises.md) · [código Kotlin](../../../07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/gof/) · [código Java](../../../07-design/src/main/java/dev/raul/oskar/learning/kotlin/gof/java/) · [pruebas](../../../07-design/src/test/kotlin/dev/raul/oskar/learning/kotlin/gof/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A reconocer qué patrones de diseño clásicos (los del libro de la "banda de los cuatro") ya trae Kotlin y se escriben en
una línea, cuáles cambian de forma y cuáles siguen igual. Cuatro patrones vienen en las dos versiones, Java en
`src/main/java` y Kotlin, con la misma batería de pruebas corriendo contra las dos.

[↑ Volver al índice](#índice)

## Teoría

### 1. Los patrones no desaparecen: los absorbe el lenguaje

Un patrón de diseño es una solución con nombre a un problema que se repite. Muchos de los de 1994 existen porque Java
(y C++) no tenían funciones como valores, delegación o tipos sellados. Cuando el lenguaje los trae, la intención sigue
y el código se achica:

| Patrón | Java 21 | Kotlin | En la lección |
|---|---|---|---|
| Singleton | Constructor privado + `getInstance()` | `object` | `FeeSchedule`, `FeeScheduleJava` |
| Strategy | Interfaz + una clase por regla | Lambda o `fun interface` | `CommissionRule`, `CommissionsJava` |
| Decorator | Reenviar a mano cada método | Delegación `by` | `AuditedLedger`, `AuditedLedgerJava` |
| Visitor | `accept` + interfaz `Visitor` (doble despacho) | `sealed` + `when` | `OrderCommand`, `CommandsJava` |
| Builder | Clase `Builder` con setters encadenados | Parámetros con nombre y por defecto | `OrderTicket`, `OrderTicketJava` |
| Factory method | Método estático | `companion object { fun of() }` | `Ticker` |
| Template method | Clase abstracta con método `protected abstract` | Función de orden superior | `audited` |
| Observer | Lista de listeners | `Flow`/`StateFlow` | `PriceFeed`, `alertsAbove` |

→ [Design patterns (refactoring.guru)][guru] · [*(es)*][guru-es]

[↑ Volver al índice](#índice)

### 2. Strategy: una función

En Java, cada regla de comisión es una clase que implementa una interfaz (`CommissionsJava.Flat`, `Percent`, `Tiered`).
En Kotlin, `CommissionRule` es una `fun interface`: se instancia con una lambda (`flat`, `percentOf("0.5")`) y se compone
con funciones (`tiered`). Desde Java es una interfaz común, así que las clases Java la implementan sin cambios (prueba
parametrizada `strategy - the same commissions from Java classes and Kotlin lambdas`). La trampa: una lambda no tiene
nombre; en un log o en el depurador aparece como `…StrategyKt$$Lambda/0x…`. Si la estrategia tiene identidad (se
configura con un texto, se audita), un `enum` con nombre que delega en la lambda (`NamedCommission`, con `by`) da lo
mejor de los dos (prueba `a lambda strategy loses its name and an enum keeps it`). → [Functional interfaces][fun]

[↑ Volver al índice](#índice)

### 3. Decorator: delegación con `by`

Un decorador envuelve un objeto con la misma interfaz y cambia parte del comportamiento. En Java hay que reenviar a
mano **cada** método, también los que no se decoran (`AuditedLedgerJava`); si la interfaz gana un método, todos los
decoradores tienen que acordarse de reenviarlo. `class AuditedLedger(inner, audit) : Ledger by inner` genera los
reenvíos y solo se escribe `post`. El riesgo es el inverso: un método nuevo de la interfaz se reenvía solo, aunque
debiera decorarse (ejercicio 29). → [Delegation][delegation]

[↑ Volver al índice](#índice)

### 4. Visitor: `sealed` + `when`, y el problema de la expresión

El Visitor existe para agregar operaciones a una jerarquía sin tocarla, con doble despacho (`accept` llama al método
del visitante que corresponde al tipo). Con un `sealed interface OrderCommand`, cada operación es una función con un
`when` exhaustivo (`apply`, `describe`): agregar una operación es barato y el compilador garantiza que se cubren todos
los tipos. A cambio, agregar un **tipo** obliga a tocar cada `when`: es el problema de la expresión visto del otro lado
(el Visitor clásico tiene el mismo costo; una jerarquía con métodos virtuales, el opuesto). → [Sealed classes][sealed],
[Expression problem][expression]

[↑ Volver al índice](#índice)

### 5. Builder y factorías

Un Builder resuelve dos problemas de Java: muchos parámetros opcionales y validar al final. Los parámetros con nombre y
por defecto resuelven el primero, y el bloque `init` el segundo, que además corre también en `copy` (`OrderTicket`
frente a `OrderTicketJava`). Un builder sigue teniendo sentido cuando se construye en pasos o con estructura anidada:
entonces es un DSL (ejercicio 23, `01 · dsl`). Para factorías, una función con nombre en el `companion` dice que puede
normalizar o devolver una instancia existente; `operator fun invoke` hace lo mismo con cara de constructor:
`Ticker("nvda")` devuelve una instancia cacheada, algo que un constructor nunca hace, y eso confunde (prueba `operator
invoke makes a factory look like a constructor`). → [Object declarations][objects]

[↑ Volver al índice](#índice)

### 6. Singleton: `object` es estado global

`object FeeSchedule` es un singleton seguro entre hilos y perezoso (se inicializa al primer uso, como un *holder* de
Java), sin `getInstance()`. Pero sigue siendo estado global: quien lo usa directo (`feeWithGlobalSchedule`) solo se
prueba cambiando el estado global y restaurándolo, y dos pruebas en paralelo se pisan. Recibir la dependencia
(`feeWith(notional) { … }`) lo resuelve; el `object` queda como valor por defecto en el borde (prueba `an object
singleton is global state …`). Es la misma razón por la que los frameworks de DI existen (`12 · di`).

[↑ Volver al índice](#índice)

### 7. Template method y Observer

El método plantilla fija el algoritmo y deja huecos a las subclases. Con funciones de orden superior, el hueco es un
parámetro: `audited(operation, log) { … }` abre, ejecuta, registra éxito o fallo y relanza (`inline`, así que no crea
un objeto por llamada). El Observer clásico mantiene una lista de listeners y cada uno debe desuscribirse (la fuga del
que se olvida); con `StateFlow`, colectar suscribe y cancelar la corrutina desuscribe (`alertsAbove` con `take(2)`,
prueba `observer - collecting a StateFlow subscribes …`). `StateFlow` conserva solo el último valor (un suscriptor lento
puede perderse intermedios); para no perder ninguno se usa `SharedFlow` (ejercicio 15, `02 · hotflows`). →
[Flow][flow]

[↑ Volver al índice](#índice)

### 8. Cuándo escribir el patrón completo

Escribir la versión Java de un patrón en Kotlin "por si acaso" agrega clases que el lenguaje ya resolvía. La pregunta
de revisión es si la forma corta pierde algo que importa: un nombre (Strategy con `enum`), estado propio (Strategy con
clase, ejercicio 30), una interfaz que un tercero implementa (Adapter como clase), o pasos de construcción (Builder como
DSL). Si no pierde nada, la forma corta gana.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 07-design run -Plesson=gof
./gradlew -p 07-design test --tests '*.gof.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Strategy.kt` al lado de `gof/java/CommissionsJava.java`.
2. `Visitor.kt` al lado de `CommandsJava.java`.
3. `Decorator.kt` al lado de `AuditedLedgerJava.java`.
4. `Creation.kt` al lado de `OrderTicketJava.java` y `FeeScheduleJava.java`.
5. `Observer.kt`.
6. `GofTest.kt` (las pruebas parametrizadas Java/Kotlin) y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Strategy.kt` / `CommissionsJava.java` | Strategy como lambda y `fun interface`, y como clases Java; el `enum` con nombre | `CommissionRule`, `flat`, `percentOf`, `tiered`, `NamedCommission`, `CommissionsJava.Flat`, `Percent`, `Tiered` | `GofTest` (`strategy - the same commissions …`, `a lambda strategy loses its name …`) |
| `Visitor.kt` / `CommandsJava.java` | Command + Visitor: `sealed` + `when` frente a doble despacho | `OrderCommand`, `apply`, `describe`, `CommandsJava.Command`, `Visitor`, `Applier` | `GofTest` (`visitor - a sealed when and a Java visitor build the same book`, `a second operation over the sealed hierarchy …`) |
| `Decorator.kt` / `AuditedLedgerJava.java` | Decorator con `by` frente a reenvío manual | `Ledger`, `InMemoryLedger`, `AuditedLedger`, `AuditedLedgerJava` | `GofTest` (`decorator - audits posts and forwards everything else`) |
| `Creation.kt` / `OrderTicketJava.java` / `FeeScheduleJava.java` | Builder, Factory method, Singleton y Template method | `OrderTicket`, `Ticker`, `FeeSchedule`, `feeWithGlobalSchedule`, `feeWith`, `audited`, `OrderTicketJava`, `FeeScheduleJava` | `GofTest` (`builder - named parameters …`, `operator invoke makes a factory …`, `an object singleton is global state …`, `template method is a higher-order function`) |
| `Observer.kt` | Observer con `StateFlow` | `PriceFeed`, `alertsAbove` | `GofTest` (`observer - collecting a StateFlow subscribes …`) |
| `Main.kt` | El recorrido | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Functional (SAM) interfaces][fun], [Delegation][delegation], [Sealed classes][sealed], [Object declarations][objects]
  y [Flow][flow] (kotlinlang.org).

**Lecturas**

- [Design patterns][guru] (refactoring.guru, también en [español][guru-es] *(es)*): cada patrón con su intención y
  estructura, para comparar con la versión Kotlin.
- [Expression problem][expression] (Wikipedia): el porqué del costo de `sealed` frente al Visitor.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código Kotlin y Java (cuatro patrones en las dos versiones) y 12 pruebas; 40 ejercicios más el ⚡ (6 🎤;
  B9, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección; el ⚡ completa los ocho patrones.

[guru]: https://refactoring.guru/design-patterns
[guru-es]: https://refactoring.guru/es/design-patterns
[fun]: https://kotlinlang.org/docs/fun-interfaces.html
[delegation]: https://kotlinlang.org/docs/delegation.html
[sealed]: https://kotlinlang.org/docs/sealed-classes.html
[objects]: https://kotlinlang.org/docs/object-declarations.html
[flow]: https://kotlinlang.org/docs/flow.html
[expression]: https://en.wikipedia.org/wiki/Expression_problem

[↑ Volver al índice](#índice)
