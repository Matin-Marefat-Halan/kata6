# Kata 6 — Persistencia con SQLite (Puertos y Adaptadores)

**Asignatura:** Ingeniería de Software 2 — Escuela de Ingeniería Informática (ULPGC)  
**Vídeo explicativo (máx. 7 min):** [Ver vídeo explicativo]
https://drive.google.com/file/d/1KU-40wdhQ8qIfRp-dnLEMBWKb7M8HDgo/view?usp=drive_link

---

## 1. Objetivo de la entrega

Implementar persistencia relacional en **SQLite** aplicando la arquitectura de **puertos y adaptadores** (*Hexagonal Architecture*). El núcleo de la aplicación interactúa exclusivamente con el puerto de salida `PersonStore` y el modelo de dominio `Person`, sin acoplarse a `Connection`, `PreparedStatement` ni `ResultSet`.

Esto permite sustituir o comparar el almacenamiento en SQLite con otros adaptadores (`InMemoryPersonStore`, `MySqlPersonStore`, `RandomPersonStore`) manteniendo intacta la lógica de consulta y demostrando gestión explícita de `SQLException` y cierre de recursos.

---

## 2. Dependencias, entorno y estructura del proyecto

### Entorno y dependencias
- **Lenguaje y JDK:** Java 25 (OpenJDK 25)
- **Gestor de construcción:** Apache Maven
- **Driver SQLite:** `org.xerial:sqlite-jdbc:3.54.1.0`
- **Otras dependencias incluidas:** `com.google.code.gson:gson:2.15.0`, `com.mysql:mysql-connector-j:26.10.0`

### Estructura del repositorio
- **`db/sqlite/`**:
    - `schema.sql`: Script DDL/DML que crea la tabla `people (id, name, birthday)` e inserta los registros iniciales.
    - `people.db`: Base de datos SQLite generada a partir de `schema.sql`.
- **`src/main/java/software/ulpgc/katas/architecture/`** (Núcleo y puerto):
    - `Person.java`: Record de dominio (`id`, `name`, `birthday`) independiente de la base de datos.
    - `PersonStore.java`: Puerto de salida (`extends Closeable`) que define `load`, `loadAll`, `findByNameContaining` y `add` propagando explícitamente `SQLException`.
- **`src/main/java/software/ulpgc/katas/infrastructure/`** (Adaptadores):
    - `SqlitePersonStore.java`: Adaptador SQLite con consultas parametrizadas (`PreparedStatement`), transacciones con `commit()`/`rollback()`, mapeo interno de `ResultSet` a `Person` y cierre seguro de recursos.
    - `InMemoryPersonStore.java`: Adaptador alternativo en memoria para contrastar resultados sin acoplamiento.
    - `MySqlPersonStore.java` y `RandomPersonStore.java`: Adaptadores adicionales que implementan el mismo puerto `PersonStore`.
    - `InitSqliteDatabase.java`: Utilidad para inicializar `db/sqlite/people.db` a partir de `db/sqlite/schema.sql`.
- **`src/main/java/software/ulpgc/katas/Main.java`**: Programa principal que ejecuta las consultas sobre SQLite y el adaptador en memoria a través del puerto `PersonStore` y captura fallos de persistencia.

---

## 3. Instrucciones de compilación, ejecución y verificación

### Paso 1: Compilar el proyecto
Desde la raíz `kata6` (o mediante Maven en IntelliJ IDEA):
```bash
mvn clean compile
```

### Paso 2: Inicializar la base de datos SQLite (opcional si ya existe `people.db`)
Ejecutar la clase `software.ulpgc.katas.infrastructure.InitSqliteDatabase` para crear o regenerar `db/sqlite/people.db` desde `db/sqlite/schema.sql`.

### Paso 3: Ejecutar la consulta y comparación de adaptadores
Ejecutar `software.ulpgc.katas.Main`. El programa lee los registros desde `db/sqlite/people.db`, realiza búsquedas por clave primaria (`load`) y por patrón parametrizado (`findByNameContaining`), y verifica que el resultado coincide con `InMemoryPersonStore`.

### Paso 4: Verificar el fallo controlado
1. Renombrar temporalmente `db/sqlite/people.db` a `db/sqlite/people.db.bak`.
2. Ejecutar `software.ulpgc.katas.Main`: `SqlitePersonStore.open(...)` detecta la ausencia del archivo y lanza una `SQLException` controlada que muestra `[ERROR DE PERSISTENCIA SQLite] No se encuentra la base de datos SQLite...` sin ocultar el fallo ni dejar recursos abiertos.
3. Restaurar el nombre `db/sqlite/people.db`.

---

## 4. Registro de repeticiones

El historial de commits refleja tres iteraciones completas del ejercicio:

1. **Repetición 1 (`Commit 1`):** Definición del puerto `PersonStore`, implementación de `SqlitePersonStore` y `InMemoryPersonStore`, script `schema.sql` con 5 registros y verificación de lectura y fallo controlado.
2. **Repetición 2 (`Commit 2`):** Ampliación del conjunto de datos a 7 registros en `schema.sql`, regeneración de `people.db` y variación de la búsqueda por ID (`6`) y del filtro parametrizado (`LIKE '%L%'`).
3. **Repetición 3 (`Commit 3`):** Incorporación de inserción transaccional (`add`) de un octavo registro (`Donald Knuth`) a través del puerto `PersonStore`, consulta parametrizada (`LIKE '%on%'`) y documentación final.

---

## 5. Evidencias de verificación

### Salida de consola en ejecución normal
```text
=== Adaptador SQLite (db\sqlite\people.db) ===
Total de personas registradas: 8
  - Person[id=1, name=Ada Lovelace, birthday=1815-12-13T08:00:00Z]
  - Person[id=2, name=Alan Turing, birthday=1912-06-23T00:00:00Z]
  - Person[id=3, name=Grace Hopper, birthday=1906-12-09T00:00:00Z]
  - Person[id=4, name=Margaret Hamilton, birthday=1936-08-17T00:00:00Z]
  - Person[id=5, name=Linus Torvalds, birthday=1968-12-31T00:00:00Z]
  - Person[id=6, name=Barbara Liskov, birthday=1939-11-07T00:00:00Z]
  - Person[id=7, name=Ken Thompson, birthday=1943-02-05T00:00:00Z]
  - Person[id=8, name=Donald Knuth, birthday=1938-01-10T00:00:00Z]
Búsqueda por ID = 8: Person[id=8, name=Donald Knuth, birthday=1938-01-10T00:00:00Z]
Filtro parametrizado (nombre contiene 'on'): [Person[id=4, name=Margaret Hamilton, birthday=1936-08-17T00:00:00Z], Person[id=7, name=Ken Thompson, birthday=1943-02-05T00:00:00Z], Person[id=8, name=Donald Knuth, birthday=1938-01-10T00:00:00Z]]

=== Adaptador En Memoria ===
Total de personas registradas: 8
...
¿Coinciden los registros entre SQLite y el adaptador en memoria?: true
```

### Consulta exitosa y comparación entre adaptadores
![Consulta exitosa](docs/consulta-exitosa.png)

### Fallo controlado al renombrar la base de datos SQLite
![Error base ausente](docs/error-base-ausente.png)