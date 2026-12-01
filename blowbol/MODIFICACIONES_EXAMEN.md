# Modificaciones de examen – Blood Bowl JDBC

Material personal de estudio. Casos organizados por los archivos que hay que tocar. Las claves foráneas y la conexión no se modifican: solo se trabaja con Main, los DAO y, a veces, los modelos.

## 0. Antes de empezar

### Qué archivos se tocan

| Archivo | ¿Se toca? |
|---|---|
| `Main.java` | Casi siempre |
| `EntrenadorDAO.java` / `JugadorDAO.java` | Cuando hace falta un SQL nuevo |
| `Entrenador.java` / `Jugador.java` | Solo si se muestra o guarda un dato nuevo en el objeto |
| `ConexionBD.java`, `ConfiguracionXML.java`, `config.xml` | No |

### Regla para decidir

```text
¿Existe ya el método en el DAO?
 ├─ SÍ → solo Main                         (Tipo A)
 └─ NO → ¿lo va a usar el usuario desde el menú?
          ├─ SÍ → DAO + Main               (Tipo B)  ← lo más probable
          └─ NO → solo DAO                 (Tipo C)

¿Hay que guardar o mostrar un dato nuevo en el objeto? → Modelo + DAO (+ Main)   (Tipo D)
```

Main **no tiene SQL**: solo pide datos, llama al DAO y muestra resultados. Todo SQL nuevo va en el DAO.

### Orden de trabajo

1. **SQL primero**: probar la consulta en DBeaver hasta que funcione.
2. **DAO**: copiar el método más parecido y cambiar lo mínimo.
3. **Main**: línea en el menú + `case` en el switch + método nuevo.
4. **Ejecutar y probar**: caso correcto, id que no existe y entrada inválida.

### Los 3 sitios de Main.java

```java
// ① mostrarMenu(): añadir la línea ANTES de "0. Salir"
System.out.println("7. Curar a un jugador");

// ② switch dentro de main(): añadir el case ANTES de "case 0"
case 7 -> curarJugador();

// ③ método nuevo: ponerlo antes de "// ---------- Lectura de teclado"
private static void curarJugador() { ... }
```

Las opciones existentes van del 0 al 6; las nuevas serán 7, 8, 9…

### Recuerda

- Después de cambiar un `.java` hay que **recompilar** (`run.bat` o ▶ en el IDE lo hacen solos). Los `.class` no se tocan.
- Un `setX` por cada `?`, empezando en **1**.
- `executeUpdate()` para UPDATE / DELETE → devuelve filas afectadas. `executeQuery()` para SELECT → devuelve `ResultSet`.
- `while (resultSet.next())` si esperas varias filas; `if (resultSet.next())` si esperas una.

---

## 1. Plantillas del DAO

Todas las consultas nuevas salen de una de estas cinco plantillas. Solo cambian el SQL, los `setX` y el tipo devuelto.

### Plantilla 1 – UPDATE / DELETE por id (copia de `lesionar()`)

```java
public boolean nombreMetodo(int id) {
    String sql = "UPDATE tabla SET campo = valor WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        return statement.executeUpdate() > 0;
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return false;
}
```

### Plantilla 2 – Listar sin parámetros (copia de `findAll()`)

```java
public ArrayList<Jugador> nombreMetodo() {
    String sql = "SELECT * FROM jugador WHERE ... ORDER BY id";
    ArrayList<Jugador> jugadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
            jugadores.add(leerJugador(resultSet));
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return jugadores;
}
```

### Plantilla 3 – Listar con parámetro (copia de `findByEntrenador()`)

```java
public ArrayList<Jugador> nombreMetodo(String valor) {
    String sql = "SELECT * FROM jugador WHERE campo = ? ORDER BY id";
    ArrayList<Jugador> jugadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, valor);
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                jugadores.add(leerJugador(resultSet));
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return jugadores;
}
```

### Plantilla 4 – Buscar uno (copia de `EntrenadorDAO.findById()`)

```java
public Entrenador nombreMetodo(int id) {
    String sql = "SELECT * FROM entrenador WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerEntrenador(resultSet);
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return null;
}
```

### Plantilla 5 – Devolver un número (COUNT, SUM, MAX…)

```java
public int nombreMetodo(int id) {
    String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);   // primera columna del resultado
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return 0;
}
```

### Plantillas de Main

**Acción sobre un id** (copia de `lesionarJugador()`):

```java
private static void nombreMetodo() {
    listarTodosLosJugadores();
    int id = leerEntero("Id del jugador: ");
    if (jugadorDAO.metodoDelDAO(id)) {
        System.out.println("Hecho.");
    } else {
        System.out.println("No existe ningún jugador con id " + id);
    }
}
```

**Mostrar una lista** (copia de `listarTodosLosJugadores()`):

```java
private static void nombreMetodo() {
    ArrayList<Jugador> jugadores = jugadorDAO.metodoDelDAO();
    System.out.println("--- Título ---");
    if (jugadores.isEmpty()) {
        System.out.println("No hay resultados.");
    }
    for (Jugador jugador : jugadores) {
        System.out.println(jugador);
    }
}
```

---

## 2. TIPO A – Solo Main

Se usa un método del DAO que ya existe, o solo cambia la interacción con el usuario.

### A1. Listar todos los jugadores como opción del menú

El método `listarTodosLosJugadores()` ya existe en Main. Solo hacen falta el menú y el case:

```java
System.out.println("7. Listar todos los jugadores");   // ① menú
case 7 -> listarTodosLosJugadores();                   // ② switch
```

### A2. Pedir confirmación antes de eliminar

En `eliminar()`, justo después de leer el id y antes de llamar a `delete`:

```java
int id = leerEntero("Id del entrenador a eliminar: ");

String respuesta = leerTexto("¿Seguro que quieres eliminarlo? (S/N): ").toUpperCase();
if (!respuesta.equals("S")) {
    System.out.println("Operación cancelada.");
    return;
}

if (entrenadorDAO.delete(id)) {
    ...
```

### A3. Mostrar el total de resultados en un listado

Al final de `listarEntrenadores()` (o de cualquier listado), usando el tamaño de la lista:

```java
System.out.println("Total: " + entrenadores.size() + " entrenadores.");
```

### A4. Contar heridos de un entrenador sin SQL nuevo

En `listarJugadoresDeEntrenador()`, recorriendo la lista que ya devuelve `findByEntrenador()`:

```java
int heridos = 0;
for (Jugador jugador : jugadores) {
    System.out.println(jugador);
    if (jugador.isHerido()) {
        heridos++;
    }
}
System.out.println("Jugadores heridos: " + heridos + " de " + jugadores.size());
```

### A5. Validaciones de entrada en Main

Ejemplo: no permitir que el nombre tenga menos de 3 letras al añadir un entrenador (en `anadir()`):

```java
String nombre = leerTexto("Nombre: ");
if (nombre.length() < 3) {
    System.out.println("El nombre debe tener al menos 3 caracteres.");
    return;
}
```

Ejemplo: comprobar que el entrenador existe antes de listar (ya lo hace `listarJugadoresDeEntrenador()` con `findById`).

---

## 3. TIPO B – DAO + Main

Hace falta una consulta nueva y el usuario la usa desde el menú. Es el tipo más probable.

### B1. Curar a un jugador (herido = FALSE)

**JugadorDAO** (plantilla 1, copia de `lesionar()`):

```java
public boolean curar(int id) {
    String sql = "UPDATE jugador SET herido = FALSE WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        return statement.executeUpdate() > 0;
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return false;
}
```

**Main:**

```java
System.out.println("7. Curar a un jugador");   // ①
case 7 -> curarJugador();                       // ②

private static void curarJugador() {            // ③
    listarTodosLosJugadores();
    int id = leerEntero("Id del jugador a curar: ");
    if (jugadorDAO.curar(id)) {
        System.out.println("El jugador " + id + " ha sido curado.");
    } else {
        System.out.println("No existe ningún jugador con id " + id);
    }
}
```

Variante: un único método `setHerido(int id, boolean herido)` con `statement.setBoolean(1, herido)` sirve para lesionar y para curar.

### B2. Listar jugadores heridos

**JugadorDAO** (plantilla 2):

```java
public ArrayList<Jugador> findHeridos() {
    String sql = "SELECT * FROM jugador WHERE herido = TRUE ORDER BY id";
    ArrayList<Jugador> jugadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
            jugadores.add(leerJugador(resultSet));
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return jugadores;
}
```

**Main:**

```java
private static void listarHeridos() {
    ArrayList<Jugador> jugadores = jugadorDAO.findHeridos();
    System.out.println("--- Jugadores heridos ---");
    if (jugadores.isEmpty()) {
        System.out.println("No hay jugadores heridos.");
    }
    for (Jugador jugador : jugadores) {
        System.out.println(jugador);
    }
}
```

### B3. Listar jugadores sin entrenador

**JugadorDAO** (plantilla 2):

```java
public ArrayList<Jugador> findSinEntrenador() {
    String sql = "SELECT * FROM jugador WHERE entrenador_id IS NULL ORDER BY id";
    ArrayList<Jugador> jugadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
            jugadores.add(leerJugador(resultSet));
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return jugadores;
}
```

**Main:**

```java
private static void listarSinEntrenador() {
    ArrayList<Jugador> jugadores = jugadorDAO.findSinEntrenador();
    System.out.println("--- Jugadores sin entrenador ---");
    if (jugadores.isEmpty()) {
        System.out.println("Todos los jugadores tienen entrenador.");
    }
    for (Jugador jugador : jugadores) {
        System.out.println(jugador);
    }
}
```

> ⚠️ **Trampa:** `= NULL` no devuelve nunca nada. Siempre `IS NULL` / `IS NOT NULL`.

### B4. Listar jugadores por posición

**JugadorDAO** (plantilla 3):

```java
public ArrayList<Jugador> findByPosicion(String posicion) {
    String sql = "SELECT * FROM jugador WHERE posicion ILIKE ? ORDER BY id";
    ArrayList<Jugador> jugadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, posicion);
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                jugadores.add(leerJugador(resultSet));
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return jugadores;
}
```

**Main:**

```java
private static void listarPorPosicion() {
    String posicion = leerTexto("Posición (Corredor, Línea, Blitzer, Big Guy...): ");
    ArrayList<Jugador> jugadores = jugadorDAO.findByPosicion(posicion);
    System.out.println("--- Jugadores en posición " + posicion + " ---");
    if (jugadores.isEmpty()) {
        System.out.println("No hay jugadores en esa posición.");
    }
    for (Jugador jugador : jugadores) {
        System.out.println(jugador);
    }
}
```

`ILIKE` (PostgreSQL) no distingue mayúsculas: "blitzer" encuentra "Blitzer".

### B5. Buscar entrenadores por nombre (búsqueda parcial)

**EntrenadorDAO** (plantilla 3):

```java
public ArrayList<Entrenador> findByNombre(String texto) {
    String sql = "SELECT * FROM entrenador WHERE nombre ILIKE ? ORDER BY id";
    ArrayList<Entrenador> entrenadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, "%" + texto + "%");
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                entrenadores.add(leerEntrenador(resultSet));
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return entrenadores;
}
```

**Main:**

```java
private static void buscarEntrenador() {
    String texto = leerTexto("Texto a buscar en el nombre: ");
    ArrayList<Entrenador> entrenadores = entrenadorDAO.findByNombre(texto);
    System.out.println("--- Resultados ---");
    if (entrenadores.isEmpty()) {
        System.out.println("No se ha encontrado ningún entrenador.");
    }
    for (Entrenador entrenador : entrenadores) {
        System.out.println(entrenador);
    }
}
```

> ⚠️ Los `%` van en el **valor** del `setString`, nunca dentro del SQL. `'%?%'` no funciona: dentro de comillas el `?` no es un parámetro.

### B6. Modificar un entrenador

**EntrenadorDAO:**

```java
public boolean update(Entrenador entrenador) {
    String sql = "UPDATE entrenador SET nombre = ?, raza = ? WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, entrenador.getNombre());
        statement.setString(2, entrenador.getRaza());
        statement.setInt(3, entrenador.getId());
        return statement.executeUpdate() > 0;
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return false;
}
```

**Main:**

```java
private static void modificarEntrenador() {
    listarEntrenadores();
    int id = leerEntero("Id del entrenador a modificar: ");

    Entrenador entrenador = entrenadorDAO.findById(id);
    if (entrenador == null) {
        System.out.println("No existe ningún entrenador con id " + id);
        return;
    }

    System.out.println("Datos actuales: " + entrenador);
    entrenador.setNombre(leerTexto("Nuevo nombre: "));
    entrenador.setRaza(leerTexto("Nueva raza: "));

    if (entrenadorDAO.update(entrenador)) {
        System.out.println("Entrenador modificado.");
    }
}
```

> ⚠️ El `id` es el **tercer** `?` porque está en el WHERE, al final.

### B7. Modificar un jugador

Necesita `JugadorDAO.findById()` (caso B9) para cargar los datos actuales.

**JugadorDAO:**

```java
public boolean update(Jugador jugador) {
    String sql = "UPDATE jugador SET nombre = ?, posicion = ? WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, jugador.getNombre());
        statement.setString(2, jugador.getPosicion());
        statement.setInt(3, jugador.getId());
        return statement.executeUpdate() > 0;
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return false;
}
```

**Main:**

```java
private static void modificarJugador() {
    listarTodosLosJugadores();
    int id = leerEntero("Id del jugador a modificar: ");

    Jugador jugador = jugadorDAO.findById(id);
    if (jugador == null) {
        System.out.println("No existe ningún jugador con id " + id);
        return;
    }

    System.out.println("Datos actuales: " + jugador);
    jugador.setNombre(leerTexto("Nuevo nombre: "));
    jugador.setPosicion(leerTexto("Nueva posición: "));

    if (jugadorDAO.update(jugador)) {
        System.out.println("Jugador modificado.");
    }
}
```

### B8. Traspasar un jugador a otro entrenador

**JugadorDAO:**

```java
public boolean cambiarEntrenador(int jugadorId, int nuevoEntrenadorId) {
    String sql = "UPDATE jugador SET entrenador_id = ? WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, nuevoEntrenadorId);
        statement.setInt(2, jugadorId);
        return statement.executeUpdate() > 0;
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return false;
}
```

**Main** (comprueba que el entrenador existe, como en `anadir()`):

```java
private static void traspasarJugador() {
    listarTodosLosJugadores();
    int jugadorId = leerEntero("Id del jugador: ");
    listarEntrenadores();
    int entrenadorId = leerEntero("Id del nuevo entrenador: ");

    if (entrenadorDAO.findById(entrenadorId) == null) {
        System.out.println("No existe ningún entrenador con id " + entrenadorId);
        return;
    }
    if (jugadorDAO.cambiarEntrenador(jugadorId, entrenadorId)) {
        System.out.println("Jugador traspasado.");
    } else {
        System.out.println("No existe ningún jugador con id " + jugadorId);
    }
}
```

Sin la comprobación, PostgreSQL daría *violates foreign key constraint*.

### B9. Buscar un jugador por id

**JugadorDAO** (plantilla 4):

```java
public Jugador findById(int id) {
    String sql = "SELECT * FROM jugador WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerJugador(resultSet);
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return null;
}
```

**Main** (como opción propia):

```java
private static void verJugador() {
    int id = leerEntero("Id del jugador: ");
    Jugador jugador = jugadorDAO.findById(id);
    if (jugador == null) {
        System.out.println("No existe ningún jugador con id " + id);
    } else {
        System.out.println(jugador);
    }
}
```

También se usa dentro de otros métodos (B7, o para no lesionar a alguien ya herido):

```java
Jugador jugador = jugadorDAO.findById(id);
if (jugador != null && jugador.isHerido()) {
    System.out.println("Ese jugador ya está herido.");
    return;
}
```

### B10. Contar los jugadores de un entrenador

**EntrenadorDAO** (plantilla 5):

```java
public int contarJugadores(int entrenadorId) {
    String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, entrenadorId);
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return 0;
}
```

**Main:**

```java
private static void contarJugadores() {
    listarEntrenadores();
    int id = leerEntero("Id del entrenador: ");

    Entrenador entrenador = entrenadorDAO.findById(id);
    if (entrenador == null) {
        System.out.println("No existe ningún entrenador con id " + id);
        return;
    }
    System.out.println(entrenador.getNombre() + " tiene "
            + entrenadorDAO.contarJugadores(id) + " jugadores.");
}
```

### B11. Poner a cero (o restar) los partidos de un entrenador

**EntrenadorDAO** (plantilla 1):

```java
public boolean reiniciarPartidos(int id) {
    String sql = "UPDATE entrenador SET n_partidos = 0 WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, id);
        return statement.executeUpdate() > 0;
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return false;
}
```

Para **restar uno sin bajar de 0**: `UPDATE entrenador SET n_partidos = n_partidos - 1 WHERE id = ? AND n_partidos > 0`.

**Main:**

```java
private static void reiniciarPartidos() {
    listarEntrenadores();
    int id = leerEntero("Id del entrenador: ");
    if (entrenadorDAO.reiniciarPartidos(id)) {
        System.out.println("Partidos puestos a 0.");
    } else {
        System.out.println("No existe ningún entrenador con id " + id);
    }
}
```

### B12. Entrenador con más partidos

**EntrenadorDAO** (plantilla 4 sin parámetro):

```java
public Entrenador findMasPartidos() {
    String sql = "SELECT * FROM entrenador ORDER BY n_partidos DESC LIMIT 1";
    try (PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet resultSet = statement.executeQuery()) {
        if (resultSet.next()) {
            return leerEntrenador(resultSet);
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return null;
}
```

**Main:**

```java
private static void mostrarMasPartidos() {
    Entrenador entrenador = entrenadorDAO.findMasPartidos();
    if (entrenador == null) {
        System.out.println("No hay entrenadores.");
    } else {
        System.out.println("Entrenador con más partidos: " + entrenador);
    }
}
```

`DESC` = de mayor a menor; `LIMIT 1` = solo la primera fila. Para el de **menos** partidos, `ASC`.

### B13. Borrar todos los jugadores heridos

**JugadorDAO** (devuelve cuántos ha borrado):

```java
public int deleteHeridos() {
    String sql = "DELETE FROM jugador WHERE herido = TRUE";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        return statement.executeUpdate();
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return 0;
}
```

**Main:**

```java
private static void borrarHeridos() {
    int borrados = jugadorDAO.deleteHeridos();
    System.out.println("Se han eliminado " + borrados + " jugadores heridos.");
}
```

Aquí no hay `?` porque no hay parámetros. `executeUpdate()` devuelve el número de filas borradas.

---

## 4. TIPO C – Solo el DAO

Cambia el funcionamiento interno de un método que ya existe; el menú no cambia.

### C1. No permitir jugar contra uno mismo también en el DAO

Hoy lo impide solo Main. Sin esto, `jugarPartido(1, 1)` llamado directamente sumaría **2** partidos al entrenador 1. Al principio de `EntrenadorDAO.jugarPartido()`:

```java
public boolean jugarPartido(int idLocal, int idVisitante) {
    if (idLocal == idVisitante) {
        return false;
    }
    String sql = "UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?";
    ...
```

### C2. Ordenar los listados por nombre

En `findAll()` de cualquiera de los dos DAO:

```java
String sql = "SELECT * FROM entrenador ORDER BY nombre";
```

Otras variantes: `ORDER BY n_partidos DESC` (más partidos primero), `ORDER BY raza, nombre` (por raza y dentro de cada raza por nombre).

### C3. Que lesionar solo funcione si el jugador no estaba herido

En `JugadorDAO.lesionar()`:

```java
String sql = "UPDATE jugador SET herido = TRUE WHERE id = ? AND herido = FALSE";
```

Si ya estaba herido, `executeUpdate()` devuelve 0 y el método devuelve `false`. Conviene ajustar el mensaje de Main: "No existe ese jugador o ya estaba herido".

---

## 5. TIPO D – Modelo + DAO (+ Main)

Se guarda o se muestra un dato nuevo en los objetos.

### D1. Cambiar cómo se imprime un jugador o entrenador

Solo el `toString()` del modelo. Ejemplo en `Entrenador.java`:

```java
@Override
public String toString() {
    return String.format("[%d] %s (%s) - %d partidos", id, nombre, raza, nPartidos);
}
```

`%d` = entero, `%s` = texto, `%-25s` = texto alineado a la izquierda con 25 de ancho.

### D2. Mostrar el nombre del entrenador en vez de su id

**① Jugador.java** (atributo nuevo, no es una columna de la tabla):

```java
private String nombreEntrenador;

public String getNombreEntrenador() { return nombreEntrenador; }
public void setNombreEntrenador(String nombreEntrenador) { this.nombreEntrenador = nombreEntrenador; }
```

Y en el `toString()`, cambiar la parte del entrenador:

```java
nombreEntrenador != null ? nombreEntrenador
        : (entrenadorId == null ? "sin entrenador" : entrenadorId)
```

**② JugadorDAO.java** (método nuevo con JOIN):

```java
public ArrayList<Jugador> findAllConEntrenador() {
    String sql = "SELECT j.*, e.nombre AS nombre_entrenador "
               + "FROM jugador j LEFT JOIN entrenador e ON j.entrenador_id = e.id "
               + "ORDER BY j.id";
    ArrayList<Jugador> jugadores = new ArrayList<>();

    try (PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
            Jugador jugador = leerJugador(resultSet);
            jugador.setNombreEntrenador(resultSet.getString("nombre_entrenador"));
            jugadores.add(jugador);
        }
    } catch (SQLException sqle) {
        mostrarError(sqle);
    }
    return jugadores;
}
```

**③ Main.java:** en `listarTodosLosJugadores()`, cambiar `jugadorDAO.findAll()` por `jugadorDAO.findAllConEntrenador()`.

- `LEFT JOIN` para que salgan también los jugadores sin entrenador (con `nombre_entrenador` NULL).
- `AS nombre_entrenador` porque las dos tablas tienen una columna `nombre` y hay que distinguirlas.
- No se toca `leerJugador()` porque las otras consultas no traen esa columna.

---

## 6. Chuleta

| Te piden… | Tipo | Copia de… | Ejecución |
|---|---|---|---|
| Opción que usa un método existente | A | — | — |
| Confirmación, validación, totales | A | — | — |
| Cambiar un campo por id | B | `lesionar()` | `executeUpdate() > 0` |
| Cambiar varios campos | B | `update()` (B6) | `executeUpdate() > 0` |
| Listar con filtro fijo | B | `findAll()` + WHERE | `executeQuery()` + `while` |
| Listar con filtro del usuario | B | `findByEntrenador()` | `executeQuery()` + `while` |
| Buscar uno | B | `findById()` | `executeQuery()` + `if` |
| Contar / sumar / máximo | B | plantilla 5 | `getInt(1)` |
| Borrar varios | B | B13 | `executeUpdate()` |
| Cambiar orden o condición interna | C | método existente | — |
| Dato nuevo en el objeto | D | D2 | JOIN + setter |

## 7. Errores típicos al modificar

| Error | Causa | Solución |
|---|---|---|
| `cannot find symbol` | método o variable mal escrito, o falta un import | revisar nombre / añadir `import` |
| `';' expected` / `reached end of file while parsing` | falta un `;` o una `}` | revisar la línea indicada y la anterior |
| `missing return statement` | el método no devuelve nada en algún camino | añadir el `return` final (`false`, `null`, `0`…) |
| `The column index is out of range` | más `setX` que `?`, o empezar en 0 | contar los `?` y empezar en 1 |
| `column "xxx" does not exist` | nombre de columna mal escrito | comprobar en DBeaver |
| `violates foreign key constraint` | el `entrenador_id` no existe | validar antes con `findById` |
| `No results were returned by the query` | `executeQuery()` con un UPDATE/DELETE | usar `executeUpdate()` |
| El cambio "no hace nada" | no se ha recompilado | ejecutar con `run.bat` o ▶ |
| La opción nueva no aparece | falta la línea en `mostrarMenu()` o el `case` | revisar los 3 sitios de Main |
