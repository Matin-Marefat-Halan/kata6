package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infrastructure.InMemoryPersonStore;
import software.ulpgc.katas.infrastructure.SqlitePersonStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

public class Main {
    private static final File SQLITE_DB = new File("db/sqlite/people.db");

    public static void main(String[] args) {
        try (PersonStore sqliteStore = SqlitePersonStore.open(SQLITE_DB);
             PersonStore memoryStore = new InMemoryPersonStore(samplePeople())) {

            Person extraPerson = new Person(8, "Donald Knuth", Instant.ofEpochSecond(-1009065600L));
            sqliteStore.add(extraPerson);
            memoryStore.add(extraPerson);

            runDemo(sqliteStore, "Adaptador SQLite (" + SQLITE_DB.getPath() + ")");
            runDemo(memoryStore, "Adaptador En Memoria");

            boolean sameContent = sqliteStore.loadAll().equals(memoryStore.loadAll());
            System.out.println("\n¿Coinciden los registros entre SQLite y el adaptador en memoria?: " + sameContent);

        } catch (SQLException e) {
            System.err.println("[ERROR DE PERSISTENCIA SQLite] " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[ERROR DE CIERRE DE RECURSOS] " + e.getMessage());
        }
    }

    private static void runDemo(PersonStore store, String label) throws SQLException {
        System.out.println("\n=== " + label + " ===");
        List<Person> all = store.loadAll();
        System.out.println("Total de personas registradas: " + all.size());
        all.forEach(p -> System.out.println("  - " + p));

        System.out.println("Búsqueda por ID = 8: " + store.load(8).orElse(null));
        System.out.println("Filtro parametrizado (nombre contiene 'on'): " + store.findByNameContaining("on"));
    }

    private static List<Person> samplePeople() {
        return List.of(
                new Person(1, "Ada Lovelace", Instant.ofEpochSecond(-4861440000L)),
                new Person(2, "Alan Turing", Instant.ofEpochSecond(-1815350400L)),
                new Person(3, "Grace Hopper", Instant.ofEpochSecond(-1990137600L)),
                new Person(4, "Margaret Hamilton", Instant.ofEpochSecond(-1053216000L)),
                new Person(5, "Linus Torvalds", Instant.ofEpochSecond(-31622400L)),
                new Person(6, "Barbara Liskov", Instant.ofEpochSecond(-951523200L)),
                new Person(7, "Ken Thompson", Instant.ofEpochSecond(-849052800L))
        );
    }
}