# School Management System

[![Tests](https://github.com/xcmc1990-design/school-management-system/actions/workflows/tests.yml/badge.svg)](https://github.com/xcmc1990-design/school-management-system/actions/workflows/tests.yml)

A Java console application for managing students, teachers, courses, enrollments and marks. It is built in layers (Controller, Service, Repository) and stores its data in PostgreSQL through JDBC. It can also run without a database, with data kept in memory.

## Features

- Create, view, update and delete students, teachers, courses and marks
- Enroll students in courses with a limited number of places
- Calculate weighted averages: homework counts once, a test twice and an exam three times
- Print a student's report card and a ranking of all students
- Check every input and explain what to correct
- Keep all data in PostgreSQL between runs
- Start with generated sample data, so everything can be tried at once

## Example

```text
Report card: #1 Amina Ali (grade 9)
Course                   Marks  Average
Mathematics                  3     77.3
Physics                      3     88.3
Overall                            82.8

Student ranking
  1. Hodan Petrov               86.6
  2. Nadia Warsame              83.8
  3. Amina Ali                  82.8
  4. Omar Ali                   80.6
  5. Marcus Novak               80.3
  ...
```

## School rules

- A student cannot join the same course twice or join a full course.
- A course's capacity cannot be lower than the number of enrolled students.
- A teacher who still has courses, or a course that still has students, cannot be deleted.
- Deleting a student also removes their enrollments and marks.

## Architecture

```mermaid
flowchart LR
    Menu[Console menu] --> Controller --> Service --> Repository([Repository interface])
    Repository --> Jdbc[JdbcRepository] --> Postgres[(PostgreSQL)]
    Repository --> InMemory[InMemoryRepository] --> Memory[(ArrayList)]
```

```text
src/main/java/school/
  models/         entities, with Person as the parent of Student and Teacher
  repositories/   storage interface and its in-memory implementation
  jdbc/           PostgreSQL implementation of the same interface
  services/       school rules and calculations
  controllers/    console actions for each entity
  console/        menus and input checks
  data/           sample data generator
  exceptions/     errors shown to the user
```

How the design follows SOLID:

- **Single responsibility:** input, rules and storage are in separate classes.
- **Open/closed:** a new kind of person extends `Person` without changing existing classes.
- **Liskov substitution:** `Student` and `Teacher` describe themselves, so no type checks are needed.
- **Interface segregation:** `Repository` and `CrudController` are small and separate.
- **Dependency inversion:** services depend on the `Repository` interface, so PostgreSQL replaced the in-memory storage without changing the school rules.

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

You need JDK 17 or newer, Maven and PostgreSQL.

1. Create an empty database:

   ```sql
   CREATE DATABASE school;
   ```

2. Get the project:

   ```bash
   git clone https://github.com/xcmc1990-design/school-management-system.git
   cd school-management-system
   ```

3. Copy `db.properties.example` to `db.properties` and enter your PostgreSQL password. Git ignores this file.

4. Build and start:

   ```bash
   mvn package
   java -jar target/school-management-system.jar
   ```

To try the program without a database:

```bash
java -jar target/school-management-system.jar --memory
```

In IntelliJ IDEA, open the folder and run `src/main/java/school/Main.java`.

## Versions

- [`ver-console`](https://github.com/xcmc1990-design/school-management-system/tree/ver-console): data in memory only
- [`ver-jdbc`](https://github.com/xcmc1990-design/school-management-system/tree/ver-jdbc): data in PostgreSQL

## Tests

```bash
mvn test
```

The tests cover the school rules, the calculations and full runs of the console menu.

The PostgreSQL tests run only when `TEST_DB_URL`, `TEST_DB_USER` and `TEST_DB_PASSWORD` are set. They clear all tables, so use a separate database for them. GitHub Actions runs every test with a real PostgreSQL server.

## Author

**Abdifatah Mohamed Abdirahman** – [@xcmc1990-design](https://github.com/xcmc1990-design)
