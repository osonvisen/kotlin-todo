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
    fun markAsDone(id: Int): Todo = turnIntoTodo(id, TodoStatus.DONE, title = null)

    @Transactional
    fun makeNextAction(id: Int, title: String): Todo = turnIntoTodo(id, TodoStatus.NOT_STARTED, title)

    private fun turnIntoTodo(id: Int, status: TodoStatus, title: String?): Todo {
        val item = inboxRepository.findByIdOrNull(id) ?: throw InboxItemNotFoundException(id)
        val todo = todoRepository.save(Todo(title = title?.trim() ?: item.title, status = status))
        inboxRepository.delete(item)
        return todo
    }
}

class InboxItemNotFoundException(id: Int) : RuntimeException("Item $id not found")