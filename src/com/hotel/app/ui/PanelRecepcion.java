package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.io.FileWriter;

/**
 * Panel principal del módulo de Recepción Operativa.
 *
 * Gestiona el Check-In de reservas existentes, el registro de huéspedes
 * Walk-In, la consulta de estadías activas, los consumos y el Check-Out.
 *
 * La información se administra en HotelDB mediante JDBC y ConexionSQL.
 *
 * Nota: esta clase no crea reservas anticipadas ni permite modificarlas o
 * cancelarlas; trabaja con reservas que ya existen en la base de datos.
 *
 * @author walbe
 */
public class PanelRecepcion extends JPanel {

    // Componentes de la pestaña de Consumos.
    private JTable tablaConsumos;
    private DefaultTableModel modeloConsumos;

    // Componentes de la pestaña de Check-In.
    private JTable tablaReservas;
    private DefaultTableModel modeloReservas;
    private JButton btnActualizar;
    private JButton btnCheckIn;

    // Componentes de la pestaña de Check-Out.
    private JTable tablaCheckOut;
    private DefaultTableModel modeloCheckOut;

    /**
     * Actualiza las tablas del módulo con la información más reciente
     * almacenada en la base de datos.
     */
    public void cargarDatos() {
        if (modeloReservas != null) cargarReservasPendientes();
        if (modeloConsumos != null) cargarEstadiasActivas();
        if (modeloCheckOut != null) cargarCheckOut();
    }

    /**
     * Construye la interfaz principal y agrega las pestañas del módulo.
     */
    public PanelRecepcion() {

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        JLabel lblTitulo = new JLabel("Recepción: Check-In / Check-Out");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        JTabbedPane pestañas = new JTabbedPane();

        pestañas.addTab("Check-In", crearPanelCheckIn());
        pestañas.addTab("Consumos", crearPanelConsumos());
        pestañas.addTab("Check-Out", crearPanelCheckOut());

        add(pestañas, BorderLayout.NORTH);
    }

    // =========================================================
    // CHECK-IN Y REGISTRO WALK-IN
    // =========================================================

    /**
     * Crea la pestaña de Check-In y configura su tabla y botones.
     *
     * @return panel visual de Check-In
     */
    private JPanel crearPanelCheckIn() {
        JButton btnWalkIn = new JButton("Registrar Walk-In");

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        modeloReservas = new DefaultTableModel(
                new String[]{"ID Reserva", "Huésped", "Habitación", "Entrada", "Salida"}, 0
        );

        tablaReservas = new JTable(modeloReservas);

        btnActualizar = new JButton("Actualizar reservas");
        btnCheckIn = new JButton("Confirmar Check-In");

        JPanel botones = new JPanel();
        botones.add(btnActualizar);
        botones.add(btnCheckIn);
        botones.add(btnWalkIn);

        btnWalkIn.addActionListener(e -> registrarWalkIn());
        panel.add(new JScrollPane(tablaReservas), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        btnActualizar.addActionListener(e -> cargarReservasPendientes());

        btnCheckIn.addActionListener(e -> confirmarCheckIn());

        cargarReservasPendientes();

        return panel;
    }

    /**
     * Registra un huésped que llega sin una reserva anticipada.
     * Crea o recupera el huésped, registra una estadía ACTIVA y ocupa
     * la habitación seleccionada dentro de una transacción.
     */
    private void registrarWalkIn() {

        JTextField txtDocumento = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtTelefono = new JTextField();
        JTextField txtCorreo = new JTextField();
        JTextField txtSalida = new JTextField();

        JComboBox<String> cbHabitacion = new JComboBox<>();

        // Consultar habitaciones disponibles
        String sqlHabitaciones = """
        SELECT numero
        FROM Habitaciones
        WHERE estado = 'DISPONIBLE'
        ORDER BY numero
    """;

        // ConexionSQL entrega una conexión compartida; no debe cerrarse
        // mediante try-with-resources en este método.
        try {
            Connection con = ConexionSQL.getConexion();
            try (PreparedStatement ps = con.prepareStatement(sqlHabitaciones);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    cbHabitacion.addItem(rs.getString("numero"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error consultando habitaciones: " + e.getMessage());
            return;
        }

        if (cbHabitacion.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No hay habitaciones disponibles.");
            return;
        }

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Documento:"));
        formulario.add(txtDocumento);

        formulario.add(new JLabel("Nombre completo:"));
        formulario.add(txtNombre);

        formulario.add(new JLabel("Teléfono:"));
        formulario.add(txtTelefono);

        formulario.add(new JLabel("Correo:"));
        formulario.add(txtCorreo);

        formulario.add(new JLabel("Habitación:"));
        formulario.add(cbHabitacion);

        formulario.add(new JLabel("Fecha de salida (AAAA-MM-DD):"));
        formulario.add(txtSalida);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Registro de huésped Walk-In",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        if (txtDocumento.getText().isBlank()
                || txtNombre.getText().isBlank()
                || txtSalida.getText().isBlank()) {

            JOptionPane.showMessageDialog(this,
                    "Documento, nombre y fecha de salida son obligatorios.");
            return;
        }

        // Reutiliza el huésped si su documento ya existe; de lo contrario,
        // lo inserta y luego obtiene su identificador.
        String sqlHuesped = """
        IF NOT EXISTS (
            SELECT 1 FROM Huespedes WHERE documento = ?
        )
        INSERT INTO Huespedes
            (documento, nombre_completo, telefono, correo)
        VALUES (?, ?, ?, ?);

        SELECT id_huesped
        FROM Huespedes
        WHERE documento = ?;
    """;

        // Vuelve a comprobar la disponibilidad antes de registrar la estadía.
        String sqlHabitacion = """
        SELECT id_habitacion
        FROM Habitaciones
        WHERE numero = ? AND estado = 'DISPONIBLE'
    """;

        String sqlReserva = """
        INSERT INTO Reservas
            (id_huesped, id_habitacion, fecha_entrada,
             fecha_salida, estado)
        VALUES (?, ?, CAST(GETDATE() AS DATE), ?, 'ACTIVA')
    """;

        String sqlOcupar = """
        UPDATE Habitaciones
        SET estado = 'OCUPADA'
        WHERE id_habitacion = ? AND estado = 'DISPONIBLE'
    """;

        try {
            Connection con = ConexionSQL.getConexion();

            // Inicia una transacción para evitar registros parciales.
            con.setAutoCommit(false);

            try {
                int idHuesped;

                try (PreparedStatement ps = con.prepareStatement(sqlHuesped)) {

                    ps.setString(1, txtDocumento.getText().trim());
                    ps.setString(2, txtDocumento.getText().trim());
                    ps.setString(3, txtNombre.getText().trim());
                    ps.setString(4, txtTelefono.getText().trim());
                    ps.setString(5, txtCorreo.getText().trim());
                    ps.setString(6, txtDocumento.getText().trim());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No se pudo obtener el huésped.");
                        }

                        idHuesped = rs.getInt("id_huesped");
                    }
                }

                int idHabitacion;

                try (PreparedStatement ps = con.prepareStatement(sqlHabitacion)) {

                    ps.setString(1, (String) cbHabitacion.getSelectedItem());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("La habitación ya no está disponible.");
                        }

                        idHabitacion = rs.getInt("id_habitacion");
                    }
                }

                java.sql.Date fechaSalida
                        = java.sql.Date.valueOf(txtSalida.getText().trim());

                java.sql.Date fechaHoy
                        = new java.sql.Date(System.currentTimeMillis());

                if (!fechaSalida.after(fechaHoy)) {
                    throw new SQLException("La fecha de salida debe ser posterior a hoy.");
                }

                try (PreparedStatement ps = con.prepareStatement(sqlReserva)) {
                    ps.setInt(1, idHuesped);
                    ps.setInt(2, idHabitacion);
                    ps.setDate(3, fechaSalida);

                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlOcupar)) {
                    ps.setInt(1, idHabitacion);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se pudo ocupar la habitación.");
                    }
                }

                con.commit();

                JOptionPane.showMessageDialog(this,
                        "Walk-In registrado correctamente.");

                // El Walk-In queda ACTIVO, por eso se actualizan estas tablas.
                cargarEstadiasActivas();
                cargarCheckOut();

            } catch (Exception e) {
                con.rollback();

                JOptionPane.showMessageDialog(this,
                        "Error registrando Walk-In: " + e.getMessage());

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error de conexión: " + e.getMessage());
        }
    }

    /**
     * Confirma la llegada del huésped de una reserva PENDIENTE.
     * Verifica el estado de la reserva y la disponibilidad de la habitación;
     * después actualiza la habitación a OCUPADA y la reserva a ACTIVA.
     */
    private void confirmarCheckIn() {

        int fila = tablaReservas.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una reserva primero.");
            return;
        }

        int idReserva = (int) modeloReservas.getValueAt(fila, 0);

        // Recupera la habitación vinculada a la reserva seleccionada.
        String sqlHabitacion = """
        SELECT id_habitacion
        FROM Reservas
        WHERE id_reserva = ? AND estado = 'PENDIENTE'
    """;

        String sqlReserva = """
        UPDATE Reservas
        SET estado = 'ACTIVA'
        WHERE id_reserva = ? AND estado = 'PENDIENTE'
    """;

        // Solo permite ocupar habitaciones DISPONIBLES o RESERVADAS.
        String sqlActualizarHabitacion = """
        UPDATE Habitaciones
        SET estado = 'OCUPADA'
        WHERE id_habitacion = ?
          AND estado IN ('DISPONIBLE', 'RESERVADA')
    """;

        try {
            Connection con = ConexionSQL.getConexion();

            con.setAutoCommit(false);

            try {
                int idHabitacion;

                try (PreparedStatement ps = con.prepareStatement(sqlHabitacion)) {
                    ps.setInt(1, idReserva);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("La reserva ya no está pendiente.");
                        }
                        idHabitacion = rs.getInt("id_habitacion");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlActualizarHabitacion)) {
                    ps.setInt(1, idHabitacion);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("La habitación no está disponible.");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlReserva)) {
                    ps.setInt(1, idReserva);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se pudo activar la reserva.");
                    }
                }

                con.commit();

                JOptionPane.showMessageDialog(this,
                        "Check-In realizado correctamente.");

                cargarReservasPendientes();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error en Check-In: " + e.getMessage());
        }
    }

    /**
     * Consulta las reservas PENDIENTES y carga sus datos en la tabla de Check-In.
     */
    private void cargarReservasPendientes() {

        modeloReservas.setRowCount(0);

        String sql = """
        SELECT r.id_reserva, h.nombre_completo, 
               hab.numero, r.fecha_entrada, r.fecha_salida
        FROM Reservas r
        INNER JOIN Huespedes h ON r.id_huesped = h.id_huesped
        INNER JOIN Habitaciones hab ON r.id_habitacion = hab.id_habitacion
        WHERE r.estado = 'PENDIENTE'
        ORDER BY r.fecha_entrada
    """;

        try {
            Connection con = ConexionSQL.getConexion();

            try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    modeloReservas.addRow(new Object[]{
                        rs.getInt("id_reserva"),
                        rs.getString("nombre_completo"),
                        rs.getString("numero"),
                        rs.getDate("fecha_entrada"),
                        rs.getDate("fecha_salida")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar reservas: " + e.getMessage());
        }
    }

    // =========================================================
    // GESTIÓN DE CONSUMOS
    // =========================================================

    /**
     * Construye la pestaña de Consumos y configura sus botones.
     *
     * @return panel visual de Consumos
     */
    private JPanel crearPanelConsumos() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        modeloConsumos = new DefaultTableModel(
                new String[]{"ID Reserva", "Huésped", "Habitación",
                    "Fecha Entrada", "Fecha Salida"}, 0
        );

        tablaConsumos = new JTable(modeloConsumos);

        JButton btnActualizar = new JButton("Actualizar estadías");
        JButton btnRegistrar = new JButton("Registrar consumo");

        JPanel botones = new JPanel();
        botones.add(btnActualizar);
        botones.add(btnRegistrar);

        panel.add(new JScrollPane(tablaConsumos), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        btnActualizar.addActionListener(e -> cargarEstadiasActivas());
        btnRegistrar.addActionListener(e -> registrarConsumo());
        cargarEstadiasActivas();

        return panel;
    }

    /**
     * Registra un producto o servicio consumido durante la estadía seleccionada.
     */
    private void registrarConsumo() {

        int fila = tablaConsumos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una estadía primero.");
            return;
        }

        int idReserva = (int) modeloConsumos.getValueAt(fila, 0);

        JTextField txtDescripcion = new JTextField();
        JTextField txtCantidad = new JTextField("1");
        JTextField txtPrecio = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Descripción:"));
        formulario.add(txtDescripcion);

        formulario.add(new JLabel("Cantidad:"));
        formulario.add(txtCantidad);

        formulario.add(new JLabel("Precio unitario:"));
        formulario.add(txtPrecio);

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Registrar consumo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String descripcion = txtDescripcion.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());

            if (descripcion.isEmpty() || cantidad <= 0 || precio < 0) {
                JOptionPane.showMessageDialog(this,
                        "Verifica los datos del consumo.");
                return;
            }

            String sql = """
            INSERT INTO Consumos
                (id_reserva, descripcion, cantidad, precio_unitario)
            VALUES (?, ?, ?, ?)
        """;

            Connection con = ConexionSQL.getConexion();

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, idReserva);
                ps.setString(2, descripcion);
                ps.setInt(3, cantidad);
                ps.setBigDecimal(4,
                        java.math.BigDecimal.valueOf(precio));

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                    "Consumo registrado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Cantidad y precio deben ser números válidos.");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error registrando consumo: " + e.getMessage());
        }
    }

    /**
     * Consulta las estadías ACTIVA y las muestra para permitir registrar consumos.
     */
    private void cargarEstadiasActivas() {

        modeloConsumos.setRowCount(0);

        String sql = """
        SELECT r.id_reserva, h.nombre_completo,
               hab.numero, r.fecha_entrada, r.fecha_salida
        FROM Reservas r
        INNER JOIN Huespedes h
            ON r.id_huesped = h.id_huesped
        INNER JOIN Habitaciones hab
            ON r.id_habitacion = hab.id_habitacion
        WHERE r.estado = 'ACTIVA'
        ORDER BY hab.numero
    """;

        try {
            Connection con = ConexionSQL.getConexion();

            try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    modeloConsumos.addRow(new Object[]{
                        rs.getInt("id_reserva"),
                        rs.getString("nombre_completo"),
                        rs.getString("numero"),
                        rs.getDate("fecha_entrada"),
                        rs.getDate("fecha_salida")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar estadías: " + e.getMessage());
        }
    }

    // =========================================================
    // CHECK-OUT Y GENERACIÓN DE RECIBOS
    // =========================================================

    /**
     * Construye la pestaña de Check-Out y configura sus acciones.
     *
     * @return panel visual de Check-Out
     */
    private JPanel crearPanelCheckOut() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        modeloCheckOut = new DefaultTableModel(
                new String[]{"ID Reserva", "Huésped", "Habitación",
                    "Entrada", "Salida"}, 0
        );

        tablaCheckOut = new JTable(modeloCheckOut);

        JButton btnActualizar = new JButton("Actualizar estadías");
        JButton btnFinalizar = new JButton("Procesar Check-Out");

        JPanel botones = new JPanel();
        botones.add(btnActualizar);
        botones.add(btnFinalizar);

        panel.add(new JScrollPane(tablaCheckOut), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);

        btnActualizar.addActionListener(e -> cargarCheckOut());
        btnFinalizar.addActionListener(e -> procesarCheckOut());

        cargarCheckOut();

        return panel;
    }

    /**
     * Consulta y muestra las estadías que todavía están ACTIVA.
     */
    private void cargarCheckOut() {

        modeloCheckOut.setRowCount(0);

        String sql = """
        SELECT r.id_reserva, h.nombre_completo,
               hab.numero, r.fecha_entrada, r.fecha_salida
        FROM Reservas r
        INNER JOIN Huespedes h ON r.id_huesped = h.id_huesped
        INNER JOIN Habitaciones hab ON r.id_habitacion = hab.id_habitacion
        WHERE r.estado = 'ACTIVA'
        ORDER BY hab.numero
    """;

        try {
            Connection con = ConexionSQL.getConexion();

            try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    modeloCheckOut.addRow(new Object[]{
                        rs.getInt("id_reserva"),
                        rs.getString("nombre_completo"),
                        rs.getString("numero"),
                        rs.getDate("fecha_entrada"),
                        rs.getDate("fecha_salida")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando estadías: " + e.getMessage());
        }
    }

    /**
     * Procesa la salida del huésped: calcula la cuenta, finaliza la reserva,
     * cambia la habitación a LIMPIEZA y crea el reporte correspondiente.
     */
    private void procesarCheckOut() {

        int fila = tablaCheckOut.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una estadía.");
            return;
        }

        int idReserva = (int) modeloCheckOut.getValueAt(fila, 0);

        // Recupera los datos de la estadía y calcula los consumos acumulados.
        // DATEDIFF calcula los días transcurridos; COALESCE evita un NULL
        // cuando la reserva no tiene consumos.
        String sqlDatos = """
        SELECT r.id_habitacion, r.fecha_entrada,
               hab.precio_noche, h.nombre_completo,
               h.categoria,
               DATEDIFF(DAY, r.fecha_entrada,
                        CAST(GETDATE() AS DATE)) AS noches,
               COALESCE((
                   SELECT SUM(c.cantidad * c.precio_unitario)
                   FROM Consumos c
                   WHERE c.id_reserva = r.id_reserva
               ), 0) AS total_consumos
        FROM Reservas r
        INNER JOIN Huespedes h ON r.id_huesped = h.id_huesped
        INNER JOIN Habitaciones hab
            ON r.id_habitacion = hab.id_habitacion
        WHERE r.id_reserva = ? AND r.estado = 'ACTIVA'
    """;

        String sqlReserva = """
        UPDATE Reservas
        SET estado = 'FINALIZADA', total_hospedaje = ?
        WHERE id_reserva = ? AND estado = 'ACTIVA'
    """;

        String sqlHabitacion = """
        UPDATE Habitaciones
        SET estado = 'LIMPIEZA'
        WHERE id_habitacion = ?
    """;

        String sqlReporte = """
        INSERT INTO Reportes
            (id_habitacion, tipo, prioridad, descripcion)
        VALUES (?, 'LIMPIEZA', 'MEDIA', ?)
    """;

        try {
            Connection con = ConexionSQL.getConexion();
            con.setAutoCommit(false);

            try {
                int idHabitacion;
                int noches;
                double precioNoche;
                double consumos;
                String nombre;
                String categoria;

                try (PreparedStatement ps = con.prepareStatement(sqlDatos)) {

                    ps.setInt(1, idReserva);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "La estadía no existe o ya fue finalizada.");
                        }

                        idHabitacion = rs.getInt("id_habitacion");
                        noches = Math.max(1, rs.getInt("noches"));
                        precioNoche = rs.getDouble("precio_noche");
                        consumos = rs.getDouble("total_consumos");
                        nombre = rs.getString("nombre_completo");
                        categoria = rs.getString("categoria");
                    }
                }

                // Calcula hospedaje, subtotal, descuento VIP y total final.
                double hospedaje = noches * precioNoche;
                double subtotal = hospedaje + consumos;

                double descuento = categoria.equals("VIP")
                        ? subtotal * 0.10 : 0;

                double total = subtotal - descuento;

                int opcion = JOptionPane.showConfirmDialog(
                        this,
                        "Huésped: " + nombre
                        + "\nNoches: " + noches
                        + "\nHospedaje: $" + hospedaje
                        + "\nConsumos: $" + consumos
                        + "\nDescuento VIP: $" + descuento
                        + "\nTOTAL: $" + total
                        + "\n\n¿Confirmar Check-Out?",
                        "Resumen de cuenta",
                        JOptionPane.YES_NO_OPTION
                );

                if (opcion != JOptionPane.YES_OPTION) {
                    con.rollback();
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sqlReserva)) {
                    ps.setBigDecimal(1,
                            java.math.BigDecimal.valueOf(total));
                    ps.setInt(2, idReserva);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se pudo finalizar la reserva.");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlHabitacion)) {
                    ps.setInt(1, idHabitacion);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlReporte)) {
                    ps.setInt(1, idHabitacion);
                    ps.setString(2, "Limpieza después de Check-Out. Reserva: "
                            + idReserva);
                    ps.executeUpdate();
                }

                con.commit();

                generarRecibo(idReserva, nombre, noches,
                        hospedaje, consumos, descuento, total);

                cargarCheckOut();

                JOptionPane.showMessageDialog(this,
                        "Check-Out realizado correctamente.");

            } catch (Exception e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error en Check-Out: " + e.getMessage());
        }
    }

    /**
     * Genera un recibo de Check-Out en un archivo de texto.
     *
     * @param idReserva identificador de la reserva
     * @param nombre nombre del huésped
     * @param noches cantidad de noches cobradas
     * @param hospedaje importe del hospedaje
     * @param consumos importe de los consumos
     * @param descuento descuento aplicado
     * @param total importe final
     */
    private void generarRecibo(int idReserva, String nombre,
            int noches, double hospedaje, double consumos,
            double descuento, double total) {

        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(
                new java.io.File("Recibo_Reserva_" + idReserva + ".txt")
        );

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try (FileWriter archivo = new FileWriter(
                selector.getSelectedFile())) {

            archivo.write("========== HOTEL ==========\n");
            archivo.write("RECIBO DE CHECK-OUT\n\n");
            archivo.write("Reserva: " + idReserva + "\n");
            archivo.write("Huesped: " + nombre + "\n");
            archivo.write("Noches: " + noches + "\n\n");
            archivo.write("Hospedaje: $" + hospedaje + "\n");
            archivo.write("Consumos: $" + consumos + "\n");
            archivo.write("Descuento VIP: $" + descuento + "\n");
            archivo.write("---------------------------\n");
            archivo.write("TOTAL: $" + total + "\n");
            archivo.write("===========================\n");

            JOptionPane.showMessageDialog(this,
                    "Recibo generado correctamente.");

        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error generando recibo: " + e.getMessage());
        }
    }

}
