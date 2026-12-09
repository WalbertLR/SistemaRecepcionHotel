package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Módulo de directorio y gestión de huéspedes del hotel.
 * Permite buscar clientes por documento o nombre, registrar nuevos perfiles,
 * actualizar datos de contacto, clasificar su categoría ({@code REGULAR} o {@code VIP})
 * y eliminar huéspedes que no tengan reservas asociadas.
 *
 * @author Ashley Chalas
 * @version 1.0
 */

public class PanelHuespedes extends JPanel {

    private JTable tablaHuespedes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar, txtDocumento, txtNombre, txtTelefono, txtCorreo;
    private JComboBox<String> cmbCategoria;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private int idHuespedSeleccionado = -1;
    /**
     * Construye el formulario y la tabla del directorio de huéspedes y carga los registros iniciales.
     */
    public PanelHuespedes() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.decode("#F8F9FA"));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        inicializarComponentes();
        cargarDatos();
    }

    private void inicializarComponentes() {
        // --- NORTE: Título y Buscador ---
        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setOpaque(false);

        JLabel lblTitulo = new JLabel("Directorio de Huéspedes");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelNorte.add(lblTitulo, BorderLayout.WEST);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBusqueda.setOpaque(false);
        txtBuscar = new JTextField(18);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBuscar.addActionListener(e -> buscarHuespedes(txtBuscar.getText().trim()));

        panelBusqueda.add(new JLabel("Cédula o Nombre:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelNorte.add(panelBusqueda, BorderLayout.EAST);

        add(panelNorte, BorderLayout.NORTH);

        // --- CENTRO: Tabla de Huéspedes ---
        modeloTabla = new DefaultTableModel(new String[]{"ID", "Documento", "Nombre Completo", "Teléfono", "Correo", "Categoría"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaHuespedes = new JTable(modeloTabla);
        tablaHuespedes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaHuespedes.setRowHeight(26);
        tablaHuespedes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        tablaHuespedes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaHuespedes.getSelectedRow() != -1) {
                cargarFormularioDesdeTabla();
            }
        });

        add(new JScrollPane(tablaHuespedes), BorderLayout.CENTER);

        // --- SUR: Formulario de Registro / Edición ---
        JPanel panelSur = new JPanel(new GridLayout(2, 1, 10, 10));
        panelSur.setOpaque(false);
        panelSur.setBorder(BorderFactory.createTitledBorder("Datos del Huésped"));

        JPanel filaCampos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filaCampos.setOpaque(false);

        txtDocumento = new JTextField(11);
        txtNombre = new JTextField(16);
        txtTelefono = new JTextField(10);
        txtCorreo = new JTextField(14);
        cmbCategoria = new JComboBox<>(new String[]{"REGULAR", "VIP"});

        filaCampos.add(new JLabel("Documento:"));
        filaCampos.add(txtDocumento);
        filaCampos.add(new JLabel("Nombre:"));
        filaCampos.add(txtNombre);
        filaCampos.add(new JLabel("Teléfono:"));
        filaCampos.add(txtTelefono);
        filaCampos.add(new JLabel("Correo:"));
        filaCampos.add(txtCorreo);
        filaCampos.add(new JLabel("Categoría:"));
        filaCampos.add(cmbCategoria);

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        filaBotones.setOpaque(false);

        btnGuardar = crearBoton("Registrar Huésped", "#0D6EFD");
        btnActualizar = crearBoton("Actualizar", "#198754");
        btnEliminar = crearBoton("Eliminar", "#DC3545");
        btnLimpiar = crearBoton("Limpiar", "#6C757D");
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);

        btnGuardar.addActionListener(e -> registrarHuesped());
        btnActualizar.addActionListener(e -> actualizarHuesped());
        btnEliminar.addActionListener(e -> eliminarHuesped());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        filaBotones.add(btnGuardar);
        filaBotones.add(btnActualizar);
        filaBotones.add(btnEliminar);
        filaBotones.add(btnLimpiar);

        panelSur.add(filaCampos);
        panelSur.add(filaBotones);
        add(panelSur, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, String hexColor) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(Color.decode(hexColor));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
    /**
     * Carga la lista completa de huéspedes registrados en la tabla principal.
     */
    // Método estándar llamado por FrmPrincipal al entrar al módulo
    public void cargarDatos() {
        buscarHuespedes("");
    }

    private void buscarHuespedes(String filtro) {
        modeloTabla.setRowCount(0);
        String sql = "SELECT id_huesped, documento, nombre_completo, telefono, correo, categoria " +
                     "FROM Huespedes WHERE documento LIKE ? OR nombre_completo LIKE ? ORDER BY id_huesped DESC";

        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");
            ps.setString(2, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modeloTabla.addRow(new Object[]{
                        rs.getInt("id_huesped"),
                        rs.getString("documento"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("categoria")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar huéspedes: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Inserta un nuevo huésped en la base de datos validando campos obligatorios
     * y controlando duplicados por número de documento.
     */
    private void registrarHuesped() {
        String doc = txtDocumento.getText().trim();
        String nombre = txtNombre.getText().trim();

        if (doc.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Documento y Nombre son obligatorios.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO Huespedes (documento, nombre_completo, telefono, correo, categoria) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setString(1, doc);
            ps.setString(2, nombre);
            ps.setString(3, txtTelefono.getText().trim());
            ps.setString(4, txtCorreo.getText().trim());
            ps.setString(5, cmbCategoria.getSelectedItem().toString());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Huésped registrado correctamente.");
            limpiarFormulario();
            cargarDatos();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627) { // Violación de restricción UNIQUE en SQL Server
                JOptionPane.showMessageDialog(this, "Ya existe un huésped con ese documento de identidad.", "Duplicado", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    /**
     * Actualiza en SQL Server los datos del huésped actualmente seleccionado en la tabla.
     */
    private void actualizarHuesped() {
        if (idHuespedSeleccionado == -1) return;

        String sql = "UPDATE Huespedes SET documento=?, nombre_completo=?, telefono=?, correo=?, categoria=? WHERE id_huesped=?";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setString(1, txtDocumento.getText().trim());
            ps.setString(2, txtNombre.getText().trim());
            ps.setString(3, txtTelefono.getText().trim());
            ps.setString(4, txtCorreo.getText().trim());
            ps.setString(5, cmbCategoria.getSelectedItem().toString());
            ps.setInt(6, idHuespedSeleccionado);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Datos del huésped actualizados.");
            limpiarFormulario();
            cargarDatos();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Elimina el huésped seleccionado después de pedir confirmación.
     * Si el huésped tiene reservas registradas, SQL Server lo impide por la llave foránea
     * y se muestra un aviso en lugar de borrar su historial.
     */
    private void eliminarHuesped() {
        if (idHuespedSeleccionado == -1) return;

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar al huésped \"" + txtNombre.getText().trim() + "\"?\nEsta acción no se puede deshacer.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM Huespedes WHERE id_huesped = ?";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idHuespedSeleccionado);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Huésped eliminado correctamente.");
            limpiarFormulario();
            cargarDatos();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) { // Conflicto con la llave foránea de Reservas
                JOptionPane.showMessageDialog(this,
                        "No se puede eliminar: el huésped tiene reservas registradas en el sistema.",
                        "Huésped con historial", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarFormularioDesdeTabla() {
        int fila = tablaHuespedes.getSelectedRow();
        idHuespedSeleccionado = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        txtDocumento.setText(modeloTabla.getValueAt(fila, 1).toString());
        txtNombre.setText(modeloTabla.getValueAt(fila, 2).toString());
        txtTelefono.setText(modeloTabla.getValueAt(fila, 3) != null ? modeloTabla.getValueAt(fila, 3).toString() : "");
        txtCorreo.setText(modeloTabla.getValueAt(fila, 4) != null ? modeloTabla.getValueAt(fila, 4).toString() : "");
        cmbCategoria.setSelectedItem(modeloTabla.getValueAt(fila, 5).toString());

        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void limpiarFormulario() {
        idHuespedSeleccionado = -1;
        txtDocumento.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        cmbCategoria.setSelectedIndex(0);
        tablaHuespedes.clearSelection();
        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }
}