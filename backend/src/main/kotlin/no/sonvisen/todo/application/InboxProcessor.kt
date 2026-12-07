package no.sonvisen.todo.application

import no.sonvisen.todo.domain.Todo
import no.sonvisen.todo.domain.TodoStatus
import no.sonvisen.todo.persistence.InboxRepository
import no.sonvisen.todo.persistence.TodoRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class InboxProcessor(
    private val inboxRepository: InboxRepository,
    private val todoRepository: TodoRepository,
) {
    @Transactional
    fun markAsDone(id: Int): Todo = turnIntoTodo(id, TodoStatus.DONE)

    @Transactional
    fun makeNextAction(id: Int): Todo = turnIntoTodo(id, TodoStatus.NOT_STARTED)

    private fun turnIntoTodo(id: Int, status: TodoStatus): Todo {
        val item = inboxRepository.findByIdOrNull(id) ?: throw InboxItemNotFoundException(id)
        val todo = todoRepository.save(Todo(title = item.title, status = status))
        inboxRepository.delete(item)
        return todo
    }
}

class InboxItemNotFoundException(id: Int) : RuntimeException("Item $id not found")