package com.empresa.productos.ui;

import com.empresa.productos.conexion.MotorBD;
import com.empresa.productos.conexion.ParametrosConexion;
import com.empresa.productos.dao.ProductoDAO;
import com.empresa.productos.dao.ProductoDAOFactory;
import com.empresa.productos.exception.ProductoException;
import com.empresa.productos.model.Producto;
import com.empresa.productos.util.ValidadorProducto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz de escritorio principal de la aplicación.
 *
 * La ventana se divide en dos secciones:
 * 1) Panel de conexión: el usuario elige el motor de base de datos y
 *    completa los parámetros de acceso (host, puerto, base de datos,
 *    usuario, contraseña).
 * 2) Panel de trabajo: formulario de Producto + tabla con el listado.
 *    Todas las operaciones (registrar, modificar, eliminar, buscar)
 *    se ejecutan contra la interfaz ProductoDAO, sin que este código
 *    sepa (ni le importe) si por debajo hay MySQL, SQL Server u Oracle.
 */
public class MainFrame extends JFrame {

    private final JComboBox<MotorBD> comboMotor = new JComboBox<>(MotorBD.values());
    private final JTextField txtHost = new JTextField("localhost");
    private final JTextField txtPuerto = new JTextField();
    private final JTextField txtBaseDatos = new JTextField();
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtContrasena = new JPasswordField();
    private final JButton btnConectar = new JButton("Conectar");
    private final JLabel lblEstadoConexion = new JLabel("Sin conexión");
    private final JLabel lblBaseDatos = new JLabel("Base de datos / SID *");

    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextArea txtDescripcion = new JTextArea(3, 20);
    private final JTextField txtPrecio = new JTextField();
    private final JTextField txtCantidad = new JTextField();

    private final JButton btnRegistrar = new JButton("Registrar");
    private final JButton btnModificar = new JButton("Modificar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnActualizarLista = new JButton("Actualizar listado");

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"Código", "Nombre", "Descripción", "Precio", "Cantidad"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaProductos = new JTable(modeloTabla);

    private ProductoDAO productoDAO;

    public MainFrame() {
        super("Registro de Productos en Múltiples Bases de Datos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(construirPanelConexion(), BorderLayout.NORTH);
        add(construirPanelFormulario(), BorderLayout.WEST);
        add(construirPanelTabla(), BorderLayout.CENTER);

        habilitarPanelTrabajo(false);
        configurarEventos();

        setMinimumSize(new Dimension(1050, 650));
        pack();
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------
    // Construcción de la interfaz
    // ---------------------------------------------------------------

    private JPanel construirPanelConexion() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Conexión a la base de datos"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtHost.setColumns(10);
        txtPuerto.setColumns(6);
        txtBaseDatos.setColumns(10);
        txtUsuario.setColumns(10);
        txtContrasena.setColumns(10);

        txtHost.setToolTipText("Dirección del servidor de base de datos. Ej: localhost o 192.168.1.10");
        txtPuerto.setToolTipText("Puerto del servidor. Se autocompleta según el motor elegido, pero puede modificarlo.");
        txtUsuario.setToolTipText("Usuario con permisos sobre la base de datos.");
        txtContrasena.setToolTipText("Contraseña del usuario indicado.");
        actualizarAyudaBaseDatos((MotorBD) comboMotor.getSelectedItem());

        // --- Fila 1: Motor / Host / Puerto ---
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Motor de base de datos *"), gbc);
        gbc.gridx = 1; panel.add(new JLabel("Host *"), gbc);
        gbc.gridx = 2; panel.add(new JLabel("Puerto *"), gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(comboMotor, gbc);
        gbc.gridx = 1; panel.add(txtHost, gbc);
        gbc.gridx = 2; panel.add(txtPuerto, gbc);

        // --- Fila 2: Base de datos / Usuario / Contraseña ---
        gbc.gridx = 0; gbc.gridy = 2; panel.add(lblBaseDatos, gbc);
        gbc.gridx = 1; panel.add(new JLabel("Usuario *"), gbc);
        gbc.gridx = 2; panel.add(new JLabel("Contraseña *"), gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(txtBaseDatos, gbc);
        gbc.gridx = 1; panel.add(txtUsuario, gbc);
        gbc.gridx = 2; panel.add(txtContrasena, gbc);

        // --- Fila 3: Botón Conectar / Estado ---
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.insets = new Insets(10, 6, 4, 6);
        panel.add(btnConectar, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        lblEstadoConexion.setFont(lblEstadoConexion.getFont().deriveFont(Font.BOLD));
        panel.add(lblEstadoConexion, gbc);
        gbc.gridwidth = 1;

        comboMotor.addActionListener(e -> {
            MotorBD motor = (MotorBD) comboMotor.getSelectedItem();
            txtPuerto.setText(String.valueOf(motor.getPuertoPorDefecto()));
            actualizarAyudaBaseDatos(motor);
        });
        txtPuerto.setText(String.valueOf(((MotorBD) comboMotor.getSelectedItem()).getPuertoPorDefecto()));

        return panel;
    }

    /**
     * Actualiza la etiqueta y el texto de ayuda del campo "Base de datos / SID"
     * según el motor elegido, ya que su significado cambia entre gestores:
     * en MySQL/SQL Server es el nombre de la base de datos, mientras que en
     * Oracle corresponde al SID (o Service Name) de la instancia.
     */
    private void actualizarAyudaBaseDatos(MotorBD motor) {
        switch (motor) {
            case ORACLE:
                lblBaseDatos.setText("SID de Oracle *");
                txtBaseDatos.setToolTipText(
                        "Identificador de la instancia Oracle (SID) o Service Name. Ej: XE, ORCL, ORCLPDB1");
                break;
            case MYSQL:
                lblBaseDatos.setText("Base de datos (MySQL) *");
                txtBaseDatos.setToolTipText(
                        "Nombre del schema/base de datos ya creado en MySQL. Ej: productos_db");
                break;
            case SQLSERVER:
            default:
                lblBaseDatos.setText("Base de datos (SQL Server) *");
                txtBaseDatos.setToolTipText(
                        "Nombre de la base de datos ya creada en SQL Server. Ej: productos_db");
                break;
        }
    }

    private JPanel construirPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del producto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Contador de fila: cada llamada avanza la cantidad exacta de filas
        // que ocupa (evita que las etiquetas y los campos se superpongan).
        int[] fila = {0};

        JLabel lblAyuda = new JLabel("<html><i>Los campos marcados con * son obligatorios</i></html>");
        lblAyuda.setForeground(new Color(90, 90, 90));
        gbc.gridy = fila[0]++;
        panel.add(lblAyuda, gbc);

        agregarCampo(panel, gbc, fila, "Código *", txtCodigo,
                "Identificador único del producto. Solo letras, números, guiones y guiones bajos (máx. 20 caracteres). Ej: PROD001");

        agregarCampo(panel, gbc, fila, "Nombre *", txtNombre,
                "Nombre comercial del producto (máx. 100 caracteres). Ej: Mouse Inalámbrico");

        gbc.gridy = fila[0]++; gbc.gridx = 0;
        panel.add(new JLabel("Descripción"), gbc);
        gbc.gridy = fila[0]++;
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setToolTipText("Detalle opcional del producto (máx. 500 caracteres).");
        JScrollPane scrollDescripcion = new JScrollPane(txtDescripcion);
        scrollDescripcion.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.add(scrollDescripcion, gbc);

        agregarCampo(panel, gbc, fila, "Precio (ej: 89.99) *", txtPrecio,
                "Use punto decimal. Debe ser mayor que 0. Ej: 89.99");

        agregarCampo(panel, gbc, fila, "Cantidad en existencia *", txtCantidad,
                "Número entero, sin decimales. Debe ser 0 o mayor. Ej: 25");

        JPanel panelBotones = new JPanel(new GridLayout(3, 2, 6, 6));
        btnRegistrar.setToolTipText("Guarda un producto nuevo con los datos del formulario.");
        btnModificar.setToolTipText("Actualiza el producto cuyo código está en el formulario.");
        btnEliminar.setToolTipText("Elimina el producto cuyo código está en el formulario.");
        btnBuscar.setToolTipText("Busca un producto por el código ingresado.");
        btnLimpiar.setToolTipText("Vacía todos los campos del formulario.");
        btnActualizarLista.setToolTipText("Vuelve a cargar el listado desde la base de datos.");
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnActualizarLista);

        gbc.gridy = fila[0]++;
        gbc.insets = new Insets(12, 6, 3, 6);
        panel.add(panelBotones, gbc);

        panel.setPreferredSize(new Dimension(340, 560));
        return panel;
    }

    /**
     * Agrega al panel una etiqueta descriptiva (con texto de ayuda sobre el
     * formato esperado) seguida del campo correspondiente, y avanza el
     * contador de filas en 2 (una para la etiqueta, otra para el campo).
     */
    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int[] fila,
                               String etiqueta, JComponent campo, String textoAyuda) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        gbc.gridy = fila[0]++;
        gbc.gridx = 0;
        panel.add(label, gbc);

        campo.setToolTipText(textoAyuda);
        gbc.gridy = fila[0]++;
        panel.add(campo, gbc);
    }

    private JPanel construirPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Productos registrados"));
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        return panel;
    }

    private void habilitarPanelTrabajo(boolean habilitado) {
        for (JComponent c : new JComponent[]{txtCodigo, txtNombre, txtDescripcion, txtPrecio,
                txtCantidad, btnRegistrar, btnModificar, btnEliminar, btnBuscar, btnLimpiar,
                btnActualizarLista, tablaProductos}) {
            c.setEnabled(habilitado);
        }
    }

    // ---------------------------------------------------------------
    // Eventos
    // ---------------------------------------------------------------

    private void configurarEventos() {
        btnConectar.addActionListener(e -> conectar());
        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnBuscar.addActionListener(e -> buscar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnActualizarLista.addActionListener(e -> cargarListado());

        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionEnFormulario();
            }
        });
    }

    private void conectar() {
        MotorBD motor = (MotorBD) comboMotor.getSelectedItem();
        ParametrosConexion parametros = new ParametrosConexion(
                motor,
                txtHost.getText().trim(),
                txtPuerto.getText().trim(),
                txtBaseDatos.getText().trim(),
                txtUsuario.getText().trim(),
                new String(txtContrasena.getPassword())
        );

        try {
            ProductoDAO nuevoDAO = ProductoDAOFactory.crearDAO(parametros);
            // Se realiza una operación simple para validar que la conexión es correcta.
            nuevoDAO.listarTodos();

            this.productoDAO = nuevoDAO;
            lblEstadoConexion.setText("Conectado a " + motor);
            lblEstadoConexion.setForeground(new Color(0, 128, 0));
            habilitarPanelTrabajo(true);
            cargarListado();
        } catch (SQLException ex) {
            lblEstadoConexion.setText("Sin conexión");
            lblEstadoConexion.setForeground(Color.RED);
            habilitarPanelTrabajo(false);
            mostrarError("No fue posible conectar con " + motor + ":\n" + ex.getMessage());
        }
    }

    private void registrar() {
        if (!validarConexion()) return;
        try {
            Producto producto = obtenerProductoDesdeFormulario();
            productoDAO.insertar(producto);
            mostrarInformacion("Producto registrado correctamente en " + motorActual() + ".");
            limpiarFormulario();
            cargarListado();
        } catch (ProductoException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al registrar el producto en la base de datos:\n" + ex.getMessage());
        }
    }

    private void modificar() {
        if (!validarConexion()) return;
        try {
            Producto producto = obtenerProductoDesdeFormulario();
            productoDAO.actualizar(producto);
            mostrarInformacion("Producto actualizado correctamente en " + motorActual() + ".");
            limpiarFormulario();
            cargarListado();
        } catch (ProductoException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al actualizar el producto en la base de datos:\n" + ex.getMessage());
        }
    }

    private void eliminar() {
        if (!validarConexion()) return;
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarError("Debe indicar el código del producto a eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el producto '" + codigo + "'?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) return;

        try {
            productoDAO.eliminar(codigo);
            mostrarInformacion("Producto eliminado correctamente de " + motorActual() + ".");
            limpiarFormulario();
            cargarListado();
        } catch (ProductoException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al eliminar el producto:\n" + ex.getMessage());
        }
    }

    private void buscar() {
        if (!validarConexion()) return;
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarError("Debe indicar el código del producto a buscar.");
            return;
        }
        try {
            Producto producto = productoDAO.buscarPorCodigo(codigo);
            if (producto == null) {
                mostrarInformacion("No se encontró ningún producto con el código '" + codigo + "'.");
            } else {
                cargarProductoEnFormulario(producto);
            }
        } catch (SQLException ex) {
            mostrarError("Error al buscar el producto:\n" + ex.getMessage());
        }
    }

    private void cargarListado() {
        if (productoDAO == null) return;
        try {
            List<Producto> productos = productoDAO.listarTodos();
            modeloTabla.setRowCount(0);
            for (Producto p : productos) {
                modeloTabla.addRow(new Object[]{
                        p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getCantidad()
                });
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar el listado de productos:\n" + ex.getMessage());
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) return;
        txtCodigo.setText(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
        txtDescripcion.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
        txtPrecio.setText(String.valueOf(modeloTabla.getValueAt(fila, 3)));
        txtCantidad.setText(String.valueOf(modeloTabla.getValueAt(fila, 4)));
    }

    private void cargarProductoEnFormulario(Producto producto) {
        txtCodigo.setText(producto.getCodigo());
        txtNombre.setText(producto.getNombre());
        txtDescripcion.setText(producto.getDescripcion());
        txtPrecio.setText(producto.getPrecio().toString());
        txtCantidad.setText(String.valueOf(producto.getCantidad()));
    }

    // ---------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------

    private Producto obtenerProductoDesdeFormulario() throws ProductoException {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();

        ValidadorProducto.validarCodigo(codigo);
        ValidadorProducto.validarNombre(nombre);
        ValidadorProducto.validarDescripcion(descripcion);
        BigDecimal precio = ValidadorProducto.validarYConvertirPrecio(txtPrecio.getText());
        int cantidad = ValidadorProducto.validarYConvertirCantidad(txtCantidad.getText());

        return new Producto(codigo, nombre, descripcion, precio, cantidad);
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtCantidad.setText("");
        tablaProductos.clearSelection();
        txtCodigo.requestFocus();
    }

    private boolean validarConexion() {
        if (productoDAO == null) {
            mostrarError("Debe conectarse a una base de datos antes de continuar.");
            return false;
        }
        return true;
    }

    private String motorActual() {
        return comboMotor.getSelectedItem().toString();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInformacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Confirmación", JOptionPane.INFORMATION_MESSAGE);
    }
}
