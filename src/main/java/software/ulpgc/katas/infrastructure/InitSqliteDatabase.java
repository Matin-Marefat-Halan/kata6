package software.ulpgc.katas.infrastructure;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class InitSqliteDatabase {
    public static void main(String[] args) {
        File dbFile = new File("db/sqlite/people.db");
        File schemaFile = new File("db/sqlite/schema.sql");
        try {
            SqlitePersonStore.initializeDatabase(dbFile, schemaFile);
            System.out.println("Base de datos SQLite generada en: " + dbFile.getAbsolutePath());
        } catch (SQLException | IOException e) {
            System.err.println("Error al inicializar la base de datos SQLite: " + e.getMessage());
        }
    }
}