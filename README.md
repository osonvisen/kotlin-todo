# Kotlin Todo

A todo app with a **REST API** written in **Kotlin** and **Spring Boot**, with the todos stored in **PostgreSQL**.

> **🚧 Work in progress.** This is a learning project. I work with C#/.NET and use it to learn Kotlin and the Spring stack step by step. It started as a command-line program with a list in memory, and is on its way to becoming a web app with an Angular frontend.

## What it does

The API lets you list, add, edit, change the status of and delete todos.

A todo has one of four statuses:

| Status | Meaning | In Norwegian |
|---|---|---|
| `NOT_STARTED` | Not started | Ikke startet |
| `IN_PROGRESS` | In progress | Påbegynt |
| `SOMEDAY` | Someday/maybe | En gang kanskje |
| `DONE` | Done | Ferdig |

### Endpoints

| Method | Path | What it does | Answers |
|---|---|---|---|
| `GET` | `/api/todos` | Lists all todos, the ones that are not done first | `200 OK` |
| `POST` | `/api/todos` | Adds a todo | `201 Created`, or `400 Bad Request` if the title is empty |
| `PATCH` | `/api/todos/{id}` | Changes the title, the status, or both | `200 OK`, or `404 Not Found` |
| `DELETE` | `/api/todos/{id}` | Deletes a todo | `204 No Content`, or `404 Not Found` |

A todo looks like this:

```json
{ "title": "Learn Spring Boot", "status": "IN_PROGRESS", "id": 17 }
```

## Getting started

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 25 |
| Docker | Recent version with Docker Compose |
| IntelliJ IDEA | Recommended, but not required |

You do not need to install Gradle or PostgreSQL. The backend uses the Gradle Wrapper, and the database runs in Docker.

### 1. Start the database

From the project folder:

```bash
docker compose up -d
```

This starts PostgreSQL 18 on `localhost:5433`, with the database `todo`. The port is 5433 rather than the usual 5432, so it can run next to my other projects' databases.

### 2. Start the backend

```bash
cd backend
./gradlew bootRun
```

In IntelliJ, open the `backend` folder as a project and run `TodoApplication.kt`.

The API runs on **http://localhost:8090**. On startup, **Flyway** runs the database migrations that have not been run before.

### 3. Try it

Open http://localhost:8090/api/todos in a browser, or use `curl`:

```bash
# Add a todo
curl -i -X POST http://localhost:8090/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot"}'

# Change its status (use the id you got back)
curl -i -X PATCH http://localhost:8090/api/todos/17 \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}'

# Change its title
curl -i -X PATCH http://localhost:8090/api/todos/17 \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Spring Boot properly"}'

# Delete it
curl -i -X DELETE http://localhost:8090/api/todos/17
```

### Stop or reset the database

```bash
docker compose down        # stops the database, keeps the todos
docker compose down -v     # stops the database and deletes all todos
```

## How it is built

```
kotlin-todo/
├── backend/               # Spring Boot API (Kotlin, Gradle)
├── docker-compose.yaml    # PostgreSQL for local development
└── README.md
```

An Angular frontend will come in `frontend/`, next to `backend/`.

The backend is split into packages, each with one responsibility:

```
backend/src/main/kotlin/no/sonvisen/todo/
├── domain/
│   ├── Todo.kt                   # One todo
│   ├── TodoStatus.kt             # The statuses a todo can have
│   └── Project.kt                # One project (not in the API yet)
├── persistence/
│   └── TodoRepository.kt         # Reading and saving todos
├── web/
│   ├── TodoController.kt         # The endpoints
│   ├── CreateTodoRequest.kt      # What a client sends to add a todo
│   └── UpdateTodoRequest.kt      # What a client sends to change a todo
└── TodoApplication.kt            # Starts Spring Boot
```

The packages follow the direction of the dependencies: `web` uses `persistence`, and both use `domain`. The `domain` package does not know about HTTP.

| File | Part | What it does |
|---|---|---|
| `domain/Todo.kt` | `data class Todo` | One todo: a title, a status, and its id from the database |
| `domain/TodoStatus.kt` | `enum class TodoStatus` | `NOT_STARTED`, `IN_PROGRESS`, `SOMEDAY` and `DONE` |
| `persistence/TodoRepository.kt` | `interface TodoRepository` | Spring Data JDBC writes the class. `save`, `findByIdOrNull`, `existsById` and `deleteById` come for free |
| | `findAllSorted()` | All todos, not-done first, with the SQL written in `@Query` |
| `web/TodoController.kt` | `findAll()` | `GET /api/todos` |
| | `create()` | `POST /api/todos` |
| | `update()` | `PATCH /api/todos/{id}` |
| | `delete()` | `DELETE /api/todos/{id}` |
| `web/CreateTodoRequest.kt` | `data class CreateTodoRequest` | A title that must not be blank |
| `web/UpdateTodoRequest.kt` | `data class UpdateTodoRequest` | An optional title and an optional status |

Spring creates the repository and passes it to the controller's constructor. Nothing is registered by hand.

### Design decision: from a command-line app to an API

The app started as a menu in the terminal. The menu talked to a repository with hand-written JDBC code, and the repository to the database.

When the API came, the menu was retired instead of being kept next to it, so that every new feature is built in one place. The domain (`Todo`, `TodoStatus`, `Project`) and the migrations moved into the backend unchanged. That was possible because the code was already split into `domain`, `persistence` and the user interface.

The menu's code is still in the Git history.

### Design decision: Spring Data JDBC

The repositories use **Spring Data JDBC**. The repository is an interface, and Spring writes the class:

```kotlin
interface TodoRepository : ListCrudRepository<Todo, Int> {
    @Query("SELECT * FROM todo ORDER BY status = 'DONE', id")
    fun findAllSorted(): List<Todo>
}
```

- The common operations (`save`, `findById`, `deleteById` …) come for free.
- Special queries are written as SQL in `@Query`, so I still see exactly what runs.
- Unlike JPA/Hibernate, there is no lazy loading and no hidden cache. One `save` is one SQL statement.

`Todo` has two annotations, `@Table("todo")` and `@Id`, so Spring knows where it is stored. The status is stored as its name (`"DONE"`) and read back as the enum.

### Design decision: request classes and validation

The API does not take a `Todo` from the client. It takes `CreateTodoRequest` and `UpdateTodoRequest`, which only contain what a client is allowed to send. A client cannot choose the id, and cannot set a status when it adds a todo.

The rules are annotations: `@NotBlank` on the title when adding, and `@Size(min = 1)` when changing it. `@Valid` in the controller makes Spring check them, and answer `400 Bad Request` before anything is saved.

`PATCH` is a partial update. Only the fields that are sent are changed:

```kotlin
val updated = todo.copy(
    title = request.title?.trim() ?: todo.title,
    status = request.status ?: todo.status,
)
```

### Design decision: the database decides the order

`findAllSorted()` sorts in SQL with `ORDER BY status = 'DONE', id`, so the todos that are not done come first. `status = 'DONE'` is `false` or `true`, and `false` comes first. Sorting by `status` alone would sort the statuses alphabetically, with `DONE` first.

The API does not remember anything between requests. Each request reads fresh data from the database, so every client sees the same list in the same order. After a change, the API answers with the changed todo, so a client can update its own list without asking for the whole list again.

### Design decision: from SQLite to PostgreSQL

The app started out with SQLite, a database in a single file. It moved to PostgreSQL before any new features were added:

- **Real types.** PostgreSQL has `boolean` and date types, and the coming features (follow-up dates, a calendar, when something was captured) need dates.
- **Migrations from the start.** The first change after the move (`done` became `status`) was a real migration of existing data.
- **The target.** The web version will run on PostgreSQL, with many users at the same time and a sandbox per visitor.

### The database and migrations

The tables are created by **Flyway** from SQL files in `backend/src/main/resources/db/migration/`. Each file is a *migration*, and its name gives its version: `V1__create_tables.sql` is version 1. Spring Boot runs Flyway on startup.

Flyway keeps a table of its own, `flyway_schema_history`, with every migration it has run, and only runs the new ones. A migration that has been run is never changed. A change to the database is always a new file (`V3__...`), so every database ends up the same, whether it is new or has been in use for a year.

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

`V2__replace_done_with_status.sql` was the first migration that changed data that was already there. It turned the `done` column into a `status`, without losing a single todo:

```sql
alter table todo
    add column status text not null default 'NOT_STARTED'
        check (status in ('NOT_STARTED', 'IN_PROGRESS', 'SOMEDAY', 'DONE'));

update todo set status = 'DONE' where done;

alter table todo drop column done;
```

1. Add the new column. The default gives every existing row a value, so `not null` holds.
2. Move the data: every todo that was done becomes `DONE`.
3. Remove the old column.

Flyway runs each migration in a transaction, so if one step fails, nothing is changed.

The status is stored as `text` with a `check`, not as a PostgreSQL `enum` type, because new values are easy to add later. `WAITING` is not there yet: a waiting todo must have a follow-up date, and that column comes in the same migration as `WAITING`.

### Design decision: projects in up to three levels

The `project` table is ready, but projects are not in the API yet. A project can contain todos and sub-projects, down to three levels:

```
Moving                    (level 1)
  [ ] Book a moving van
  Packing                 (level 2)
    [ ] Pack the kitchen
    Kitchen               (level 3)
      [ ] Pack the glasses
```

- **The database enforces the limit.** `CHECK (level BETWEEN 1 AND 3)` makes it impossible to store a fourth level, even if the code has a bug.
- **Deleting a project deletes everything in it.** `ON DELETE CASCADE` removes the sub-projects, and their sub-projects, in one `DELETE`.
- **A project can only move to a new parent on the same level as the old one.** Then its own level does not change, and neither do the levels below it. It also makes it impossible to move a project into one of its own sub-projects.
- **Todos can move freely** between projects, or be on their own (no project).

## What I learned

How the Kotlin and Spring in this project compare to what I know from C# and ASP.NET Core:

| Kotlin / Spring | C# / .NET |
|---|---|
| `data class Todo(val title: String, val status: TodoStatus = TodoStatus.NOT_STARTED)` | `record Todo(string Title, TodoStatus Status = TodoStatus.NotStarted)` |
| `data class` vs. `class` | `record` vs. `class`: compared by content or by reference |
| `val` (cannot change) / `var` (can change) | No read-only local variables; `var` only means "infer the type" |
| `todo.copy(title = newTitle)` | `todo with { Title = newTitle }` |
| `request.title ?: todo.title` | `request.Title ?? todo.Title` |
| `Int?` and `checkNotNull(x)` | `int?` and `x ?? throw ...` |
| `when (todo.status) { TodoStatus.DONE -> ... }`, with no `else` when every value is covered | `switch` expression over an enum (C# still wants a `_` case) |
| `TodoStatus.entries` | `Enum.GetValues<TodoStatus>()` |
| `TodoStatus.valueOf("DONE")` / `status.name` | `Enum.Parse<TodoStatus>("DONE")` / `status.ToString()` |
| `list.forEachIndexed { index, item -> ... }` | `foreach (var (index, item) in list.Index())` (.NET 9) |
| `"$checkbox ${todo.title}"` | `$"{checkbox} {todo.Title}"` |
| `"42".toIntOrNull()` | `int.TryParse("42", out var number)` |
| `package no.sonvisen.todo.domain` / `import ...` | `namespace` / `using` |
| `class TodoController(private val repository: TodoRepository)` | Constructor injection with a primary constructor |
| `.use { }` | `using` |
| JDBC: `prepareStatement`, `executeQuery`, `executeUpdate` | ADO.NET: `SqlCommand`, `ExecuteReader`, `ExecuteNonQuery` |
| `@RestController` + `@RequestMapping("/api/todos")` | `[ApiController]` + `[Route("api/todos")]` |
| `@GetMapping`, `@PostMapping`, `@PatchMapping`, `@DeleteMapping` | `[HttpGet]`, `[HttpPost]`, `[HttpPatch]`, `[HttpDelete]` |
| `@PathVariable id: Int` / `@RequestBody request: ...` | `int id` from the route / `[FromBody]` |
| `@Valid` + `@field:NotBlank` | Model validation with `[Required]` |
| `throw ResponseStatusException(HttpStatus.NOT_FOUND)` | `return NotFound()` |
| `@ResponseStatus(HttpStatus.CREATED)` | `return Created(...)` |
| `ListCrudRepository<Todo, Int>` (Spring Data JDBC) | `DbSet<Todo>` in EF Core |
| `application.yaml` | `appsettings.json` |
| Flyway with hand-written SQL migrations | EF Core migrations, but written by hand, or DbUp |

<!-- Add your own thoughts here: what surprised you, what you liked better or worse than in C#. -->

## Where this is going

The goal is a web app that runs as a **live demo** on my own website:

- **Visitors** can try it without logging in. Each visitor gets their own sandbox with a few example todos, which disappears afterwards.
- **I** can log in and use it for real, with my own todos in a real database.
- **One login for all my demos.** The apps share one identity provider (Keycloak), so I log in once. Each app has its own database and uses my identity to find my data.

The app follows **Getting Things Done**: an inbox where everything is captured first, and a step-by-step way to sort it into todos, projects, things to wait for, and things for someday.

The stack is the same as in my other projects: Kotlin and Spring Boot for the API, PostgreSQL with Flyway for the database, and Angular for the frontend.

## Roadmap

- [x] A command-line app: list, add, edit, complete and delete todos
- [x] Split the code into `domain`, `persistence` and the user interface
- [x] PostgreSQL in Docker, with Flyway migrations
- [x] Status: not started, in progress, someday, done
- [x] REST API with Spring Boot and Spring Data JDBC (the command-line app is retired)
- [ ] OpenAPI documentation, and a generated client for the frontend
- [ ] Angular frontend
- [ ] Tests
- [ ] An inbox: capture everything first, sort it later
- [ ] Process the inbox step by step, following the Getting Things Done flowchart (trash, someday/maybe, do it now, delegate, schedule, next action, project)
- [ ] Projects with todos and sub-projects, in up to three levels (the table is ready)
- [ ] The status *waiting*, with who I am waiting for and a follow-up date, highlighted when overdue
- [ ] Turn a todo into a project when it grows
- [ ] Comments on a todo
- [ ] Tags, also used for contexts such as `@pc` and `@phone`
- [ ] Quick syntax when capturing: `Call Pål @phone #work +Moving` sets the context, a tag and the project from the text
- [ ] Login, and a demo mode for visitors
- [ ] Install the app on a phone (PWA), with push reminders: empty the inbox, the weekly review, and follow-ups that are due
- [ ] Publish it on my website

## About me

Ørjan Sønvisen, full-stack developer with a background in C#/.NET and React/TypeScript.
[LinkedIn](https://www.linkedin.com/in/osonvisen/)
