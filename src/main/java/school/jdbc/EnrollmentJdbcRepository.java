package school.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import school.models.Enrollment;

public class EnrollmentJdbcRepository extends JdbcRepository<Enrollment> {

    public EnrollmentJdbcRepository(ConnectionSource connections) {
        super(connections, "enrollments", List.of("student_id", "course_id"));
    }

    @Override
    protected Enrollment mapRow(ResultSet row) throws SQLException {
        return new Enrollment(
                row.getInt("student_id"),
                row.getInt("course_id"));
    }

    @Override
    protected void setValues(PreparedStatement statement, Enrollment enrollment) throws SQLException {
        statement.setInt(1, enrollment.getStudentId());
        statement.setInt(2, enrollment.getCourseId());
    }
}
