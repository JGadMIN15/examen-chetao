// =====================================================================
//  Main.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: el menú. Habla con el usuario (Scanner, println) y llama
//  a los DAO. NO contiene SQL.
// =====================================================================

package bloodbowljdbc;

import java.sql.Connection;     // para guardar la conexión que devuelve ConexionBD
import java.util.ArrayList;     // las listas que devuelven los DAO
import java.util.Scanner;       // para leer lo que escribe el usuario

/**
 * Menú principal de gestión de la liga de Blood Bowl.
 */
public class Main {

    // Lector de teclado. Uno solo para todo el programa.
    // static: todos los métodos de Main son static y lo pueden usar.
    private static final Scanner teclado = new Scanner(System.in);

    // Los dos DAO. Son atributos static para que TODOS los métodos del menú
    // (anadir, eliminar, listar...) los puedan usar sin pasárselos como parámetro.
    // Se crean dentro de main(), cuando ya hay conexión.
    private static EntrenadorDAO entrenadorDAO;
    private static JugadorDAO jugadorDAO;

    // =================================================================
    // MAIN: punto de entrada. Es lo primero que se ejecuta.
    // =================================================================
    public static void main(String[] args) {
        try {
            // 1. Abrir la conexión. Aquí, sin que se vea, se ejecuta el bloque
            //    static de ConfiguracionXML que lee config.xml.
            Connection conexion = ConexionBD.getConexion();

            // 2. Crear las tablas si no existen (CREATE TABLE IF NOT EXISTS).
            ConexionBD.crearTablas();
            System.out.println("Conectado a " + ConfiguracionXML.getUrl());

            // 3. Crear los DAO pasándoles la MISMA conexión.
            entrenadorDAO = new EntrenadorDAO(conexion);
            jugadorDAO = new JugadorDAO(conexion);

            // 4. Bucle del menú.
            // do-while (y no while): el menú se muestra al menos una vez,
            // y se repite mientras la opción no sea 0.
            int opcion;
            do {
                mostrarMenu();
                opcion = leerEntero("Elige una opción: ");

                // switch con flechas (Java 14+): según la opción, llama a un método.
                // No necesita "break" como el switch clásico.
                switch (opcion) {
                    case 1 -> anadir();
                    case 2 -> eliminar();
                    case 3 -> listarEntrenadores();
                    case 4 -> listarJugadoresDeEntrenador();
                    case 5 -> lesionarJugador();
                    case 6 -> jugarPartido();
                    case 0 -> System.out.println("¡Hasta el próximo partido!");
                    default -> System.out.println("Opción no válida.");   // cualquier otro número
                }
            } while (opcion != 0);

        } catch (Exception e) {
            // Captura cualquier error al conectar: servidor apagado, contraseña mal,
            // falta el .jar del driver, etc.
            System.err.println("No se ha podido conectar con la base de datos: " + e.getMessage());
        } finally {
            // finally se ejecuta SIEMPRE: al salir con 0 y también si hubo un error.
            // Así la conexión nunca se queda abierta.
            ConexionBD.cerrarConexion();
        }
    }

    // Imprime las opciones. Para añadir una opción nueva: una línea aquí
    // (antes de "0. Salir") + un case en el switch + un método.
    private static void mostrarMenu() {
        System.out.println();   // línea en blanco para separar
        System.out.println("===== LIGA BLOOD BOWL =====");
        System.out.println("1. Añadir entrenador o jugador");
        System.out.println("2. Eliminar entrenador o jugador");
        System.out.println("3. Listar entrenadores");
        System.out.println("4. Listar jugadores de un entrenador");
        System.out.println("5. Lesionar a un jugador");
        System.out.println("6. Jugar un partido");
        System.out.println("0. Salir");
    }

    // ---------- 1. Añadir ----------

    private static void anadir() {
        // toUpperCase: pasa a mayúsculas, así "e" y "E" funcionan igual.
        String tipo = leerTexto("¿Entrenador (E) o jugador (J)? ").toUpperCase();

        // Los String se comparan con equals, NUNCA con ==.
        if (tipo.equals("E")) {
            String nombre = leerTexto("Nombre: ");
            String raza = leerTexto("Raza (humano, orco, elfo...): ");

            // Crear el objeto (sin id) y pasárselo al DAO, que hace el INSERT
            // y devuelve el id generado (o -1 si falla).
            int id = entrenadorDAO.add(new Entrenador(nombre, raza));
            if (id != -1) {
                System.out.println("Entrenador creado con id " + id);
            }

        } else if (tipo.equals("J")) {
            String nombre = leerTexto("Nombre: ");
            String posicion = leerTexto("Posición (Corredor, Línea, Blitzer, Big Guy...): ");
            listarEntrenadores();   // enseñar los entrenadores para que el usuario vea los ids
            int entrenadorId = leerEntero("Id del entrenador: ");

            // Validación: comprobar que el entrenador existe ANTES de insertar.
            // Si no, la BD daría un error de clave foránea.
            if (entrenadorDAO.findById(entrenadorId) == null) {
                System.out.println("No existe ningún entrenador con id " + entrenadorId);
                return;   // salir del método sin hacer nada más
            }

            // herido = false: un jugador nuevo empieza sano.
            int id = jugadorDAO.add(new Jugador(nombre, posicion, false, entrenadorId));
            if (id != -1) {
                System.out.println("Jugador creado con id " + id);
            }

        } else {
            System.out.println("Opción no válida.");
        }
    }

    // ---------- 2. Eliminar ----------

    private static void eliminar() {
        String tipo = leerTexto("¿Entrenador (E) o jugador (J)? ").toUpperCase();

        if (tipo.equals("E")) {
            listarEntrenadores();
            int id = leerEntero("Id del entrenador a eliminar: ");
            // delete devuelve true si se ha borrado (existía) y false si no.
            if (entrenadorDAO.delete(id)) {
                // Los jugadores no se borran gracias a ON DELETE SET NULL.
                System.out.println("Entrenador eliminado. Sus jugadores se quedan sin entrenador.");
            } else {
                System.out.println("No existe ningún entrenador con id " + id);
            }

        } else if (tipo.equals("J")) {
            listarTodosLosJugadores();
            int id = leerEntero("Id del jugador a eliminar: ");
            if (jugadorDAO.delete(id)) {
                System.out.println("Jugador eliminado.");
            } else {
                System.out.println("No existe ningún jugador con id " + id);
            }

        } else {
            System.out.println("Opción no válida.");
        }
    }

    // ---------- 3. Listar entrenadores ----------
    // PLANTILLA de Main para "mostrar una lista".

    private static void listarEntrenadores() {
        ArrayList<Entrenador> entrenadores = entrenadorDAO.findAll();   // pedir la lista al DAO
        System.out.println("--- Entrenadores ---");
        if (entrenadores.isEmpty()) {                                    // ¿lista vacía?
            System.out.println("No hay entrenadores.");
        }
        // for-each: una vuelta por cada entrenador de la lista.
        // println(entrenador) usa automáticamente su toString().
        for (Entrenador entrenador : entrenadores) {
            System.out.println(entrenador);
        }
    }

    // Igual que el anterior pero con jugadores. No es una opción del menú:
    // se usa dentro de eliminar() y lesionarJugador() para enseñar los ids.
    private static void listarTodosLosJugadores() {
        ArrayList<Jugador> jugadores = jugadorDAO.findAll();
        System.out.println("--- Jugadores ---");
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }

    // ---------- 4. Listar jugadores de un entrenador ----------

    private static void listarJugadoresDeEntrenador() {
        listarEntrenadores();
        int entrenadorId = leerEntero("Id del entrenador: ");

        // Primero comprobar que el entrenador existe.
        // Se guarda el objeto porque después se usa su nombre en el título.
        Entrenador entrenador = entrenadorDAO.findById(entrenadorId);
        if (entrenador == null) {
            System.out.println("No existe ningún entrenador con id " + entrenadorId);
            return;
        }

        ArrayList<Jugador> jugadores = jugadorDAO.findByEntrenador(entrenadorId);
        System.out.println("--- Jugadores de " + entrenador.getNombre() + " ---");
        if (jugadores.isEmpty()) {
            System.out.println("Este entrenador no tiene jugadores.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }

    // ---------- 5. Lesionar ----------
    // PLANTILLA de Main para "acción sobre un id".

    private static void lesionarJugador() {
        listarTodosLosJugadores();                          // enseñar ids
        int id = leerEntero("Id del jugador a lesionar: ");  // pedir id
        if (jugadorDAO.lesionar(id)) {                       // llamar al DAO (true si existía)
            System.out.println("El jugador " + id + " ha sido lesionado.");
        } else {
            System.out.println("No existe ningún jugador con id " + id);
        }
    }

    // ---------- 6. Jugar partido (opcional) ----------

    private static void jugarPartido() {
        listarEntrenadores();
        int idLocal = leerEntero("Id del entrenador local: ");
        int idVisitante = leerEntero("Id del entrenador visitante: ");

        // Validación en Main: un entrenador no puede jugar contra sí mismo.
        // (Si no se comprobara, el DAO le sumaría 2 partidos.)
        if (idLocal == idVisitante) {
            System.out.println("Un entrenador no puede jugar contra sí mismo.");
            return;
        }

        // El DAO hace los dos UPDATE en una transacción: o los dos o ninguno.
        if (entrenadorDAO.jugarPartido(idLocal, idVisitante)) {
            System.out.println("Partido registrado: +1 partido para cada entrenador.");
        } else {
            System.out.println("Alguno de los entrenadores no existe. No se ha registrado el partido.");
        }
    }

    // ---------- Lectura de teclado ----------

    // Lee una línea de texto. Si el usuario pulsa Enter sin escribir nada,
    // vuelve a preguntar (do-while hasta que no esté vacía).
    private static String leerTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje);              // print (sin ln): el cursor se queda en la misma línea
            texto = teclado.nextLine().trim();       // leer la línea entera y quitar espacios de los extremos
        } while (texto.isEmpty());
        return texto;
    }

    // Lee un número entero. Si el usuario escribe letras, avisa y vuelve a preguntar.
    // Se usa nextLine + parseInt en vez de nextInt, porque nextInt deja el salto de
    // línea en el buffer y el siguiente nextLine leería una línea vacía.
    private static int leerEntero(String mensaje) {
        while (true) {                               // bucle infinito: solo se sale con el return
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);      // convierte "5" en 5; si no es número lanza excepción
            } catch (NumberFormatException e) {
                System.out.println("Debes introducir un número.");
            }
        }
    }
}
