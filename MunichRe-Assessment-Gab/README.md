# Task Management API

It has basic CRUD endpoints and one extra endpoint that builds an execution plan based on due dates and estimated task duration.

Uses Java 17, Spring Boot and an in-memory H2 database.

## Running it

From the project folder:

```bash
mvn spring-boot:run
```

The app should start on:

```text
http://localhost:8080
```

You can also open the H2 console here:

```text
http://localhost:8080/h2-console
```

Use these values to connect:

```text
JDBC URL: jdbc:h2:mem:tasksdb
User: sa
Password: 
```

## Tests

```bash
mvn test
```

## Available endpoints

```text
POST   /api/tasks
GET    /api/tasks
GET    /api/tasks/{id}
PUT    /api/tasks/{id}
PATCH  /api/tasks/{id}
DELETE /api/tasks/{id}

GET    /api/tasks/execution-plan?availableMinutes=120
```

## Creating a task

Example request body:

```json
{
  "title": "Write README",
  "description": "Document how to run the API",
  "status": "TODO",
  "dueDate": "2026-07-01",
  "estimatedDurationMinutes": 45
}
```

The possible status values are:

```text
TODO
IN_PROGRESS
DONE
```

When creating a task, `status` is optional. If it is not included, it defaults to `TODO`.

Title is mandatory.

Description, Due date, and Estimated Duration are optional as some conditions during task creation might make these null.

## Updating tasks

`PUT` is used to replace the task details. For a PUT request, `title` and `status` are required.

other field are optional but will be replaced by null value if not specified as `PUT` is used to replace task details as a whole.

`PATCH` can be used when only changing one or two fields. For example:

```json
{
  "status": "IN_PROGRESS"
}
```

This changes the status but leaves the other fields as they are.

One limitation with the PATCH endpoint is that `null` is treated as a field not being provided. So it cannot currently be used to clear something like `description` or `dueDate`.

## Execution plan

Example:

```text
GET /api/tasks/execution-plan?availableMinutes=120
```

The execution plan only includes tasks that:

* are not `DONE`
* have a due date
* have an estimated duration

Tasks are sorted by:

1. earliest due date
2. shortest estimated duration
3. creation time

The app then goes through the sorted tasks and adds a task to the plan only if it fits in the available time.

This is a simple greedy approach I designed moreover it does not always find the most optimal combination of tasks.

For example, it might choose an earlier due task that takes 50 minutes instead of two later tasks that take 30 minutes each, even if there are 60 minutes available.

## Notes

* Tasks can be created without a due date or estimated duration. They just will not appear in the execution plan.
* The data is stored in memory, so it is removed when the application stops.
* For a real production application, I would use a persistent database and database migrations.
* `status` is one of `TODO`, `IN_PROGRESS`, or `DONE`. only `TODO` tasks will be part of execution plan.
* The greedy strategy is intentionally simple and explainable. it does not guarantee the maximum possible total duration or value (that would be a different optimization problem).
* Took the liberty to decide Title is mandatory as there should be no unnamed task in theory.
* Status is considered mandatory in a sense that if you have not added any status as part of record creation, it automatically goes into TODO.
* Instead of choosing between PUT or PATCH to edit, I created both for a full edit and partial edit.
