package school.jdbc;

import school.repositories.Storage;

/** Builds the PostgreSQL version of the storage. */
public final class JdbcStorage {
    private JdbcStorage() {
    }

    public static Storage create(Database database) {
        return new Storage(
                new StudentJdbcRepository(database),
                new TeacherJdbcRepository(database),
                new CourseJdbcRepository(database),
                new EnrollmentJdbcRepository(database),
                new MarkJdbcRepository(database));
    }
}
