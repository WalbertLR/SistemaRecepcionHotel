package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Motor de reservas y consulta de disponibilidad por rango de fechas.
 * Evita solapamientos de reservas, aplica tarifa dinámica de fin de semana (+15% viernes/sábado)
 * y sincroniza el estado de las habitaciones cuando la reserva inicia el mismo día.
 *
 * @author Ashley Chalas
 * @version 1.0
 */

public class PanelReservas extends JPanel {

    private JComboBox<ItemCombo> cmbHuesped;
    private JComboBox<ItemHabitacion> cmbHabitacionDisponible;
    private JTextField txtFechaEntrada, txtFechaSalida;
    private JLabel lblResumenCotizacion;
    private JTable tablaReservas;
    private DefaultTableModel modeloReservas;
    private double totalCalculadoActual = 0.0;
    /**
     * Inicializa el formulario de cotización/reserva, el listado histórico y carga los datos iniciales.
     */
    public PanelReservas() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.decode("#F8F9FA"));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        inicializarComponentes();
        cargarDatos();
    }

    private void inicializarComponentes() {
        // --- NORTE: Título ---
        JLabel lblTitulo = new JLabel("Motor de Reservas y Disponibilidad");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // --- OESTE / SUPERIOR: Formulario de Nueva Reserva ---
        JPanel panelFormulario = new JPanel(new GridLayout(0, 1, 8, 8));
        panelFormulario.setPreferredSize(new Dimension(340, 0));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(15, 15, 15, 15)
        ));

        cmbHuesped = new JComboBox<>();
        txtFechaEntrada = new JTextField(LocalDate.now().toString()); // Formato YYYY-MM-DD
        txtFechaSalida = new JTextField(LocalDate.now().plusDays(1).toString());

        JButton btnBuscarDisp = crearBoton("1. Buscar Disponibles", "#0D6EFD");
        btnBuscarDisp.addActionListener(e -> buscarHabitacionesDisponibles());

        cmbHabitacionDisponible = new JComboBox<>();
        cmbHabitacionDisponible.addActionListener(e -> recalcularCotizacion());

        lblResumenCotizacion = new JLabel("<html>Cotización: <b>$0.00</b><br><small>Seleccione fechas y habitación</small></html>");
        lblResumenCotizacion.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnConfirmar = crearBoton("2. Confirmar Reserva", "#198754");
        btnConfirmar.addActionListener(e -> guardarReserva());

        panelFormulario.add(new JLabel("Huésped:"));
        panelFormulario.add(cmbHuesped);
        panelFormulario.add(new JLabel("Fecha Entrada (AAAA-MM-DD):"));
        panelFormulario.add(txtFechaEntrada);
        panelFormulario.add(new JLabel("Fecha Salida (AAAA-MM-DD):"));
        panelFormulario.add(txtFechaSalida);
        panelFormulario.add(btnBuscarDisp);
        panelFormulario.add(new JLabel("Habitaciones Libres en Rango:"));
        panelFormulario.add(cmbHabitacionDisponible);
        panelFormulario.add(lblResumenCotizacion);
        panelFormulario.add(btnConfirmar);

        add(panelFormulario, BorderLayout.WEST);

        // --- CENTRO: Listado de Reservas ---
        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.setOpaque(false);

        modeloReservas = new DefaultTableModel(new String[]{"ID", "Huésped", "Habitación", "Entrada", "Salida", "Total", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaReservas = new JTable(modeloReservas);
        tablaReservas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaReservas.setRowHeight(26);
        tablaReservas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnCancelarReserva = crearBoton("Cancelar Reserva Seleccionada", "#DC3545");
        btnCancelarReserva.addActionListener(e -> cancelarReserva());

        JPanel panelSurTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSurTabla.setOpaque(false);
        panelSurTabla.add(btnCancelarReserva);

        panelCentro.add(new JScrollPane(tablaReservas), BorderLayout.CENTER);
        panelCentro.add(panelSurTabla, BorderLayout.SOUTH);

        add(panelCentro, BorderLayout.CENTER);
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
     * Actualiza el selector de huéspedes, la tabla de reservas y las habitaciones disponibles.
     */
    // Método estándar llamado por FrmPrincipal
    public void cargarDatos() {
        cargarComboHuespedes();
        cargarTablaReservas();
        buscarHabitacionesDisponibles();
    }

    private void cargarComboHuespedes() {
        cmbHuesped.removeAllItems();
        String sql = "SELECT id_huesped, documento, nombre_completo, categoria FROM Huespedes ORDER BY nombre_completo";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String etiqueta = rs.getString("nombre_completo") + " (" + rs.getString("documento") + ") [" + rs.getString("categoria") + "]";
                cmbHuesped.addItem(new ItemCombo(rs.getInt("id_huesped"), etiqueta));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error cargando huéspedes: " + ex.getMessage());
        }
    }
    /**
     * Consulta las habitaciones libres en el rango de fechas indicado, excluyendo aquellas
     * en mantenimiento o con reservas activas/pendientes cruzadas.
     */
    private void buscarHabitacionesDisponibles() {
        cmbHabitacionDisponible.removeAllItems();
        LocalDate entrada, salida;
        try {
            entrada = LocalDate.parse(txtFechaEntrada.getText().trim());
            salida = LocalDate.parse(txtFechaSalida.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Use el formato de fecha AAAA-MM-DD (ej. 2026-12-10).", "Formato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!salida.isAfter(entrada)) {
            JOptionPane.showMessageDialog(this, "La fecha de salida debe ser posterior a la entrada.", "Fechas inválidas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Consulta anti-solapamiento: excluye habitaciones en MANTENIMIENTO o con reservas cruzadas
        String sql = "SELECT id_habitacion, numero, tipo, precio_noche FROM Habitaciones "
                + "WHERE estado <> 'MANTENIMIENTO' AND id_habitacion NOT IN ("
                + "  SELECT id_habitacion FROM Reservas "
                + "  WHERE estado IN ('PENDIENTE', 'ACTIVA') "
                + "  AND (fecha_entrada < ? AND fecha_salida > ?)"
                + ") ORDER BY numero";

        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(salida));
            ps.setDate(2, Date.valueOf(entrada));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cmbHabitacionDisponible.addItem(new ItemHabitacion(
                            rs.getInt("id_habitacion"),
                            rs.getString("numero"),
                            rs.getString("tipo"),
                            rs.getDouble("precio_noche")
                    ));
                }
            }
            recalcularCotizacion();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error buscando disponibilidad: " + ex.getMessage());
        }
    }

    private void recalcularCotizacion() {
        ItemHabitacion hab = (ItemHabitacion) cmbHabitacionDisponible.getSelectedItem();
        if (hab == null) {
            totalCalculadoActual = 0.0;
            lblResumenCotizacion.setText("<html>Cotización: <b>$0.00</b><br><small>Sin habitaciones disponibles</small></html>");
            return;
        }

        try {
            LocalDate entrada = LocalDate.parse(txtFechaEntrada.getText().trim());
            LocalDate salida = LocalDate.parse(txtFechaSalida.getText().trim());
            long noches = ChronoUnit.DAYS.between(entrada, salida);
            if (noches <= 0) {
                return;
            }

            double subtotal = noches * hab.precioNoche;
            String notaTarifa = noches + " noche(s) tarifa estándar";

            // Regla de tarifa dinámica: +15% si entra Viernes o Sábado
            DayOfWeek dia = entrada.getDayOfWeek();
            if (dia == DayOfWeek.FRIDAY || dia == DayOfWeek.SATURDAY) {
                subtotal *= 1.15;
                notaTarifa = noches + " noche(s) + 15% recargo fin de semana";
            }

            totalCalculadoActual = subtotal;
            lblResumenCotizacion.setText(String.format("<html>Total Estimado: <b>$%.2f</b><br><small>%s</small></html>", totalCalculadoActual, notaTarifa));
        } catch (Exception ignored) {
        }
    }
    /**
     * Registra transaccionalmente una nueva reserva en estado {@code PENDIENTE} y marca
     * la habitación como {@code RESERVADA} si la fecha de entrada es hoy.
     */
    private void guardarReserva() {
        ItemCombo huesped = (ItemCombo) cmbHuesped.getSelectedItem();
        ItemHabitacion hab = (ItemHabitacion) cmbHabitacionDisponible.getSelectedItem();

        if (huesped == null || hab == null || totalCalculadoActual <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un huésped y una habitación disponible.", "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate entrada = LocalDate.parse(txtFechaEntrada.getText().trim());
        LocalDate salida = LocalDate.parse(txtFechaSalida.getText().trim());

        String sqlInsert = "INSERT INTO Reservas (id_huesped, id_habitacion, fecha_entrada, fecha_salida, estado, total_hospedaje) VALUES (?, ?, ?, ?, 'PENDIENTE', ?)";
        String sqlUpdateHab = "UPDATE Habitaciones SET estado = 'RESERVADA' WHERE id_habitacion = ? AND estado = 'DISPONIBLE'";

        Connection con = ConexionSQL.getConexion();
        try {
            con.setAutoCommit(false); // Transacción para asegurar ambos cambios
            try (PreparedStatement ps1 = con.prepareStatement(sqlInsert); PreparedStatement ps2 = con.prepareStatement(sqlUpdateHab)) {

                ps1.setInt(1, huesped.id);
                ps1.setInt(2, hab.id);
                ps1.setDate(3, Date.valueOf(entrada));
                ps1.setDate(4, Date.valueOf(salida));
                ps1.setDouble(5, totalCalculadoActual);
                ps1.executeUpdate();

                // Si la reserva inicia hoy, marcamos la habitación como RESERVADA en el Dashboard
                if (entrada.equals(LocalDate.now())) {
                    ps2.setInt(1, hab.id);
                    ps2.executeUpdate();
                }

                con.commit();
                JOptionPane.showMessageDialog(this, "Reserva creada exitosamente.");
                cargarDatos();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar reserva: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * Cambia el estado de una reserva {@code PENDIENTE} a {@code CANCELADA} y libera
     * la habitación asociada si estaba marcada como {@code RESERVADA}.
     */
    private void cancelarReserva() {
        int fila = tablaReservas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reserva de la tabla.");
            return;
        }

        int idReserva = Integer.parseInt(modeloReservas.getValueAt(fila, 0).toString());
        String estadoActual = modeloReservas.getValueAt(fila, 6).toString();
        String numHab = modeloReservas.getValueAt(fila, 2).toString();

        if (!estadoActual.equals("PENDIENTE")) {
            JOptionPane.showMessageDialog(this, "Solo se pueden cancelar reservas en estado PENDIENTE.");
            return;
        }

        String sqlRes = "UPDATE Reservas SET estado = 'CANCELADA' WHERE id_reserva = ?";
        String sqlHab = "UPDATE Habitaciones SET estado = 'DISPONIBLE' WHERE numero = ? AND estado = 'RESERVADA'";

        try (PreparedStatement ps1 = ConexionSQL.getConexion().prepareStatement(sqlRes);
     PreparedStatement ps2 = ConexionSQL.getConexion().prepareStatement(sqlHab)) {
            ps1.setInt(1, idReserva);
            ps1.executeUpdate();

            ps2.setString(1, numHab);
            ps2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Reserva cancelada.");
            cargarDatos();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cancelar: " + ex.getMessage());
        }
    }

    private void cargarTablaReservas() {
        modeloReservas.setRowCount(0);
        String sql = "SELECT r.id_reserva, h.nombre_completo, hab.numero, r.fecha_entrada, r.fecha_salida, r.total_hospedaje, r.estado "
                + "FROM Reservas r "
                + "INNER JOIN Huespedes h ON r.id_huesped = h.id_huesped "
                + "INNER JOIN Habitaciones hab ON r.id_habitacion = hab.id_habitacion "
                + "ORDER BY r.id_reserva DESC";

        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modeloReservas.addRow(new Object[]{
                    rs.getInt("id_reserva"),
                    rs.getString("nombre_completo"),
                    rs.getString("numero"),
                    rs.getDate("fecha_entrada"),
                    rs.getDate("fecha_salida"),
                    String.format("$%.2f", rs.getDouble("total_hospedaje")),
                    rs.getString("estado")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al listar reservas: " + ex.getMessage());
        }
    }

    // Clases auxiliares internas para manejar IDs ocultos en los JComboBox
    private static class ItemCombo {

        int id;
        String texto;

        ItemCombo(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private static class ItemHabitacion {

        int id;
        String numero, tipo;
        double precioNoche;

        ItemHabitacion(int id, String numero, String tipo, double precioNoche) {
            this.id = id;
            this.numero = numero;
            this.tipo = tipo;
            this.precioNoche = precioNoche;
        }

        @Override
        public String toString() {
            return "Hab. " + numero + " - " + tipo + " ($" + precioNoche + "/noche)";
        }
    }
}
