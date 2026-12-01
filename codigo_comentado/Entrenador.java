// =====================================================================
//  Entrenador.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: representar UNA FILA de la tabla entrenador como objeto Java.
//  Es un POJO: solo guarda datos (atributos + constructores +
//  getters/setters + toString). No sabe nada de la base de datos.
// =====================================================================

package bloodbowljdbc;

/**
 * Representa una fila de la tabla ENTRENADOR.
 */
public class Entrenador {

    // Un atributo por cada columna de la tabla.
    // Son private: solo se accede a ellos con getters y setters (encapsulación).
    private int id;            // columna id
    private String nombre;     // columna nombre
    private String raza;       // columna raza
    private int nPartidos;     // columna n_partidos (en Java se escribe en camelCase, sin guion bajo)

    // Constructor VACÍO: lo usa el DAO al leer de la BD.
    // Crea el objeto sin datos y después lo rellena con los setters
    // (ver EntrenadorDAO.leerEntrenador).
    public Entrenador() {
    }

    // Constructor CON DATOS: lo usa Main al crear un entrenador nuevo.
    // No recibe id porque el id lo genera la BD (SERIAL) al hacer el INSERT.
    // Los partidos empiezan en 0.
    public Entrenador(String nombre, String raza) {
        this.nombre = nombre;   // this.nombre = el atributo; nombre = el parámetro recibido
        this.raza = raza;
        this.nPartidos = 0;
    }

    // ---------------------------------------------------------------
    // GETTERS (leer un atributo) y SETTERS (cambiar un atributo).
    // Están escritos en una sola línea solo para que ocupen menos.
    // ---------------------------------------------------------------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public int getPartidos() { return nPartidos; }
    public void setPartidos(int nPartidos) { this.nPartidos = nPartidos; }

    // toString: decide cómo se ve el objeto al hacer System.out.println(entrenador).
    // @Override = estamos sustituyendo el toString que todas las clases heredan de Object.
    @Override
    public String toString() {
        // String.format rellena los huecos en orden:
        //   %d   → número entero        (id)
        //   %-25s → texto de 25 caracteres de ancho, alineado a la izquierda (nombre)
        //   %-12s → texto de 12 caracteres de ancho (raza)
        //   %d   → número entero        (nPartidos)
        // El ancho fijo hace que los listados salgan en columnas.
        // Ejemplo: [1] Griff Oberwald            Raza: humano       Partidos: 12
        return String.format("[%d] %-25s Raza: %-12s Partidos: %d", id, nombre, raza, nPartidos);
    }
}
