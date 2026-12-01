# 20 métodos extra (2ª parte) – Blood Bowl JDBC

Ejercicios 21 a 40. Distintos de los de MODIFICACIONES_EXAMEN, de los 20 primeros extra y de los practicados. Todos compilados sobre una copia del proyecto.

## Cómo usar este documento

### Igual que la primera parte

- Cada método indica **tipo**, **archivo** y **de qué método se copia**.
- Para el menú: una línea en `mostrarMenu()` antes de "0. Salir" y un `case N -> metodoDeMain();` antes de "case 0".
- El método del DAO va dentro de la clase del DAO; el de Main, antes de `// ---------- Lectura de teclado`.

### Lo nuevo en esta parte

| Novedad | Ejercicios |
|---|---|
| Poner un campo a NULL | 21 |
| `NOT` para invertir un boolean | 22 |
| Reutilizar `add()` con entrenador `null` (solo Main) | 24 |
| `MAX`, `AVG` y devolver `double` | 28, 29 |
| Dos `?` de tipos distintos (int + String) | 30, 38 |
| `JOIN` + `GROUP BY` | 35, 36 |
| `NOT EXISTS` | 37 |
| `BETWEEN` | 39 |
| `DISTINCT` y lista de `String` | 40 |

### Índice

| # | Ejercicio | Tipo | DAO |
|---|---|---|---|
| 21 | Dejar a un jugador sin entrenador | sí/no | JugadorDAO |
| 22 | Cambiar el estado de lesión (si está herido se cura y al revés) | sí/no | JugadorDAO |
| 23 | Fijar los partidos de un entrenador a un valor | sí/no | EntrenadorDAO |
| 24 | Añadir un jugador sin entrenador (agente libre) | sí/no | solo Main |
| 25 | Borrar un jugador por su nombre | sí/no | JugadorDAO |
| 26 | Contar jugadores de una posición | cuántos | JugadorDAO |
| 27 | Contar todos los entrenadores | cuántos | EntrenadorDAO |
| 28 | Máximo de partidos jugados | cuántos | EntrenadorDAO |
| 29 | Media de partidos (double) | cuántos | EntrenadorDAO |
| 30 | Contar heridos de un entrenador en una posición | cuántos | JugadorDAO |
| 31 | Renombrar una posición en todos los jugadores | cuántos | JugadorDAO |
| 32 | Borrar los jugadores sin entrenador | cuántos | JugadorDAO |
| 33 | Último jugador añadido | uno | JugadorDAO |
| 34 | Buscar jugador por nombre exacto | uno | JugadorDAO |
| 35 | Entrenador con más jugadores | uno | EntrenadorDAO |
| 36 | Jugadores cuyos entrenadores son de una raza | varios | JugadorDAO |
| 37 | Entrenadores sin jugadores | varios | EntrenadorDAO |
| 38 | Jugadores de un entrenador en una posición | varios | JugadorDAO |
| 39 | Entrenadores entre X e Y partidos | varios | EntrenadorDAO |
| 40 | Lista de razas distintas | varios | EntrenadorDAO |

---

## TIPO SÍ/NO – devuelven boolean

Base: `lesionar()` → `return statement.executeUpdate() > 0;` y `return false;`.

### 21. Dejar a un jugador sin entrenador

Tipo: sí/no · Archivo: JugadorDAO · Copia de: `lesionar()`

```java
// JugadorDAO
    public boolean quitarEntrenador(int id) {
        String sql = "UPDATE jugador SET entrenador_id = NULL WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }
```

```java
// Main
    private static void liberarJugador() {
        listarTodosLosJugadores();
        int id = leerEntero("Id del jugador a dejar libre: ");
        if (jugadorDAO.quitarEntrenador(id)) {
            System.out.println("El jugador " + id + " ya no tiene entrenador.");
        } else {
            System.out.println("No existe ningún jugador con id " + id);
        }
    }
```

`NULL` se escribe directamente en el SQL porque siempre es el mismo valor (como `TRUE` en `lesionar`). Si el valor lo eligiera el usuario y pudiera ser null, se usaría `statement.setNull(1, Types.INTEGER)`.

### 22. Cambiar el estado de lesión (alternar)

Tipo: sí/no · Archivo: JugadorDAO · Copia de: `lesionar()`

```java
// JugadorDAO
    public boolean alternarHerido(int id) {
        String sql = "UPDATE jugador SET herido = NOT herido WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }
```

```java
// Main
    private static void alternarLesion() {
        listarTodosLosJugadores();
        int id = leerEntero("Id del jugador: ");
        if (jugadorDAO.alternarHerido(id)) {
            System.out.println("Estado de lesión cambiado.");
        } else {
            System.out.println("No existe ningún jugador con id " + id);
        }
    }
```

`NOT herido` invierte el valor actual: si era TRUE pasa a FALSE y al revés.

### 23. Fijar los partidos de un entrenador a un valor

Tipo: sí/no · Archivo: EntrenadorDAO · Copia de: `cambiarRaza()` (dos `?`, ahora los dos números)

```java
// EntrenadorDAO
    public boolean fijarPartidos(int id, int partidos) {
        String sql = "UPDATE entrenador SET n_partidos = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, partidos);
            statement.setInt(2, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }
```

```java
// Main
    private static void fijarPartidosEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");
        int partidos = leerEntero("Número de partidos: ");

        if (partidos < 0) {
            System.out.println("El número de partidos no puede ser negativo.");
            return;
        }
        if (entrenadorDAO.fijarPartidos(id, partidos)) {
            System.out.println("Partidos actualizados.");
        } else {
            System.out.println("No existe ningún entrenador con id " + id);
        }
    }
```

### 24. Añadir un jugador sin entrenador (agente libre)

Tipo: sí/no · Archivo: **ninguno nuevo** · Usa: `jugadorDAO.add()`, que ya acepta entrenador `null` gracias al `setNull`

```java
// Main
    private static void anadirAgenteLibre() {
        String nombre = leerTexto("Nombre: ");
        String posicion = leerTexto("Posición: ");

        int id = jugadorDAO.add(new Jugador(nombre, posicion, false, null));
        if (id != -1) {
            System.out.println("Agente libre creado con id " + id);
        }
    }
```

El cuarto parámetro es `null` (por eso `entrenadorId` es `Integer`). Dentro de `add()`, el `if (jugador.getEntrenadorId() == null)` hace `setNull`. No hay que tocar el DAO.

### 25. Borrar un jugador por su nombre

Tipo: sí/no · Archivo: JugadorDAO · Copia de: `delete()`

```java
// JugadorDAO
    public boolean deleteByNombre(String nombre) {
        String sql = "DELETE FROM jugador WHERE nombre = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }
```

```java
// Main
    private static void borrarJugadorPorNombre() {
        String nombre = leerTexto("Nombre exacto del jugador: ");
        if (jugadorDAO.deleteByNombre(nombre)) {
            System.out.println("Jugador eliminado.");
        } else {
            System.out.println("No existe ningún jugador llamado " + nombre);
        }
    }
```

Igual que `delete(int id)`, pero el `?` es texto → `setString` y parámetro `String`.

---

## TIPO CUÁNTOS – devuelven int (o double)

- UPDATE / DELETE → `return statement.executeUpdate();`
- SELECT COUNT / SUM / MAX → `executeQuery` + `if` + `return resultSet.getInt(1);`

### 26. Contar jugadores de una posición

Tipo: cuántos · Archivo: JugadorDAO · Copia de: `contarJugadoresporEntrenador()`

```java
// JugadorDAO
    public int contarPorPosicion(String posicion) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE posicion ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, posicion);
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

```java
// Main
    private static void contarJugadoresPosicion() {
        String posicion = leerTexto("Posición: ");
        int total = jugadorDAO.contarPorPosicion(posicion);
        System.out.println("Hay " + total + " jugadores en la posición " + posicion + ".");
    }
```

### 27. Contar todos los entrenadores

Tipo: cuántos (sin `?`) · Archivo: EntrenadorDAO · Copia de: `contarHeridos()` (extra 8)

```java
// EntrenadorDAO
    public int contarEntrenadores() {
        String sql = "SELECT COUNT(*) FROM entrenador";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void mostrarNumeroEntrenadores() {
        System.out.println("La liga tiene " + entrenadorDAO.contarEntrenadores() + " entrenadores.");
    }
```

### 28. Máximo de partidos jugados

Tipo: cuántos (MAX sin `?`) · Archivo: EntrenadorDAO · Copia de: ejercicio 27

```java
// EntrenadorDAO
    public int maxPartidos() {
        String sql = "SELECT COALESCE(MAX(n_partidos), 0) FROM entrenador";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void mostrarMaxPartidos() {
        System.out.println("Récord de partidos de un entrenador: " + entrenadorDAO.maxPartidos());
    }
```

`MAX` = el mayor valor de la columna; `MIN` = el menor. `COALESCE(..., 0)` por si la tabla está vacía.

### 29. Media de partidos (double)

Tipo: cuántos con decimales · Archivo: EntrenadorDAO · Copia de: ejercicio 28 cambiando `int` por `double`

```java
// EntrenadorDAO
    public double mediaPartidos() {
        String sql = "SELECT COALESCE(AVG(n_partidos), 0) FROM entrenador";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getDouble(1);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void mostrarMediaPartidos() {
        double media = entrenadorDAO.mediaPartidos();
        System.out.println(String.format("Media de partidos por entrenador: %.2f", media));
    }
```

Tres cambios respecto a un método `int`: cabecera `double`, `getDouble(1)` y variable `double` en Main. `%.2f` muestra 2 decimales.

### 30. Contar heridos de un entrenador en una posición

Tipo: cuántos (dos `?` de tipos distintos) · Archivo: JugadorDAO · Copia de: `contarJugadoresporEntrenador()`

```java
// JugadorDAO
    public int contarHeridosPosicion(int entrenadorId, String posicion) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ? AND posicion ILIKE ? AND herido = TRUE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);
            statement.setString(2, posicion);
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

```java
// Main
    private static void contarHeridosDePosicion() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");

        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        String posicion = leerTexto("Posición: ");
        int heridos = jugadorDAO.contarHeridosPosicion(id, posicion);
        System.out.println(entrenador.getNombre() + " tiene " + heridos + " " + posicion + " heridos.");
    }
```

Dos `?`: el 1 es el id (`setInt`), el 2 es la posición (`setString`). El orden de los `set` sigue el orden de los `?` en el SQL. `herido = TRUE` va fijo, sin `?`.

### 31. Renombrar una posición en todos los jugadores

Tipo: cuántos (UPDATE de varias filas) · Archivo: JugadorDAO · Copia de: `curarJugadoresEntrenador()`

```java
// JugadorDAO
    public int renombrarPosicion(String antigua, String nueva) {
        String sql = "UPDATE jugador SET posicion = ? WHERE posicion = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nueva);
            statement.setString(2, antigua);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void renombrarPosicionJugadores() {
        String antigua = leerTexto("Posición actual (ej. Línea): ");
        String nueva = leerTexto("Nuevo nombre (ej. Lineman): ");
        int cambiados = jugadorDAO.renombrarPosicion(antigua, nueva);
        System.out.println("Se ha cambiado la posición de " + cambiados + " jugadores.");
    }
```

> ⚠️ Orden de los `?`: el primero es el del `SET` (la **nueva**), el segundo el del `WHERE` (la **antigua**). Aunque en la cabecera vayan al revés.

### 32. Borrar los jugadores sin entrenador

Tipo: cuántos (DELETE sin `?`) · Archivo: JugadorDAO · Copia de: `deleteSinPartidos()` (extra 7)

```java
// JugadorDAO
    public int deleteSinEntrenador() {
        String sql = "DELETE FROM jugador WHERE entrenador_id IS NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void borrarJugadoresSinEntrenador() {
        String respuesta = leerTexto("¿Borrar todos los jugadores sin entrenador? (S/N): ").toUpperCase();
        if (!respuesta.equals("S")) {
            System.out.println("Operación cancelada.");
            return;
        }
        int borrados = jugadorDAO.deleteSinEntrenador();
        System.out.println("Se han borrado " + borrados + " jugadores sin entrenador.");
    }
```

---

## TIPO UNO – devuelven un objeto (o null)

Base: `findById()` → `if (resultSet.next()) { return leerX(resultSet); }` y `return null;`.

### 33. Último jugador añadido

Tipo: uno (sin `?`) · Archivo: JugadorDAO · Copia de: `findMenosPartidos()` (extra 13)

```java
// JugadorDAO
    public Jugador findUltimo() {
        String sql = "SELECT * FROM jugador ORDER BY id DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerJugador(resultSet);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return null;
    }
```

```java
// Main
    private static void mostrarUltimoJugador() {
        Jugador jugador = jugadorDAO.findUltimo();
        if (jugador == null) {
            System.out.println("No hay jugadores.");
        } else {
            System.out.println("Último fichaje: " + jugador);
        }
    }
```

El id es SERIAL (va subiendo), así que el id más alto es el último añadido.

### 34. Buscar jugador por nombre exacto

Tipo: uno (con texto) · Archivo: JugadorDAO · Copia de: `findByNombre()` de entrenador (extra 14)

```java
// JugadorDAO
    public Jugador findByNombreExacto(String nombre) {
        String sql = "SELECT * FROM jugador WHERE nombre ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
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

```java
// Main
    private static void buscarJugadorExacto() {
        String nombre = leerTexto("Nombre del jugador: ");
        Jugador jugador = jugadorDAO.findByNombreExacto(nombre);
        if (jugador == null) {
            System.out.println("No existe ningún jugador llamado " + nombre);
            return;
        }
        System.out.println(jugador);
        System.out.println(jugador.isHerido() ? "Está lesionado." : "Está disponible.");
    }
```

### 35. Entrenador con más jugadores

Tipo: uno (JOIN + GROUP BY) · Archivo: EntrenadorDAO · Copia de: `findMenosPartidos()` (extra 13)

```java
// EntrenadorDAO
    public Entrenador findConMasJugadores() {
        String sql = "SELECT e.* FROM entrenador e "
                   + "JOIN jugador j ON j.entrenador_id = e.id "
                   + "GROUP BY e.id "
                   + "ORDER BY COUNT(j.id) DESC LIMIT 1";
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

```java
// Main
    private static void mostrarEntrenadorConMasJugadores() {
        Entrenador entrenador = entrenadorDAO.findConMasJugadores();
        if (entrenador == null) {
            System.out.println("Ningún entrenador tiene jugadores.");
        } else {
            System.out.println("Plantilla más grande: " + entrenador);
        }
    }
```

- `JOIN` une cada jugador con su entrenador.
- `GROUP BY e.id` junta las filas de cada entrenador.
- `ORDER BY COUNT(j.id) DESC LIMIT 1` se queda con el que tiene más.
- `SELECT e.*` devuelve solo las columnas del entrenador, así `leerEntrenador` funciona igual.

---

## TIPO VARIOS – devuelven una lista

Base: `findByEntrenador()` (con `?`) o `findAll()` (sin `?`).

### 36. Jugadores cuyos entrenadores son de una raza

Tipo: varios (JOIN con texto) · Archivo: JugadorDAO · Copia de: `findByEntrenador()`

```java
// JugadorDAO
    public ArrayList<Jugador> findByRazaEntrenador(String raza) {
        String sql = "SELECT j.* FROM jugador j "
                   + "JOIN entrenador e ON j.entrenador_id = e.id "
                   + "WHERE e.raza ILIKE ? ORDER BY j.id";
        ArrayList<Jugador> jugadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, raza);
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

```java
// Main
    private static void listarJugadoresPorRazaEntrenador() {
        String raza = leerTexto("Raza del entrenador: ");
        ArrayList<Jugador> jugadores = jugadorDAO.findByRazaEntrenador(raza);

        System.out.println("--- Jugadores de entrenadores " + raza + " ---");
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }
```

`j` y `e` son alias (nombres cortos) de las tablas. `SELECT j.*` → solo columnas del jugador, así `leerJugador` funciona igual.

### 37. Entrenadores sin jugadores

Tipo: varios (NOT EXISTS, sin `?`) · Archivo: EntrenadorDAO · Copia de: `findAll()`

```java
// EntrenadorDAO
    public ArrayList<Entrenador> findSinJugadores() {
        String sql = "SELECT * FROM entrenador e "
                   + "WHERE NOT EXISTS (SELECT 1 FROM jugador j WHERE j.entrenador_id = e.id) "
                   + "ORDER BY e.id";
        ArrayList<Entrenador> entrenadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                entrenadores.add(leerEntrenador(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return entrenadores;
    }
```

```java
// Main
    private static void listarEntrenadoresSinJugadores() {
        ArrayList<Entrenador> entrenadores = entrenadorDAO.findSinJugadores();
        System.out.println("--- Entrenadores sin jugadores ---");
        if (entrenadores.isEmpty()) {
            System.out.println("Todos los entrenadores tienen jugadores.");
        }
        for (Entrenador entrenador : entrenadores) {
            System.out.println(entrenador);
        }
    }
```

`NOT EXISTS (subconsulta)`: se queda con los entrenadores para los que la subconsulta no encuentra ningún jugador.

### 38. Jugadores de un entrenador en una posición

Tipo: varios (dos `?` de tipos distintos) · Archivo: JugadorDAO · Copia de: `findByEntrenador()`

```java
// JugadorDAO
    public ArrayList<Jugador> findByEntrenadorYPosicion(int entrenadorId, String posicion) {
        String sql = "SELECT * FROM jugador WHERE entrenador_id = ? AND posicion ILIKE ? ORDER BY id";
        ArrayList<Jugador> jugadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);
            statement.setString(2, posicion);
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

```java
// Main
    private static void listarPosicionDeEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");

        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        String posicion = leerTexto("Posición: ");
        ArrayList<Jugador> jugadores = jugadorDAO.findByEntrenadorYPosicion(id, posicion);
        System.out.println("--- " + posicion + " de " + entrenador.getNombre() + " ---");
        if (jugadores.isEmpty()) {
            System.out.println("No tiene jugadores en esa posición.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }
```

### 39. Entrenadores entre X e Y partidos

Tipo: varios (BETWEEN, dos `?`) · Archivo: EntrenadorDAO · Copia de: `findConMasPartidos()` (extra 16)

```java
// EntrenadorDAO
    public ArrayList<Entrenador> findEntrePartidos(int minimo, int maximo) {
        String sql = "SELECT * FROM entrenador WHERE n_partidos BETWEEN ? AND ? ORDER BY n_partidos";
        ArrayList<Entrenador> entrenadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, minimo);
            statement.setInt(2, maximo);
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

```java
// Main
    private static void listarEntrenadoresEntrePartidos() {
        int minimo = leerEntero("Mínimo de partidos: ");
        int maximo = leerEntero("Máximo de partidos: ");

        if (minimo > maximo) {
            System.out.println("El mínimo no puede ser mayor que el máximo.");
            return;
        }

        ArrayList<Entrenador> entrenadores = entrenadorDAO.findEntrePartidos(minimo, maximo);
        System.out.println("--- Entre " + minimo + " y " + maximo + " partidos ---");
        if (entrenadores.isEmpty()) {
            System.out.println("Ninguno.");
        }
        for (Entrenador entrenador : entrenadores) {
            System.out.println(entrenador);
        }
    }
```

`BETWEEN ? AND ?` incluye los dos extremos (es lo mismo que `>= ? AND <= ?`).

### 40. Lista de razas distintas

Tipo: varios (lista de String, DISTINCT) · Archivo: EntrenadorDAO · Copia de: `findAll()` cambiando el tipo de la lista

```java
// EntrenadorDAO
    public ArrayList<String> findRazas() {
        String sql = "SELECT DISTINCT raza FROM entrenador WHERE raza IS NOT NULL ORDER BY raza";
        ArrayList<String> razas = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                razas.add(resultSet.getString("raza"));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return razas;
    }
```

```java
// Main
    private static void listarRazas() {
        ArrayList<String> razas = entrenadorDAO.findRazas();
        System.out.println("--- Razas de la liga ---");
        for (String raza : razas) {
            System.out.println("- " + raza);
        }
    }
```

- `DISTINCT` quita los repetidos (si hay tres orcos, "orco" sale una vez).
- La lista es de `String`, no de `Entrenador`: en vez de `leerEntrenador` se lee la columna directamente con `getString("raza")`.

---

## Resumen de lo nuevo

| Quiero… | SQL / Java |
|---|---|
| Vaciar un campo | `SET columna = NULL` |
| Invertir un boolean | `SET herido = NOT herido` |
| Mayor / menor / media | `MAX(col)`, `MIN(col)`, `AVG(col)` (media → `double` + `getDouble(1)`) |
| Evitar NULL en SUM/MAX/AVG | `COALESCE(SUM(col), 0)` |
| Rango incluido | `col BETWEEN ? AND ?` |
| Sin repetidos | `SELECT DISTINCT col` |
| Datos de otra tabla en el WHERE | `JOIN otra ON ... WHERE otra.col = ?` y `SELECT tabla.*` |
| Los que no tienen relacionados | `WHERE NOT EXISTS (SELECT 1 FROM ... WHERE ...)` |
| Lista de textos | `ArrayList<String>` + `getString("col")` |
| Varios `?` | un `set` por cada uno, en el orden en que aparecen en el SQL |
