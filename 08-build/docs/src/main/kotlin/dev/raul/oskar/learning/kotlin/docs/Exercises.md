# Ejercicios: Dokka (docs)

<!-- toc -->
## Índice

- [Ejercicios: Dokka (docs)](#ejercicios-dokka-docs)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `docs` · **Dónde se resuelven:** `docs/practice/ExNN<Nombre>.kt` (subproyecto `08-build/docs`), sus
> ejemplos en `docs/src/samples/kotlin/.../docs/practice/` y su prueba en
> `docs/src/test/kotlin/.../docs/practice/ExNN<Nombre>Test.kt`; lo que cambia la convención `learning.docs`, en
> `build-logic` con su prueba de Gradle TestKit (como `DocsPluginTest`) · **Correr:**
> `./gradlew -p 08-build :docs:test --tests '*.docs.practice.*'` (genera la documentación antes) y
> `./gradlew -p 08-build :docs:dokkaGenerate` para mirar el sitio en `docs/build/dokka/html/index.html`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección: `Money`, `LedgerPort`, `InMemoryLedger`, `Tick`, `Candle`, `candles`, los ejemplos
> `MoneySamples`, `LedgerSamples`, `FeedSamples`, `Module.md` y `DocsTest` (que lee el HTML generado). Dokka 2.3.1 con
> `failOnWarning`: un enlace roto o un `@sample` que no resuelve rompe la generación (y con ella `:docs:test`).
> "Explica en un comentario" va en la prueba, junto al caso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 13, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 KDoc frente a Javadoc.** El mismo comentario en los dos.
- Firma: un comentario con el KDoc de `Money.plus` escrito como Javadoc (`{@link}`, `<p>`, `@param`)
- Casos: una prueba que busca en el HTML de Dokka el enlace a `of` que produce `[of]`. Responde en un comentario:
  Markdown frente a HTML, enlaces con corchetes frente a `{@link}`, `@property` y `@constructor` (que Javadoc no tiene),
  y que Dokka también genera formato Javadoc.

**02 🟢 Un KDoc nuevo.** `InMemoryLedger.balance`.
- Firma: documenta `balance` en la implementación (hoy hereda el de `LedgerPort`)
- Casos: el HTML de `InMemoryLedger` muestra el texto nuevo; sin él, Dokka muestra el heredado (compruébalo antes).

**03 🟢 Enlaces entre corchetes.** A otra clase y a un miembro.
- Firma: en el KDoc de `candles`, enlaza `[Tick.price]` y `[Candle]`
- Casos: el HTML tiene dos `<a href` hacia esas páginas; un enlace mal escrito (`[Tick.prize]`) rompe la generación
  (copia el aviso).

**04 🟢 `@throws` para quien llama desde Java.** Y `@Throws`.
- Firma: un comentario y una prueba Java-free que lee con reflexión las excepciones declaradas de `Money.plus`
- Casos: `Money::class.java.getMethod("plus", Money::class.java).exceptionTypes` contiene `IllegalArgumentException`;
  explica por qué `@throws` del KDoc no basta para Java.

**05 🟢 🎤 ¿Cómo mantienes los ejemplos al día?** Un ejemplo que se rompe.
- Firma: cambia `Money.of` para que redondee con `HALF_UP` (en una rama o copia) y corre `:docs:test`
- Casos: `every sample runs` falla por el `check` de `MoneySamples.create`. Responde en un comentario: los ejemplos son
  código compilado y probado (`@sample` apunta a funciones reales), no texto copiado.

**06 🟢 Un ejemplo nuevo.** Para `InMemoryLedger`.
- Firma: `LedgerSamples.insufficientFunds()` que muestra el `IllegalStateException` con `runCatching`, y su `@sample`
  en `transfer` de `InMemoryLedger`
- Casos: el HTML de `transfer` muestra los dos ejemplos; `DocsTest` (o tu prueba) corre el nuevo.

**07 🟢 Lo `internal` no aparece.** Y lo `private` tampoco.
- Firma: una función `private` en `Money.kt` con KDoc
- Casos: no hay página para ella (como `internal declarations are not documented`); explica en un comentario cómo
  Dokka puede documentar lo no público (`documentedVisibilities`) y cuándo tendría sentido.

**08 🟢 `Module.md`.** Un paquete nuevo documentado.
- Firma: un paquete `dev.raul.oskar.learning.kotlin.docs.fx` con una función y su sección `# Package …` en `Module.md`
- Casos: la página del paquete muestra el texto; sin la sección, el paquete aparece sin descripción.

**09 🟢 Enlaces con nombre completo.** En `Module.md`.
- Firma: en `Module.md`, un enlace corto `[candles]`
- Casos: la generación falla con "Couldn't resolve link" (como pasó al escribir la lección); con el nombre completo pasa.

**10 🟢 Etiquetas HTML en KDoc.** Lo que pasa de verdad.
- Firma: un KDoc con `<b>`, `<br>` y `&lt;`
- Casos: mira el HTML generado y anota qué llega tal cual (Dokka 2.3.1 no escapa el HTML en línea: prueba `an html tag
  in KDoc reaches the site unescaped`) y qué muestra el IDE en la documentación rápida.

**11 🟢 `@property` y `@constructor`.** Las partes de una clase.
- Firma: documenta `Tick` con `@property` para cada campo y `@constructor`
- Casos: la página de `Tick` muestra cada propiedad con su texto.

**12 🟢 `@see` y `@since`.** Metadatos.
- Firma: `@since 1.0` y `@see LedgerPort` en `InMemoryLedger`
- Casos: aparecen en su página.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué hace falta para publicar una librería Kotlin?** El jar de Javadoc.
- Firma: un `javadocJar` que empaqueta la salida de `dokkaGeneratePublicationJavadoc` (plugin `org.jetbrains.dokka-javadoc`
  en la convención)
- Casos: el jar existe y contiene `index.html`. Responde en un comentario qué pide Maven Central (jar, fuentes, Javadoc,
  POM completo, firma) y por qué el HTML de Dokka no sirve como Javadoc.

**14 🟡 Una prueba de cobertura de KDoc.** Cada declaración pública documentada.
- Firma: `fun undocumented(sources: List<File>): List<String>` que busca declaraciones `public` (sin `private`/`internal`)
  sin KDoc antes, con un análisis de texto simple
- Casos: sobre `docs/src/main/kotlin` devuelve vacío; quitar un KDoc lo hace aparecer. (El ⚡ la pide para `basics` y
  `jdbc`.)

**15 🟡 Dokka sin avisos, siempre.** `failOnWarning` probado.
- Firma: amplía `DocsPluginTest` con un enlace roto (no un `@sample`)
- Casos: falla con "Couldn't resolve link"; con `failOnWarning = false`, genera con el aviso y sin el enlace.

**16 🟡 Enlaces a la stdlib y a Java.** `externalDocumentationLinks`.
- Firma: en `learning.docs`, enlaces externos a la API de Kotlin y del JDK 21
- Casos: `BigDecimal` y `LocalDate` en la página de `Money` y de `Tick` son enlaces a docs.oracle.com; `List` a
  kotlinlang.org.

**17 🟡 Enlaces al código fuente.** `sourceLink`.
- Firma: `sourceLink { localDirectory = …; remoteUrl = … }` hacia el repo en GitHub
- Casos: cada declaración tiene un enlace "source" con la línea correcta (compara una).

**18 🟡 Suprimir un paquete.** Lo que no es API.
- Firma: un paquete `…docs.internal` con clases públicas y `perPackageOption { matchingRegex; suppress }`
- Casos: no aparece en el sitio aunque sus clases sean públicas.

**19 🟡 🎤 Documentar una API que cambia.** `@Deprecated` con `ReplaceWith`.
- Firma: `Money.add(other)` deprecada a favor de `plus`, con `ReplaceWith("this + other")`
- Casos: el sitio la muestra tachada con su reemplazo; el IDE ofrece el arreglo. Responde en un comentario cómo
  versionarías la documentación de una librería (una carpeta por versión, `versioning` de Dokka).

**20 🟡 Multimódulo.** Un sitio para varios subproyectos.
- Firma: Dokka en la raíz de `08-build` con `dokka(project(":docs"))` y `dokka(project(":packaging"))`
- Casos: el sitio de la raíz tiene los dos módulos; los enlaces de uno al otro (si los hay) resuelven.

**21 🟡 Un `@sample` con varias líneas de preparación.** Lo que se ve.
- Firma: un ejemplo largo (preparar un ledger con cinco cuentas) y otro que extrae la preparación a una función privada
- Casos: anota qué muestra Dokka en cada caso (el cuerpo de la función del ejemplo, no lo que llama).

**22 🟡 KDoc de un `typealias` y de una extensión.** Dónde aparecen.
- Firma: `typealias AccountId = String` y `fun String.toAccountId(): AccountId`, documentados
- Casos: el `typealias` tiene su página; la extensión aparece en el paquete. ¿Aparece también junto a `String`? Míralo
  y anótalo.

**23 🟡 Markdown dentro de KDoc.** Tablas y bloques de código.
- Firma: una tabla Markdown y un bloque ```` ```kotlin ```` en el KDoc de `candles`
- Casos: el HTML tiene una `<table>` y el bloque con resaltado.

**24 🟡 La documentación de un `object` y un `companion`.** Navegación.
- Firma: KDoc en el `companion object` de `Money` y en sus miembros
- Casos: la página del companion muestra `of` y `ofCents` con sus ejemplos; explica cómo se llega desde `Money`.

**25 🟡 Generar en CI.** Publicar el sitio.
- Firma: un workflow (en `src/test/resources`) que corre `dokkaGenerate` y publica en GitHub Pages
- Casos: la prueba comprueba que el YAML tiene la tarea y el paso de publicación.

**26 🟡 Dokka y la configuration cache.** ¿Es compatible?
- Firma: `./gradlew -p 08-build :docs:dokkaGenerate --configuration-cache` dos veces
- Casos: anota si la segunda reusa la caché y si Dokka avisa algo.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Documentación viva del ledger.** El contrato en el KDoc.
- Firma: KDoc de `LedgerPort` que describe el contrato (doble partida, idempotencia, errores) con un `@sample` por regla,
  y una prueba que corre esos ejemplos contra `InMemoryLedger`
- Casos: cada regla tiene su ejemplo y su prueba. Responde en un comentario por qué un contrato de interfaz documentado y
  probado sirve más que un wiki.

**28 🟠 Un plugin de Dokka.** Una sección propia.
- Firma: un plugin de Dokka mínimo (módulo aparte en un build de TestKit) que agrega a cada página una nota "Caso: Banco"
  cuando el paquete termina en `.bank`
- Casos: el HTML generado tiene la nota en esas páginas y no en las demás.

**29 🟠 Ejemplos ejecutables en la página.** Kotlin Playground.
- Firma: un KDoc con un bloque `kotlin` marcado como ejecutable y la configuración de Dokka que lo habilita (si la
  versión lo permite; anota lo que encontraste)
- Casos: el HTML incluye el script del *playground*; si no está soportado en 2.3.1, documenta la alternativa.

**30 🟠 La API pública en un archivo.** Compatibilidad binaria.
- Firma: el plugin `binary-compatibility-validator` (pide la versión antes) o un volcado propio con `javap` de las clases
  públicas de `docs`
- Casos: un cambio de firma en `Money.plus` hace fallar la comparación; explica la relación con la documentación.

**31 🟠 Documentar código Java y Kotlin juntos.** Interop.
- Firma: una clase Java en `docs/src/main/java` documentada con Javadoc y usada desde Kotlin
- Casos: Dokka la documenta junto a las de Kotlin; los enlaces de KDoc a la clase Java resuelven.

**32 🟠 Validar los ejemplos de la guía.** Código de los `.md` del curso.
- Firma: una prueba que extrae los bloques ```` ```kotlin ```` de `docs/lessons/08-build/03-docs.md` y compila los que
  son declaraciones completas con el compilador embebido (o los marca como ilustrativos)
- Casos: todos compilan o están marcados; un bloque roto hace fallar la prueba.

**33 🟠 🎤 KDoc para quien llama desde Java.** `@JvmName`, `@JvmOverloads`.
- Firma: `Money.of` con `@JvmOverloads` y su KDoc que lo explica; una prueba Java (en `src/test/java`) que la llama sin el
  parámetro opcional
- Casos: compila desde Java; el Javadoc generado por Dokka muestra las dos firmas. Responde en un comentario qué ve un
  usuario Java de una API Kotlin y qué hay que documentar para él.

**34 🟠 Un sitio con búsqueda propia.** Índice de símbolos.
- Firma: una tarea que lee `docs/build/dokka/html` y escribe `symbols.json` (nombre, tipo, URL)
- Casos: `Money`, `plus`, `candles` y `LedgerPort` están, cada uno con su URL existente.

**35 🟠 Dokka en un módulo multiplataforma.** Por *source set*.
- Firma: un módulo KMP mínimo (en un build de TestKit, solo `jvm` y `js` si están disponibles) con un `expect`/`actual`
  documentado
- Casos: el sitio separa las plataformas; lo retomarás en `11-multiplatform`.

**36 🟠 Medir el costo de la documentación.** Tiempo y tamaño.
- Firma: mide `dokkaGenerate` en frío y en caliente, y el tamaño del sitio
- Casos: tabla con tiempos (con y sin la caché de build) y tamaño; explica por qué conviene que `test` no dependa de Dokka
  en un proyecto grande (aquí sí, a propósito).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Documentación de `01-language` y `04-data`.** El ensayo del ⚡.
- Firma: Dokka sobre una copia de `basics` (en un build de TestKit) con `Module.md` y `failOnWarning`
- Casos: cuenta los avisos y arréglalos; anota cuáles son de KDoc mal escrito y cuáles de enlaces.

**38 🔴 Un verificador de KDoc con PSI.** El ejercicio 14 en serio.
- Firma: con `kotlin-compiler-embeddable` 2.4.21, recorre las declaraciones y su visibilidad real (incluida la de la
  clase que las contiene)
- Casos: mismos resultados que el 14 en los casos fáciles, y correctos donde el análisis de texto falla (una clase
  `internal` con miembros públicos).

**39 🔴 Changelog generado.** Lo que cambió en la API.
- Firma: compara dos versiones del `symbols.json` del 34 y genera un `CHANGELOG.md` con lo agregado, quitado y deprecado
- Casos: agregar una función y deprecar otra produce las dos líneas.

**40 🔴 Un sitio por versión.** `versioning` de Dokka.
- Firma: el plugin de versionado de Dokka (pide la versión) con dos versiones del módulo `docs`
- Casos: el sitio tiene un selector de versión y las dos páginas de `Money` difieren donde cambió la API.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Sitio de documentación del curso.** Dokka sobre `01-language` y `04-data`, con `Module.md` por sección y
ejemplos con `@sample`.
- Firma: la convención `learning.docs` (o una copia, si decides no compartir build-logic entre secciones) aplicada a las
  dos secciones, con KDoc completo en `basics` y `jdbc` y ejemplos que son pruebas del curso
- **Se verifica con:** la generación sin avisos con `failOnWarning`, todos los `@sample` resueltos, y una prueba de que
  cada declaración pública de `basics` y `jdbc` tiene KDoc.

[↑ Volver al índice](#índice)
