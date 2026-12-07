package no.sonvisen.todo.web

import jakarta.validation.constraints.NotBlank

data class NextActionRequest(
    @field:NotBlank val title: String,
)