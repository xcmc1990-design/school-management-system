package school.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import school.models.Student;

public class StudentJdbcRepository extends JdbcRepository<Student> {

    public StudentJdbcRepository(ConnectionSource connections) {
        super(connections, "students", List.of("first_name", "last_name", "grade_level"));
    }

    @Override
    protected Student mapRow(ResultSet row) throws SQLException {
        return new Student(
                row.getString("first_name"),
                row.getString("last_name"),
                row.getInt("grade_level"));
    }

    @Override
    protected void setValues(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getFirstName());
        statement.setString(2, student.getLastName());
        statement.setInt(3, student.getGradeLevel());
    }
}
