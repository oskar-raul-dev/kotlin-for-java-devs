# 04 · `architecture` — Hexagonal + DDD

<!-- toc -->
## Índice

- [04 · `architecture` — Hexagonal + DDD](#04--architecture--hexagonal--ddd)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Puertos y adaptadores](#1-puertos-y-adaptadores)
    - [2. La regla de dependencias, comprobada](#2-la-regla-de-dependencias-comprobada)
    - [3. `internal` no es visibilidad de paquete](#3-internal-no-es-visibilidad-de-paquete)
    - [4. El agregado: invariantes donde están los datos](#4-el-agregado-invariantes-donde-están-los-datos)
    - [5. Eventos de dominio](#5-eventos-de-dominio)
    - [6. Outbox: al menos una vez, nunca nunca](#6-outbox-al-menos-una-vez-nunca-nunca)
    - [7. Dos agregados en una transacción](#7-dos-agregados-en-una-transacción)
    - [8. El motor de emparejamiento como núcleo puro](#8-el-motor-de-emparejamiento-como-núcleo-puro)
    - [9. Bloqueo optimista en el adaptador](#9-bloqueo-optimista-en-el-adaptador)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `07-design` · **Paquete:** `dev.raul.oskar.learning.kotlin.architecture` (`domain`, `application`, `adapters`) · **Caso:** Ambos (ledger del Banco, motor de emparejamiento del Mercado)
**Enlaces:** [temario](../../Temario.md#07--architecture--hexagonal--ddd) · [ejercicios](../../../07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/Exercises.md) · [código](../../../07-design/src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/) · [pruebas](../../../07-design/src/test/kotlin/dev/raul/oskar/learning/kotlin/architecture/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A separar el dominio de la infraestructura con puertos y adaptadores, a modelar un agregado con sus invariantes y
eventos de dominio, y a publicar esos eventos sin perderlos ni duplicar sus efectos (outbox + consumidor idempotente).
La lección lo hace con paquetes dentro de un módulo y una prueba que vigila las dependencias; el ⚡ lo lleva a módulos de
Gradle de verdad.

[↑ Volver al índice](#índice)

## Teoría

### 1. Puertos y adaptadores

La arquitectura en capas típica de Spring (`@Controller` → `@Service` → `@Repository` → entidad JPA) hace que el
dominio dependa de la infraestructura: el servicio importa el repositorio de Spring Data y la entidad lleva anotaciones
de JPA. La arquitectura hexagonal (Alistair Cockburn) invierte esa dependencia: el **dominio** está en el centro y
define **puertos** (interfaces) para lo que necesita de afuera; los **adaptadores** (en memoria, JDBC, HTTP, una cola)
implementan esos puertos y dependen del dominio, nunca al revés.

| Paquete | Qué tiene | Depende de |
|---|---|---|
| `domain` | `Account`, `AccountEvent`, `AccountId`, puertos (`AccountRepository`, `Outbox`, `EventPublisher`), `MatchingEngine`, `TradeSink` | Kotlin y la stdlib |
| `application` | Casos de uso (`TransferUseCase`) y el relevo del outbox (`OutboxRelay`) | `domain` |
| `adapters` | `InMemoryAccountRepository`, `JdbcAccountRepository`, `InMemoryOutbox`, `InMemoryTradeSink`, `IdempotentConsumer` | `domain` (y JDBC) |

Lo que se gana: el dominio se prueba sin base, la base se cambia sin tocar las reglas, y el mismo contrato de pruebas
garantiza que los adaptadores son intercambiables (`AccountRepositoryContract` con el adaptador en memoria y el JDBC
sobre H2). → [Hexagonal architecture][hexagonal]

[↑ Volver al índice](#índice)

### 2. La regla de dependencias, comprobada

Una arquitectura que solo vive en un diagrama se rompe con el primer `import` apurado. `violations` (en `Rules.kt`) lee
los `import` de los fuentes del dominio y marca los prohibidos (`java.sql`, `jakarta`, `javax.persistence`,
`org.springframework`, `org.hibernate` y las capas de afuera); la prueba `the domain imports nothing from Spring, JPA,
JDBC or the outer layers` falla si aparece uno. Es una aproximación por texto (no ve un nombre completo sin `import`,
ejercicio 25); en proyectos reales se usa ArchUnit o Konsist, o, mejor, **módulos de Gradle** donde el dominio ni
siquiera tiene esas librerías en su classpath (el ⚡). → [ArchUnit][archunit], [Konsist][konsist]

[↑ Volver al índice](#índice)

### 3. `internal` no es visibilidad de paquete

Java tiene visibilidad de paquete para esconder detalles; Kotlin no. `internal` significa "visible en el mismo módulo
de compilación" (un módulo de Gradle, con sus pruebas). `Account.restore` es `internal` para que solo los adaptadores
reconstruyan agregados desde la persistencia, pero sin módulos separados cualquier paquete del proyecto lo ve (prueba
`internal is visible to the whole Gradle module, not just the domain package`). Por eso el ⚡ pide módulos: ahí
`internal` empieza a proteger algo. → [Visibility modifiers][visibility]

[↑ Volver al índice](#índice)

### 4. El agregado: invariantes donde están los datos

En DDD (Eric Evans), un **agregado** es un grupo de objetos que cambia junto bajo una raíz que protege sus reglas; se
carga y se guarda entero. `Account` no es una `data class` con todo público: su saldo y su estado tienen `private set`,
y solo cambian por `debit`, `credit` y `freeze`, que verifican las invariantes (saldo nunca negativo, una cuenta
congelada no se mueve, misma moneda). Una `data class` con todo público y un servicio que la manipula es un **modelo
anémico**: las reglas viven lejos de los datos y cualquiera puede saltarlas (ejercicio 06). → [DDD Aggregate][aggregate],
[Anemic domain model][anemic]

Los ids son `value class` (`AccountId`): el compilador no deja pasar un `String` o un `OrderId` donde va una cuenta, y en
el bytecode siguen siendo un `String` (sin costo, salvo en genéricos y nulables; `06 · bytecode`). El `init` valida el
formato.

[↑ Volver al índice](#índice)

### 5. Eventos de dominio

Lo que pasa en el dominio se modela como datos: `sealed interface AccountEvent` con `Debited`, `Credited` y `Frozen`.
El agregado no publica nada: registra sus eventos y quien lo guarda los recoge con `pullEvents()`. Así el dominio no
depende de un bus, y los consumidores tienen un `when` exhaustivo sobre los eventos. `freeze` es idempotente (congelar
dos veces no emite dos eventos). Cada evento lleva un `eventId` para que un consumidor reconozca un repetido. →
[Domain event][domain-event]

[↑ Volver al índice](#índice)

### 6. Outbox: al menos una vez, nunca nunca

Guardar el cambio y publicar el evento son dos operaciones; si la segunda falla después de la primera, el evento se
pierde (ejercicio 12). El **outbox** guarda los eventos en la misma unidad de trabajo que el cambio (una tabla en la
misma base y transacción) y un relevo (`OutboxRelay`) los publica después y los marca como entregados. Si el relevo se
cae entre publicar y marcar, el próximo intento vuelve a publicar: el outbox garantiza "**al menos una vez**", no
"exactamente una vez". Lo exacto lo pone un **consumidor idempotente** que recuerda los `eventId` ya aplicados
(`IdempotentConsumer`). Las pruebas lo muestran de los dos lados: con el consumidor idempotente, el evento que llegó dos
veces se aplica una (`the outbox delivers each event once …`); sin él, el crédito se aplica dos veces (`a consumer that
is not idempotent applies a retried event twice`). → [Transactional outbox][outbox]

[↑ Volver al índice](#índice)

### 7. Dos agregados en una transacción

`TransferUseCase` debita una cuenta y acredita otra en la misma unidad de trabajo, y la lección lo deja así a propósito
para mostrar la trampa del temario: una transacción que modifica dos agregados esconde una regla de negocio (¿qué pasa
si el destino está congelado después de debitar?) y acopla sus bloqueos. La alternativa DDD es modificar un agregado por
transacción y propagar el resto con eventos: debitar, publicar `Debited`, y que un consumidor acredite (o compense si no
puede). Es el ejercicio 19 (y una saga, el 38).

[↑ Volver al índice](#índice)

### 8. El motor de emparejamiento como núcleo puro

`MatchingEngine` es el núcleo del Mercado: prioridad precio-tiempo, ejecución al precio de la orden que reposaba,
órdenes parciales. No sabe de bases ni de HTTP; avisa las ejecuciones por su puerto de salida `TradeSink` (prueba `the
matching engine is a pure core with price-time priority`). Un núcleo así se prueba con miles de órdenes al azar contra un
modelo ingenuo (ejercicio 36) en milisegundos, cosa imposible si cada ejecución tocara una base.

[↑ Volver al índice](#índice)

### 9. Bloqueo optimista en el adaptador

El puerto dice "guarda o falla si otro guardó antes" (`ConcurrentModification`); cómo se cumple es asunto del
adaptador. `JdbcAccountRepository` usa una columna `version` y `UPDATE … WHERE id = ? AND version = ?`; el adaptador en
memoria compara versiones. El contrato (`optimistic locking rejects a stale save`) obliga a los dos a comportarse igual.
El mapeo fila ↔ agregado vive en el adaptador: el agregado no tiene constructor vacío, ni anotaciones, ni necesita el
plugin `allopen` (la trampa de poner JPA en el dominio).

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 07-design run -Plesson=architecture
./gradlew -p 07-design test --tests '*.architecture.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `domain/Account.kt` y `domain/Ports.kt`: el agregado, sus eventos y los puertos.
2. `domain/market/MatchingEngine.kt`: el núcleo del Mercado.
3. `application/TransferUseCase.kt`: el caso de uso y el relevo del outbox.
4. `adapters/InMemory.kt` y `adapters/JdbcAccountRepository.kt`.
5. `Rules.kt`: la regla de dependencias.
6. `AccountRepositoryContract.kt`, `ArchitectureTest.kt` y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `domain/Account.kt` | El agregado con invariantes, ids como `value class` y eventos sellados | `AccountId`, `AccountStatus`, `AccountEvent`, `Account`, `debit`, `credit`, `freeze`, `pullEvents`, `restore` | `ArchitectureTest` (`the aggregate guards its invariants and records events`, `value class ids reject malformed values`, `internal is visible …`) |
| `domain/Ports.kt` | Los puertos que define el dominio | `AccountRepository`, `ConcurrentModification`, `Outbox`, `EventPublisher` | `AccountRepositoryContract` |
| `domain/market/MatchingEngine.kt` | El motor de emparejamiento sin dependencias | `MatchingEngine`, `Trade`, `TradeSink` | `ArchitectureTest` (`the matching engine is a pure core …`) |
| `application/TransferUseCase.kt` | Caso de uso y relevo del outbox | `TransferUseCase`, `OutboxRelay` | `ArchitectureTest` (`the use case moves money through the ports …`, `the outbox delivers each event once …`, `a consumer that is not idempotent …`) |
| `adapters/InMemory.kt` | Adaptadores en memoria y consumidor idempotente | `InMemoryAccountRepository`, `InMemoryOutbox`, `InMemoryTradeSink`, `IdempotentConsumer` | `InMemoryAccountRepositoryTest`, `ArchitectureTest` |
| `adapters/JdbcAccountRepository.kt` | Adaptador JDBC con bloqueo optimista (H2) | `JdbcAccountRepository`, `createSchema` | `JdbcAccountRepositoryTest` |
| `Rules.kt` | La regla de dependencias por texto | `forbiddenInDomain`, `violations`, `kotlinSources` | `ArchitectureTest` (`the domain imports nothing from Spring …`, `the rule catches a domain file …`) |
| `Main.kt` | El recorrido | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Visibility modifiers][visibility] e [inline value classes][value] (kotlinlang.org).

**Lecturas**

- [Hexagonal architecture][hexagonal] (Alistair Cockburn): el artículo original de puertos y adaptadores.
- [DDD Reference][ddd-ref] (Eric Evans): el resumen oficial de los patrones de *Domain-Driven Design*.
- [DDD Aggregate][aggregate], [Anemic domain model][anemic] y [Domain event][domain-event] (Martin Fowler).
- [Transactional outbox][outbox] (microservices.io, Chris Richardson).
- [ArchUnit][archunit] y [Konsist][konsist]: pruebas de arquitectura de verdad (Konsist pensado para Kotlin).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 13 pruebas (4 del contrato del puerto con dos adaptadores y 9 de arquitectura); 40 ejercicios más
  el ⚡ (6 🎤; B9, tanda 1); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección; el ⚡ pide los módulos de Gradle.

[hexagonal]: https://alistair.cockburn.us/hexagonal-architecture/
[ddd-ref]: https://www.domainlanguage.com/ddd/reference/
[aggregate]: https://martinfowler.com/bliki/DDD_Aggregate.html
[anemic]: https://martinfowler.com/bliki/AnemicDomainModel.html
[domain-event]: https://martinfowler.com/eaaDev/DomainEvent.html
[outbox]: https://microservices.io/patterns/data/transactional-outbox.html
[archunit]: https://www.archunit.org/
[konsist]: https://docs.konsist.lemonappdev.com/
[visibility]: https://kotlinlang.org/docs/visibility-modifiers.html
[value]: https://kotlinlang.org/docs/inline-classes.html

[↑ Volver al índice](#índice)
