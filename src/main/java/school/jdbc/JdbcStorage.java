package school.jdbc;

import school.repositories.Storage;

/** Builds the PostgreSQL version of the storage. */
public final class JdbcStorage {
    private JdbcStorage() {
    }

    public static Storage create(ConnectionSource connections) {
        return new Storage(
                new StudentJdbcRepository(connections),
                new TeacherJdbcRepository(connections),
                new CourseJdbcRepository(connections),
                new EnrollmentJdbcRepository(connections),
                new MarkJdbcRepository(connections));
    }
}
