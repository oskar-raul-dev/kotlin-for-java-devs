# 03 · `migration16` — Boot 2.7 → 3, `javax` → `jakarta`

<!-- toc -->
## Índice

- [03 · `migration16` — Boot 2.7 → 3, `javax` → `jakarta`](#03--migration16--boot-27--3-javax--jakarta)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Qué cambia de golpe en Boot 3](#1-qué-cambia-de-golpe-en-boot-3)
    - [2. El plan por pasos](#2-el-plan-por-pasos)
    - [3. `javax` → `jakarta`: no todo cambia](#3-javax--jakarta-no-todo-cambia)
    - [4. Las herramientas: inventario y reescritura](#4-las-herramientas-inventario-y-reescritura)
    - [5. Hibernate 6: otra base, otras consultas](#5-hibernate-6-otra-base-otras-consultas)
    - [6. Las pruebas van primero](#6-las-pruebas-van-primero)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `21-legacy-kotlin16` (Kotlin 1.6.21) · **Paquete:** `dev.raul.oskar.learning.kotlin.migration16` · **Caso:** Banco (la API de `boot27`)
**Enlaces:** [temario](../../Temario.md#21--migration16--boot-27--3-javax--jakarta) · [ejercicios](../../../21-legacy-kotlin16/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration16/Exercises.md) · [código](../../../21-legacy-kotlin16/src/main/kotlin/dev/raul/oskar/learning/kotlin/migration16/) · [pruebas](../../../21-legacy-kotlin16/src/test/kotlin/dev/raul/oskar/learning/kotlin/migration16/Migration16Test.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A migrar una aplicación de Spring Boot 2.7 (Kotlin 1.6, `javax`) a Boot 3 y de ahí a la versión de `09-spring` (Boot 4,
Kotlin 2.4) con un plan, herramientas y pruebas que protejan el comportamiento. La lección trae las dos herramientas
del principio de cualquier migración (el inventario y la reescritura de `import`) y el plan por pasos; la migración en
sí, con un commit por paso, es el ⚡.

[↑ Volver al índice](#índice)

## Teoría

### 1. Qué cambia de golpe en Boot 3

Boot 3.0 subió todo a la vez: JDK 17 como mínimo, Spring Framework 6, Jakarta EE 9+ (`jakarta.*`), Hibernate 6 y un
Kotlin más nuevo. Medido en los BOM de Maven Central:

| Boot | Kotlin | Hibernate | Spring |
|---|---|---|---|
| 2.7.18 (`boot27`) | 1.6.21 | 5.6.15 | 5.3 |
| 3.0.0 | 1.7.21 | 6.1.5 | 6.0.2 |
| 3.5.0 | 1.9.25 | 6.6.15 | 6.2.7 |
| 4.2.0 (`09-spring`) | 2.4.21 | 7.4.15 | 7.1.0 |

Hacer todo en un solo paso hace imposible saber qué rompió qué. → [Spring Boot 3.0 Migration Guide][boot3-guide]

[↑ Volver al índice](#índice)

### 2. El plan por pasos

`PLAN` en `Plan.kt` ordena la migración para que cada paso cambie una cosa grande y deje el contrato en verde: JDK 17
con Boot 2.7 (el track ya está ahí), limpiar lo deprecado de 2.7 (por ejemplo `WebSecurityConfigurerAdapter`),
inventario de `javax` y de librerías, Boot 3.0 con `jakarta` y Kotlin 1.7.21, Hibernate 6 aparte (consultas y SQL
distintos: se prueba contra PostgreSQL, no H2), y por último Boot 4 con Kotlin 2.x (K2: lecciones del track 19).
`stepsTouching` comprueba que Spring, Kotlin e Hibernate no se mezclan (prueba `the plan changes Spring, Kotlin and
Hibernate in separate steps`).

[↑ Volver al índice](#índice)

### 3. `javax` → `jakarta`: no todo cambia

El cambio de paquete es el corazón de la migración, y un reemplazo de texto es la forma más rápida de romperla: los
paquetes de Jakarta EE (antes Java EE: `javax.persistence`, `javax.validation`, `javax.servlet`, `javax.transaction`…)
pasan a `jakarta`; los del **JDK** se quedan (`javax.crypto`, `javax.sql`, `javax.net`, `javax.naming`…). Además hay
prefijos traicioneros: `javax.transaction` cambia pero `javax.transaction.xa` es del JDK, y `javax.annotation` cambia
pero `javax.annotation.processing` es del compilador. `decide` comprueba primero la lista del JDK (`JDK_PACKAGES`) y
después la de Jakarta EE (`JAKARTA_EE_PACKAGES`); lo que no está en ninguna queda `UNKNOWN`, para que lo mire una
persona (pruebas `Jakarta EE packages migrate, JDK packages stay` y `the longest prefix wins …`). La prueba `a blind
text replace would break javax crypto` lo muestra con un archivo. → [Jakarta EE][jakarta]

[↑ Volver al índice](#índice)

### 4. Las herramientas: inventario y reescritura

- `inventory(root)` lista cada `import javax…` de un árbol de fuentes con su decisión. Sobre `boot27`: solo
  `javax.persistence` y `javax.validation`, ninguno desconocido (prueba `the inventory of boot27 …`). Es lo primero de
  un plan: dimensionar el trabajo y encontrar lo que no se sabe migrar.
- `migrateImports(source)` reescribe los `import` y deja **notas** para lo que no es un `import` pero la migración pide
  cambiar: `@ConstructorBinding` (sobra en Boot 3) y `UNPROCESSABLE_ENTITY` (renombrado en Spring 7) (prueba `rewriting
  boot27 properties leaves notes …`).

Para proyectos grandes existen herramientas hechas: OpenRewrite (recetas de migración de Boot 3) y el Eclipse
Transformer (reescribe el bytecode de jars `javax` que no tienen versión `jakarta`). → [Eclipse Transformer][transformer]

[↑ Volver al índice](#índice)

### 5. Hibernate 6: otra base, otras consultas

Hibernate 6 reescribió el motor de consultas: HQL más estricto, otro SQL generado y cambios en algunos tipos. Por eso es
un paso propio del plan y se prueba contra la base real: H2 puede aceptar lo que PostgreSQL no (o devolver otro orden).
→ [Hibernate 6.0 migration guide][hibernate6]

[↑ Volver al índice](#índice)

### 6. Las pruebas van primero

Sin pruebas de contrato antes de empezar, no hay forma de saber si la API sigue igual. `boot27` tiene el contrato de
`09-spring/boot` (las mismas peticiones y respuestas), y el ⚡ exige ese contrato en verde en Boot 2.7, en cada paso
intermedio y en Boot 3: si una respuesta cambia, el paso que la cambió es el último commit.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./scripts/legacy.sh 16 run -Plesson=migration16 --console=plain    # el plan y el inventario de boot27
./scripts/legacy.sh 16 test --tests '*.migration16.*'
cd 21-legacy-kotlin16 && sdk env && ./gradlew run -Plesson=migration16
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Plan.kt`: los pasos y las versiones medidas de cada Boot.
2. `Jakarta.kt`: las dos listas, `decide`, `migrateImports` e `inventory`.
3. `Migration16Test.kt` y `Main.kt` (corre el inventario sobre `boot27`).
4. Después, el ⚡: la migración real en otra rama.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Jakarta.kt` | Qué `javax` migra y cuál no, la reescritura de `import` con notas y el inventario | `JAKARTA_EE_PACKAGES`, `JDK_PACKAGES`, `Decision`, `decide`, `ImportChange`, `Rewrite`, `migrateImports`, `inventory` | `Migration16Test` (`Jakarta EE packages migrate …`, `the longest prefix wins …`, `a blind text replace …`, `rewriting boot27 properties …`, `the inventory of boot27 …`) |
| `Plan.kt` | El plan por pasos con las versiones medidas de cada Boot | `Step`, `PLAN`, `stepsTouching` | `Migration16Test` (`the plan changes Spring, Kotlin and Hibernate …`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Spring Boot 3.0 Migration Guide][boot3-guide] (wiki del proyecto): el paso a paso oficial.
- [Hibernate 6.0 migration guide][hibernate6]: qué cambia en consultas y tipos.
- [Jakarta EE][jakarta]: la especificación y su historia desde Java EE.

**Lecturas**

- [Eclipse Transformer][transformer]: reescribir jars `javax` a `jakarta`.
- [Progreso del ecosistema con el *namespace* jakarta][jakarta-ns] (blog de Jakarta EE).

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 6 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 4); 0 resueltos en `practice/`.
- **Falta:** nada de B5.

[boot3-guide]: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
[hibernate6]: https://github.com/hibernate/hibernate-orm/blob/6.0/migration-guide.adoc
[jakarta]: https://jakarta.ee/
[jakarta-ns]: https://jakarta.ee/blogs/javax-jakartaee-namespace-ecosystem-progress/
[transformer]: https://github.com/eclipse/transformer

[↑ Volver al índice](#índice)
