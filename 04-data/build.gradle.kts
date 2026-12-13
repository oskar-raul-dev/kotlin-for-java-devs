// 04-data: persistencia (jdbc con SQLite, PostgreSQL y MySQL; jpa con Hibernate 7; r2dbc con H2, PostgreSQL y MySQL;
// exposed y jooq con H2, PostgreSQL y MySQL; sqldelight con SQLite). Proyecto autocontenido
// (sin parent común); se construye solo (./gradlew -p 04-data test) o desde el agregador de la raíz.
// Versiones fijadas a propósito: Kotlin 2.4.21, Hibernate 7.4, R2DBC 1.0 (SPI), Exposed 1.6.1, jOOQ 3.21.10,
// SQLDelight 2.4.1, JDK 21. Se repiten en cada sección (sin parent
// común): mantenerlas en sincronía con docs/Versions.md.
plugins {
    kotlin("jvm") version "2.4.21"
    // plugin.jpa = no-arg para @Entity/@Embeddable/@MappedSuperclass (JPA exige constructor vacío)
    kotlin("plugin.jpa") version "2.4.21"
    // all-open: Hibernate necesita clases y propiedades no final para los proxies lazy
    kotlin("plugin.allopen") version "2.4.21"
    application
    // jooq: genera las clases Kotlin de tablas y registros desde los DDL de src/main/resources/jooq (sin base en el build)
    id("org.jooq.jooq-codegen-gradle") version "3.21.10"
    // sqldelight: genera la API Kotlin desde los .sq (y verifica los .sqm) de src/main/sqldelight
    id("app.cash.sqldelight") version "2.4.1"
}

group = "dev.raul.oskar.learning.kotlin"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // JDBC
    implementation("org.xerial:sqlite-jdbc:3.54.1.0")
    implementation("org.postgresql:postgresql:42.7.14")
    implementation("com.mysql:mysql-connector-j:26.10.0")

    // JPA con Hibernate 7 (jakarta.persistence 3.2) + H2 en memoria para las pruebas
    implementation("org.hibernate.orm:hibernate-core:7.4.15.Final")
    implementation("com.h2database:h2:2.5.252")
    // R2DBC (lección r2dbc): SPI, pool y tres drivers reactivos, usados desde corrutinas con kotlinx-coroutines-reactive.
    // r2dbc-mysql no lo publica el proyecto r2dbc sino io.asyncer (el driver mantenido de MySQL).
    implementation("io.r2dbc:r2dbc-spi:1.0.0.RELEASE")
    implementation("io.r2dbc:r2dbc-pool:1.0.2.RELEASE")
    implementation("io.r2dbc:r2dbc-h2:1.1.0.RELEASE")
    implementation("org.postgresql:r2dbc-postgresql:1.1.3.RELEASE")
    implementation("io.asyncer:r2dbc-mysql:1.4.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.11.0")
    // Exposed (lección exposed): API v1 (paquetes org.jetbrains.exposed.v1.*), DSL y DAO sobre JDBC, fechas de java.time
    implementation("org.jetbrains.exposed:exposed-core:1.6.1")
    implementation("org.jetbrains.exposed:exposed-jdbc:1.6.1")
    implementation("org.jetbrains.exposed:exposed-dao:1.6.1")
    implementation("org.jetbrains.exposed:exposed-java-time:1.6.1")
    // jOOQ (lección jooq): el runtime, y en la generación el parser de DDL (DDLDatabase), con su Kotlin
    implementation("org.jooq:jooq:3.21.10")
    implementation("org.jooq:jooq-kotlin:3.21.10")
    jooqCodegen("org.jooq:jooq-meta-extensions:3.21.10")
    // SQLDelight (lección sqldelight): driver JDBC de SQLite y Flow sobre las consultas
    implementation("app.cash.sqldelight:sqlite-driver:2.4.1")
    implementation("app.cash.sqldelight:coroutines-extensions:2.4.1")

    // Hibernate y sqlite-jdbc registran por SLF4J; sin binding imprimen un aviso
    runtimeOnly("org.slf4j:slf4j-simple:2.0.20")

    testImplementation(kotlin("test"))
    // El BOM alinea JUnit (kotlin-test-junit5 2.4.21 trae 5.10.1) y el launcher se declara explícito, como pide
    // Gradle 9. Con Kotlin 1.9.22 (que traía JUnit 5.6.3) faltar cualquiera de las dos daba "Failed to load JUnit Platform".
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

// jOOQ: el esquema sale de los DDL del repo (DDLDatabase los interpreta en un H2 interno): el build no necesita una base
// arriba ni Docker. Genera Kotlin (KotlinGenerator) con atributos no nulos donde la columna es NOT NULL.
jooq {
    configuration {
        generator {
            name = "org.jooq.codegen.KotlinGenerator"
            database {
                name = "org.jooq.meta.extensions.ddl.DDLDatabase"
                properties {
                    property {
                        key = "scripts"
                        value = "src/main/resources/jooq/schema.sql"
                    }
                    property {
                        key = "sort"
                        value = "semantic"
                    }
                    // Sin esto, los nombres sin comillas quedan en MAYÚSCULAS (como los guarda H2)
                    property {
                        key = "defaultNameCase"
                        value = "lower"
                    }
                }
            }
            generate {
                isKotlinNotNullRecordAttributes = true
                isKotlinNotNullPojoAttributes = true
                isKotlinNotNullInterfaceAttributes = true
                isPojosAsKotlinDataClasses = true
                isPojos = true
            }
            target {
                packageName = "dev.raul.oskar.learning.kotlin.jooq.generated"
                directory = "build/generated-sources/jooq"
            }
        }
    }
}

kotlin.sourceSets.main {
    kotlin.srcDir(tasks.named("jooqCodegen"))
}

// SQLDelight: los .sq son el esquema actual (versión 2) y las consultas; 1.sqm migra de la 1 a la 2. La versión 1 está
// guardada en src/main/sqldelight/databases/1.db, y verifyMigrations comprueba al compilar que 1.db + 1.sqm == los .sq.
sqldelight {
    databases {
        create("LocalDb") {
            packageName.set("dev.raul.oskar.learning.kotlin.sqldelight.db")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.4.1")
            schemaOutputDirectory.set(file("src/main/sqldelight/databases"))
            verifyMigrations.set(true)
        }
    }
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

// Cada lección tiene su propio Main.kt; se elige con -Plesson=<subpaquete> (por defecto: jdbc.sqlite):
//   ./gradlew -p 04-data run -Plesson=jdbc.postgres
//   ./gradlew -p 04-data run -Plesson=jpa --args=postgres
//   ./gradlew -p 04-data run -Plesson=r2dbc --args=mysql      (h2 por defecto)
val lesson: String = (findProperty("lesson") as String?) ?: "jdbc.sqlite"

application {
    mainClass.set("dev.raul.oskar.learning.kotlin.$lesson.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = projectDir
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
