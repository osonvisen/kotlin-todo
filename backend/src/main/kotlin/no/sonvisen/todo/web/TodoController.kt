package no.sonvisen.todo.web

import jakarta.validation.Valid
import no.sonvisen.todo.domain.Todo
import no.sonvisen.todo.domain.TodoStatus
import no.sonvisen.todo.persistence.TodoRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException


@RestController
@RequestMapping("/api/todos", produces = [MediaType.APPLICATION_JSON_VALUE])
class TodoController(private val repository: TodoRepository) {
    @GetMapping
    fun listTodos(): List<Todo> = repository.findAllSorted()

    @GetMapping("/{id}")
    fun getTodo(@PathVariable id: Int): Todo = repository.findByIdOrNull(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createTodo(@Valid @RequestBody request: CreateTodoRequest): Todo =
        repository.save(Todo(title = request.title.trim()))


    /*
    * ##########  MARK AS WAITING ##########
    * */
    @PostMapping("/{id}/waiting")
    fun markAsWaiting(@PathVariable id: Int, @Valid @RequestBody request: WaitingRequest): Todo {
        val todo = repository.findByIdOrNull(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
        return repository.save(
            todo.copy(
                status = TodoStatus.WAITING,
                waitingFor = request.waitingFor?.trim(),
                followUpOn = request.followUpOn,
            )
        )
    }


    /*
    * ##########  UPDATE TODO ##########
    * */
    @PatchMapping("/{id}")
    fun updateTodo(@PathVariable id: Int, @Valid @RequestBody request: UpdateTodoRequest): Todo {
        val todo = repository.findByIdOrNull(id)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

        val status = request.status ?: todo.status
        val updated = todo.copy(
            title = request.title?.trim() ?: todo.title,
            status = status,
            waitingFor = if (status == TodoStatus.WAITING) todo.waitingFor else null,
            followUpOn = if (status == TodoStatus.WAITING) todo.followUpOn else null,
        )

        return repository.save(updated)
    }


    /*
    * ##########  DELETE TODO ##########
    * */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteTodo(@PathVariable id: Int) {
        if (!repository.existsById(id)) throw ResponseStatusException(HttpStatus.NOT_FOUND)
        repository.deleteById(id)
    }
}