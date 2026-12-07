package no.sonvisen.todo.web

import jakarta.validation.constraints.NotBlank

data class CaptureRequest (
    @field:NotBlank val title: String,
)