package dev.raul.oskar.learning.kotlin.r2dbc

/**
 * Lo que cambia entre motores en R2DBC: el DDL (como en `jdbc`) y, a diferencia de JDBC, **el marcador de los
 * parámetros**. JDBC usa siempre `?`; R2DBC deja que cada driver use el suyo: `$1, $2…` en PostgreSQL y H2, `?` en
 * MySQL. La ligadura por posición (`bind(0, …)`) es igual en los tres.
 */
interface R2dbcDialect {
    val name: String
    val createTables: List<String>

    /** El marcador del parámetro número [index] (desde 1). */
    fun p(index: Int): String

    val dropTables: List<String>
        get() = listOf("posting", "journal_entry", "account").map { "DROP TABLE IF EXISTS $it" }
}

private val standardTables = listOf(
    """
    CREATE TABLE account (
        id       VARCHAR(20)   PRIMARY KEY,
        currency CHAR(3)       NOT NULL,
        balance  NUMERIC(14,2) NOT NULL CHECK (balance >= 0),
        status   VARCHAR(10)   NOT NULL DEFAULT 'OPEN'
    )
    """,
    """
    CREATE TABLE journal_entry (
        id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
        idempotency_key VARCHAR(64)  NOT NULL UNIQUE,
        description     VARCHAR(200) NOT NULL,
        booked_on       DATE         NOT NULL
    )
    """,
    """
    CREATE TABLE posting (
        id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
        entry_id   BIGINT        NOT NULL REFERENCES journal_entry (id),
        account_id VARCHAR(20)   NOT NULL REFERENCES account (id),
        direction  CHAR(1)       NOT NULL CHECK (direction IN ('D', 'C')),
        amount     NUMERIC(14,2) NOT NULL CHECK (amount > 0)
    )
    """,
).map { it.trimIndent() }

/** H2 en memoria (r2dbc-h2): sin Docker, para que las pruebas corran siempre. */
object H2R2dbc : R2dbcDialect {
    override val name = "H2"
    override val createTables = standardTables
    override fun p(index: Int) = "\$$index"
}

/** PostgreSQL (r2dbc-postgresql): `$1`, IDENTITY, NUMERIC exacto. */
object PostgresR2dbc : R2dbcDialect {
    override val name = "PostgreSQL"
    override val createTables = standardTables
    override fun p(index: Int) = "\$$index"
}

/** MySQL (io.asyncer r2dbc-mysql): `?`, AUTO_INCREMENT, foreign keys a nivel de tabla, InnoDB. */
object MySqlR2dbc : R2dbcDialect {
    override val name = "MySQL"
    override fun p(index: Int) = "?"
    override val createTables = listOf(
        """
        CREATE TABLE account (
            id       VARCHAR(20)   PRIMARY KEY,
            currency CHAR(3)       NOT NULL,
            balance  DECIMAL(14,2) NOT NULL CHECK (balance >= 0),
            status   VARCHAR(10)   NOT NULL DEFAULT 'OPEN'
        ) ENGINE = InnoDB
        """,
        """
        CREATE TABLE journal_entry (
            id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
            idempotency_key VARCHAR(64)  NOT NULL UNIQUE,
            description     VARCHAR(200) NOT NULL,
            booked_on       DATE         NOT NULL
        ) ENGINE = InnoDB
        """,
        """
        CREATE TABLE posting (
            id         BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
            entry_id   BIGINT        NOT NULL,
            account_id VARCHAR(20)   NOT NULL,
            direction  CHAR(1)       NOT NULL CHECK (direction IN ('D', 'C')),
            amount     DECIMAL(14,2) NOT NULL CHECK (amount > 0),
            FOREIGN KEY (entry_id) REFERENCES journal_entry (id),
            FOREIGN KEY (account_id) REFERENCES account (id)
        ) ENGINE = InnoDB
        """,
    ).map { it.trimIndent() }
}

/** Valores por defecto = H2 en memoria con nombre (cada prueba usa el suyo) y los compose de `docker/`. */
fun h2Config(name: String = "ledger") = R2dbcConfig("r2dbc:h2:mem:///$name;DB_CLOSE_DELAY=-1", "sa", "")

val postgresR2dbcConfig = R2dbcConfig.fromEnv("PG", "r2dbc:postgresql://localhost:25432/learning", "learning", "learning")
val mysqlR2dbcConfig = R2dbcConfig.fromEnv("MYSQL", "r2dbc:mysql://localhost:23306/learning", "learning", "learning")
