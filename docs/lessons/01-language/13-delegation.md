# 13 · `delegation` — Delegados propios, `by map`, delegación de clase

<!-- toc -->
## Índice

- [13 · `delegation` — Delegados propios, `by map`, delegación de clase](#13--delegation--delegados-propios-by-map-delegación-de-clase)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Delegación de clase: el decorador sin código repetido](#1-delegación-de-clase-el-decorador-sin-código-repetido)
    - [2. No es herencia](#2-no-es-herencia)
    - [3. Qué es una propiedad delegada](#3-qué-es-una-propiedad-delegada)
    - [4. `by lazy`: el doble chequeo de Java en una línea](#4-by-lazy-el-doble-chequeo-de-java-en-una-línea)
    - [5. `observable`, `vetoable` y los listeners](#5-observable-vetoable-y-los-listeners)
    - [6. `by map` y sus fallas tardías](#6-by-map-y-sus-fallas-tardías)
    - [7. `lateinit`, `notNull`, delegar en otra propiedad y el campo de respaldo explícito](#7-lateinit-notnull-delegar-en-otra-propiedad-y-el-campo-de-respaldo-explícito)
    - [8. `provideDelegate`: validar al construir](#8-providedelegate-validar-al-construir)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `01-language` · **Paquete:** `dev.raul.oskar.learning.kotlin.delegation` · **Caso:** Banco
**Enlaces:** [temario](../../Temario.md#01--delegation--delegados-propios-by-map-delegación-de-clase) · [ejercicios](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/delegation/Exercises.md) · [código](../../../01-language/src/main/kotlin/dev/raul/oskar/learning/kotlin/delegation/) · [pruebas](../../../01-language/src/test/kotlin/dev/raul/oskar/learning/kotlin/delegation/DelegationTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-11-25.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A reemplazar los decoradores que reenvían cada método, los *holders* perezosos con doble chequeo y los listeners
escritos a mano por delegación de clase y de propiedades; a escribir delegados propios, y a saber dónde fallan en
runtime cosas que parecen comprobadas en compilación.

[↑ Volver al índice](#índice)

## Teoría

### 1. Delegación de clase: el decorador sin código repetido

En Java, un decorador implementa la interfaz y reenvía cada método al objeto envuelto, aunque solo cambie uno (o usa
el `@Delegate` de Lombok). En Kotlin, `class AuditedLedger(inner: Ledger, …) : Ledger by inner` hace que el
compilador genere los reenvíos, y solo se escribe lo que cambia (`post`). `balance` llega sin escribirlo (`class
delegation forwards what is not overridden`). La lección `oop` ya lo usó en `CountingList`. Solo se delegan los
miembros de la interfaz: `toString`, `equals` y `hashCode` no. Con dos interfaces que declaran el mismo método hay que
sobrescribirlo ("must override 'x' because it inherits multiple implementations", medido). → [Delegation][delegation]

[↑ Volver al índice](#índice)

### 2. No es herencia

La diferencia con heredar está en `this`. `SimpleLedger.postAll` llama a `post`, y dentro de `SimpleLedger` ese
`post` es el suyo: lo que entra por `postAll` en un `AuditedLedger` **no** pasa por el `post` auditado (`calls inside
the delegate do not see the override`). Con herencia, el despacho virtual sí lo habría llevado al `post` de la
subclase. Por eso un *template method* no se puede armar con `by`, y la corrección (`AuditedLedgerFixed`) es
sobrescribir también `postAll`. La otra trampa: el delegado se fija al construir. `class SwitchableLedger(var target:
Ledger) : Ledger by target` guarda el valor inicial en un campo oculto, y cambiar `target` después no cambia nada (`the
delegate is fixed at construction`). → [Interface Delegation][ka-interface]

[↑ Volver al índice](#índice)

### 3. Qué es una propiedad delegada

`val x: T by d` hace que el getter llame a `d.getValue(this, property)` y el setter a `d.setValue(this, property,
valor)`. El compilador crea un campo `x$delegate` con el objeto `d`. Cualquier clase con esos operadores sirve
(`Tracked`), y `ReadOnlyProperty`/`ReadWriteProperty` son las interfaces de la stdlib para lo mismo. El `KProperty`
trae el nombre de la propiedad, y por eso `Tracked` puede anotar `"cents: 0 -> 1500"` (`a custom delegate receives the
property name`). Se puede delegar también una variable local (`val r by lazy { … }` dentro de una función). →
[Delegated properties][delegated]

[↑ Volver al índice](#índice)

### 4. `by lazy`: el doble chequeo de Java en una línea

El *holder* perezoso de Java es un campo `volatile` y un doble chequeo con `synchronized`. `val rates by lazy { … }`
hace lo mismo con el modo por defecto, `SYNCHRONIZED`: con 8 hilos a la vez, el cálculo corre una sola vez y los
demás esperan (`lazy computes once even with many threads`). Ya calculado, leer no bloquea: es leer un campo
`@Volatile`. `PUBLICATION` deja que varios calculen y gana el primero; `NONE` no sincroniza y sirve para un solo hilo
(`currencies`). Si el cálculo lanza, no se guarda nada y el siguiente acceso vuelve a intentar (`a lazy initializer
that throws is retried`). → [`lazy`][lazy-api]

[↑ Volver al índice](#índice)

### 5. `observable`, `vetoable` y los listeners

`PropertyChangeSupport` de Java es una lista de oyentes y un `firePropertyChange` en cada setter.
`Delegates.observable(inicial) { prop, viejo, nuevo -> }` avisa **después** del cambio, en cada asignación, aunque el
valor no cambie (medido); `Account.status` filtra los repetidos y arma el historial (`observable keeps the status
history in order`). `Delegates.vetoable` decide **antes**: si la lambda devuelve `false`, el valor no cambia y no hay
error. Así funciona `AccountLimits.daily`: un límite negativo se descarta (`vetoable rejects a negative daily limit`).
Ese rechazo silencioso es cómodo pero puede esconder un error; cuando el llamador debe enterarse, se lanza en un
`set` propio. → [`Delegates`][delegates-api]

[↑ Volver al índice](#índice)

### 6. `by map` y sus fallas tardías

`class AccountLimits(source: Map<String, Any?>) { val currency: String by source }` lee la clave con el nombre de la
propiedad. Tres cosas no son lo que parecen (`by map reads the key on every access and fails late`):

- No copia el valor: lo **busca en cada acceso**. Si el mapa cambia, cambia lo que se lee.
- Una clave que falta no falla al construir, sino al leer: `NoSuchElementException` ("Key currency is missing in the
  map").
- El tipo tampoco se comprueba al construir. Un `String` donde se esperaba `Long` da `ClassCastException` al leer, y
  con los números es peor: la lectura pasa por `Number`, así que un `Int` se acepta y un `5.9` leído como `Long` da `5`
  sin error (medido).

Para configuración que debe fallar temprano, hace falta `provideDelegate` (sección 8).

[↑ Volver al índice](#índice)

### 7. `lateinit`, `notNull`, delegar en otra propiedad y el campo de respaldo explícito

`lateinit var reference: String` y `var attempts: Int by Delegates.notNull()` son para valores que llegan después del
constructor (inyección, `@BeforeEach`). Los dos fallan **en runtime** si se leen antes, con
`UninitializedPropertyAccessException` y `IllegalStateException` (`lateinit and notNull fail at runtime`), y
`lateinit` no admite tipos primitivos ("not allowed on properties of primitive types", medido): para un `Int` está
`notNull()`. `this::reference.isInitialized` pregunta sin lanzar. `var state by this::status` `[1.4]` delega en otra
propiedad: el nombre viejo sigue funcionando mientras los llamadores migran (`a property can delegate to another
property`). Y el *explicit backing field* `[2.4]` reemplaza la pareja `_history`/`history`: `val history:
List<…> field = mutableListOf()` es una `MutableList` dentro de la clase y una `List` afuera
(`history.add` desde afuera no compila: "unresolved reference 'add'", medido; en 2.3 pedía
`-Xexplicit-backing-fields`). → [Explicit backing fields (KEEP)][keep-backing], [What's new in Kotlin 2.4.0][whatsnew24]

[↑ Volver al índice](#índice)

### 8. `provideDelegate`: validar al construir

Un delegado normal no se entera de nada hasta el primer acceso. Si el objeto detrás de `by` tiene un operador
`provideDelegate` (o es un `PropertyDelegateProvider`), ese operador corre **al crear el objeto dueño**, una vez por
propiedad, y recibe el `KProperty`. `FeatureFlags` lo usa para que una clave que falta o un booleano mal escrito
falle en el constructor y no en medio de una transferencia (`provideDelegate validates when the object is built`).
Es la base del ⚡ (`BankSettings`). → [Delegated properties: providing a delegate][provide]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 01-language run -Plesson=delegation
./gradlew -p 01-language test --tests '*.delegation.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Ledgers.kt`: la interfaz `Ledger`, `SimpleLedger`, `AuditedLedger` con la trampa de `postAll`, `AuditedLedgerFixed`
   y `SwitchableLedger`.
2. `Properties.kt`: `RateCache` (`lazy` y sus modos), `AccountLimits` (`by map` y `vetoable`), `Account`
   (`observable`, campo de respaldo explícito, `by this::status`) y `TransferJob` (`lateinit`, `notNull`).
3. `Custom.kt`: `Tracked` con los operadores, `TransferDraft` y `FeatureFlags` con `provideDelegate`.
4. `DelegationTest.kt` y `Main.kt`.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Ledgers.kt` | Delegación de clase, la trampa de `this`, el delegado fijo | `Entry`, `Ledger`, `SimpleLedger`, `AuditedLedger`, `AuditedLedgerFixed`, `SwitchableLedger` | `DelegationTest` (`class delegation forwards what is not overridden`, `calls inside the delegate do not see the override`, `the delegate is fixed at construction`) |
| `Properties.kt` | `lazy`, `by map`, `vetoable`, `observable`, campo de respaldo explícito `[2.4]`, delegar en otra propiedad, `lateinit` y `notNull` | `RateCache`, `AccountLimits`, `Account`, `TransferJob` | `DelegationTest` (`lazy computes once even with many threads`, `a lazy initializer that throws is retried`, `by map reads the key on every access and fails late`, `vetoable rejects a negative daily limit`, `observable keeps the status history in order`, `a property can delegate to another property`, `lateinit and notNull fail at runtime`) |
| `Custom.kt` | Delegados propios con operadores y con `provideDelegate` | `Tracked`, `TransferDraft`, `FeatureFlags` | `DelegationTest` (`a custom delegate receives the property name`, `provideDelegate validates when the object is built`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Delegation][delegation] y [Delegated properties][delegated] (kotlinlang.org): delegación de clase, `lazy`,
  `observable`, `by map`, delegados locales, `provideDelegate` y lo que genera el compilador.
- La API de [`Delegates`][delegates-api] y de [`lazy`][lazy-api] (modos de sincronización).
- [What's new in Kotlin 2.4.0][whatsnew24] y el diseño de los [explicit backing fields (KEEP)][keep-backing].

**Lecturas**

- [Interface Delegation][ka-interface] y [Property delegation][ka-property] (Marcin Moskała, Kt. Academy, del libro
  *Advanced Kotlin*): cuándo delegar en vez de heredar, y los delegados de la stdlib por dentro.
- [Introduction to Class Delegation][leeds-delegation] (Dave Leeds): la delegación de clase con diagramas, desde el
  decorador.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 12 pruebas; 40 ejercicios más el ⚡ (6 🎤; B4, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de B4.

[delegation]: https://kotlinlang.org/docs/delegation.html
[delegated]: https://kotlinlang.org/docs/delegated-properties.html
[provide]: https://kotlinlang.org/docs/delegated-properties.html#providing-a-delegate
[delegates-api]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.properties/-delegates/
[lazy-api]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/lazy.html
[whatsnew24]: https://kotlinlang.org/docs/whatsnew24.html
[keep-backing]: https://github.com/Kotlin/KEEP/blob/master/proposals/explicit-backing-fields.md
[ka-interface]: https://kt.academy/article/ak-interface-delegation
[ka-property]: https://kt.academy/article/ak-property-delegation
[leeds-delegation]: https://typealias.com/start/kotlin-delegation/

[↑ Volver al índice](#índice)
