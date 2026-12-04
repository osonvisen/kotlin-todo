package no.sonvisen.todo.persistence

import no.sonvisen.todo.domain.Todo
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.ListCrudRepository

interface TodoRepository : ListCrudRepository<Todo, Int>{
    @Query("SELECT * FROM todo ORDER BY status = 'DONE', id")
    fun findAllSorted(): List<Todo>
}