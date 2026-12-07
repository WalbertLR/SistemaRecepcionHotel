package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * Panel principal del modulo de mantenimiento y reparaciones del hotel. Permite
 * registrar fallas, ver el estado de las habitaciones, cerrar reportes e
 * imprimir o copiar una orden de trabajo.
 *
 * @author Luis Vargas
 * @version 1.0
 */
public class PanelMantenimiento extends JPanel {

    // Colores base para mantener una apariencia limpia y uniforme
    private static final Color BG_APP = new Color(244, 246, 249);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(220, 225, 233);
    private static final Color ACCENT = new Color(15, 23, 42);
    private static final Color PRIMARY = new Color(37, 99, 235);

    // Especialidades disponibles al reportar una falla
    private static final String[] AREAS = {
        "Aire Acondicionado", "Electricidad", "Plomeria", "Cerraduras y Puertas", "TV e Internet"
    };

    // Etiquetas de las tarjetas superiores (KPIs)
    private final JLabel lblPend = new JLabel("0");
    private final JLabel lblUrg = new JLabel("0");
    private final JLabel lblMant = new JLabel("0");
    private final JLabel lblResueltos = new JLabel("0");

    // Campos del formulario izquierdo para registrar una falla
    private final JComboBox<ItemHab> cmbHab = new JComboBox<>();
    private final JComboBox<String> cmbArea = new JComboBox<>(AREAS);
    private final JComboBox<String> cmbPrio = new JComboBox<>(new String[]{"MEDIA", "ALTA", "BAJA"});
    private final JTextField txtEncargado = new JTextField(15);
    private final JTextArea txtDesc = new JTextArea(2, 15);
    private final JComboBox<String> cmbZona = new JComboBox<>(new String[]{
        "General", "Bano / Ducha", "Dormitorio", "Balcon / Ventana", "Puerta / Entrada"
    });
    private final JCheckBox chkBloquear = new JCheckBox("Bloquear habitacion si esta libre", true);

    // Panel derecho con el detalle del ticket y opcion de imprimir
    private final JTextArea areaDetalle = new JTextArea();
    private final JButton btnImprimir = new JButton("Imprimir Ticket");
    private String ticketParaImprimir = null;

    // Buscador del historial e informacion de la habitacion seleccionada
    private final JTextField txtBuscar = new JTextField(18);
    private final JLabel lblInfoHab = new JLabel("Selecciona una habitacion.");

    // Modelos y tablas para Pendientes, Historial y estado de Habitaciones
    private final DefaultTableModel modPend = modelo(new String[]{"ID", "Habitacion", "Area", "Prioridad", "Encargado", "Problema", "Fecha"});
    private final DefaultTableModel modHist = modelo(new String[]{"ID", "Habitacion", "Area", "Encargado", "Problema", "Cierre", "Resolucion"});
    private final DefaultTableModel modHab = modelo(new String[]{"Habitacion", "Estado", "Fallas", "Seguimiento"});
    private final JTable tabPend = new JTable(modPend);
    private final JTable tabHist = new JTable(modHist);
    private final JTable tabHab = new JTable(modHab);

    /**
     * Construye el panel con indicadores KPI, formulario de reporte de fallas,
     * pestañas de seguimiento y vista previa imprimible de tickets.
     */
    public PanelMantenimiento() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG_APP);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        // Arma las tres zonas principales del panel: arriba, izquierda y centro/derecha
        add(crearCabecera(), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearCentroYDetalle(), BorderLayout.CENTER);

        // Carga habitaciones y reportes desde la base de datos al iniciar
        cargarDatos();
    }

    // Crea el titulo, el boton Actualizar y las 4 tarjetas de resumen
    private JPanel crearCabecera() {
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        JLabel lblTit = new JLabel("Mantenimiento y Reparaciones");
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTit.setForeground(ACCENT);

        JButton btnRefrescar = new JButton("Actualizar");
        btnRefrescar.addActionListener(e -> cargarDatos());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(lblTit, BorderLayout.WEST);
        bar.add(btnRefrescar, BorderLayout.EAST);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 10, 0));
        kpis.setOpaque(false);
        kpis.add(kpi("Pendientes", lblPend, PRIMARY));
        kpis.add(kpi("Prioridad Alta", lblUrg, new Color(220, 38, 38)));
        kpis.add(kpi("Hab. Mantenimiento", lblMant, new Color(217, 119, 6)));
        kpis.add(kpi("Resueltos", lblResueltos, new Color(22, 163, 74)));

        top.add(bar, BorderLayout.NORTH);
        top.add(kpis, BorderLayout.CENTER);
        return top;
    }

    // Crea el formulario izquierdo para registrar nuevas fallas en una habitacion
    private JPanel crearFormulario() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setPreferredSize(new Dimension(270, 0));
        card.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT), new EmptyBorder(12, 14, 12, 14)));

        JLabel lblSub = new JLabel("Registrar Falla");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSub.setForeground(ACCENT);
        lblSub.setAlignmentX(LEFT_ALIGNMENT);

        lblInfoHab.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfoHab.setAlignmentX(LEFT_ALIGNMENT);
        cmbHab.addActionListener(e -> actualizarInfoHab());

        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        chkBloquear.setOpaque(false);
        chkBloquear.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnGuardar = new JButton("Guardar Reporte");
        btnGuardar.setBackground(PRIMARY);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.setAlignmentX(LEFT_ALIGNMENT);
        btnGuardar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnGuardar.addActionListener(e -> guardar());

        card.add(lblSub);
        card.add(Box.createVerticalStrut(4));
        card.add(lblInfoHab);
        card.add(Box.createVerticalStrut(8));
        campo(card, "Habitacion:", cmbHab);
        campo(card, "Especialidad:", cmbArea);
        campo(card, "Prioridad:", cmbPrio);
        campo(card, "Encargado:", txtEncargado);
        campo(card, "Zona:", cmbZona);
        campo(card, "Descripcion:", new JScrollPane(txtDesc));
        card.add(chkBloquear);
        card.add(Box.createVerticalGlue());
        card.add(btnGuardar);
        return card;
    }

    // Crea las pestanas (Pendientes, Historial, Habitaciones) y el panel lateral de detalle
    private JSplitPane crearCentroYDetalle() {
        JTabbedPane tabs = new JTabbedPane();
        configurarTabla(tabPend, true);
        configurarTabla(tabHist, false);
        tabHab.setRowHeight(26);

        // Al seleccionar una habitacion en la pestana Habitaciones, la elige en el combo
        tabHab.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabHab.getSelectedRow() != -1) {
                seleccionarHabitacionDesdeTabla(tabHab.getSelectedRow());
            }
        });

        // Pestana 1: Reportes pendientes y botones de accion
        JPanel pPend = new JPanel(new BorderLayout(0, 8));
        pPend.setBackground(BG_CARD);
        pPend.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnElim = new JButton("Eliminar");
        btnElim.addActionListener(e -> eliminar());
        JButton btnEnc = new JButton("Encargado");
        btnEnc.addActionListener(e -> cambiarEncargado());
        JButton btnFin = new JButton("Finalizar");
        btnFin.setBackground(new Color(22, 163, 74));
        btnFin.setForeground(Color.WHITE);
        btnFin.addActionListener(e -> finalizar());

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        bot.setOpaque(false);
        bot.add(btnElim);
        bot.add(btnEnc);
        bot.add(btnFin);

        pPend.add(new JScrollPane(tabPend), BorderLayout.CENTER);
        pPend.add(bot, BorderLayout.SOUTH);

        // Pestana 2: Historial de reportes resueltos con buscador
        JPanel pHist = new JPanel(new BorderLayout(0, 8));
        pHist.setBackground(BG_CARD);
        pHist.setBorder(new EmptyBorder(10, 10, 10, 10));

        txtBuscar.addActionListener(e -> buscarEnHistorial());
        JButton btnBusc = new JButton("Buscar");
        btnBusc.addActionListener(e -> buscarEnHistorial());

        JPanel topHist = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        topHist.setOpaque(false);
        topHist.add(txtBuscar);
        topHist.add(btnBusc);

        pHist.add(topHist, BorderLayout.NORTH);
        pHist.add(new JScrollPane(tabHist), BorderLayout.CENTER);

        // Pestana 3: Estado actual de las habitaciones y conteo de fallas
        JPanel pHab = new JPanel(new BorderLayout(0, 8));
        pHab.setBackground(BG_CARD);
        pHab.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblNotaHab = new JLabel("Haz clic en una habitacion para seleccionarla en el formulario.");
        lblNotaHab.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNotaHab.setForeground(new Color(100, 116, 139));

        pHab.add(lblNotaHab, BorderLayout.NORTH);
        pHab.add(new JScrollPane(tabHab), BorderLayout.CENTER);

        tabs.addTab("Pendientes", pPend);
        tabs.addTab("Historial", pHist);
        tabs.addTab("Habitaciones", pHab);

        // Panel lateral derecho para ver el ticket y abrir vista de impresion
        JPanel det = new JPanel(new BorderLayout(0, 8));
        det.setBackground(BG_CARD);
        det.setPreferredSize(new Dimension(245, 0));
        det.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT), new EmptyBorder(10, 12, 10, 12)));

        JLabel lblDet = new JLabel("Detalle del Ticket");
        lblDet.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDet.setForeground(ACCENT);

        areaDetalle.setEditable(false);
        areaDetalle.setLineWrap(true);
        areaDetalle.setWrapStyleWord(true);
        areaDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnImprimir.setEnabled(false);
        btnImprimir.addActionListener(e -> imprimirTicket());

        det.add(lblDet, BorderLayout.NORTH);
        det.add(new JScrollPane(areaDetalle), BorderLayout.CENTER);
        det.add(btnImprimir, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tabs, det);
        split.setResizeWeight(0.75);
        split.setDividerSize(5);
        split.setBorder(null);
        return split;
    }

    // Sincroniza la fila elegida en la tabla de habitaciones con el combo del formulario
    private void seleccionarHabitacionDesdeTabla(int row) {
        String habLabel = String.valueOf(modHab.getValueAt(row, 0));
        for (int i = 0; i < cmbHab.getItemCount(); i++) {
            ItemHab item = cmbHab.getItemAt(i);
            if (("Hab. " + item.num).equals(habLabel)) {
                cmbHab.setSelectedIndex(i);
                areaDetalle.setText("Habitacion: Hab. " + item.num
                        + "\nEstado actual: " + item.estado
                        + "\nTotal de fallas: " + item.fallas
                        + "\nSeguimiento: " + (item.fallas >= 3 ? "Reincidente" : "Normal"));
                ticketParaImprimir = null;
                btnImprimir.setEnabled(false);
                break;
            }
        }
    }

    /**
     * Consulta SQL Server para poblar el selector de habitaciones, las tablas
     * de pendientes, historial resuelto, estado de habitaciones y tarjetas de
     * indicadores KPI.
     */
    // Consulta SQL Server y llena combos, tablas y tarjetas KPI
    public void cargarDatos() {
        cmbHab.removeAllItems();
        modPend.setRowCount(0);
        modHist.setRowCount(0);
        modHab.setRowCount(0);

        int pend = 0, urg = 0, mant = 0, res = 0;

        String sqlHab = "SELECT id_habitacion, numero, estado, "
                + "(SELECT COUNT(*) FROM Reportes r WHERE r.id_habitacion = h.id_habitacion AND r.tipo = 'AVERIA') "
                + "FROM Habitaciones h ORDER BY numero";
        String sqlPend = "SELECT r.id_reporte, h.numero, r.prioridad, r.descripcion, CONVERT(VARCHAR(16), r.fecha_creacion, 120) "
                + "FROM Reportes r JOIN Habitaciones h ON r.id_habitacion = h.id_habitacion WHERE r.estado = 'PENDIENTE' ORDER BY r.id_reporte DESC";
        String sqlHist = "SELECT r.id_reporte, h.numero, r.descripcion, CONVERT(VARCHAR(16), r.fecha_cierre, 120), ISNULL(r.observacion_cierre, '-') "
                + "FROM Reportes r JOIN Habitaciones h ON r.id_habitacion = h.id_habitacion WHERE r.estado = 'RESUELTO' ORDER BY r.fecha_cierre DESC";
        Connection con = ConexionSQL.getConexion();
        try (Statement st = con.createStatement()) {
            // Cargar habitaciones y contar cuantas estan en mantenimiento
            try (ResultSet rs = st.executeQuery(sqlHab)) {
                while (rs.next()) {
                    int id = rs.getInt(1);
                    String num = rs.getString(2);
                    String est = rs.getString(3);
                    int fallas = rs.getInt(4);
                    if ("MANTENIMIENTO".equals(est)) {
                        mant++;
                    }
                    cmbHab.addItem(new ItemHab(id, num, est, fallas));
                    modHab.addRow(new Object[]{
                        "Hab. " + num,
                        est,
                        fallas,
                        fallas >= 3 ? "Reincidente" : "Normal"
                    });
                }
            }
            // Cargar reportes pendientes y contar urgencias (prioridad ALTA)
            try (ResultSet rs = st.executeQuery(sqlPend)) {
                while (rs.next()) {
                    pend++;
                    String prio = rs.getString(3);
                    if ("ALTA".equals(prio)) {
                        urg++;
                    }
                    String[] d = separar(rs.getString(4));
                    modPend.addRow(new Object[]{rs.getInt(1), "Hab. " + rs.getString(2), d[0], prio, d[1], d[2], rs.getString(5)});
                }
            }
            // Cargar historial de reportes resueltos
            try (ResultSet rs = st.executeQuery(sqlHist)) {
                while (rs.next()) {
                    res++;
                    String[] d = separar(rs.getString(3));
                    modHist.addRow(new Object[]{rs.getInt(1), "Hab. " + rs.getString(2), d[0], d[1], d[2], rs.getString(4), rs.getString(5)});
                }
            }

            lblPend.setText(String.valueOf(pend));
            lblUrg.setText(String.valueOf(urg));
            lblMant.setText(String.valueOf(mant));
            lblResueltos.setText(String.valueOf(res));
            ticketParaImprimir = null;
            btnImprimir.setEnabled(false);
            areaDetalle.setText("Selecciona una fila para ver el ticket.");
            actualizarInfoHab();
        } catch (SQLException ex) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // Guarda un nuevo reporte de falla y opcionalmente pasa la habitacion a MANTENIMIENTO
    private void guardar() {
        ItemHab h = (ItemHab) cmbHab.getSelectedItem();
        String desc = limpiar(txtDesc.getText());
        if (h == null || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Elige una habitacion y escribe la falla.");
            return;
        }
        String enc = limpiar(txtEncargado.getText());
        if (enc.isEmpty()) {
            enc = "Sin asignar";
        }
        String zona = cmbZona.getSelectedIndex() == 0 ? "" : " [" + cmbZona.getSelectedItem() + "]";
        String texto = "[" + cmbArea.getSelectedItem() + "|" + enc + "] " + desc + zona;
        boolean bloquear = chkBloquear.isSelected() && !"OCUPADA".equals(h.estado) && !"MANTENIMIENTO".equals(h.estado);
        Connection con = ConexionSQL.getConexion();
        try {
            con.setAutoCommit(false); // Inicia transaccion para guardar reporte y actualizar estado juntos
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO Reportes (id_habitacion, tipo, prioridad, descripcion) VALUES (?, 'AVERIA', ?, ?)")) {
                ps.setInt(1, h.id);
                ps.setString(2, cmbPrio.getSelectedItem().toString());
                ps.setString(3, texto);
                ps.executeUpdate();
            }
            if (bloquear) {
                try (PreparedStatement ps = con.prepareStatement("UPDATE Habitaciones SET estado = 'MANTENIMIENTO' WHERE id_habitacion = ?")) {
                    ps.setInt(1, h.id);
                    ps.executeUpdate();
                }
            }
            con.commit();
            txtDesc.setText("");
            txtEncargado.setText("");
            cmbZona.setSelectedIndex(0);
            cargarDatos();
            JOptionPane.showMessageDialog(this, "Reporte guardado.");
        } catch (SQLException ex) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // Permite reasignar el encargado de un reporte pendiente
    private void cambiarEncargado() {
        int r = tabPend.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un reporte.");
            return;
        }
        int id = (int) modPend.getValueAt(r, 0);
        String actual = modPend.getValueAt(r, 4).toString();
        String nuevo = JOptionPane.showInputDialog(this, "Encargado:", actual.equals("Sin asignar") ? "" : actual);
        if (nuevo == null) {
            return;
        }
        nuevo = limpiar(nuevo);
        if (nuevo.isEmpty()) {
            nuevo = "Sin asignar";
        }
        Connection con = ConexionSQL.getConexion();
        try {
            String descActual = "";
            try (PreparedStatement ps = con.prepareStatement("SELECT descripcion FROM Reportes WHERE id_reporte = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        descActual = rs.getString(1);
                    }
                }
            }
            String[] d = separar(descActual);
            try (PreparedStatement ps = con.prepareStatement("UPDATE Reportes SET descripcion = ? WHERE id_reporte = ?")) {
                ps.setString(1, "[" + d[0] + "|" + nuevo + "] " + d[2]);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
            cargarDatos();
        } catch (SQLException ex) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    /**
     * Marca el ticket seleccionado como {@code RESUELTO} con su observación de
     * cierre y devuelve la habitación a {@code DISPONIBLE} si no tiene otros
     * reportes pendientes.
     */
    // Marca el reporte como RESUELTO y libera la habitacion si ya no tiene mas pendientes
    private void finalizar() {
        int r = tabPend.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un reporte.");
            return;
        }
        int id = (int) modPend.getValueAt(r, 0);

        JTextField txtSol = new JTextField("Reparado");
        JTextField txtRep = new JTextField("Ninguno");
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 3));
        p.add(new JLabel("Solucion:"));
        p.add(txtSol);
        p.add(new JLabel("Repuestos usados:"));
        p.add(txtRep);

        if (JOptionPane.showConfirmDialog(this, p, "Finalizar #" + id, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        String sol = limpiar(txtSol.getText());
        if (sol.isEmpty()) {
            sol = "Reparado";
        }
        String rep = limpiar(txtRep.getText());
        if (rep.isEmpty()) {
            rep = "Ninguno";
        }
        Connection con = ConexionSQL.getConexion();
        try {
            con.setAutoCommit(false);
            int idHab = idHabDeReporte(con, id);
            try (PreparedStatement ps = con.prepareStatement("UPDATE Reportes SET estado = 'RESUELTO', observacion_cierre = ?, fecha_cierre = GETDATE() WHERE id_reporte = ?")) {
                ps.setString(1, sol + " | Repuestos: " + rep);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
            if (idHab > 0) {
                liberarSiLibre(con, idHab);
            }
            con.commit();
            cargarDatos();
        } catch (SQLException ex) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // Elimina un reporte pendiente y revisa si la habitacion puede volver a DISPONIBLE
    private void eliminar() {
        int r = tabPend.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un reporte.");
            return;
        }
        int id = (int) modPend.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(this, "Eliminar reporte #" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = ConexionSQL.getConexion()) {
            con.setAutoCommit(false);
            int idHab = idHabDeReporte(con, id);
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM Reportes WHERE id_reporte = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            if (idHab > 0) {
                liberarSiLibre(con, idHab);
            }
            con.commit();
            cargarDatos();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    // Muestra los datos del ticket seleccionado y prepara el texto para imprimir
    private void mostrarFicha(JTable t, boolean pend) {
        int r = t.getSelectedRow();
        if (r == -1) {
            return;
        }
        DefaultTableModel m = pend ? modPend : modHist;

        String info = "Ticket: #" + m.getValueAt(r, 0)
                + "\nHabitacion: " + m.getValueAt(r, 1)
                + "\nArea: " + m.getValueAt(r, 2)
                + (pend
                        ? "\nPrioridad: " + m.getValueAt(r, 3)
                        + "\nEncargado: " + m.getValueAt(r, 4)
                        + "\nFecha: " + m.getValueAt(r, 6)
                        + "\n\nProblema:\n" + m.getValueAt(r, 5)
                        : "\nEncargado: " + m.getValueAt(r, 3)
                        + "\nCierre: " + m.getValueAt(r, 5)
                        + "\n\nProblema:\n" + m.getValueAt(r, 4)
                        + "\n\nResolucion:\n" + m.getValueAt(r, 6));

        areaDetalle.setText(info);
        ticketParaImprimir = "=== ORDEN DE MANTENIMIENTO ===\n" + info + "\n==============================\nFirma tecnico: _______________";
        btnImprimir.setEnabled(true);
    }

    // Abre un dialogo con la orden de trabajo lista para mandar a imprimir
    private void imprimirTicket() {
        if (ticketParaImprimir == null) {
            return;
        }
        JTextArea hoja = new JTextArea(ticketParaImprimir);
        hoja.setEditable(false);
        hoja.setFont(new Font("Consolas", Font.PLAIN, 12));

        JButton btnPrint = new JButton("Imprimir");
        btnPrint.addActionListener(e -> {
            try {
                hoja.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.add(new JScrollPane(hoja), BorderLayout.CENTER);
        p.add(btnPrint, BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(360, 340));
        JOptionPane.showMessageDialog(this, p, "Ticket de Trabajo", JOptionPane.PLAIN_MESSAGE);
    }

    // Filtra los reportes resueltos segun el texto escrito en el buscador
    private void buscarEnHistorial() {
        String q = txtBuscar.getText().trim().toLowerCase();
        modHist.setRowCount(0);
        String sql = "SELECT r.id_reporte, h.numero, r.descripcion, CONVERT(VARCHAR(16), r.fecha_cierre, 120), ISNULL(r.observacion_cierre, '-') "
                + "FROM Reportes r JOIN Habitaciones h ON r.id_habitacion = h.id_habitacion WHERE r.estado = 'RESUELTO' ORDER BY r.fecha_cierre DESC";
        Connection con = ConexionSQL.getConexion();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String[] d = separar(rs.getString(3));
                Object[] fila = new Object[]{rs.getInt(1), "Hab. " + rs.getString(2), d[0], d[1], d[2], rs.getString(4), rs.getString(5)};
                String textoFila = (fila[0] + " " + fila[1] + " " + fila[2] + " " + fila[3] + " " + fila[4] + " " + fila[6]).toLowerCase();
                if (q.isEmpty() || textoFila.contains(q)) {
                    modHist.addRow(fila);
                }
            }
        } catch (SQLException ex) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // Muestra el estado y si la habitacion es reincidente (3 o mas fallas)
    private void actualizarInfoHab() {
        ItemHab h = (ItemHab) cmbHab.getSelectedItem();
        if (h == null) {
            return;
        }
        lblInfoHab.setText("Hab. " + h.num + " (" + h.estado + ") - Fallas: " + h.fallas);
        lblInfoHab.setForeground(h.fallas >= 3 ? new Color(220, 38, 38) : new Color(100, 116, 139));
    }

    // Evita caracteres separadores que romperian el formato guardado en descripcion
    private String limpiar(String s) {
        return s == null ? "" : s.trim().replace("|", "/").replace("[", "(").replace("]", ")");
    }

    private int idHabDeReporte(Connection con, int idRep) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id_habitacion FROM Reportes WHERE id_reporte = ?")) {
            ps.setInt(1, idRep);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }
    /**
     * Actualiza el estado de una habitación a {@code DISPONIBLE} si se encontraba en
     * {@code MANTENIMIENTO} o {@code LIMPIEZA} y ya no posee tickets pendientes.
     *
     * @param con   Conexión SQL activa dentro de la transacción actual.
     * @param idHab Identificador único de la habitación a verificar.
     * @throws SQLException Si ocurre un error al ejecutar la actualización en la base de datos.
     */

    // Cambia a DISPONIBLE solo si la habitacion estaba en MANTENIMIENTO y no le quedan reportes pendientes
    private void liberarSiLibre(Connection con, int idHab) throws SQLException {
        String sql = "UPDATE Habitaciones SET estado = 'DISPONIBLE' WHERE id_habitacion = ? AND estado IN ('MANTENIMIENTO', 'LIMPIEZA') "
                + "AND NOT EXISTS (SELECT 1 FROM Reportes WHERE id_habitacion = ? AND estado = 'PENDIENTE')";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHab);
            ps.setInt(2, idHab);
            ps.executeUpdate();
        }
    }

    // Extrae [Area|Encargado] y el texto del problema desde la columna descripcion
    private String[] separar(String txt) {
        if (txt != null && txt.startsWith("[") && txt.contains("] ")) {
            int fin = txt.indexOf("] ");
            String[] p = txt.substring(1, fin).split("\\|", 2);
            return new String[]{p[0], p.length > 1 ? p[1] : "Sin asignar", txt.substring(fin + 2)};
        }
        return new String[]{"General", "Sin asignar", txt != null ? txt : ""};
    }

    private JPanel kpi(String titulo, JLabel valor, Color color) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBackground(BG_CARD);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT), new EmptyBorder(8, 12, 8, 12)));

        JPanel barra = new JPanel();
        barra.setBackground(color);
        barra.setPreferredSize(new Dimension(4, 0));

        valor.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valor.setForeground(ACCENT);

        JLabel lblT = new JLabel(titulo);
        lblT.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblT.setForeground(new Color(100, 116, 139));

        JPanel txt = new JPanel(new GridLayout(2, 1));
        txt.setOpaque(false);
        txt.add(lblT);
        txt.add(valor);

        p.add(barra, BorderLayout.WEST);
        p.add(txt, BorderLayout.CENTER);
        return p;
    }

    private void configurarTabla(JTable t, boolean pend) {
        t.setRowHeight(26);
        t.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarFicha(t, pend);
            }
        });
    }

    private void campo(JPanel p, String lbl, JComponent c) {
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(ACCENT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c instanceof JScrollPane ? 55 : 28));
        p.add(l);
        p.add(Box.createVerticalStrut(2));
        p.add(c);
        p.add(Box.createVerticalStrut(7));
    }

    private static DefaultTableModel modelo(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    // Objeto auxiliar para guardar datos de cada habitacion dentro del JComboBox
    private static class ItemHab {

        int id, fallas;
        String num, estado;

        ItemHab(int id, String num, String estado, int fallas) {
            this.id = id;
            this.num = num;
            this.estado = estado;
            this.fallas = fallas;
        }

        @Override
        public String toString() {
            return "Hab. " + num + " (" + estado + ")";
        }
    }
}
