import java.sql.Connection
import java.sql.DriverManager


// fun connect(): Connection = DriverManager.getConnection("jdbc:sqlite:todos.db")

fun connect(): Connection {
    val connection = DriverManager.getConnection("jdbc:sqlite:todos.db")
    connection.createStatement().use { it.execute("PRAGMA foreign_keys=ON;") }
    return connection
}

fun main() {
    val repository = TodoRepository(connect())
    repository.createTable()

    TodoMenu(repository).run()
}
