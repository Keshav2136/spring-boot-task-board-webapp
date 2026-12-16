# Spring Boot Task Board Web App

A full web application with a browser UI, not just an API. Built with
Java 21, Spring Boot 3.3.5, Spring MVC, Thymeleaf server-rendered pages,
Spring Data JPA and an H2 file database for persistence.
No JavaScript framework and no external assets: open it in a browser and use it.

## What you get

- Dashboard at `/` with task counts (total, open, in progress, done, overdue) and the next tasks up
- Task list at `/tasks` with search, status filter and priority filter
- Create task form at `/tasks/new` with validation errors shown on the form
- Task detail page at `/tasks/{id}` with edit, mark done / reopen and delete
- Edit form at `/tasks/{id}/edit`
- Priority badges (LOW / MEDIUM / HIGH), due dates and overdue highlighting
- Tasks persist in a local H2 database file (`./data/`), so they survive restarts
- Seeded demo tasks on first run only, so the UI is not empty
- The same data as JSON at `/api/tasks` (GET, POST, PUT, DELETE), `/api/stats`, plus `/healthz`

## Run it

Prerequisites: JDK 21 and Maven 3.9+.

```bash
unzip spring-boot-task-board-webapp.zip
cd spring-boot-task-board-webapp
mvn test
mvn spring-boot:run
```

Then open http://127.0.0.1:8092/ in your browser.

To build a runnable jar instead:

```bash
mvn package
java -jar target/spring-boot-task-board-webapp-0.1.0.jar
```

Change the port in `src/main/resources/application.properties` (`server.port`).
Delete the `data/` folder to reset the database. To use PostgreSQL instead,
change the `spring.datasource.*` lines and add the PostgreSQL JDBC driver.

## Pages and endpoints

| Route | What it does |
| --- | --- |
| `GET /` | Dashboard |
| `GET /tasks?q=&status=&priority=` | Searchable, filterable task list |
| `GET /tasks/new`, `POST /tasks` | Create task form |
| `GET /tasks/{id}` | Task detail |
| `GET /tasks/{id}/edit`, `POST /tasks/{id}/edit` | Edit task form |
| `POST /tasks/{id}/toggle` | Mark done / reopen |
| `POST /tasks/{id}/delete` | Delete task |
| `GET/POST /api/tasks`, `GET/PUT/DELETE /api/tasks/{id}` | JSON API |
| `GET /api/stats`, `GET /healthz` | Stats and health check |

## Project structure

```
src/main/java/com/keshav/taskboard/
  TaskBoardApplication.java   entry point
  Task.java                   JPA entity, Priority and Status enums
  TaskRepository.java         Spring Data JPA repository
  TaskForm.java               form object with Bean Validation
  TaskService.java            business logic, seeding and stats
  TaskWebController.java      Spring MVC pages (the UI)
  TaskApiController.java      JSON API over the same store
  HealthController.java       /healthz
src/main/resources/
  templates/                  Thymeleaf pages (dashboard, list, detail, form)
  static/css/app.css          styling, no external assets
  application.properties      port 8092, bound to 127.0.0.1
src/test/java/com/keshav/taskboard/
  TaskBoardWebTest.java       MockMvc tests: pages render, form create, validation, API
  TaskServiceTest.java        store logic tests
```

## Honest limits

- H2 file database is fine for local use and demos. For production, point
  `spring.datasource.*` at PostgreSQL/MySQL and use migrations (Flyway/Liquibase)
  instead of Hibernate `ddl-auto=update`.
- Single user, no login or accounts. Add Spring Security before exposing
  this beyond localhost.
- Bound to 127.0.0.1 by default for local development.
