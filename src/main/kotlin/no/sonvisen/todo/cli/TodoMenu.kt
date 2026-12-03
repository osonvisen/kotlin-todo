package no.sonvisen.todo.cli

import jdk.javadoc.internal.doclets.formats.html.markup.HtmlStyles
import no.sonvisen.todo.domain.TodoStatus
import no.sonvisen.todo.persistence.TodoRepository

class TodoMenu (private val repository: TodoRepository) {

    private var todos = repository.findAll().toMutableList()

    private fun reload(){
        todos = repository.findAll().toMutableList()
    }

    fun run() {
        while (true){
            println()
            println("1. Vis listen")
            println("2. Legg til et gjøremål")
            println("3. Endre tekst")
            println("4. Endre status")
            println("5. Ferdigstille")
            println("6. Slette")

            println()
            println("0. Avslutt")
            print("Velg et tall: ")

            when (readln().trim()) {
                "1" -> printTodos()
                "2" -> addTodo()
                "3" -> editTodo()
                "4" -> changeStatus()
                "5" -> completeTodo()
                "6" -> removeTodo()
                "0" -> {
                    println("Hade bra!")
                    return
                }
                else -> println("Ugyldig valg. Prøv igjen.")
            }
        }
    }

    private fun printTodos(){
        for (todo in todos) {
            // For console only
            val checkbox = when (todo.status) {
                TodoStatus.NOT_STARTED -> "[ ]"
                TodoStatus.IN_PROGRESS -> "[~]"
                TodoStatus.SOMEDAY -> "[?]"
                TodoStatus.DONE -> "[V]"
            }
            println("$checkbox ${todo.title}")
        }
    }

    private fun addTodo(){
        print("Legg til et gjøremål: ")
        val title = readln()

        if (title.isNotBlank()){
            repository.insert(title)
        }
        reload()
    }

    private fun removeTodo(){
        var counter = 1
        for (todo in todos){
            println("${counter}. ${todo.title}")
            counter++
        }

        print("Hvilket nummer vil du slette? ")
        val number = readln().trim().toIntOrNull()
        if (number == null || number !in 1..todos.size){
            print("Ugyldig tall.")
            return
        }

        val index = number - 1
        val todo = todos[index]
        val id = checkNotNull(todo.id)

        repository.deleteTodo(id)
        println("Slettet gjøremål ${todo.title}")
        reload()
    }

    private fun completeTodo(){
        var counter = 1
        for (todo in todos){
            if (todo.status == TodoStatus.DONE){
                counter++
                continue
            }
            println("${counter}. ${todo.title}")
            counter++
        }

        print("Hvilket nummer er ferdig? ")
        val finished = readln().trim().toIntOrNull()
        if (finished == null || finished !in 1..todos.size){
            print("Ugyldig tall.")
            return
        }

        val index = finished - 1
        val todo = todos[index]
        val id = checkNotNull(todo.id)

        repository.updateStatus(id, TodoStatus.DONE)
        println("Ferdig: ${todo.title}")
        reload()
    }

    private fun editTodo(){
        var counter = 1
        for (todo in todos){
            println("${counter}. ${todo.title}")
            counter++
        }
        print("Hvilket nummer vil du endre? ")
        val number = readln().trim().toIntOrNull()

        if (number == null || number !in 1..todos.size){
            print("Ugyldig tall.")
            return
        }

        print("Hva vil du endre den til? ")
        val edit = readln().trim()

        if (!edit.isNotBlank()){
            print("Ingen endringer gjort!")
            return
        }

        val index = number - 1
        val todo = todos[index]
        val id = checkNotNull(todo.id)

        repository.updateTodo(id, edit)
        println("Endret gjøremål ${todo.title} til ${edit}")
        reload()
    }


    private fun changeStatus(){
        todos.forEachIndexed { index, todo ->
            println("${index + 1}. ${todo.title}")
        }
        print("Hvilket nummer vil du endre status på? ")
        val number = readln().trim().toIntOrNull()
        if (number == null || number !in 1..todos.size){
            print("Ugyldig tall.")
            return
        }
        val todo = todos[number - 1]

        val statuses = TodoStatus.entries
        statuses.forEachIndexed { index, status ->
            println("${index + 1}. ${label(status)}")
        }
        print("Velg ny status: ")
        val choice = readln().trim().toIntOrNull()
        if (choice == null || choice !in 1..todos.size){
            println("Ugyldig tall.")
            return
        }
        val newStatus = statuses[choice - 1]

        repository.updateStatus(checkNotNull(todo.id), newStatus)
        println("${todo.title}: ${label(newStatus)}")
        reload()
    }


    private fun label(status: TodoStatus): String = when (status) {
        TodoStatus.NOT_STARTED -> "Ikke påbegynt"
        TodoStatus.IN_PROGRESS -> "Påbegynt"
        TodoStatus.SOMEDAY -> "En dag / kanskje"
        TodoStatus.DONE -> "Ferdig"
    }
}