# Kotlin Todo

A todo app built around **Getting Things Done**, with a **Kotlin** and **Spring Boot** API, an **Angular** frontend with **Angular Material**, and the data in **PostgreSQL**.

> **🚧 Work in progress.** This is a learning project. I work with C#/.NET and use it to learn Kotlin, Spring Boot and Angular step by step. It started as a command-line program with a list in memory. Now it has an inbox for capturing thoughts, a way to process the inbox one item at a time, and a list of next actions. [docs/WORKFLOW.md](docs/WORKFLOW.md) describes where it is going.

## What it does

The app follows the first steps of Getting Things Done:

1. **Capture.** Type a thought and press Enter. It lands in the **inbox**, and nothing else is asked.
2. **Clarify.** Process the inbox, **one item at a time**. Either go through all of it, oldest first, or tap a single item.
3. **Organize.** Each item gets a decision:

```
Does it need an action?
├─ No  → delete it
└─ Yes → Less than two minutes?
         ├─ Yes → do it now (with a two-minute countdown), and it is saved as done
         └─ No  → What is the next concrete action?  → it becomes a next action
```

The **Next actions** page shows the todos, grouped by the project at the start of the title (`Teaching: …`) and filtered by status. Tap one to change its title or status, move it to *Someday/maybe*, or mark it as **waiting for** someone, with a follow-up date. The **Waiting for** page lists those, with the ones that are due marked.

A todo has one of four statuses:

| Status | Meaning | In Norwegian |
|---|---|---|
| `NOT_STARTED` | Not started | Ikke startet |
| `IN_PROGRESS` | In progress | Påbegynt |
| `SOMEDAY` | Someday/maybe | En gang kanskje |
| `DONE` | Done | Ferdig |

The user interface is in Norwegian.

## Getting started

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 25 |
| Node.js | 24 (with npm 11) |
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

The API runs on **http://localhost:8090**. On startup, **Flyway** runs the database migrations that have not been run before. The API is described with OpenAPI, and can be tried in Swagger UI at http://localhost:8090/swagger-ui.html.

### 3. Start the frontend

In a new terminal:

```bash
cd frontend
npm install
npm start
```

Open **http://localhost:4200**. The Angular development server sends every request to `/api` on to the backend (see `frontend/proxy.conf.json`).

### Stop or reset the database

```bash
docker compose down        # stops the database, keeps the data
docker compose down -v     # stops the database and deletes all data
```

### Running the tests

```bash
cd backend
./gradlew test
```

Docker must be running. The tests start their own PostgreSQL 18 in a throwaway container (with Testcontainers) and never touch the local database on port 5433, so they can run while the app is running. They call the API over HTTP the way a client does, and check both the response and what ends up in the database.

## The API

### Inbox

| Method | Path | What it does | Answers |
|---|---|---|---|
| `GET` | `/api/inbox` | Lists the inbox, oldest first | `200 OK` |
| `POST` | `/api/inbox` | Captures a thought | `201 Created`, or `400` if the title is empty |
| `POST` | `/api/inbox/{id}/done` | Done in less than two minutes: becomes a done todo | `200 OK` with the todo, or `404` |
| `POST` | `/api/inbox/{id}/next-action` | Becomes a next action, with a concrete title | `200 OK` with the todo, or `404` |
| `DELETE` | `/api/inbox/{id}` | Needs no action: deleted | `204 No Content`, or `404` |

### Todos

| Method | Path | What it does | Answers |
|---|---|---|---|
| `GET` | `/api/todos` | Lists the todos, the ones that are not done first | `200 OK` |
| `POST` | `/api/todos` | Adds a todo | `201 Created`, or `400` |
| `PATCH` | `/api/todos/{id}` | Changes the title, the status, or both | `200 OK`, or `404` |
| `DELETE` | `/api/todos/{id}` | Deletes a todo | `204 No Content`, or `404` |

Examples:

```bash
# Capture a thought
curl -i -X POST http://localhost:8090/api/inbox \
  -H "Content-Type: application/json" \
  -d '{"title":"Call Pål"}'

# Make it a next action, with a more concrete title (use the id you got back)
curl -i -X POST http://localhost:8090/api/inbox/1/next-action \
  -H "Content-Type: application/json" \
  -d '{"title":"Call Pål about the answer from Per"}'
```

## How it is built

```
kotlin-todo/
├── backend/               # Spring Boot API (Kotlin, Gradle)
├── frontend/              # Angular app
├── docs/WORKFLOW.md       # The Getting Things Done workflow the app is built around
├── docker-compose.yaml    # PostgreSQL for local development
└── README.md
```

### Backend

```
backend/src/main/kotlin/no/sonvisen/todo/
├── domain/
│   ├── InboxItem.kt              # A captured thought, not yet clarified
│   ├── Todo.kt                   # One todo
│   ├── TodoStatus.kt             # The statuses a todo can have
│   └── Project.kt                # One project (not in the API yet)
├── application/
│   └── InboxProcessor.kt         # The decisions made while processing the inbox
├── persistence/
│   ├── InboxRepository.kt
│   └── TodoRepository.kt
├── web/
│   ├── InboxController.kt        # /api/inbox
│   ├── TodoController.kt         # /api/todos
│   ├── ErrorHandler.kt           # Turns errors from the application layer into HTTP status codes
│   └── *Request.kt               # What a client is allowed to send
└── TodoApplication.kt            # Starts Spring Boot
```

The dependencies point inwards: `web` → `application` → `persistence` → `domain`. The `domain` package does not know about HTTP, and `application` does not know about HTTP either.

### Frontend

```
frontend/src/app/
├── core/api/generated/           # The API client, generated from the OpenAPI description
├── pages/
│   ├── inbox/                    # /inbox: capture, and the inbox
│   ├── process/                  # /inbox/process: one item at a time
│   └── next-actions/             # /next: the todos
├── app.routes.ts                 # The addresses of the pages
└── app.ts                        # The shell: the menu and the current page
```

### Design decision: the inbox is its own table

An inbox item is a raw thought, not a todo. «Birthday present for mum?» can become a todo, a project or nothing at all. Keeping the inbox in its own table (`inbox_item`) keeps the todo list clean, and lets the rules for todos stay strict.

Processing an item turns it into something else and removes it from the inbox. An inbox item is never edited or ticked off in the inbox itself.

### Design decision: processing in one transaction

Making an inbox item a todo does two things: it saves a todo, and it deletes the inbox item. Both must happen, or neither. Otherwise the thought could end up in both places, or be lost.

That rule lives in `InboxProcessor`, an `@Service` in the `application` package:

```kotlin
@Transactional
fun makeNextAction(id: Int, title: String): Todo = turnIntoTodo(id, TodoStatus.NOT_STARTED, title)
```

`@Transactional` runs everything in the function in one database transaction. It does not belong in the controller, which only translates HTTP, nor in a repository, since it uses two of them.

When an item is not found, `InboxProcessor` throws `InboxItemNotFoundException`. `ErrorHandler`, an `@RestControllerAdvice`, turns it into `404 Not Found`.

### Design decision: a generated API client

The frontend does not have hand-written HTTP calls or types. The backend describes itself with OpenAPI (springdoc), a copy of the description is kept in `frontend/openapi/todo-api.json`, and `npm run generate:api` generates Angular services and TypeScript types from it.

When the backend changes, the client is generated again, and TypeScript points out every place in the frontend that no longer fits. A few things in the backend make the client better:

- **`produces = [MediaType.APPLICATION_JSON_VALUE]`** on the controllers. Without it, the description says the API can answer with anything, and the client reads the answers as raw data instead of JSON.
- **Unique function names** in the controllers (`listTodos`, `listInbox`, `deleteTodo` …). They become the names in the client. Two functions with the same name in different controllers get `_1` added to one of them, seemingly at random.
- **`@Schema(enumAsRef = true)`** on `TodoStatus`, so the client gets one `TodoStatus` enum instead of a copy in every type that uses it.

### Design decision: Spring Data JDBC

The repositories use **Spring Data JDBC**. A repository is an interface, and Spring writes the class:

```kotlin
interface InboxRepository : ListCrudRepository<InboxItem, Int> {
    fun findAllByOrderByCapturedAtAsc(): List<InboxItem>
}
```

- The common operations (`save`, `findById`, `deleteById` …) come for free.
- Simple queries come from the function's name: `findAllByOrderByCapturedAtAsc` becomes `SELECT * FROM inbox_item ORDER BY captured_at ASC`.
- Special queries are written as SQL in `@Query`, like the sorting of todos.
- Unlike JPA/Hibernate, there is no lazy loading and no hidden cache. One `save` is one SQL statement.

### Design decision: the database decides the order

Todos are sorted in SQL with `ORDER BY status = 'DONE', id`, so the ones that are not done come first. `status = 'DONE'` is `false` or `true`, and `false` comes first.

The API does not remember anything between requests. Each request reads fresh data from the database, so every client sees the same list in the same order.

### Design decision: from a command-line app to a web app

The app started as a menu in the terminal, with hand-written JDBC code and SQLite. It moved to PostgreSQL first, then to a Spring Boot API, and the menu was retired so that every feature is built in one place. The domain and the migrations moved into the backend unchanged, because the code was already split into `domain`, `persistence` and the user interface. The menu's code is still in the Git history.

### The database and migrations

The tables are created by **Flyway** from SQL files in `backend/src/main/resources/db/migration/`. Each file is a *migration*, and its name gives its version. Flyway keeps a table of its own, `flyway_schema_history`, with every migration it has run, and only runs the new ones. A migration that has been run is never changed.

| Migration | What it does |
|---|---|
| `V1__create_tables.sql` | Creates `project` and `todo` |
| `V2__replace_done_with_status.sql` | Turns the `done` column into a `status`, without losing a todo |
| `V3__create_inbox.sql` | Creates `inbox_item` |

`V2` was the first migration that changed data that was already there:

```sql
alter table todo
    add column status text not null default 'NOT_STARTED'
        check (status in ('NOT_STARTED', 'IN_PROGRESS', 'SOMEDAY', 'DONE'));

update todo set status = 'DONE' where done;

alter table todo drop column done;
```

The status is stored as `text` with a `check`, not as a PostgreSQL `enum` type, because new values are easy to add later. Flyway runs each migration in a transaction, so if one step fails, nothing is changed.

Times are stored as `timestamptz` and handled as `java.time.Instant` in Kotlin, always in UTC. The frontend shows them in the user's time zone.

### Design decision: projects in up to three levels

The `project` table is ready, but projects are not in the API yet. A project can contain todos and sub-projects, down to three levels. The database enforces the limit with `CHECK (level BETWEEN 1 AND 3)`, and deleting a project deletes everything in it (`ON DELETE CASCADE`). A project can only move to a new parent on the same level as the old one, so the levels below it never change.

## What I learned

### Kotlin and Spring, compared with C# and ASP.NET Core

| Kotlin / Spring | C# / .NET |
|---|---|
| `data class Todo(val title: String, val status: TodoStatus = TodoStatus.NOT_STARTED)` | `record Todo(string Title, TodoStatus Status = TodoStatus.NotStarted)` |
| `data class` vs. `class` | `record` vs. `class`: compared by content or by reference |
| `val` (cannot change) / `var` (can change) | No read-only local variables; `var` only means "infer the type" |
| `todo.copy(title = newTitle)` | `todo with { Title = newTitle }` |
| `request.title ?: todo.title` | `request.Title ?? todo.Title` |
| `when (status) { TodoStatus.DONE -> ... }`, with no `else` when every value is covered | `switch` expression over an enum |
| `TodoStatus.valueOf("DONE")` / `status.name` | `Enum.Parse<TodoStatus>("DONE")` / `status.ToString()` |
| `package` / `import` | `namespace` / `using` |
| `java.time.Instant` | `DateTimeOffset` in UTC |
| `/** ... */` (KDoc) | `/// <summary>` |
| `@RestController` + `@RequestMapping("/api/todos")` | `[ApiController]` + `[Route("api/todos")]` |
| `@GetMapping`, `@PostMapping`, `@PatchMapping`, `@DeleteMapping` | `[HttpGet]`, `[HttpPost]`, `[HttpPatch]`, `[HttpDelete]` |
| `@PathVariable id: Int` / `@RequestBody request: ...` | `int id` from the route / `[FromBody]` |
| `@Valid` + `@field:NotBlank` | Model validation with `[Required]` |
| `@Service` + constructor injection | A service registered in `Program.cs` |
| `@Transactional` | `TransactionScope`, or one `SaveChanges()` |
| `@RestControllerAdvice` + `@ExceptionHandler` | An exception filter, or `UseExceptionHandler` |
| `ListCrudRepository<Todo, Int>` | `DbSet<Todo>` in EF Core |
| `findAllByOrderByCapturedAtAsc()` | `_db.InboxItems.OrderBy(x => x.CapturedAt).ToList()` |
| `application.yaml` | `appsettings.json` |
| springdoc / Swagger UI | Swashbuckle |
| Flyway with hand-written SQL migrations | EF Core migrations, but written by hand, or DbUp |

### Angular, compared with React

| Angular | React |
|---|---|
| `signal<Todo[]>([])` and `todos.set(...)` | `useState<Todo[]>([])` and `setTodos(...)` |
| `computed(() => ...)` | `useMemo(() => ..., [...])` |
| `inject(InboxControllerService)` | A hook or context that provides the service |
| `@for (todo of todos(); track todo.id)` | `todos.map(todo => <li key={todo.id}>…)` |
| `@if` / `@switch` | `{condition && …}` / a `switch` in JavaScript |
| `{{ todo.title }}` | `{todo.title}` |
| `(click)="remove(todo)"` | `onClick={() => remove(todo)}` |
| `[(ngModel)]="newTitle"` | `value={newTitle}` + `onChange={...}` |
| `routerLink="/inbox"` / `<router-outlet />` | `<Link to="/inbox">` / `<Outlet />` |
| An Observable and `.subscribe({ next: ... })` | A `Promise` and `.then(...)` |
| `styles.scss` and a `.scss` per component | Global CSS and CSS Modules |

<!-- Add your own thoughts here: what surprised you, what you liked better or worse than in C#. -->

## Where this is going

The goal is a web app that runs as a **live demo** on my own website:

- **Visitors** can try it without logging in. Each visitor gets their own sandbox with a few example todos, which disappears afterwards.
- **I** can log in and use it for real, with my own todos in a real database.
- **One login for all my demos.** The apps share one identity provider (Keycloak), so I log in once. Each app has its own database and uses my identity to find my data.

[docs/WORKFLOW.md](docs/WORKFLOW.md) describes the whole Getting Things Done workflow the app is built around.

## Roadmap

- [x] A command-line app: list, add, edit, complete and delete todos
- [x] Split the code into `domain`, `persistence` and the user interface
- [x] PostgreSQL in Docker, with Flyway migrations
- [x] Status: not started, in progress, someday, done
- [x] REST API with Spring Boot and Spring Data JDBC (the command-line app is retired)
- [x] OpenAPI documentation, and a generated client for the frontend
- [x] Angular frontend
- [x] An inbox: capture everything first, sort it later
- [x] Process the inbox one item at a time: delete, done in two minutes, or a concrete next action
- [x] Tests
- [x] A two-minute countdown while processing
- [x] A detail page for each next action: title, status, someday/maybe
- [x] Filter next actions by status, and group them by the project in the title
- [x] Waiting for: who, and a follow-up date, highlighted when due
- [x] Angular Material, and Norwegian dates
- [ ] The flowchart as a guide while processing
- [ ] A page for someday/maybe
- [ ] The rest of the flowchart while processing: someday/maybe, reference (the archive), delegate (waiting for), calendar, defer, recurrence
- [ ] Projects with todos and sub-projects, in up to three levels (the table is ready)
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
