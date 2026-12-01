// =====================================================================
//  ConfiguracionXML.java  —  COPIA COMENTADA PARA ESTUDIAR
//  Función: leer config.xml y guardar los datos de conexión
//  (driver, url, usuario, contraseña) para que ConexionBD los use.
// =====================================================================

// Todas las clases del proyecto están en el mismo paquete.
// El nombre del paquete tiene que coincidir con la carpeta (bloodbowljdbc/).
package bloodbowljdbc;

// File: representa un archivo del disco (aquí, config.xml).
import java.io.File;

// Clases de Java para leer XML con DOM (el XML se carga entero en memoria como un árbol).
import javax.xml.parsers.DocumentBuilder;          // el "lector" que convierte el archivo en árbol
import javax.xml.parsers.DocumentBuilderFactory;   // la "fábrica" que crea lectores

import org.w3c.dom.Document;   // el árbol completo del XML
import org.w3c.dom.Element;    // un nodo del árbol, una etiqueta como <config>

/**
 * Lee el fichero config.xml y guarda los parámetros de conexión a la BBDD.
 */
public class ConfiguracionXML {

    // Atributos STATIC: pertenecen a la clase, no a un objeto.
    // Así se pueden usar como ConfiguracionXML.getUrl() sin hacer "new".
    // Son PRIVATE: desde fuera solo se pueden leer con los getters de abajo.
    private static String driver;     // <driver>   → org.postgresql.Driver
    private static String url;        // <url>      → la URL de la base de datos
    private static String usuario;    // <user>     → el usuario
    private static String password;   // <password> → la contraseña

    // ---------------------------------------------------------------
    // BLOQUE STATIC
    // Se ejecuta UNA SOLA VEZ, automáticamente, la primera vez que
    // alguien usa esta clase (en este programa, cuando ConexionBD
    // llama a ConfiguracionXML.getDriver()).
    // No hace falta llamarlo ni crear ningún objeto.
    // ---------------------------------------------------------------
    static {
        try {
            // 1. Localizar el archivo config.xml (ver método buscarConfig más abajo).
            File file = buscarConfig();

            // 2. Lectura del XML mediante DOM, siempre con estos pasos:
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); // crear la fábrica
            DocumentBuilder builder = factory.newDocumentBuilder();                // la fábrica crea el lector
            Document documento = builder.parse(file);                              // el lector convierte el archivo en árbol
            documento.getDocumentElement().normalize();                            // limpia espacios y saltos de línea sueltos

            // 3. Coger la etiqueta raíz del XML, que es <config>.
            Element raiz = documento.getDocumentElement(); // <config>

            // 4. Leer el texto de cada etiqueta hija y guardarlo en los atributos.
            //    "user" es el nombre de la etiqueta en el XML; se guarda en "usuario".
            driver = leerEtiqueta(raiz, "driver");
            url = leerEtiqueta(raiz, "url");
            usuario = leerEtiqueta(raiz, "user");
            password = leerEtiqueta(raiz, "password");

        } catch (Exception e) {
            // Si no encuentra el archivo o el XML está mal escrito, se muestra el error.
            // OJO: el programa sigue y los atributos se quedan a null; después,
            // Class.forName(null) en ConexionBD dará un NullPointerException.
            System.err.println("Error al leer el fichero config.xml");
            e.printStackTrace();
        }
    }

    /**
     * Busca config.xml en el directorio de trabajo y, si no está (por ejemplo al
     * ejecutar desde el IDE con otra carpeta abierta), sube desde la carpeta de
     * las clases compiladas (out/ o target/classes/) hasta encontrarlo.
     */
    private static File buscarConfig() {
        // Primer intento: config.xml en la carpeta desde la que se ejecuta el programa
        // (normalmente la raíz del proyecto).
        File file = new File("config.xml");
        if (file.exists()) {
            return file;
        }
        try {
            // Segundo intento: averiguar en qué carpeta están los .class compilados...
            File dir = new File(ConfiguracionXML.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            // ...y subir de carpeta en carpeta (getParentFile) buscando config.xml.
            while (dir != null) {
                File candidato = new File(dir, "config.xml");
                if (candidato.exists()) {
                    return candidato;
                }
                dir = dir.getParentFile();   // subir un nivel; cuando llega a la raíz del disco devuelve null
            }
        } catch (Exception e) {
            // Si falla, se devuelve la ruta relativa y el error saldrá al parsear
        }
        return file;
    }

    /**
     * Devuelve el texto de la primera etiqueta con ese nombre dentro del elemento raíz.
     * Método auxiliar para no repetir la misma línea larga cuatro veces.
     */
    private static String leerEtiqueta(Element raiz, String nombreEtiqueta) {
        // getElementsByTagName → lista de TODAS las etiquetas con ese nombre
        // item(0)              → la primera de la lista
        // getTextContent()     → el texto que hay entre <etiqueta> y </etiqueta>
        // trim()               → quita espacios del principio y del final
        // OJO: si la etiqueta no existe, item(0) es null y da NullPointerException.
        return raiz.getElementsByTagName(nombreEtiqueta).item(0).getTextContent().trim();
    }

    // ---------------------------------------------------------------
    // GETTERS: la única forma de leer los datos desde otras clases.
    // Son static, así que se usan como ConfiguracionXML.getUrl().
    // No hay setters: la configuración solo se carga desde el XML.
    // ---------------------------------------------------------------

    public static String getDriver() {
        return driver;
    }

    public static String getUrl() {
        return url;
    }

    public static String getUsuario() {
        return usuario;
    }

    public static String getPassword() {
        return password;
    }
}
