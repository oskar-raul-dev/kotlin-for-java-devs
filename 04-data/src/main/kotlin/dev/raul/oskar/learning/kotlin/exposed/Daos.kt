package dev.raul.oskar.learning.kotlin.exposed

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.Entity
import org.jetbrains.exposed.v1.dao.EntityClass
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass

// La capa DAO de Exposed: una clase por tabla, con propiedades delegadas a las columnas (`by Accounts.balance`).
// Se parece a JPA, pero sin proxies, sin carga perezosa de clases enteras y sin `EntityManager`: el "contexto de
// persistencia" es la transacción en curso, que guarda en caché cada entidad cargada (EntityCache).

/** Una cuenta. `Entity<String>` porque la clave es el número de cuenta. */
class AccountEntity(id: EntityID<String>) : Entity<String>(id) {
    companion object : EntityClass<String, AccountEntity>(Accounts)

    var currency by Accounts.currency
    var balance by Accounts.balance
    var status by Accounts.status

    /** Las líneas que tocan esta cuenta: `referrersOn` = el lado "uno" de una relación uno a muchos. */
    val postings by PostingEntity referrersOn Postings.account
}

class JournalEntryEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<JournalEntryEntity>(JournalEntries)

    var idempotencyKey by JournalEntries.idempotencyKey
    var description by JournalEntries.description
    var bookedOn by JournalEntries.bookedOn
    val postings by PostingEntity referrersOn Postings.entry
}

class PostingEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<PostingEntity>(Postings)

    /** `referencedOn` = el lado "muchos": leer `entry` hace una consulta si el asiento no está en la caché. */
    var entry by JournalEntryEntity referencedOn Postings.entry
    var account by AccountEntity referencedOn Postings.account
    var direction by Postings.direction
    var amount by Postings.amount
}
