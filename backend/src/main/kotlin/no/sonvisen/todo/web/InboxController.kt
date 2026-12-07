package no.sonvisen.todo.web

import jakarta.validation.Valid
import no.sonvisen.todo.application.InboxProcessor
import no.sonvisen.todo.domain.InboxItem
import no.sonvisen.todo.domain.Todo
import no.sonvisen.todo.persistence.InboxRepository
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.Clock
import java.time.Instant


@RestController
@RequestMapping("/api/inbox", produces = [MediaType.APPLICATION_JSON_VALUE])
class InboxController (
    private val repository: InboxRepository,
    private val processor: InboxProcessor,
    private val clock: Clock,
    ) {
    @GetMapping
    fun listInbox(): List<InboxItem> = repository.findAllByOrderByCapturedAtAsc()

    @PostMapping
    @ResponseStatus (HttpStatus.CREATED)
    fun capture(@Valid @RequestBody request: CaptureRequest): InboxItem =
        repository.save(InboxItem(title = request.title.trim(), capturedAt = Instant.now(clock)))

    @PostMapping("/{id}/done")
    fun markAsDone(@PathVariable id: Int): Todo = processor.markAsDone(id)

    @PostMapping("/{id}/next-action")
    fun makeNextAction(@PathVariable id: Int, @Valid @RequestBody request: NextActionRequest): Todo = processor.makeNextAction(id, request.title)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteInboxItem(@PathVariable id: Int) {
        if (!repository.existsById(id)) throw ResponseStatusException(HttpStatus.NOT_FOUND)
        repository.deleteById(id)
    }
}