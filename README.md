# School Management System

[![Tests](https://github.com/xcmc1990-design/school-management-system/actions/workflows/tests.yml/badge.svg)](https://github.com/xcmc1990-design/school-management-system/actions/workflows/tests.yml)

A Java web service for managing students, teachers, courses, enrollments and marks. Servlets on Apache Tomcat answer HTTP requests with JSON, and the data is stored in PostgreSQL through JDBC. It uses no frameworks: even the JSON reader and writer are plain Java.

![Overview page with the student ranking and places in courses](docs/overview.png)

*The screenshot uses sample data.*

## Features

- Manage everything on a web page that also works on phones, or through the JSON API
- Create, view, update and delete students, teachers, courses and marks
- Enroll students in courses with a limited number of places
- Calculate weighted averages: homework counts once, a test twice and an exam three times
- Show a student's report card and a ranking of all students
- Check every request and explain what to correct, with a suitable HTTP status
- Save all changes of a request together, or none of them if something fails
- Keep all data in PostgreSQL between runs
- Start with generated sample data, so everything can be tried at once

## Example

```http
POST /school/students
Content-Type: application/json

{"firstName": "Asha", "lastName": "Nur", "gradeLevel": 10}
```

```http
HTTP/1.1 201 Created

{"id": 11, "firstName": "Asha", "lastName": "Nur", "gradeLevel": 10}
```

## API

| Address | GET | POST | PUT | DELETE |
|---|---|---|---|---|
| `/students` | all students | create | | |
| `/students/{id}` | one student | | change | delete |
| `/reports/students/{id}` | report card | | | |
| `/reports/ranking` | student ranking | | | |

`/teachers`, `/courses` and `/marks` work in the same way as `/students`. `/enrollments` can be viewed, created and deleted, but not changed.

| Request | JSON fields |
|---|---|
| Student | `firstName`, `lastName`, `gradeLevel` (1-12) |
| Teacher | `firstName`, `lastName`, `subject` |
| Course | `title`, `teacherId`, `capacity` (1-100) |
| Enrollment | `studentId`, `courseId` |
| New mark | `enrollmentId`, `type` (`HOMEWORK`, `TEST`, `EXAM`), `score` (0-100) |
| Changed mark | `type`, `score` |

Errors look like `{"error": "Student with id 99 was not found"}`. The status is 400 for wrong data, 404 for an unknown id, 405 for an unsupported method, 409 for a broken school rule and 415 for data that is not JSON.

The [Postman collection](postman/School.postman_collection.json) contains ready requests with checks.

## School rules

- A student cannot join the same course twice or join a full course.
- A course's capacity cannot be lower than the number of enrolled students.
- A teacher who still has courses, or a course that still has students, cannot be deleted.
- Deleting a student also removes their enrollments and marks.

## Architecture

```mermaid
flowchart LR
    Client[Web page or Postman] --> Filters[Filters] --> Servlet --> Service
    Service --> Repository([Repository interface]) --> Jdbc[JdbcRepository] --> Postgres[(PostgreSQL)]
```

```text
src/main/java/school/
  web/            servlets, filters, request checks and JSON
  models/         entities, with Person as the parent of Student and Teacher
  repositories/   storage interface and its in-memory implementation
  jdbc/           PostgreSQL implementation of the same interface
  services/       school rules and calculations
  controllers/    console actions, kept from version 1
  console/        console menus, kept from version 1
  validation/     input limits shared by the web and the console
  data/           sample data generator
  exceptions/     errors shown to the user
src/main/webapp/  web page in plain HTML, CSS and JavaScript
  WEB-INF/web.xml addresses of the servlets
```

How the design follows SOLID:

- **Single responsibility:** servlets handle HTTP, services keep the rules and repositories store data.
- **Open/closed:** the web version was added as a new package, without changing the services.
- **Liskov substitution:** `Student` and `Teacher` describe themselves, so no type checks are needed.
- **Interface segregation:** `Repository` and `ConnectionSource` are small and separate.
- **Dependency inversion:** services depend on the `Repository` interface, so the storage can change without changing the school rules.

## Database

```mermaid
erDiagram
    TEACHERS ||--o{ COURSES : teaches
    STUDENTS ||--o{ ENROLLMENTS : has
    COURSES ||--o{ ENROLLMENTS : has
    ENROLLMENTS ||--o{ MARKS : receives
```

The tables are described in [`schema.sql`](src/main/resources/schema.sql). The program creates them at the first start. All queries use `PreparedStatement`, so text typed by the user is never executed as SQL.

## Run locally

You need JDK 17 or newer, Maven, PostgreSQL and **Tomcat 9**. Tomcat 10 and newer do not work, because they use `jakarta.servlet` instead of `javax.servlet`.

1. Create an empty database:

   ```sql
   CREATE DATABASE school;
   ```

2. Get the project:

   ```bash
   git clone https://github.com/xcmc1990-design/school-management-system.git
   cd school-management-system
   ```

3. Copy `db.properties.example` to `db.properties` and enter your PostgreSQL password. Git ignores this file, but the build packs it into the war, so do not share the war. You can set `DB_URL`, `DB_USER` and `DB_PASSWORD` as environment variables instead.

4. Build the project:

   ```bash
   mvn package
   ```

5. Copy `target/school.war` to the `webapps` folder of Tomcat and start Tomcat with `bin/startup.bat` (Windows) or `bin/startup.sh`.

6. Open <http://localhost:8080/school/>.

The service has no login, so use it only on your own computer.

The console version still works: run `src/main/java/school/Main.java` in IntelliJ IDEA.

## Versions

- [`ver-console`](https://github.com/xcmc1990-design/school-management-system/tree/ver-console): data in memory only
- [`ver-jdbc`](https://github.com/xcmc1990-design/school-management-system/tree/ver-jdbc): data in PostgreSQL
- [`ver-servlet`](https://github.com/xcmc1990-design/school-management-system/tree/ver-servlet): web service on Tomcat

## Tests

```bash
mvn test
```

The tests cover the school rules, the calculations, JSON and full runs of the console menu.

The PostgreSQL tests run only when `TEST_DB_URL`, `TEST_DB_USER` and `TEST_DB_PASSWORD` are set. They clear all tables, so use a separate database for them.

[`check.sh`](src/test/api/check.sh) sends real HTTP requests to a running server:

```bash
bash src/test/api/check.sh http://localhost:8080/school
```

GitHub Actions runs all of this with real PostgreSQL and Tomcat 9 servers.

## Author

**Abdifatah Mohamed Abdirahman** – [@xcmc1990-design](https://github.com/xcmc1990-design)
