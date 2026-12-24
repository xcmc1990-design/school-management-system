-- Tables of the School Management System.
-- The program runs this script at startup. It is safe to run it many times.

CREATE TABLE IF NOT EXISTS teachers (
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name  VARCHAR(50) NOT NULL,
    subject    VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name  VARCHAR(50) NOT NULL,
    last_name   VARCHAR(50) NOT NULL,
    grade_level INTEGER     NOT NULL CHECK (grade_level BETWEEN 1 AND 12)
);

CREATE TABLE IF NOT EXISTS courses (
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title      VARCHAR(50) NOT NULL,
    teacher_id INTEGER     NOT NULL REFERENCES teachers (id),
    capacity   INTEGER     NOT NULL CHECK (capacity > 0)
);

CREATE TABLE IF NOT EXISTS enrollments (
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES students (id),
    course_id  INTEGER NOT NULL REFERENCES courses (id),
    UNIQUE (student_id, course_id)
);

CREATE TABLE IF NOT EXISTS marks (
    id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id INTEGER     NOT NULL REFERENCES enrollments (id),
    type          VARCHAR(20) NOT NULL CHECK (type IN ('HOMEWORK', 'TEST', 'EXAM')),
    score         INTEGER     NOT NULL CHECK (score BETWEEN 0 AND 100)
);
