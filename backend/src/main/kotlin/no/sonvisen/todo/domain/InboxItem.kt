package no.sonvisen.todo.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

@Table("inbox_item")
data class InboxItem (
    val title : String,
    val capturedAt: Instant = Instant.now(),
    @Id val id: Int? = null,
)