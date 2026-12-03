# Kotlin Todo

A small command-line todo app written in **Kotlin**, with the todos stored in a **PostgreSQL** database.

This is a learning project. I work with C#/.NET and built this to learn Kotlin step by step, from a list in memory to a menu-driven program that saves its data. The code is deliberately simple, so that every line is easy to follow.

## What it does

```
1. Vis listen
2. Legg til et gjøremål
3. Ferdigstille et gjøremål
4. Slette et gjøremål
5. Endre et gjøremål

0. Avslutt
Velg et tall: 1

[ ] Kjøpe melk
[V] Høgge ved
[ ] Lære Kotlin
```

- **Show** all todos, with `[V]` for the ones that are done
- **Add** a new todo (new todos are not done by default)
- **Mark** a todo as done
- **Delete** a todo
- **Edit** the title of a todo
- Todos are **saved** in PostgreSQL, so they are still there the next time you start the program

The menu text is in Norwegian.

## Getting started

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 25 |
| Docker | Recent version with Docker Compose |
| IntelliJ IDEA | Recommended, but not required |

You do not need to install Gradle or PostgreSQL. The project uses the Gradle Wrapper, and the database runs in Docker.

### 1. Start the database

```bash
docker compose up -d
```

This starts PostgreSQL 18 on `localhost:5433`, with the database `todo`. The port is 5433 rather than the usual 5432, so it can run next to my other projects' databases.

### 2. Run the app

In IntelliJ, open the project, open `src/main/kotlin/no/sonvisen/todo/Main.kt` and click the green arrow next to `fun main()`.

From the terminal:

```bash
./gradlew run
```

The first time the app starts, **Flyway** creates the tables. After that, it only runs migrations that have not been run before.

### Stop or reset the database

```bash
docker compose down        # stops the database, keeps the todos
docker compose down -v     # stops the database and deletes all todos
```

## How it is built

The code is split into packages, each with one responsibility:

```
src/main/kotlin/no/sonvisen/todo/
├── domain/
│   ├── Todo.kt                # One todo
│   └── Project.kt             # One project
├── persistence/
│   ├── TodoRepository.kt      # All SQL for todos
│   └── ProjectRepository.kt   # All SQL for projects
├── cli/
│   └── TodoMenu.kt            # Everything the user sees: the menu, input and output
└── Main.kt                    # Connects the parts and starts the menu
```

The packages follow the direction of the dependencies: `cli` uses `persistence`, and `persistence` uses `domain`. The `domain` package does not depend on anything. When a web API is added, it becomes a new package `web/` next to `cli/`, and `domain` and `persistence` stay as they are.

| File | Part | What it does |
|---|---|---|
| `domain/Todo.kt` | `data class Todo` | One todo: a title, whether it is done, and its id from the database |
| `domain/Project.kt` | `data class Project` | One project: a name, its level (1–3), its parent project and its id |
| `persistence/TodoRepository.kt` | `findAll()` | Reads all todos, not-done first, then in the order they were created |
| | `insert()` | Saves a new todo and gets back the id the database gave it |
| | `markTodoAsDone()` | Marks a todo as done |
| | `updateTodo()` | Changes the title of a todo |
| | `deleteTodo()` | Deletes a todo |
| `persistence/ProjectRepository.kt` | | Empty for now. Gets its functions when projects come to the menu |
| `cli/TodoMenu.kt` | `run()` | The menu, running in a loop until you choose `0` |
| | `addTodo()`, `completeTodo()`, `editTodo()`, `removeTodo()` | Ask the user what to do and call the repository |
| `Main.kt` | `migrate()` | Runs the Flyway migrations that have not been run yet |
| | `connect()` | Opens the database connection |
| | `main()` | Migrates the database, creates the repository and the menu, and starts it |

`TodoRepository` gets the database connection through its constructor, and `TodoMenu` gets the repository through its constructor. The menu never sees SQL, and the repositories never print anything.

Projects are stored in the database, but they are not in the menu yet.

### Design decision: from SQLite to PostgreSQL

The app started out with SQLite, a database in a single file. It moved to PostgreSQL before any new features were added:

- **Real types.** PostgreSQL has `boolean` and date types, and the coming features (follow-up dates, a calendar, when something was captured) need dates. SQLite stores them as text or numbers.
- **Migrations from the start.** The next change to the database (`done` becomes `status`) is a real migration of existing data. With Flyway it is written once, in the database the app will actually use.
- **The target.** The web version will run on PostgreSQL, with many users at the same time and a sandbox per visitor.

The move only touched `Main.kt` and the SQL in the repositories. The menu did not change at all, which is the point of keeping the SQL in repositories.

### Design decision: the database decides the order

`findAll()` sorts the todos in SQL with `ORDER BY done, id`, so the todos that are not done come first.

The menu keeps a list of todos in memory, so that it can show them with numbers. After every change (add, complete, edit or delete), the menu does not update that list itself. It **reloads the whole list from the database** instead.

Why:

- **One source of truth.** The list on screen always matches what is stored, and it is always sorted the same way. If a todo is marked as done, it moves down the list right away.
- **The numbers always match.** The numbers the user picks from are positions in the current list. Because the list is rebuilt after every change, a number can never point to the wrong todo.
- **Simpler code.** The menu does not need to add, replace or remove items in the list by hand.

The cost is one extra database query after each change. With a few todos in a local database, that is not noticeable. It is also how a web API usually works: each request reads fresh data from the database.

### The database and migrations

The tables are created by **Flyway** from SQL files in `src/main/resources/db/migration/`. Each file is a *migration*, and its name gives its version: `V1__create_tables.sql` is version 1.

Flyway keeps a table of its own, `flyway_schema_history`, with every migration it has run. On every start it runs only the new ones. A migration that has been run is never changed. A change to the database is always a new file (`V2__...`), so every database ends up the same, whether it is new or has been in use for a year.

`V1__create_tables.sql`:

```sql
create table project (
    id        integer generated always as identity primary key,
    name      text    not null,
    parent_id integer references project (id) on delete cascade,  -- null = top-level project
    level     integer not null check (level between 1 and 3)
);

create table todo (
    id         integer generated always as identity primary key,
    title      text    not null,
    done       boolean not null default false,
    project_id integer references project (id) on delete cascade   -- null = not in a project
);
```

### Design decision: projects in up to three levels

A project can contain todos and sub-projects, down to three levels:

```
Moving                    (level 1)
  [ ] Book a moving van
  Packing                 (level 2)
    [ ] Pack the kitchen
    Kitchen               (level 3)
      [ ] Pack the glasses
```

- **The database enforces the limit.** `CHECK (level BETWEEN 1 AND 3)` makes it impossible to store a fourth level, even if the code has a bug. The code checks it too, so the user gets a friendly message instead of an error.
- **Deleting a project deletes everything in it.** `ON DELETE CASCADE` removes the sub-projects, and their sub-projects, in one `DELETE`.
- **A project can only move to a new parent on the same level as the old one.** Then its own level does not change, and neither do the levels below it. It also makes it impossible to move a project into one of its own sub-projects.
- **Todos can move freely** between projects, or be on their own (no project).

Together, these cover all four basic database operations, often called **CRUD**: create (`INSERT`), read (`SELECT`), update (`UPDATE`) and delete (`DELETE`).

All SQL uses parameters (`?`) instead of putting user input directly into the query, which protects against SQL injection.

## What I learned

How the Kotlin in this project compares to what I know from C#:

| Kotlin | C# |
|---|---|
| `data class Todo(val title: String, val done: Boolean = false)` | `record Todo(string Title, bool Done = false)` |
| `fun main()` outside any class | `static void Main()` |
| `listOf(...)` / `mutableListOf(...)` | `IReadOnlyList<T>` / `List<T>` |
| `for (todo in todos)` | `foreach (var todo in todos)` |
| `if (todo.done) "[V]" else "[ ]"` | `todo.Done ? "[V]" : "[ ]"` |
| `"$checkbox ${todo.title}"` | `$"{checkbox} {todo.Title}"` |
| `when (choice) { "1" -> ... else -> ... }` | `switch` expression |
| `readln()` / `print()` / `println()` | `Console.ReadLine()` / `Console.Write()` / `Console.WriteLine()` |
| `"42".toIntOrNull()` | `int.TryParse("42", out var number)` |
| `todo.copy(done = true)` / `todo.copy(title = newTitle)` | `todo with { Done = true }` / `todo with { Title = newTitle }` |
| `todos.removeAt(index)` | `todos.RemoveAt(index)` |
| `class TodoRepository(private val connection: Connection)` | Primary constructor: `class TodoRepository(SqlConnection connection)` |
| `private fun` / `private val` | `private` |
| `Int?` and `checkNotNull(x)` | `int?` and `x ?? throw ...` |
| `.use { }` | `using` |
| JDBC: `prepareStatement`, `executeQuery`, `executeUpdate` | ADO.NET: `SqlCommand`, `ExecuteReader`, `ExecuteNonQuery` |
| `private const val URL = "..."` | `private const string Url = "...";` |
| Flyway with hand-written SQL migrations | EF Core migrations, but written by hand, or DbUp |
| `package no.sonvisen.todo.domain` / `import ...` | `namespace` / `using` |
| `data class` vs. `class` | `record` vs. `class`: compared by content or by reference |
| `val` (cannot change) / `var` (can change) | No read-only local variables; `var` only means "infer the type" |

<!-- Add your own thoughts here: what surprised you, what you liked better or worse than in C#. -->

## Where this is going

The goal is to turn this into a web app that runs as a **live demo** on my own website:

- **Visitors** can try it without logging in. Each visitor gets their own sandbox with a few example todos, which disappears afterwards.
- **I** can log in and use it for real, with my own todos in a real database.
- **One login for all my demos.** The apps share one identity provider (Keycloak), so I log in once. Each app has its own database and uses my identity to find my data.

The stack is the same as in my other projects: Kotlin and Spring Boot for the API, PostgreSQL with Flyway for the database, and Angular for the frontend.

## Roadmap

- [x] Delete a todo
- [x] Edit a todo
- [x] Move the database code into its own `TodoRepository` class
- [x] Split the app into data, repository, menu and `main`
- [x] Organize the code into packages: `domain`, `persistence`, `cli`
- [x] PostgreSQL in Docker, with Flyway migrations
- [ ] An inbox: capture everything first, sort it later
- [ ] Process the inbox step by step, following the Getting Things Done flowchart (trash, someday/maybe, do it now, delegate, schedule, next action, project)
- [ ] Projects with todos and sub-projects, in up to three levels (the table is ready)
- [ ] Status: not started, in progress, waiting, someday, done
- [ ] A follow-up date for waiting todos, and who I am waiting for, highlighted when overdue
- [ ] Turn a todo into a project when it grows
- [ ] Comments on a todo
- [ ] Tags, also used for contexts such as `@pc` and `@phone`
- [ ] Tests
- [ ] REST API with Spring Boot and OpenAPI
- [ ] Angular frontend
- [ ] Login, and a demo mode for visitors
- [ ] Publish it on my website

## About me

Ørjan Sønvisen, full-stack developer with a background in C#/.NET and React/TypeScript.
[LinkedIn](https://www.linkedin.com/in/osonvisen/)
