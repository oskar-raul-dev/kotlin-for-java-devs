-- El esquema lo manda Flyway (por JDBC); la app lo usa por R2DBC.
CREATE TABLE account (
    id       VARCHAR(20)   PRIMARY KEY,
    currency VARCHAR(3)    NOT NULL,   -- la misma migración que mvc (allí Hibernate valida un String como VARCHAR)
    balance  NUMERIC(14,2) NOT NULL CHECK (balance >= 0),
    version  BIGINT        NOT NULL DEFAULT 0
);

-- La clave de idempotencia es UNIQUE y se guarda con la huella del cuerpo: la misma clave con otro cuerpo es un error.
CREATE TABLE journal_entry (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    idempotency_key VARCHAR(64)   NOT NULL UNIQUE,
    request_hash    VARCHAR(64)   NOT NULL,
    from_account    VARCHAR(20)   NOT NULL REFERENCES account (id),
    to_account      VARCHAR(20)   NOT NULL REFERENCES account (id),
    amount          NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    currency        VARCHAR(3)    NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);
