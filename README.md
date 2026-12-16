# Task Manager: Hexagonal Architecture, Explained Simply

A small **Task Management REST API** built with **Java 25**, **Spring Boot 4.1** and **H2**. Its real purpose is to teach one idea: **Hexagonal Architecture** (also called *Ports and Adapters*).

If you have never heard of it, start with "The big idea" below.

---

## Table of contents
1. [The big idea (in plain words)](#1-the-big-idea-in-plain-words)
   - [Theory: Hexagonal vs Layered architecture](#1b-theory-hexagonal-vs-layered-architecture)
2. [Key words you will see](#2-key-words-you-will-see)
3. [The one rule to remember](#3-the-one-rule-to-remember)
4. [Project layout](#4-project-layout)
5. [Every file, explained](#5-every-file-explained)
6. [Follow one request step by step](#6-follow-one-request-step-by-step)
7. [Why transactions look different here](#7-why-transactions-look-different-here)
8. [How to run it](#8-how-to-run-it)
9. [API reference and examples](#9-api-reference-and-examples)
10. [Running the tests](#10-running-the-tests)
11. [How to add a new feature](#11-how-to-add-a-new-feature)
12. [Common mistakes to avoid](#12-common-mistakes-to-avoid)
13. [FAQ](#13-faq)

---

## 1. The big idea (in plain words)

Think of a **laptop**.

- The laptop has a **core**: the CPU, memory and operating system. This is the part that does the real work.
- The laptop has **USB-C ports**. Ports are standard shapes of socket.
- You plug in **adapters**: a mouse, a monitor, a charger. Each one fits the port.

You can swap the monitor for a different one and the laptop's core does not change. The core doesn't know what brand of monitor you use. It only knows "there is a port".

Our application works the same way:

```
   Outside world                 THE CORE                  Outside world
 ┌───────────────┐        ┌──────────────────┐        ┌──────────────────┐
 │  REST API     │──────▶ │  Business rules  │ ─────▶ │  Database (H2)   │
 │  (adapter)    │  port  │  (domain)        │  port  │  (adapter)       │
 └───────────────┘        └──────────────────┘        └──────────────────┘
   "driving" side                                       "driven" side
```

- **Core (domain):** the business rules, such as "a task can't be completed twice". It is plain Java and knows nothing about Spring, databases or HTTP.
- **Ports:** Java interfaces. They describe *what* the core offers and *what* it needs.
- **Adapters:** classes that plug into the ports. One speaks HTTP, one speaks to the database.

**Why bother?**
- You could replace H2 with PostgreSQL, or REST with a message queue, without touching the business rules.
- You can test the business rules in milliseconds, with no database and no web server.
- The code is organised, so you always know where things go.

---

## 1b. Theory: Hexagonal vs Layered architecture

### Where Hexagonal Architecture comes from
Alistair Cockburn introduced it in 2005 (it is also called *Ports and Adapters*). The problem he wanted to fix was that business logic gets mixed up with the UI and the database. That makes the code hard to test and hard to change. The hexagon shape is only a drawing. It shows that an app can have *many* sides (REST, CLI, queue, database, email), and that none of them is special.

Related ideas you may hear: **Clean Architecture** (Uncle Bob) and **Onion Architecture** (Jeffrey Palermo). They are close cousins. All of them say "business rules in the middle, technology on the outside."

### What is Layered Architecture?
This is the style most of us learn first:

```
┌─────────────────────┐
│  Controller (Web)   │  ← handles HTTP
├─────────────────────┤
│  Service            │  ← business logic
├─────────────────────┤
│  Repository / DAO   │  ← talks to the database
├─────────────────────┤
│  Database           │
└─────────────────────┘
   Each layer calls the one BELOW it.
```

The dependency arrows all point **downward**. The Service depends on the Repository, and the Repository depends on the database technology (usually JPA entities).

### The key difference: which way do the arrows point?

```
LAYERED                              HEXAGONAL
Controller                           Controller ──▶ [Inbound Port]
    │                                                     │
    ▼                                                     ▼
 Service                                             DOMAIN (Service)
    │                                                     ▲
    ▼                                                     │
Repository ──▶ JPA / DB              Persistence Adapter ─┘ implements [Outbound Port]
```

- **Layered:** the business logic depends on the database layer. If the database changes, the business logic is affected.
- **Hexagonal:** the business logic depends on *nothing*. The database adapter depends on the business logic's interface. This is called **dependency inversion**.

### Side-by-side comparison

| Topic | Layered | Hexagonal |
|---|---|---|
| **Main idea** | Split by technical role | Split by inside (business) vs outside (technology) |
| **Dependency direction** | Top → bottom | Everything → inward to the domain |
| **Business logic depends on DB/framework?** | Usually yes (JPA entities, `@Service`, `@Transactional`) | No, the domain is plain Java |
| **Testing the business logic** | Often needs a DB or Spring context, or heavy mocking | Plain unit tests with simple mocks, very fast |
| **Swapping the database or framework** | Painful, changes ripple upward | Write a new adapter, the core is untouched |
| **Adding another entry point (CLI, queue)** | Often copy-paste or awkward | Add another inbound adapter that reuses the use cases |
| **Number of classes** | Fewer | More (ports, adapters, mappers) |
| **Learning curve** | Low, familiar to everyone | Medium, needs the mental model |
| **Speed to build a small CRUD** | Faster | Slower at first |
| **Risk of "business logic leaking"** | High, e.g. into controllers or entities | Low, the structure resists it |
| **Fits best** | Small apps, prototypes, simple CRUD | Complex domains, long-lived systems, many integrations |

### Where Hexagonal is better
1. **Testability.** The domain has no framework, so tests run in milliseconds and need no database.
2. **Replaceable technology.** Moving from H2 to PostgreSQL, or REST to Kafka, means writing a new adapter. The business rules stay the same.
3. **Protected business rules.** The core is isolated, so rules can't quietly leak into controllers or SQL.
4. **Many ways in and out.** REST, scheduled jobs and message listeners can all share the same use cases.
5. **Clear boundaries.** Teams know where every piece of code belongs, which helps big codebases and reviews.
6. **Deferred decisions.** You can build and test the core before you choose the database or framework.

### Where Layered is better
1. **Simplicity.** Fewer classes and less ceremony. A junior can be productive on day one.
2. **Speed for small apps.** For simple CRUD with almost no business rules, hexagonal is mostly extra typing.
3. **Familiarity.** Almost every developer and tutorial already uses it.
4. **Less mapping code.** Layered apps can pass one entity everywhere. Hexagonal needs mappers between web, domain and database models.
5. **Good enough when nothing changes.** If the technology will never change and the logic is trivial, the extra isolation buys you little.

### The honest downsides of Hexagonal
- **More boilerplate:** interfaces, commands, mappers. You write more to do the same thing.
- **Over-engineering risk:** applying it to a 3-endpoint CRUD app is like building a bridge to cross a puddle.
- **Mapping cost:** converting between three object types has a small runtime and maintenance cost.
- **Needs discipline:** nothing stops a developer from putting `@Entity` on the domain class except the team's habit (and tools like ArchUnit).

### The honest downsides of Layered
- **The database leaks upward.** JPA entities often end up in services and even controllers.
- **Tests get slow.** Testing a service often means starting Spring or a database.
- **The "Service" becomes a dumping ground.** Everything lands there, and it turns into a giant, tangled class.
- **Hard to change.** Switching persistence technology touches many layers.

### A simple way to decide

| Ask yourself | If yes → |
|---|---|
| Is this a short-lived prototype or a tiny CRUD? | Layered |
| Are there complex business rules that will keep growing? | Hexagonal |
| Might we change database, framework or add new entry points? | Hexagonal |
| Is the team new to the concept and the deadline is tight? | Layered (or start layered and evolve) |
| Do we need very fast, isolated tests of the rules? | Hexagonal |

**A practical tip:** you don't have to pick one forever. Many teams start layered and move to hexagonal when the business logic starts to grow. And you can use hexagonal ideas only where they pay off, such as the core of a complex module.

**This project** is intentionally "too much" architecture for a small task app. That's the point: it is a teaching example, so every concept is visible.

---

## 2. Key words you will see

| Word | Simple meaning | Example in this project |
|---|---|---|
| **Domain** | The business problem and its rules | `Task`, `TaskService` |
| **Model** | A class that represents a business thing | `Task` |
| **Port** | An interface, a "socket" | `CreateTaskUseCase`, `TaskRepositoryPort` |
| **Inbound port** (`port.in`) | Something the outside world *asks the core to do* | `CompleteTaskUseCase` |
| **Outbound port** (`port.out`) | Something the core *needs from the outside* | `TaskRepositoryPort` ("please save this") |
| **Adapter** | A class that plugs into a port | `TaskController`, `TaskPersistenceAdapter` |
| **Use case** | One thing a user can do | "Create a task", "Complete a task" |
| **Command** | A small object carrying the input for a use case | `CreateTaskCommand` |
| **DTO** | Data Transfer Object: a shape for sending data in or out | `CreateTaskRequest`, `TaskResponse` |
| **Entity** | A class mapped to a database table | `TaskJpaEntity` |
| **Mapper** | Code that converts one class into another | `TaskPersistenceMapper` |
| **Bean** | An object managed by Spring | `TransactionalTaskUseCases` |

---

## 3. The one rule to remember

> **Dependencies point inward, toward the domain. The domain depends on nothing.**

```
adapter.in.web ──▶ port.in ──▶ domain ◀── port.out ◀── adapter.out.persistence
   (outside)                    (center)                      (outside)
```

In practice:

| Package | May import from | May NOT import |
|---|---|---|
| `domain` | `port.*` and plain Java | Spring, JPA, Jakarta, any adapter |
| `port` | `domain.model` | adapters, Spring |
| `adapter.*` | `port`, `domain.model`, frameworks | other adapters |
| `config` | everything (it glues things together) | n/a |

**Check it yourself:** this command should print nothing.
```bash
grep -rE "springframework|jakarta" src/main/java/com/example/taskmanager/domain
```

### Why do the domain and the database both "know" about a Task but in different classes?

The database cares about columns, IDs and annotations such as `@Entity`. The business doesn't. We keep **three separate classes** so a change in one place doesn't break the others:

| Layer | Class | Purpose |
|---|---|---|
| Web | `TaskResponse` (record) | What the JSON looks like |
| Domain | `Task` | The real business object |
| Database | `TaskJpaEntity` | How it is stored |

It feels like extra typing at first. The benefit is that changing a database column never changes your public API by accident.

---

## 4. Project layout

```
pom.xml                          Maven build file (Java 25, Spring Boot 4.1.3)
src/main/resources/
└── application.yml              App settings (H2 database, port 8080)

src/main/java/com/example/taskmanager/
├── TaskManagerApplication.java  Starts the app
│
├── domain/                      THE CORE: no Spring allowed
│   ├── model/
│   │   ├── Task.java
│   │   ├── TaskStatus.java
│   │   └── TaskNotFoundException.java
│   └── service/
│       └── TaskService.java     The business logic
│
├── port/                        THE SOCKETS (interfaces only)
│   ├── in/
│   │   ├── CreateTaskUseCase.java
│   │   ├── CompleteTaskUseCase.java
│   │   ├── GetTaskUseCase.java
│   │   └── ListTasksUseCase.java
│   └── out/
│       └── TaskRepositoryPort.java
│
├── adapter/                     THE PLUGS
│   ├── in/web/                  HTTP / REST
│   │   ├── TaskController.java
│   │   ├── CreateTaskRequest.java
│   │   ├── TaskResponse.java
│   │   └── GlobalExceptionHandler.java
│   └── out/persistence/         Database
│       ├── TaskJpaEntity.java
│       ├── TaskJpaRepository.java
│       ├── TaskPersistenceMapper.java
│       └── TaskPersistenceAdapter.java
│
└── config/                      THE GLUE
    ├── BeanConfiguration.java
    └── TransactionalTaskUseCases.java

src/test/java/com/example/taskmanager/domain/service/
└── TaskServiceTest.java         Fast test, no Spring
```

---

## 5. Every file, explained

### Domain (the core)

**`Task.java`** is the heart of the app. It holds `id`, `title`, `description`, `status`, `createdAt` and `completedAt`.
- It is **immutable**: once created, it never changes. `complete()` returns a *new* `Task` with the status changed.
- It protects its own rules. The title can't be blank, and a completed task can't be completed again. If you break a rule, it throws an exception.

**`TaskStatus.java`** is an enum with two values: `OPEN` and `COMPLETED`.

**`TaskNotFoundException.java`** is thrown when you ask for a task that doesn't exist. It is plain Java, so the core never has to know about HTTP codes.

**`TaskService.java`** holds the use-case logic. It implements all four inbound ports and uses the outbound port to save and load. It never says "database" or "SQL". It just says `repository.save(task)`. It also takes a `Clock` so tests can control time.

### Ports (the interfaces)

| File | Direction | Meaning |
|---|---|---|
| `CreateTaskUseCase` | in | "Someone wants to create a task" (contains the `CreateTaskCommand` record) |
| `CompleteTaskUseCase` | in | "Someone wants to complete a task" |
| `GetTaskUseCase` | in | "Someone wants one task" |
| `ListTasksUseCase` | in | "Someone wants all tasks" |
| `TaskRepositoryPort` | out | "The core needs something that can `save`, `findById` and `findAll`" |

### Web adapter (`adapter.in.web`)

- **`TaskController`** receives HTTP requests, turns them into commands and calls an inbound port. It never contains business logic.
- **`CreateTaskRequest`** is a record describing the JSON body for creating a task. It has validation rules (`@NotBlank`, `@Size`).
- **`TaskResponse`** is a record describing the JSON we send back. It has a `from(Task)` method that does the mapping.
- **`GlobalExceptionHandler`** turns exceptions into proper HTTP answers:

| Exception | HTTP status |
|---|---|
| `TaskNotFoundException` | 404 Not Found |
| `IllegalStateException` (already completed) | 409 Conflict |
| `IllegalArgumentException` / validation failure | 400 Bad Request |

### Persistence adapter (`adapter.out.persistence`)

- **`TaskJpaEntity`** is the database version of a task (a row in the `tasks` table).
- **`TaskJpaRepository`** is a Spring Data interface that gives us `save`, `findById` and so on for free.
- **`TaskPersistenceMapper`** converts `Task` to `TaskJpaEntity` and back.
- **`TaskPersistenceAdapter`** implements `TaskRepositoryPort`. It translates the core's request ("save this `Task`") into JPA calls.

### Config (the glue)

- **`BeanConfiguration`** creates `TaskService` with `new` and hands it to Spring. This is why the domain needs no `@Service` annotation.
- **`TransactionalTaskUseCases`** wraps the service so every use case runs inside a database transaction (see section 7).

---

## 6. Follow one request step by step

Let's trace `POST /api/tasks/1/complete`.

```
  curl
    │
    ▼
 ① TaskController            (adapter.in.web)
    │  reads "1" from the URL, builds CompleteTaskCommand(1)
    ▼
 ② CompleteTaskUseCase       (port.in)  ← just an interface
    │  Spring supplies TransactionalTaskUseCases here
    ▼
 ③ TransactionalTaskUseCases (config)
    │  opens a transaction, then calls the real service
    ▼
 ④ TaskService               (domain.service)
    │  asks the repository for task 1
    ▼
 ⑤ TaskRepositoryPort        (port.out) ← just an interface
    ▼
 ⑥ TaskPersistenceAdapter    (adapter.out.persistence)
       converts, talks to H2 via JPA, converts back
```

Then the answer travels back up:

1. The adapter returns a domain `Task` to `TaskService`.
2. `TaskService` calls `task.complete(now)`, which returns a new, completed `Task`.
3. `TaskService` saves it through the port, and the transaction commits.
4. `TaskController` converts the `Task` to a `TaskResponse` and Spring writes it as JSON.

**What to notice:**
- `TaskController` never saw `TaskService`, only the interface.
- `TaskService` never saw JPA or H2, only `TaskRepositoryPort`.
- The only place that knows the whole picture is `config`.

---

## 7. Why transactions look different here

Normally in Spring you'd write `@Transactional` on the service. We **can't** here, because the domain must stay free of Spring annotations.

The solution is a **decorator**: a wrapper object with the same interface that adds behaviour around the real one.

```java
// simplified idea
public Task complete(CompleteTaskCommand c) {
    return transaction.execute(status -> realService.complete(c));
}
```

It works like this:
1. **Start** a transaction.
2. Run the **real** business logic.
3. **Commit** if it finished, or **roll back** if it threw an exception.

The domain never knows it happened. Queries (`get`, `listAll`) use a **read-only** transaction.

---

## 8. How to run it

### What you need
- **JDK 25 or newer** (the project is compiled for Java 25)
- **Maven 3.9+**
- Internet access the first time, to download dependencies

Check your Java version:
```bash
java -version
```
If it prints something older than 25, set `JAVA_HOME` to a newer JDK. Otherwise you will see `UnsupportedClassVersionError`.

### Start the app
```bash
mvn spring-boot:run
```
or build a jar and run it:
```bash
mvn clean package
java -jar target/task-manager-0.0.1-SNAPSHOT.jar
```

The app starts on **http://localhost:8080**.

### The database
It uses **H2 in memory**, so there is nothing to install. The data **disappears when you stop the app**. That is normal for this demo.

You can browse the data at http://localhost:8080/h2-console with:
- JDBC URL: `jdbc:h2:mem:taskdb`
- User: `sa`
- Password: *(empty)*

---

## 9. API reference and examples

| Method | URL | What it does | Success |
|---|---|---|---|
| `POST` | `/api/tasks` | Create a task | 201 Created |
| `GET` | `/api/tasks` | List all tasks | 200 OK |
| `GET` | `/api/tasks/{id}` | Get one task | 200 OK |
| `POST` | `/api/tasks/{id}/complete` | Mark as completed | 200 OK |

### Create a task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn hexagonal","description":"Ports and adapters"}'
```
Response:
```json
{
  "id": 1,
  "title": "Learn hexagonal",
  "description": "Ports and adapters",
  "status": "OPEN",
  "createdAt": "2026-12-16T00:24:56.030513Z",
  "completedAt": null
}
```

### Complete it
```bash
curl -X POST http://localhost:8080/api/tasks/1/complete
```
`status` becomes `COMPLETED` and `completedAt` is filled in.

### List all tasks
```bash
curl http://localhost:8080/api/tasks
```

### Errors you can try
| What you do | What you get |
|---|---|
| `GET /api/tasks/999` | **404** (task not found) |
| `POST /api/tasks` with `{"title":""}` | **400** (title is blank) |
| Complete the same task twice | **409** (already completed) |

---

## 10. Running the tests

```bash
mvn test
```

`TaskServiceTest` checks the business rules using **Mockito**. A *mock* is a fake stand-in for `TaskRepositoryPort`, so there is no database and no Spring. Nothing is started, so the test runs in milliseconds.

This is the payoff of hexagonal architecture. The business logic can be tested alone because it depends on an interface, not on a real database.

You may see a Mockito warning about a "Java agent loaded dynamically". It is harmless.

---

## 11. How to add a new feature

**Example: "delete a task".** Work from the inside out:

1. **Domain:** add any rules if needed (for example, you can't delete an open task) in `Task` or `TaskService`.
2. **Inbound port:** create `port/in/DeleteTaskUseCase.java` with a command record.
3. **Outbound port:** add `void deleteById(Long id)` to `TaskRepositoryPort`.
4. **Service:** make `TaskService` implement `DeleteTaskUseCase`.
5. **Persistence adapter:** implement `deleteById` in `TaskPersistenceAdapter`.
6. **Config:** add the new use case to `TransactionalTaskUseCases` so it is transactional.
7. **Web adapter:** add a `@DeleteMapping` to `TaskController`.
8. **Test:** write a unit test in `TaskServiceTest`.

Notice that the order is **core first, edges last**.

---

## 12. Common mistakes to avoid

| Mistake | Why it's bad | Do this instead |
|---|---|---|
| Putting `@Entity` on `Task` | The domain becomes tied to JPA | Keep `TaskJpaEntity` in the adapter |
| Putting `@Service` or `@Transactional` on `TaskService` | The domain now depends on Spring | Wire it in `config` |
| Returning `TaskJpaEntity` from the controller | Database changes break your API | Return `TaskResponse` |
| Using `TaskService` directly in the controller | Skips the port, breaks the rule | Inject the use-case interface |
| Business rules in the controller | Can't be reused or tested simply | Put them in `Task` or `TaskService` |
| One adapter calling another adapter | Adapters get tangled | Go through the core |

---

## 13. FAQ

**Isn't this too many classes for a simple app?**
Yes, for a tiny CRUD app it is more than you need. Hexagonal architecture pays off as the app grows, with more rules, more integrations and a longer life.

**Why are the adapters not `public`?**
They don't need to be. Nobody else should use them directly. Everyone goes through the ports. Package-private classes enforce this.

**Why are the commands records?**
Records are short, immutable data holders, which is ideal for "just carry this data".

**Can I swap H2 for PostgreSQL?**
Yes. Add the PostgreSQL driver and change `application.yml`. The domain and the ports don't change at all.

**Can I add a second way in, like a CLI or Kafka listener?**
Yes. Write a new inbound adapter that calls the same use-case interfaces. The business logic is reused unchanged.

**Where do I put validation?**
There are two kinds. *Format* checks (is the JSON well-formed, is the field present) belong in the web adapter. *Business* rules (can't complete twice) belong in the domain.

---

Authored by Tushar
