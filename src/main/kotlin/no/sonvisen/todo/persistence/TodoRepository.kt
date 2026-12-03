package no.sonvisen.todo.persistence

import no.sonvisen.todo.domain.Todo
import no.sonvisen.todo.domain.TodoStatus
import java.sql.Connection
import java.sql.Statement

class TodoRepository(private val connection: Connection) {
    fun findAll(): List<Todo> {
        val todos = mutableListOf<Todo>()
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT id, title, status FROM todo ORDER BY status = 'DONE', id").use { rows ->
                while (rows.next()) {
                    todos.add(
                        Todo(
                            title = rows.getString("title"),
                            status = TodoStatus.valueOf(rows.getString("status")),
                            id = rows.getInt("id"),
                        )
                    )
                }
            }
        }
        return todos
    }

    fun insert(title: String): Todo {
        connection.prepareStatement(
            "INSERT INTO todo (title) VALUES (?)",
            Statement.RETURN_GENERATED_KEYS,
        ).use { statement ->
            statement.setString(1, title)
            statement.executeUpdate()
            statement.generatedKeys.use { keys ->
                keys.next()
                return Todo(title = title, id = keys.getInt(1))
            }
        }
    }

    fun updateStatus(id: Int, status: TodoStatus) {
        connection.prepareStatement("UPDATE todo SET status = ? WHERE id = ?").use { statement ->
            statement.setString(1, status.name)
            statement.setInt(2, id)
            statement.executeUpdate()
        }
    }

    fun updateTodo(id: Int, title: String){
        connection.prepareStatement("UPDATE todo SET title = ? WHERE id = ?").use { statement ->
            statement.setString(1, title)
            statement.setInt(2, id)
            statement.executeUpdate()
        }
    }

    fun deleteTodo(id: Int){
        connection.prepareStatement("DELETE FROM todo WHERE id = ?").use { statement ->
            statement.setInt(1, id)
            statement.executeUpdate()
        }
    }
}