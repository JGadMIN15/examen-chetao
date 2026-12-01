// =====================================================================
//  JugadorDAO.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: TODO el SQL de la tabla jugador (CRUD).
//  Misma estructura que EntrenadorDAO. Aquí se explica sobre todo lo
//  que es DISTINTO (NULL en entrenador_id, findByEntrenador, lesionar).
//
//    [FIJO]   → siempre igual en todos los métodos
//    [CAMBIA] → lo que cambias al copiarlo para hacer otro método
// =====================================================================

package bloodbowljdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;          // tipos SQL; se usa Types.INTEGER en setNull
import java.util.ArrayList;

/**
 * Operaciones CRUD sobre la tabla JUGADOR.
 */
public class JugadorDAO {

    // La misma conexión que usa EntrenadorDAO (Main pasa la misma a los dos).
    private final Connection connection;

    public JugadorDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Inserta un jugador y devuelve el id generado (o -1 si falla,
     * por ejemplo si el entrenador indicado no existe).
     */
    public int add(Jugador jugador) {
        // 4 huecos ?; "herido" se envía aunque la tabla tenga DEFAULT FALSE.
        String sql = "INSERT INTO jugador (nombre, posicion, herido, entrenador_id) VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, jugador.getNombre());     // texto
            statement.setString(2, jugador.getPosicion());   // texto
            statement.setBoolean(3, jugador.isHerido());     // true/false

            // entrenador_id puede ser null. setInt NO acepta null (recibe un int primitivo),
            // así que en ese caso hay que usar setNull indicando el tipo SQL de la columna.
            if (jugador.getEntrenadorId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, jugador.getEntrenadorId());
            }

            // Igual que en EntrenadorDAO.add: RETURNING id → executeQuery.
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int idGenerado = resultSet.getInt("id");
                    jugador.setId(idGenerado);
                    return idGenerado;
                }
            }
        } catch (SQLException sqle) {
            // Si el entrenador_id no existe en la tabla entrenador, PostgreSQL lanza
            // "violates foreign key constraint" y se llega aquí.
            mostrarError(sqle);
        }
        return -1;
    }

    /**
     * Borra un jugador por id. Devuelve true si se ha borrado alguna fila.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM jugador WHERE id = ?";                         // [CAMBIA]
        try (PreparedStatement statement = connection.prepareStatement(sql)) {   // [FIJO]
            statement.setInt(1, id);                                             // [CAMBIA]
            return statement.executeUpdate() > 0;                                // true si existía
        } catch (SQLException sqle) {                                            // [FIJO]
            mostrarError(sqle);                                                  // [FIJO]
        }
        return false;
    }

    /**
     * Devuelve todos los jugadores.
     * PLANTILLA para "listar sin parámetros".
     */
    public ArrayList<Jugador> findAll() {
        String sql = "SELECT * FROM jugador ORDER BY id";                        // [CAMBIA]
        ArrayList<Jugador> jugadores = new ArrayList<>();                        // caja vacía

        try (PreparedStatement statement = connection.prepareStatement(sql);    // [FIJO]
             ResultSet resultSet = statement.executeQuery()) {                   // [FIJO]
            while (resultSet.next()) {                                           // [FIJO] una vuelta por fila
                jugadores.add(leerJugador(resultSet));                           // fila → objeto → lista
            }
        } catch (SQLException sqle) {
            mostrarError(sqle);
        }
        return jugadores;
    }

    /**
     * Devuelve los jugadores asociados a un entrenador.
     * PLANTILLA para "listar con un parámetro" (el más copiado en el examen).
     */
    public ArrayList<Jugador> findByEntrenador(int entrenadorId) {               // [CAMBIA] nombre y parámetro
        String sql = "SELECT * FROM jugador WHERE entrenador_id = ? ORDER BY id"; // [CAMBIA]
        ArrayList<Jugador> jugadores = new ArrayList<>();                        // [CAMBIA] solo el tipo

        // A diferencia de findAll, aquí el ResultSet va en un try DENTRO del primero,
        // porque antes de ejecutar hay que rellenar el ? con setInt.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {   // [FIJO]
            statement.setInt(1, entrenadorId);                                   // [CAMBIA] setInt/setString
            try (ResultSet resultSet = statement.executeQuery()) {               // [FIJO]
                while (resultSet.next()) {                                       // [FIJO]
                    jugadores.add(leerJugador(resultSet));                       // [CAMBIA] leerJugador/leerEntrenador
                }
            }
        } catch (SQLException sqle) {                                            // [FIJO]
            mostrarError(sqle);                                                  // [FIJO]
        }
        return jugadores;                                                        // [CAMBIA] nombre de la lista
    }

    /**
     * Marca a un jugador como herido (herido = TRUE).
     * Devuelve true si el jugador existía.
     * PLANTILLA para "UPDATE de un campo por id".
     */
    public boolean lesionar(int id) {                                            // [CAMBIA]
        // TRUE va escrito en el SQL porque siempre es el mismo valor: no necesita ?.
        String sql = "UPDATE jugador SET herido = TRUE WHERE id = ?";            // [CAMBIA]
        try (PreparedStatement statement = connection.prepareStatement(sql)) {   // [FIJO]
            statement.setInt(1, id);                                             // [CAMBIA]
            return statement.executeUpdate() > 0;                                // [FIJO en UPDATE/DELETE]
        } catch (SQLException sqle) {                                            // [FIJO]
            mostrarError(sqle);                                                  // [FIJO]
        }
        return false;                                                            // [FIJO]
    }

    // Convierte la fila actual del ResultSet en un objeto Jugador.
    private Jugador leerJugador(ResultSet resultSet) throws SQLException {
        Jugador jugador = new Jugador();
        jugador.setId(resultSet.getInt("id"));
        jugador.setNombre(resultSet.getString("nombre"));
        jugador.setPosicion(resultSet.getString("posicion"));
        jugador.setHerido(resultSet.getBoolean("herido"));

        // PROBLEMA: si entrenador_id es NULL en la BD, getInt devuelve 0 (no null).
        // SOLUCIÓN: wasNull() dice si el ÚLTIMO valor leído era NULL.
        //   - Si era NULL → guardamos null en el objeto.
        //   - Si no       → guardamos el número leído.
        // (Por eso entrenadorId es Integer en la clase Jugador.)
        int entrenadorId = resultSet.getInt("entrenador_id");
        jugador.setEntrenadorId(resultSet.wasNull() ? null : entrenadorId);
        return jugador;
    }

    private void mostrarError(SQLException sqle) {
        System.out.println("Error en la base de datos: " + sqle.getMessage());
    }
}
