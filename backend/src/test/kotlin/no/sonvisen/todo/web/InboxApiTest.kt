package no.sonvisen.todo.web

import no.sonvisen.todo.IntegrationTest
import no.sonvisen.todo.TestClock
import no.sonvisen.todo.domain.TodoStatus
import no.sonvisen.todo.persistence.InboxRepository
import no.sonvisen.todo.persistence.TodoRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.test.web.servlet.assertj.MockMvcTester
import java.time.Instant

@IntegrationTest
class InboxApiTest @Autowired constructor(
    private val mvc: MockMvcTester,
    private val inboxRepository: InboxRepository,
    private val todoRepository: TodoRepository,
    private val clock: TestClock,
) {
    @BeforeEach
    fun cleanDatabase() {
        todoRepository.deleteAll()
        inboxRepository.deleteAll()
    }

    @Test
    fun `a captured thought appears in the inbox with the time it was captured`() {
        val now = Instant.parse("2026-03-01T10:15:00Z")
        clock.setTo(now)

        val id = capture("Buy milk")

        assertThat(mvc.get().uri("/api/inbox"))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[?(@.id == $id)].title").asArray().containsExactly("Buy milk")
        assertThat(inboxRepository.findByIdOrNull(id)?.capturedAt).isEqualTo(now)
    }

    @Test
    fun `the inbox lists the oldest thought first`() {
        // Captured newest first, so the ids run in the opposite order of the capture times,
        // and the test can tell sorting by time apart from sorting by id.
        clock.setTo(Instant.parse("2026-01-02T09:00:00Z"))
        capture("Newer")
        clock.setTo(Instant.parse("2026-01-01T09:00:00Z"))
        capture("Older")

        assertThat(mvc.get().uri("/api/inbox"))
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$[*].title").asArray().containsExactly("Older", "Newer")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   "])
    fun `an empty or blank thought is rejected and nothing is captured`(title: String) {
        assertThat(mvc.postJson("/api/inbox", """{"title": "$title"}"""))
            .hasStatus(HttpStatus.BAD_REQUEST)

        assertThat(inboxRepository.count()).isZero()
    }

    @Test
    fun `done turns the item into a done todo with the original title and removes it from the inbox`() {
        val itemId = capture("Reply to the landlord")

        val result = mvc.post().uri("/api/inbox/$itemId/done").exchange()

        assertThat(result).hasStatus(HttpStatus.OK)
        assertThat(result).bodyJson().extractingPath("$.title").isEqualTo("Reply to the landlord")
        assertThat(result).bodyJson().extractingPath("$.status").isEqualTo("DONE")

        val todo = todoRepository.findByIdOrNull(result.id())
        assertThat(todo?.title).isEqualTo("Reply to the landlord")
        assertThat(todo?.status).isEqualTo(TodoStatus.DONE)
        assertThat(inboxRepository.existsById(itemId)).isFalse()
    }

    @Test
    fun `next action turns the item into a not started todo with the new trimmed title and removes it from the inbox`() {
        val itemId = capture("Car service")

        val result = mvc.postJson("/api/inbox/$itemId/next-action", """{"title": "  Call the garage to book a service  "}""")

        assertThat(result).hasStatus(HttpStatus.OK)
        assertThat(result).bodyJson().extractingPath("$.title").isEqualTo("Call the garage to book a service")
        assertThat(result).bodyJson().extractingPath("$.status").isEqualTo("NOT_STARTED")

        val todo = todoRepository.findByIdOrNull(result.id())
        assertThat(todo?.title).isEqualTo("Call the garage to book a service")
        assertThat(todo?.status).isEqualTo(TodoStatus.NOT_STARTED)
        assertThat(inboxRepository.existsById(itemId)).isFalse()
    }

    @Test
    fun `a next action with a blank title is rejected and the item stays in the inbox`() {
        val itemId = capture("Car service")

        assertThat(mvc.postJson("/api/inbox/$itemId/next-action", """{"title": "   "}"""))
            .hasStatus(HttpStatus.BAD_REQUEST)

        assertThat(inboxRepository.existsById(itemId)).isTrue()
        assertThat(todoRepository.count()).isZero()
    }

    @Test
    fun `deleting an item removes it from the inbox and creates no todo`() {
        val itemId = capture("Not worth doing")

        assertThat(mvc.delete().uri("/api/inbox/$itemId"))
            .hasStatus(HttpStatus.NO_CONTENT)

        assertThat(inboxRepository.existsById(itemId)).isFalse()
        assertThat(todoRepository.count()).isZero()
    }

    @Test
    fun `processing or deleting an item that does not exist gives 404`() {
        assertThat(mvc.post().uri("/api/inbox/$MISSING_ID/done"))
            .hasStatus(HttpStatus.NOT_FOUND)
        assertThat(mvc.postJson("/api/inbox/$MISSING_ID/next-action", """{"title": "Anything"}"""))
            .hasStatus(HttpStatus.NOT_FOUND)
        assertThat(mvc.delete().uri("/api/inbox/$MISSING_ID"))
            .hasStatus(HttpStatus.NOT_FOUND)

        assertThat(todoRepository.count()).isZero()
    }

    private fun capture(title: String): Int {
        val result = mvc.postJson("/api/inbox", """{"title": "$title"}""")
        assertThat(result).hasStatus(HttpStatus.CREATED)
        return result.id()
    }
}
