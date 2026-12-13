# Ejercicios: Fat jar, jlink, GraalVM native image (packaging)

<!-- toc -->
## Índice

- [Ejercicios: Fat jar, jlink, GraalVM native image (packaging)](#ejercicios-fat-jar-jlink-graalvm-native-image-packaging)
  - [🟢 Fáciles](#-fáciles)
  - [🟡 Medios](#-medios)
  - [🟠 Difíciles](#-difíciles)
  - [🔴 Muy difíciles](#-muy-difíciles)
  - [⚡ Saiyajin](#-saiyajin)
<!-- /toc -->

> **Lección:** `packaging` · **Dónde se resuelven:** `packaging/practice/ExNN<Nombre>.kt` (subproyecto
> `08-build/packaging`) y su prueba en `packaging/src/test/kotlin/.../packaging/practice/ExNN<Nombre>Test.kt`; las tareas
> nuevas van en `packaging/build.gradle.kts` o en `build-logic` (como `JlinkImage` y `VerifyCli`) · **Correr:**
> `./gradlew -p 08-build :packaging:test --tests '*.packaging.practice.*'` y, para lo nativo,
> `./gradlew -p 08-build :packaging:verifyNative`
>
> **Semáforo:** 🟢 fácil · 🟡 medio · 🟠 difícil · 🔴 muy difícil. **🎤** = pregunta típica de entrevista · **⚡** =
> miniproyecto que cierra la lección. Cada ejercicio trae firma sugerida y casos que la prueba debe cubrir como mínimo.
> Usa lo de la lección: `reconcile`, `parseStatement`, `parseLedger`, `splitCsv`, `Reconciliation`, `report`, `main`,
> las tareas `shadowJar`, `shadowJarWithoutMerge`, `installDist`, `jlinkImage` (`JlinkImage`), `nativeCompile` y
> `verifyNative` (`VerifyCli`). Lo nativo pide GraalVM 21 (`21.0.2-graalce` de SDKMAN); si no lo tienes, esos ejercicios
> se hacen con `verifyNative` a mano y se dejan fuera de `test`. Lo medido vale para macOS en arm64: anota tu plataforma.
> "Explica en un comentario" va en la prueba, junto al caso. El ⚡ es el 41.

**Prioritarios (🎯):** ninguno. **Entrevista (🎤):** 01, 06, 13, 19, 27, 33.

[↑ Volver al índice](#índice)

## 🟢 Fáciles

**01 🟢 🎤 Fat jar, jlink o native image: ¿cuándo cada uno?** Una tabla medida.
- Firma: una prueba que construye (o lee) los cuatro paquetes y anota tamaño y tiempo de arranque de cada uno
- Casos: la tabla queda en un comentario. Responde: fat jar si hay un Java en la máquina; distribución si quieres los
  scripts de arranque y los jars separados; jlink si no puedes contar con un Java instalado; nativo para arranque
  inmediato y poca memoria (CLI, *serverless*), pagando el tiempo de compilación y la falta de JIT.

**02 🟢 El manifiesto del fat jar.** `Main-Class`.
- Firma: una prueba que lee `META-INF/MANIFEST.MF` del jar de `shadowJar`
- Casos: `Main-Class: dev.raul.oskar.learning.kotlin.packaging.MainKt` (lo pone Shadow desde `application`); el jar
  normal (`jar`) no lo tiene: `java -jar` falla con él (copia el error).

**03 🟢 Lo que hay dentro.** La stdlib va adentro.
- Firma: `fun entriesByPrefix(jar: File): Map<String, Int>` (primer nivel de paquetes → cantidad de clases)
- Casos: `kotlin/`, `kotlinx/`, `org/h2/`, `org/postgresql/` y `dev/` aparecen; anota cuántas clases trae cada uno.

**04 🟢 La salida en JSON.** `--json`.
- Firma: una prueba que corre el fat jar con `--json` y decodifica la salida con `Reconciliation.serializer()`
- Casos: el objeto decodificado es igual a `reconcile` sobre los CSV de muestra.

**05 🟢 Los scripts de `application`.** Unix y Windows.
- Firma: una prueba sobre `installDist`: existen `bin/reconcile` y `bin/reconcile.bat`, y `lib/` tiene un jar por
  dependencia
- Casos: el script respeta `JAVA_OPTS` (córrelo con `JAVA_OPTS=-Dx=y` y una propiedad que imprimas, en una copia).

**06 🟢 🎤 ¿Por qué kotlinx-serialization es amigable con native image?** Mostrarlo.
- Firma: una prueba que lista con reflexión de Java los métodos de `Reconciliation.Companion` y encuentra `serializer()`
  generado
- Casos: el serializador existe sin reflexión en tiempo de ejecución. Responde en un comentario: el plugin del compilador
  genera el código al compilar; Jackson o Gson descubren campos con reflexión, que native-image no ve sin configuración.

**07 🟢 `distZip`.** El paquete para entregar.
- Firma: corre `distZip` y lista el zip
- Casos: el zip tiene `reconcile-1.0-SNAPSHOT/bin/` y `lib/`; su tamaño es parecido al del fat jar (compáralos).

**08 🟢 Argumentos de la CLI.** Archivos propios.
- Firma: una prueba que escribe dos CSV temporales y corre el fat jar con sus rutas
- Casos: con un extracto vacío (solo encabezado), todo el ledger queda en `onlyInLedger`.

**09 🟢 Un error útil.** Archivo que no existe.
- Firma: haz que `main` imprima "no existe: <ruta>" y termine con código 2 si falta un archivo
- Casos: el fat jar termina con 2 y ese mensaje; sin el cambio, una traza larga (anótala).

**10 🟢 El tamaño del runtime de jlink.** Módulo por módulo.
- Firma: una prueba que corre `runtime/bin/java --list-modules` y mide `runtime/lib/modules`
- Casos: solo `java.base` (prueba de la lección); anota el tamaño de `lib/modules` y compáralo con el del JDK entero.

**11 🟢 `jdeps`.** Qué módulos necesita la app.
- Firma: una prueba que corre `jdeps --print-module-deps --ignore-missing-deps` (por `ToolProvider`) sobre el jar de la
  app y la stdlib
- Casos: devuelve `java.base`; sobre el jar de H2, otros módulos (anótalos). Explica por qué no los agregamos.

**12 🟢 Un binario por plataforma.** Lo que produce `nativeCompile`.
- Firma: una prueba (fuera de `test`, o que se salte si no existe el binario) que corre `file` sobre el binario
- Casos: anota la arquitectura (`Mach-O 64-bit executable arm64` en un Mac M); explica por qué hay que compilarlo en cada
  sistema y arquitectura.

[↑ Volver al índice](#índice)

## 🟡 Medios

**13 🟡 🎤 ¿Qué complica GraalVM en una app Kotlin?** Tres problemas medidos.
- Firma: tres ramas del conciliador que fallan en nativo: una que usa `kotlin-reflect` (`::class.memberProperties`),
  una que carga un recurso no incluido y una que usa `Class.forName` con un nombre armado en tiempo de ejecución
- Casos: cada una funciona en la JVM y falla en el binario (copia los errores); arréglalas con configuración
  (`reflect-config.json`, `resource-config.json`) o cambiando el código. Responde en un comentario por qué el mundo
  cerrado de native-image choca con la reflexión y qué hace el agente de trazado.

**14 🟡 El agente de trazado.** Generar la configuración.
- Firma: corre la app en la JVM con `-agentlib:native-image-agent=config-output-dir=…` (o la opción `-Pagent` del plugin)
- Casos: el directorio tiene `reflect-config.json` y `resource-config.json` con los CSV de muestra; úsalos en vez de
  `-H:IncludeResources`.

**15 🟡 `kotlin.DeprecationLevel`.** La trampa de la lección.
- Firma: quita `--initialize-at-build-time=kotlin.DeprecationLevel` (en una copia) y corre `nativeCompile` con
  `--trace-class-initialization=kotlin.DeprecationLevel`
- Casos: copia la traza (`AnnotationParser` leyendo el valor por defecto de `@Deprecated`); explica por qué la
  inicialización en tiempo de construcción es segura para ese enum.

**16 🟡 Memoria en tiempo de ejecución.** JVM frente a nativo.
- Firma: mide con `/usr/bin/time -l` (macOS) o `-v` (Linux) el pico de memoria del fat jar y del binario
- Casos: tabla en un comentario; el nativo usa una fracción de la memoria de la JVM.

**17 🟡 Muchos datos.** Cuándo gana el JIT.
- Firma: un extracto y un ledger de 200 000 líneas generados con semilla fija, y el tiempo de conciliación en la JVM y en
  nativo
- Casos: con pocos datos gana el nativo; anota desde qué tamaño la JVM lo alcanza o lo pasa (si pasa). Explica: sin JIT,
  el nativo no optimiza con lo que ve al correr (salvo PGO de Oracle GraalVM).

**18 🟡 Reubicar paquetes.** `relocate` en Shadow.
- Firma: un fat jar que reubica `kotlinx.serialization` en `dev.raul.oskar.shaded.serialization`
- Casos: la app sigue funcionando; las clases están en el paquete nuevo. Explica cuándo hace falta (una librería que se
  publica como fat jar y choca con otra versión en el classpath del usuario).

**19 🟡 🎤 El ServiceLoader en el fat jar.** La trampa.
- Firma: una prueba que carga `java.sql.Driver` con `ServiceLoader` desde cada fat jar (en un classloader propio)
- Casos: con el fusionado, dos drivers; con `shadowJarWithoutMerge`, uno. Responde en un comentario por qué Shadow 9.6.1
  necesita además `duplicatesStrategy = INCLUDE` en `META-INF/services` (medido en la lección) y qué otros archivos se
  pisan igual (`META-INF/spring.factories`, `reference.conf`).

**20 🟡 `minimize()`.** Un fat jar más chico.
- Firma: un `shadowJar` con `minimize()` (exceptuando lo que se carga por reflexión o servicios)
- Casos: el jar baja de tamaño (anota cuánto); sin las excepciones, el `ServiceLoader` deja de encontrar los drivers.

**21 🟡 Un instalador.** `jpackage`.
- Firma: una tarea que corre `jpackage --type app-image` con el runtime de `jlinkImage`
- Casos: el `.app` (o la carpeta en Linux) arranca la CLI; anota el tamaño.

**22 🟡 CDS en la imagen de jlink.** Arranque más rápido.
- Firma: agrega `--generate-cds-archive` a `JlinkImage` (o genera el archivo con `-XX:ArchiveClassesAtExit`)
- Casos: mide el arranque antes y después (medido en la lección: la imagen de jlink arranca más lento que el JDK
  instalado, ~0,14 s frente a ~0,09 s; comprueba si CDS explica la diferencia).

**23 🟡 jlink con un módulo propio.** `module-info.java`.
- Firma: un `module-info.java` para la app (`requires kotlin.stdlib`; ¿qué pasa con kotlinx-serialization?)
- Casos: anota hasta dónde llegas con `--module-path` y qué dependencia te obliga a volver al classpath (los módulos
  automáticos que jlink rechaza).

**24 🟡 Un código de salida que cuenta.** Para scripts.
- Firma: `main` termina con 0 si todo emparejó, 1 si hay diferencias, 2 si hay error de entrada
- Casos: la prueba corre los cuatro paquetes y comprueba los códigos (los cuatro iguales).

**25 🟡 Variables de entorno y propiedades.** Configuración de la CLI.
- Firma: la tolerancia de días desde `RECONCILE_TOLERANCE_DAYS` o `-Dreconcile.tolerance`
- Casos: con 0 días empareja menos que con 2; funciona igual en el binario nativo (las propiedades del sistema se leen
  al correr).

**26 🟡 Imprimir con acentos.** La codificación.
- Firma: una prueba que corre el fat jar con `-Dfile.encoding=US-ASCII` y `-Dstdout.encoding=UTF-8`
- Casos: anota qué pasa con "DEPÓSITO" en cada caso y en el binario nativo; explica `stdout.encoding` (JDK 19+).

[↑ Volver al índice](#índice)

## 🟠 Difíciles

**27 🟠 🎤 La misma CLI, cuatro paquetes, una prueba.** Parametrizada.
- Firma: una prueba parametrizada (`@ParameterizedTest` con `@MethodSource`) que recibe el comando de cada paquete y
  compara su salida con un archivo dorado
- Casos: los cuatro dan exactamente la misma salida (el nativo solo si existe). Responde en un comentario qué diferencias
  esperarías entre paquetes (codificación, zona horaria, recursos) y cómo las detecta esta prueba.

**28 🟠 Un contenedor por paquete.** Imágenes de Docker.
- Firma: tres `Dockerfile` (en `src/test/resources`): JRE + fat jar, la imagen de jlink sobre `debian-slim` y el binario
  nativo sobre `distroless` (el nativo, compilado para Linux en un contenedor de GraalVM)
- Casos: construye las tres con Testcontainers o `docker build` y compara tamaños; las tres corren la CLI.

**29 🟠 Compilar el nativo para Linux.** Desde macOS.
- Firma: una tarea que corre `native-image` dentro de un contenedor de GraalVM 21 con el proyecto montado
- Casos: el binario resultante es ELF (`file`); no corre en macOS (explica por qué no hay compilación cruzada).

**30 🟠 Pruebas en nativo.** `nativeTest`.
- Firma: corre las pruebas de `PackagingTest` que no dependen de artefactos con `./gradlew :packaging:nativeTest`
- Casos: anota cuáles pasan, cuáles fallan y por qué (las que lanzan procesos o leen propiedades del sistema de Gradle).

**31 🟠 Un plugin de empaquetado.** `learning.cli`.
- Firma: un plugin de convención que agrega `application`, Shadow, `jlinkImage`, GraalVM y `verifyNative` a cualquier
  módulo que declare `cli { mainClass.set(…) }`
- Casos: TestKit: un módulo nuevo con solo eso produce los cuatro paquetes.

**32 🟠 Una CLI con subcomandos.** Sin librería.
- Firma: `reconcile match <a> <b>`, `reconcile summary <a> <b>` y `reconcile --help` con un *parser* propio
- Casos: cada subcomando en los cuatro paquetes; un subcomando desconocido muestra la ayuda y termina con 2.

**33 🟠 🎤 Arranque en la nube.** *Serverless* y contenedores.
- Firma: un comentario con la medición de arranque de los cuatro paquetes en frío (proceso nuevo, 10 repeticiones) y la
  memoria residente
- Casos: la tabla con mediana y percentil 90. Responde en un comentario por qué el nativo importa en *serverless* (cada
  arranque en frío cuesta) y menos en un servicio que corre semanas.

**34 🟠 La firma del jar.** Integridad.
- Firma: firma el fat jar con `jarsigner` (un *keystore* de prueba generado con `keytool` en la prueba)
- Casos: `jarsigner -verify` pasa; cambiar una clase dentro del jar lo hace fallar. Explica por qué los jars firmados de
  dependencias rompen al juntarlos en un fat jar (archivos `.SF` duplicados).

**35 🟠 Recursos en el binario nativo.** Sin `-H:IncludeResources`.
- Firma: reemplaza la opción por `META-INF/native-image/…/resource-config.json` dentro de `src/main/resources`
- Casos: `verifyNative` sigue en verde; explica por qué viajar la configuración con la librería es mejor que en el build.

**36 🟠 El repositorio de metadatos.** Y por qué la lección lo apaga.
- Firma: enciende `metadataRepository` (en una copia) y copia el error con GraalVM CE 21.0.2; prueba con GraalVM 25 (si
  lo instalas: pide la versión) y anota el resultado
- Casos: explica qué trae ese repositorio (configuración de reflexión de librerías populares) y cuándo lo necesitarías
  (por ejemplo, si la app usara el driver de PostgreSQL de verdad).

[↑ Volver al índice](#índice)

## 🔴 Muy difíciles

**37 🔴 El nativo con base de datos.** H2 en el binario.
- Firma: un subcomando que guarda la conciliación en una base H2 en archivo usando JDBC (el driver ya está en el classpath)
- Casos: funciona en la JVM; en nativo, consigue que funcione (metadatos de H2 que trae su jar, configuración propia o el
  repositorio de metadatos) y anota el tamaño nuevo del binario.

**38 🔴 Un fat jar reproducible.** Mismos bytes en cada build.
- Firma: configura las tareas de archivo para que sean reproducibles (`isPreserveFileTimestamps = false`,
  `isReproducibleFileOrder = true`) y compara el SHA-256 de dos builds limpios
- Casos: el mismo hash en dos corridas; sin la configuración, distinto. Explica qué más rompe la reproducibilidad.

**39 🔴 Optimización guiada (PGO).** Si tienes Oracle GraalVM.
- Firma: un binario instrumentado, una corrida con los datos del 17 y uno optimizado con el perfil (pide antes instalar
  Oracle GraalVM; con la CE no está)
- Casos: tabla con el tiempo de los tres; si no lo instalas, documenta qué esperarías y por qué la CE no lo tiene.

**40 🔴 Distribución multiplataforma.** Un *release* con todo.
- Firma: un workflow de GitHub Actions con una matriz (Linux x64, macOS arm64, Windows x64) que construye el binario
  nativo en cada uno y adjunta los cuatro paquetes a un *release*
- Casos: la prueba valida la estructura del YAML; anota qué cambia en Windows (`.exe`, el script `.bat`).

[↑ Volver al índice](#índice)

## ⚡ Saiyajin

**41 ⚡ La misma CLI en cuatro paquetes.** El conciliador como fat jar, distribución de `application`, imagen de jlink
y binario nativo.
- Firma: la CLI conciliando el `bank-statement.csv` y el `ledger-movements.csv` de `01-language` (cópialos a los recursos
  de prueba de `08-build/packaging`: las secciones no dependen entre sí) con el reporte del ⚡ de `io`, empaquetada de
  las cuatro formas
- **Se verifica con:** una prueba de humo que corre cada artefacto sobre `bank-statement.csv` y compara la salida con el
  archivo dorado, y una tabla de tamaño y tiempo de arranque de cada uno.

[↑ Volver al índice](#índice)
