# School Management System

[![Tests](https://github.com/xcmc1990-design/school-management-system/actions/workflows/tests.yml/badge.svg)](https://github.com/xcmc1990-design/school-management-system/actions/workflows/tests.yml)

A Java console application for managing students, teachers, courses, enrollments and marks. It is built in layers (Controller, Service, Repository) and keeps its data in memory.

## Features

- Create, view, update and delete students, teachers, courses and marks
- Enroll students in courses with a limited number of places
- Calculate weighted averages: homework counts once, a test twice and an exam three times
- Print a student's report card and a ranking of all students
- Check every input and explain what to correct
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
    Menu[Console menu] --> Controller --> Service --> Repository --> Memory[(ArrayList)]
```

```text
src/main/java/school/
  models/         entities, with Person as the parent of Student and Teacher
  repositories/   storage interface and its in-memory implementation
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
- **Dependency inversion:** services depend on the `Repository` interface, so a database can replace the in-memory storage.

## Run locally

You need JDK 17 or newer and Maven.

```bash
git clone https://github.com/xcmc1990-design/school-management-system.git
cd school-management-system
mvn package
java -jar target/school-management-system.jar
```

In IntelliJ IDEA, open the folder and run `src/main/java/school/Main.java`.

## Tests

```bash
mvn test
```

The tests cover the school rules, the calculations and full runs of the console menu.

## Author

**Abdifatah Mohamed Abdirahman** – [@xcmc1990-design](https://github.com/xcmc1990-design)
