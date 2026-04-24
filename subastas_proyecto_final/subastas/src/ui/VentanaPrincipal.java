package ui;

import datos.ConfiguracionApp;
import logica.dominio.*;
import logica.gestor.Gestor;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Ventana principal de la Plataforma Digital de Subastas Especializadas.
 * Implementa la interfaz gráfica con Swing siguiendo la arquitectura por capas.
 * Toda la lógica se delega al Gestor; esta clase solo maneja la UI.
 *
 * @author Equipo
 * @version 2.0
 */
public class VentanaPrincipal extends JFrame {

    // -------------------------------------------------------------------------
    // Constantes de diseño
    // -------------------------------------------------------------------------
    private static final Color COLOR_FONDO      = new Color(18, 18, 30);
    private static final Color COLOR_PANEL      = new Color(28, 28, 46);
    private static final Color COLOR_ACENTO     = new Color(99, 102, 241);
    private static final Color COLOR_ACENTO2    = new Color(236, 72, 153);
    private static final Color COLOR_TEXTO      = new Color(226, 232, 240);
    private static final Color COLOR_SUBTEXTO   = new Color(148, 163, 184);
    private static final Color COLOR_EXITO      = new Color(34, 197, 94);
    private static final Color COLOR_ERROR      = new Color(239, 68, 68);
    private static final Font  FUENTE_TITULO    = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font  FUENTE_NORMAL    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FUENTE_MONO      = new Font("Consolas", Font.PLAIN, 12);
    private static final DateTimeFormatter FMT_FECHA      = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // -------------------------------------------------------------------------
    // Componentes y estado
    // -------------------------------------------------------------------------
    private final Gestor gestor;
    private JLabel lblSesion;
    private JPanel panelContenido;
    private CardLayout cardLayout;
    private Timer timerCronometro;

    // =========================================================================
    // Constructor
    // =========================================================================

    /**
     * Constructor de la ventana principal. Carga configuración e inicializa la UI.
     */
    public VentanaPrincipal() {
        ConfiguracionApp.cargarConfiguracion();
        this.gestor = new Gestor();

        setTitle(ConfiguracionApp.getNombreApp() + " v" + ConfiguracionApp.getVersion());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1200, 750);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);

        construirUI();
        verificarModerador();
        setVisible(true);
    }

    // =========================================================================
    // Construcción de UI
    // =========================================================================

    /** Construye los componentes principales de la ventana. */
    private void construirUI() {
        setLayout(new BorderLayout(0, 0));

        // Panel lateral izquierdo (menú)
        JPanel lateral = construirLateral();
        add(lateral, BorderLayout.WEST);

        // Panel central de contenido
        cardLayout    = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(COLOR_FONDO);

        // Agregar todas las pantallas
        panelContenido.add(construirPantallaInicio(),      "inicio");
        panelContenido.add(construirPantallaLogin(),       "login");
        panelContenido.add(construirPantallaRegistro(),    "registro");
        panelContenido.add(construirPantallaUsuarios(),    "usuarios");
        panelContenido.add(construirPantallaSubastas(),    "subastas");
        panelContenido.add(construirPantallaMisSubastas(), "missubastas");
        panelContenido.add(construirPantallaCategorias(),  "categorias");
        panelContenido.add(construirPantallaModerador(),   "moderador");

        add(panelContenido, BorderLayout.CENTER);
        cardLayout.show(panelContenido, "inicio");
    }

    /** Construye el panel lateral con el menú de navegación. */
    private JPanel construirLateral() {
        JPanel lateral = new JPanel();
        lateral.setBackground(COLOR_PANEL);
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setPreferredSize(new Dimension(220, 0));
        lateral.setBorder(new EmptyBorder(0, 0, 0, 1));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        logo.setBackground(new Color(15, 15, 25));
        logo.setMaximumSize(new Dimension(220, 80));
        JLabel lblLogo = new JLabel("⚡ SubastaPRO");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(COLOR_ACENTO);
        logo.add(lblLogo);
        lateral.add(logo);

        // Etiqueta de sesión
        JPanel panelSesion = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        panelSesion.setBackground(new Color(20, 20, 35));
        panelSesion.setMaximumSize(new Dimension(220, 45));
        lblSesion = new JLabel("Sin sesión activa");
        lblSesion.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblSesion.setForeground(COLOR_SUBTEXTO);
        panelSesion.add(new JLabel("👤 "));
        panelSesion.add(lblSesion);
        lateral.add(panelSesion);

        lateral.add(Box.createRigidArea(new Dimension(0, 10)));

        // Botones de navegación
        lateral.add(crearBotonMenu("🏠  Inicio",         () -> mostrarPanel("inicio")));
        lateral.add(crearBotonMenu("🔐  Iniciar Sesión", () -> mostrarPanel("login")));
        lateral.add(crearBotonMenu("📝  Registro",       () -> mostrarPanel("registro")));
        lateral.add(crearBotonMenu("👥  Usuarios",        () -> { actualizarTablaUsuarios(); mostrarPanel("usuarios"); }));
        lateral.add(crearBotonMenu("🏷️  Subastas",        () -> { actualizarTablaSubastas(); mostrarPanel("subastas"); }));
        lateral.add(crearBotonMenu("📌  Mis Subastas",   () -> { actualizarMisSubastas(); mostrarPanel("missubastas"); }));
        lateral.add(crearBotonMenu("🗂️  Categorías",      () -> { actualizarTablaCategorias(); mostrarPanel("categorias"); }));
        lateral.add(crearBotonMenu("🛡️  Moderador",       () -> mostrarPanel("moderador")));

        lateral.add(Box.createVerticalGlue());

        // Botón cerrar sesión
        JButton btnCerrar = crearBotonMenu("🚪  Cerrar Sesión", () -> {
            String r = gestor.cerrarSesion();
            lblSesion.setText("Sin sesión activa");
            mostrarInfo(r);
        });
        btnCerrar.setForeground(COLOR_ERROR);
        lateral.add(btnCerrar);
        lateral.add(Box.createRigidArea(new Dimension(0, 20)));

        return lateral;
    }

    /** Crea un botón de menú lateral con estilo unificado. */
    private JButton crearBotonMenu(String texto, Runnable accion) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_NORMAL);
        btn.setForeground(COLOR_TEXTO);
        btn.setBackground(COLOR_PANEL);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(220, 42));
        btn.setBorder(new EmptyBorder(0, 20, 0, 0));
        btn.addActionListener(e -> accion.run());
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(40, 40, 65)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(COLOR_PANEL); }
        });
        return btn;
    }

    /** Muestra un panel por nombre y refresca la pantalla. */
    private void mostrarPanel(String nombre) {
        cardLayout.show(panelContenido, nombre);
    }

    // =========================================================================
    // Pantallas
    // =========================================================================

    /** Pantalla de inicio/bienvenida. */
    private JPanel construirPantallaInicio() {
        JPanel p = panelBase();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Box.createVerticalGlue());

        JLabel titulo = new JLabel("Plataforma Digital de Subastas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titulo.setForeground(COLOR_ACENTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Especializada para coleccionistas");
        sub.setFont(new Font("Segoe UI", Font.ITALIC, 17));
        sub.setForeground(COLOR_SUBTEXTO);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emoji = new JLabel("🏺");
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        emoji.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(emoji);
        p.add(Box.createRigidArea(new Dimension(0, 20)));
        p.add(titulo);
        p.add(Box.createRigidArea(new Dimension(0, 10)));
        p.add(sub);
        p.add(Box.createVerticalGlue());
        return p;
    }

    /** Pantalla de inicio de sesión. */
    private JPanel construirPantallaLogin() {
        JPanel p = panelBase();
        p.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JPanel tarjeta = crearTarjeta();
        tarjeta.setLayout(new GridBagLayout());

        agregarTituloTarjeta(tarjeta, "🔐 Iniciar Sesión", gbc);

        JTextField txtId   = crearCampo("Identificación");
        JPasswordField txtPass = new JPasswordField(20);
        estilizarCampo(txtPass);
        txtPass.setToolTipText("Contraseña");

        JLabel lblResult = new JLabel(" ");
        lblResult.setFont(FUENTE_NORMAL);

        JButton btnLogin = crearBotonPrimario("Ingresar");
        btnLogin.addActionListener(e -> {
            String id   = txtId.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();
            if (id.isEmpty() || pass.isEmpty()) {
                lblResult.setForeground(COLOR_ERROR);
                lblResult.setText("Complete todos los campos.");
                return;
            }
            String resultado = gestor.iniciarSesion(id, pass);
            if ("OK".equals(resultado)) {
                lblSesion.setText(gestor.getUsuarioActivo().getNombre());
                lblResult.setForeground(COLOR_EXITO);
                lblResult.setText("¡Bienvenido/a, " + gestor.getUsuarioActivo().getNombre() + "!");
                txtId.setText(""); txtPass.setText("");
            } else {
                lblResult.setForeground(COLOR_ERROR);
                lblResult.setText(resultado.replace("ERROR: ", ""));
            }
        });

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        tarjeta.add(new JLabel("Identificación:") {{ setForeground(COLOR_SUBTEXTO); setFont(FUENTE_NORMAL); }}, resetGbc(gbc, 0, 1, 1));
        tarjeta.add(txtId, resetGbc(gbc, 0, 2, 1));
        tarjeta.add(new JLabel("Contraseña:") {{ setForeground(COLOR_SUBTEXTO); setFont(FUENTE_NORMAL); }}, resetGbc(gbc, 0, 3, 1));
        tarjeta.add(txtPass, resetGbc(gbc, 0, 4, 1));
        tarjeta.add(btnLogin, resetGbc(gbc, 0, 5, 1));
        tarjeta.add(lblResult, resetGbc(gbc, 0, 6, 1));

        p.add(tarjeta);
        return p;
    }

    /** Pantalla de registro de usuarios. */
    private JPanel construirPantallaRegistro() {
        JPanel p = panelBase();
        p.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);

        JPanel tarjeta = crearTarjeta();
        tarjeta.setLayout(new GridBagLayout());
        tarjeta.setPreferredSize(new Dimension(500, 520));

        agregarTituloTarjeta(tarjeta, "📝 Registro de Usuario", gbc);

        JTextField txtNombre = crearCampo("Nombre completo");
        JTextField txtId     = crearCampo("Identificación");
        JTextField txtFecha  = crearCampo("Fecha nacimiento (dd/MM/yyyy)");
        JPasswordField txtPass = new JPasswordField(20); estilizarCampo(txtPass);
        JTextField txtCorreo = crearCampo("Correo electrónico");
        JTextField txtDir    = crearCampo("Dirección");
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Coleccionista", "Vendedor"});
        estilizarCombo(cmbTipo);

        JLabel lblResult = new JLabel(" ");
        lblResult.setFont(FUENTE_NORMAL);

        JButton btnReg = crearBotonPrimario("Registrar");
        btnReg.addActionListener(e -> {
            try {
                LocalDate fecha = LocalDate.parse(txtFecha.getText().trim(), FMT_FECHA);
                String tipo = (String) cmbTipo.getSelectedItem();
                String resultado;
                if ("Coleccionista".equals(tipo)) {
                    resultado = gestor.registrarColeccionista(
                        txtNombre.getText().trim(), txtId.getText().trim(), fecha,
                        new String(txtPass.getPassword()), txtCorreo.getText().trim(),
                        txtDir.getText().trim());
                } else {
                    resultado = gestor.registrarVendedor(
                        txtNombre.getText().trim(), txtId.getText().trim(), fecha,
                        new String(txtPass.getPassword()), txtCorreo.getText().trim(),
                        txtDir.getText().trim());
                }
                if (resultado.startsWith("ERROR")) {
                    lblResult.setForeground(COLOR_ERROR);
                } else {
                    lblResult.setForeground(COLOR_EXITO);
                    limpiarCampos(txtNombre, txtId, txtFecha, txtCorreo, txtDir);
                    txtPass.setText("");
                }
                lblResult.setText(resultado.replace("ERROR: ", ""));
            } catch (DateTimeParseException ex) {
                lblResult.setForeground(COLOR_ERROR);
                lblResult.setText("Formato de fecha inválido. Use dd/MM/yyyy");
            }
        });

        int fila = 1;
        tarjeta.add(etiqueta("Tipo:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(cmbTipo, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Nombre completo:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtNombre, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Identificación:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtId, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Fecha de nacimiento (dd/MM/yyyy):"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtFecha, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Contraseña:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtPass, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Correo electrónico:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtCorreo, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Dirección:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtDir, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(btnReg, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(lblResult, resetGbc(gbc, 0, fila, 1));

        p.add(tarjeta);
        return p;
    }

    // Tabla de usuarios con modificar y activar/inactivar
    private DefaultTableModel modeloUsuarios;
    private JTable tablaUsuarios;

    /** Pantalla de gestión de usuarios. */
    private JPanel construirPantallaUsuarios() {
        JPanel p = panelBase();
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("👥 Gestión de Usuarios");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(COLOR_ACENTO);
        p.add(titulo, BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Tipo", "Correo", "Edad", "Estado"};
        modeloUsuarios = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaUsuarios = crearTabla(modeloUsuarios);
        p.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        // Panel de acciones
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acciones.setBackground(COLOR_FONDO);

        JButton btnModificar = crearBotonSecundario("✏️ Modificar");
        JButton btnActivar   = crearBotonSecundario("✅ Activar");
        JButton btnInactivar = crearBotonSecundario("❌ Inactivar");
        JButton btnRefrescar = crearBotonSecundario("🔄 Refrescar");

        btnRefrescar.addActionListener(e -> actualizarTablaUsuarios());
        btnActivar.addActionListener(e -> cambiarEstadoUsuario(true));
        btnInactivar.addActionListener(e -> cambiarEstadoUsuario(false));
        btnModificar.addActionListener(e -> mostrarDialogoModificarUsuario());

        acciones.add(btnModificar);
        acciones.add(btnActivar);
        acciones.add(btnInactivar);
        acciones.add(btnRefrescar);
        p.add(acciones, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarTablaUsuarios() {
        modeloUsuarios.setRowCount(0);
        for (Usuario u : gestor.listarUsuarios()) {
            String tipo = u instanceof Moderador ? "Moderador"
                        : u instanceof Coleccionista ? "Coleccionista" : "Vendedor";
            modeloUsuarios.addRow(new Object[]{
                u.getIdentificacion(), u.getNombre(), tipo,
                u.getCorreo(), u.calcularEdad(),
                u.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private void cambiarEstadoUsuario(boolean activo) {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) { mostrarError("Seleccione un usuario."); return; }
        String id = (String) modeloUsuarios.getValueAt(fila, 0);
        String r = gestor.cambiarEstadoUsuario(id, activo);
        if (r.startsWith("ERROR")) mostrarError(r); else mostrarInfo(r);
        actualizarTablaUsuarios();
    }

    private void mostrarDialogoModificarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) { mostrarError("Seleccione un usuario."); return; }
        String id = (String) modeloUsuarios.getValueAt(fila, 0);

        JTextField txtNombre = crearCampo("Nuevo nombre (vacío = no cambiar)");
        JTextField txtCorreo = crearCampo("Nuevo correo (vacío = no cambiar)");
        JTextField txtDir    = crearCampo("Nueva dirección (vacío = no cambiar)");

        Object[] campos = {"Nombre:", txtNombre, "Correo:", txtCorreo, "Dirección:", txtDir};
        int res = JOptionPane.showConfirmDialog(this, campos, "Modificar Usuario",
                  JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String r = gestor.modificarUsuario(id, txtNombre.getText(), txtCorreo.getText(), txtDir.getText());
            if (r.startsWith("ERROR")) mostrarError(r); else mostrarInfo(r);
            actualizarTablaUsuarios();
        }
    }

    // Tabla de subastas
    private DefaultTableModel modeloSubastas;
    private JTable tablaSubastas;

    /** Pantalla de gestión de subastas. */
    private JPanel construirPantallaSubastas() {
        JPanel p = panelBase();
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("🏷️ Subastas");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(COLOR_ACENTO);

        String[] cols = {"Creador", "Precio Mínimo", "Estado", "Tiempo Restante", "Objetos", "Ofertas", "Mejor Oferta"};
        modeloSubastas = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaSubastas = crearTabla(modeloSubastas);

        // Panel de creación de subasta
        JPanel panelCrear = crearTarjeta();
        panelCrear.setLayout(new GridLayout(0, 2, 8, 5));
        panelCrear.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COLOR_ACENTO, 1), " Nueva Subasta ",
            TitledBorder.LEFT, TitledBorder.TOP, FUENTE_SUBTITULO, COLOR_ACENTO));

        JTextField txtVencimiento = crearCampo("dd/MM/yyyy HH:mm");
        JTextField txtPrecioMin   = crearCampo("0.00");
        JTextField txtNomObj      = crearCampo("Nombre del objeto");
        JTextField txtDescObj     = crearCampo("Descripción");
        JTextField txtFechaObj    = crearCampo("dd/MM/yyyy");
        JComboBox<String> cmbEstObj  = new JComboBox<>(new String[]{"Nuevo", "Usado", "Antiguo sin abrir"});
        JComboBox<String> cmbCatSub  = new JComboBox<>();
        estilizarCombo(cmbEstObj);
        estilizarCombo(cmbCatSub);

        JButton btnCrearSub = crearBotonPrimario("Crear Subasta");
        JLabel lblResultSub = new JLabel(" ");
        lblResultSub.setFont(FUENTE_NORMAL);

        btnCrearSub.addActionListener(e -> {
            if (gestor.getUsuarioActivo() == null) {
                lblResultSub.setForeground(COLOR_ERROR);
                lblResultSub.setText("Debe iniciar sesión.");
                return;
            }
            try {
                LocalDateTime fechaVenc = LocalDateTime.parse(txtVencimiento.getText().trim(), FMT_FECHA_HORA);
                double precioMin = Double.parseDouble(txtPrecioMin.getText().trim());
                LocalDate fechaObj = LocalDate.parse(txtFechaObj.getText().trim(), FMT_FECHA);
                Objeto obj = new Objeto(txtNomObj.getText().trim(), txtDescObj.getText().trim(),
                                       (String) cmbEstObj.getSelectedItem(), fechaObj);

                ArrayList<Objeto> objetos = new ArrayList<>();
                if (gestor.getUsuarioActivo() instanceof Coleccionista) {
                    Coleccionista col = (Coleccionista) gestor.getUsuarioActivo();
                    col.agregarObjeto(obj);
                }
                objetos.add(obj);

                Categoria cat = null;
                if (cmbCatSub.getSelectedItem() != null && !cmbCatSub.getSelectedItem().toString().isEmpty()) {
                    for (Categoria c : gestor.listarCategorias()) {
                        if (c.getNombre().equals(cmbCatSub.getSelectedItem().toString())) { cat = c; break; }
                    }
                }

                String r = gestor.crearSubasta(fechaVenc, precioMin, objetos, cat);
                if (r.startsWith("ERROR")) {
                    lblResultSub.setForeground(COLOR_ERROR);
                } else {
                    lblResultSub.setForeground(COLOR_EXITO);
                    actualizarTablaSubastas();
                }
                lblResultSub.setText(r.replace("ERROR: ", ""));
            } catch (Exception ex) {
                lblResultSub.setForeground(COLOR_ERROR);
                lblResultSub.setText("Error: verifique los campos. " + ex.getMessage());
            }
        });

        panelCrear.add(etiqueta("Vencimiento:")); panelCrear.add(txtVencimiento);
        panelCrear.add(etiqueta("Precio mínimo:")); panelCrear.add(txtPrecioMin);
        panelCrear.add(etiqueta("Nombre objeto:")); panelCrear.add(txtNomObj);
        panelCrear.add(etiqueta("Descripción:")); panelCrear.add(txtDescObj);
        panelCrear.add(etiqueta("Estado objeto:")); panelCrear.add(cmbEstObj);
        panelCrear.add(etiqueta("Fecha compra objeto:")); panelCrear.add(txtFechaObj);
        panelCrear.add(etiqueta("Categoría:")); panelCrear.add(cmbCatSub);
        panelCrear.add(btnCrearSub); panelCrear.add(lblResultSub);

        // Panel de acciones sobre tabla
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        acciones.setBackground(COLOR_FONDO);
        JButton btnOferta  = crearBotonSecundario("💰 Hacer Oferta");
        JButton btnCerrar  = crearBotonSecundario("🔒 Cerrar Subasta");
        JButton btnAdjudicar = crearBotonSecundario("🏆 Adjudicar");
        JButton btnOrden   = crearBotonSecundario("📄 Generar Orden");
        JButton btnRef     = crearBotonSecundario("🔄 Refrescar");

        btnRef.addActionListener(e -> {
            actualizarTablaSubastas();
            // Actualizar combo de categorías
            cmbCatSub.removeAllItems();
            cmbCatSub.addItem("");
            for (Categoria c : gestor.listarCategorias()) cmbCatSub.addItem(c.getNombre());
        });
        btnOferta.addActionListener(e -> mostrarDialogoOferta());
        btnCerrar.addActionListener(e -> ejecutarAccionSubasta("cerrar"));
        btnAdjudicar.addActionListener(e -> ejecutarAccionSubasta("adjudicar"));
        btnOrden.addActionListener(e -> ejecutarAccionSubasta("orden"));

        acciones.add(btnOferta); acciones.add(btnCerrar);
        acciones.add(btnAdjudicar); acciones.add(btnOrden); acciones.add(btnRef);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(tablaSubastas), panelCrear);
        split.setDividerLocation(280);
        split.setBackground(COLOR_FONDO);

        p.add(titulo, BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);
        p.add(acciones, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarTablaSubastas() {
        modeloSubastas.setRowCount(0);
        for (Subasta s : gestor.listarSubastas()) {
            Oferta mejor = s.getMejorOferta();
            modeloSubastas.addRow(new Object[]{
                s.getCreador() != null ? s.getCreador().getNombre() : "N/A",
                "$" + String.format("%.2f", s.getPrecioMinimo()),
                s.getEstado(),
                s.calcularTiempoRestante(),
                s.getObjetos().size(),
                s.getOfertas().size(),
                mejor != null ? "$" + String.format("%.2f", mejor.getPrecioOfertado()) + " (" + mejor.getNombreOferente() + ")" : "Sin ofertas"
            });
        }
    }

    private void mostrarDialogoOferta() {
        int fila = tablaSubastas.getSelectedRow();
        if (fila < 0) { mostrarError("Seleccione una subasta."); return; }
        JTextField txtPrecio = crearCampo("Precio ofertado");
        Object[] campos = {"Precio ofertado ($):", txtPrecio};
        int res = JOptionPane.showConfirmDialog(this, campos, "Hacer Oferta",
                  JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double precio = Double.parseDouble(txtPrecio.getText().trim());
                String r = gestor.crearOferta(fila, precio);
                if (r.startsWith("ERROR")) mostrarError(r); else mostrarInfo(r);
                actualizarTablaSubastas();
            } catch (NumberFormatException ex) { mostrarError("Precio inválido."); }
        }
    }

    private void ejecutarAccionSubasta(String accion) {
        int fila = tablaSubastas.getSelectedRow();
        if (fila < 0) { mostrarError("Seleccione una subasta."); return; }
        String r;
        switch (accion) {
            case "cerrar":    r = gestor.cerrarSubasta(fila);     break;
            case "adjudicar": r = gestor.asignarGanador(fila);    break;
            case "orden":     r = gestor.aceptarAdjudicacion(fila); break;
            default: return;
        }
        if (r.startsWith("ERROR")) mostrarError(r);
        else mostrarInfo(r);
        actualizarTablaSubastas();
    }

    // Mis Subastas con cronómetro
    private DefaultTableModel modeloMisSubastas;
    private JTable tablaMisSubastas;

    /** Pantalla de "Mis Subastas" con cronómetro. */
    private JPanel construirPantallaMisSubastas() {
        JPanel p = panelBase();
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("📌 Mis Subastas");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(COLOR_ACENTO2);

        String[] cols = {"Rol", "Estado", "⏱ Tiempo Restante", "Precio Mínimo", "Mejor Oferta", "# Ofertas"};
        modeloMisSubastas = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaMisSubastas = crearTabla(modeloMisSubastas);

        JButton btnRef = crearBotonSecundario("🔄 Refrescar");
        btnRef.addActionListener(e -> actualizarMisSubastas());

        // Cronómetro automático cada segundo
        if (timerCronometro != null) timerCronometro.cancel();
        timerCronometro = new Timer();
        timerCronometro.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> actualizarMisSubastas());
            }
        }, 0, 1000);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setBackground(COLOR_FONDO);
        sur.add(btnRef);

        p.add(titulo, BorderLayout.NORTH);
        p.add(new JScrollPane(tablaMisSubastas), BorderLayout.CENTER);
        p.add(sur, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarMisSubastas() {
        if (modeloMisSubastas == null) return;
        modeloMisSubastas.setRowCount(0);
        if (gestor.getUsuarioActivo() == null) return;
        for (Subasta s : gestor.listarMisSubastas()) {
            String rol = s.getCreador() != null &&
                s.getCreador().getIdentificacion().equals(gestor.getUsuarioActivo().getIdentificacion())
                ? "Creador" : "Participante";
            Oferta mejor = s.getMejorOferta();
            modeloMisSubastas.addRow(new Object[]{
                rol, s.getEstado(), s.calcularTiempoRestante(),
                "$" + String.format("%.2f", s.getPrecioMinimo()),
                mejor != null ? "$" + String.format("%.2f", mejor.getPrecioOfertado()) : "—",
                s.getOfertas().size()
            });
        }
    }

    // Categorías
    private DefaultTableModel modeloCategorias;

    /** Pantalla de gestión de categorías. */
    private JPanel construirPantallaCategorias() {
        JPanel p = panelBase();
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("🗂️ Categorías");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(COLOR_ACENTO);

        modeloCategorias = new DefaultTableModel(new String[]{"Nombre", "Descripción"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaCat = crearTabla(modeloCategorias);

        JPanel panelCrear = crearTarjeta();
        panelCrear.setLayout(new GridLayout(0, 2, 8, 5));
        panelCrear.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COLOR_ACENTO, 1), " Nueva Categoría ",
            TitledBorder.LEFT, TitledBorder.TOP, FUENTE_SUBTITULO, COLOR_ACENTO));

        JTextField txtNom  = crearCampo("Nombre de la categoría");
        JTextField txtDesc = crearCampo("Descripción");
        JLabel lblRes = new JLabel(" "); lblRes.setFont(FUENTE_NORMAL);
        JButton btnCrear = crearBotonPrimario("Crear Categoría");
        btnCrear.addActionListener(e -> {
            String r = gestor.crearCategoria(txtNom.getText(), txtDesc.getText());
            if (r.startsWith("ERROR")) { lblRes.setForeground(COLOR_ERROR); }
            else { lblRes.setForeground(COLOR_EXITO); txtNom.setText(""); txtDesc.setText(""); }
            lblRes.setText(r.replace("ERROR: ", ""));
            actualizarTablaCategorias();
        });

        panelCrear.add(etiqueta("Nombre:")); panelCrear.add(txtNom);
        panelCrear.add(etiqueta("Descripción:")); panelCrear.add(txtDesc);
        panelCrear.add(btnCrear); panelCrear.add(lblRes);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(tablaCat), panelCrear);
        split.setDividerLocation(300);
        split.setBackground(COLOR_FONDO);

        p.add(titulo, BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void actualizarTablaCategorias() {
        if (modeloCategorias == null) return;
        modeloCategorias.setRowCount(0);
        for (Categoria c : gestor.listarCategorias()) {
            modeloCategorias.addRow(new Object[]{c.getNombre(), c.getDescripcion()});
        }
    }

    /** Pantalla de gestión del moderador. */
    private JPanel construirPantallaModerador() {
        JPanel p = panelBase();
        p.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JPanel tarjeta = crearTarjeta();
        tarjeta.setLayout(new GridBagLayout());
        tarjeta.setPreferredSize(new Dimension(520, 480));

        agregarTituloTarjeta(tarjeta, "🛡️ Registro de Moderador", gbc);

        JTextField txtNombre = crearCampo("Nombre completo");
        JTextField txtId     = crearCampo("Identificación");
        JTextField txtFecha  = crearCampo("dd/MM/yyyy");
        JPasswordField txtPass = new JPasswordField(20); estilizarCampo(txtPass);
        JTextField txtCorreo = crearCampo("Correo electrónico");
        JLabel lblStatus = new JLabel(" ");
        lblStatus.setFont(FUENTE_NORMAL);
        JLabel lblInfo = new JLabel();
        lblInfo.setFont(FUENTE_MONO);
        lblInfo.setForeground(COLOR_SUBTEXTO);

        JButton btnReg = crearBotonPrimario("Registrar Moderador");
        JButton btnVer = crearBotonSecundario("Ver Moderador Actual");

        btnVer.addActionListener(e -> {
            if (gestor.existeModerador()) {
                lblInfo.setText("<html>" + gestor.getModerador().toString().replace(",", "<br>") + "</html>");
                lblStatus.setForeground(COLOR_EXITO);
                lblStatus.setText("Moderador registrado.");
            } else {
                lblStatus.setForeground(COLOR_ERROR);
                lblStatus.setText("No hay moderador registrado.");
                lblInfo.setText("");
            }
        });

        btnReg.addActionListener(e -> {
            try {
                LocalDate fecha = LocalDate.parse(txtFecha.getText().trim(), FMT_FECHA);
                String r = gestor.registrarModerador(
                    txtNombre.getText().trim(), txtId.getText().trim(), fecha,
                    new String(txtPass.getPassword()), txtCorreo.getText().trim());
                if (r.startsWith("ERROR")) { lblStatus.setForeground(COLOR_ERROR); }
                else { lblStatus.setForeground(COLOR_EXITO); limpiarCampos(txtNombre, txtId, txtFecha, txtCorreo); txtPass.setText(""); }
                lblStatus.setText(r.replace("ERROR: ", ""));
            } catch (DateTimeParseException ex) {
                lblStatus.setForeground(COLOR_ERROR);
                lblStatus.setText("Formato de fecha inválido.");
            }
        });

        int fila = 1;
        tarjeta.add(etiqueta("Nombre:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtNombre, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Identificación:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtId, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Fecha de nacimiento:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtFecha, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Contraseña:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtPass, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(etiqueta("Correo:"), resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(txtCorreo, resetGbc(gbc, 0, fila++, 1));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(new Color(35, 35, 55));
        btnPanel.add(btnReg); btnPanel.add(btnVer);
        tarjeta.add(btnPanel, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(lblStatus, resetGbc(gbc, 0, fila++, 1));
        tarjeta.add(lblInfo, resetGbc(gbc, 0, fila, 1));

        p.add(tarjeta);
        return p;
    }

    // =========================================================================
    // Helpers de UI
    // =========================================================================

    /** Crea un panel base con fondo oscuro. */
    private JPanel panelBase() {
        JPanel p = new JPanel();
        p.setBackground(COLOR_FONDO);
        p.setBorder(new EmptyBorder(20, 25, 20, 25));
        return p;
    }

    /** Crea una tarjeta (panel oscuro con borde redondeado visual). */
    private JPanel crearTarjeta() {
        JPanel p = new JPanel();
        p.setBackground(new Color(35, 35, 55));
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 60, 90), 1, true),
            new EmptyBorder(20, 25, 20, 25)
        ));
        return p;
    }

    /** Agrega un título a una tarjeta con GBC. */
    private void agregarTituloTarjeta(JPanel tarjeta, String texto, GridBagConstraints gbc) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_TITULO);
        lbl.setForeground(COLOR_ACENTO);
        GridBagConstraints g = resetGbc(gbc, 0, 0, 1);
        g.insets = new Insets(0, 0, 18, 0);
        tarjeta.add(lbl, g);
    }

    /** Crea un campo de texto estilizado. */
    private JTextField crearCampo(String placeholder) {
        JTextField f = new JTextField(20);
        estilizarCampo(f);
        f.setToolTipText(placeholder);
        return f;
    }

    /** Aplica estilo oscuro a un campo de texto. */
    private void estilizarCampo(JTextField f) {
        f.setBackground(new Color(20, 20, 35));
        f.setForeground(COLOR_TEXTO);
        f.setCaretColor(COLOR_ACENTO);
        f.setFont(FUENTE_NORMAL);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(70, 70, 110), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    /** Aplica estilo oscuro a un JComboBox. */
    private void estilizarCombo(JComboBox<?> c) {
        c.setBackground(new Color(20, 20, 35));
        c.setForeground(COLOR_TEXTO);
        c.setFont(FUENTE_NORMAL);
    }

    /** Crea una etiqueta de formulario. */
    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(COLOR_SUBTEXTO);
        l.setFont(FUENTE_NORMAL);
        return l;
    }

    /** Crea un botón primario. */
    private JButton crearBotonPrimario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(COLOR_ACENTO);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        return b;
    }

    /** Crea un botón secundario. */
    private JButton crearBotonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(new Color(50, 50, 75));
        b.setForeground(COLOR_TEXTO);
        b.setFont(FUENTE_NORMAL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    /** Crea una tabla con estilo oscuro. */
    private JTable crearTabla(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setBackground(new Color(22, 22, 38));
        t.setForeground(COLOR_TEXTO);
        t.setFont(FUENTE_NORMAL);
        t.setRowHeight(30);
        t.setGridColor(new Color(50, 50, 70));
        t.setSelectionBackground(COLOR_ACENTO);
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(30, 30, 50));
        t.getTableHeader().setForeground(COLOR_SUBTEXTO);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        return t;
    }

    /** Clona y configura un GridBagConstraints. */
    private GridBagConstraints resetGbc(GridBagConstraints gbc, int x, int y, int width) {
        GridBagConstraints g = (GridBagConstraints) gbc.clone();
        g.gridx = x; g.gridy = y; g.gridwidth = width;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        return g;
    }

    /** Limpia una lista de campos de texto. */
    private void limpiarCampos(JTextField... campos) {
        for (JTextField f : campos) f.setText("");
    }

    /** Muestra un diálogo de información. */
    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Muestra un diálogo de error. */
    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
    }

    // =========================================================================
    // Verificación inicial del moderador
    // =========================================================================

    /** Verifica si existe un moderador al iniciar; si no, abre el diálogo de registro. */
    private void verificarModerador() {
        if (!gestor.existeModerador()) {
            JOptionPane.showMessageDialog(this,
                "No hay moderador registrado.\nRegistre el moderador del sistema para continuar.",
                "Registro Obligatorio", JOptionPane.WARNING_MESSAGE);
            mostrarPanel("moderador");
        }
    }

    // =========================================================================
    // Punto de entrada
    // =========================================================================

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(VentanaPrincipal::new);
    }
}
