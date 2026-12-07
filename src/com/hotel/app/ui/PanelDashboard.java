package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import com.hotel.app.model.Habitacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Módulo 2 - Dashboard visual de habitaciones (Integrante 2).
 * Muestra una tarjeta por habitación, pintada según su estado.
 * Estándar del proyecto: JPanel, constructor sin parámetros y cargarDatos().
 * 
 * Panel visual de monitoreo en tiempo real del estado de todas las habitaciones del hotel.
 * Muestra tarjetas codificadas por color según disponibilidad, filtros por piso y estado,
 * leyenda de conteo y detalle emergente de ocupación, reservas o tickets activos.
 *
 * @author Camil Santana
 * @version 1.0
 */
public class PanelDashboard extends JPanel {

    // ===== Paleta estándar del proyecto =====
    private static final Color FONDO = Color.decode("#F8F9FA");
    private static final Color AZUL_ACCION = Color.decode("#0D6EFD");
    private static final Color TEXTO_OSCURO = Color.decode("#212529");
    // Los colores de cada estado vienen del modelo: Habitacion.getColorEstado()

    // ===== Fuentes estándar =====
    private static final Font F_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font F_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font F_TEXTO = new Font("Segoe UI", Font.PLAIN, 13);

    private static final String TODOS = "TODOS";
    private static final String[] ESTADOS = {
        "DISPONIBLE", "OCUPADA", "RESERVADA", "LIMPIEZA", "MANTENIMIENTO"
    };

    // ===== Componentes =====
    private final JComboBox<String> cboPiso = new JComboBox<>();
    private final JComboBox<String> cboEstado = new JComboBox<>();
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JPanel panelTarjetas = new JPanel(new GridLayout(0, 4, 15, 15));
    private final JPanel panelLeyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));

    private boolean cargando = false; // evita que los combos recarguen mientras se llenan
    /**
     * Construye la interfaz del Dashboard con cabecera de filtros, cuadrícula de tarjetas
     * y barra inferior de actualización.
     */
    public PanelDashboard() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(FONDO);

        add(crearNorte(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearSur(), BorderLayout.SOUTH);
        // FrmPrincipal llama a cargarDatos() al abrir el panel
    }
    /**
     * Recarga la lista de pisos disponibles y actualiza las tarjetas de habitaciones
     * y sus contadores de estado desde la base de datos.
     */

    // =====================================================================
    //  MÉTODO PÚBLICO DEL ESTÁNDAR: FrmPrincipal lo llama al abrir el panel
    // =====================================================================
    public void cargarDatos() {
        cargando = true;
        Object pisoElegido = cboPiso.getSelectedItem();
        cargarPisos();
        if (pisoElegido != null) {
            cboPiso.setSelectedItem(pisoElegido);
        }
        cargando = false;
        cargarTarjetas();
    }

    // =====================================================================
    //  CONSTRUCCIÓN DE LA INTERFAZ
    // =====================================================================
    private JPanel crearNorte() {
        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);

        // Izquierda: título del módulo y, debajo, la leyenda de colores
        JPanel izquierda = new JPanel(new BorderLayout(0, 8));
        izquierda.setOpaque(false);

        JLabel lblTitulo = new JLabel("Dashboard de Habitaciones");
        lblTitulo.setFont(F_TITULO);
        lblTitulo.setForeground(TEXTO_OSCURO);
        izquierda.add(lblTitulo, BorderLayout.NORTH);

        panelLeyenda.setOpaque(false);
        izquierda.add(panelLeyenda, BorderLayout.SOUTH);
        norte.add(izquierda, BorderLayout.WEST);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);

        cboEstado.addItem(TODOS);
        for (String estado : ESTADOS) {
            cboEstado.addItem(estado);
        }

        cboPiso.setFont(F_TEXTO);
        cboEstado.setFont(F_TEXTO);
        cboPiso.setPreferredSize(new Dimension(100, 30));
        cboEstado.setPreferredSize(new Dimension(160, 30));

        btnActualizar.setFont(F_SUBTITULO);
        btnActualizar.setBackground(AZUL_ACCION);
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        cboPiso.addActionListener(e -> { if (!cargando) cargarTarjetas(); });
        cboEstado.addActionListener(e -> { if (!cargando) cargarTarjetas(); });
        btnActualizar.addActionListener(e -> cargarDatos());

        // Derecha: barra de filtros
        filtros.add(crearEtiqueta("Piso:"));
        filtros.add(cboPiso);
        filtros.add(crearEtiqueta("Estado:"));
        filtros.add(cboEstado);

        norte.add(filtros, BorderLayout.EAST);
        return norte;
    }

    private JScrollPane crearCentro() {
        panelTarjetas.setBackground(FONDO);

        // Contenedor para que las tarjetas no se estiren cuando hay pocas
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(FONDO);
        contenedor.add(panelTarjetas, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    // Sur: botones de acción del módulo
    private JPanel crearSur() {
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sur.setOpaque(false);
        sur.add(btnActualizar);
        return sur;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(F_TEXTO);
        lbl.setForeground(TEXTO_OSCURO);
        return lbl;
    }

    // =====================================================================
    //  CARGA DE DATOS (SQL)
    // =====================================================================
    private void cargarPisos() {
        cboPiso.removeAllItems();
        cboPiso.addItem(TODOS);

        String sql = "SELECT DISTINCT piso FROM Habitaciones ORDER BY piso";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cboPiso.addItem(String.valueOf(rs.getInt("piso")));
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar los pisos", ex);
        }
    }

    private void cargarTarjetas() {
        StringBuilder sql = new StringBuilder(
            "SELECT id_habitacion, numero, piso, tipo, precio_noche, estado "
          + "FROM Habitaciones WHERE 1=1");
        List<Object> parametros = new ArrayList<>();

        String piso = (String) cboPiso.getSelectedItem();
        if (piso != null && !piso.equals(TODOS)) {
            sql.append(" AND piso = ?");
            parametros.add(Integer.parseInt(piso));
        }
        String estado = (String) cboEstado.getSelectedItem();
        if (estado != null && !estado.equals(TODOS)) {
            sql.append(" AND estado = ?");
            parametros.add(estado);
        }
        sql.append(" ORDER BY piso, numero");

        panelTarjetas.removeAll();
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (String e : ESTADOS) {
            conteo.put(e, 0);
        }

        // Nota: la Connection NO va en el try-with-resources para no cerrar la conexión compartida
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Habitacion hab = new Habitacion(
                            rs.getInt("id_habitacion"),
                            rs.getString("numero"),
                            rs.getInt("piso"),
                            rs.getString("tipo"),
                            rs.getDouble("precio_noche"),
                            rs.getString("estado"));

                    panelTarjetas.add(crearTarjeta(hab));
                    conteo.merge(hab.getEstado(), 1, Integer::sum);
                }
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar las habitaciones", ex);
        }

        if (panelTarjetas.getComponentCount() == 0) {
            JLabel vacio = new JLabel("No hay habitaciones con esos filtros.", SwingConstants.CENTER);
            vacio.setFont(F_TEXTO);
            panelTarjetas.add(vacio);
        }

        actualizarLeyenda(conteo);
        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    // =====================================================================
    //  TARJETAS Y LEYENDA
    // =====================================================================
    private JButton crearTarjeta(Habitacion hab) {
        String html = "<html><center>"
                + "<span style='font-size:16pt'><b>Hab. " + hab.getNumero() + "</b></span><br>"
                + hab.getTipo() + " &middot; Piso " + hab.getPiso() + "<br><br>"
                + "<b>" + hab.getEstado() + "</b>"
                + "</center></html>";

        JButton tarjeta = new JButton(html);
        tarjeta.setFont(F_TEXTO);
        tarjeta.setBackground(hab.getColorEstado());
        // En amarillo el texto blanco no se lee, por eso va oscuro
        tarjeta.setForeground("LIMPIEZA".equals(hab.getEstado()) ? TEXTO_OSCURO : Color.WHITE);
        tarjeta.setFocusPainted(false);
        tarjeta.setPreferredSize(new Dimension(170, 115));
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tarjeta.setToolTipText("Precio por noche: " + formatoPrecio(hab.getPrecioNoche()));

        tarjeta.addActionListener(e -> mostrarDetalle(hab));
        return tarjeta;
    }

    private void actualizarLeyenda(Map<String, Integer> conteo) {
        panelLeyenda.removeAll();
        for (Map.Entry<String, Integer> entry : conteo.entrySet()) {
            JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            item.setOpaque(false);

            JPanel cuadro = new JPanel();
            cuadro.setBackground(colorEstado(entry.getKey()));
            cuadro.setPreferredSize(new Dimension(14, 14));

            JLabel texto = crearEtiqueta(entry.getKey() + " (" + entry.getValue() + ")");

            item.add(cuadro);
            item.add(texto);
            panelLeyenda.add(item);
        }
        panelLeyenda.revalidate();
        panelLeyenda.repaint();
    }

    // Usa el color definido en el modelo Habitacion (mismo color en todo el sistema)
    private Color colorEstado(String estado) {
        Habitacion muestra = new Habitacion();
        muestra.setEstado(estado);
        return muestra.getColorEstado();
    }
    /**
     * Despliega un cuadro de diálogo con información contextual de la habitación seleccionada
     * (huésped hospedado, reserva pendiente, ticket de mantenimiento/limpieza o tarifa).
     *
     * @param hab Objeto {@link Habitacion} correspondiente a la tarjeta presionada.
     */

    // =====================================================================
    //  CLIC EN UNA TARJETA: detalle según el estado
    // =====================================================================
    private void mostrarDetalle(Habitacion hab) {
        int idHabitacion = hab.getIdHabitacion();
        String estado = hab.getEstado();
        String detalle;
        switch (estado) {
            case "OCUPADA":
                detalle = detalleOcupada(idHabitacion);
                break;
            case "RESERVADA":
                detalle = detalleReservada(idHabitacion);
                break;
            case "LIMPIEZA":
            case "MANTENIMIENTO":
                detalle = detalleTicket(idHabitacion);
                break;
            default: // DISPONIBLE
                detalle = "Tipo: " + hab.getTipo()
                        + "\nPrecio por noche: " + formatoPrecio(hab.getPrecioNoche())
                        + "\n\nLista para Check-In o Reserva.";
        }
        JOptionPane.showMessageDialog(this, detalle,
                "Habitación " + hab.getNumero() + " — " + estado,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String detalleOcupada(int idHabitacion) {
        String sql = "SELECT TOP 1 h.nombre_completo, h.documento, h.categoria, "
                   + "r.fecha_entrada, r.fecha_salida "
                   + "FROM Reservas r INNER JOIN Huespedes h ON r.id_huesped = h.id_huesped "
                   + "WHERE r.id_habitacion = ? AND r.estado = 'ACTIVA'";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idHabitacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Huésped: " + rs.getString("nombre_completo")
                         + " (" + rs.getString("categoria") + ")"
                         + "\nDocumento: " + rs.getString("documento")
                         + "\nEntrada: " + rs.getDate("fecha_entrada")
                         + "\nSalida: " + rs.getDate("fecha_salida");
                }
            }
        } catch (SQLException ex) {
            mostrarError("Error al consultar el huésped", ex);
            return "No se pudo consultar el huésped.";
        }
        return "La habitación está OCUPADA pero no tiene una reserva ACTIVA registrada.";
    }

    private String detalleReservada(int idHabitacion) {
        String sql = "SELECT TOP 1 h.nombre_completo, r.fecha_entrada, r.fecha_salida "
                   + "FROM Reservas r INNER JOIN Huespedes h ON r.id_huesped = h.id_huesped "
                   + "WHERE r.id_habitacion = ? AND r.estado = 'PENDIENTE' "
                   + "ORDER BY r.fecha_entrada";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idHabitacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Reservada a: " + rs.getString("nombre_completo")
                         + "\nLlegada: " + rs.getDate("fecha_entrada")
                         + "\nSalida: " + rs.getDate("fecha_salida");
                }
            }
        } catch (SQLException ex) {
            mostrarError("Error al consultar la reserva", ex);
            return "No se pudo consultar la reserva.";
        }
        return "No hay una reserva PENDIENTE registrada para esta habitación.";
    }

    private String detalleTicket(int idHabitacion) {
        String sql = "SELECT TOP 1 tipo, prioridad, descripcion, fecha_creacion "
                   + "FROM Reportes WHERE id_habitacion = ? AND estado = 'PENDIENTE' "
                   + "ORDER BY fecha_creacion DESC";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idHabitacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Ticket: " + rs.getString("tipo")
                         + " (prioridad " + rs.getString("prioridad") + ")"
                         + "\nDescripción: " + rs.getString("descripcion")
                         + "\nCreado: " + rs.getTimestamp("fecha_creacion")
                         + "\n\nSe gestiona en el módulo de Mantenimiento.";
                }
            }
        } catch (SQLException ex) {
            mostrarError("Error al consultar el ticket", ex);
            return "No se pudo consultar el ticket.";
        }
        return "No hay tickets pendientes registrados para esta habitación.";
    }

    // =====================================================================
    //  UTILIDADES
    // =====================================================================
    private String formatoPrecio(double precio) {
        return String.format("RD$ %,.2f", precio);
    }

    private void mostrarError(String mensaje, SQLException ex) {
        JOptionPane.showMessageDialog(this, mensaje + ":\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
