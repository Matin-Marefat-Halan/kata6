package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PersonStore extends Closeable {
    Optional<Person> load(int id) throws SQLException;
    List<Person> loadAll() throws SQLException;
    List<Person> findByNameContaining(String text) throws SQLException;
    void add(Person person) throws SQLException;
    void add(List<Person> people) throws SQLException;
}