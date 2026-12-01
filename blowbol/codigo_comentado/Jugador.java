// =====================================================================
//  Jugador.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: representar UNA FILA de la tabla jugador como objeto Java.
//  Mismo esquema que Entrenador.java (POJO).
// =====================================================================

package bloodbowljdbc;

/**
 * Representa una fila de la tabla JUGADOR.
 * entrenadorId es Integer (no int) porque puede ser NULL
 * cuando se borra su entrenador (ON DELETE SET NULL).
 */
public class Jugador {

    private int id;                  // columna id
    private String nombre;           // columna nombre
    private String posicion;         // columna posicion
    private boolean herido;          // columna herido (true / false)

    // MUY IMPORTANTE (pregunta típica de examen):
    // Integer y no int. Un int es un tipo primitivo y NO puede valer null.
    // Integer es un objeto y SÍ puede valer null.
    // Como la columna entrenador_id puede ser NULL (ON DELETE SET NULL),
    // hace falta Integer.
    private Integer entrenadorId;    // columna entrenador_id

    // Constructor VACÍO: lo usa el DAO al leer de la BD (ver JugadorDAO.leerJugador).
    public Jugador() {
    }

    // Constructor CON DATOS: lo usa Main al crear un jugador nuevo.
    // Sin id, porque lo genera la BD.
    public Jugador(String nombre, String posicion, boolean herido, Integer entrenadorId) {
        this.nombre = nombre;
        this.posicion = posicion;
        this.herido = herido;
        this.entrenadorId = entrenadorId;
    }

    // Getters y setters.
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPosicion() { return posicion; }
    public void setPosicion(String posicion) { this.posicion = posicion; }

    // Para los boolean, el getter se llama "isX" en lugar de "getX" (convención de Java).
    public boolean isHerido() { return herido; }
    public void setHerido(boolean herido) { this.herido = herido; }

    public Integer getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(Integer entrenadorId) { this.entrenadorId = entrenadorId; }

    @Override
    public String toString() {
        // Operador ternario:  condición ? valorSiTrue : valorSiFalse
        //   herido ? "Sí" : "No"  → si herido es true escribe "Sí", si no "No"
        //   entrenadorId == null ? "sin entrenador" : entrenadorId
        //       → si no tiene entrenador, escribe "sin entrenador"; si tiene, su id
        // %s acepta cualquier cosa (texto o número), por eso sirve para el último hueco.
        return String.format("[%d] %-25s Posición: %-10s Herido: %-3s Entrenador: %s",
                id, nombre, posicion, herido ? "Sí" : "No",
                entrenadorId == null ? "sin entrenador" : entrenadorId);
    }
}
