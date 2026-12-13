# Ejercicios: Kotlin DSL, version catalogs, convention plugins en `build-logic` (gradle)

<!-- toc -->
## Índice

- [Ejercicios: Kotlin DSL, version catalogs, convention plugins en `build-logic` (gradle)](#ejercicios-kotlin-dsl-version-catalogs-convention-plugins-en-build-logic-gradle)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `gradle` · **Dónde se resuelven:** lo que es código Kotlin común, en `gradle/practice/ExNN<Nombre>.kt`
> (subproyecto `08-build/gradle`) con su prueba en `gradle/src/test/kotlin/.../gradle/practice/ExNN<Nombre>Test.kt`; lo
> que es un plugin o una tarea de Gradle, en `build-logic/src/main/kotlin` (scripts `learning.*.gradle.kts` o clases en
> `dev.raul.oskar.learning.kotlin.gradle.practice`) con su prueba de Gradle TestKit en
> `build-logic/src/test/kotlin/.../gradle/practice/ExNN<Nombre>Test.kt`, usando `TestBuild` · **Correr:**
> `./gradlew -p 08-build :gradle:test --tests '*.gradle.practice.*'` y `./gradlew -p 08-build/build-logic test --tests '*.gradle.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección: `parseCatalog`, `accessorFor`, `Catalog`, `CatalogLibrary`, `BuildInfo` (generado), los plugins
> `learning.kotlin-jvm`, `learning.build-info` (`BuildInfoPlugin`, `GenerateBuildInfo`) y `TestBuild` de las pruebas.
> Gradle 9.9.1 con la configuration cache encendida en `08-build/gradle.properties`: si algo la rompe, el build lo dice.
> "Explica en un comentario" va en la prueba, junto al caso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 05, 13, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿`buildSrc` o `build-logic`?** Una respuesta con un experimento.
- Firma: una prueba de TestKit con dos builds iguales, uno con la convención en `buildSrc` y otro en un `build-logic`
  incluido; en los dos se cambia un comentario de la convención y se vuelve a correr `compileKotlin`
- Casos: anota qué tareas se vuelven a ejecutar en cada uno (`result.tasks`). Responde en un comentario: `buildSrc`
  entra en el classpath de todos los scripts y un cambio invalida la configuración entera; un build incluido es un build
  normal, se cachea como tal y se comparte entre builds.

**02 🟢 El Kotlin de Gradle frente al del proyecto.** Lo que dice `--version`.
- Firma: una prueba que corre `./gradlew --version` (con `ProcessBuilder` desde la raíz del repo) y compara su línea
  `Kotlin:` con `BuildInfo.projectKotlin` y `BuildInfo.gradleEmbeddedKotlin`
- Casos: hoy coinciden (Gradle 9.9.1 trae 2.4.21); explica en un comentario qué pasa en el track `22-legacy-kotlin19`
  (Kotlin 1.9.22 en un Gradle con Kotlin 2.x embebido).

**03 🟢 Un alias nuevo en el catálogo.** Y su accesor.
- Firma: agrega `kotlinx-coroutines-core` (1.11.0) a `08-build/gradle/libs.versions.toml` y úsalo en el subproyecto
  `gradle` como `implementation(libs.kotlinx.coroutines.core)`
- Casos: compila; `accessorFor("kotlinx-coroutines-core")` da ese mismo texto; `parseCatalog` lo lee con su versión.

**04 🟢 `version.ref` frente a versión literal.** Lo que cambia al subir.
- Firma: `fun sharedVersions(catalog: Catalog): Map<String, List<String>>` (versión → alias que la usan por referencia)
- Casos: en el catálogo de la sección, `kotlin` la usan dos librerías; una librería con versión literal no aparece.

**05 🟢 🎤 ¿Qué es un version catalog?** Una respuesta con código.
- Firma: un comentario que compara el catálogo con `<dependencyManagement>` de Maven y con un BOM, y una prueba que
  muestra que un alias sin versión (`junit-platform-launcher`) la toma del BOM
- Casos: `catalog.versionOf("junit-platform-launcher") == null`; explica por qué un catálogo no es un BOM (no fuerza
  versiones transitivas, solo da nombres y versiones a quien los usa).

**06 🟢 Alias de plugins.** `libs.plugins.…`.
- Firma: `fun pluginAccessors(catalog: Catalog): List<String>`
- Casos: `libs.plugins.shadow` y `libs.plugins.graalvm.native` para el catálogo de la sección.

**07 🟢 Una propiedad del proyecto.** El `-Plesson` del repo.
- Firma: en el `build.gradle.kts` del subproyecto `gradle`, `val greeting = providers.gradleProperty("greeting").orElse("hola")`
  pasado a `run` como argumento
- Casos: `run` sin `-Pgreeting` imprime "hola"; con `-Pgreeting=chau`, "chau" (prueba con TestKit sobre una copia).
  Compara con `findProperty("lesson")` de las demás secciones: ¿cuál es perezosa?

**08 🟢 `jvmToolchain`.** El JDK del proyecto no es el de Gradle.
- Firma: una prueba de TestKit que compila con `jvmToolchain(17)` y lee la versión de clase del `.class` (`javap -v` o los
  bytes 6–7)
- Casos: versión de clase 61 aunque Gradle corra en 21; con `jvmToolchain(21)`, 65.

**09 🟢 Leer el catálogo con comentarios.** Robustez del parser.
- Firma: amplía `parseCatalog` para aceptar `version = { strictly = "…" }` (tabla anidada) sin romperse
- Casos: una librería con `strictly` devuelve esa versión; las demás no cambian.

**10 🟢 La tarea que más tarda.** `--profile`.
- Firma: un comentario con el resultado de `./gradlew -p 08-build build --profile` (o `--scan` si lo usas)
- Casos: anota las tres tareas más lentas y cuánto pesó la configuración frente a la ejecución.

**11 🟢 Accesores tipados de configuraciones.** `implementation(…)` frente a `"implementation"(…)`.
- Firma: un script precompilado en build-logic que agregue una dependencia de prueba con la forma entre comillas, y una
  explicación de por qué `learning.kotlin-jvm.gradle.kts` también la usa
- Casos: compila; con `testImplementation(…)` sin comillas en un script que no aplica el plugin de Kotlin en su
  `plugins { }`, no compila (copia el error).

**12 🟢 Tareas del catálogo.** Listar lo que hay.
- Firma: una tarea `printCatalog` en build-logic (`learning.catalog-report`) que imprime cada alias con su accesor
- Casos: TestKit: la salida tiene `libs.kotlinx.serialization.json`; la tarea es compatible con la configuration cache
  (dos corridas, la segunda con "Reusing configuration cache").

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué es la configuration cache y qué la rompe?** Tres formas de romperla.
- Firma: tres builds de TestKit que fallan con `--configuration-cache`: `project` en una acción (como la prueba de la
  lección), un `Task` guardado en una variable usada al ejecutar, y `System.getenv` leído al configurar sin `providers`
- Casos: copia el mensaje de cada uno; arregla cada uno (proveedor, `ValueSource`, `providers.environmentVariable`) y
  muestra que vuelve a reusarse. Responde en un comentario qué guarda la caché y por qué Gradle la quiere por defecto.

**14 🟡 `allprojects { }` frente a una convención.** El acoplamiento.
- Firma: un build de TestKit con tres subproyectos configurados desde la raíz con `subprojects { apply(plugin = …) }` y el
  mismo con `id("learning.kotlin-jvm")` en cada uno
- Casos: los dos compilan; con `--configuration-cache --configure-on-demand` (o *isolated projects* si tu Gradle lo
  permite) anota cuál falla o avisa. Explica en un comentario por qué la configuración compartida va en plugins.

**15 🟡 Una extensión con valores por defecto.** `convention()`.
- Firma: agrega a `BuildInfoExtension` una `MapProperty<String, String>` `extra` cuyos pares se suman a `BuildInfo`
- Casos: sin configurar, `BuildInfo` es igual; con `buildInfo { extra.put("team", "banco") }`, aparece `team`. La tarea
  sigue cacheable (corre dos veces: la segunda `UP-TO-DATE`).

**16 🟡 Entradas y salidas.** Por qué una tarea es `UP-TO-DATE`.
- Firma: una prueba de TestKit sobre `generateBuildInfo`: dos corridas sin cambios y una cambiando `version`
- Casos: `SUCCESS`, `UP-TO-DATE`, `SUCCESS`. Quita la anotación `@Input` de `values` (en una copia) y muestra que la
  tarea queda `UP-TO-DATE` aunque cambie la versión: el error que esconde una entrada no declarada.

**17 🟡 La caché de build.** `FROM-CACHE`.
- Firma: TestKit con `--build-cache` y un directorio de caché local propio: `generateBuildInfo`, `clean`, otra vez
- Casos: la segunda vez es `FROM-CACHE` (la tarea es `@CacheableTask`); sin la anotación, `SUCCESS`.

**18 🟡 Un plugin binario en vez de un script.** La misma convención como clase.
- Firma: `class KotlinJvmConventionPlugin : Plugin<Project>` que hace lo mismo que `learning.kotlin-jvm.gradle.kts`,
  registrado como `learning.kotlin-jvm-class`
- Casos: TestKit: un módulo con cada uno compila y prueba igual. Comenta qué ganas (tipos, depuración) y qué pierdes
  (los accesores tipados del script).

**19 🟡 🎤 Gradle frente a Maven.** El mismo proyecto en los dos.
- Firma: un `pom.xml` (en `src/test/resources`) equivalente al subproyecto `packaging` (Kotlin, kotlinx-serialization,
  fat jar con `maven-shade-plugin`) y un comentario que compara
- Casos: no hace falta correr Maven: la prueba cuenta líneas de los dos archivos. Responde en un comentario: modelo
  declarativo frente a grafo de tareas, ciclo de vida fijo frente a tareas, perfiles frente a propiedades y convenciones.

**20 🟡 Un `ValueSource`.** Leer el commit de git sin romper la caché.
- Firma: `abstract class GitCommit : ValueSource<String, ValueSourceParameters.None>` que corre `git rev-parse --short HEAD`
  con `ExecOperations`, usado por `learning.build-info` para `BuildInfo.commit`
- Casos: `BuildInfo.commit` tiene 7+ caracteres; la configuration cache se invalida cuando cambia el commit (dos corridas
  con un commit en el medio en un repo temporal) y se reusa si no cambió.

**21 🟡 `tasks.register` frente a `tasks.create`.** Configuración perezosa.
- Firma: dos builds de TestKit con 200 tareas cada uno, uno con `register` y otro con `create`, con un `println` en el
  bloque de configuración de cada tarea
- Casos: al correr `help`, con `register` no se imprime ninguna; con `create`, las 200. Mide el tiempo de configuración.

**22 🟡 Dependencias de un plugin de convención.** Versiones que vienen del catálogo.
- Firma: un script `learning.coroutines.gradle.kts` que agrega `kotlinx-coroutines-core` desde el catálogo con
  `libs.findLibrary(…)`
- Casos: TestKit: un módulo que lo aplica usa `runBlocking`; si el alias no existe en el catálogo, el error dice cuál
  (`findLibrary(…).get()` sobre `Optional` vacío: mejora el mensaje con `orElseThrow`).

**23 🟡 Plataformas.** Un BOM desde el catálogo.
- Firma: un alias `kotlin-bom` en el catálogo y su uso con `implementation(platform(libs.kotlin.bom))` en un módulo
- Casos: `dependencies --configuration runtimeClasspath` muestra las librerías de Kotlin alineadas a 2.4.21; explica en un
  comentario la diferencia con `enforcedPlatform`.

**24 🟡 Bloqueo de dependencias.** Builds reproducibles.
- Firma: activa `dependencyLocking { lockAllConfigurations() }` en un módulo de TestKit y genera `gradle.lockfile` con
  `--write-locks`
- Casos: con el archivo, un cambio de versión no declarado hace fallar la resolución; anota el mensaje.

**25 🟡 Compilación incremental de Kotlin.** Qué recompila.
- Firma: TestKit con dos archivos `A.kt` y `B.kt` (B usa A): cambiar el cuerpo de una función de A y luego su firma
- Casos: con `--info`, cuenta qué archivos recompila Kotlin en cada caso (cambio de cuerpo frente a cambio de ABI).

**26 🟡 Un wrapper que se verifica.** `distributionSha256Sum`.
- Firma: un comentario y una prueba que lee `gradle/wrapper/gradle-wrapper.properties` de la raíz del repo
- Casos: si no tiene `distributionSha256Sum`, la prueba lo dice; explica qué ataque evita y cómo se agrega con
  `./gradlew wrapper --gradle-distribution-sha256-sum …`.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 Un repo con catálogo y convenciones.** Qué se gana y qué se pierde.
- Firma: aplica el catálogo y un `build-logic` a una copia de `02-coroutines` (en un directorio temporal, con TestKit) y
  compara su `build.gradle.kts` antes y después
- Casos: las pruebas de la copia pasan igual. Responde en un comentario por qué este repo repite versiones a propósito
  (decisión 22: secciones independientes, cada una se entiende sola) y cuándo convendría lo contrario.

**28 🟠 Una tarea con *worker API*.** Trabajo en paralelo y aislado.
- Firma: `abstract class CountLines : DefaultTask()` que cuenta líneas de cada `.kt` con `WorkerExecutor.noIsolation()`
  (un trabajo por archivo) y escribe un reporte
- Casos: TestKit sobre 50 archivos: el reporte es correcto; con `--max-workers=1` y con 8, mismo resultado; mide tiempos.

**29 🟠 Tareas incrementales.** `InputChanges`.
- Firma: una tarea que procesa solo los archivos que cambiaron (`@Incremental`, `inputChanges.getFileChanges`)
- Casos: primera corrida procesa todos; cambiar uno procesa uno; borrar uno borra su salida.

**30 🟠 Un `Settings` plugin.** Convenciones para `settings.gradle.kts`.
- Firma: un plugin de settings (`Plugin<Settings>`) en un build incluido que registra repositorios y el catálogo
- Casos: TestKit: un build cuyo `settings.gradle.kts` solo aplica ese plugin resuelve dependencias y `libs.…`.

**31 🟠 Publicar en un repositorio local.** `maven-publish`.
- Firma: un `learning.library` que aplica `maven-publish` y publica `docs` en `build/repo` con sus fuentes
- Casos: el POM generado tiene las dependencias con su `scope` correcto (`implementation` → `runtime`, `api` →
  `compile`); otro build de TestKit consume la librería desde ese repo.

**32 🟠 `api` frente a `implementation`.** Lo que se filtra.
- Firma: dos módulos de TestKit, `core` y `app`, donde `core` expone en su API un tipo de una dependencia
- Casos: con `implementation`, `app` no compila al usar ese tipo; con `api`, sí. Explica qué cuesta poner todo en `api`
  (recompilación en cascada).

**33 🟠 🎤 Un build lento.** Diagnosticarlo.
- Firma: un build de TestKit con tres errores de rendimiento sembrados (trabajo pesado en la configuración, una tarea sin
  salidas declaradas que nunca queda al día, `create` en vez de `register`)
- Casos: muestra con tiempos el antes y el después de corregir cada uno. Responde en un comentario cómo buscarías esto
  en un build real (`--scan`, `--profile`, configuration cache, `--dry-run`).

**34 🟠 Fuentes generadas como dependencia inferida.** Sin `dependsOn`.
- Firma: una segunda tarea generadora (un archivo `Tickers.kt` desde una lista en `gradle.properties`) conectada a las
  fuentes con `srcDir(tarea.flatMap { … })`
- Casos: `compileKotlin` la corre sola (se ve en `result.tasks`); con `srcDir("build/generated/…")` como texto, no la
  corre y la compilación falla en un `clean build` (muéstralo).

**35 🟠 Variantes y *capabilities*.** Dos sabores de una librería.
- Firma: un módulo con un *feature variant* (`java { registerFeature("postgres") { … } }`) para el soporte de PostgreSQL
- Casos: un consumidor que pide la *capability* recibe la dependencia del driver; uno que no, no.

**36 🟠 Pruebas de integración como *test suite*.** Como `09-spring/springtesting`.
- Firma: una suite `integrationTest` en la convención (`jvm-test-suite`) que `check` corre después de `test`
- Casos: TestKit: un módulo con una prueba en cada suite: `check` corre las dos en orden; `test` solo la primera.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un plugin publicado.** El Plugin Portal en local.
- Firma: `learning.build-info` publicado con `java-gradle-plugin` + `maven-publish` en `build/repo` (con su *plugin
  marker*) y un build de TestKit que lo aplica con `id("learning.build-info") version "1.0"` desde ese repo
- Casos: el build externo genera `BuildInfo`; sin el *marker*, el `plugins { }` no lo encuentra (copia el error).

**38 🔴 Compatible con *isolated projects*.** El modo más estricto.
- Firma: corre `./gradlew -p 08-build build -Dorg.gradle.unsafe.isolated-projects=true` y corrige lo que falle en
  build-logic (lecturas de `rootProject`, por ejemplo en `learning.quality`)
- Casos: el build pasa con la opción; anota cada error que encontraste y cómo lo cambiaste.

**39 🔴 Un catálogo generado.** Del repo entero.
- Firma: una tarea que recorre los `build.gradle.kts` de todas las secciones del repo, extrae cada coordenada con versión
  y escribe un `libs.versions.toml` sugerido (agrupando versiones repetidas)
- Casos: el archivo generado lo lee `parseCatalog`; Kotlin 2.4.21 queda como una sola versión usada por muchas
  librerías; los tracks legacy (`20`–`22`) quedan fuera (explica por qué).

**40 🔴 Un build de varios repos.** Composite con sustitución.
- Firma: un build de TestKit que incluye otra copia de `docs` como build (`includeBuild`) y sustituye la dependencia
  publicada del ejercicio 31 por el proyecto incluido
- Casos: cambiar el código del build incluido cambia el resultado del consumidor sin publicar; con
  `dependencySubstitution` explícita, también para coordenadas que no coinciden.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Plugin de convención que genera el índice del README.** Un plugin en `build-logic` que recorre las lecciones
y sus `Exercises.md` y genera la tabla de lecciones y los conteos del README.
- Firma: `learning.readme-index` con una tarea `generateReadmeIndex` (entradas: los `Exercises.md` y los resultados de
  prueba de cada sección; salida: el fragmento de Markdown) y una tarea `verifyReadmeIndex` enganchada a `check` que
  compara el fragmento con la sección del README
- **Se verifica con:** pruebas del plugin con Gradle TestKit (un mini repo con dos lecciones, conteos correctos,
  compatible con la configuration cache), y una tarea `check` que falla si el README no coincide con lo generado.

[↑ Volver al índice](#índice)
