CREATE TABLE IF NOT EXISTS people (
                                      id INTEGER PRIMARY KEY,
                                      name TEXT NOT NULL,
                                      birthday INTEGER NOT NULL
);

INSERT OR REPLACE INTO people (id, name, birthday) VALUES
    (1, 'Ada Lovelace', -4861440000),
    (2, 'Alan Turing', -1815350400),
    (3, 'Grace Hopper', -1990137600),
    (4, 'Margaret Hamilton', -1053216000),
    (5, 'Linus Torvalds', -31622400),
    (6, 'Barbara Liskov', -951523200),
    (7, 'Ken Thompson', -849052800);