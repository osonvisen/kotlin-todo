package no.sonvisen.todo.web

import no.sonvisen.todo.IntegrationTest
import no.sonvisen.todo.domain.TodoStatus
import no.sonvisen.todo.persistence.InboxRepository
import no.sonvisen.todo.persistence.TodoRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.test.web.servlet.assertj.MockMvcTester

@IntegrationTest
class TodoApiTest @Autowired constructor(
    private val mvc: MockMvcTester,
    private val inboxRepository: InboxRepository,
    private val todoRepository: TodoRepository,
) {
    @BeforeEach
    fun cleanDatabase() {
        todoRepository.deleteAll()
        inboxRepository.deleteAll()
    }

    @Test
    fun `the list has the todos that are not done first`() {
        val doneFirst = createTodo("Created first, then done")
        createTodo("Created second")
        createTodo("Created third")
        changeStatus(doneFirst, TodoStatus.DONE)

        assertThat(mvc.get().uri("/api/todos"))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].title").asArray()
            .containsExactly("Created second", "Created third", "Created first, then done")
    }

    @Test
    fun `patching only the status keeps the title`() {
        val id = createTodo("Write the report")

        val result = mvc.patchJson("/api/todos/$id", """{"status": "IN_PROGRESS"}""")

        assertThat(result).hasStatus(HttpStatus.OK)
        val todo = todoRepository.findByIdOrNull(id)
        assertThat(todo?.title).isEqualTo("Write the report")
        assertThat(todo?.status).isEqualTo(TodoStatus.IN_PROGRESS)
    }

    @Test
    fun `patching only the title keeps the status`() {
        val id = createTodo("Write the report")
        // Move away from the default status, so "kept" cannot be confused with "reset to default".
        changeStatus(id, TodoStatus.IN_PROGRESS)

        val result = mvc.patchJson("/api/todos/$id", """{"title": "  Write the annual report  "}""")

        assertThat(result).hasStatus(HttpStatus.OK)
        val todo = todoRepository.findByIdOrNull(id)
        assertThat(todo?.title).isEqualTo("Write the annual report")
        assertThat(todo?.status).isEqualTo(TodoStatus.IN_PROGRESS)
    }

    @Test
    fun `patching with a blank title is rejected and the todo keeps its title`() {
        val id = createTodo("Write the report")

        assertThat(mvc.patchJson("/api/todos/$id", """{"title": "   "}"""))
            .hasStatus(HttpStatus.BAD_REQUEST)

        assertThat(todoRepository.findByIdOrNull(id)?.title).isEqualTo("Write the report")
    }

    @Test
    fun `patching or deleting a todo that does not exist gives 404`() {
        assertThat(mvc.patchJson("/api/todos/$MISSING_ID", """{"status": "DONE"}"""))
            .hasStatus(HttpStatus.NOT_FOUND)
        assertThat(mvc.delete().uri("/api/todos/$MISSING_ID"))
            .hasStatus(HttpStatus.NOT_FOUND)
    }

    private fun createTodo(title: String): Int {
        val result = mvc.postJson("/api/todos", """{"title": "$title"}""")
        assertThat(result).hasStatus(HttpStatus.CREATED)
        return result.id()
    }

    private fun changeStatus(id: Int, status: TodoStatus) {
        assertThat(mvc.patchJson("/api/todos/$id", """{"status": "$status"}"""))
            .hasStatus(HttpStatus.OK)
    }
}
