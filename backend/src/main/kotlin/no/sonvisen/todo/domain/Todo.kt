package no.sonvisen.todo.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table


@Table("todo")
data class Todo(
    val title: String,
    val status: TodoStatus = TodoStatus.NOT_STARTED,
    @Id val id: Int? = null)
