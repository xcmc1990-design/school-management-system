package school.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import school.models.AssessmentType;
import school.models.Mark;

public class MarkJdbcRepository extends JdbcRepository<Mark> {

    public MarkJdbcRepository(ConnectionSource connections) {
        super(connections, "marks", List.of("enrollment_id", "type", "score"));
    }

    @Override
    protected Mark mapRow(ResultSet row) throws SQLException {
        return new Mark(
                row.getInt("enrollment_id"),
                AssessmentType.valueOf(row.getString("type")),
                row.getInt("score"));
    }

    @Override
    protected void setValues(PreparedStatement statement, Mark mark) throws SQLException {
        statement.setInt(1, mark.getEnrollmentId());
        statement.setString(2, mark.getType().name());
        statement.setInt(3, mark.getScore());
    }
}
