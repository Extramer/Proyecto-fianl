package logica.gestor;

import logica.dominio.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Random;

/**
 * Clase gestora de la lógica de negocio de la plataforma de subastas.
 * Administra usuarios, subastas, ofertas y categorías en memoria.
 * Aplica todas las reglas de negocio definidas en la plataforma.
 *
 * @author Equipo
 * @version 2.0
 */
public class Gestor {

    /** Lista de todos los usuarios registrados. */
    private ArrayList<Usuario> usuarios;

    /** Lista de subastas activas y vencidas. */
    private ArrayList<Subasta> subastas;

    /** Lista global de ofertas realizadas. */
    private ArrayList<Oferta> ofertas;

    /** Lista de categorías disponibles en la plataforma. */
    private ArrayList<Categoria> categorias;

    /** Moderador único del sistema. */
    private Moderador moderador;

    /** Usuario con la sesión activa. Null si no hay sesión. */
    private Usuario usuarioActivo;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Constructor por defecto. Inicializa las listas en memoria.
     */
    public Gestor() {
        this.usuarios       = new ArrayList<>();
        this.subastas       = new ArrayList<>();
        this.ofertas        = new ArrayList<>();
        this.categorias     = new ArrayList<>();
        this.moderador      = null;
        this.usuarioActivo  = null;
    }

    // -------------------------------------------------------------------------
    // Gestión de moderador
    // -------------------------------------------------------------------------

    /**
     * Verifica si ya existe un moderador registrado en el sistema.
     *
     * @return {@code true} si hay un moderador registrado.
     */
    public boolean existeModerador() {
        return moderador != null;
    }

    /**
     * Registra el moderador único del sistema.
     *
     * @param nombre          Nombre completo.
     * @param identificacion  Identificación.
     * @param fechaNacimiento Fecha de nacimiento.
     * @param contrasena      Contraseña.
     * @param correo          Correo electrónico.
     * @return Mensaje de resultado.
     */
    public String registrarModerador(String nombre, String identificacion,
                                     LocalDate fechaNacimiento, String contrasena, String correo) {
        if (existeModerador()) {
            return "ERROR: Ya existe un moderador en el sistema.";
        }
        if (nombre == null || nombre.trim().isEmpty()) return "ERROR: El nombre no puede estar vacío.";
        if (existeUsuario(identificacion)) return "ERROR: Ya existe un usuario con esa identificación.";

        Moderador m = new Moderador(nombre, identificacion, fechaNacimiento, contrasena, correo);
        if (!m.esMayorDeEdad()) {
            return "ERROR: El moderador debe ser mayor de edad.";
        }
        moderador = m;
        usuarios.add(m);
        return "Moderador registrado exitosamente.";
    }

    /**
     * Obtiene el moderador registrado.
     * @return moderador, o {@code null} si no existe.
     */
    public Moderador getModerador() { return moderador; }

    // -------------------------------------------------------------------------
    // Gestión de usuarios
    // -------------------------------------------------------------------------

    /**
     * Registra un nuevo coleccionista en la plataforma.
     *
     * @param nombre          Nombre completo.
     * @param identificacion  Identificación.
     * @param fechaNacimiento Fecha de nacimiento.
     * @param contrasena      Contraseña.
     * @param correo          Correo electrónico.
     * @param direccion       Dirección física.
     * @return Mensaje de resultado.
     */
    public String registrarColeccionista(String nombre, String identificacion,
                                         LocalDate fechaNacimiento, String contrasena,
                                         String correo, String direccion) {
        if (nombre == null || nombre.trim().isEmpty()) return "ERROR: El nombre no puede estar vacío.";
        if (existeUsuario(identificacion)) return "ERROR: Ya existe un usuario con esa identificación.";

        Coleccionista c = new Coleccionista(nombre, identificacion, fechaNacimiento,
                                            contrasena, correo, 0.0, direccion);
        if (!c.esMayorDeEdad()) {
            return "ERROR: Debe ser mayor de edad para registrarse como coleccionista.";
        }
        usuarios.add(c);
        return "Coleccionista '" + nombre + "' registrado exitosamente.";
    }

    /**
     * Registra un nuevo vendedor en la plataforma.
     *
     * @param nombre          Nombre completo.
     * @param identificacion  Identificación.
     * @param fechaNacimiento Fecha de nacimiento.
     * @param contrasena      Contraseña.
     * @param correo          Correo electrónico.
     * @param direccion       Dirección física.
     * @return Mensaje de resultado.
     */
    public String registrarVendedor(String nombre, String identificacion,
                                    LocalDate fechaNacimiento, String contrasena,
                                    String correo, String direccion) {
        if (nombre == null || nombre.trim().isEmpty()) return "ERROR: El nombre no puede estar vacío.";
        if (existeUsuario(identificacion)) return "ERROR: Ya existe un usuario con esa identificación.";

        Vendedor v = new Vendedor(nombre, identificacion, fechaNacimiento,
                                  contrasena, correo, 0.0, direccion);
        if (!v.esMayorDeEdad()) {
            return "ERROR: Debe ser mayor de edad para registrarse como vendedor.";
        }
        usuarios.add(v);
        return "Vendedor '" + nombre + "' registrado exitosamente.";
    }

    /**
     * Verifica si ya existe un usuario con la identificación dada.
     *
     * @param identificacion Identificación a verificar.
     * @return {@code true} si ya existe.
     */
    public boolean existeUsuario(String identificacion) {
        for (Usuario u : usuarios) {
            if (u.getIdentificacion().equals(identificacion)) return true;
        }
        return false;
    }

    /**
     * Verifica si existe un vendedor por nombre y correo.
     *
     * @param nombre Nombre del vendedor.
     * @param correo Correo electrónico.
     * @return El vendedor encontrado, o {@code null}.
     */
    public Vendedor buscarVendedorPorCorreo(String correo) {
        for (Usuario u : usuarios) {
            if (u instanceof Vendedor && u.getCorreo().equalsIgnoreCase(correo)) {
                return (Vendedor) u;
            }
        }
        return null;
    }

    /**
     * Retorna la lista completa de usuarios registrados.
     *
     * @return lista de usuarios.
     */
    public ArrayList<Usuario> listarUsuarios() { return usuarios; }

    /**
     * Modifica los datos editables de un usuario (nombre, correo, dirección).
     *
     * @param identificacion Identificación del usuario a modificar.
     * @param nuevoNombre    Nuevo nombre (puede ser vacío para no cambiar).
     * @param nuevoCorreo    Nuevo correo (puede ser vacío para no cambiar).
     * @param nuevaDireccion Nueva dirección (solo aplica a vendedor/coleccionista).
     * @return Mensaje de resultado.
     */
    public String modificarUsuario(String identificacion, String nuevoNombre,
                                   String nuevoCorreo, String nuevaDireccion) {
        for (Usuario u : usuarios) {
            if (u.getIdentificacion().equals(identificacion)) {
                if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
                    u.setNombre(nuevoNombre.trim());
                }
                if (nuevoCorreo != null && !nuevoCorreo.trim().isEmpty()) {
                    u.setCorreo(nuevoCorreo.trim());
                }
                if (nuevaDireccion != null && !nuevaDireccion.trim().isEmpty()) {
                    if (u instanceof Vendedor) {
                        ((Vendedor) u).setDireccion(nuevaDireccion.trim());
                    } else if (u instanceof Coleccionista) {
                        ((Coleccionista) u).setDireccion(nuevaDireccion.trim());
                    }
                }
                return "Usuario '" + u.getNombre() + "' modificado exitosamente.";
            }
        }
        return "ERROR: No se encontró un usuario con esa identificación.";
    }

    /**
     * Activa o inactiva un usuario del sistema.
     *
     * @param identificacion Identificación del usuario.
     * @param activo         {@code true} para activar, {@code false} para inactivar.
     * @return Mensaje de resultado.
     */
    public String cambiarEstadoUsuario(String identificacion, boolean activo) {
        for (Usuario u : usuarios) {
            if (u.getIdentificacion().equals(identificacion)) {
                if (u instanceof Moderador) {
                    return "ERROR: No se puede inactivar al moderador.";
                }
                u.setActivo(activo);
                return "Usuario '" + u.getNombre() + "' " +
                       (activo ? "activado" : "inactivado") + " exitosamente.";
            }
        }
        return "ERROR: No se encontró un usuario con esa identificación.";
    }

    /**
     * Designa a un coleccionista como moderador de subastas.
     * Esto no cambia su tipo de usuario, solo lo marca como apto para moderar.
     * En este sistema, el moderador único es registrado al inicio.
     *
     * @param identificacion Identificación del coleccionista.
     * @return Mensaje de resultado.
     */
    public String seleccionarModeradorSubasta(String identificacion) {
        // En este sistema el moderador único ya está registrado.
        // Este método permite "nombrar" a un coleccionista como moderador (solo informativo).
        for (Usuario u : usuarios) {
            if (u.getIdentificacion().equals(identificacion) && u instanceof Coleccionista) {
                return "Coleccionista '" + u.getNombre() +
                       "' ha sido designado como moderador de subastas.\n" +
                       "(Nota: El moderador oficial del sistema sigue siendo " +
                       (moderador != null ? moderador.getNombre() : "N/A") + ")";
            }
        }
        return "ERROR: No se encontró un coleccionista con esa identificación.";
    }

    // -------------------------------------------------------------------------
    // Inicio de sesión
    // -------------------------------------------------------------------------

    /**
     * Inicia sesión con un usuario registrado.
     *
     * @param identificacion Identificación del usuario.
     * @param contrasena     Contraseña del usuario.
     * @return Mensaje de resultado.
     */
    public String iniciarSesion(String identificacion, String contrasena) {
        for (Usuario u : usuarios) {
            if (u.getIdentificacion().equals(identificacion)) {
                if (!u.isActivo()) {
                    return "ERROR: Su cuenta está inactiva. Contacte al administrador.";
                }
                if (u.getContrasena().equals(contrasena)) {
                    usuarioActivo = u;
                    return "OK";
                } else {
                    return "ERROR: Contraseña incorrecta.";
                }
            }
        }
        return "ERROR: No existe un usuario con esa identificación.";
    }

    /**
     * Cierra la sesión del usuario activo.
     *
     * @return Mensaje de confirmación.
     */
    public String cerrarSesion() {
        if (usuarioActivo == null) return "No hay sesión activa.";
        String nombre = usuarioActivo.getNombre();
        usuarioActivo = null;
        return "Sesión cerrada. Hasta luego, " + nombre + ".";
    }

    /**
     * Obtiene el usuario con la sesión activa.
     *
     * @return usuario activo o {@code null}.
     */
    public Usuario getUsuarioActivo() { return usuarioActivo; }

    // -------------------------------------------------------------------------
    // Gestión de categorías
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva categoría en la plataforma.
     *
     * @param nombre      Nombre de la categoría.
     * @param descripcion Descripción de la categoría.
     * @return Mensaje de resultado.
     */
    public String crearCategoria(String nombre, String descripcion) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "ERROR: El nombre de la categoría no puede estar vacío.";
        }
        Categoria nueva = new Categoria(nombre.trim(), descripcion);
        if (categorias.contains(nueva)) {
            return "ERROR: Ya existe una categoría con ese nombre.";
        }
        categorias.add(nueva);
        return "Categoría '" + nombre + "' creada exitosamente.";
    }

    /**
     * Retorna la lista de categorías disponibles.
     *
     * @return lista de categorías.
     */
    public ArrayList<Categoria> listarCategorias() { return categorias; }

    // -------------------------------------------------------------------------
    // Gestión de subastas
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva subasta asociada al usuario activo.
     *
     * @param fechaVencimiento Fecha y hora de vencimiento.
     * @param precioMinimo     Precio mínimo de aceptación.
     * @param objetos          Lista de objetos a subastar.
     * @param categoria        Categoría de la subasta (puede ser null).
     * @return Mensaje de resultado.
     */
    public String crearSubasta(LocalDateTime fechaVencimiento, double precioMinimo,
                               ArrayList<Objeto> objetos, Categoria categoria) {
        if (usuarioActivo == null) return "ERROR: Debe iniciar sesión para crear una subasta.";
        if (usuarioActivo instanceof Moderador) return "ERROR: El moderador no puede crear subastas.";
        if (!usuarioActivo.isActivo()) return "ERROR: Su cuenta no está activa.";
        if (objetos == null || objetos.isEmpty()) return "ERROR: La subasta debe tener al menos un objeto.";
        if (fechaVencimiento == null || fechaVencimiento.isBefore(LocalDateTime.now())) {
            return "ERROR: La fecha de vencimiento debe ser futura.";
        }
        if (precioMinimo < 0) return "ERROR: El precio mínimo no puede ser negativo.";

        if (usuarioActivo instanceof Coleccionista) {
            Coleccionista col = (Coleccionista) usuarioActivo;
            for (Objeto o : objetos) {
                if (!col.tieneObjeto(o)) {
                    return "ERROR: Solo puede subastar objetos registrados en su colección.";
                }
            }
        }

        Subasta subasta = new Subasta(fechaVencimiento, usuarioActivo, precioMinimo, "Activa");
        for (Objeto o : objetos) subasta.agregarObjeto(o);
        if (categoria != null) subasta.setCategoria(categoria);
        subasta.setModeradorAsignado(moderador); // asignar moderador del sistema
        subastas.add(subasta);
        return "Subasta creada exitosamente. Moderador asignado: " +
               (moderador != null ? moderador.getNombre() : "N/A");
    }

    /**
     * Sobrecarga: crea subasta sin categoría.
     *
     * @param fechaVencimiento Fecha y hora de vencimiento.
     * @param precioMinimo     Precio mínimo.
     * @param objetos          Lista de objetos.
     * @return Mensaje de resultado.
     */
    public String crearSubasta(LocalDateTime fechaVencimiento, double precioMinimo,
                               ArrayList<Objeto> objetos) {
        return crearSubasta(fechaVencimiento, precioMinimo, objetos, null);
    }

    /**
     * Retorna la lista completa de subastas.
     *
     * @return lista de subastas.
     */
    public ArrayList<Subasta> listarSubastas() { return subastas; }

    /**
     * Retorna las subastas donde el usuario activo es creador o participante.
     *
     * @return lista de subastas del usuario activo.
     */
    public ArrayList<Subasta> listarMisSubastas() {
        ArrayList<Subasta> mias = new ArrayList<>();
        if (usuarioActivo == null) return mias;
        for (Subasta s : subastas) {
            boolean esCreador = s.getCreador() != null &&
                                s.getCreador().getIdentificacion()
                                 .equals(usuarioActivo.getIdentificacion());
            boolean esParticipante = false;
            for (Oferta o : s.getOfertas()) {
                if (o.getNombreOferente().equals(usuarioActivo.getNombre())) {
                    esParticipante = true;
                    break;
                }
            }
            if (esCreador || esParticipante) mias.add(s);
        }
        return mias;
    }

    /**
     * Marca una subasta como cerrada manualmente.
     *
     * @param indiceSubasta Índice de la subasta en la lista (base 0).
     * @return Mensaje de resultado.
     */
    public String cerrarSubasta(int indiceSubasta) {
        if (indiceSubasta < 0 || indiceSubasta >= subastas.size()) {
            return "ERROR: Subasta no encontrada.";
        }
        Subasta s = subastas.get(indiceSubasta);
        if (!"Activa".equals(s.getEstado())) {
            return "ERROR: La subasta ya está " + s.getEstado().toLowerCase() + ".";
        }
        s.setEstado("Vencida");
        // Asignar ganador automáticamente si hay ofertas
        if (!s.getOfertas().isEmpty()) {
            return "Subasta cerrada. " + asignarGanador(indiceSubasta);
        }
        return "Subasta cerrada. No hay ofertas; no se asignó ganador.";
    }

    /**
     * Asigna el ganador de una subasta (mejor oferta).
     *
     * @param indiceSubasta Índice de la subasta.
     * @return Mensaje de resultado.
     */
    public String asignarGanador(int indiceSubasta) {
        if (indiceSubasta < 0 || indiceSubasta >= subastas.size()) {
            return "ERROR: Subasta no encontrada.";
        }
        Subasta s = subastas.get(indiceSubasta);
        if (s.getOfertas().isEmpty()) {
            return "ERROR: No hay ofertas en esta subasta.";
        }
        Oferta mejor = s.getMejorOferta();
        s.setEstado("Adjudicada");
        return "Ganador asignado: " + mejor.getNombreOferente() +
               " con oferta de $" + String.format("%.2f", mejor.getPrecioOfertado()) + ".";
    }

    /**
     * Acepta la adjudicación y genera la orden de compra.
     *
     * @param indiceSubasta Índice de la subasta adjudicada.
     * @return Mensaje de resultado con los datos de la orden.
     */
    public String aceptarAdjudicacion(int indiceSubasta) {
        if (indiceSubasta < 0 || indiceSubasta >= subastas.size()) {
            return "ERROR: Subasta no encontrada.";
        }
        Subasta s = subastas.get(indiceSubasta);
        if (!"Adjudicada".equals(s.getEstado())) {
            return "ERROR: La subasta no está en estado adjudicada.";
        }
        if (s.getOrden() != null) {
            return "ERROR: Ya existe una orden para esta subasta.";
        }
        Oferta ganadora = s.getMejorOferta();
        OrdenAdjudicacion orden = new OrdenAdjudicacion(
            ganadora.getNombreOferente(),
            java.time.LocalDate.now(),
            s.getObjetos(),
            ganadora.getPrecioOfertado()
        );
        s.setOrden(orden);
        return "¡Orden de compra generada exitosamente!\n" + orden.toString();
    }

    // -------------------------------------------------------------------------
    // Gestión de ofertas
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva oferta en una subasta.
     *
     * @param indiceSubasta  Índice de la subasta (base 0).
     * @param precioOfertado Precio ofertado.
     * @return Mensaje de resultado.
     */
    public String crearOferta(int indiceSubasta, double precioOfertado) {
        if (usuarioActivo == null) return "ERROR: Debe iniciar sesión para realizar una oferta.";
        if (usuarioActivo instanceof Moderador) return "ERROR: El moderador no puede realizar ofertas.";
        if (usuarioActivo instanceof Vendedor) return "ERROR: Los vendedores no pueden realizar ofertas.";
        if (!usuarioActivo.isActivo()) return "ERROR: Su cuenta no está activa.";
        if (indiceSubasta < 0 || indiceSubasta >= subastas.size()) return "ERROR: Subasta no encontrada.";

        Subasta subasta = subastas.get(indiceSubasta);
        if (!"Activa".equals(subasta.getEstado())) return "ERROR: La subasta no está activa.";
        if (subasta.getCreador().equals(usuarioActivo)) return "ERROR: No puede ofertar en su propia subasta.";
        if (precioOfertado <= 0) return "ERROR: El precio ofertado debe ser mayor a cero.";
        if (precioOfertado < subasta.getPrecioMinimo()) {
            return "ERROR: El precio ofertado debe ser ≥ al mínimo ($" +
                   String.format("%.2f", subasta.getPrecioMinimo()) + ").";
        }

        // Verificar que no supere la oferta anterior del mismo oferente sin mejora
        Oferta mejorActual = subasta.getMejorOferta();
        if (mejorActual != null && mejorActual.getNombreOferente().equals(usuarioActivo.getNombre())
                && precioOfertado <= mejorActual.getPrecioOfertado()) {
            return "ERROR: Ya tiene la mejor oferta. Oferte un monto mayor.";
        }

        Coleccionista col = (Coleccionista) usuarioActivo;
        Oferta oferta = new Oferta(col.getNombre(), col.getPuntuacion(), precioOfertado);
        subasta.agregarOferta(oferta);
        ofertas.add(oferta);
        return "Oferta de $" + String.format("%.2f", precioOfertado) + " registrada exitosamente.";
    }

    /**
     * Retorna la lista global de ofertas.
     *
     * @return lista de ofertas.
     */
    public ArrayList<Oferta> listarOfertas() { return ofertas; }

    /**
     * Retorna las subastas activas (no vencidas ni adjudicadas).
     *
     * @return lista de subastas activas.
     */
    public ArrayList<Subasta> listarSubastasActivas() {
        ArrayList<Subasta> activas = new ArrayList<>();
        for (Subasta s : subastas) {
            if ("Activa".equals(s.getEstado())) activas.add(s);
        }
        return activas;
    }
}
