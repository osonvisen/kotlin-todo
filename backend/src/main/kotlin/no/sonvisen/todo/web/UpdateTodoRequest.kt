package no.sonvisen.todo.web

import jakarta.validation.constraints.Pattern
import no.sonvisen.todo.domain.TodoStatus

class UpdateTodoRequest(
    // null means "keep the title". @Pattern ignores null, unlike @NotBlank, but rejects empty and blank titles.
    @field:Pattern(regexp = ".*\\S.*", flags = [Pattern.Flag.DOTALL]) val title: String? = null,
    val status: TodoStatus? = null,
)
