# Ejercicios: `apiVersion`, `languageVersion`, compatibilidad binaria y `@Metadata`

<!-- toc -->
## Índice

- [Ejercicios: `apiVersion`, `languageVersion`, compatibilidad binaria y `@Metadata`](#ejercicios-apiversion-languageversion-compatibilidad-binaria-y-metadata)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `compat` (track `22-legacy-kotlin19`, Kotlin 1.9.22) · **Dónde se resuelven:**
> `compat/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../compat/practice/ExNN<Nombre>Test.kt`, dentro del
> track · **Correr:** `cd 22-legacy-kotlin19 && ./gradlew test --tests '*.compat.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Usa la lección (`metadataOf`, `kindName`, `kotlinModules`, la fachada `QuotesApi` con `quote`, `quoteFor`, `spread` y
> `facadeSignatures`) y los `kotlinc` de SDKMAN (1.4.31 a 2.4.21) para compilar y consumir jars a mano en una carpeta
> temporal (el scratchpad o `build/tmp`): `kotlinc a.kt -d lib.jar` y `kotlinc -cp lib.jar b.kt -d app.jar`, y
> `kotlin -cp lib.jar:app.jar MainKt` para correr. La tabla medida de la lección está en el temario (`22 · compat`). El
> ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué hacen `-language-version` y `-api-version`?** Medido.
- Firma: compila un archivo con `uppercase()` y otro con `data object` usando `kotlinc` 2.4.21 con
  `-language-version 2.0` y con `-api-version 2.0`, y con `1.9`
- Casos: copia lo que pasa en cada combinación. Responde en un comentario: `-language-version` limita la sintaxis y la
  semántica; `-api-version` limita la stdlib que se puede usar (para que corra con una stdlib vieja); los dos tienen un
  piso.

**02 🟢 Leer `@Metadata`.** De una clase tuya.
- Firma: una prueba que lee `metadataOf` de una clase, un `object`, una `data class` y un archivo con funciones sueltas
- Casos: versión `1.9.0` en todas; el `kind` de cada una con `kindName`.

**03 🟢 Una clase de Java no tiene metadata.** Y una de la stdlib sí.
- Firma: `metadataOf` sobre `String::class.java`, `java.util.ArrayList` y `kotlin.collections.ArrayDeque`
- Casos: `null`, `null` y la de la stdlib; explica por qué `kotlin.collections.ArrayList` es un `typealias`.

**04 🟢 `META-INF/*.kotlin_module`.** Contarlos.
- Firma: `kotlinModules()` en una prueba y la lista de jars del classpath
- Casos: el del track y el de la stdlib están; explica qué guarda el archivo (las fachadas `…Kt` de cada paquete).

**05 🟢 La fachada de un archivo.** `@file:JvmName`.
- Firma: un archivo con dos funciones y `@file:JvmName("TicksApi")`
- Casos: `Class.forName("…TicksApi")` existe y su `kind` es "archivo"; sin la anotación, se llamaría `…Kt`.

**06 🟢 Parámetros por defecto en el bytecode.** `$default`.
- Firma: `facadeSignatures()` después de agregar una función con dos parámetros por defecto
- Casos: aparece una firma completa y una `$default`; explica qué hace la máscara `int`.

**07 🟢 🎤 ¿Qué es la versión de metadata?** Una respuesta.
- Firma: una prueba que lee `mv` de una clase del track y de la stdlib
- Casos: los dos `1.9.0`. Responde en un comentario: es la versión del formato de los datos de Kotlin en el `.class`;
  un compilador lee la de su versión y la de **una** versión más nueva, y rechaza las demás.

**08 🟢 `@JvmOverloads`.** Las sobrecargas reales.
- Firma: `facadeSignatures()` filtrado por `quoteFor`
- Casos: tres sobrecargas; explica por qué Java (y un binario viejo) las necesita.

**09 🟢 `inline` público.** El cuerpo se copia.
- Firma: una función `inline` pública y su uso desde otro archivo; compila, cambia el cuerpo y recompila solo el que la
  define (con `kotlinc` a mano)
- Casos: el binario que la llamaba sigue con el cuerpo viejo; explica por qué cambiar una `inline` pública es un cambio
  que "no se ve".

**10 🟢 `const val` también se copia.** Medido.
- Firma: un `const val SPREAD_LIMIT` en una librería y su uso en otra unidad, compiladas a mano
- Casos: cambiar el valor y recompilar solo la librería no cambia al que la usa; explica por qué (se inlinea).

**11 🟢 El piso de `-language-version`.** Por versión de compilador.
- Firma: para `kotlinc` 1.9.22, 2.0.21 y 2.4.21, la `-language-version` más baja que aceptan (prueba bajando)
- Casos: una tabla en un comentario; compárala con la del temario (2.4.21 rechaza 1.9).

**12 🟢 Avisos de versiones viejas.** `-language-version 2.0` en 2.4.
- Firma: compila con `kotlinc` 2.4.21 y `-language-version 2.0`, `2.1` y `2.2`
- Casos: cuáles avisan de deprecación (el temario dice 2.0 y 2.1); anótalo.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué versión de Kotlin elegirías para compilar una librería pública?** Con la matriz.
- Firma: un comentario con la regla (compilar con el más nuevo y bajar `-language-version`/`-api-version` al mínimo que
  quieres soportar) y una prueba a mano: una librería compilada con 2.4.21 y `-language-version 2.2 -api-version 2.2`,
  consumida desde 2.2.21
- Casos: ¿compila? (la metadata sigue siendo de 2.4: mídelo). Responde la pregunta con lo medido.

**14 🟡 Metadata de una versión más nueva.** Hacia adelante.
- Firma: una librería compilada con 2.4.21 y consumida desde 2.3.21 y desde 2.2.21
- Casos: la primera compila, la segunda no (copia el error); coincide con el temario.

**15 🟡 Hacia atrás.** Una librería de 1.9 desde 2.4.
- Firma: `Api.kt` del track compilado con 1.9.22 a un jar y usado desde 2.4.21
- Casos: compila y corre; anota si aparece algún aviso.

**16 🟡 `-api-version` y la stdlib en runtime.** `NoSuchMethodError`.
- Firma: un programa compilado con 2.4.21 que usa algo de la stdlib nueva (por ejemplo, `Uuid`), corrido con la stdlib
  de 1.9.22 en el classpath
- Casos: copia el error; recompila con `-api-version 1.9` (si lo acepta) o la más baja posible y explica qué evita.

**17 🟡 Agregar un parámetro con defecto rompe binarios.** Medido.
- Firma: v1 de una librería con `quote(ticker)`, un cliente compilado contra v1, v2 con `quote(ticker, currency = "USD")`
- Casos: el cliente recompilado funciona; el cliente viejo con v2 da `NoSuchMethodError` (cópialo). Arréglalo con una
  sobrecarga explícita o `@JvmOverloads` y comprueba.

**18 🟡 Cambiar `val` por `var`.** ¿Compatible?
- Firma: v1 con `val price`, v2 con `var price`, y un cliente compilado contra v1
- Casos: qué pasa (agregar un *setter* no rompe; quitarlo sí: prueba las dos direcciones).

**19 🟡 `data class` en una API pública.** `copy` y `componentN`.
- Firma: v1 de `data class Tick(ticker, price)`, v2 con un campo más, y un cliente que usa `copy` y desestructuración
- Casos: el cliente viejo con v2: qué se rompe (`copy` cambia de firma); explica por qué las guías recomiendan no exponer
  `data class` en librerías.

**20 🟡 🎤 ¿Qué rompe la compatibilidad binaria sin que te des cuenta?** Una lista con pruebas.
- Firma: cinco cambios que compilan en el código fuente del cliente pero rompen sus binarios (defecto nuevo, `inline`
  cambiada, `const` cambiado, `data class` con campo nuevo, parámetro que cambia de tipo a supertipo)
- Casos: uno medido de punta a punta; los demás explicados. Responde en un comentario qué herramienta lo detecta
  (binary-compatibility-validator / ABI validation).

**21 🟡 `@PublishedApi internal`.** Lo que `inline` expone.
- Firma: una función `inline` pública que llama a una `internal` marcada `@PublishedApi`
- Casos: `facadeSignatures` muestra el método `internal` como público en el bytecode; explica por qué cuenta como API.

**22 🟡 `internal` en el bytecode.** El nombre alterado.
- Firma: una función `internal` en una clase y su nombre en `declaredMethods`
- Casos: el nombre lleva `$<módulo>`; explica por qué Java la ve pública pero con nombre raro.

**23 🟡 `value class` en una API.** El *mangling*.
- Firma: `fun price(c: Cents): Cents` con `@JvmInline value class Cents` y su nombre en el bytecode
- Casos: el sufijo medido; explica qué pasa si cambias el tipo envuelto en v2.

**24 🟡 Borrar `@Metadata`.** Lo que se rompe.
- Firma: un jar de la librería sin la anotación `@Metadata` (procesado con ASM o con un ofuscador en modo agresivo; si
  no es práctico, documenta el experimento) consumido desde Kotlin y desde Java
- Casos: desde Java sigue funcionando; desde Kotlin se pierden los parámetros por defecto, la nulabilidad y las
  extensiones. Anota lo que veas.

**25 🟡 Explicit API mode.** La API escrita.
- Firma: `-Xexplicit-api=strict` en una copia y `Api.kt`
- Casos: copia los errores; explica por qué ayuda a no romper la API sin querer.

**26 🟡 La matriz chica.** Dos compiladores.
- Firma: un script que compila una librería de una función con 1.9.22 y 2.4.21 y la consume desde los dos
- Casos: las cuatro combinaciones con su resultado; es el ensayo del ⚡.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo publicarías una librería que soporte Kotlin 2.0 a 2.4?** Un plan medido.
- Firma: un comentario con el plan (compilador, `-language-version`, `-api-version`, stdlib mínima declarada, pruebas
  de consumo con cada compilador) y el script que lo comprueba
- Casos: el script en verde para 2.0.21 a 2.4.21; responde en un comentario qué cuesta soportar cada versión más.

**28 🟠 Leer `d1`/`d2`.** Lo que guarda la metadata.
- Firma: imprime `data1` y `data2` de `@Metadata` de una clase del track
- Casos: `d2` tiene nombres legibles (propiedades, funciones); explica por qué `d1` está codificado (protobuf) y qué
  librería lo lee (`kotlin-metadata-jvm`).

**29 🟠 `kotlin-metadata-jvm`.** Leer la metadata en serio.
- Firma: agrega (en una copia del build) la librería de lectura de metadata compatible con 1.9 y lista las funciones,
  sus parámetros por defecto y su nulabilidad de `QuotesApi`
- Casos: `quote` tiene `currency` con defecto; anota la versión que usaste.

**30 🟠 Un ABI *dump* a mano.** Firmas públicas.
- Firma: `fun abiDump(classes: List<Class<*>>): List<String>` con las firmas públicas (incluidas las sintéticas) en
  orden
- Casos: el *dump* de la v1 y la v2 del 17; un diff que muestra el método perdido.

**31 🟠 Compatibilidad hacia atrás de la stdlib.** Una app vieja con stdlib nueva.
- Firma: un jar compilado con 1.4.31 corrido con la stdlib de 2.4.21
- Casos: corre (la stdlib mantiene compatibilidad binaria); busca una función deprecada con `HIDDEN` y comprueba si el
  binario viejo todavía la encuentra.

**32 🟠 `-Xjvm-default`.** Interfaces en la API.
- Firma: una interfaz con un método con cuerpo en una librería, compilada con 1.9.22 con y sin `-Xjvm-default=all`, y
  una clase Java que la implementa
- Casos: qué pasa al cambiar el modo en v2 con el cliente Java viejo; anota el error.

**33 🟠 🎤 ¿Por qué `-language-version` no convierte al compilador nuevo en el viejo?** Medido.
- Firma: el mismo archivo con un smart cast de K2 compilado con 2.0.21 y `-language-version 1.9` (si lo acepta) y con
  1.9.22
- Casos: lo que da cada uno; responde en un comentario que el modo de lenguaje no cambia el frontend ni el backend.

**34 🟠 Una librería multi-versión con *source sets*.** Por versión de stdlib.
- Firma: un diseño (comentario) y un prototipo de una función que usa `Uuid` si la stdlib lo tiene y `java.util.UUID`
  si no, elegida en tiempo de ejecución
- Casos: corre con la stdlib de 1.9.22 y la de 2.4.21; explica los costos.

**35 🟠 Detectar la versión de metadata de un jar.** Sin cargarlo.
- Firma: `fun metadataVersionsIn(jar: Path): Map<String, List<Int>>` leyendo los `.class` con ASM (o a mano: la
  anotación en el *constant pool*)
- Casos: un jar compilado con 1.9.22 y otro con 2.4.21; los valores medidos.

**36 🟠 El "una versión adelante", al límite.** 2.4 desde 2.3 con todo.
- Firma: una librería compilada con 2.4.21 que usa lo más nuevo de 2.4 (context parameters en la API) consumida desde
  2.3.21
- Casos: ¿compila? Copia lo que pase y explícalo.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Un validador de ABI de juguete.** Para tu librería.
- Firma: una tarea de Gradle (en una copia) que guarda el *dump* del 30 en un archivo y falla si cambia sin actualizarlo
- Casos: cambia `quote` agregando un defecto y la tarea falla; actualiza el archivo y pasa.

**38 🔴 Matriz con Java.** Consumidores Java y Kotlin.
- Firma: la librería del ⚡ consumida también desde Java 21 (con `javac`)
- Casos: la columna Java de la matriz; explica por qué Java no mira la metadata.

**39 🔴 Migrar una librería a 2.x sin romper a los de 1.9.** Un plan con pruebas.
- Firma: una librería de 1.9 llevada a compilar con 2.4.21, manteniendo consumidores en 2.3.21 (la regla de una
  versión) y documentando qué pasa con los de 1.9
- Casos: el script de consumo en verde para lo que se soporta; la nota de *breaking change* para lo demás.

**40 🔴 La tabla del temario, reproducida.** Con un script propio.
- Firma: un script que reproduce cada fila de la tabla de `22 · compat` del temario
- Casos: coincide fila por fila; si alguna cambió, anota la diferencia y la versión.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Matriz de compatibilidad.** Una librería chica compilada con 1.9, 2.0, 2.2 y 2.4 y consumida desde cada uno de
esos compiladores.
- Firma: `scripts/compat-matrix.sh` (o `compat/practice/compat-matrix.sh`) que compila una librería de dos o tres
  funciones públicas del Mercado con cada `kotlinc` (1.9.22, 2.0.21, 2.2.21, 2.4.21), la consume desde cada uno y
  produce una tabla 4 × 4; y `compat/practice/Ex41Matrix.md` con la tabla y su explicación
- Reglas: carpetas temporales, nada de versiones del repo tocadas; cada celda con el resultado (compila/no compila) y,
  si no compila, el error resumido.
- **Se verifica con:** el script que reproduce la matriz completa (compila y usa en cada combinación) y su tabla de
  resultados, que coincide con la medida en el temario.

[↑ Volver al índice](#índice)
