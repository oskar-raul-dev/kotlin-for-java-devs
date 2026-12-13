# Ejercicios: migrar de Boot 2.7 a Boot 3 (`javax` → `jakarta`)

<!-- toc -->
## Índice

- [Ejercicios: migrar de Boot 2.7 a Boot 3 (`javax` → `jakarta`)](#ejercicios-migrar-de-boot-27-a-boot-3-javax--jakarta)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `migration16` (track `21-legacy-kotlin16`, Kotlin 1.6.21) · **Dónde se resuelven:**
> `migration16/practice/ExNN<Nombre>.kt` y su prueba en `src/test/kotlin/.../migration16/practice/ExNN<Nombre>Test.kt`,
> dentro del track · **Correr:** `./scripts/legacy.sh 16 test --tests '*.migration16.practice.*'` o
> `cd 21-legacy-kotlin16 && sdk env && ./gradlew test --tests '*.migration16.practice.*'`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección.
> Usa la lección (`decide`, `migrateImports`, `inventory`, `JAKARTA_EE_PACKAGES`, `JDK_PACKAGES`, `PLAN`,
> `stepsTouching`) y las fuentes de `boot27` como material. Las migraciones de verdad (Boot 3, Kotlin 1.7+) van en
> **copias** fuera del track (otra carpeta, otra rama u otro repositorio): las versiones del track no se tocan. Las
> versiones que fija cada Boot se miden en su BOM de Maven Central (`spring-boot-dependencies-<versión>.pom`). El ⚡ es
> el 41.

**Prioritarios (🎯):** ninguno (track legacy). **Entrevista (🎤):** 01, 07, 13, 20, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 ¿Cómo planificarías una migración a Boot 3?** Con `PLAN`.
- Firma: una prueba que recorre `PLAN` e imprime cada paso con su verificación
- Casos: seis pasos. Responde en un comentario: JDK primero, deprecaciones de 2.7 limpias, inventario, Boot 3 con
  `jakarta`, Hibernate 6 aparte, y el contrato en verde en cada paso.

**02 🟢 `decide` con bordes.** Paquetes parecidos.
- Firma: pruebas de `decide` para `javax.xml.bind.JAXBContext`, `javax.xml.parsers.DocumentBuilder`,
  `javax.annotation.Nullable`, `javax.annotation.Generated`
- Casos: los cuatro resultados; explica el de `javax.annotation.Generated` (¿es de Jakarta EE o del JDK? búscalo).

**03 🟢 El reemplazo ciego.** Lo que rompe.
- Firma: aplica `replace("javax.", "jakarta.")` a todas las fuentes de `boot27` y a un archivo con `javax.crypto`
- Casos: en `boot27` funcionaría; en el otro, no. Explica por qué una prueba con un solo proyecto no basta para validar
  una herramienta de migración.

**04 🟢 El inventario.** Leerlo.
- Firma: `inventory` sobre `boot27/src/main/kotlin` impreso como tabla
- Casos: cuántos `javax.persistence` y cuántos `javax.validation`; ningún `UNKNOWN`.

**05 🟢 Las versiones de cada Boot.** Medidas.
- Firma: una tabla en un comentario con Kotlin, Hibernate y Spring de Boot 2.7.18, 3.0.0, 3.5.0 y 4.2.0 (de sus BOM)
- Casos: coincide con el KDoc de `Plan.kt`; agrega la de Jackson y JUnit.

**06 🟢 `@ConstructorBinding` en Boot 3.** Dónde quedó.
- Firma: un comentario con el paquete de `@ConstructorBinding` en Boot 2.7 y en Boot 3, y cuándo sigue haciendo falta en
  3 (varios constructores)
- Casos: una prueba con `migrateImports` sobre una clase con la anotación produce la nota.

**07 🟢 🎤 ¿Qué no debe cambiar en `javax` → `jakarta`?** Una lista.
- Firma: una prueba por cada paquete de `JDK_PACKAGES` que `decide` devuelve `KEEP`
- Casos: todos. Responde en un comentario por qué cambia `javax.persistence` y no `javax.sql` (Jakarta EE frente al
  JDK).

**08 🟢 `UNPROCESSABLE_ENTITY`.** Una nota.
- Firma: `migrateImports` sobre `BankException.kt` de `boot27`
- Casos: la nota de `UNPROCESSABLE_ENTITY` aparece; comenta en qué versión de Spring cambió el nombre.

**09 🟢 Kotlin que pide Boot 3.** Medido.
- Firma: lee el `kotlin.version` del BOM de Boot 3.0.0 y compáralo con el del track
- Casos: 1.7.21 frente a 1.6.21; explica qué rompe en ese salto (lección `language16`, el `when` sin rama).

**10 🟢 `ProblemDetail` en Boot 3.** El reemplazo del `Problem` a mano.
- Firma: un comentario con el `ProblemHandler` de `boot27` reescrito con `ProblemDetail` (como el de `09-spring/boot`)
- Casos: cuántas líneas sobran; una prueba que compara los dos JSON de `09-spring` y `boot27` para el mismo error
  (copiando las salidas de sus pruebas).

**11 🟢 Imports con comodín.** `import javax.persistence.*`.
- Firma: `migrateImports` sobre un archivo con `import javax.persistence.*`
- Casos: pasa a `jakarta.persistence.*`; agrega una prueba.

**12 🟢 Nombres calificados en el código.** Sin `import`.
- Firma: un archivo que usa `javax.persistence.Entity` calificado dentro del código (sin `import`)
- Casos: `migrateImports` no lo cambia (solo mira `import`); extiéndela en `practice/` para que lo detecte.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Por qué no migrar todo en un paso?** Con datos.
- Firma: un comentario con lo que cambia de golpe al pasar de 2.7 a 4.2 directo (JDK, Spring 5 → 7, Kotlin 1.6 → 2.4,
  Hibernate 5 → 7, Jackson 2 → 3, JUnit 5 → 6, `javax` → `jakarta`)
- Casos: una prueba que cuenta cuántas versiones mayores cambian entre los BOM de 2.7.18 y 4.2.0 (de los `pom`). Responde
  en un comentario por qué los pasos de `PLAN`.

**14 🟡 Reescritura de archivos de configuración.** No solo código.
- Firma: `migrateText` para `META-INF/persistence.xml` o `application.yml` (`javax.persistence.` en propiedades)
- Casos: una propiedad `javax.persistence.schema-generation…` pasa a `jakarta.persistence…`; explica por qué también
  importa.

**15 🟡 Un inventario de dependencias.** Las librerías.
- Firma: la salida de `./gradlew :boot27:dependencies` analizada para encontrar artefactos con `javax` en sus clases
  (abre los jars del classpath de pruebas)
- Casos: la lista; marca cuáles tienen versión `jakarta` conocida.

**16 🟡 El Eclipse Transformer.** Bytecode.
- Firma: un comentario sobre la herramienta (qué hace con un jar `javax`) y una prueba de juguete que reescribe un
  `.class` (con ASM si quieres agregarlo) cambiando un descriptor `Ljavax/persistence/Entity;`
- Casos: el `.class` reescrito tiene `jakarta`; explica cuándo usarías algo así.

**17 🟡 OpenRewrite.** Las recetas.
- Firma: un comentario con la receta de OpenRewrite para Boot 3 (`UpgradeSpringBoot_3_0`) y lo que cambia, y una
  comparación con `migrateImports`
- Casos: qué cubre OpenRewrite que la lección no (dependencias, propiedades, código Java) y qué no cubre (Kotlin: anota
  el estado del soporte de Kotlin con la fuente).

**18 🟡 `stepsTouching`.** Consultas al plan.
- Firma: pruebas para `stepsTouching("Kotlin")`, `("ProblemDetail")`, `("contrato")`
- Casos: los pasos exactos; explica por qué "Kotlin" aparece en dos.

**19 🟡 Un paso nuevo.** Seguridad.
- Firma: agrega a una copia de `PLAN` el paso de Spring Security 5.7 → 6 (`SecurityFilterChain`, `authorizeHttpRequests`)
- Casos: queda entre los pasos 2 y 4; explica por qué se limpia en 2.7.

**20 🟡 🎤 ¿Qué librerías bloquean una migración a Boot 3?** Un análisis.
- Firma: tres ejemplos reales de librerías que tardaron en publicar versión `jakarta` (con la fuente) y qué hicieron los
  proyectos mientras tanto
- Casos: responde en un comentario con los tres.

**21 🟡 Pruebas de contrato antes de empezar.** Cobertura.
- Firma: una lista de endpoints de `boot27` y cuáles cubre `TransferApiContractTest`
- Casos: los que faltan; agrégalos en `boot27/practice/`.

**22 🟡 Hibernate 6 y las consultas.** Inventario.
- Firma: `fun hqlQueries(root: File): List<String>` que busca `@Query("…")` en las fuentes
- Casos: sobre `boot27` (ninguna, porque usa consultas derivadas); agrega una y compruébalo.

**23 🟡 Propiedades renombradas.** Boot 2.7 → 3.
- Firma: tres propiedades que cambiaron de nombre en Boot 3 (búscalas en las notas de migración) y una función que las
  reescribe en un `application.yml`
- Casos: las tres reescritas; las demás intactas.

**24 🟡 JUnit 4 en un servicio viejo.** El *vintage engine*.
- Firma: un comentario sobre lo que pasa con pruebas JUnit 4 en Boot 3 (sin `junit-vintage-engine` por defecto) y una
  prueba de `decide` sobre `org.junit.Test`
- Casos: `KEEP` (no es `javax`); explica por qué igual es parte del inventario.

**25 🟡 El contrato en tres versiones.** Comparar salidas.
- Firma: las respuestas JSON del contrato en `09-spring/boot` y en `boot27` para los mismos casos (copiadas de las
  pruebas a archivos de texto)
- Casos: iguales campo por campo; anota cualquier diferencia (orden de campos, escala de los números).

**26 🟡 `migrateImports` idempotente.** Correrla dos veces.
- Firma: una prueba que aplica `migrateImports` dos veces sobre las fuentes de `boot27`
- Casos: la segunda no cambia nada; explica por qué importa en una herramienta de migración.

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 ¿Cómo sabes que la migración no cambió el comportamiento?** Con pruebas.
- Firma: un plan de verificación (contrato HTTP, SQL generado, logs, métricas) con una prueba por punto que se pueda
  correr en 2.7
- Casos: responde en un comentario qué cubre cada uno y qué queda sin cubrir.

**28 🟠 Migrar `boot27` a Boot 3.0.** Paso 4 de `PLAN`.
- Firma: una copia de `boot27` en Boot 3.0.x, Kotlin 1.7.21, `jakarta`, `ProblemDetail`, en otra carpeta o rama
- Casos: el contrato en verde; la lista de cambios hechos con `migrateImports` y los manuales.

**29 🟠 El SQL de Hibernate 5.6 frente a 6.** Medido.
- Firma: el SQL de una transferencia en `boot27` y en la copia del 28 (`show-sql` o un `StatementInspector`)
- Casos: las diferencias anotadas; explica por qué se prueba contra PostgreSQL real.

**30 🟠 Una herramienta de migración completa.** Para Kotlin.
- Firma: `fun migrateTree(root: File, dryRun: Boolean): Report` que aplica `migrateImports` a cada archivo, junta notas
  y escribe (o no) los cambios
- Casos: en modo *dry run* no toca nada; el informe lista archivos, cambios y notas.

**31 🟠 Detectar `javax` en dependencias transitivas.** Antes de que falle.
- Firma: una prueba que abre cada jar del classpath de ejecución de la copia en Boot 3 y busca clases que referencien
  `javax/persistence` o `javax/servlet` (descriptores en el *constant pool*)
- Casos: ninguna en la copia migrada; alguna en `boot27` (lo esperado).

**32 🟠 Kotlin 1.7 en el salto.** Lo que rompe.
- Firma: `scripts/migration-hops.sh` sobre los archivos de `boot27` que solo usan la stdlib (o la lección `language16`)
  con 1.6.21 y 1.7.21
- Casos: el `when` sin rama de `language16/auditLine` como error en 1.7; ninguna sorpresa más (o anótala).

**33 🟠 🎤 ¿Spring primero o Kotlin primero?** Con datos.
- Firma: dos copias: una sube Kotlin a 1.9 dentro de Boot 2.7 (forzando `kotlin.version`), otra sube Boot a 3.0
- Casos: qué rompe cada una; responde en un comentario con lo medido.

**34 🟠 Arranque y memoria en tres versiones.** Medido.
- Firma: arranque del contexto y memoria de `boot27`, la copia en Boot 3 y `09-spring/boot`
- Casos: una tabla; comenta qué parte de la diferencia es de Spring y cuál de la app.

**35 🟠 Un `HandlerExceptionResolver` común.** Para las dos versiones.
- Firma: un manejador de errores escrito para que compile en Boot 2.7 y en Boot 3 (sin `ProblemDetail`, con el
  `Problem` a mano y paquetes `org.springframework` que no cambiaron)
- Casos: el mismo código en las dos copias; explica qué se gana y qué se pierde.

**36 🟠 Migrar las pruebas.** También son código.
- Firma: el contrato de `boot27` pasado a la copia de Boot 3 con los cambios mínimos (`@AutoConfigureMockMvc` igual,
  `isUnprocessableEntity` deprecado)
- Casos: corre; lista los cambios de API de pruebas.

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 La migración completa en commits.** De 2.7 a 4.2.
- Firma: una rama con un commit por paso de `PLAN`, desde `boot27` hasta la versión de `09-spring` (Boot 4.2, Kotlin 2.4)
- Casos: el contrato en verde en cada commit; un registro por paso. Es el ⚡ completo.

**38 🔴 Un convertidor de `Problem` a `ProblemDetail`.** Automático.
- Firma: una función que reescribe el `ProblemHandler` de `boot27` al estilo de Spring 6 (con regex o con el AST de Kotlin
  si te animas con el compilador como librería)
- Casos: el resultado compila en la copia de Boot 3; las pruebas de error pasan.

**39 🔴 Migración sin parar el servicio.** Dos versiones a la vez.
- Firma: `boot27` y la copia en Boot 3 corriendo contra la misma base, con un enrutador de juguete que manda una parte del
  tráfico a cada una
- Casos: el ledger queda consistente con tráfico mezclado (la suma se conserva); explica qué cuidar en el esquema.

**40 🔴 Inventario de un servicio real (inventado).** Grande.
- Firma: un árbol de fuentes de 30 archivos generado en la prueba (con `javax` mezclado, JDK y desconocidos)
- Casos: `inventory` y `migrateImports` producen el informe correcto; mide el tiempo.

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ Ida y vuelta de la API.** La API de `09-spring` portada a Boot 2.7 (`boot27`) y migrada de nuevo a Boot 3 por
pasos.
- Firma: una rama o repositorio aparte con un commit por paso (Boot 2.7 → limpieza → Boot 3.0 con `jakarta` → Hibernate
  6 → Boot 3.x → Boot 4.2 con Kotlin 2.4), y `migration16/practice/Ex41Log.md` con lo que cambió en cada paso
- Reglas: el contrato de `TransferApiContractTest` (el mismo de `09-spring/boot`) sin cambios de fondo en cada paso;
  `migrateImports` para lo mecánico y nota de lo manual.
- **Se verifica con:** las mismas pruebas de contrato en verde en Boot 2.7, en cada paso intermedio y en Boot 3 (y 4),
  con un commit por paso.

[↑ Volver al índice](#índice)
