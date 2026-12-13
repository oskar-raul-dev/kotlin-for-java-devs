# 01 · `gradle` — Kotlin DSL, version catalogs, convention plugins en `build-logic`

<!-- toc -->
## Índice

- [01 · `gradle` — Kotlin DSL, version catalogs, convention plugins en `build-logic`](#01--gradle--kotlin-dsl-version-catalogs-convention-plugins-en-build-logic)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. El modelo de Gradle frente al de Maven](#1-el-modelo-de-gradle-frente-al-de-maven)
    - [2. Kotlin DSL](#2-kotlin-dsl)
    - [3. El Kotlin de Gradle y el del proyecto](#3-el-kotlin-de-gradle-y-el-del-proyecto)
    - [4. El catálogo de versiones](#4-el-catálogo-de-versiones)
    - [5. `buildSrc` frente a `build-logic`](#5-buildsrc-frente-a-build-logic)
    - [6. Plugins de convención](#6-plugins-de-convención)
    - [7. La API perezosa: `Property` y `Provider`](#7-la-api-perezosa-property-y-provider)
    - [8. La configuration cache](#8-la-configuration-cache)
    - [9. Toolchains y probar el build](#9-toolchains-y-probar-el-build)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `08-build` · **Paquete:** `dev.raul.oskar.learning.kotlin.gradle` · **Caso:** — (el propio build del curso)
**Enlaces:** [temario](../../Temario.md#08--gradle--kotlin-dsl-version-catalogs-convention-plugins-en-build-logic) · [ejercicios](../../../08-build/gradle/src/main/kotlin/dev/raul/oskar/learning/kotlin/gradle/Exercises.md) · [código](../../../08-build/gradle/src/main/kotlin/dev/raul/oskar/learning/kotlin/gradle/) · [plugins](../../../08-build/build-logic/src/main/kotlin/) · [pruebas](../../../08-build/build-logic/src/test/kotlin/dev/raul/oskar/learning/kotlin/gradle/)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-13. Lo que se afirma de Gradle está
> medido con Gradle 9.9.1 y lo comprueban las pruebas de TestKit de `build-logic`.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A leer y escribir builds de Gradle en Kotlin DSL, a centralizar versiones en un catálogo y a compartir configuración
entre módulos con plugins de convención en un `build-logic` incluido, en vez de copiar bloques. `08-build` es la única
sección del repo armada así: las demás repiten sus versiones a propósito (decisión 22), y esta muestra la alternativa
con lo que se gana y lo que se pierde.

[↑ Volver al índice](#índice)

## Teoría

### 1. El modelo de Gradle frente al de Maven

Maven describe un proyecto (`pom.xml`) y lo pasa por un **ciclo de vida fijo** (`validate` … `package` … `deploy`) al
que los plugins se enganchan. Gradle no tiene ciclo fijo: arma un **grafo de tareas** con sus dependencias y corre lo
que hace falta para las tareas pedidas. Un build pasa por tres fases:

1. **Inicialización:** lee `settings.gradle.kts`, decide qué proyectos y qué builds incluidos hay.
2. **Configuración:** corre cada `build.gradle.kts`; registra tareas y conecta sus entradas y salidas.
3. **Ejecución:** corre las acciones de las tareas del grafo que no están al día.

Lo que se escribe en el cuerpo de un script corre en la **configuración**, siempre, aunque la tarea no se ejecute. Por
eso el trabajo pesado va dentro de acciones de tarea, y por eso `tasks.register` (perezoso) le gana a `tasks.create`
(ejercicio 21). → [Build lifecycle][lifecycle]

[↑ Volver al índice](#índice)

### 2. Kotlin DSL

`build.gradle.kts` es Kotlin compilado contra la API de Gradle: el IDE completa y el compilador avisa. Lo que en Groovy
era dinámico aquí son **accesores tipados** que Gradle genera para lo que se aplicó en el bloque `plugins { }`:
`kotlin { }`, `application { }`, `implementation(…)`. Con `apply(plugin = "application")` el plugin se aplica igual,
pero los accesores no se generan: `application { mainClass.set(…) }` no compila (medido: el compilador del script cae
en el accesor de `plugins { }` y no encuentra `mainClass`; prueba `apply(plugin) gives no typed accessors`). En los
scripts precompilados de `build-logic` pasa lo mismo con el catálogo: no hay `libs.…`, y `learning.kotlin-jvm.gradle.kts`
lo pide por nombre (`the<VersionCatalogsExtension>().named("libs")`, `findLibrary("junit-bom")`). → [Kotlin DSL][kotlin-dsl]

[↑ Volver al índice](#índice)

### 3. El Kotlin de Gradle y el del proyecto

Gradle trae un Kotlin **embebido** para compilar los scripts; el proyecto usa el del plugin `kotlin("jvm")`.
`./gradlew --version` muestra el primero. En Gradle 9.9.1 coinciden (2.4.21 los dos), pero no siempre: el track
`22-legacy-kotlin19` compila con 1.9.22 dentro de un Gradle con Kotlin 2.x. `learning.build-info` guarda los dos en
`BuildInfo` (`projectKotlin` con `getKotlinPluginVersion()`, `gradleEmbeddedKotlin` con `embeddedKotlinVersion`), y la
prueba `the generated BuildInfo tells the project Kotlin from the one embedded in Gradle` comprueba que la stdlib que
corre es la del proyecto. La compatibilidad cruzada también existe: el plugin de Kotlin 1.9.22 usa APIs que Gradle 10
quita, y por eso ese track se queda en Gradle 9. → [Kotlin Gradle plugin][kgp]

[↑ Volver al índice](#índice)

### 4. El catálogo de versiones

`gradle/libs.versions.toml` tiene tres tablas: `[versions]`, `[libraries]` (alias → módulo y versión o `version.ref`) y
`[plugins]`. Gradle lo lee solo y genera accesores: un alias con guiones, guiones bajos o puntos se usa con puntos
(`kotlinx-serialization-json` → `libs.kotlinx.serialization.json`; `accessorFor` lo calcula y la prueba `catalog
aliases with dashes are used with dots` lo usa en un build real). Un alias puede no tener versión
(`junit-platform-launcher`) y tomarla de un BOM. Un catálogo **no es un BOM**: no fuerza versiones transitivas, solo da
nombres y versiones a quien las use; para alinear transitivas hacen falta plataformas (ejercicio 23). Un build incluido
(como `build-logic`) no ve el catálogo del build de afuera si no lo declara (`versionCatalogs { create("libs") {
from(files("../gradle/libs.versions.toml")) } }` en su `settings.gradle.kts`). → [Version catalogs][catalogs]

[↑ Volver al índice](#índice)

### 5. `buildSrc` frente a `build-logic`

Para compartir configuración, Maven usa un POM padre; Gradle tuvo `allprojects { }`/`subprojects { }` (acoplan los
proyectos y rompen la configuration cache y los *isolated projects*) y `buildSrc` (un directorio especial que se compila
antes que todo y entra en el classpath de todos los scripts: un cambio invalida la configuración entera). La forma
recomendada es un **build incluido** desde `pluginManagement { includeBuild("build-logic") }`: un build normal, con sus
propias pruebas, que expone plugins por id. `08-build/settings.gradle.kts` hace eso, y la raíz de `08-build` agrega
`build-logic:test` a su `test`. Medido: funciona también cuando `08-build` es a su vez un build incluido del composite de
la raíz del repo (Gradle aplana los builds incluidos anidados). → [Sharing build logic][sharing], [Composite builds][composite]

[↑ Volver al índice](#índice)

### 6. Plugins de convención

Un plugin de convención encapsula "cómo es un módulo de este repo". `learning.kotlin-jvm` reemplaza el bloque que se
repite en cada `build.gradle.kts` del curso (Kotlin JVM, `jvmToolchain(21)`, `kotlin.test` sobre JUnit con su BOM y el
launcher); `learning.quality`, `learning.docs` y `learning.kotlin-serialization` agregan lo suyo. Pueden ser **scripts
precompilados** (`src/main/kotlin/learning.quality.gradle.kts`: el nombre del archivo es el id) o **clases**
(`BuildInfoPlugin`, registrado en `gradlePlugin { }`). Una trampa medida: que el artefacto de un plugin esté en el
classpath de `build-logic` no hace que un subproyecto pueda escribir su id sin versión
(`id("org.jetbrains.kotlin.plugin.serialization")` da "plugin not found"); por eso existe `learning.kotlin-serialization`.
Y los plugins con versión que aplica un subproyecto (Shadow, GraalVM) se cargan una vez en la raíz con `apply false`: si
no, Gradle avisa que el plugin de Kotlin quedó cargado en varios classloaders. → [Precompiled script plugins][precompiled]

[↑ Volver al índice](#índice)

### 7. La API perezosa: `Property` y `Provider`

Una tarea bien escrita declara sus **entradas** y **salidas** con tipos perezosos (`Property<String>`, `MapProperty`,
`DirectoryProperty`) y anotaciones (`@Input`, `@OutputDirectory`). Así Gradle sabe cuándo está al día (`UP-TO-DATE`),
puede guardarla en la caché de build (`@CacheableTask`) y conecta dependencias solo: `GenerateBuildInfo` no lee nada al
configurar, y `BuildInfoPlugin` agrega su salida a las fuentes con `srcDir(task.flatMap { it.outputDirectory })`, de modo
que `compileKotlin` la corre sin `dependsOn` (prueba `build-info generates a source that the module compiles against`).
Los valores se conectan con proveedores (`project.provider { … }`, `providers.gradleProperty(…)`) y se leen recién en
`@TaskAction`. → [Lazy configuration][lazy], [Custom tasks][custom-tasks]

[↑ Volver al índice](#índice)

### 8. La configuration cache

Guarda el resultado de la fase de configuración (el grafo de tareas con sus entradas ya resueltas) y, si nada de lo que
la afecta cambió, se la salta: "Reusing configuration cache" (prueba `the configuration cache is reused when nothing
changed`). Para eso las acciones no pueden tocar el modelo mutable de Gradle al ejecutar: `project` dentro de un
`doLast` falla con "invocation of 'Task.project' at execution time is unsupported" (prueba `reading project at execution
time breaks the configuration cache`). Lo que se lee del entorno va por `providers` (variables, archivos, procesos con
`ValueSource`), que la caché registra como entradas. `08-build/gradle.properties` la deja encendida. → [Configuration cache][cc]

[↑ Volver al índice](#índice)

### 9. Toolchains y probar el build

`kotlin { jvmToolchain(21) }` fija el JDK con que se compila y prueba, independiente del que corre Gradle; Gradle lo
busca entre los JDK instalados (también los de SDKMAN) y puede pedirlo por fabricante (`packaging` pide uno de GraalVM).
Los plugins se prueban con **Gradle TestKit**: `GradleRunner` corre un build real en un directorio temporal con los
plugins del proyecto en su classpath (`withPluginClasspath`, metadatos que genera `kotlin-dsl`). `TestBuild` es el
ayudante de la lección. → [Toolchains][toolchains], [TestKit][testkit]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p 08-build :gradle:run --console=plain           # BuildInfo y el catálogo de la sección
./gradlew -p 08-build :gradle:test                          # el lector del catálogo y BuildInfo
./gradlew -p 08-build/build-logic test                      # los plugins, con TestKit (también en ./gradlew -p 08-build test)
./gradlew -p 08-build help --configuration-cache            # dos veces: la segunda reusa la caché
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `08-build/settings.gradle.kts`, `08-build/build.gradle.kts` y `gradle/libs.versions.toml`: cómo se arma la sección.
2. `build-logic/settings.gradle.kts` y `build-logic/build.gradle.kts`: un build incluido con su propio catálogo y TestKit.
3. `learning.kotlin-jvm.gradle.kts`: la convención que reemplaza el bloque repetido del repo.
4. `BuildInfoPlugin.kt`: un plugin binario con una tarea perezosa y cacheable.
5. `gradle/build.gradle.kts`: el resultado, sin versiones; `Catalog.kt` y `Main.kt`.
6. `ConventionPluginsTest.kt` y `TestBuild.kt`: cada trampa en un build real.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `gradle/libs.versions.toml` | El catálogo: versiones, librerías (incluidos plugins como librerías) y plugins | — | `GradleTest` (`the section catalog is parsed …`), `ConventionPluginsTest` (`catalog aliases with dashes are used with dots`) |
| `learning.kotlin-jvm.gradle.kts` | La convención Kotlin JVM con el catálogo pedido por nombre | — | `ConventionPluginsTest` (`one plugin id replaces the Kotlin, toolchain and JUnit blocks`) |
| `learning.kotlin-serialization.gradle.kts` | Un plugin de terceros expuesto por una convención | — | `PackagingTest` (lo usa `packaging`) |
| `BuildInfoPlugin.kt` | Extensión, tarea con `Property`/`MapProperty`, salida conectada a las fuentes | `BuildInfoPlugin`, `BuildInfoExtension`, `GenerateBuildInfo` | `ConventionPluginsTest` (`build-info generates a source …`), `GradleTest` (`the generated BuildInfo tells …`) |
| `Catalog.kt` | Leer un catálogo y calcular sus accesores | `parseCatalog`, `accessorFor`, `Catalog`, `CatalogLibrary`, `versionOf` | `GradleTest` (`dashes in an alias become dots …`, `string notation and comments are understood`) |
| `TestBuild.kt` | Builds de TestKit con los plugins y el catálogo | `TestBuild`, `build`, `fail` | Todas las de `build-logic` |
| `ConventionPluginsTest.kt` | Las trampas del temario | — | `the configuration cache is reused …`, `reading project at execution time breaks …`, `apply(plugin) gives no typed accessors` |
| `Main.kt` | Las versiones de Kotlin y el catálogo de la sección | `main` | — |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Gradle Kotlin DSL][kotlin-dsl], [Build lifecycle][lifecycle] y [Plugins][plugins] (Gradle 9.9.1).
- [Version catalogs][catalogs], [Sharing build logic between subprojects][sharing], [Precompiled script plugins][precompiled]
  y [Composite builds][composite].
- [Lazy configuration][lazy], [Custom tasks][custom-tasks], [Build cache][build-cache] y [Configuration cache][cc];
  [Isolated projects][isolated] para lo que viene.
- [Toolchains][toolchains] y [TestKit][testkit].
- [Kotlin Gradle plugin][kgp] (kotlinlang.org): compatibilidad entre versiones de Kotlin y de Gradle.

**Lecturas**

- [Organizing Gradle projects][organizing] (Gradle): dónde va cada cosa en un build de varios módulos.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 10 pruebas (4 del subproyecto `gradle` y 6 de TestKit en `build-logic`); 40 ejercicios más el ⚡
  (6 🎤; B9, tanda 2); 0 resueltos en `practice/`.
- **Falta:** nada de esta lección.

[lifecycle]: https://docs.gradle.org/9.9.1/userguide/build_lifecycle.html
[kotlin-dsl]: https://docs.gradle.org/9.9.1/userguide/kotlin_dsl.html
[plugins]: https://docs.gradle.org/9.9.1/userguide/plugins.html
[catalogs]: https://docs.gradle.org/9.9.1/userguide/version_catalogs.html
[sharing]: https://docs.gradle.org/9.9.1/userguide/sharing_build_logic_between_subprojects.html
[precompiled]: https://docs.gradle.org/9.9.1/userguide/implementing_gradle_plugins_precompiled.html
[composite]: https://docs.gradle.org/9.9.1/userguide/composite_builds.html
[lazy]: https://docs.gradle.org/9.9.1/userguide/lazy_configuration.html
[custom-tasks]: https://docs.gradle.org/9.9.1/userguide/custom_tasks.html
[build-cache]: https://docs.gradle.org/9.9.1/userguide/build_cache.html
[cc]: https://docs.gradle.org/9.9.1/userguide/configuration_cache.html
[isolated]: https://docs.gradle.org/9.9.1/userguide/isolated_projects.html
[toolchains]: https://docs.gradle.org/9.9.1/userguide/toolchains.html
[testkit]: https://docs.gradle.org/9.9.1/userguide/test_kit.html
[kgp]: https://kotlinlang.org/docs/gradle.html
[organizing]: https://docs.gradle.org/9.9.1/userguide/organizing_gradle_projects.html

[↑ Volver al índice](#índice)
