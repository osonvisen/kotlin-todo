package no.sonvisen.todo.web

import no.sonvisen.todo.domain.Todo
import no.sonvisen.todo.persistence.TodoRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/todos")
class TodoController(private val repository: TodoRepository) {
    @GetMapping
    fun findAll(): List<Todo> = repository.findAllSorted()
}