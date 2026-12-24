package school.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import school.exceptions.DataAccessException;
import school.models.Identifiable;
import school.repositories.Repository;

/**
 * Stores one type of entity in one PostgreSQL table.
 * The SQL is the same for every table. Subclasses only translate between a row and an object.
 */
public abstract class JdbcRepository<T extends Identifiable> implements Repository<T> {
    private final ConnectionSource connections;
    private final String insertSql;
    private final String updateSql;
    private final String selectAllSql;
    private final String selectByIdSql;
    private final String deleteSql;
    private final int columnCount;

    /** Table and column names come from the code, never from user input. */
    protected JdbcRepository(ConnectionSource connections, String table, List<String> columns) {
        this.connections = connections;
        this.columnCount = columns.size();
        String placeholders = String.join(", ", Collections.nCopies(columnCount, "?"));
        insertSql = "INSERT INTO " + table + " (" + String.join(", ", columns)
                + ") VALUES (" + placeholders + ")";
        updateSql = "UPDATE " + table + " SET " + String.join(" = ?, ", columns)
                + " = ? WHERE id = ?";
        selectAllSql = "SELECT * FROM " + table + " ORDER BY id";
        selectByIdSql = "SELECT * FROM " + table + " WHERE id = ?";
        deleteSql = "DELETE FROM " + table + " WHERE id = ?";
    }

    /** Creates an object from the current row. The id is set by this class. */
    protected abstract T mapRow(ResultSet row) throws SQLException;

    /** Fills the placeholders in the same order as the columns in the constructor. */
    protected abstract void setValues(PreparedStatement statement, T entity) throws SQLException;

    @Override
    public T add(T entity) {
        try (PreparedStatement statement = connections.getConnection()
                .prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            setValues(statement, entity);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                entity.setId(keys.getInt("id"));
            }
            return entity;
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public void update(T entity) {
        try (PreparedStatement statement = connections.getConnection().prepareStatement(updateSql)) {
            setValues(statement, entity);
            statement.setInt(columnCount + 1, entity.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public Optional<T> findById(int id) {
        try (PreparedStatement statement =
                     connections.getConnection().prepareStatement(selectByIdSql)) {
            statement.setInt(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(read(row)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public List<T> findAll() {
        try (PreparedStatement statement =
                     connections.getConnection().prepareStatement(selectAllSql);
             ResultSet row = statement.executeQuery()) {
            List<T> entities = new ArrayList<>();
            while (row.next()) {
                entities.add(read(row));
            }
            return entities;
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    @Override
    public boolean deleteById(int id) {
        try (PreparedStatement statement = connections.getConnection().prepareStatement(deleteSql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw failure(exception);
        }
    }

    private T read(ResultSet row) throws SQLException {
        T entity = mapRow(row);
        entity.setId(row.getInt("id"));
        return entity;
    }

    private DataAccessException failure(SQLException exception) {
        return new DataAccessException("Database error: " + exception.getMessage(), exception);
    }
}
