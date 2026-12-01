# 20 métodos extra – Blood Bowl JDBC

Veinte modificaciones más, distintas de las de MODIFICACIONES_EXAMEN y de los ejercicios practicados. Todas compiladas y comprobadas sobre una copia del proyecto.

## Cómo usar este documento

### Cada método indica

- **Tipo**: sí/no (`boolean`), cuántos (`int`), uno (objeto) o varios (lista).
- **Archivo**: en qué DAO va.
- **Copia de**: qué método de tu práctica sirve de base.
- El **SQL**, el método del **DAO** y el método de **Main**.

### Para añadirlo al menú (siempre igual)

```java
// en mostrarMenu(), antes de "0. Salir"
System.out.println("13. Texto de la opción");

// en el switch, antes de "case 0"
case 13 -> nombreDelMetodoDeMain();
```

El método del DAO va **dentro de la clase del DAO**, debajo de otro método. El método de Main va antes de `// ---------- Lectura de teclado`.

### Índice

| # | Ejercicio | Tipo | DAO |
|---|---|---|---|
| 1 | Cambiar la posición de un jugador | sí/no | JugadorDAO |
| 2 | Cambiar el nombre de un entrenador | sí/no | EntrenadorDAO |
| 3 | Sumar varios partidos a un entrenador | sí/no | EntrenadorDAO |
| 4 | Restar un partido (sin bajar de 0) | sí/no | EntrenadorDAO |
| 5 | Lesionar a todo un equipo | cuántos | JugadorDAO |
| 6 | Borrar todos los jugadores de un entrenador | cuántos | JugadorDAO |
| 7 | Borrar entrenadores sin partidos | cuántos | EntrenadorDAO |
| 8 | Contar todos los jugadores heridos | cuántos | JugadorDAO |
| 9 | Contar entrenadores de una raza | cuántos | EntrenadorDAO |
| 10 | Total de partidos de la liga (SUM) | cuántos | EntrenadorDAO |
| 11 | Contar jugadores sin entrenador | cuántos | JugadorDAO |
| 12 | Asignar entrenador a los jugadores sin equipo | cuántos | JugadorDAO |
| 13 | Entrenador con menos partidos | uno | EntrenadorDAO |
| 14 | Buscar entrenador por nombre exacto | uno | EntrenadorDAO |
| 15 | Ver el entrenador de un jugador | uno | (usa métodos ya hechos) |
| 16 | Entrenadores con más de X partidos | varios | EntrenadorDAO |
| 17 | Jugadores sanos de un entrenador | varios | JugadorDAO |
| 18 | Buscar jugadores por nombre (parcial) | varios | JugadorDAO |
| 19 | Ranking de entrenadores por partidos | varios | EntrenadorDAO |
| 20 | Jugadores ordenados por posición y nombre | varios | JugadorDAO |

---

## TIPO SÍ/NO – devuelven boolean

Base: `JugadorDAO.lesionar()` → `return statement.executeUpdate() > 0;` y `return false;` al final.
En Main: `if (dao.metodo(...)) { ok } else { no existe }`.

### 1. Cambiar la posición de un jugador

Tipo: sí/no · Archivo: JugadorDAO · Copia de: `lesionar()` + `cambiarRaza()`

```java
// JugadorDAO
    public boolean cambiarPosicion(int id, String nuevaPosicion) {
        String sql = "UPDATE jugador SET posicion = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nuevaPosicion);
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
    private static void cambiarPosicionJugador() {
        listarTodosLosJugadores();
        int id = leerEntero("Id del jugador: ");
        String nuevaPosicion = leerTexto("Nueva posición: ");

        if (jugadorDAO.cambiarPosicion(id, nuevaPosicion)) {
            System.out.println("Posición actualizada.");
        } else {
            System.out.println("No existe ningún jugador con id " + id);
        }
    }
```

### 2. Cambiar el nombre de un entrenador

Tipo: sí/no · Archivo: EntrenadorDAO · Copia de: `cambiarRaza()`

```java
// EntrenadorDAO
    public boolean cambiarNombre(int id, String nuevoNombre) {
        String sql = "UPDATE entrenador SET nombre = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nuevoNombre);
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
    private static void cambiarNombreEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");
        String nuevoNombre = leerTexto("Nuevo nombre: ");

        if (entrenadorDAO.cambiarNombre(id, nuevoNombre)) {
            System.out.println("Nombre actualizado.");
        } else {
            System.out.println("No existe ningún entrenador con id " + id);
        }
    }
```

### 3. Sumar varios partidos a un entrenador

Tipo: sí/no · Archivo: EntrenadorDAO · Copia de: `cambiarRaza()` (dos `?`, los dos números)

```java
// EntrenadorDAO
    public boolean sumarPartidos(int id, int cantidad) {
        String sql = "UPDATE entrenador SET n_partidos = n_partidos + ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cantidad);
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
    private static void sumarPartidosEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");
        int cantidad = leerEntero("¿Cuántos partidos quieres sumar? ");

        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que 0.");
            return;
        }
        if (entrenadorDAO.sumarPartidos(id, cantidad)) {
            System.out.println("Se han sumado " + cantidad + " partidos.");
        } else {
            System.out.println("No existe ningún entrenador con id " + id);
        }
    }
```

`n_partidos = n_partidos + ?` coge el valor actual y le suma lo que diga el `?`.

### 4. Restar un partido (sin bajar de 0)

Tipo: sí/no · Archivo: EntrenadorDAO · Copia de: `lesionar()`

```java
// EntrenadorDAO
    public boolean restarPartido(int id) {
        String sql = "UPDATE entrenador SET n_partidos = n_partidos - 1 WHERE id = ? AND n_partidos > 0";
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
    private static void restarPartidoEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");
        if (entrenadorDAO.restarPartido(id)) {
            System.out.println("Se ha restado un partido.");
        } else {
            System.out.println("No existe ese entrenador o ya tiene 0 partidos.");
        }
    }
```

`AND n_partidos > 0` hace que, si ya tiene 0, el UPDATE no cambie ninguna fila → devuelve `false`.

---

## TIPO CUÁNTOS – devuelven int

Dos formas según el SQL:

- **UPDATE / DELETE** → `return statement.executeUpdate();` (sin `> 0`). Base: `curarJugadoresEntrenador()`.
- **SELECT COUNT / SUM** → `executeQuery` + `if (resultSet.next())` + `return resultSet.getInt(1);`. Base: `contarJugadoresporEntrenador()`.

Las dos con `return 0;` al final.

### 5. Lesionar a todo un equipo

Tipo: cuántos (UPDATE) · Archivo: JugadorDAO · Copia de: `curarJugadoresEntrenador()`

```java
// JugadorDAO
    public int lesionarEquipo(int entrenadorId) {
        String sql = "UPDATE jugador SET herido = TRUE WHERE entrenador_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void lesionarEquipoEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");

        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        int lesionados = jugadorDAO.lesionarEquipo(id);
        System.out.println("Se han lesionado " + lesionados + " jugadores de " + entrenador.getNombre() + ".");
    }
```

### 6. Borrar todos los jugadores de un entrenador

Tipo: cuántos (DELETE) · Archivo: JugadorDAO · Copia de: `curarJugadoresEntrenador()`

```java
// JugadorDAO
    public int deleteByEntrenador(int entrenadorId) {
        String sql = "DELETE FROM jugador WHERE entrenador_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void borrarJugadoresEntrenador() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");

        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        String respuesta = leerTexto("¿Seguro que quieres borrar todos sus jugadores? (S/N): ").toUpperCase();
        if (!respuesta.equals("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        int borrados = jugadorDAO.deleteByEntrenador(id);
        System.out.println("Se han borrado " + borrados + " jugadores de " + entrenador.getNombre() + ".");
    }
```

### 7. Borrar entrenadores sin partidos

Tipo: cuántos (DELETE sin `?`) · Archivo: EntrenadorDAO · Copia de: `curarJugadoresEntrenador()` quitando el `setInt`

```java
// EntrenadorDAO
    public int deleteSinPartidos() {
        String sql = "DELETE FROM entrenador WHERE n_partidos = 0";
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
    private static void borrarEntrenadoresSinPartidos() {
        int borrados = entrenadorDAO.deleteSinPartidos();
        System.out.println("Se han borrado " + borrados + " entrenadores sin partidos.");
    }
```

Sin `?` → sin `setX` y sin parámetros en la cabecera. Sus jugadores se quedan con `entrenador_id = NULL` (ON DELETE SET NULL).

### 8. Contar todos los jugadores heridos

Tipo: cuántos (COUNT sin `?`) · Archivo: JugadorDAO · Copia de: `contarJugadoresporEntrenador()` quitando el `setInt`

```java
// JugadorDAO
    public int contarHeridos() {
        String sql = "SELECT COUNT(*) FROM jugador WHERE herido = TRUE";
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
    private static void contarHeridosTotal() {
        int heridos = jugadorDAO.contarHeridos();
        System.out.println("Hay " + heridos + " jugadores heridos en la liga.");
    }
```

Como no hay `?`, el `ResultSet` puede ir en el mismo `try` que el `PreparedStatement` (igual que en `findAll`).

### 9. Contar entrenadores de una raza

Tipo: cuántos (COUNT con texto) · Archivo: EntrenadorDAO · Copia de: `contarJugadoresporEntrenador()`

```java
// EntrenadorDAO
    public int contarPorRaza(String raza) {
        String sql = "SELECT COUNT(*) FROM entrenador WHERE raza ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, raza);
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
    private static void contarEntrenadoresRaza() {
        String raza = leerTexto("Raza: ");
        int total = entrenadorDAO.contarPorRaza(raza);
        System.out.println("Hay " + total + " entrenadores de raza " + raza + ".");
    }
```

`ILIKE` en vez de `=` para que no distinga mayúsculas ("Orco" = "orco").

### 10. Total de partidos de la liga (SUM)

Tipo: cuántos (SUM sin `?`) · Archivo: EntrenadorDAO · Copia de: ejercicio 8

```java
// EntrenadorDAO
    public int totalPartidos() {
        String sql = "SELECT COALESCE(SUM(n_partidos), 0) FROM entrenador";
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
    private static void mostrarTotalPartidos() {
        System.out.println("Total de partidos jugados en la liga: " + entrenadorDAO.totalPartidos());
    }
```

`SUM` suma una columna. `COALESCE(..., 0)` devuelve 0 si no hay entrenadores (si no, SUM daría NULL). Otras funciones que funcionan igual: `MAX(n_partidos)`, `MIN(n_partidos)`, `AVG(n_partidos)` (esta última con `getDouble(1)` y tipo `double`).

### 11. Contar jugadores sin entrenador

Tipo: cuántos (COUNT sin `?`) · Archivo: JugadorDAO · Copia de: ejercicio 8

```java
// JugadorDAO
    public int contarSinEntrenador() {
        String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id IS NULL";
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
    private static void contarJugadoresSinEntrenador() {
        System.out.println("Hay " + jugadorDAO.contarSinEntrenador() + " jugadores sin entrenador.");
    }
```

> ⚠️ `IS NULL`, nunca `= NULL`.

### 12. Asignar un entrenador a todos los jugadores sin equipo

Tipo: cuántos (UPDATE) · Archivo: JugadorDAO · Copia de: `curarJugadoresEntrenador()`

```java
// JugadorDAO
    public int asignarSinEntrenador(int entrenadorId) {
        String sql = "UPDATE jugador SET entrenador_id = ? WHERE entrenador_id IS NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void asignarJugadoresSinEquipo() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador que los recibe: ");

        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        int asignados = jugadorDAO.asignarSinEntrenador(id);
        System.out.println(entrenador.getNombre() + " ha fichado a " + asignados + " jugadores sin equipo.");
    }
```

Aquí el `?` está en el `SET`, no en el `WHERE`. La comprobación con `findById` es obligatoria: si el entrenador no existe, la clave foránea daría error.

---

## TIPO UNO – devuelven un objeto (o null)

Base: `EntrenadorDAO.findById()` → `if (resultSet.next()) { return leerX(resultSet); }` y `return null;` al final.
En Main: `if (objeto == null) { no existe; return; }`.

### 13. Entrenador con menos partidos

Tipo: uno (sin `?`) · Archivo: EntrenadorDAO · Copia de: `findById()` quitando el `setInt`

```java
// EntrenadorDAO
    public Entrenador findMenosPartidos() {
        String sql = "SELECT * FROM entrenador ORDER BY n_partidos ASC LIMIT 1";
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
    private static void mostrarMenosPartidos() {
        Entrenador entrenador = entrenadorDAO.findMenosPartidos();
        if (entrenador == null) {
            System.out.println("No hay entrenadores.");
        } else {
            System.out.println("Entrenador con menos partidos: " + entrenador);
        }
    }
```

`ASC` = de menor a mayor; `DESC` = de mayor a menor; `LIMIT 1` = solo la primera fila.

### 14. Buscar entrenador por nombre exacto

Tipo: uno (con texto) · Archivo: EntrenadorDAO · Copia de: `findById()`

```java
// EntrenadorDAO
    public Entrenador findByNombre(String nombre) {
        String sql = "SELECT * FROM entrenador WHERE nombre ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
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

```java
// Main
    private static void buscarEntrenadorPorNombre() {
        String nombre = leerTexto("Nombre del entrenador: ");
        Entrenador entrenador = entrenadorDAO.findByNombre(nombre);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador llamado " + nombre);
        } else {
            System.out.println(entrenador);
        }
    }
```

Mismo esqueleto que `findById`: solo cambian el SQL, `setString` y el parámetro `String`.

### 15. Ver el entrenador de un jugador

Tipo: uno · Archivo: ninguno nuevo (solo Main) · Usa: `fichaJugador()` (o `findById` de jugador) + `entrenadorDAO.findById()`

```java
// Main
    private static void verEntrenadorDeJugador() {
        int id = leerEntero("Id del jugador: ");

        Jugador jugador = jugadorDAO.fichaJugador(id);
        if (jugador == null) {
            System.out.println("No existe ningún jugador con id " + id);
            return;
        }

        if (jugador.getEntrenadorId() == null) {
            System.out.println(jugador.getNombre() + " no tiene entrenador.");
            return;
        }

        Entrenador entrenador = entrenadorDAO.findById(jugador.getEntrenadorId());
        System.out.println("El entrenador de " + jugador.getNombre() + " es " + entrenador.getNombre() + ".");
    }
```

Encadena dos búsquedas: con el jugador sacas su `entrenadorId`, y con ese id buscas el entrenador. Se comprueba antes que `getEntrenadorId()` no sea `null` (jugador sin entrenador por ON DELETE SET NULL).

---

## TIPO VARIOS – devuelven una lista

Base: `JugadorDAO.findByEntrenador()` (con `?`) o `findAll()` (sin `?`) → lista vacía antes del `try`, `while (resultSet.next()) { lista.add(leerX(resultSet)); }` y `return lista;`.
En Main: `if (lista.isEmpty()) { ... }` + `for (X x : lista) { System.out.println(x); }`.

### 16. Entrenadores con más de X partidos

Tipo: varios (con número) · Archivo: EntrenadorDAO · Copia de: `findByRaza()`

```java
// EntrenadorDAO
    public ArrayList<Entrenador> findConMasPartidos(int minimo) {
        String sql = "SELECT * FROM entrenador WHERE n_partidos > ? ORDER BY n_partidos DESC";
        ArrayList<Entrenador> entrenadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, minimo);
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
    private static void listarVeteranos() {
        int minimo = leerEntero("Mostrar entrenadores con más de cuántos partidos: ");
        ArrayList<Entrenador> entrenadores = entrenadorDAO.findConMasPartidos(minimo);

        System.out.println("--- Entrenadores con más de " + minimo + " partidos ---");
        if (entrenadores.isEmpty()) {
            System.out.println("Ninguno.");
        }
        for (Entrenador entrenador : entrenadores) {
            System.out.println(entrenador);
        }
    }
```

Comparadores SQL: `>` mayor, `<` menor, `>=` mayor o igual, `<=` menor o igual, `=` igual, `<>` distinto.

### 17. Jugadores sanos de un entrenador

Tipo: varios (con número) · Archivo: JugadorDAO · Copia de: `jugadoresHeridosEntrenador()` cambiando TRUE por FALSE

```java
// JugadorDAO
    public ArrayList<Jugador> jugadoresSanosEntrenador(int entrenadorId) {
        String sql = "SELECT * FROM jugador WHERE entrenador_id = ? AND herido = FALSE ORDER BY id";
        ArrayList<Jugador> jugadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entrenadorId);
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
    private static void verAlineacionDisponible() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");

        Entrenador entrenador = entrenadorDAO.findById(id);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + id);
            return;
        }

        ArrayList<Jugador> sanos = jugadorDAO.jugadoresSanosEntrenador(id);
        System.out.println("--- Jugadores disponibles de " + entrenador.getNombre() + " ---");
        if (sanos.isEmpty()) {
            System.out.println("No tiene jugadores disponibles.");
        }
        for (Jugador jugador : sanos) {
            System.out.println(jugador);
        }
    }
```

### 18. Buscar jugadores por nombre (búsqueda parcial)

Tipo: varios (con texto) · Archivo: JugadorDAO · Copia de: `findByEntrenador()`

```java
// JugadorDAO
    public ArrayList<Jugador> findByNombre(String texto) {
        String sql = "SELECT * FROM jugador WHERE nombre ILIKE ? ORDER BY id";
        ArrayList<Jugador> jugadores = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + texto + "%");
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
    private static void buscarJugadorPorNombre() {
        String texto = leerTexto("Texto a buscar en el nombre: ");
        ArrayList<Jugador> jugadores = jugadorDAO.findByNombre(texto);

        System.out.println("--- Resultados ---");
        if (jugadores.isEmpty()) {
            System.out.println("No se ha encontrado ningún jugador.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }
```

> ⚠️ Los `%` van en el `setString`, no dentro del SQL.

### 19. Ranking de entrenadores por partidos

Tipo: varios (sin `?`) · Archivo: EntrenadorDAO · Copia de: `findAll()` cambiando el ORDER BY

```java
// EntrenadorDAO
    public ArrayList<Entrenador> findRanking() {
        String sql = "SELECT * FROM entrenador ORDER BY n_partidos DESC, nombre";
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
    private static void mostrarRanking() {
        ArrayList<Entrenador> entrenadores = entrenadorDAO.findRanking();
        System.out.println("--- Ranking de entrenadores ---");
        int posicion = 1;
        for (Entrenador entrenador : entrenadores) {
            System.out.println(posicion + "º " + entrenador);
            posicion++;
        }
    }
```

`ORDER BY n_partidos DESC, nombre`: primero por partidos de mayor a menor; si empatan, por nombre. El contador `posicion` se suma en cada vuelta del `for`.

### 20. Jugadores ordenados por posición y nombre

Tipo: varios (sin `?`) · Archivo: JugadorDAO · Copia de: `findAll()` cambiando el ORDER BY

```java
// JugadorDAO
    public ArrayList<Jugador> findAllPorPosicion() {
        String sql = "SELECT * FROM jugador ORDER BY posicion, nombre";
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

```java
// Main
    private static void listarJugadoresPorPosicion() {
        ArrayList<Jugador> jugadores = jugadorDAO.findAllPorPosicion();
        System.out.println("--- Jugadores por posición ---");
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }
```

---

## Resumen: qué cambia entre unos y otros

| Si el SQL… | Cabecera | Parámetros | Ejecutar | Return final |
|---|---|---|---|---|
| UPDATE/DELETE de una fila | `boolean` | uno por `?` | `executeUpdate() > 0` | `false` |
| UPDATE/DELETE de varias filas, "¿cuántos?" | `int` | uno por `?` | `executeUpdate()` | `0` |
| SELECT COUNT/SUM | `int` | uno por `?` | `executeQuery` + `if` + `getInt(1)` | `0` |
| SELECT de una fila | `Entrenador` / `Jugador` | uno por `?` | `executeQuery` + `if` + `leerX` | `null` |
| SELECT de varias filas | `ArrayList<...>` | uno por `?` | `executeQuery` + `while` + `add` | la lista |

- **Sin `?`** → cabecera con `()`, sin `setX`, y el `ResultSet` puede ir en el mismo `try` (como `findAll`).
- **Con `?`** → `setX` y el `ResultSet` en un `try` dentro del primero (como `findByEntrenador`).
