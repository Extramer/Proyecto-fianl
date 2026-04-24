package datos;

import java.io.*;
import java.util.Properties;

/**
 * Clase encargada de leer los datos de configuración de la aplicación
 * desde un archivo de texto externo (config.properties).
 * Cumple con la restricción técnica de leer la configuración desde archivo.
 *
 * @author Equipo
 * @version 2.0
 */
public class ConfiguracionApp {

    /** Ruta del archivo de configuración. */
    private static final String RUTA_CONFIG = "config.properties";

    /** Propiedades cargadas desde el archivo. */
    private static Properties propiedades = new Properties();

    /** Indica si la configuración ya fue cargada. */
    private static boolean cargada = false;

    // -------------------------------------------------------------------------
    // Constructor privado (clase utilitaria)
    // -------------------------------------------------------------------------

    /** Constructor privado: clase de uso estático. */
    private ConfiguracionApp() {}

    // -------------------------------------------------------------------------
    // Métodos
    // -------------------------------------------------------------------------

    /**
     * Carga la configuración desde el archivo config.properties.
     * Si el archivo no existe, crea uno con valores por defecto.
     *
     * @return {@code true} si la carga fue exitosa.
     */
    public static boolean cargarConfiguracion() {
        File archivo = new File(RUTA_CONFIG);

        // Si no existe, crear con valores por defecto
        if (!archivo.exists()) {
            crearArchivoDefecto();
        }

        try (InputStream entrada = new FileInputStream(archivo)) {
            propiedades.load(entrada);
            cargada = true;
            return true;
        } catch (IOException e) {
            System.err.println("[Config] Error al leer " + RUTA_CONFIG + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Crea un archivo de configuración con valores por defecto.
     */
    private static void crearArchivoDefecto() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RUTA_CONFIG))) {
            pw.println("# Configuracion de la Plataforma de Subastas");
            pw.println("# Generado automaticamente");
            pw.println();
            pw.println("# Datos de conexion (para uso futuro con base de datos)");
            pw.println("db.host=localhost");
            pw.println("db.puerto=5432");
            pw.println("db.nombre=subastas_db");
            pw.println("db.usuario=admin");
            pw.println("db.contrasena=admin123");
            pw.println();
            pw.println("# Configuracion de la aplicacion");
            pw.println("app.nombre=Plataforma Digital de Subastas Especializadas");
            pw.println("app.version=2.0");
            pw.println("app.tema=oscuro");
        } catch (IOException e) {
            System.err.println("[Config] No se pudo crear " + RUTA_CONFIG + ": " + e.getMessage());
        }
    }

    /**
     * Obtiene el valor de una propiedad de configuración.
     *
     * @param clave       Nombre de la propiedad.
     * @param valorDefecto Valor por defecto si la clave no existe.
     * @return Valor de la propiedad.
     */
    public static String obtenerPropiedad(String clave, String valorDefecto) {
        if (!cargada) cargarConfiguracion();
        return propiedades.getProperty(clave, valorDefecto);
    }

    /**
     * Obtiene el nombre de la aplicación desde la configuración.
     *
     * @return nombre de la aplicación.
     */
    public static String getNombreApp() {
        return obtenerPropiedad("app.nombre", "Plataforma de Subastas");
    }

    /**
     * Obtiene la versión de la aplicación.
     *
     * @return versión.
     */
    public static String getVersion() {
        return obtenerPropiedad("app.version", "1.0");
    }

    /**
     * Obtiene el host de la base de datos desde la configuración.
     *
     * @return host de BD.
     */
    public static String getDbHost() {
        return obtenerPropiedad("db.host", "localhost");
    }

    /**
     * Retorna un resumen de la configuración cargada (sin contraseña).
     *
     * @return cadena con los datos de configuración.
     */
    public static String resumenConfiguracion() {
        if (!cargada) cargarConfiguracion();
        return "Configuración [" + RUTA_CONFIG + "]: " +
               "App=" + getNombreApp() +
               " | v" + getVersion() +
               " | DB Host=" + getDbHost();
    }
}
