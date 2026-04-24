package logica.dominio;

/**
 * Representa una categoría temática de la plataforma de subastas.
 * Las categorías permiten clasificar los objetos subastados.
 *
 * @author Equipo
 * @version 2.0
 */
public class Categoria {

    /** Nombre de la categoría. */
    private String nombre;

    /** Descripción de la categoría. */
    private String descripcion;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    /**
     * Constructor por defecto.
     */
    public Categoria() {
        this.nombre = "";
        this.descripcion = "";
    }

    /**
     * Constructor con parámetros.
     *
     * @param nombre      Nombre de la categoría.
     * @param descripcion Descripción de la categoría.
     */
    public Categoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    /**
     * Obtiene el nombre de la categoría.
     * @return nombre.
     */
    public String getNombre() { return nombre; }

    /**
     * Asigna el nombre de la categoría.
     * @param nombre nombre a asignar.
     */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /**
     * Obtiene la descripción de la categoría.
     * @return descripción.
     */
    public String getDescripcion() { return descripcion; }

    /**
     * Asigna la descripción de la categoría.
     * @param descripcion descripción a asignar.
     */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    // -------------------------------------------------------------------------
    // equals, toString
    // -------------------------------------------------------------------------

    /**
     * Compara dos categorías por nombre.
     *
     * @param obj Objeto a comparar.
     * @return {@code true} si tienen el mismo nombre.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof Categoria)) return false;
        Categoria otra = (Categoria) obj;
        return this.nombre.equalsIgnoreCase(otra.nombre);
    }

    /**
     * Representación en texto de la categoría.
     *
     * @return Cadena con los datos de la categoría.
     */
    @Override
    public String toString() {
        return "Categoría: " + nombre + " | " + descripcion;
    }
}
