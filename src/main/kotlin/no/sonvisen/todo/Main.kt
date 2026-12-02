package no.sonvisen.todo

import no.sonvisen.todo.cli.TodoMenu
import no.sonvisen.todo.persistence.ProjectRepository
import no.sonvisen.todo.persistence.TodoRepository
import java.sql.Connection
import java.sql.DriverManager


fun connect(): Connection {
    val connection = DriverManager.getConnection("jdbc:sqlite:todos.db")
    connection.createStatement().use { it.execute("PRAGMA foreign_keys=ON;") }
    return connection
}


fun main() {
    val connection = connect()

    val projectRepository = ProjectRepository(connection)
    projectRepository.createTable()

    val todoRepository = TodoRepository(connection)
    todoRepository.createTable()

    TodoMenu(todoRepository).run()
}
