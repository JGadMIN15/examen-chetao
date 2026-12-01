// =====================================================================
//  EntrenadorDAO.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: TODO el SQL de la tabla entrenador (CRUD).
//  DAO = Data Access Object. Main nunca escribe SQL: llama a estos métodos.
//
//  Leyenda de los comentarios:
//    [FIJO]   → línea que es siempre igual en todos los métodos del DAO
//    [CAMBIA] → línea que cambias al copiar el método para hacer otro
// =====================================================================

package bloodbowljdbc;

import java.sql.Connection;          // la conexión con la BD
import java.sql.PreparedStatement;   // SQL con huecos ? que se rellenan con setX
import java.sql.ResultSet;           // las filas que devuelve un SELECT
import java.sql.SQLException;        // error de la BD
import java.util.ArrayList;          // lista de objetos

/**
 * Operaciones CRUD sobre la tabla ENTRENADOR.
 */
public class EntrenadorDAO {

    // La conexión que se recibe desde Main. "final" = una vez asignada no cambia.
    private final Connection connection;

    // Constructor: Main crea el DAO pasándole la conexión ya abierta.
    //   entrenadorDAO = new EntrenadorDAO(conexion);
    public EntrenadorDAO(Connection connection) {
        this.connection = connection;
    }

    // =================================================================
    // CREATE: insertar
    // =================================================================

    /**
     * Inserta un entrenador y devuelve el id generado (o -1 si falla).
     */
    public int add(Entrenador entrenador) {
        // 3 huecos ? → uno por cada columna. No se pone id: lo genera SERIAL.
        // RETURNING id (solo PostgreSQL): el INSERT devuelve una fila con el id creado.
        String sql = "INSERT INTO entrenador (nombre, raza, n_partidos) VALUES (?, ?, ?) RETURNING id";  // [CAMBIA]

        // [FIJO] Preparar la sentencia. El try (...) la cierra sola al acabar.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Rellenar los ? en orden. Los índices empiezan en 1, no en 0.  [CAMBIA]
            statement.setString(1, entrenador.getNombre());   // 1er ? → texto
            statement.setString(2, entrenador.getRaza());     // 2º ?  → texto
            statement.setInt(3, entrenador.getPartidos());    // 3er ? → número

            // executeQuery (y no executeUpdate) porque, por el RETURNING, devuelve una fila.
            try (ResultSet resultSet = statement.executeQuery()) {
                // if: solo esperamos UNA fila (la del id nuevo).
                if (resultSet.next()) {
                    int idGenerado = resultSet.getInt("id");  // leer la columna "id" de esa fila
                    entrenador.setId(idGenerado);             // guardar el id también en el objeto
                    return idGenerado;
                }
            }
        } catch (SQLException sqle) {      // [FIJO]
            mostrarError(sqle);            // [FIJO]
        }
        return -1;   // si algo falló, -1 indica a Main que no se ha insertado
    }

    // =================================================================
    // DELETE: borrar
    // =================================================================

    /**
     * Borra un entrenador por id. Devuelve true si se ha borrado alguna fila.
     * Sus jugadores NO se borran: su entrenador_id pasa a NULL (ON DELETE SET NULL).
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM entrenador WHERE id = ?";                      // [CAMBIA]
        try (PreparedStatement statement = connection.prepareStatement(sql)) {   // [FIJO]
            statement.setInt(1, id);                                             // [CAMBIA]
            // executeUpdate devuelve cuántas filas se han borrado.
            // > 0 → true si existía; 0 → false (ese id no existía).
            return statement.executeUpdate() > 0;
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return false;
    }

    // =================================================================
    // READ: consultar
    // =================================================================

    /**
     * Devuelve todos los entrenadores ordenados por id.
     */
    public ArrayList<Entrenador> findAll() {
        String sql = "SELECT * FROM entrenador ORDER BY id";            // [CAMBIA]  * = todas las columnas
        ArrayList<Entrenador> entrenadores = new ArrayList<>();         // caja vacía para los resultados

        // Aquí hay DOS recursos dentro del mismo try (separados por ;):
        // como no hay ? que rellenar, se puede ejecutar la consulta directamente.
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            // while: puede haber muchas filas. next() avanza a la siguiente
            // y devuelve false cuando ya no quedan.
            while (resultSet.next()) {
                // Convertir la fila actual en un objeto Entrenador y meterlo en la lista.
                entrenadores.add(leerEntrenador(resultSet));
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return entrenadores;   // lista llena, o vacía si no hay ninguno
    }

    /**
     * Busca un entrenador por id. Devuelve null si no existe.
     */
    public Entrenador findById(int id) {
        String sql = "SELECT * FROM entrenador WHERE id = ?";                    // [CAMBIA]
        try (PreparedStatement statement = connection.prepareStatement(sql)) {   // [FIJO]
            statement.setInt(1, id);                                             // [CAMBIA]
            try (ResultSet resultSet = statement.executeQuery()) {               // [FIJO en los SELECT]
                // if (no while): como mucho habrá UNA fila, porque el id es único.
                if (resultSet.next()) {
                    return leerEntrenador(resultSet);
                }
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return null;   // null = no existe. Main lo comprueba con: if (entrenador == null)
    }

    // =================================================================
    // UPDATE con TRANSACCIÓN (opción 6, opcional)
    // =================================================================

    /**
     * OPCIONAL: suma 1 a n_partidos de los dos entrenadores en una única transacción.
     * Si alguno no existe, no se modifica ninguno.
     */
    public boolean jugarPartido(int idLocal, int idVisitante) {
        // n_partidos = n_partidos + 1 → coge el valor actual y le suma 1.
        String sql = "UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?";
        try {
            // Desactivar el autocommit: a partir de aquí NADA se guarda de verdad
            // hasta que se llame a commit(). Así los dos UPDATE van "juntos".
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Se reutiliza la misma sentencia dos veces cambiando el valor del ?.
                statement.setInt(1, idLocal);
                int filasLocal = statement.executeUpdate();       // 1 si existe, 0 si no

                statement.setInt(1, idVisitante);
                int filasVisitante = statement.executeUpdate();   // 1 si existe, 0 si no

                if (filasLocal == 1 && filasVisitante == 1) {
                    connection.commit();     // los dos existen → guardar los dos cambios
                    return true;
                }
                connection.rollback();       // alguno no existe → deshacer TODO
            }
        } catch (SQLException sqle) {
            // Si hay un error a mitad, también se deshace todo.
            // rollback también puede fallar, por eso va en su propio try.
            try {
                connection.rollback();
            } catch (SQLException e) {
                mostrarError(e);
            }
            mostrarError(sqle);
        } finally {
            // finally se ejecuta SIEMPRE (haya ido bien, mal, o con return).
            // Hay que volver a activar el autocommit, porque la conexión es compartida:
            // si se quedara en false, los siguientes INSERT/DELETE nunca se guardarían.
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                mostrarError(e);
            }
        }
        return false;
    }

    // =================================================================
    // MÉTODOS PRIVADOS AUXILIARES (solo se usan dentro de esta clase)
    // =================================================================

    // Convierte la fila actual del ResultSet en un objeto Entrenador.
    // Se usa en findAll y findById para no repetir estas líneas.
    // "throws SQLException": si falla, el error lo captura el método que lo llamó.
    private Entrenador leerEntrenador(ResultSet resultSet) throws SQLException {
        Entrenador entrenador = new Entrenador();                    // objeto vacío (constructor vacío)
        entrenador.setId(resultSet.getInt("id"));                    // columna id         → atributo id
        entrenador.setNombre(resultSet.getString("nombre"));         // columna nombre     → atributo nombre
        entrenador.setRaza(resultSet.getString("raza"));             // columna raza       → atributo raza
        entrenador.setPartidos(resultSet.getInt("n_partidos"));      // columna n_partidos → atributo nPartidos
        return entrenador;
    }

    // Muestra el mensaje de error de la BD. Se usa en todos los catch.
    private void mostrarError(SQLException sqle) {
        System.out.println("Error en la base de datos: " + sqle.getMessage());
    }
}
