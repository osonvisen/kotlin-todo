package no.sonvisen.todo.persistence

import java.sql.Connection

class ProjectRepository(private val connection: Connection) {
    fun createTable(){
        connection.createStatement().use {
            it.execute("""
                CREATE TABLE IF NOT EXISTS project (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    parent_id INTEGER REFERENCES project(id) ON DELETE CASCADE,
                    level INTEGER NOT NULL CHECK (level BETWEEN 1 AND 3)
                )
            """.trimIndent())
        }
    }
}