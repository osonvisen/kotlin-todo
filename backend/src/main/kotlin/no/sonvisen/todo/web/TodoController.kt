package no.sonvisen.todo.web

import jakarta.validation.Valid
import no.sonvisen.todo.domain.Todo
import no.sonvisen.todo.persistence.TodoRepository
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/todos")
class TodoController(private val repository: TodoRepository) {
    @GetMapping
    fun findAll(): List<Todo> = repository.findAllSorted()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateTodoRequest): Todo =
        repository.save(Todo(title = request.title.trim()))
}