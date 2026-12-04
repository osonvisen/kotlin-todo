package no.sonvisen.todo.web

import jakarta.validation.constraints.NotBlank

data class CreateTodoRequest(
    @field:NotBlank val title: String,
)