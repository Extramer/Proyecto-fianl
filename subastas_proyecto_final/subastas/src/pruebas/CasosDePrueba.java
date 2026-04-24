package pruebas;

import logica.dominio.*;
import logica.gestor.Gestor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Clase con los casos de prueba del sistema de subastas.
 * Verifica el comportamiento correcto de las funcionalidades
 * y las reglas de negocio definidas en la plataforma.
 *
 * @author Equipo
 * @version 2.0
 */
public class CasosDePrueba {

    private static int pruebas = 0;
    private static int exitosas = 0;
    private static int fallidas = 0;
    private static Gestor gestor;

    /**
     * Punto de entrada para ejecutar todos los casos de prueba.
     *
     * @param args argumentos (no utilizados).
     */
    public static void main(String[] args) {
        System.out.println("=======================================================");
        System.out.println("  CASOS DE PRUEBA - Plataforma de Subastas v2.0");
        System.out.println("=======================================================\n");

        // Inicializar gestor para cada bloque de pruebas
        gestor = new Gestor();

        // Ejecutar todos los casos
        probarRegistroModerador();
        probarRegistroUsuarios();
        probarInicioSesion();
        probarActivacionInactivacion();
        probarModificacionUsuarios();
        probarCategorias();
        probarCreacionSubasta();
        probarReglasModerador();
        probarReglasVendedor();
        probarReglasMayorDeEdad();
        probarCreacionOfertas();
        probarCierreYAdjudicacion();
        probarOrdenDeCompra();
        probarMisSubastas();
        probarValidacionesAdicionales();

        // Resumen final
        System.out.println("\n=======================================================");
        System.out.println("  RESUMEN: " + pruebas + " pruebas | "
                + exitosas + " exitosas | " + fallidas + " fallidas");
        System.out.println("=======================================================");
    }

    // =========================================================================
    // CP-01: Registro del moderador
    // =========================================================================
    private static void probarRegistroModerador() {
        System.out.println("--- CP-01: Registro del Moderador ---");

        // Sin moderador al inicio
        verificar("CP-01-A: No existe moderador al inicio",
                !gestor.existeModerador());

        // Registro exitoso
        String r = gestor.registrarModerador("Ana Moderadora", "M001",
                LocalDate.of(1985, 3, 15), "pass123", "ana@mail.com");
        verificar("CP-01-B: Moderador registrado exitosamente",
                r.contains("exitosamente"));

        // Ya existe moderador
        verificar("CP-01-C: Existe moderador después del registro",
                gestor.existeModerador());

        // No puede registrarse un segundo moderador
        String r2 = gestor.registrarModerador("Otro", "M002",
                LocalDate.of(1990, 1, 1), "pass", "otro@mail.com");
        verificar("CP-01-D: No permite segundo moderador",
                r2.contains("ERROR"));
    }

    // =========================================================================
    // CP-02: Registro de usuarios (coleccionista y vendedor)
    // =========================================================================
    private static void probarRegistroUsuarios() {
        System.out.println("\n--- CP-02: Registro de Usuarios ---");

        String r1 = gestor.registrarColeccionista("Carlos Col", "C001",
                LocalDate.of(1990, 5, 20), "pass1", "carlos@mail.com", "San José");
        verificar("CP-02-A: Coleccionista registrado exitosamente",
                r1.contains("exitosamente"));

        String r2 = gestor.registrarVendedor("María Vend", "V001",
                LocalDate.of(1988, 8, 10), "pass2", "maria@mail.com", "Heredia");
        verificar("CP-02-B: Vendedor registrado exitosamente",
                r2.contains("exitosamente"));

        // ID duplicada
        String r3 = gestor.registrarColeccionista("Otro", "C001",
                LocalDate.of(1995, 1, 1), "pass", "otro@mail.com", "Alajuela");
        verificar("CP-02-C: Rechaza ID duplicada",
                r3.contains("ERROR"));

        // Registrar segundo coleccionista para pruebas de oferta
        gestor.registrarColeccionista("Luis Col2", "C002",
                LocalDate.of(1992, 3, 14), "pass3", "luis@mail.com", "Cartago");
    }

    // =========================================================================
    // CP-03: Inicio de sesión
    // =========================================================================
    private static void probarInicioSesion() {
        System.out.println("\n--- CP-03: Inicio de Sesión ---");

        String r1 = gestor.iniciarSesion("C001", "pass1");
        verificar("CP-03-A: Inicio de sesión correcto", "OK".equals(r1));
        verificar("CP-03-B: Usuario activo es el correcto",
                gestor.getUsuarioActivo() != null &&
                "C001".equals(gestor.getUsuarioActivo().getIdentificacion()));

        gestor.cerrarSesion();
        verificar("CP-03-C: Cierre de sesión limpia usuario activo",
                gestor.getUsuarioActivo() == null);

        String r2 = gestor.iniciarSesion("C001", "MAL");
        verificar("CP-03-D: Contraseña incorrecta devuelve error",
                r2.contains("ERROR"));

        String r3 = gestor.iniciarSesion("NOEXISTE", "pass");
        verificar("CP-03-E: ID inexistente devuelve error",
                r3.contains("ERROR"));
    }

    // =========================================================================
    // CP-04: Activación / Inactivación de usuarios
    // =========================================================================
    private static void probarActivacionInactivacion() {
        System.out.println("\n--- CP-04: Activación/Inactivación ---");

        String r1 = gestor.cambiarEstadoUsuario("C001", false);
        verificar("CP-04-A: Usuario inactivado correctamente",
                r1.contains("inactivado"));

        // No puede iniciar sesión si está inactivo
        String r2 = gestor.iniciarSesion("C001", "pass1");
        verificar("CP-04-B: Usuario inactivo no puede iniciar sesión",
                r2.contains("ERROR"));

        String r3 = gestor.cambiarEstadoUsuario("C001", true);
        verificar("CP-04-C: Usuario reactivado correctamente",
                r3.contains("activado"));

        // Moderador no puede inactivarse
        String r4 = gestor.cambiarEstadoUsuario("M001", false);
        verificar("CP-04-D: No se puede inactivar al moderador",
                r4.contains("ERROR"));
    }

    // =========================================================================
    // CP-05: Modificación de usuarios
    // =========================================================================
    private static void probarModificacionUsuarios() {
        System.out.println("\n--- CP-05: Modificación de Usuarios ---");

        String r = gestor.modificarUsuario("V001", "María Vendedora Actualizada",
                "nueva@mail.com", "Nueva Dirección 123");
        verificar("CP-05-A: Usuario modificado exitosamente",
                r.contains("exitosamente"));

        // ID inexistente
        String r2 = gestor.modificarUsuario("XXXXXX", "Nombre", "", "");
        verificar("CP-05-B: Error al modificar ID inexistente",
                r2.contains("ERROR"));
    }

    // =========================================================================
    // CP-06: Categorías
    // =========================================================================
    private static void probarCategorias() {
        System.out.println("\n--- CP-06: Categorías ---");

        String r1 = gestor.crearCategoria("Filatelia", "Colección de sellos postales");
        verificar("CP-06-A: Categoría creada exitosamente", r1.contains("exitosamente"));

        gestor.crearCategoria("Numismática", "Colección de monedas y billetes");

        String r2 = gestor.crearCategoria("Filatelia", "Duplicada");
        verificar("CP-06-B: No permite categoría duplicada", r2.contains("ERROR"));

        String r3 = gestor.crearCategoria("", "Sin nombre");
        verificar("CP-06-C: No permite categoría sin nombre", r3.contains("ERROR"));

        verificar("CP-06-D: Hay 2 categorías en la lista",
                gestor.listarCategorias().size() == 2);
    }

    // =========================================================================
    // CP-07: Creación de subastas
    // =========================================================================
    private static void probarCreacionSubasta() {
        System.out.println("\n--- CP-07: Creación de Subastas ---");

        // Coleccionista crea subasta
        gestor.iniciarSesion("C001", "pass1");
        Coleccionista col = (Coleccionista) gestor.getUsuarioActivo();

        Objeto obj = new Objeto("Sello Raro 1840", "Sello British Guiana",
                "Antiguo sin abrir", LocalDate.of(1995, 6, 15));
        col.agregarObjeto(obj);

        ArrayList<Objeto> lista = new ArrayList<>();
        lista.add(obj);

        String r1 = gestor.crearSubasta(LocalDateTime.now().plusDays(5), 500.0, lista);
        verificar("CP-07-A: Subasta creada por coleccionista exitosamente",
                r1.contains("exitosamente"));

        // Sin objetos
        String r2 = gestor.crearSubasta(LocalDateTime.now().plusDays(3), 100.0,
                new ArrayList<>());
        verificar("CP-07-B: No permite subasta sin objetos", r2.contains("ERROR"));

        // Fecha pasada
        String r3 = gestor.crearSubasta(LocalDateTime.now().minusDays(1), 100.0, lista);
        verificar("CP-07-C: No permite fecha de vencimiento pasada", r3.contains("ERROR"));

        gestor.cerrarSesion();

        // Vendedor crea subasta
        gestor.iniciarSesion("V001", "pass2");
        Objeto obj2 = new Objeto("Moneda Colonial", "Moneda española siglo XVIII",
                "Antiguo sin abrir", LocalDate.of(2000, 1, 1));
        ArrayList<Objeto> lista2 = new ArrayList<>();
        lista2.add(obj2);
        String r4 = gestor.crearSubasta(LocalDateTime.now().plusDays(7), 1000.0, lista2);
        verificar("CP-07-D: Subasta creada por vendedor exitosamente",
                r4.contains("exitosamente"));
        gestor.cerrarSesion();
    }

    // =========================================================================
    // CP-08: Regla — Moderador no puede crear subastas ni ofertar
    // =========================================================================
    private static void probarReglasModerador() {
        System.out.println("\n--- CP-08: Reglas del Moderador ---");

        gestor.iniciarSesion("M001", "pass123");

        ArrayList<Objeto> lista = new ArrayList<>();
        lista.add(new Objeto("Test", "Test", "Nuevo", LocalDate.now()));
        String r1 = gestor.crearSubasta(LocalDateTime.now().plusDays(2), 10.0, lista);
        verificar("CP-08-A: Moderador no puede crear subastas", r1.contains("ERROR"));

        String r2 = gestor.crearOferta(0, 600.0);
        verificar("CP-08-B: Moderador no puede ofertar", r2.contains("ERROR"));

        gestor.cerrarSesion();
    }

    // =========================================================================
    // CP-09: Regla — Vendedor no puede realizar ofertas
    // =========================================================================
    private static void probarReglasVendedor() {
        System.out.println("\n--- CP-09: Reglas del Vendedor ---");

        gestor.iniciarSesion("V001", "pass2");
        String r = gestor.crearOferta(0, 600.0);
        verificar("CP-09-A: Vendedor no puede realizar ofertas", r.contains("ERROR"));
        gestor.cerrarSesion();
    }

    // =========================================================================
    // CP-10: Regla — Mayor de edad
    // =========================================================================
    private static void probarReglasMayorDeEdad() {
        System.out.println("\n--- CP-10: Mayor de Edad ---");

        // Menor de edad
        String r1 = gestor.registrarColeccionista("Joven", "J001",
                LocalDate.of(2015, 1, 1), "pass", "joven@mail.com", "Dir");
        verificar("CP-10-A: Menor de edad rechazado como coleccionista",
                r1.contains("ERROR"));

        String r2 = gestor.registrarVendedor("JovenV", "J002",
                LocalDate.of(2014, 6, 1), "pass", "jovenv@mail.com", "Dir");
        verificar("CP-10-B: Menor de edad rechazado como vendedor",
                r2.contains("ERROR"));
    }

    // =========================================================================
    // CP-11: Creación de ofertas
    // =========================================================================
    private static void probarCreacionOfertas() {
        System.out.println("\n--- CP-11: Creación de Ofertas ---");

        // Coleccionista C002 oferta en subasta de C001
        gestor.iniciarSesion("C002", "pass3");

        String r1 = gestor.crearOferta(0, 600.0);
        verificar("CP-11-A: Oferta registrada exitosamente", r1.contains("exitosamente"));

        // Precio inferior al mínimo
        String r2 = gestor.crearOferta(0, 10.0);
        verificar("CP-11-B: Rechaza oferta inferior al mínimo", r2.contains("ERROR"));

        gestor.cerrarSesion();

        // Coleccionista no puede ofertar en su propia subasta
        gestor.iniciarSesion("C001", "pass1");
        String r3 = gestor.crearOferta(0, 700.0);
        verificar("CP-11-C: Coleccionista no puede ofertar en su propia subasta",
                r3.contains("ERROR"));
        gestor.cerrarSesion();
    }

    // =========================================================================
    // CP-12: Cierre y adjudicación de subastas
    // =========================================================================
    private static void probarCierreYAdjudicacion() {
        System.out.println("\n--- CP-12: Cierre y Adjudicación ---");

        // Cerrar subasta 0
        String r1 = gestor.cerrarSubasta(0);
        verificar("CP-12-A: Subasta cerrada correctamente",
                !r1.contains("ERROR"));

        // No puede cerrarse dos veces
        String r2 = gestor.cerrarSubasta(0);
        verificar("CP-12-B: No puede cerrarse una subasta ya cerrada",
                r2.contains("ERROR"));

        // Verificar estado
        verificar("CP-12-C: Estado de subasta es Adjudicada o Vencida",
                !"Activa".equals(gestor.listarSubastas().get(0).getEstado()));
    }

    // =========================================================================
    // CP-13: Generación de orden de compra
    // =========================================================================
    private static void probarOrdenDeCompra() {
        System.out.println("\n--- CP-13: Orden de Compra ---");

        // Asegurarse de que la subasta 0 esté adjudicada
        gestor.asignarGanador(0);

        String r1 = gestor.aceptarAdjudicacion(0);
        verificar("CP-13-A: Orden de compra generada exitosamente",
                r1.contains("Luis Col2") || r1.contains("OrdenAdjudicacion") || r1.contains("Ganador"));

        // No puede generarse dos veces
        String r2 = gestor.aceptarAdjudicacion(0);
        verificar("CP-13-B: No se puede generar orden duplicada",
                r2.contains("ERROR"));
    }

    // =========================================================================
    // CP-14: Mis subastas
    // =========================================================================
    private static void probarMisSubastas() {
        System.out.println("\n--- CP-14: Mis Subastas ---");

        gestor.iniciarSesion("C001", "pass1");
        ArrayList<Subasta> mias = gestor.listarMisSubastas();
        verificar("CP-14-A: Coleccionista C001 ve sus subastas como creador",
                !mias.isEmpty());
        gestor.cerrarSesion();

        gestor.iniciarSesion("C002", "pass3");
        ArrayList<Subasta> mias2 = gestor.listarMisSubastas();
        verificar("CP-14-B: Coleccionista C002 ve subastas donde participó",
                !mias2.isEmpty());
        gestor.cerrarSesion();
    }

    // =========================================================================
    // CP-15: Validaciones adicionales
    // =========================================================================
    private static void probarValidacionesAdicionales() {
        System.out.println("\n--- CP-15: Validaciones Adicionales ---");

        // Crear oferta sin sesión
        String r1 = gestor.crearOferta(0, 100.0);
        verificar("CP-15-A: No puede ofertar sin sesión activa", r1.contains("ERROR"));

        // Crear subasta sin sesión
        ArrayList<Objeto> lista = new ArrayList<>();
        lista.add(new Objeto("Obj", "Desc", "Nuevo", LocalDate.now()));
        String r2 = gestor.crearSubasta(LocalDateTime.now().plusDays(1), 50.0, lista);
        verificar("CP-15-B: No puede crear subasta sin sesión", r2.contains("ERROR"));

        // Cerrar subasta inexistente
        String r3 = gestor.cerrarSubasta(999);
        verificar("CP-15-C: Error al cerrar subasta inexistente", r3.contains("ERROR"));

        // Oferta con precio negativo
        gestor.iniciarSesion("C002", "pass3");
        String r4 = gestor.crearOferta(1, -100.0);
        verificar("CP-15-D: Rechaza oferta con precio negativo o cero", r4.contains("ERROR"));
        gestor.cerrarSesion();

        // Coleccionista no puede subastar objeto que no es suyo
        gestor.iniciarSesion("C002", "pass3");
        Objeto ajeno = new Objeto("Objeto Ajeno", "No pertenece a C002", "Nuevo", LocalDate.now());
        ArrayList<Objeto> listaAjena = new ArrayList<>();
        listaAjena.add(ajeno);
        String r5 = gestor.crearSubasta(LocalDateTime.now().plusDays(2), 10.0, listaAjena);
        verificar("CP-15-E: Coleccionista no puede subastar objeto ajeno a su colección",
                r5.contains("ERROR"));
        gestor.cerrarSesion();
    }

    // =========================================================================
    // Utilidad para verificar resultados
    // =========================================================================

    /**
     * Verifica una condición e imprime el resultado.
     *
     * @param descripcion Descripción del caso de prueba.
     * @param condicion   Resultado esperado ({@code true} = éxito).
     */
    private static void verificar(String descripcion, boolean condicion) {
        pruebas++;
        if (condicion) {
            exitosas++;
            System.out.println("  ✅ PASS: " + descripcion);
        } else {
            fallidas++;
            System.out.println("  ❌ FAIL: " + descripcion);
        }
    }
}
