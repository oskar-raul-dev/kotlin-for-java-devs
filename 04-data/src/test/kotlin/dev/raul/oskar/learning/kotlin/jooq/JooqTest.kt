package dev.raul.oskar.learning.kotlin.jooq

import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.ACCOUNT
import org.jooq.SQLDialect
import org.jooq.impl.DSL
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Lo que no necesita base: el SQL que jOOQ escribe para cada dialecto y los datos de prueba. */
class JooqTest {

    private fun sqlFor(dialect: SQLDialect, build: (org.jooq.DSLContext) -> org.jooq.Query): String =
        DSL.using(dialect).let { ctx -> ctx.renderInlined(build(ctx)) }

    @Test
    fun `the same upsert renders differently in each dialect`() {
        val upsert = { ctx: org.jooq.DSLContext ->
            ctx.insertInto(ACCOUNT, ACCOUNT.ID, ACCOUNT.CURRENCY, ACCOUNT.BALANCE).values("A", "USD", BigDecimal.ONE)
                .onConflict(ACCOUNT.ID).doUpdate().set(ACCOUNT.BALANCE, DSL.excluded(ACCOUNT.BALANCE))
        }
        assertTrue("on conflict" in sqlFor(SQLDialect.POSTGRES, upsert).lowercase())
        assertTrue("on duplicate key update" in sqlFor(SQLDialect.MYSQL, upsert).lowercase())
        assertTrue("merge into" in sqlFor(SQLDialect.H2, upsert).lowercase())
    }

    @Test
    fun `identifiers are quoted per dialect`() {
        val select = { ctx: org.jooq.DSLContext -> ctx.selectFrom(ACCOUNT).where(ACCOUNT.ID.eq("A")) }
        assertTrue("\"account\"" in sqlFor(SQLDialect.POSTGRES, select))
        assertTrue("`account`" in sqlFor(SQLDialect.MYSQL, select))
    }

    @Test
    fun `the tick series is deterministic`() {
        val a = tickSeries("NVDA", BigDecimal("140.0000"), days = 2, perDay = 4, seed = 1)
        assertEquals(a, tickSeries("NVDA", BigDecimal("140.0000"), days = 2, perDay = 4, seed = 1))
        assertEquals(8, a.size)
        assertTrue(a.all { it.price.scale() == 4 && it.qty in 1..499 })
    }
}

class JooqDdlTest {
    @Test
    fun `ddl from the generated model copies H2 quoting into checks`() {
        val mysql = DSL.using(SQLDialect.MYSQL).ddlFromGeneratedModel().first { "create table `account`" in it }
        // El CHECK quedó como lo guardó el H2 interno de DDLDatabase: en MySQL, "balance" es una cadena, no la columna.
        assertTrue("check ((\"balance\" >= CAST(0 AS NUMERIC(1))))" in mysql, mysql)
        assertTrue("CONSTRAINT_B" in mysql, mysql)                                   // y con los nombres que inventó H2
        val parsed = DSL.using(SQLDialect.MYSQL).parser().parse(schemaSql).queries().map { DSL.using(SQLDialect.MYSQL).render(it) }
        assertTrue(parsed.any { "check (balance >= 0)" in it }, parsed.joinToString("\n"))
        assertTrue(parsed.any { "auto_increment" in it.lowercase() }, parsed.joinToString("\n"))
    }
}
