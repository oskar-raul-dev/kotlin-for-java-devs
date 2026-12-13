# Ejercicios: migrar de Kotlin 1.4 a 1.6 (y a 2.x) por saltos chicos

<!-- toc -->
## Índice

- [Ejercicios: migrar de Kotlin 1.4 a 1.6 (y a 2.x) por saltos chicos](#ejercicios-migrar-de-kotlin-14-a-16-y-a-2x-por-saltos-chicos)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `migration14` (track `20-legacy-kotlin14`, Kotlin 1.4.32) · **Dónde se resuelven:**
> `migration14/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../migration14/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `./scripts/legacy.sh 14 test --tests '*.migration14.practice.*'` o
> `cd 20-legacy-kotlin14 && sdk env && ./gradlew test --tests '*.migration14.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección · `[1.7]` = versión de Kotlin en que es estable · `[dep 1.5]` = deprecado en 1.5.
> Las herramientas de la lección: `scripts/migration-hops.sh <archivos.kt>` (errores y avisos con cada `kotlinc`,
> `VERSIONS=` para elegir y `VERBOSE=1` para el detalle), `scripts/version-probes.sh <nombre>` (una construcción) y el
> catálogo medido de `Hops.kt` (`BREAKAGES`, `HOP_PATH`, `breakagesBetween`, `errorsAt`). Las migraciones de verdad se
> hacen en **copias** fuera del track (`build/tmp` o una carpeta del scratchpad): las versiones del track no se tocan.
> SDKMAN trae `kotlinc` 1.4.31, 1.5.31, 1.6.21, 1.7.21, 1.8.20, 1.9.22 y de 2.0.21 a 2.4.21. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo migrarías un proyecto Kotlin viejo?** Una respuesta con el catálogo.
- Firma: una prueba que recorre `HOP_PATH` con `breakagesBetween` e imprime lo que aparece en cada salto
- Casos: el salto 1.4 → 1.5 tiene los avisos de la stdlib; 1.6 → 1.7, el error del `when`. Responde en un comentario:
  saltos chicos, pruebas en verde en cada uno, avisos limpiados antes del siguiente, librerías junto con el compilador.

**02 🟢 Correr el script.** Medir un archivo.
- Firma: corre `scripts/migration-hops.sh` sobre `language14/Quotes.kt` y copia la tabla a un comentario
- Casos: una prueba que fija (con una lista en el código) la versión donde aparece el primer aviso y la primera donde
  aparece un error. Explica por qué en 2.1.21 el número de avisos baja a 0.

**03 🟢 El subconjunto portable.** Leerlo.
- Firma: una prueba por cada función de `PortableQuotes.kt` contra su original de `language14`, con casos propios
- Casos: incluye el de la "ß" (`per-character upper case differs …`) y uno con `"i"` bajo `Locale("tr")` como defecto
  (`Locale.setDefault` en la prueba, restaurándolo al final): ¿qué da `toUpperCase()` y qué da la portable?

**04 🟢 `compareVersions`.** Bordes.
- Firma: pruebas de `compareVersions` con `"1.9.22"` frente a `"1.9"`, `"2.0"` frente a `"1.10"` y `"2.4.21"` frente a
  `"2.4.3"`
- Casos: los tres resultados; explica por qué comparar versiones como texto da "1.10" < "1.9".

**05 🟢 `inline class` → `value class`.** El salto 1.5.
- Firma: copia `Cents` a un archivo y migra a `@JvmInline value class` en una copia compilada con `kotlinc` 1.5.31
- Casos: con el script, el aviso "'inline' modifier is deprecated" desaparece en 1.5; en 1.4.31 la forma nueva no
  compila (copia el error).

**06 🟢 `toUpperCase` → `uppercase`.** Con `Locale`.
- Firma: tres versiones de `normalizeTicker`: la de 1.4, la portable y la de 1.5 en adelante (`uppercase()`)
- Casos: el script con las tres; explica qué `Locale` usa cada una.

**07 🟢 🎤 ¿Qué rompe más al subir de versión?** Con datos.
- Firma: una prueba que agrupa `BREAKAGES` por `Severity` y cuenta
- Casos: responde en un comentario con los números: los avisos de la stdlib son muchos pero mecánicos; los cambios de
  comportamiento (`BEHAVIOUR`) son pocos y peligrosos, porque no los marca el compilador.

**08 🟢 `max()` en 1.4, 1.6 y 1.7.** Tres comportamientos.
- Firma: `fun highest(prices: List<Long>)` con `max()`, compilada con 1.4.31, 1.6.21 y 1.7.21 (script con `VERBOSE=1`)
- Casos: aviso en 1.4, oculto (error) en 1.6, de vuelta y no nulo en 1.7 (`min-non-null`). Explica por qué el código
  que usaba `max() ?: 0` cambia de tipo al pasar a 1.7.

**09 🟢 `when` como sentencia.** Del silencio al error.
- Firma: un `sealed class` con tres hijas y un `when` como sentencia que cubre dos, compilado con 1.5.31, 1.6.21 y
  1.7.21
- Casos: sin aviso, aviso, error (copia los tres mensajes). Arréglalo de dos formas (rama `else` y rama explícita) y
  explica cuál prefieres y por qué.

**10 🟢 `-Xopt-in` → `-opt-in`.** El build.
- Firma: un archivo con `@OptIn(ExperimentalStdlibApi::class)` compilado con 1.4.31, 1.6.21 y 1.7.21, con y sin
  `-Xopt-in=kotlin.RequiresOptIn`
- Casos: la tabla de avisos; explica por qué en 1.7 la opción ya no hace falta.

**11 🟢 `sumBy` → `sumOf`.** Un reemplazo mecánico.
- Firma: tres funciones con `sumBy` sobre el feed (volumen, P&L en centavos, conteo) y su versión con `sumOf`
- Casos: mismos resultados; comenta qué ventaja tiene `sumOf` (sobrecargas para `Long`, `Double`, `BigDecimal`).

**12 🟢 El backend IR.** Nombres sintéticos.
- Firma: compila `Bytecode.kt` con 1.4.31 y con 1.5.31 y lista las clases generadas (`ls` del directorio de salida)
- Casos: anota en un comentario las diferencias de nombres (`$lambda`, `$1`); explica por qué eso rompe *stack traces*
  guardados y reglas de ofuscación.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué saltos chicos?** Un experimento.
- Firma: compila la mini app completa de `language14` directo con 2.4.21 y por saltos (1.5, 1.6, 1.7, 1.9, 2.0, 2.1,
  2.4), arreglando en cada uno
- Casos: con el salto directo, los errores llegan sin la historia de avisos que los anunciaba; con saltos, cada
  arreglo es chico y se prueba solo. Responde en un comentario con los números de cada estrategia.

**14 🟡 Agregar una entrada al catálogo.** Medir antes de escribir.
- Firma: una entrada nueva en una copia de `BREAKAGES` (en `practice/`) para algo que encuentres con el script (por
  ejemplo, el `addLast` de `ArrayDeque` con 1.7.21 sobre JDK 21)
- Casos: la entrada tiene su `probe` si agregas la línea a `scripts/version-probes.sh`; explica por qué el aviso del
  `addLast` depende del JDK con el que corre `kotlinc` y no de Kotlin.

**15 🟡 Librerías y metadata.** Subir Kotlin sin subir coroutines.
- Firma: en una copia del track, Kotlin 1.6.21 con kotlinx-coroutines 1.4.3, y Kotlin 1.4.32 con kotlinx-coroutines
  1.6.0
- Casos: el primero compila; el segundo falla con un error de metadata incompatible (cópialo). Explica la regla: un
  compilador lee metadata de su versión y de **una** más nueva (lección `compat` del track 19).

**16 🟡 Gradle obliga.** El plugin pide un rango.
- Firma: en una copia, Kotlin 1.9.22 con el Gradle 6.8.3 del track
- Casos: copia el error; busca en la documentación el Gradle mínimo de cada plugin (1.4, 1.6, 1.9, 2.4) y anótalo en
  una tabla. Explica por qué subir Kotlin puede obligar a subir Gradle y, con él, el JDK.

**17 🟡 `jvmTarget` al subir.** Del 1.6 al 1.8.
- Firma: una interfaz con un método con cuerpo, compilada con 1.4.31 y 1.5.31 sin opciones
- Casos: con 1.4.31 aparece `$DefaultImpls`; con 1.5.31, también (el `jvmTarget` cambió, el modo `default` no). Anota
  qué opción hacía falta (`-Xjvm-default=all`) y desde qué versión es el defecto (2.2: lección `interop`).

**18 🟡 Un registro por salto.** El formato.
- Firma: `data class HopLog(val from: String, val to: String, val broke: List<String>, val fixed: List<String>)` y una
  función que arma el registro desde la salida de `scripts/migration-hops.sh` (texto)
- Casos: con la salida real sobre `Quotes.kt`, el registro de 1.4 → 1.5 tiene los seis avisos.

**19 🟡 Deprecaciones con reemplazo.** `ReplaceWith`.
- Firma: una API propia `@Deprecated("…", ReplaceWith("newName(x)"))` en el track, y su uso
- Casos: el aviso aparece con el reemplazo; sube el nivel a `ERROR` y luego a `HIDDEN` y copia lo que pasa en cada
  uno. Explica que es el mismo mecanismo que usa la stdlib en `BREAKAGES`.

**20 🟡 🎤 ¿Cómo convences de migrar?** Con riesgos medibles.
- Firma: un comentario con tres argumentos medidos en el track: librerías congeladas (kotlinx-coroutines 1.4.3 es la
  última), deprecaciones que serán error, JDK viejo (Gradle 6.8.3 no corre en JDK 16+)
- Casos: una prueba por argumento que lo demuestra (el último, leyendo `java.version` y la documentación de Gradle).

**21 🟡 `buildList` estable.** Quitar opt-ins.
- Firma: `quoteLines` de `language14` compilada con 1.5.31, 1.6.21 y 1.7.21 con y sin `@OptIn`
- Casos: en qué versión el `@OptIn(ExperimentalStdlibApi::class)` sobra (aviso de opt-in innecesario o nada); mide
  con `scripts/version-probes.sh build-list`.

**22 🟡 `Duration` cambió de forma.** Antes de ser estable.
- Firma: el mismo cálculo de "edad de una cotización" con la API de `Duration` de 1.4 (`Duration.seconds(90)` o lo que
  mida el compilador) y la de 1.6 (`90.seconds`)
- Casos: compila cada una con su versión; copia el error de cruzarlas. Explica por qué las APIs experimentales
  cambian sin ciclo de deprecación.

**23 🟡 El modo de API explícita.** `explicitApi()` de 1.4.
- Firma: activa `-Xexplicit-api=strict` en una copia y compila `language14`
- Casos: copia los errores (falta `public` o el tipo de retorno); explica para qué servía en librerías y por qué
  ayuda a una migración (la API pública queda escrita).

**24 🟡 Pruebas que fijan el comportamiento.** Antes de tocar nada.
- Firma: diez pruebas de caracterización sobre `language14` (incluidos casos raros: vacío, espacios, "ß", lista vacía)
- Casos: las diez pasan con 1.4.32; serán la red de seguridad del ⚡. Explica qué es una prueba de caracterización.

**25 🟡 `values()` → `entries`.** El salto 1.9.
- Firma: `Exchange.byCode` con `values()` y con `entries` (compila esta en una copia con 1.9.22)
- Casos: mide con `scripts/version-probes.sh entries`; comenta por qué no hace falta migrarlo enseguida (no es
  deprecación) pero conviene (un arreglo nuevo por llamada).

**26 🟡 `Result` como retorno.** Simplificar una jerarquía.
- Firma: `parseQuote` con `QuoteResult` (1.4) y con `Result<Cents>` (1.5+, en una copia)
- Casos: los mismos casos de `Language14Test`; comenta qué se pierde (`Invalid` con motivo propio) y qué se gana.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 El salto a K2.** 1.9 → 2.0.
- Firma: compila la mini app con 1.9.22 y 2.0.21 con `VERBOSE=1` y lista los avisos nuevos y desaparecidos
- Casos: anota cada diferencia; responde en un comentario qué cambió en 2.0 que no fuera la sintaxis (otro frontend,
  otra inferencia, lambdas `invokedynamic`) y por qué el track 19 existe para eso.

**28 🟠 Un `when` que cambia de sobrecarga.** Inferencia.
- Firma: busca (o construye) un ejemplo donde 1.4 y 1.6 (o K1 y K2) eligen sobrecargas distintas con el mismo código
- Casos: la prueba imprime cuál se eligió en cada compilador (con el script y `kotlin -cp`); si no lo logras, documenta
  los intentos y lo que dice la *compatibility guide* al respecto.

**29 🟠 Migrar `coroutines14`.** Librería y compilador a la vez.
- Firma: el `LegacyPriceBoard` llevado a kotlinx-coroutines 1.5.2 (con Kotlin 1.5.31) en una copia
- Casos: copia los avisos nuevos (`ObsoleteCoroutinesApi`, opt-ins); explica por qué conviene migrar primero a
  `SharedFlow` en 1.4 (lección `coroutines14`) y después subir.

**30 🟠 Un plan de migración con fechas.** Para un servicio real (inventado).
- Firma: un comentario con el plan para un servicio de cotizaciones en 1.4.32 (Gradle 6.8, JDK 11, kotlinx-coroutines
  1.4.3, Spring Boot 2.4): saltos, orden, qué se sube con cada uno y qué pruebas corren
- Casos: cada paso con su criterio de "listo" medible; una prueba de juguete por paso que se pueda correr.

**31 🟠 Un detector de deprecaciones.** Sin compilar.
- Firma: `fun deprecationsIn(source: String, targetVersion: String): List<Breakage>` usando `BREAKAGES` y regex
- Casos: sobre `Quotes.kt` con destino 2.1 da los dos errores; compara con la salida real del script y anota los
  falsos positivos y negativos.

**32 🟠 La stdlib en runtime.** `-api-version`.
- Firma: compila un archivo que usa `uppercase()` con `kotlinc` 1.6.21 y `-api-version 1.4`
- Casos: copia el error ("is only available since Kotlin 1.5"); explica para qué sirve `-api-version` en una
  librería que todavía soporta usuarios de 1.4.

**33 🟠 🎤 ¿Qué no te avisa el compilador?** Cambios de comportamiento.
- Firma: tres pruebas que cambian de resultado entre versiones sin ningún aviso: el `toString()` de una lambda (1.4 →
  2.0), el `max()` de una lista vacía (`null` en 1.4, excepción en 1.7) y uno que encuentres tú
- Casos: cada prueba corre en el track y, en una copia, con la versión nueva (con `kotlinc` y `kotlin -cp`). Responde
  en un comentario cómo protegerse (pruebas de caracterización, no depender de `toString()`).

**34 🟠 Saltos en paralelo.** Una matriz.
- Firma: un script que compila la mini app con cada versión de `HOP_PATH` y produce una tabla markdown con errores y
  avisos por archivo
- Casos: la tabla coincide con la salida de `scripts/migration-hops.sh` archivo por archivo.

**35 🟠 Migrar sin Gradle.** Solo `kotlinc`.
- Firma: la mini app compilada y probada (con un `main` que corre las verificaciones) con `kotlinc` 1.6.21 y `kotlin`
- Casos: el `main` imprime las mismas verificaciones que `Migration14Test`; explica qué te da Gradle que aquí falta.

**36 🟠 El backend IR en 1.4.** Probarlo antes del salto.
- Firma: compila la mini app con `kotlinc` 1.4.31 y `-Xuse-ir`, y corre sus verificaciones
- Casos: las verificaciones pasan; compara las clases generadas con las de 1.5.31. Explica por qué probar el IR en 1.4
  era una forma de achicar el salto a 1.5.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Una herramienta de migración.** Reescritura automática.
- Firma: `fun migrate(source: String, to: String): String` que aplica los reemplazos mecánicos de `BREAKAGES`
  (`toUpperCase()` → `uppercase()`, `sumBy` → `sumOf`, `inline class` → `@JvmInline value class`, `toInt()` sobre un
  `Char` → `code`) con regex
- Casos: sobre `Quotes.kt`, el resultado compila **sin avisos** con 2.4.21 (script) salvo lo que no es mecánico
  (documéntalo). Compara con lo que haría OpenRewrite o el *quick fix* del IDE.

**38 🔴 La matriz de compatibilidad de la mini app.** Como librería.
- Firma: la mini app compilada a un jar con 1.4.31 y consumida desde 1.6.21, 1.9.22 y 2.4.21, y al revés
- Casos: la tabla de qué compila y qué no, con el error de cada caso; explica la regla de la metadata (lección
  `compat` del track 19).

**39 🔴 Migrar `android14` a 1.8.** Sin `kotlin-android-extensions`.
- Firma: el Android de juguete compilado con 1.8.20 en una copia (los synthetics reales no aplican aquí: averigua con
  la fuente en qué versión el plugin dejó de funcionar y documenta qué pasaría en una app de verdad)
- Casos: el script sobre los archivos de `android14`; una lista de lo que una app real tendría que cambiar en ese
  salto.

**40 🔴 La migración completa del track.** Hasta 2.4.
- Firma: una copia completa del track 20 llevada a Kotlin 2.4.21 (Gradle 9.9.1, JDK 21, kotlinx-coroutines 1.11.0),
  con un commit por salto en una rama propia (no en `main`)
- Casos: las 28 pruebas del track en verde en cada salto (adaptando solo lo que el salto obliga); un registro por
  salto. Es el ⚡ a lo grande.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Migración paso a paso.** La mini app de 1.4 subida a 1.6, 1.9 y 2.4, con un commit por salto de versión.
- Firma: una copia de `language14` (y su prueba) en un repositorio aparte o en una rama propia, con un commit por salto
  (1.4 → 1.5 → 1.6 → 1.7 → 1.9 → 2.0 → 2.1 → 2.4) y `migration14/practice/Ex41Log.md` con el registro
- Reglas: cada commit compila con el compilador real de su versión (Gradle y JDK de la época, o `kotlinc` del
  contenedor/SDKMAN); los avisos de un salto se limpian antes del siguiente; el registro de cada salto dice qué se
  rompió, qué lo anunciaba (aviso del salto anterior) y cómo se arregló, con la entrada de `BREAKAGES` que lo cubre.
- **Se verifica con:** las mismas pruebas en verde en cada commit, con el compilador real de cada versión
  (`scripts/migration-hops.sh` sin errores en la versión de ese commit), y el registro por salto completo.

[↑ Volver al índice](#índice)
