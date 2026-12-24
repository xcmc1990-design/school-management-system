package school.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import school.exceptions.DataAccessException;
import school.models.AssessmentType;
import school.models.Course;
import school.models.Enrollment;
import school.models.Mark;
import school.models.Student;
import school.models.Teacher;
import school.repositories.Storage;
import school.services.EnrollmentService;
import school.services.StudentService;

/**
 * Checks the repositories against a real PostgreSQL database.
 * WARNING: every test clears all tables, so TEST_DB_URL must point to a separate database.
 */
@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")
class JdbcStorageTest {
    private Database database;
    private Storage storage;

    @BeforeEach
    void setUp() throws SQLException {
        database = connect();
        database.createTables();
        try (Statement statement = database.getConnection().createStatement()) {
            statement.execute("TRUNCATE marks, enrollments, courses, students, teachers "
                    + "RESTART IDENTITY");
        }
        storage = JdbcStorage.create(database);
    }

    @AfterEach
    void tearDown() {
        database.close();
    }

    @Test
    void addsReadsUpdatesAndDeletes() {
        Student student = storage.students().add(new Student("Amina", "O'Brien", 9));
        assertEquals(1, student.getId());

        student.setGradeLevel(10);
        storage.students().update(student);
        Student saved = storage.students().findById(1).orElseThrow();
        assertEquals("Amina O'Brien", saved.getFullName());
        assertEquals(10, saved.getGradeLevel());

        assertTrue(storage.students().deleteById(1));
        assertTrue(storage.students().findById(1).isEmpty());
    }

    @Test
    void everyEntitySurvivesReconnecting() {
        Mark mark = addMark();
        database.close();
        database = connect();
        storage = JdbcStorage.create(database);

        Mark saved = storage.marks().findById(mark.getId()).orElseThrow();
        assertEquals(AssessmentType.EXAM, saved.getType());
        assertEquals(91, saved.getScore());
        Enrollment enrollment =
                storage.enrollments().findById(saved.getEnrollmentId()).orElseThrow();
        Course course = storage.courses().findById(enrollment.getCourseId()).orElseThrow();
        assertEquals("Mathematics", course.getTitle());
        assertEquals(5, course.getCapacity());
        assertEquals("Ivan Petrov", storage.teachers().findById(course.getTeacherId())
                .orElseThrow().getFullName());
    }

    @Test
    void sqlInsideTextIsStoredAsText() {
        String text = "x'); DROP TABLE marks; --";
        storage.teachers().add(new Teacher("Ivan", "Petrov", text));
        assertEquals(text, storage.teachers().findAll().get(0).getSubject());
        assertTrue(storage.marks().findAll().isEmpty());
    }

    @Test
    void databaseRejectsDuplicateEnrollment() {
        addMark();
        Enrollment existing = storage.enrollments().findAll().get(0);
        assertThrows(DataAccessException.class, () -> storage.enrollments().add(
                new Enrollment(existing.getStudentId(), existing.getCourseId())));
    }

    @Test
    void serviceDeletesStudentWithMarks() {
        addMark();
        EnrollmentService enrollmentService = new EnrollmentService(storage.enrollments(),
                storage.students(), storage.courses(), storage.marks());
        new StudentService(storage.students(), enrollmentService).delete(1);
        assertTrue(storage.students().findAll().isEmpty());
        assertTrue(storage.enrollments().findAll().isEmpty());
        assertTrue(storage.marks().findAll().isEmpty());
    }

    private Mark addMark() {
        Teacher teacher = storage.teachers().add(new Teacher("Ivan", "Petrov", "Mathematics"));
        Course course = storage.courses().add(new Course("Mathematics", teacher.getId(), 5));
        Student student = storage.students().add(new Student("Amina", "Ali", 9));
        Enrollment enrollment = storage.enrollments().add(
                new Enrollment(student.getId(), course.getId()));
        return storage.marks().add(new Mark(enrollment.getId(), AssessmentType.EXAM, 91));
    }

    private static Database connect() {
        return new Database(new DatabaseConfig(System.getenv("TEST_DB_URL"),
                System.getenv("TEST_DB_USER"), System.getenv("TEST_DB_PASSWORD")));
    }
}
