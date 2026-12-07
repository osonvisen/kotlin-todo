package no.sonvisen.todo.domain

import io.swagger.v3.oas.annotations.media.Schema

@Schema(enumAsRef = true)
enum class TodoStatus {
    NOT_STARTED,
    IN_PROGRESS,
    WAITING,
    SOMEDAY,
    DONE,
}