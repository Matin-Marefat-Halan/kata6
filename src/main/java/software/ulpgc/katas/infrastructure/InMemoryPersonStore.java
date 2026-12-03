package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.util.*;

public class InMemoryPersonStore implements PersonStore {
    private final Map<Integer, Person> storage = new LinkedHashMap<>();

    public InMemoryPersonStore(List<Person> initialPeople) {
        for (Person person : initialPeople) {
            storage.put(person.id(), person);
        }
    }

    @Override
    public Optional<Person> load(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Person> loadAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public List<Person> findByNameContaining(String text) {
        String filter = text.toLowerCase(Locale.ROOT);
        return storage.values().stream()
                .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(filter))
                .toList();
    }

    @Override
    public void add(Person person) {
        storage.put(person.id(), person);
    }

    @Override
    public void add(List<Person> people) {
        for (Person person : people) {
            add(person);
        }
    }

    @Override
    public void close() {
        storage.clear();
    }
}