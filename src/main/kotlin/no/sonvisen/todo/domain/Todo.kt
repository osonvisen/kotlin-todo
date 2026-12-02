package no.sonvisen.todo.domain

data class Todo(
    val title: String,
    val done: Boolean = false,
    val id: Int? = null)
