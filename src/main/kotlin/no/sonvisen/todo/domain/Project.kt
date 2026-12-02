package no.sonvisen.todo.domain

data class Project(
    val name: String,
    val level: Int = 1,
    val parentId: Int? = null,
    val id: Int? = null,
)