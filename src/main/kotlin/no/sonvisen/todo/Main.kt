package no.sonvisen.todo

import no.sonvisen.todo.cli.TodoMenu
import no.sonvisen.todo.persistence.TodoRepository
import org.flywaydb.core.Flyway
import java.sql.Connection
import java.sql.DriverManager


private const val URL = "jdbc:postgresql://localhost:5433/postgres"
private const val USER = "todo"
private const val PASSWORD = "todo" // Local dev only!

fun migrate() {
    Flyway.configure()
        .dataSource(URL, USER, PASSWORD)
        .load()
        .migrate()
}


fun connect(): Connection = DriverManager.getConnection(URL, USER, PASSWORD)


fun main() {
    migrate()

    val todoRepository = TodoRepository(connect())
    TodoMenu(todoRepository).run()
}
