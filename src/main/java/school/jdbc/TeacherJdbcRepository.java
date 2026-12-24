package school.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import school.models.Teacher;

public class TeacherJdbcRepository extends JdbcRepository<Teacher> {

    public TeacherJdbcRepository(ConnectionSource connections) {
        super(connections, "teachers", List.of("first_name", "last_name", "subject"));
    }

    @Override
    protected Teacher mapRow(ResultSet row) throws SQLException {
        return new Teacher(
                row.getString("first_name"),
                row.getString("last_name"),
                row.getString("subject"));
    }

    @Override
    protected void setValues(PreparedStatement statement, Teacher teacher) throws SQLException {
        statement.setString(1, teacher.getFirstName());
        statement.setString(2, teacher.getLastName());
        statement.setString(3, teacher.getSubject());
    }
}
