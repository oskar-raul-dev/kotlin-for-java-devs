package dev.raul.oskar.learning.kotlin.springdata

import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.math.BigDecimal

/**
 * Repositorios de Spring Data: interfaces, sin implementación. En Kotlin, `findByIdOrNull` (extensión de Spring Data)
 * reemplaza `findById(id).orElse(null)` y devuelve `Account?`.
 */
interface AccountRepository : JpaRepository<Account, String> {
    /** Consulta derivada del nombre: un nombre mal escrito falla al **crear** el repositorio, no al compilar. */
    fun findByCurrencyOrderById(currency: String): List<Account>

    /** Proyección por interfaz: Spring Data selecciona solo esas columnas. */
    @Query("select a.id as id, a.balance as balance from Account a where a.currency = :currency order by a.id")
    fun balancesIn(currency: String): List<BalanceView>

    @Query("select coalesce(sum(a.balance), 0) from Account a where a.currency = :currency")
    fun totalIn(currency: String): BigDecimal
}

interface BalanceView {
    val id: String
    val balance: BigDecimal
}

interface JournalEntryRepository : JpaRepository<JournalEntry, Long> {
    /** Sin grafo: cada `postings` se carga aparte al tocarlo (el N+1). */
    fun findAllByOrderById(): List<JournalEntry>

    /** Con `@EntityGraph`: los postings vienen en la misma consulta (un `join`). */
    @EntityGraph(attributePaths = ["postings"])
    fun findWithPostingsByOrderById(): List<JournalEntry>
}
