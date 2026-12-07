package no.sonvisen.todo.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate


@Table("todo")
data class Todo(
    val title: String,
    val status: TodoStatus = TodoStatus.NOT_STARTED,
    val waitingFor: String? = null,
    val followUpOn: LocalDate? = null,
    @Id val id: Int? = null,
    ) {
    init {
        require(status != TodoStatus.WAITING || followUpOn != null) {
            "A todo that is waiting must have a follow-up date!"
        }
    }
}
