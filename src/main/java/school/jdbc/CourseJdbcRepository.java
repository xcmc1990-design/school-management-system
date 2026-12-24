package school.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import school.models.Course;

public class CourseJdbcRepository extends JdbcRepository<Course> {

    public CourseJdbcRepository(ConnectionSource connections) {
        super(connections, "courses", List.of("title", "teacher_id", "capacity"));
    }

    @Override
    protected Course mapRow(ResultSet row) throws SQLException {
        return new Course(
                row.getString("title"),
                row.getInt("teacher_id"),
                row.getInt("capacity"));
    }

    @Override
    protected void setValues(PreparedStatement statement, Course course) throws SQLException {
        statement.setString(1, course.getTitle());
        statement.setInt(2, course.getTeacherId());
        statement.setInt(3, course.getCapacity());
    }
}
