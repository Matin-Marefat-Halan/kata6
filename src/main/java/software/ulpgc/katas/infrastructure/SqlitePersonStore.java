package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlitePersonStore implements PersonStore {
    private static final String SELECT_ALL_SQL = "SELECT id, name, birthday FROM people ORDER BY id";
    private static final String SELECT_BY_ID_SQL = "SELECT id, name, birthday FROM people WHERE id = ?";
    private static final String SELECT_BY_NAME_SQL = "SELECT id, name, birthday FROM people WHERE name LIKE ? ORDER BY id";
    private static final String UPSERT_PERSON_SQL = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                birthday = excluded.birthday
            """;

    private final Connection connection;
    private final PreparedStatement upsertStatement;

    public static PersonStore open(File databaseFile) throws SQLException {
        if (databaseFile == null || !databaseFile.exists() || !databaseFile.isFile()) {
            throw new SQLException("No se encuentra la base de datos SQLite en: "
                    + (databaseFile != null ? databaseFile.getAbsolutePath() : "null"));
        }
        return new SqlitePersonStore(databaseFile);
    }

    public static void initializeDatabase(File databaseFile, File schemaScript) throws SQLException, IOException {
        if (databaseFile.getParentFile() != null) {
            databaseFile.getParentFile().mkdirs();
        }
        String sql = Files.readString(schemaScript.toPath());
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
             Statement stmt = conn.createStatement()) {
            for (String sentence : sql.split(";")) {
                String trimmed = sentence.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    private SqlitePersonStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
        this.connection.setAutoCommit(false);
        this.upsertStatement = connection.prepareStatement(UPSERT_PERSON_SQL);
    }

    @Override
    public Optional<Person> load(int id) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(SELECT_BY_ID_SQL)) {
            stmt.setInt(1, id);
            try (ResultSet cursor = stmt.executeQuery()) {
                return cursor.next() ? Optional.of(mapRow(cursor)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Person> loadAll() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet cursor = stmt.executeQuery()) {
            return mapAllRows(cursor);
        }
    }

    @Override
    public List<Person> findByNameContaining(String text) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(SELECT_BY_NAME_SQL)) {
            stmt.setString(1, "%" + text + "%");
            try (ResultSet cursor = stmt.executeQuery()) {
                return mapAllRows(cursor);
            }
        }
    }

    @Override
    public void add(Person person) throws SQLException {
        add(List.of(person));
    }

    @Override
    public void add(List<Person> people) throws SQLException {
        if (people.isEmpty()) return;
        try {
            for (Person person : people) {
                upsertStatement.setInt(1, person.id());
                upsertStatement.setString(2, person.name());
                upsertStatement.setLong(3, person.birthday().getEpochSecond());
                upsertStatement.addBatch();
            }
            upsertStatement.executeBatch();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    private List<Person> mapAllRows(ResultSet cursor) throws SQLException {
        List<Person> result = new ArrayList<>();
        while (cursor.next()) {
            result.add(mapRow(cursor));
        }
        return result;
    }

    private Person mapRow(ResultSet cursor) throws SQLException {
        return new Person(
                cursor.getInt("id"),
                cursor.getString("name"),
                Instant.ofEpochSecond(cursor.getLong("birthday"))
        );
    }

    @Override
    public void close() throws IOException {
        try {
            if (upsertStatement != null && !upsertStatement.isClosed()) {
                upsertStatement.close();
            }
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new IOException("Error al cerrar los recursos de SQLite", e);
        }
    }
}