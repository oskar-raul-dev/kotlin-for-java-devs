# 03 · `docs` — Dokka

<!-- toc -->
## Índice

- [03 · `docs` — Dokka](#03--docs--dokka)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. KDoc frente a Javadoc](#1-kdoc-frente-a-javadoc)
    - [2. HTML dentro de KDoc: lo que pasa de verdad](#2-html-dentro-de-kdoc-lo-que-pasa-de-verdad)
    - [3. Dokka 2](#3-dokka-2)
    - [4. Ejemplos que compilan: `@sample`](#4-ejemplos-que-compilan-sample)
    - [5. `Module.md` y sus enlaces](#5-modulemd-y-sus-enlaces)
    - [6. Qué se documenta](#6-qué-se-documenta)
    - [7. Documentación probada](#7-documentación-probada)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-build` · **Paquete:** `dev.raul.oskar.learning.kotlin.docs` · **Caso:** Ambos (`Money` y el ledger del Banco, el feed del Mercado)
**Enlaces:** [temario](../../Temario.md#08--docs--dokka) · [ejercicios](../../../08-build/docs/src/main/kotlin/dev/raul/oskar/learning/kotlin/docs/Exercises.md) · [código](../../../08-build/docs/src/main/kotlin/dev/raul/oskar/learning/kotlin/docs/) · [ejemplos](../../../08-build/docs/src/samples/kotlin/dev/raul/oskar/learning/kotlin/docs/samples/) · [pruebas](../../../08-build/docs/src/test/kotlin/dev/raul/oskar/learning/kotlin/docs/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. Medido con Dokka 2.3.1 (modo del
> plugin v2) y Kotlin 2.4.21.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A documentar APIs con KDoc y a generar la documentación con Dokka, con ejemplos que son código que compila y corre como
prueba (`@sample`), la documentación del módulo en `Module.md`, y una generación que falla ante cualquier aviso en vez de
dejar enlaces rotos.

[↑ Volver al índice](#índice)

## Teoría

### 1. KDoc frente a Javadoc

KDoc es el formato de comentarios de documentación de Kotlin: el mismo `/** … */` que Javadoc, pero con **Markdown** en
vez de HTML, y con etiquetas propias.

| Javadoc | KDoc | Nota |
|---|---|---|
| HTML (`<p>`, `<b>`, `<ul>`) | Markdown (`**negrita**`, listas, bloques de código) | Una línea en blanco separa párrafos |
| `{@link Money#of}` | `[Money.of]` | Enlace entre corchetes, resuelto por el compilador de Dokka |
| `@param`, `@return`, `@throws` | Los mismos | `@throws` documenta; para Java hace falta además `@Throws` |
| — | `@property`, `@constructor`, `@sample` | Propiedades del constructor primario y ejemplos que compilan |

`Money` usa todas: el KDoc de la clase documenta sus propiedades con `@property`; `plus` tiene `@param`, `@return`,
`@throws` y la anotación `@Throws` para quien llama desde Java (prueba `adding two currencies throws what the KDoc
says`). → [KDoc][kdoc]

[↑ Volver al índice](#índice)

### 2. HTML dentro de KDoc: lo que pasa de verdad

El temario decía que una etiqueta como `<p>` "sale tal cual". Medido con Dokka 2.3.1: Markdown admite **HTML en
línea**, y Dokka lo copia **sin escaparlo** al sitio. El `<p>` del KDoc de `Money` llega como etiqueta real y el
navegador lo toma como un párrafo nuevo (prueba `an html tag in KDoc reaches the site unescaped`: no aparece
`&lt;p&gt;`). No es sintaxis de KDoc, así que no conviene usarla: en el IDE y en otros formatos puede verse distinto.

[↑ Volver al índice](#índice)

### 3. Dokka 2

Dokka genera la documentación desde el código y los KDoc, con el mismo análisis del compilador (los enlaces se
resuelven de verdad). La versión 2 cambió el plugin de Gradle (modo v2, con una sola extensión `dokka { }` y tareas
`dokkaGenerate`/`dokkaGeneratePublicationHtml`); muchos ejemplos de internet son del plugin viejo (`dokkaHtml`). La
convención `learning.docs` lo configura así:

- `moduleName` del proyecto, y `Module.md` (si existe) como documentación del módulo y de sus paquetes;
- `samples.from("src/samples/kotlin")`: el directorio de los ejemplos;
- `failOnWarning`: un aviso corta la generación.

Formatos: HTML (el sitio) y Javadoc (`dokka-javadoc`), que es el que pide Maven Central (ejercicio 13). →
[Dokka][dokka], [Dokka con Gradle][dokka-gradle]

[↑ Volver al índice](#índice)

### 4. Ejemplos que compilan: `@sample`

Un ejemplo copiado en el comentario se desactualiza sin que nadie se entere. `@sample
dev.raul.oskar.learning.kotlin.docs.samples.MoneySamples.add` hace que Dokka copie **el cuerpo de esa función** en la
página de `plus` (prueba `the site has the sample code inside the function page`). En la lección los ejemplos viven en
`src/samples/kotlin`, que es a la vez un directorio de fuentes de **prueba**: compilan con el módulo y `DocsTest` los
corre (`every sample runs`), así que un ejemplo roto rompe una prueba. Cada ejemplo comprueba su resultado con `check`,
sin depender de librerías de prueba (que el análisis de Dokka no ve).

El temario advertía que un `@sample` que apunta a una función inexistente "solo da un aviso". Es cierto, y por eso la
convención lo vuelve error: con `failOnWarning`, Dokka avisa *Unable to resolve a @sample link: "demo.doesNotExist"* y
falla con `warningCount=1` (prueba `an unresolved sample fails the generation` en `DocsPluginTest`). → [Samples][dokka-samples]

[↑ Volver al índice](#índice)

### 5. `Module.md` y sus enlaces

La documentación del módulo y de cada paquete va en un Markdown aparte, con encabezados `# Module …` y `# Package …`, no
en el código. Medido al escribir la lección: en `Module.md` los enlaces cortos (`[Money]`) **no resuelven** (no hay un
paquete desde el cual buscarlos) y, con `failOnWarning`, la generación falla con "Couldn't resolve link"; hay que usar el
nombre completo (`[Money][dev.raul.oskar.learning.kotlin.docs.Money]`). La prueba `Module md documents the module and the
package` comprueba que el texto llega al índice. → [Module documentation][dokka-module]

[↑ Volver al índice](#índice)

### 6. Qué se documenta

Dokka documenta la **API pública**: `normalize` es `internal` y no tiene página (prueba `internal declarations are not
documented`). Si un equipo necesita documentar lo interno, `documentedVisibilities` lo cambia (ejercicio 7). Las
implementaciones heredan el KDoc de lo que implementan (`InMemoryLedger.balance` muestra el de `LedgerPort`).

[↑ Volver al índice](#índice)

### 7. Documentación probada

`:docs:test` depende de `dokkaGeneratePublicationHtml`: genera el sitio y lo revisa (páginas, ejemplos, lo que no debe
estar). En un proyecto grande eso encarece cada corrida de pruebas; aquí es a propósito, para que la documentación sea
parte del contrato de la lección. El ⚡ lleva la idea a `01-language` y `04-data`, con una prueba de que cada declaración
pública tiene KDoc.

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 08-build :docs:dokkaGenerate          # docs/build/dokka/html/index.html
./gradlew -p 08-build :docs:test                   # genera y revisa el sitio, corre los ejemplos
./gradlew -p 08-build :docs:run --console=plain
./gradlew -p 08-build/build-logic test --tests '*DocsPluginTest*'   # @sample resuelto y roto, con TestKit
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `learning.docs.gradle.kts`: la convención de Dokka.
2. `Money.kt`, `Ledger.kt`, `Feed.kt`: el KDoc de cada uno (enlaces, etiquetas, `@sample`).
3. `src/samples/kotlin/…/samples/`: los ejemplos, que son funciones normales.
4. `Module.md`: módulo y paquete, con enlaces de nombre completo.
5. `DocsTest.kt` y `DocsPluginTest.kt`: el sitio revisado y el `@sample` roto.
6. Abre `docs/build/dokka/html/index.html` en el navegador.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `learning.docs.gradle.kts` | Dokka 2 con `Module.md`, ejemplos y `failOnWarning` | — | `DocsPluginTest` (`a resolved sample generates the site`, `an unresolved sample fails the generation`) |
| `Money.kt` | KDoc con Markdown, enlaces, `@property`, `@throws` + `@Throws`, `@sample`, HTML en línea y una función `internal` | `Money`, `plus`, `of`, `ofCents`, `normalize` | `DocsTest` (`adding two currencies throws …`, `the site has the sample code …`, `internal declarations are not documented`, `an html tag in KDoc reaches the site unescaped`) |
| `Ledger.kt` | Un puerto documentado y su implementación en memoria | `LedgerPort`, `InMemoryLedger` | `DocsTest` (`every sample runs`) |
| `Feed.kt` | Una función con `@param` y su ejemplo | `Tick`, `Candle`, `candles` | `DocsTest` (`every sample runs`) |
| `MoneySamples.kt`, `LedgerSamples.kt`, `FeedSamples.kt` | Los ejemplos de `@sample`, con `check` | `MoneySamples`, `LedgerSamples`, `FeedSamples` | `DocsTest` (`every sample runs`) |
| `Module.md` | Documentación del módulo y del paquete | — | `DocsTest` (`Module md documents the module and the package`) |
| `Main.kt` | La API en uso | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [KDoc][kdoc] (kotlinlang.org): sintaxis, etiquetas y enlaces.
- [Dokka][dokka], [Dokka con Gradle][dokka-gradle] y [el repositorio de Dokka][dokka-gh] (cambios del plugin v2).
- [Module documentation][dokka-module] y [samples][dokka-samples] en la documentación de Dokka.

**Lecturas**

- Ninguna verificada todavía: las que se encuentren se agregan después de revisar autor y fecha.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 8 pruebas (6 del subproyecto `docs`, que revisan el sitio generado, y 2 de TestKit en
  `build-logic`); 40 ejercicios más el ⚡ (6 🎤; B9, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[kdoc]: https://kotlinlang.org/docs/kotlin-doc.html
[dokka]: https://kotlinlang.org/docs/dokka-introduction.html
[dokka-gradle]: https://kotlinlang.org/docs/dokka-gradle.html
[dokka-gh]: https://github.com/Kotlin/dokka
[dokka-module]: https://kotlinlang.org/docs/dokka-module-and-package-docs.html
[dokka-samples]: https://kotlinlang.org/docs/kotlin-doc.html#sample-identifier

[↑ Volver al índice](#índice)
