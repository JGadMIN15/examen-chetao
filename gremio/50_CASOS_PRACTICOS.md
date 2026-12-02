# 50 casos prácticos – Gremio JDBC

Cincuenta modificaciones que podrían caer en el examen sobre el proyecto del gremio (Aventurero / Misión). Todas compiladas y probadas sobre una copia del proyecto.

## Cómo usar este documento

### Cada caso indica

- **Tipo**: sí/no (`boolean`), cuántos (`int` / `double`), uno (objeto) o varios (lista).
- **Archivo**: en qué DAO va (`AventureroDAO` o `MisionDAO`), o "solo Main".
- **Copia de**: qué método de tu práctica sirve de base.
- El método del **DAO** y el método de **Main**.

### Para añadirlo al menú (siempre igual)

```java
// ① en mostrarMenu(), antes de "0. Salir"
System.out.println("9. Texto de la opción");

// ② en el switch de main(), antes de "case 0"
case 9 -> nombreDelMetodoDeMain();

// ③ el método nuevo de Main, antes de "// ---------- Lectura de teclado"
```

El método del DAO va **dentro de la clase del DAO**, debajo de otro método (por ejemplo, encima de `leerAventurero` / `leerMision`). Las opciones actuales van de 0 a 8; las nuevas serán 9, 10, 11…

### Métodos de tu práctica que se reutilizan

| Método | Dónde | Para qué sirve como base |
|---|---|---|
| `delete(id)` | AventureroDAO | UPDATE / DELETE que devuelven `boolean` |
| `findAll()` | los dos DAO | listas sin `?` |
| `findById(id)` | AventureroDAO | devolver un objeto o `null` |
| `findByAventurero(id)` | MisionDAO | listas con `?` |
| `estadisticas()` | AventureroDAO | `JOIN` + `GROUP BY` |
| `completar(id)` | MisionDAO | transacciones |
| `listarAventureros()` / `listarTodasLasMisiones()` | Main | enseñar la lista antes de pedir un id |

### Índice

| # | Caso | Tipo | Archivo |
|---|---|---|---|
| 1 | Cambiar la clase de un aventurero | sí/no | AventureroDAO |
| 2 | Cambiar el nombre de un aventurero | sí/no | AventureroDAO |
| 3 | Subir varios niveles a un aventurero | sí/no | AventureroDAO |
| 4 | Bajar 1 nivel (sin bajar de 1) | sí/no | AventureroDAO |
| 5 | Marcar un aventurero como disponible / no disponible | sí/no | AventureroDAO |
| 6 | Cambiar la disponibilidad (NOT) | sí/no | AventureroDAO |
| 7 | Cambiar el título de una misión | sí/no | MisionDAO |
| 8 | Cambiar la dificultad de una misión | sí/no | MisionDAO |
| 9 | Asignar una misión a un aventurero | sí/no | MisionDAO |
| 10 | Dejar una misión sin asignar | sí/no | MisionDAO |
| 11 | Reabrir una misión completada | sí/no | MisionDAO |
| 12 | Eliminar una misión | sí/no | MisionDAO |
| 13 | Eliminar una misión solo si está pendiente | sí/no | MisionDAO |
| 14 | Asignar misión solo a un aventurero disponible | sí/no | solo Main |
| 15 | Contar aventureros | cuántos | AventureroDAO |
| 16 | Contar misiones pendientes | cuántos | MisionDAO |
| 17 | Contar misiones sin asignar | cuántos | MisionDAO |
| 18 | Contar aventureros de una clase | cuántos | AventureroDAO |
| 19 | Nivel medio del gremio (double) | cuántos | AventureroDAO |
| 20 | Nivel máximo del gremio | cuántos | AventureroDAO |
| 21 | Puntos de un aventurero (SUM de dificultad completada) | cuántos | MisionDAO |
| 22 | Poner no disponibles a todos los de una clase | cuántos | AventureroDAO |
| 23 | Borrar las misiones completadas | cuántos | MisionDAO |
| 24 | Liberar todas las misiones de un aventurero | cuántos | MisionDAO |
| 25 | Subir 1 nivel a todos los de una clase | cuántos | AventureroDAO |
| 26 | Asignar todas las misiones sin asignar a un aventurero | cuántos | MisionDAO |
| 27 | Borrar aventureros sin misiones | cuántos | AventureroDAO |
| 28 | Contar misiones pendientes de un aventurero | cuántos | MisionDAO |
| 29 | Aventurero de mayor nivel | uno | AventureroDAO |
| 30 | Buscar aventurero por nombre exacto | uno | AventureroDAO |
| 31 | Buscar misión por id | uno | MisionDAO |
| 32 | Ver el aventurero de una misión | uno | solo Main |
| 33 | Misión pendiente más difícil | uno | MisionDAO |
| 34 | Aventurero con más misiones completadas | uno | AventureroDAO |
| 35 | Último aventurero registrado | uno | AventureroDAO |
| 36 | Aventureros disponibles | varios | AventureroDAO |
| 37 | Aventureros de una clase | varios | AventureroDAO |
| 38 | Buscar aventureros por nombre (parcial) | varios | AventureroDAO |
| 39 | Aventureros con nivel mínimo X | varios | AventureroDAO |
| 40 | Ranking de aventureros por nivel | varios | AventureroDAO |
| 41 | Misiones pendientes | varios | MisionDAO |
| 42 | Misiones sin asignar | varios | MisionDAO |
| 43 | Misiones de una dificultad | varios | MisionDAO |
| 44 | Misiones entre dificultad X e Y | varios | MisionDAO |
| 45 | Buscar misiones por título (parcial) | varios | MisionDAO |
| 46 | Misiones pendientes de un aventurero | varios | MisionDAO |
| 47 | Aventureros sin misiones | varios | AventureroDAO |
| 48 | Lista de clases distintas | varios | AventureroDAO |
| 49 | Número de aventureros por clase | varios | AventureroDAO |
| 50 | Retirar a un aventurero (transacción) | sí/no | AventureroDAO |
| Extra | Añadir una tabla nueva (OBJETO) + añadir una columna | – | ConexionBD, modelo, DAO y Main |

---

## TIPO SÍ/NO – devuelven boolean

Base: `AventureroDAO.delete()` → `return statement.executeUpdate() > 0;` y `return false;` al final.
En Main: `if (dao.metodo(...)) { ok } else { no existe }`.

### 1. Cambiar la clase de un aventurero

Tipo: sí/no · Archivo: AventureroDAO · Copia de: `delete()` (cambia el SQL y añade un `?`)

```java
// AventureroDAO
    public boolean cambiarClase(int id, String nuevaClase) {
        String sql = "UPDATE aventurero SET clase = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nuevaClase);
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
    private static void cambiarClaseAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");
        String nuevaClase = leerTexto("Nueva clase: ");

        if (aventureroDAO.cambiarClase(id, nuevaClase)) {
            System.out.println("Clase actualizada.");
        } else {
            System.out.println("No existe ningún aventurero con id " + id);
        }
    }
```

Un `setX` por cada `?`, en el orden en que aparecen en el SQL: primero la clase (1), luego el id (2).

### 2. Cambiar el nombre de un aventurero

Tipo: sí/no · Archivo: AventureroDAO · Copia de: caso 1

```java
// AventureroDAO
    public boolean cambiarNombre(int id, String nuevoNombre) {
        String sql = "UPDATE aventurero SET nombre = ? WHERE id = ?";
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
    private static void cambiarNombreAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");
        String nuevoNombre = leerTexto("Nuevo nombre: ");

        if (aventureroDAO.cambiarNombre(id, nuevoNombre)) {
            System.out.println("Nombre actualizado.");
        } else {
            System.out.println("No existe ningún aventurero con id " + id);
        }
    }
```

### 3. Subir varios niveles a un aventurero

Tipo: sí/no · Archivo: AventureroDAO · Copia de: caso 1 (los dos `?` son números) y del `sqlSubirNivel` de `completar()`

```java
// AventureroDAO
    public boolean subirNiveles(int id, int cantidad) {
        String sql = "UPDATE aventurero SET nivel = nivel + ? WHERE id = ?";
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
    private static void subirNivelesAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");
        int cantidad = leerEnteroMinimo("¿Cuántos niveles quieres subir? ", 1);

        if (aventureroDAO.subirNiveles(id, cantidad)) {
            System.out.println("El aventurero sube " + cantidad + " nivel(es).");
        } else {
            System.out.println("No existe ningún aventurero con id " + id);
        }
    }
```

`nivel = nivel + ?` suma sobre el valor que ya tiene. `leerEnteroMinimo(..., 1)` ya existe en tu Main y evita números negativos.

### 4. Bajar 1 nivel (sin bajar de 1)

Tipo: sí/no · Archivo: AventureroDAO · Copia de: `delete()`

```java
// AventureroDAO
    public boolean bajarNivel(int id) {
        String sql = "UPDATE aventurero SET nivel = nivel - 1 WHERE id = ? AND nivel > 1";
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
    private static void bajarNivelAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");

        if (aventureroDAO.bajarNivel(id)) {
            System.out.println("El aventurero baja 1 nivel.");
        } else if (aventureroDAO.findById(id) == null) {
            System.out.println("No existe ningún aventurero con id " + id);
        } else {
            System.out.println("El aventurero ya está en nivel 1, no puede bajar más.");
        }
    }
```

Si devuelve `false` puede ser por dos motivos (no existe o ya está a 1). Con `findById()` distinguimos cuál es para dar el mensaje correcto.

### 5. Marcar un aventurero como disponible / no disponible

Tipo: sí/no · Archivo: AventureroDAO · Copia de: caso 1 cambiando `setString` por `setBoolean`

```java
// AventureroDAO
    public boolean cambiarDisponible(int id, boolean disponible) {
        String sql = "UPDATE aventurero SET disponible = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, disponible);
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
    private static void cambiarDisponibleAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");
        String respuesta = leerTexto("¿Está disponible? (s/n): ");
        boolean disponible = respuesta.equalsIgnoreCase("s");

        if (aventureroDAO.cambiarDisponible(id, disponible)) {
            System.out.println("Ahora está " + (disponible ? "disponible." : "NO disponible."));
        } else {
            System.out.println("No existe ningún aventurero con id " + id);
        }
    }
```

### 6. Cambiar la disponibilidad (si está disponible pasa a no y al revés)

Tipo: sí/no · Archivo: AventureroDAO · Copia de: `delete()`

```java
// AventureroDAO
    public boolean alternarDisponible(int id) {
        String sql = "UPDATE aventurero SET disponible = NOT disponible WHERE id = ?";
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
    private static void alternarDisponibleAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");

        if (aventureroDAO.alternarDisponible(id)) {
            Aventurero aventurero = aventureroDAO.findById(id);
            System.out.println("Disponibilidad cambiada: " + aventurero);
        } else {
            System.out.println("No existe ningún aventurero con id " + id);
        }
    }
```

`NOT disponible` invierte el boolean en la propia BBDD, sin tener que leerlo antes.

### 7. Cambiar el título de una misión

Tipo: sí/no · Archivo: MisionDAO · Copia de: caso 1 (cambia la tabla)

```java
// MisionDAO
    public boolean cambiarTitulo(int id, String nuevoTitulo) {
        String sql = "UPDATE mision SET titulo = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nuevoTitulo);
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
    private static void cambiarTituloMision() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión: ");
        String nuevoTitulo = leerTexto("Nuevo título: ");

        if (misionDAO.cambiarTitulo(id, nuevoTitulo)) {
            System.out.println("Título actualizado.");
        } else {
            System.out.println("No existe ninguna misión con id " + id);
        }
    }
```

### 8. Cambiar la dificultad de una misión

Tipo: sí/no · Archivo: MisionDAO · Copia de: caso 7

```java
// MisionDAO
    public boolean cambiarDificultad(int id, int nuevaDificultad) {
        String sql = "UPDATE mision SET dificultad = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nuevaDificultad);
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
    private static void cambiarDificultadMision() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión: ");
        int dificultad = leerEnteroEntre("Nueva dificultad (1-5): ", 1, 5);

        if (misionDAO.cambiarDificultad(id, dificultad)) {
            System.out.println("Dificultad actualizada.");
        } else {
            System.out.println("No existe ninguna misión con id " + id);
        }
    }
```

La tabla tiene `CHECK (dificultad BETWEEN 1 AND 5)`: si metes un 7 la BBDD da error. Por eso se usa `leerEnteroEntre(..., 1, 5)`, que ya tienes en Main.

### 9. Asignar una misión a un aventurero

Tipo: sí/no · Archivo: MisionDAO · Copia de: caso 8 (dos `?` enteros)

```java
// MisionDAO
    public boolean asignar(int misionId, int aventureroId) {
        String sql = "UPDATE mision SET aventurero_id = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
            statement.setInt(2, misionId);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }
```

```java
// Main
    private static void asignarMision() {
        listarTodasLasMisiones();
        int misionId = leerEntero("Id de la misión: ");
        listarAventureros();
        int aventureroId = leerEntero("Id del aventurero: ");

        if (aventureroDAO.findById(aventureroId) == null) {
            System.out.println("No existe ningún aventurero con id " + aventureroId);
            return;
        }

        if (misionDAO.asignar(misionId, aventureroId)) {
            System.out.println("Misión " + misionId + " asignada al aventurero " + aventureroId);
        } else {
            System.out.println("No existe ninguna misión con id " + misionId);
        }
    }
```

Se comprueba el aventurero antes con `findById()` (igual que en `registrarMision()`), porque si no existe la clave foránea da error.

### 10. Dejar una misión sin asignar

Tipo: sí/no · Archivo: MisionDAO · Copia de: `delete()`

```java
// MisionDAO
    public boolean desasignar(int id) {
        String sql = "UPDATE mision SET aventurero_id = NULL WHERE id = ?";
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
    private static void desasignarMision() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión: ");

        if (misionDAO.desasignar(id)) {
            System.out.println("La misión " + id + " ya no tiene aventurero.");
        } else {
            System.out.println("No existe ninguna misión con id " + id);
        }
    }
```

`NULL` se escribe directamente en el SQL (sin `?`). Si lo quisieras con `?`, sería `statement.setNull(1, Types.INTEGER)` como en `add()`.

### 11. Reabrir una misión completada

Tipo: sí/no · Archivo: MisionDAO · Copia de: caso 10

```java
// MisionDAO
    public boolean reabrir(int id) {
        String sql = "UPDATE mision SET completada = FALSE WHERE id = ? AND completada = TRUE";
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
    private static void reabrirMision() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión: ");

        if (misionDAO.reabrir(id)) {
            System.out.println("La misión " + id + " vuelve a estar pendiente.");
        } else {
            System.out.println("No existe la misión " + id + " o no estaba completada.");
        }
    }
```

### 12. Eliminar una misión

Tipo: sí/no · Archivo: MisionDAO · Copia de: `AventureroDAO.delete()` (cambia la tabla)

```java
// MisionDAO
    public boolean delete(int id) {
        String sql = "DELETE FROM mision WHERE id = ?";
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
    private static void eliminarMision() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión a eliminar: ");

        if (misionDAO.delete(id)) {
            System.out.println("Misión eliminada.");
        } else {
            System.out.println("No existe ninguna misión con id " + id);
        }
    }
```

Borrar una misión no afecta al aventurero (la FK está en `mision`, no al revés).

### 13. Eliminar una misión solo si está pendiente

Tipo: sí/no · Archivo: MisionDAO · Copia de: caso 12

```java
// MisionDAO
    public boolean deletePendiente(int id) {
        String sql = "DELETE FROM mision WHERE id = ? AND completada = FALSE";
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
    private static void cancelarMisionPendiente() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión a cancelar: ");

        if (misionDAO.deletePendiente(id)) {
            System.out.println("Misión cancelada.");
        } else {
            System.out.println("No existe la misión " + id + " o ya está completada (no se borra).");
        }
    }
```

### 14. Asignar una misión solo a un aventurero disponible

Tipo: sí/no · Archivo: **solo Main** · Usa: `findById()` + `asignar()` (caso 9)

```java
// Main
    private static void asignarMisionADisponible() {
        listarTodasLasMisiones();
        int misionId = leerEntero("Id de la misión: ");
        listarAventureros();
        int aventureroId = leerEntero("Id del aventurero: ");

        Aventurero aventurero = aventureroDAO.findById(aventureroId);
        if (aventurero == null) {
            System.out.println("No existe ningún aventurero con id " + aventureroId);
            return;
        }
        if (!aventurero.isDisponible()) {
            System.out.println(aventurero.getNombre() + " no está disponible. No se le asigna la misión.");
            return;
        }

        if (misionDAO.asignar(misionId, aventureroId)) {
            System.out.println("Misión asignada a " + aventurero.getNombre());
        } else {
            System.out.println("No existe ninguna misión con id " + misionId);
        }
    }
```

Si te piden la condición en "Registrar misión" (opción 2), es el mismo `if (!aventurero.isDisponible())` dentro de `registrarMision()`, justo después del `findById`.

---

## TIPO CUÁNTOS – devuelven int (o double)

Dos variantes:

- **Contar con SELECT** (`COUNT`, `SUM`, `MAX`, `AVG`): `executeQuery()` + `if (resultSet.next()) return resultSet.getInt(1);` y `return 0;` al final.
- **UPDATE / DELETE de varias filas**: `return statement.executeUpdate();` (sin `> 0`) → devuelve cuántas filas ha cambiado.

### 15. Contar aventureros

Tipo: cuántos · Archivo: AventureroDAO · Copia de: `findAll()` cambiando `while` por `if`

```java
// AventureroDAO
    public int contar() {
        String sql = "SELECT COUNT(*) FROM aventurero";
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
    private static void mostrarTotalAventureros() {
        System.out.println("El gremio tiene " + aventureroDAO.contar() + " aventureros.");
    }
```

`getInt(1)` = la primera columna del resultado (el `COUNT` no tiene nombre de columna).

### 16. Contar misiones pendientes

Tipo: cuántos · Archivo: MisionDAO · Copia de: caso 15

```java
// MisionDAO
    public int contarPendientes() {
        String sql = "SELECT COUNT(*) FROM mision WHERE completada = FALSE";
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
    private static void mostrarMisionesPendientes() {
        System.out.println("Misiones pendientes: " + misionDAO.contarPendientes());
    }
```

### 17. Contar misiones sin asignar

Tipo: cuántos · Archivo: MisionDAO · Copia de: caso 16

```java
// MisionDAO
    public int contarSinAsignar() {
        String sql = "SELECT COUNT(*) FROM mision WHERE aventurero_id IS NULL";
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
    private static void mostrarTotalSinAsignar() {
        System.out.println("Misiones sin aventurero: " + misionDAO.contarSinAsignar());
    }
```

**Ojo:** con NULL se usa `IS NULL`, nunca `= NULL` (eso siempre da 0 filas).

### 18. Contar aventureros de una clase

Tipo: cuántos (con `?`) · Archivo: AventureroDAO · Copia de: caso 15 + `findById()` (para el `?`)

```java
// AventureroDAO
    public int contarPorClase(String clase) {
        String sql = "SELECT COUNT(*) FROM aventurero WHERE clase ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, clase);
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
    private static void contarAventurerosDeClase() {
        String clase = leerTexto("Clase: ");
        System.out.println("Hay " + aventureroDAO.contarPorClase(clase) + " aventurero(s) de clase " + clase);
    }
```

`ILIKE` = igual que `=` pero sin distinguir mayúsculas ("mago" encuentra "Mago"). Con `?` el `ResultSet` va en un segundo `try` (como en `findById`).

### 19. Nivel medio del gremio (double)

Tipo: cuántos con decimales · Archivo: AventureroDAO · Copia de: caso 15 cambiando `int` por `double`

```java
// AventureroDAO
    public double nivelMedio() {
        String sql = "SELECT COALESCE(AVG(nivel), 0) FROM aventurero";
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
    private static void mostrarNivelMedio() {
        System.out.printf("Nivel medio del gremio: %.2f%n", aventureroDAO.nivelMedio());
    }
```

Tres cambios respecto a un `int`: cabecera `double`, `getDouble(1)` y `%.2f` en Main. `COALESCE(..., 0)` por si la tabla está vacía (AVG daría NULL).

### 20. Nivel máximo del gremio

Tipo: cuántos · Archivo: AventureroDAO · Copia de: caso 15

```java
// AventureroDAO
    public int nivelMaximo() {
        String sql = "SELECT COALESCE(MAX(nivel), 0) FROM aventurero";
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
    private static void mostrarNivelMaximo() {
        System.out.println("Nivel más alto del gremio: " + aventureroDAO.nivelMaximo());
    }
```

`MIN(nivel)` para el más bajo: mismo método cambiando una palabra.

### 21. Puntos de un aventurero (suma de dificultad de sus misiones completadas)

Tipo: cuántos (SUM con `?`) · Archivo: MisionDAO · Copia de: caso 18

```java
// MisionDAO
    public int puntosDeAventurero(int aventureroId) {
        String sql = "SELECT COALESCE(SUM(dificultad), 0) FROM mision WHERE aventurero_id = ? AND completada = TRUE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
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
    private static void mostrarPuntosAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");

        Aventurero aventurero = aventureroDAO.findById(id);
        if (aventurero == null) {
            System.out.println("No existe ningún aventurero con id " + id);
            return;
        }
        System.out.println(aventurero.getNombre() + " tiene " + misionDAO.puntosDeAventurero(id) + " puntos.");
    }
```

`COUNT` cuenta filas; `SUM` suma valores. Sin `COALESCE`, si no tiene misiones completadas `SUM` devuelve NULL y `getInt` daría 0 igualmente, pero así queda claro.

### 22. Poner no disponibles a todos los de una clase

Tipo: cuántos (UPDATE de varias filas) · Archivo: AventureroDAO · Copia de: caso 5 quitando el `> 0`

```java
// AventureroDAO
    public int cambiarDisponiblePorClase(String clase, boolean disponible) {
        String sql = "UPDATE aventurero SET disponible = ? WHERE clase ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, disponible);
            statement.setString(2, clase);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void clasePocoDisponible() {
        String clase = leerTexto("Clase que se va de expedición: ");
        int filas = aventureroDAO.cambiarDisponiblePorClase(clase, false);
        System.out.println(filas + " aventurero(s) marcados como NO disponibles.");
    }
```

Diferencia clave: `return statement.executeUpdate();` devuelve el **número** de filas; `> 0` lo convierte en sí/no.

### 23. Borrar las misiones completadas

Tipo: cuántos (DELETE de varias filas) · Archivo: MisionDAO · Copia de: caso 12 sin `?` y sin `> 0`

```java
// MisionDAO
    public int borrarCompletadas() {
        String sql = "DELETE FROM mision WHERE completada = TRUE";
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
    private static void limpiarMisionesCompletadas() {
        int borradas = misionDAO.borrarCompletadas();
        System.out.println("Se han borrado " + borradas + " misiones completadas.");
    }
```

### 24. Liberar todas las misiones de un aventurero

Tipo: cuántos · Archivo: MisionDAO · Copia de: caso 10 sin `> 0`

```java
// MisionDAO
    public int liberarMisiones(int aventureroId) {
        String sql = "UPDATE mision SET aventurero_id = NULL WHERE aventurero_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void liberarMisionesAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");

        if (aventureroDAO.findById(id) == null) {
            System.out.println("No existe ningún aventurero con id " + id);
            return;
        }
        int filas = misionDAO.liberarMisiones(id);
        System.out.println(filas + " misión(es) quedan sin asignar.");
    }
```

Hace a mano lo mismo que `ON DELETE SET NULL`, pero sin borrar al aventurero.

### 25. Subir 1 nivel a todos los de una clase

Tipo: cuántos · Archivo: AventureroDAO · Copia de: caso 22

```java
// AventureroDAO
    public int subirNivelClase(String clase) {
        String sql = "UPDATE aventurero SET nivel = nivel + 1 WHERE clase ILIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, clase);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void subirNivelDeClase() {
        String clase = leerTexto("Clase: ");
        int filas = aventureroDAO.subirNivelClase(clase);
        if (filas == 0) {
            System.out.println("No hay aventureros de clase " + clase);
        } else {
            System.out.println(filas + " aventurero(s) suben 1 nivel.");
        }
    }
```

### 26. Asignar todas las misiones sin asignar a un aventurero

Tipo: cuántos · Archivo: MisionDAO · Copia de: caso 9 sin `> 0`

```java
// MisionDAO
    public int asignarSinAsignar(int aventureroId) {
        String sql = "UPDATE mision SET aventurero_id = ? WHERE aventurero_id IS NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
            return statement.executeUpdate();
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return 0;
    }
```

```java
// Main
    private static void asignarMisionesLibres() {
        listarAventureros();
        int id = leerEntero("Id del aventurero que se queda las misiones libres: ");

        if (aventureroDAO.findById(id) == null) {
            System.out.println("No existe ningún aventurero con id " + id);
            return;
        }
        int filas = misionDAO.asignarSinAsignar(id);
        System.out.println(filas + " misión(es) asignadas al aventurero " + id);
    }
```

### 27. Borrar aventureros sin misiones

Tipo: cuántos (NOT EXISTS) · Archivo: AventureroDAO · Copia de: `delete()` sin `?` y sin `> 0`

```java
// AventureroDAO
    public int borrarSinMisiones() {
        String sql = "DELETE FROM aventurero a "
                   + "WHERE NOT EXISTS (SELECT 1 FROM mision m WHERE m.aventurero_id = a.id)";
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
    private static void borrarAventurerosSinMisiones() {
        int borrados = aventureroDAO.borrarSinMisiones();
        System.out.println("Se han borrado " + borrados + " aventurero(s) sin misiones.");
    }
```

`NOT EXISTS (subconsulta)`: se queda con los aventureros para los que la subconsulta no encuentra ninguna misión.

### 28. Contar misiones pendientes de un aventurero

Tipo: cuántos (con `?`) · Archivo: MisionDAO · Copia de: caso 21

```java
// MisionDAO
    public int contarPendientesDe(int aventureroId) {
        String sql = "SELECT COUNT(*) FROM mision WHERE aventurero_id = ? AND completada = FALSE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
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
    private static void contarPendientesAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");

        Aventurero aventurero = aventureroDAO.findById(id);
        if (aventurero == null) {
            System.out.println("No existe ningún aventurero con id " + id);
            return;
        }
        System.out.println(aventurero.getNombre() + " tiene "
                + misionDAO.contarPendientesDe(id) + " misión(es) pendiente(s).");
    }
```

---

## TIPO UNO – devuelven un objeto (o null)

Base: `findById()` → `if (resultSet.next()) return leerAventurero(resultSet);` y `return null;`.
En Main: `if (objeto == null) { no hay } else { System.out.println(objeto); }`.

### 29. Aventurero de mayor nivel

Tipo: uno (sin `?`) · Archivo: AventureroDAO · Copia de: `findById()` + `findAll()`

```java
// AventureroDAO
    public Aventurero findMayorNivel() {
        String sql = "SELECT * FROM aventurero ORDER BY nivel DESC, id LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerAventurero(resultSet);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return null;
    }
```

```java
// Main
    private static void mostrarAventureroMayorNivel() {
        Aventurero aventurero = aventureroDAO.findMayorNivel();
        if (aventurero == null) {
            System.out.println("No hay aventureros.");
        } else {
            System.out.println("El más poderoso: " + aventurero);
        }
    }
```

`ORDER BY ... DESC LIMIT 1` = el primero de mayor a menor. Para el de menor nivel: `ORDER BY nivel ASC`.

### 30. Buscar aventurero por nombre exacto

Tipo: uno (con `?`) · Archivo: AventureroDAO · Copia de: `findById()`

```java
// AventureroDAO
    public Aventurero findByNombre(String nombre) {
        String sql = "SELECT * FROM aventurero WHERE nombre ILIKE ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return leerAventurero(resultSet);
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
    private static void buscarAventureroPorNombre() {
        String nombre = leerTexto("Nombre exacto: ");
        Aventurero aventurero = aventureroDAO.findByNombre(nombre);
        if (aventurero == null) {
            System.out.println("No existe ningún aventurero llamado " + nombre);
        } else {
            System.out.println(aventurero);
        }
    }
```

### 31. Buscar misión por id

Tipo: uno · Archivo: MisionDAO · Copia de: `AventureroDAO.findById()` cambiando la tabla y `leerMision`

```java
// MisionDAO
    public Mision findById(int id) {
        String sql = "SELECT * FROM mision WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return leerMision(resultSet);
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
    private static void verMision() {
        int id = leerEntero("Id de la misión: ");
        Mision mision = misionDAO.findById(id);
        if (mision == null) {
            System.out.println("No existe ninguna misión con id " + id);
        } else {
            System.out.println(mision);
        }
    }
```

Este método te sirve para muchos otros casos (comprobar que una misión existe antes de hacer algo).

### 32. Ver el aventurero de una misión

Tipo: uno · Archivo: **solo Main** · Usa: `MisionDAO.findById()` (caso 31) + `AventureroDAO.findById()`

```java
// Main
    private static void verAventureroDeMision() {
        listarTodasLasMisiones();
        int id = leerEntero("Id de la misión: ");

        Mision mision = misionDAO.findById(id);
        if (mision == null) {
            System.out.println("No existe ninguna misión con id " + id);
            return;
        }
        if (mision.getAventureroId() == null) {
            System.out.println("La misión \"" + mision.getTitulo() + "\" no tiene aventurero asignado.");
            return;
        }

        Aventurero aventurero = aventureroDAO.findById(mision.getAventureroId());
        System.out.println("La misión \"" + mision.getTitulo() + "\" la tiene: " + aventurero);
    }
```

`getAventureroId()` es `Integer` (puede ser `null`): por eso se compara con `== null` antes de usarlo.

### 33. Misión pendiente más difícil

Tipo: uno · Archivo: MisionDAO · Copia de: caso 29

```java
// MisionDAO
    public Mision findMasDificilPendiente() {
        String sql = "SELECT * FROM mision WHERE completada = FALSE ORDER BY dificultad DESC, id LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerMision(resultSet);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return null;
    }
```

```java
// Main
    private static void mostrarMisionMasDificil() {
        Mision mision = misionDAO.findMasDificilPendiente();
        if (mision == null) {
            System.out.println("No hay misiones pendientes.");
        } else {
            System.out.println("Misión pendiente más difícil: " + mision);
        }
    }
```

### 34. Aventurero con más misiones completadas

Tipo: uno (JOIN + GROUP BY) · Archivo: AventureroDAO · Copia de: `estadisticas()` + caso 29

```java
// AventureroDAO
    public Aventurero findConMasCompletadas() {
        String sql = "SELECT a.* FROM aventurero a "
                   + "JOIN mision m ON m.aventurero_id = a.id "
                   + "WHERE m.completada = TRUE "
                   + "GROUP BY a.id "
                   + "ORDER BY COUNT(m.id) DESC, a.id "
                   + "LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerAventurero(resultSet);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return null;
    }
```

```java
// Main
    private static void mostrarMejorAventurero() {
        Aventurero aventurero = aventureroDAO.findConMasCompletadas();
        if (aventurero == null) {
            System.out.println("Nadie ha completado ninguna misión todavía.");
        } else {
            System.out.println("Aventurero con más misiones completadas: " + aventurero);
        }
    }
```

`SELECT a.*` → solo columnas del aventurero, así `leerAventurero` funciona igual. En PostgreSQL basta con `GROUP BY a.id` porque `id` es la clave primaria.

### 35. Último aventurero registrado

Tipo: uno · Archivo: AventureroDAO · Copia de: caso 29

```java
// AventureroDAO
    public Aventurero findUltimo() {
        String sql = "SELECT * FROM aventurero ORDER BY id DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return leerAventurero(resultSet);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return null;
    }
```

```java
// Main
    private static void mostrarUltimoAventurero() {
        Aventurero aventurero = aventureroDAO.findUltimo();
        if (aventurero == null) {
            System.out.println("No hay aventureros.");
        } else {
            System.out.println("Último en unirse al gremio: " + aventurero);
        }
    }
```

---

## TIPO VARIOS – devuelven una lista

Base: `findAll()` (sin `?`) o `findByAventurero()` (con `?`).
En Main: título, `if (lista.isEmpty())` y un `for` que imprime cada elemento.

### 36. Aventureros disponibles

Tipo: varios (sin `?`) · Archivo: AventureroDAO · Copia de: `findAll()`

```java
// AventureroDAO
    public ArrayList<Aventurero> findDisponibles() {
        String sql = "SELECT * FROM aventurero WHERE disponible = TRUE ORDER BY id";
        ArrayList<Aventurero> aventureros = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                aventureros.add(leerAventurero(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return aventureros;
    }
```

```java
// Main
    private static void listarDisponibles() {
        ArrayList<Aventurero> aventureros = aventureroDAO.findDisponibles();
        System.out.println("--- Aventureros disponibles ---");
        if (aventureros.isEmpty()) {
            System.out.println("No hay nadie disponible.");
        }
        for (Aventurero aventurero : aventureros) {
            System.out.println(aventurero);
        }
    }
```

### 37. Aventureros de una clase

Tipo: varios (con `?`) · Archivo: AventureroDAO · Copia de: `MisionDAO.findByAventurero()`

```java
// AventureroDAO
    public ArrayList<Aventurero> findByClase(String clase) {
        String sql = "SELECT * FROM aventurero WHERE clase ILIKE ? ORDER BY id";
        ArrayList<Aventurero> aventureros = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, clase);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    aventureros.add(leerAventurero(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return aventureros;
    }
```

```java
// Main
    private static void listarAventurerosDeClase() {
        String clase = leerTexto("Clase: ");
        ArrayList<Aventurero> aventureros = aventureroDAO.findByClase(clase);
        System.out.println("--- Aventureros de clase " + clase + " ---");
        if (aventureros.isEmpty()) {
            System.out.println("No hay aventureros de esa clase.");
        }
        for (Aventurero aventurero : aventureros) {
            System.out.println(aventurero);
        }
    }
```

### 38. Buscar aventureros por nombre (parcial)

Tipo: varios (LIKE con %) · Archivo: AventureroDAO · Copia de: caso 37

```java
// AventureroDAO
    public ArrayList<Aventurero> buscarPorNombre(String texto) {
        String sql = "SELECT * FROM aventurero WHERE nombre ILIKE ? ORDER BY nombre";
        ArrayList<Aventurero> aventureros = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + texto + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    aventureros.add(leerAventurero(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return aventureros;
    }
```

```java
// Main
    private static void buscarAventureros() {
        String texto = leerTexto("Texto a buscar en el nombre: ");
        ArrayList<Aventurero> aventureros = aventureroDAO.buscarPorNombre(texto);
        System.out.println("--- Resultados para \"" + texto + "\" ---");
        if (aventureros.isEmpty()) {
            System.out.println("Ningún aventurero contiene ese texto.");
        }
        for (Aventurero aventurero : aventureros) {
            System.out.println(aventurero);
        }
    }
```

Los `%` se ponen en Java (`"%" + texto + "%"`), **no** dentro del SQL (`'%?%'` no funciona). `texto%` = empieza por; `%texto` = termina en.

### 39. Aventureros con nivel mínimo X

Tipo: varios (con `?` numérico) · Archivo: AventureroDAO · Copia de: caso 37

```java
// AventureroDAO
    public ArrayList<Aventurero> findNivelMinimo(int nivelMinimo) {
        String sql = "SELECT * FROM aventurero WHERE nivel >= ? ORDER BY nivel DESC";
        ArrayList<Aventurero> aventureros = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nivelMinimo);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    aventureros.add(leerAventurero(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return aventureros;
    }
```

```java
// Main
    private static void listarVeteranos() {
        int nivel = leerEntero("Nivel mínimo: ");
        ArrayList<Aventurero> aventureros = aventureroDAO.findNivelMinimo(nivel);
        System.out.println("--- Aventureros de nivel " + nivel + " o más ---");
        if (aventureros.isEmpty()) {
            System.out.println("Ninguno.");
        }
        for (Aventurero aventurero : aventureros) {
            System.out.println(aventurero);
        }
    }
```

### 40. Ranking de aventureros por nivel

Tipo: varios · Archivo: AventureroDAO · Copia de: `findAll()` cambiando el `ORDER BY`

```java
// AventureroDAO
    public ArrayList<Aventurero> ranking() {
        String sql = "SELECT * FROM aventurero ORDER BY nivel DESC, nombre ASC";
        ArrayList<Aventurero> aventureros = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                aventureros.add(leerAventurero(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return aventureros;
    }
```

```java
// Main
    private static void mostrarRanking() {
        ArrayList<Aventurero> aventureros = aventureroDAO.ranking();
        System.out.println("--- Ranking del gremio ---");
        int puesto = 1;
        for (Aventurero aventurero : aventureros) {
            System.out.println(puesto + "º " + aventurero);
            puesto++;
        }
    }
```

Dos criterios: primero por nivel de mayor a menor; si empatan, por nombre alfabético.

### 41. Misiones pendientes

Tipo: varios · Archivo: MisionDAO · Copia de: `MisionDAO.findAll()`

```java
// MisionDAO
    public ArrayList<Mision> findPendientes() {
        String sql = "SELECT * FROM mision WHERE completada = FALSE ORDER BY id";
        ArrayList<Mision> misiones = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                misiones.add(leerMision(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return misiones;
    }
```

```java
// Main
    private static void listarMisionesPendientes() {
        ArrayList<Mision> misiones = misionDAO.findPendientes();
        System.out.println("--- Misiones pendientes ---");
        if (misiones.isEmpty()) {
            System.out.println("¡No queda nada por hacer!");
        }
        for (Mision mision : misiones) {
            System.out.println(mision);
        }
    }
```

Un buen sitio para usarlo: en `completarMision()` cambia `listarTodasLasMisiones()` por este listado.

### 42. Misiones sin asignar

Tipo: varios · Archivo: MisionDAO · Copia de: caso 41

```java
// MisionDAO
    public ArrayList<Mision> findSinAsignar() {
        String sql = "SELECT * FROM mision WHERE aventurero_id IS NULL ORDER BY id";
        ArrayList<Mision> misiones = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                misiones.add(leerMision(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return misiones;
    }
```

```java
// Main
    private static void listarMisionesSinAsignar() {
        ArrayList<Mision> misiones = misionDAO.findSinAsignar();
        System.out.println("--- Misiones sin asignar ---");
        if (misiones.isEmpty()) {
            System.out.println("Todas las misiones tienen aventurero.");
        }
        for (Mision mision : misiones) {
            System.out.println(mision);
        }
    }
```

### 43. Misiones de una dificultad

Tipo: varios (con `?`) · Archivo: MisionDAO · Copia de: `findByAventurero()`

```java
// MisionDAO
    public ArrayList<Mision> findByDificultad(int dificultad) {
        String sql = "SELECT * FROM mision WHERE dificultad = ? ORDER BY id";
        ArrayList<Mision> misiones = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, dificultad);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    misiones.add(leerMision(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return misiones;
    }
```

```java
// Main
    private static void listarMisionesPorDificultad() {
        int dificultad = leerEnteroEntre("Dificultad (1-5): ", 1, 5);
        ArrayList<Mision> misiones = misionDAO.findByDificultad(dificultad);
        System.out.println("--- Misiones de dificultad " + dificultad + " ---");
        if (misiones.isEmpty()) {
            System.out.println("No hay misiones con esa dificultad.");
        }
        for (Mision mision : misiones) {
            System.out.println(mision);
        }
    }
```

### 44. Misiones entre dificultad X e Y

Tipo: varios (BETWEEN, dos `?`) · Archivo: MisionDAO · Copia de: caso 43

```java
// MisionDAO
    public ArrayList<Mision> findEntreDificultad(int minimo, int maximo) {
        String sql = "SELECT * FROM mision WHERE dificultad BETWEEN ? AND ? ORDER BY dificultad, id";
        ArrayList<Mision> misiones = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, minimo);
            statement.setInt(2, maximo);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    misiones.add(leerMision(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return misiones;
    }
```

```java
// Main
    private static void listarMisionesEntreDificultades() {
        int minimo = leerEnteroEntre("Dificultad mínima (1-5): ", 1, 5);
        int maximo = leerEnteroEntre("Dificultad máxima (1-5): ", 1, 5);

        if (minimo > maximo) {
            System.out.println("El mínimo no puede ser mayor que el máximo.");
            return;
        }

        ArrayList<Mision> misiones = misionDAO.findEntreDificultad(minimo, maximo);
        System.out.println("--- Misiones con dificultad entre " + minimo + " y " + maximo + " ---");
        if (misiones.isEmpty()) {
            System.out.println("Ninguna.");
        }
        for (Mision mision : misiones) {
            System.out.println(mision);
        }
    }
```

`BETWEEN ? AND ?` incluye los dos extremos (igual que `>= ? AND <= ?`).

### 45. Buscar misiones por título (parcial)

Tipo: varios (LIKE con %) · Archivo: MisionDAO · Copia de: caso 38

```java
// MisionDAO
    public ArrayList<Mision> buscarPorTitulo(String texto) {
        String sql = "SELECT * FROM mision WHERE titulo ILIKE ? ORDER BY id";
        ArrayList<Mision> misiones = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + texto + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    misiones.add(leerMision(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return misiones;
    }
```

```java
// Main
    private static void buscarMisiones() {
        String texto = leerTexto("Texto a buscar en el título: ");
        ArrayList<Mision> misiones = misionDAO.buscarPorTitulo(texto);
        System.out.println("--- Misiones que contienen \"" + texto + "\" ---");
        if (misiones.isEmpty()) {
            System.out.println("Ninguna misión contiene ese texto.");
        }
        for (Mision mision : misiones) {
            System.out.println(mision);
        }
    }
```

### 46. Misiones pendientes de un aventurero

Tipo: varios (con `?` + condición fija) · Archivo: MisionDAO · Copia de: `findByAventurero()` añadiendo `AND completada = FALSE`

```java
// MisionDAO
    public ArrayList<Mision> findPendientesDe(int aventureroId) {
        String sql = "SELECT * FROM mision WHERE aventurero_id = ? AND completada = FALSE ORDER BY id";
        ArrayList<Mision> misiones = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    misiones.add(leerMision(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return misiones;
    }
```

```java
// Main
    private static void listarPendientesDeAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero: ");

        Aventurero aventurero = aventureroDAO.findById(id);
        if (aventurero == null) {
            System.out.println("No existe ningún aventurero con id " + id);
            return;
        }

        ArrayList<Mision> misiones = misionDAO.findPendientesDe(id);
        System.out.println("--- Misiones pendientes de " + aventurero.getNombre() + " ---");
        if (misiones.isEmpty()) {
            System.out.println("No tiene misiones pendientes.");
        }
        for (Mision mision : misiones) {
            System.out.println(mision);
        }
    }
```

Mismo Main que la opción 5 (`listarMisionesDeAventurero()`), solo cambia el método del DAO que se llama.

### 47. Aventureros sin misiones

Tipo: varios (NOT EXISTS) · Archivo: AventureroDAO · Copia de: `findAll()` + SQL del caso 27

```java
// AventureroDAO
    public ArrayList<Aventurero> findSinMisiones() {
        String sql = "SELECT * FROM aventurero a "
                   + "WHERE NOT EXISTS (SELECT 1 FROM mision m WHERE m.aventurero_id = a.id) "
                   + "ORDER BY a.id";
        ArrayList<Aventurero> aventureros = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                aventureros.add(leerAventurero(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return aventureros;
    }
```

```java
// Main
    private static void listarAventurerosSinMisiones() {
        ArrayList<Aventurero> aventureros = aventureroDAO.findSinMisiones();
        System.out.println("--- Aventureros sin misiones ---");
        if (aventureros.isEmpty()) {
            System.out.println("Todos los aventureros tienen alguna misión.");
        }
        for (Aventurero aventurero : aventureros) {
            System.out.println(aventurero);
        }
    }
```

Alternativa equivalente con LEFT JOIN: `SELECT a.* FROM aventurero a LEFT JOIN mision m ON m.aventurero_id = a.id WHERE m.id IS NULL`.

### 48. Lista de clases distintas

Tipo: varios (lista de String, DISTINCT) · Archivo: AventureroDAO · Copia de: `findAll()` cambiando el tipo de la lista

```java
// AventureroDAO
    public ArrayList<String> findClases() {
        String sql = "SELECT DISTINCT clase FROM aventurero WHERE clase IS NOT NULL ORDER BY clase";
        ArrayList<String> clases = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                clases.add(resultSet.getString("clase"));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return clases;
    }
```

```java
// Main
    private static void listarClases() {
        ArrayList<String> clases = aventureroDAO.findClases();
        System.out.println("--- Clases del gremio ---");
        for (String clase : clases) {
            System.out.println("- " + clase);
        }
    }
```

La lista es de `String`, no de `Aventurero`: en vez de `leerAventurero` se lee la columna directamente con `getString("clase")`.

### 49. Número de aventureros por clase

Tipo: varios (GROUP BY, lista de String) · Archivo: AventureroDAO · Copia de: caso 48 + `estadisticas()`

```java
// AventureroDAO
    public ArrayList<String> contarPorClases() {
        String sql = "SELECT clase, COUNT(*) AS total FROM aventurero GROUP BY clase ORDER BY total DESC, clase";
        ArrayList<String> resultado = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                resultado.add(resultSet.getString("clase") + ": " + resultSet.getInt("total"));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return resultado;
    }
```

```java
// Main
    private static void mostrarAventurerosPorClase() {
        ArrayList<String> lineas = aventureroDAO.contarPorClases();
        System.out.println("--- Aventureros por clase ---");
        for (String linea : lineas) {
            System.out.println(linea);
        }
    }
```

Truco rápido para el examen: en vez de crear una clase nueva (como `EstadisticaAventurero`), se monta el texto en el DAO y se devuelve una lista de `String`. Si te piden la clase, copia `EstadisticaAventurero` con los campos `clase` y `total`.

### 50. Retirar a un aventurero (transacción)

Tipo: sí/no con transacción · Archivo: AventureroDAO · Copia de: `MisionDAO.completar()`

Enunciado típico: *"Retirar a un aventurero: se marca como no disponible y sus misiones pendientes quedan sin asignar. Si una de las dos operaciones falla, no se guarda ninguna."*

```java
// AventureroDAO
    public boolean retirar(int id) {
        String sqlNoDisponible = "UPDATE aventurero SET disponible = FALSE WHERE id = ?";
        String sqlLiberar = "UPDATE mision SET aventurero_id = NULL WHERE aventurero_id = ? AND completada = FALSE";

        try {
            connection.setAutoCommit(false);

            // 1. Marcamos al aventurero como no disponible
            int filas;
            try (PreparedStatement statement = connection.prepareStatement(sqlNoDisponible)) {
                statement.setInt(1, id);
                filas = statement.executeUpdate();
            }
            if (filas == 0) {
                connection.rollback();
                return false;   // no existe el aventurero
            }

            // 2. Liberamos sus misiones pendientes (puede tener 0, no es error)
            try (PreparedStatement statement = connection.prepareStatement(sqlLiberar)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            // 3. Todo bien: confirmamos las dos operaciones a la vez
            connection.commit();
            return true;

        } catch (SQLException sqle) {
            try {
                connection.rollback();
            } catch (SQLException e) {
                mostrarError(e);
            }
            mostrarError(sqle);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                mostrarError(e);
            }
        }
        return false;
    }
```

```java
// Main
    private static void retirarAventurero() {
        listarAventureros();
        int id = leerEntero("Id del aventurero a retirar: ");

        if (aventureroDAO.retirar(id)) {
            System.out.println("Aventurero retirado. Sus misiones pendientes quedan sin asignar.");
        } else {
            System.out.println("No se ha retirado (no existe el id " + id + " o ha habido un error). No se ha guardado nada.");
        }
    }
```

Esquema de cualquier transacción (memorízalo):

1. `connection.setAutoCommit(false);`
2. Varias operaciones con su `PreparedStatement` cada una.
3. Si algo no cuadra → `connection.rollback(); return ...;`
4. Si todo bien → `connection.commit();`
5. `catch` → `rollback()`.
6. `finally` → `connection.setAutoCommit(true);` (si no, el resto del programa deja de guardar).

Otras transacciones que te pueden pedir con este mismo esquema:

- **Pasar las misiones de un aventurero a otro y borrar el primero**: `UPDATE mision SET aventurero_id = ? WHERE aventurero_id = ?` + `DELETE FROM aventurero WHERE id = ?`.
- **Completar una misión y dar tantos niveles como su dificultad**: en `completar()`, leer también `dificultad` en el SELECT y usar `UPDATE aventurero SET nivel = nivel + ? WHERE id = ?`.

---

## EXTRA – Añadir una tabla nueva

Enunciado típico: *"El gremio quiere guardar el inventario de cada aventurero. Cree la tabla OBJETO (id, nombre, valor, aventurero_id). Si se elimina un aventurero, sus objetos se eliminan también. Añada opciones para registrar un objeto, ver los objetos de un aventurero, eliminar un objeto y ver el inventario completo con el nombre del dueño."*

Aquí **sí** se tocan más archivos:

| Archivo | Qué se hace |
|---|---|
| `sql/gremio.sql` (DBeaver) | Probar el `CREATE TABLE` antes |
| `ConexionBD.java` | Constante con el `CREATE TABLE` + una línea en `crearTablas()` |
| `Objeto.java` | **Archivo nuevo**: copia de `Mision.java` |
| `ObjetoDAO.java` | **Archivo nuevo**: copia de `MisionDAO.java` |
| `Main.java` | Atributo `objetoDAO`, crearlo en `main()`, menú, switch y métodos |

| OBJETO | Tipo | Descripción |
|---|---|---|
| id | SERIAL | Identificador único |
| nombre | VARCHAR(100) | Nombre del objeto |
| valor | INT | Monedas de oro, por defecto 0 |
| aventurero_id | INT | Apunta a AVENTURERO(id), ON DELETE CASCADE |

### Paso 1 – Probar el SQL en DBeaver

```sql
CREATE TABLE IF NOT EXISTS objeto (
    id             SERIAL PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    valor          INT DEFAULT 0 CHECK (valor >= 0),
    aventurero_id  INT NOT NULL,
    FOREIGN KEY (aventurero_id) REFERENCES aventurero (id) ON DELETE CASCADE
);

INSERT INTO objeto (nombre, valor, aventurero_id) VALUES
    ('Espada larga', 50, 1),
    ('Báculo de roble', 80, 2),
    ('Poción de vida', 10, 2);

SELECT * FROM objeto;
```

Las tres opciones de `ON DELETE` que te pueden pedir:

| Opción | Qué pasa con los objetos al borrar al aventurero |
|---|---|
| `ON DELETE CASCADE` | Se borran también |
| `ON DELETE SET NULL` | Se quedan con `aventurero_id = NULL` (como las misiones; la columna no puede ser `NOT NULL`) |
| sin nada / `RESTRICT` | No deja borrar al aventurero mientras tenga objetos (da error) |

### Paso 2 – Crear la tabla desde Java (ConexionBD)

```java
// ConexionBD – nueva constante, debajo de SQL_CREAR_MISION
    private static final String SQL_CREAR_OBJETO =
            "CREATE TABLE IF NOT EXISTS objeto ("
            + " id SERIAL PRIMARY KEY,"
            + " nombre VARCHAR(100) NOT NULL,"
            + " valor INT DEFAULT 0 CHECK (valor >= 0),"
            + " aventurero_id INT NOT NULL,"
            + " FOREIGN KEY (aventurero_id) REFERENCES aventurero (id) ON DELETE CASCADE"
            + ")";
```

```java
// ConexionBD – en crearTablas(), DESPUÉS de crear aventurero
    public static void crearTablas() throws SQLException, ClassNotFoundException {
        try (Statement statement = getConexion().createStatement()) {
            statement.executeUpdate(SQL_CREAR_AVENTURERO);
            statement.executeUpdate(SQL_CREAR_MISION);
            statement.executeUpdate(SQL_CREAR_OBJETO);
        }
    }
```

El orden importa: `objeto` tiene una clave foránea hacia `aventurero`, así que `aventurero` tiene que existir antes.

**Ojo:** `IF NOT EXISTS` no modifica una tabla que ya existe. Si te equivocas en el `CREATE` y ya se ha creado, bórrala en DBeaver (`DROP TABLE objeto;`) y vuelve a ejecutar el programa.

### Paso 3 – El modelo (Objeto.java, archivo nuevo)

Copia `Mision.java`, cambia el nombre de la clase y los atributos. Aquí `aventureroId` es `int` y no `Integer`, porque la columna es `NOT NULL`.

```java
// Objeto.java (archivo nuevo)
package gremiojdbc;

/**
 * Representa una fila de la tabla OBJETO.
 */
public class Objeto {

    private int id;
    private String nombre;
    private int valor;
    private int aventureroId;

    // Solo se rellena en el listado con JOIN; no es una columna de la tabla
    private String nombreAventurero;

    // Constructor vacío (se usa al leer de la BBDD)
    public Objeto() {
    }

    // Constructor para crear un objeto nuevo (el id lo genera la BBDD)
    public Objeto(String nombre, int valor, int aventureroId) {
        this.nombre = nombre;
        this.valor = valor;
        this.aventureroId = aventureroId;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getValor() { return valor; }
    public void setValor(int valor) { this.valor = valor; }

    public int getAventureroId() { return aventureroId; }
    public void setAventureroId(int aventureroId) { this.aventureroId = aventureroId; }

    public String getNombreAventurero() { return nombreAventurero; }
    public void setNombreAventurero(String nombreAventurero) { this.nombreAventurero = nombreAventurero; }

    @Override
    public String toString() {
        return String.format("[%d] %-25s Valor: %-5d Aventurero: %d",
                id, nombre, valor, aventureroId);
    }
}
```

### Paso 4 – El DAO (ObjetoDAO.java, archivo nuevo)

Copia `MisionDAO.java`, borra lo que no sirva (el `enum` y `completar()`) y cambia tabla, columnas y tipo.

```java
// ObjetoDAO.java (archivo nuevo)
package gremiojdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Operaciones SQL sobre la tabla OBJETO.
 */
public class ObjetoDAO {

    private final Connection connection;

    public ObjetoDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Inserta un objeto y devuelve el id generado (o -1 si falla).
     */
    public int add(Objeto objeto) {
        String sql = "INSERT INTO objeto (nombre, valor, aventurero_id) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, objeto.getNombre());
            statement.setInt(2, objeto.getValor());
            statement.setInt(3, objeto.getAventureroId());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int idGenerado = resultSet.getInt("id");
                    objeto.setId(idGenerado);
                    return idGenerado;
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return -1;
    }

    /**
     * Borra un objeto por id. Devuelve true si se ha borrado alguna fila.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM objeto WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }

    /**
     * Devuelve todos los objetos.
     */
    public ArrayList<Objeto> findAll() {
        String sql = "SELECT * FROM objeto ORDER BY id";
        ArrayList<Objeto> objetos = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                objetos.add(leerObjeto(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return objetos;
    }

    /**
     * Devuelve los objetos de un aventurero.
     */
    public ArrayList<Objeto> findByAventurero(int aventureroId) {
        String sql = "SELECT * FROM objeto WHERE aventurero_id = ? ORDER BY id";
        ArrayList<Objeto> objetos = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    objetos.add(leerObjeto(resultSet));
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return objetos;
    }

    /**
     * Valor total del inventario de un aventurero (SUM).
     */
    public int valorTotal(int aventureroId) {
        String sql = "SELECT COALESCE(SUM(valor), 0) FROM objeto WHERE aventurero_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, aventureroId);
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

    /**
     * Todos los objetos con el nombre de su dueño (JOIN).
     * Aquí vale INNER JOIN: todos los objetos tienen aventurero (NOT NULL).
     */
    public ArrayList<Objeto> findAllConAventurero() {
        String sql = "SELECT o.*, a.nombre AS nombre_aventurero"
                + " FROM objeto o"
                + " JOIN aventurero a ON o.aventurero_id = a.id"
                + " ORDER BY a.nombre, o.nombre";
        ArrayList<Objeto> objetos = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Objeto objeto = leerObjeto(resultSet);
                objeto.setNombreAventurero(resultSet.getString("nombre_aventurero"));
                objetos.add(objeto);
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return objetos;
    }

    // Convierte la fila actual del ResultSet en un objeto Objeto
    private Objeto leerObjeto(ResultSet resultSet) throws SQLException {
        Objeto objeto = new Objeto();
        objeto.setId(resultSet.getInt("id"));
        objeto.setNombre(resultSet.getString("nombre"));
        objeto.setValor(resultSet.getInt("valor"));
        objeto.setAventureroId(resultSet.getInt("aventurero_id"));
        return objeto;
    }

    private void mostrarError(SQLException sqle) {
        System.out.println("Error en la base de datos: " + sqle.getMessage());
    }
}
```

### Paso 5 – Main

**a) Atributo y creación del DAO** (igual que los otros dos):

```java
// Main – atributos, debajo de "private static MisionDAO misionDAO;"
    private static ObjetoDAO objetoDAO;
```

```java
// Main – dentro de main(), debajo de "misionDAO = new MisionDAO(conexion);"
            objetoDAO = new ObjetoDAO(conexion);
```

**b) Menú y switch:**

```java
// Main – en mostrarMenu(), antes de "0. Salir"
        System.out.println("9. Registrar un objeto");
        System.out.println("10. Ver los objetos de un aventurero");
        System.out.println("11. Eliminar un objeto");
        System.out.println("12. Inventario completo del gremio");

// Main – en el switch, antes de "case 0"
                    case 9 -> registrarObjeto();
                    case 10 -> listarObjetosDeAventurero();
                    case 11 -> eliminarObjeto();
                    case 12 -> listarInventarioCompleto();
```

**c) Métodos nuevos** (antes de `// ---------- Lectura de teclado`):

```java
// Main
    private static void registrarObjeto() {
        String nombre = leerTexto("Nombre del objeto: ");
        int valor = leerEnteroMinimo("Valor (monedas de oro): ", 0);

        listarAventureros();
        int aventureroId = leerEntero("Id del aventurero dueño: ");
        if (aventureroDAO.findById(aventureroId) == null) {
            System.out.println("No existe ningún aventurero con id " + aventureroId);
            return;
        }

        int id = objetoDAO.add(new Objeto(nombre, valor, aventureroId));
        if (id != -1) {
            System.out.println("Objeto registrado con id " + id);
        }
    }

    private static void listarObjetosDeAventurero() {
        listarAventureros();
        int aventureroId = leerEntero("Id del aventurero: ");

        Aventurero aventurero = aventureroDAO.findById(aventureroId);
        if (aventurero == null) {
            System.out.println("No existe ningún aventurero con id " + aventureroId);
            return;
        }

        ArrayList<Objeto> objetos = objetoDAO.findByAventurero(aventureroId);
        System.out.println("--- Inventario de " + aventurero.getNombre() + " ---");
        if (objetos.isEmpty()) {
            System.out.println("No tiene objetos.");
        }
        for (Objeto objeto : objetos) {
            System.out.println(objeto);
        }
        System.out.println("Valor total: " + objetoDAO.valorTotal(aventureroId) + " monedas de oro");
    }

    private static void eliminarObjeto() {
        ArrayList<Objeto> objetos = objetoDAO.findAll();
        for (Objeto objeto : objetos) {
            System.out.println(objeto);
        }
        int id = leerEntero("Id del objeto a eliminar: ");

        if (objetoDAO.delete(id)) {
            System.out.println("Objeto eliminado.");
        } else {
            System.out.println("No existe ningún objeto con id " + id);
        }
    }

    private static void listarInventarioCompleto() {
        ArrayList<Objeto> objetos = objetoDAO.findAllConAventurero();
        System.out.println("--- Inventario del gremio ---");
        if (objetos.isEmpty()) {
            System.out.println("No hay objetos.");
        }
        for (Objeto objeto : objetos) {
            System.out.printf("%-22s %-25s Valor: %d%n",
                    objeto.getNombreAventurero(), objeto.getNombre(), objeto.getValor());
        }
    }
```

### Paso 6 – Probar

1. Ejecutar el programa: la tabla se crea sola (compruébalo en DBeaver con `SELECT * FROM objeto;`).
2. Registrar un objeto a un aventurero que existe y a uno que no existe (id 99).
3. Ver los objetos de un aventurero y el valor total.
4. Eliminar un aventurero (opción 3) y comprobar que sus objetos han desaparecido (`CASCADE`), mientras que sus misiones siguen ahí sin asignar (`SET NULL`).

### Variante: añadir una columna a una tabla que ya existe

Si en vez de una tabla te piden un campo nuevo (por ejemplo, `oro` en `aventurero`), `CREATE TABLE IF NOT EXISTS` no sirve porque la tabla ya existe. Se usa `ALTER TABLE`:

```java
// ConexionBD – nueva constante y una línea más en crearTablas(), después de SQL_CREAR_AVENTURERO
    private static final String SQL_ADD_ORO =
            "ALTER TABLE aventurero ADD COLUMN IF NOT EXISTS oro INT DEFAULT 0";

            statement.executeUpdate(SQL_ADD_ORO);
```

Y después: atributo `oro` + getter/setter en `Aventurero.java`, `aventurero.setOro(resultSet.getInt("oro"));` en `leerAventurero()`, añadirlo al `toString()` y, si se pide al registrar, al `INSERT` de `add()` (un `?` más).

---

## Resumen de SQL y Java

| Quiero… | SQL / Java |
|---|---|
| Saber si ha cambiado algo | `return statement.executeUpdate() > 0;` → `boolean` |
| Saber cuántas filas ha cambiado | `return statement.executeUpdate();` → `int` |
| Contar / sumar / máximo / media | `COUNT(*)`, `SUM(col)`, `MAX(col)`, `AVG(col)` + `getInt(1)` / `getDouble(1)` |
| Evitar NULL en SUM/MAX/AVG | `COALESCE(SUM(col), 0)` |
| Uno solo (el mayor, el último…) | `ORDER BY col DESC LIMIT 1` + `if (resultSet.next())` |
| Texto sin distinguir mayúsculas | `col ILIKE ?` |
| Texto que contiene | `col ILIKE ?` + `setString(1, "%" + texto + "%")` |
| Rango incluido | `col BETWEEN ? AND ?` |
| Campo vacío | `col IS NULL` / `col IS NOT NULL` (nunca `= NULL`) |
| Vaciar un campo | `SET col = NULL` o `setNull(n, Types.INTEGER)` |
| Invertir un boolean | `SET disponible = NOT disponible` |
| Sumar a lo que ya hay | `SET nivel = nivel + ?` |
| Sin repetidos | `SELECT DISTINCT col` |
| Los que no tienen relacionados | `WHERE NOT EXISTS (SELECT 1 FROM mision m WHERE m.aventurero_id = a.id)` |
| Datos de las dos tablas | `JOIN` (solo los que tienen pareja) / `LEFT JOIN` (todos los de la izquierda) |
| Agrupar y contar | `GROUP BY col` + `COUNT(...)` |
| Lista de textos | `ArrayList<String>` + `getString("col")` |
| Varias operaciones juntas | `setAutoCommit(false)` → `commit()` / `rollback()` → `setAutoCommit(true)` |
| Varios `?` | un `setX` por cada uno, en el orden en que aparecen en el SQL, empezando en 1 |
