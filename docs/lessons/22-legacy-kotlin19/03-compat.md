# 03 · `compat` — `apiVersion`, `languageVersion`, compatibilidad binaria y `@Metadata`

<!-- toc -->
## Índice

- [03 · `compat` — `apiVersion`, `languageVersion`, compatibilidad binaria y `@Metadata`](#03--compat--apiversion-languageversion-compatibilidad-binaria-y-metadata)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. Dos contratos: fuente y binario](#1-dos-contratos-fuente-y-binario)
    - [2. `@Metadata`: lo que Kotlin le agrega a la JVM](#2-metadata-lo-que-kotlin-le-agrega-a-la-jvm)
    - [3. Una versión hacia adelante, todas hacia atrás](#3-una-versión-hacia-adelante-todas-hacia-atrás)
    - [4. `-language-version` y `-api-version`](#4--language-version-y--api-version)
    - [5. Lo que el compilador genera y rompe binarios](#5-lo-que-el-compilador-genera-y-rompe-binarios)
    - [6. Herramientas](#6-herramientas)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `22-legacy-kotlin19` (Kotlin 1.9.22) · **Paquete:** `dev.raul.oskar.learning.kotlin.compat` · **Caso:** Mercado (una librería chica de cotizaciones)
**Enlaces:** [temario](../../Temario.md#22--compat--apiversion-languageversion-compatibilidad-binaria-y-metadata) · [ejercicios](../../../22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/compat/Exercises.md) · [código](../../../22-legacy-kotlin19/src/main/kotlin/dev/raul/oskar/learning/kotlin/compat/) · [pruebas](../../../22-legacy-kotlin19/src/test/kotlin/dev/raul/oskar/learning/kotlin/compat/CompatTest.kt)

> Guía de estudio: teoría, mapa del código y fuentes. Enlaces revisados el 2026-12-12.

[↑ Volver al índice](#índice)

## Qué vas a aprender

A controlar la compatibilidad entre versiones de Kotlin para publicar y consumir librerías sin romper a nadie: qué
guarda Kotlin en cada `.class` (`@Metadata`), qué hacen `-language-version` y `-api-version`, hasta dónde lee un
compilador la metadata de otro, y qué cambios de una API rompen los binarios aunque el código fuente siga compilando.

[↑ Volver al índice](#índice)

## Teoría

### 1. Dos contratos: fuente y binario

Una librería tiene dos contratos con quien la usa. El de **fuente**: el código del cliente compila contra la versión
nueva. El **binario**: los `.class` del cliente, ya compilados contra la versión vieja, siguen funcionando con la
nueva sin recompilar. En Java se piensa sobre todo en el segundo (un jar en el classpath de otro); en Kotlin hay más
formas de romperlo sin darse cuenta, porque el compilador genera código que no se ve. → [Backward compatibility
guidelines for library authors][api-compat]

[↑ Volver al índice](#índice)

### 2. `@Metadata`: lo que Kotlin le agrega a la JVM

Cada clase compilada por Kotlin lleva la anotación `@Metadata`: la versión del formato (`mv`), el tipo de clase (`k`:
1 clase, 2 archivo, 3 sintética, 4 y 5 fachadas de varios archivos) y los datos de Kotlin codificados (`d1`, `d2`):
nulabilidad, parámetros por defecto, extensiones, `internal`. Cada módulo agrega `META-INF/<módulo>.kotlin_module`
con sus fachadas. Java los ignora; un compilador de Kotlin los necesita. `metadataOf` lee la anotación por
reflexión de Java (sin `kotlin-reflect`): las clases del track y la stdlib dan `1.9.0`, y `String` no tiene
(`CompatTest`). Si una herramienta borra `@Metadata` (un ofuscador agresivo), Java sigue funcionando y Kotlin pierde
todo eso. → [`Metadata`][metadata-api], [Kotlin Metadata JVM library][metadata-jvm]

[↑ Volver al índice](#índice)

### 3. Una versión hacia adelante, todas hacia atrás

Medido en B0 con los `kotlinc` instalados (la tabla del temario): una librería compilada con 2.4.21 se puede usar
desde 2.3.21, pero no desde 2.2.21, 2.0.21 ni 1.9.22 ("incompatible version of Kotlin… metadata is 2.4.0"). Al revés no
hay problema: una librería de 1.9.22 compila desde 2.4.21. La regla: un compilador lee la metadata de su versión y de
**una** más nueva. Por eso publicar una librería compilada con el último Kotlin deja afuera a quien está dos versiones
atrás.

[↑ Volver al índice](#índice)

### 4. `-language-version` y `-api-version`

`-language-version` limita la sintaxis y la semántica a las de una versión; `-api-version` limita la stdlib que el
código puede usar, para que corra con una stdlib vieja en el classpath (si no, `NoSuchMethodError` en ejecución). Los
dos tienen un piso: `kotlinc` 2.4.21 rechaza `1.9` ("no longer supported; use version 2.0 or greater") y avisa de
deprecación con `2.0` y `2.1` (medido). Y no convierten al compilador nuevo en el viejo: con `-language-version 2.0`
sigue siendo el frontend y el backend de 2.4. Sirven para librerías que soportan varias versiones, dentro de ese
rango. → [Compatibility modes][compat-modes]

[↑ Volver al índice](#índice)

### 5. Lo que el compilador genera y rompe binarios

`Api.kt` es la fachada `QuotesApi` (`@file:JvmName`) de una librería chica, y `facadeSignatures` muestra sus firmas de
JVM (`CompatTest`):

- **Parámetros por defecto**: `quote(ticker, currency = "USD")` genera `quote(String, String)` y un método sintético
  `quote$default(String, String, int, Object)`; **no** existe `quote(String)`. Agregar un parámetro con defecto en v2
  compila en el código fuente del cliente, pero sus `.class` viejos llaman a una firma que ya no existe:
  `NoSuchMethodError`.
- **`@JvmOverloads`** genera una sobrecarga real por defecto (`quoteFor(String)`, `(String,String)`,
  `(String,String,String)`): Java y los binarios viejos las encuentran.
- **`inline` pública y `const val`**: su contenido se copia en quien llama; cambiarlos no cambia los binarios ya
  compilados.
- **`data class` en la API**: un campo nuevo cambia `copy` y los `componentN`.

[↑ Volver al índice](#índice)

### 6. Herramientas

La compatibilidad binaria de una API pública se rompe sin querer, y la defensa es automática: guardar un *dump* de la
API (las firmas públicas, incluidas las sintéticas) y fallar el build si cambia sin actualizarlo. Es lo que hace el
*binary-compatibility-validator* de JetBrains (que en versiones recientes pasó al plugin de Kotlin como validación de
ABI ⚠️). El modo de API explícita (`-Xexplicit-api=strict`) ayuda desde el otro lado: obliga a escribir la visibilidad
y el tipo de cada declaración pública. → [binary-compatibility-validator][bcv]

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
cd 22-legacy-kotlin19 && ./gradlew run -Plesson=compat && ./gradlew test --tests '*.compat.*'
# a mano, en una carpeta temporal: compilar una librería con un kotlinc y consumirla con otro
~/.sdkman/candidates/kotlin/2.4.21/bin/kotlinc lib.kt -d lib.jar
~/.sdkman/candidates/kotlin/2.2.21/bin/kotlinc -cp lib.jar app.kt -d app.jar     # metadata 2.4 desde 2.2: error
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `Metadata.kt`: `metadataOf`, `kindName`, `kotlinModules`.
2. `Api.kt` y `facadeSignatures`: los parámetros por defecto vistos desde la JVM.
3. `CompatTest.kt` y `Main.kt`.
4. La tabla de `22 · compat` en el temario, y los ejercicios que la reproducen a mano.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `Metadata.kt` | `@Metadata` y `.kotlin_module` leídos sin `kotlin-reflect` | `MetadataInfo`, `metadataOf`, `kindName`, `kotlinModules` | `CompatTest` (`classes compiled by 1_9_22 carry metadata version 1_9_0`, `metadata says what kind of class it is`, `the stdlib on the classpath …`, `each Kotlin module ships a kotlin_module file`) |
| `Api.kt` | Parámetros por defecto, `@JvmOverloads` e `inline` en una API pública | `quote`, `quoteFor`, `spread`, `facadeSignatures` | `CompatTest` (`a default parameter becomes one method plus a synthetic default method`, `JvmOverloads generates one real overload per default`, `an inline function body is copied into the caller`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Compatibility modes][compat-modes]: `-language-version`, `-api-version` y su rango.
- [Backward compatibility guidelines for library authors][api-compat]: qué cambios rompen fuente o binario.
- [`Metadata`][metadata-api] (API) y [Kotlin Metadata JVM library][metadata-jvm] (para leer `d1`/`d2`).
- [Calling Kotlin from Java][java-interop]: `@JvmOverloads`, `@JvmName` y fachadas.

**Lecturas**

- [binary-compatibility-validator][bcv] (GitHub de JetBrains): cómo se guarda y compara el *dump* de una API.

**Videos**

- Ninguno verificado todavía: los que se encuentren se agregan después de revisar título, orador y año.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y 7 pruebas; 40 ejercicios más el ⚡ (6 🎤; B5, tanda 3); 0 resueltos en `practice/`.
- **Falta:** nada de B5.

[api-compat]: https://kotlinlang.org/docs/api-guidelines-backward-compatibility.html
[metadata-api]: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-metadata/
[metadata-jvm]: https://kotlinlang.org/docs/metadata-jvm.html
[compat-modes]: https://kotlinlang.org/docs/compatibility-modes.html
[bcv]: https://github.com/Kotlin/binary-compatibility-validator
[java-interop]: https://kotlinlang.org/docs/java-to-kotlin-interop.html

[↑ Volver al índice](#índice)
