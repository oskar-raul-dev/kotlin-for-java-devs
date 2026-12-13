# Ejercicios: lo que cambió en el paso A7 (K1 → K2) y por qué

<!-- toc -->
## Índice

- [Ejercicios: lo que cambió en el paso A7 (K1 → K2) y por qué](#ejercicios-lo-que-cambió-en-el-paso-a7-k1--k2-y-por-qué)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `k2migration` (track `22-legacy-kotlin19`, Kotlin 1.9.22) · **Dónde se resuelven:**
> `k2migration/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../k2migration/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `cd 22-legacy-kotlin19 && ./gradlew test --tests '*.k2migration.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> La materia prima es [`docs/k2-notes.md`](../../../../../../../../../docs/k2-notes.md) (la bitácora de A7) y el código de
> la lección (`Warnings.kt`: los tres avisos; `Migration.kt`: el registro de A7 como datos). La herramienta principal
> es `scripts/migration-hops.sh` (`VERSIONS="1.9.22 2.0.21 2.3.21 2.4.21" VERBOSE=1`). Las migraciones de verdad se
> hacen en **copias** (`build/tmp` o el scratchpad), nunca en el track ni en la base. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Qué rompe K2 en un proyecto real?** Con los datos de A7.
- Firma: una prueba que recorre `A7` y fija lo que dice `k2-notes.md`: cuatro subpasos, 123 pruebas en verde en
  todos, avisos nuevos solo en A7.2
- Casos: los valores exactos. Responde en un comentario: en A7 no se rompió nada; hubo avisos nuevos (llegados en 2.3)
  y un cambio de comportamiento sin aviso (`toString()` de las lambdas).

**02 🟢 Medir `Warnings.kt`.** La tabla.
- Firma: corre `scripts/migration-hops.sh` sobre `Warnings.kt` con 1.9.22 a 2.4.21 y fija el resultado en un comentario
- Casos: la tabla coincide con la del KDoc de `Warnings.kt`; si una versión nueva la cambia, anótalo.

**03 🟢 El `!!` en el mismo módulo.** K1 ya avisa.
- Firma: una función propia con `checkPresent(x.id)` seguido de `x.id!!` sobre una `data class` del track
- Casos: el build del track da el aviso (cópialo); sin el `!!` compila. Explica por qué en el mismo módulo K1 sí puede.

**04 🟢 El `!!` entre módulos.** El caso de A7.
- Firma: la misma función en `src/test` sobre `Account` (de `src/main`)
- Casos: sin el `!!` no compila en K1 (copia el mensaje "public API property declared in different module"). Explica
  qué significa "módulo" para el compilador (cada *source set* compilado aparte).

**05 🟢 `Long::class.java` frente a `javaObjectType`.** Primitivo o caja.
- Firma: pruebas de `Long::class.java`, `Long::class.javaObjectType`, `Long::class.javaPrimitiveType` y
  `java.lang.Long::class.java`
- Casos: cuáles son iguales; explica para qué sirve cada uno en código de JPA (`em.find(Account::class.java, 1L)`).

**06 🟢 Arreglos con `==`.** La trampa.
- Firma: `sameDigits` y `sameDigitsByContent` con arreglos iguales, distintos y el mismo
- Casos: los seis resultados; explica qué hace `==` sobre arreglos en Kotlin (`equals` de Java: identidad).

**07 🟢 🎤 ¿Por qué cambian los avisos al migrar?** Una respuesta.
- Firma: una prueba por cada aviso de `Warnings.kt` que muestra que el código hace lo mismo en ejecución
- Casos: los tres pasan. Responde en un comentario: el compilador nuevo analiza más (smart casts, flujo) y agrega
  diagnósticos; los avisos suelen señalar código redundante o una trampa, no un error.

**08 🟢 La lambda que cambia de nombre.** Sin aviso.
- Firma: imprime el `toString()` de una lambda en el track y compara con lo anotado en `k2-notes.md` para 2.4.21
- Casos: `Function1<…>` en el track; explica qué log o prueba de tu proyecto dependería de eso.

**09 🟢 Subpasos.** Por qué Gradle primero.
- Firma: una prueba sobre `unsafeSubsteps` con un registro inventado donde un subpaso pierde pruebas
- Casos: se detecta el subpaso; explica por qué A7 subió Gradle antes que Kotlin.

**10 🟢 Opt-ins que sobran.** kotlinx-serialization 1.6.2 → 1.13.0.
- Firma: lee la sección de librerías de `k2-notes.md` y escribe en un comentario qué opt-in dejó de hacer falta
- Casos: una prueba en el track con un `@OptIn` de la stdlib que en 2.4 sobre (búscalo con `version-probes.sh`).

**11 🟢 El BOM de JUnit.** La trampa del track.
- Firma: quita (en una copia del build) el `platform("org.junit:junit-bom:5.10.3")` y el launcher
- Casos: copia el error "Failed to load JUnit Platform"; explica por qué Gradle 9 lo necesita con `kotlin-test-junit5`
  1.9.22.

**12 🟢 Gradle 10 y el plugin 1.9.22.** Avisos del build.
- Firma: corre el track con `--warning-mode=all` y copia las deprecaciones
- Casos: las mismas que dice `k2-notes.md` (o las que veas hoy); explica por qué el track se queda en Gradle 9.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Cómo planificarías el paso a K2?** Para un servicio inventado.
- Firma: un comentario con el plan para un servicio en 1.9 con Spring Boot 3.2, kotlinx-serialization y MockK:
  subpasos, qué sube cada uno, qué pruebas corren y qué se compara (salida de los `Main`, logs)
- Casos: cada subpaso con su criterio de "listo"; una prueba de juguete por subpaso en el track.

**14 🟡 Avisos de 2.3, no de 2.0.** Encontrar por qué.
- Firma: busca en las notas de 2.3 (`whatsnew23`) o en el issue tracker el origen de los tres avisos de `Warnings.kt`
- Casos: anota la fuente de cada uno (o que no la encontraste); responde en un comentario por qué A7 no podía ver que
  eran de 2.3 (saltó de 1.9.22 a 2.4.21).

**15 🟡 Un aviso nuevo, un arreglo.** Para cada uno.
- Firma: una copia de `Warnings.kt` arreglada para 2.4.21 (sin `!!`, con `javaObjectType`, con `contentEquals`)
- Casos: el script con 0 avisos en 2.4.21 y en 1.9.22 (¿el `!!` quitado compila en K1 en el mismo módulo? sí:
  compruébalo).

**16 🟡 `-Werror` y la migración.** Un aviso que rompe el build.
- Firma: `kotlinc` 2.4.21 con `-Werror` sobre `Warnings.kt`
- Casos: copia el resultado; explica por qué un proyecto con `allWarningsAsErrors` no compila después de migrar aunque
  no haya cambiado nada (y por qué `01-language` no lo usa).

**17 🟡 Comparar salidas de `Main`.** Como en A7.
- Firma: un script que corre los `Main` del track, guarda la salida y la compara con una corrida anterior
- Casos: idénticas en dos corridas; explica qué líneas cambiarían con K2 (la de la lambda).

**18 🟡 Smart casts nuevos en tu código.** Encontrar `!!` y casts que sobran.
- Firma: compila los archivos del track con 2.4.21 (script, `VERBOSE=1`) y lista los avisos de "unnecessary"
- Casos: la lista; arregla uno en una copia y comprueba que sigue compilando en 1.9.22.

**19 🟡 Contratos experimentales.** `@OptIn(ExperimentalContracts::class)`.
- Firma: `checkPresent` sin el opt-in (en una copia)
- Casos: copia el error de 1.9.22 y de 2.4.21; mide `contracts` con `version-probes.sh`. Explica por qué siguen
  experimentales.

**20 🟡 🎤 ¿Qué cambiarías primero en un proyecto que no migró?** Con datos.
- Firma: un comentario que ordena por riesgo lo que encontraste en este track (avisos, `toString`, Gradle, JUnit)
- Casos: una prueba por cada riesgo que se pueda demostrar.

**21 🟡 El registro de A7 como tabla.** Generada.
- Firma: `fun toMarkdown(steps: List<Substep>): String` que produce la tabla de `k2-notes.md`
- Casos: con `A7`, la tabla tiene cuatro filas y las columnas de `k2-notes.md`.

**22 🟡 Una entrada nueva para `k2-notes.md`.** Medida.
- Firma: un aviso o cambio que encuentres compilando otro archivo del track con 2.4.21, con su tabla (código, aviso,
  por qué, arreglo)
- Casos: la entrada reproducible con el script; propón dónde iría en `k2-notes.md` (no lo edites sin preguntar).

**23 🟡 Lambdas serializables.** `@JvmSerializableLambda` como red.
- Firma: una lambda con y sin `@JvmSerializableLambda` en el track, y su `toString()`
- Casos: en K1 dan lo mismo; explica qué cambia en 2.x y cuándo usarías la anotación al migrar.

**24 🟡 `-Xlambdas=indy` en 1.9.** Probar el cambio antes de migrar.
- Firma: una copia del build del track con `-Xlambdas=indy` y la prueba de humo
- Casos: la prueba de la lambda falla (cópiala); explica cómo esto adelanta un cambio de K2 a un salto chico.

**25 🟡 K2 en 1.9 con `-language-version 2.0`.** El modo de prueba.
- Firma: compila `Warnings.kt` con `kotlinc` 1.9.22 y `-language-version 2.0`
- Casos: copia lo que pasa (avisos de "K2 beta"); explica para qué servía.

**26 🟡 Las librerías también migran.** Metadata.
- Firma: una dependencia compilada con 2.x en el track (por ejemplo, kotlinx-coroutines 1.11.0 en una copia)
- Casos: copia el error de metadata; explica la regla (lección `compat`).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Qué pasa con las herramientas que leen bytecode?** `invokedynamic`.
- Firma: compila una lambda con 1.9.22 y 2.4.21 y lista las clases y los `invokedynamic` con `javap -c` (desde la
  prueba, con `ToolProvider`)
- Casos: el `.class` extra en K1 y el `invokedynamic` en K2; responde en un comentario qué agentes, ofuscadores o
  reglas de ProGuard se rompen.

**28 🟠 Reproducir A7 sobre el track.** En pequeño.
- Firma: una copia del track que sigue los subpasos de A7 (Gradle, Kotlin, librerías) hasta 2.4.21
- Casos: las pruebas en verde en cada subpaso salvo las que fijan K1 a propósito; el registro con `Substep`.

**29 🟠 Un cambio de inferencia real.** Encontrarlo.
- Firma: uno de los cambios de la *K2 compiler migration guide* reproducido en el track (compila en 1.9.22) y con
  `kotlinc` 2.4.21 (cambia de tipo, de sobrecarga o de aviso)
- Casos: la diferencia observada; si no aparece, documenta qué probaste.

**30 🟠 `!!` innecesarios a escala.** Un script.
- Firma: un script que cuenta los avisos "unnecessary non-null assertion" de un directorio con 1.9.22 y con 2.4.21
- Casos: sobre el track; explica por qué el número sube con K2 (más smart casts).

**31 🟠 Un plan de *rollback*.** Si la migración sale mal.
- Firma: un comentario con cómo volver atrás en cada subpaso (tags, versiones fijadas) y una prueba que fija las
  versiones (como `Legacy19SmokeTest`)
- Casos: la prueba falla si alguien cambia la versión de Kotlin del build (compruébalo en una copia).

**32 🟠 Avisos por categoría.** Clasificación.
- Firma: `fun classify(warning: String): String` (redundancia, trampa, deprecación, plataforma) aplicada a la salida
  del script sobre el track con 2.4.21
- Casos: los tres avisos de `Warnings.kt` en categorías distintas; documenta los que no encajan.

**33 🟠 🎤 ¿Por qué migrar compilador y librerías por separado?** Medido.
- Firma: dos copias del track: una que sube Kotlin y kotlinx-coroutines a la vez, otra por separado
- Casos: los errores de cada estrategia; responde en un comentario con lo que viste.

**34 🟠 El `toString()` en producción.** Un log que cambia.
- Firma: un logger de juguete que escribe el `toString()` de un callback, y una prueba que lo compara con un texto fijo
- Casos: pasa en K1; con 2.4.21 (compilado aparte) falla. Propón el arreglo (no depender del `toString()`).

**35 🟠 La diferencia entre módulos, a fondo.** Por qué K1 no podía.
- Firma: un comentario que explica, con la fuente, por qué un `val` público de otro módulo no es estable para K1 (puede
  cambiar a `get()` en otra versión del módulo) y qué decidió K2
- Casos: una prueba que lo muestra con un `val` con `get()` personalizado en el mismo módulo (que tampoco permite smart
  cast).

**36 🟠 El track con K2 sin migrar.** `languageVersion` en Gradle.
- Firma: en una copia del build, `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_0) } }` con el
  plugin 1.9.22
- Casos: copia lo que pasa; explica la diferencia con migrar el plugin.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 Una herramienta que lee `k2-notes.md`.** Y verifica.
- Firma: un programa que lee las tablas de `k2-notes.md`, compila cada ejemplo con 1.9.22 y 2.4.21 y comprueba que el
  aviso aparece donde la tabla dice
- Casos: los tres avisos verificados; un informe de lo que no coincide.

**38 🔴 Migrar `20-legacy-kotlin14/migration14` hasta K2.** De punta a punta.
- Firma: la mini app de `language14` llevada a 2.4.21 en una copia, con un registro por salto que incluya el de K2
- Casos: el registro de 1.9 → 2.0 → 2.3 → 2.4 con lo que aparece en cada uno (usa el script).

**39 🔴 K2 y kapt.** Un procesador viejo.
- Firma: un proyecto de juguete con kapt (un procesador simple) compilado con 1.9.22 y con 2.4.21
- Casos: copia lo que pasa con kapt en K2 (modo de compatibilidad, avisos); explica por qué KSP es el camino.

**40 🔴 El tiempo de compilación de A7.** Antes y después.
- Firma: compila `01-language` en `monorepo-1.9.22` y en `main`, con caché fría, tres veces cada uno
- Casos: una tabla con medianas; explica qué cambió además del compilador (más código en `main`) y cómo aislarlo.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Bitácora de migración de otro proyecto.** Un proyecto chico de 1.9 migrado a 2.4 siguiendo los pasos de A7.
- Firma: un proyecto propio (o una copia del track) en una rama o repositorio aparte, con un commit por subpaso, y
  `k2migration/practice/Ex41Log.md` con su bitácora (como `k2-notes.md`)
- Reglas: subpasos como A7 (build, compilador y librerías, dependencias); todas las pruebas después de cada uno; cada
  aviso nuevo con su versión medida (`scripts/migration-hops.sh`), por qué aparece y su arreglo; la salida de los `Main`
  guardada antes y comparada después.
- **Se verifica con:** las pruebas en verde antes y después, cada aviso nuevo de K2 resuelto y anotado en una tabla como
  la de `k2-notes.md`, y la salida de los `Main` comparada antes y después.

[↑ Volver al índice](#índice)
