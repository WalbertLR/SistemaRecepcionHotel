/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import com.hotel.app.model.Sesion;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo administrativo para la gestión del inventario de habitaciones y cuentas de empleados.
 * Incluye búsqueda filtrada, validaciones de formato/rango y control de acceso exclusivo
 * para el rol {@code ADMIN} en la administración de usuarios.
 *
 * @author Walbert Lorenzo 
 * @version 1.0
 */
public class PanelHabitaciones extends JPanel {

    // Componentes Pestaña Habitaciones
    private JTable tablaHabitaciones;
    private DefaultTableModel modeloHabitaciones;
    private JTextField txtNumero, txtPiso, txtPrecio, txtBuscarHab;
    private JComboBox<String> cmbTipo, cmbEstado;
    private int idHabitacionSeleccionada = -1;

    // Componentes Pestaña Usuarios 
    private JTable tablaUsuarios;
    private DefaultTableModel modeloUsuarios;
    private JTextField txtNombreUsuario, txtLoginUsuario, txtBuscarUsr;
    private JPasswordField txtClaveUsuario;
    private JComboBox<String> cmbRolUsuario;
    private int idUsuarioSeleccionado = -1;
    /**
     * Inicializa el panel administrativo con pestañas independientes para el inventario
     * de habitaciones y la gestión de usuarios y roles.
     */
    public PanelHabitaciones() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        JLabel lblTitulo = new JLabel("Administración de Inventario y Personal");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Inventario de Habitaciones", crearPanelHabitaciones());
        tabbedPane.addTab("Usuarios y Roles", crearPanelUsuarios());

        add(tabbedPane, BorderLayout.CENTER);
    }
    
    /**
     * Refresca simultáneamente las tablas de habitaciones y usuarios desde SQL Server.
     */

    public void cargarDatos() {
        cargarHabitaciones();
        cargarUsuarios();
    }

    private JPanel crearPanelHabitaciones() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JPanel botonesBusqueda = new JPanel(new GridLayout(1, 2, 8, 0));
        botonesBusqueda.setBackground(Color.WHITE);

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.setBackground(Color.WHITE);

        modeloHabitaciones = new DefaultTableModel(new String[]{"ID", "Número", "Piso", "Tipo", "Precio/Noche", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaHabitaciones = new JTable(modeloHabitaciones);
        tablaHabitaciones.setRowHeight(26);
        tablaHabitaciones.getSelectionModel().addListSelectionListener(e -> seleccionarHabitacion());
        panel.add(new JScrollPane(tablaHabitaciones), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Datos de la Habitación"));

        txtNumero = new JTextField();
        txtNumero.setBorder(BorderFactory.createTitledBorder("Número (Ej. 104)"));
        txtPiso = new JTextField();
        txtPiso.setBorder(BorderFactory.createTitledBorder("Piso"));
        cmbTipo = new JComboBox<>(new String[]{"SENCILLA", "DOBLE", "SUITE"});
        cmbTipo.setBorder(BorderFactory.createTitledBorder("Tipo"));
        txtPrecio = new JTextField();
        txtPrecio.setBorder(BorderFactory.createTitledBorder("Precio Noche (RD$)"));
        cmbEstado = new JComboBox<>(new String[]{"DISPONIBLE", "OCUPADA", "RESERVADA", "LIMPIEZA", "MANTENIMIENTO"});
        cmbEstado.setBorder(BorderFactory.createTitledBorder("Estado"));
        txtBuscarHab = new JTextField();
        txtBuscarHab.setBorder(BorderFactory.createTitledBorder("Buscar habitación (número, tipo o estado)"));

        JButton btnGuardar = crearBoton("Guardar / Actualizar", new Color(13, 110, 253));
        JButton btnEliminar = crearBoton("Eliminar", new Color(220, 53, 69));
        JButton btnLimpiar = crearBoton("Limpiar Campos", new Color(108, 117, 125));
        JButton btnBuscar = crearBoton("Buscar", new Color(13, 110, 253));
        JButton btnTodos = crearBoton("Ver Todos", new Color(108, 117, 125));

        btnGuardar.addActionListener(e -> guardarHabitacion());
        btnEliminar.addActionListener(e -> eliminarHabitacion());
        btnLimpiar.addActionListener(e -> limpiarFormHabitacion());
        btnBuscar.addActionListener(e -> cargarHabitaciones(txtBuscarHab.getText().trim()));
        txtBuscarHab.addActionListener(e -> cargarHabitaciones(txtBuscarHab.getText().trim()));
        btnTodos.addActionListener(e -> {
            txtBuscarHab.setText("");
            cargarHabitaciones("");
        });
        formPanel.add(txtNumero);
        formPanel.add(txtPiso);
        formPanel.add(cmbTipo);
        formPanel.add(txtPrecio);
        formPanel.add(cmbEstado);
        formPanel.add(btnGuardar);
        formPanel.add(btnEliminar);
        formPanel.add(btnLimpiar);
        formPanel.add(new JLabel());
        formPanel.add(new JLabel());
        botonesBusqueda.add(btnBuscar);
        botonesBusqueda.add(btnTodos);

        panel.add(formPanel, BorderLayout.SOUTH);
        barraBusqueda.add(txtBuscarHab, BorderLayout.CENTER);
        barraBusqueda.add(botonesBusqueda, BorderLayout.EAST);
        panel.add(barraBusqueda, BorderLayout.NORTH);

        ocultarColumnaID(tablaHabitaciones);
        return panel;
    }

    private JPanel crearPanelUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JPanel botonesBusquedaUsr = new JPanel(new GridLayout(1, 2, 8, 0));
        botonesBusquedaUsr.setBackground(Color.WHITE);

        JPanel panelNorte = new JPanel(new BorderLayout(0, 10));
        panelNorte.setBackground(Color.WHITE);

        boolean esAdmin = "ADMIN".equals(Sesion.rol);

        if (!esAdmin) {
            JLabel lblAviso = new JLabel("Modo solo lectura: Únicamente usuarios con rol ADMIN pueden crear, editar o eliminar cuentas.");
            lblAviso.setForeground(new Color(220, 53, 69));
            lblAviso.setFont(new Font("Segoe UI", Font.BOLD, 12));
            panel.add(lblAviso, BorderLayout.NORTH);
        }

        modeloUsuarios = new DefaultTableModel(new String[]{"ID", "Nombre Completo", "Usuario", "Rol"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaUsuarios = new JTable(modeloUsuarios);
        tablaUsuarios.setRowHeight(26);
        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> seleccionarUsuario());
        panel.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        JPanel barraBusquedaUsr = new JPanel(new BorderLayout(10, 0));
        barraBusquedaUsr.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Datos del Empleado"));

        txtNombreUsuario = new JTextField();
        txtNombreUsuario.setBorder(BorderFactory.createTitledBorder("Nombre Completo"));
        txtLoginUsuario = new JTextField();
        txtLoginUsuario.setBorder(BorderFactory.createTitledBorder("Usuario de Acceso"));
        txtClaveUsuario = new JPasswordField();
        txtClaveUsuario.setBorder(BorderFactory.createTitledBorder("Contraseña"));
        txtBuscarUsr = new JTextField();
        txtBuscarUsr.setBorder(BorderFactory.createTitledBorder("Buscar usuario (nombre, usuario de acceso o rol)"));
        cmbRolUsuario = new JComboBox<>(new String[]{"ADMIN", "RECEPCION", "MANTENIMIENTO"});
        cmbRolUsuario.setBorder(BorderFactory.createTitledBorder("Rol en el Sistema"));

        JButton btnGuardar = crearBoton("Guardar / Actualizar", new Color(13, 110, 253));
        JButton btnEliminar = crearBoton("Eliminar", new Color(220, 53, 69));
        JButton btnLimpiar = crearBoton("Limpiar Campos", new Color(108, 117, 125));
        JButton btnBuscarUsr = crearBoton("Buscar", new Color(13, 110, 253));
        JButton btnTodosUsr = crearBoton("Ver Todos", new Color(108, 117, 125));

        btnGuardar.addActionListener(e -> guardarUsuario());
        btnEliminar.addActionListener(e -> eliminarUsuario());
        btnLimpiar.addActionListener(e -> limpiarFormUsuario());
        btnBuscarUsr.addActionListener(e -> cargarUsuarios(txtBuscarUsr.getText().trim()));
        txtBuscarUsr.addActionListener(e -> cargarUsuarios(txtBuscarUsr.getText().trim()));
        btnTodosUsr.addActionListener(e -> {
            txtBuscarUsr.setText("");
            cargarUsuarios("");
        });

        // Deshabilitar controles si el usuario actual no es ADMIN
        txtNombreUsuario.setEnabled(esAdmin);
        txtLoginUsuario.setEnabled(esAdmin);
        txtClaveUsuario.setEnabled(esAdmin);
        cmbRolUsuario.setEnabled(esAdmin);
        btnGuardar.setEnabled(esAdmin);
        btnEliminar.setEnabled(esAdmin);
        btnLimpiar.setEnabled(esAdmin);

        formPanel.add(txtNombreUsuario);
        formPanel.add(txtLoginUsuario);
        formPanel.add(txtClaveUsuario);
        formPanel.add(cmbRolUsuario);
        formPanel.add(btnGuardar);
        formPanel.add(btnEliminar);
        formPanel.add(btnLimpiar);
        formPanel.add(new JLabel());
        botonesBusquedaUsr.add(btnBuscarUsr);
        botonesBusquedaUsr.add(btnTodosUsr);

        barraBusquedaUsr.add(txtBuscarUsr, BorderLayout.CENTER);
        barraBusquedaUsr.add(botonesBusquedaUsr, BorderLayout.EAST);
        panelNorte.add(barraBusquedaUsr, BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.SOUTH);
        panel.add(panelNorte, BorderLayout.NORTH);

        ocultarColumnaID(tablaUsuarios);
        return panel;
    }

    private void cargarHabitaciones() {
        cargarHabitaciones("");
    }

    private void cargarHabitaciones(String filtro) {
        modeloHabitaciones.setRowCount(0);
        boolean tieneFiltro = !filtro.isEmpty();
        String sql = tieneFiltro
                ? "SELECT id_habitacion, numero, piso, tipo, precio_noche, estado FROM Habitaciones "
                + "WHERE numero LIKE ? OR tipo LIKE ? OR estado LIKE ? ORDER BY numero ASC"
                : "SELECT id_habitacion, numero, piso, tipo, precio_noche, estado FROM Habitaciones ORDER BY numero ASC";

        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            if (tieneFiltro) {
                String patron = "%" + filtro + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modeloHabitaciones.addRow(new Object[]{
                        rs.getInt("id_habitacion"),
                        rs.getString("numero"),
                        rs.getInt("piso"),
                        rs.getString("tipo"),
                        rs.getDouble("precio_noche"),
                        rs.getString("estado")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al buscar habitaciones: " + ex.getMessage());
        }
    }

    private void seleccionarHabitacion() {
        int fila = tablaHabitaciones.getSelectedRow();
        if (fila >= 0) {
            idHabitacionSeleccionada = (int) modeloHabitaciones.getValueAt(fila, 0);
            txtNumero.setText(modeloHabitaciones.getValueAt(fila, 1).toString());
            txtPiso.setText(modeloHabitaciones.getValueAt(fila, 2).toString());
            cmbTipo.setSelectedItem(modeloHabitaciones.getValueAt(fila, 3).toString());
            txtPrecio.setText(modeloHabitaciones.getValueAt(fila, 4).toString());
            cmbEstado.setSelectedItem(modeloHabitaciones.getValueAt(fila, 5).toString());
        }
    }
    
    /**
     * Valida los datos del formulario y registra una nueva habitación o actualiza
     * una existente en la tabla {@code Habitaciones}.
     */

    private void guardarHabitacion() {
        if (txtNumero.getText().trim().isEmpty() || txtPiso.getText().trim().isEmpty() || txtPrecio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos de la habitación.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String numero = txtNumero.getText().trim();
            int piso = Integer.parseInt(txtPiso.getText().trim());
            String tipo = cmbTipo.getSelectedItem().toString();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            String estado = cmbEstado.getSelectedItem().toString();

            // 1. Validar formato del número de habitación (Ej: 101, A101, AB102, 102B, 205BC)
            if (!numero.matches("^([A-Z]{1,2}[1-9][0-9]{1,3}|[1-9][0-9]{1,3}[A-Z]{0,2})$")) {
                JOptionPane.showMessageDialog(this,
                        "Número de habitación inválido.\n"
                        + "• No se permiten signos negativos ni símbolos.\n"
                        + "• Debe tener de 2 a 4 dígitos (sin empezar en 0).\n"
                        + "• Máximo 2 letras adelante o atrás (Ej: 101, A101, 102B).",
                        "Formato inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 2. Validar rango razonable de pisos (1 a 50)
            if (piso < 1 || piso > 50) {
                JOptionPane.showMessageDialog(this,
                        "El piso debe estar entre 1 y 50.",
                        "Piso fuera de rango", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 3. Validar rango razonable de precio (RD$ 100 a RD$ 500,000)
            if (precio < 100 || precio > 500000) {
                JOptionPane.showMessageDialog(this,
                        "El precio por noche debe estar entre RD$ 100 y RD$ 500,000.",
                        "Precio fuera de rango", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (idHabitacionSeleccionada == -1) {
                String sql = "INSERT INTO Habitaciones (numero, piso, tipo, precio_noche, estado) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
                    ps.setString(1, numero);
                    ps.setInt(2, piso);
                    ps.setString(3, tipo);
                    ps.setDouble(4, precio);
                    ps.setString(5, estado);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Habitación registrada.");
                }
            } else {
                String sql = "UPDATE Habitaciones SET numero = ?, piso = ?, tipo = ?, precio_noche = ?, estado = ? WHERE id_habitacion = ?";
                try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
                    ps.setString(1, numero);
                    ps.setInt(2, piso);
                    ps.setString(3, tipo);
                    ps.setDouble(4, precio);
                    ps.setString(5, estado);
                    ps.setInt(6, idHabitacionSeleccionada);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Habitación actualizada.");
                }
            }
            limpiarFormHabitacion();
            cargarHabitaciones();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Piso y Precio deben ser números válidos.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                JOptionPane.showMessageDialog(this,
                        "Ya existe una habitación registrada con el número '" + txtNumero.getText().trim().toUpperCase() + "'.",
                        "Habitación duplicada", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ocurrió un error al guardar la habitación: " + ex.getMessage(),
                        "Error de base de datos", JOptionPane.ERROR_MESSAGE);
            }
        }

    }

    private void eliminarHabitacion() {
        if (idHabitacionSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una habitación de la tabla.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar esta habitación?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement("DELETE FROM Habitaciones WHERE id_habitacion = ?")) {
                ps.setInt(1, idHabitacionSeleccionada);
                ps.executeUpdate();
                limpiarFormHabitacion();
                cargarHabitaciones();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "No se puede eliminar porque tiene reservas o reportes asociados.");
            }
        }
    }

    private void limpiarFormHabitacion() {
        idHabitacionSeleccionada = -1;
        txtNumero.setText("");
        txtPiso.setText("");
        txtPrecio.setText("");
        cmbTipo.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        tablaHabitaciones.clearSelection();
    }

    private void cargarUsuarios() {
        cargarUsuarios("");
    }

    private void cargarUsuarios(String filtro) {
        modeloUsuarios.setRowCount(0);
        boolean tieneFiltro = !filtro.isEmpty();
        String sql = tieneFiltro
                ? "SELECT id_usuario, nombre, usuario, rol FROM Usuarios "
                + "WHERE nombre LIKE ? OR usuario LIKE ? OR rol LIKE ? ORDER BY id_usuario ASC"
                : "SELECT id_usuario, nombre, usuario, rol FROM Usuarios ORDER BY id_usuario ASC";

        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            if (tieneFiltro) {
                String patron = "%" + filtro + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modeloUsuarios.addRow(new Object[]{
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getString("rol")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al buscar usuarios: " + ex.getMessage());
        }
    }

    private void seleccionarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila >= 0) {
            idUsuarioSeleccionado = (int) modeloUsuarios.getValueAt(fila, 0);
            txtNombreUsuario.setText(modeloUsuarios.getValueAt(fila, 1).toString());
            txtLoginUsuario.setText(modeloUsuarios.getValueAt(fila, 2).toString());
            cmbRolUsuario.setSelectedItem(modeloUsuarios.getValueAt(fila, 3).toString());
            txtClaveUsuario.setText("");
        }
    }
    
    /**
     * Crea un nuevo empleado o actualiza sus datos y rol en la tabla {@code Usuarios},
     * conservando la contraseña previa si el campo clave se deja vacío al editar.
     */

    private void guardarUsuario() {
        String nombre = txtNombreUsuario.getText().trim();
        String usuario = txtLoginUsuario.getText().trim();
        String clave = new String(txtClaveUsuario.getPassword()).trim();
        String rol = cmbRolUsuario.getSelectedItem().toString();

        if (nombre.isEmpty() || usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y Usuario son obligatorios.");
            return;
        }

        try {
            if (idUsuarioSeleccionado == -1) {
                if (clave.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Debe asignar una contraseña al nuevo usuario.");
                    return;
                }
                String sql = "INSERT INTO Usuarios (nombre, usuario, clave, rol) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
                    ps.setString(1, nombre);
                    ps.setString(2, usuario);
                    ps.setString(3, clave);
                    ps.setString(4, rol);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Usuario creado.");
                }
            } else {
                // Si deja la clave vacía al editar, conserva la contraseña actual en BD
                if (clave.isEmpty()) {
                    String sql = "UPDATE Usuarios SET nombre = ?, usuario = ?, rol = ? WHERE id_usuario = ?";
                    try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
                        ps.setString(1, nombre);
                        ps.setString(2, usuario);
                        ps.setString(3, rol);
                        ps.setInt(4, idUsuarioSeleccionado);
                        ps.executeUpdate();
                    }
                } else {
                    String sql = "UPDATE Usuarios SET nombre = ?, usuario = ?, clave = ?, rol = ? WHERE id_usuario = ?";
                    try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
                        ps.setString(1, nombre);
                        ps.setString(2, usuario);
                        ps.setString(3, clave);
                        ps.setString(4, rol);
                        ps.setInt(5, idUsuarioSeleccionado);
                        ps.executeUpdate();
                    }
                }
                JOptionPane.showMessageDialog(this, "Usuario actualizado.");
            }
            limpiarFormUsuario();
            cargarUsuarios();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                JOptionPane.showMessageDialog(this,
                        "El nombre de usuario '" + txtLoginUsuario.getText().trim() + "' ya está en uso. Elija otro.",
                        "Usuario duplicado", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ocurrió un error al guardar el usuario: " + ex.getMessage(),
                        "Error de base de datos", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminarUsuario() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.");
            return;
        }
        if (idUsuarioSeleccionado == Sesion.idUsuario) {
            JOptionPane.showMessageDialog(this, "No puede eliminar su propio usuario mientras tiene la sesión abierta.", "Acción bloqueada", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar este usuario?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement("DELETE FROM Usuarios WHERE id_usuario = ?")) {
                ps.setInt(1, idUsuarioSeleccionado);
                ps.executeUpdate();
                limpiarFormUsuario();
                cargarUsuarios();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar usuario: " + ex.getMessage());
            }
        }
    }

    private void limpiarFormUsuario() {
        idUsuarioSeleccionado = -1;
        txtNombreUsuario.setText("");
        txtLoginUsuario.setText("");
        txtClaveUsuario.setText("");
        cmbRolUsuario.setSelectedIndex(0);
        tablaUsuarios.clearSelection();
    }

    private JButton crearBoton(String texto, Color colorFondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(colorFondo);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }

    private void ocultarColumnaID(JTable tabla) {
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);
        tabla.getColumnModel().getColumn(0).setWidth(0);
    }

}
