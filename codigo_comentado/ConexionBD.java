// =====================================================================
//  ConexionBD.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: abrir la conexión con PostgreSQL, crear las tablas si no
//  existen y cerrar la conexión al terminar.
// =====================================================================

package bloodbowljdbc;

import java.sql.Connection;      // la conexión abierta con la base de datos
import java.sql.DriverManager;   // la clase de JDBC que abre conexiones a partir de una URL
import java.sql.SQLException;    // el error que lanza JDBC cuando algo falla en la BD
import java.sql.Statement;       // para ejecutar SQL sin parámetros (sin ?)

/**
 * Gestiona la conexión con PostgreSQL usando los datos de config.xml
 * y crea las tablas si no existen.
 */
public class ConexionBD {

    // Única conexión de todo el programa. Es static para que sea compartida:
    // la usan Main y los dos DAO. Empieza a null (todavía no se ha abierto).
    private static Connection conexion;

    // ---------------------------------------------------------------
    // SENTENCIAS SQL PARA CREAR LAS TABLAS
    // "static final" = constante: no cambia nunca.
    // Se escriben como varios trozos unidos con + solo para que se lean mejor.
    // ---------------------------------------------------------------

    private static final String SQL_CREAR_ENTRENADOR =
            "CREATE TABLE IF NOT EXISTS entrenador ("   // IF NOT EXISTS: si ya existe, no hace nada (no da error ni borra datos)
            + " id SERIAL PRIMARY KEY,"                 // SERIAL = número autoincremental; PRIMARY KEY = único y no nulo
            + " nombre VARCHAR(100) NOT NULL,"          // texto de hasta 100 caracteres, obligatorio
            + " raza VARCHAR(50),"                      // texto de hasta 50 caracteres, opcional
            + " n_partidos INT DEFAULT 0"               // número; si no se indica en el INSERT, vale 0
            + ")";

    private static final String SQL_CREAR_JUGADOR =
            "CREATE TABLE IF NOT EXISTS jugador ("
            + " id SERIAL PRIMARY KEY,"
            + " nombre VARCHAR(100) NOT NULL,"
            + " posicion VARCHAR(50),"
            + " herido BOOLEAN DEFAULT FALSE,"          // verdadero/falso; por defecto FALSE (no herido)
            + " entrenador_id INT,"                     // id del entrenador de este jugador (puede ser NULL)
            // CLAVE FORÁNEA: entrenador_id solo puede valer un id que exista en entrenador (o NULL).
            // ON DELETE SET NULL: si se borra el entrenador, este campo pasa a NULL
            // y el jugador NO se borra.
            + " FOREIGN KEY (entrenador_id) REFERENCES entrenador (id) ON DELETE SET NULL"
            + ")";

    /**
     * Abre la conexión (solo la primera vez) y la devuelve.
     * "throws" = este método no captura esos errores: los pasa a quien lo llama (Main).
     */
    public static Connection getConexion() throws SQLException, ClassNotFoundException {
        // Solo se abre si todavía no hay conexión o si estaba cerrada.
        // Si ya hay una abierta, se reutiliza (no se abren conexiones de más).
        if (conexion == null || conexion.isClosed()) {
            // Carga en memoria la clase del driver de PostgreSQL (está en el .jar)
            // usando el nombre que viene de config.xml. Si no está el .jar → ClassNotFoundException.
            Class.forName(ConfiguracionXML.getDriver());

            // Abre la conexión real con el servidor usando url, usuario y contraseña del XML.
            // Si el servidor está apagado o la contraseña es incorrecta → SQLException.
            conexion = DriverManager.getConnection(
                    ConfiguracionXML.getUrl(),
                    ConfiguracionXML.getUsuario(),
                    ConfiguracionXML.getPassword());
        }
        return conexion;
    }

    /**
     * Crea las tablas ENTRENADOR y JUGADOR si todavía no existen.
     * Entrenador va primero porque Jugador tiene una clave foránea hacia ella.
     */
    public static void crearTablas() throws SQLException, ClassNotFoundException {
        // try-with-resources: el Statement se cierra solo al salir del bloque.
        // Se usa Statement (no PreparedStatement) porque el SQL no tiene ? que rellenar.
        try (Statement statement = getConexion().createStatement()) {
            // executeUpdate: para SQL que no devuelve filas (CREATE, INSERT, UPDATE, DELETE).
            statement.executeUpdate(SQL_CREAR_ENTRENADOR);   // primero la tabla "padre"
            statement.executeUpdate(SQL_CREAR_JUGADOR);      // después la que tiene la FK hacia ella
        }
    }

    /**
     * Cierra la conexión. Se llama al salir del programa (desde el finally de Main).
     */
    public static void cerrarConexion() {
        try {
            // Solo se cierra si existe y sigue abierta (evita errores al cerrar dos veces).
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión con la base de datos cerrada.");
            }
        } catch (SQLException e) {
            // Aquí sí se captura el error (no hay throws), porque es lo último que se hace.
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
