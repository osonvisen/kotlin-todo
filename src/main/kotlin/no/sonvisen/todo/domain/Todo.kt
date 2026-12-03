package no.sonvisen.todo.domain

data class Todo(
    val title: String,
    val status: TodoStatus = TodoStatus.NOT_STARTED,
    val id: Int? = null)
