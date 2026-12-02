package no.sonvisen.todo.domain

class Project(
    val name: String,
    val level: Int = 1,
    val parent_id: Int? = null,
    val id: Int? = null,
)