package no.sonvisen.todo.web

import jakarta.validation.constraints.Size
import no.sonvisen.todo.domain.TodoStatus

class UpdateTodoRequest(
    @field:Size(min = 1) val title: String? = null, val status: TodoStatus? = null
)