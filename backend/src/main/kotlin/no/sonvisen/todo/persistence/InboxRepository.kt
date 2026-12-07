package no.sonvisen.todo.persistence

import no.sonvisen.todo.domain.InboxItem
import org.springframework.data.repository.ListCrudRepository

interface InboxRepository : ListCrudRepository<InboxItem, Int> {
    fun findAllByOrderByCapturedAtAsc(): List<InboxItem>
}