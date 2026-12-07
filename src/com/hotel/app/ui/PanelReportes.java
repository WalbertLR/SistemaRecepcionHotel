/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app.ui;

import com.hotel.app.db.ConexionSQL;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo de reportes financieros e indicadores operativos del hotel. Calcula
 * ingresos por rango de fechas, porcentaje de ocupación actual, estadías
 * finalizadas y tickets pendientes, permitiendo exportar el detalle facturado a
 * formato CSV.
 *
 * @author Juan Naveo
 * @version 1.0
 */
public class PanelReportes extends JPanel {

    //elementos kpi
    private JLabel lblingresostotales;
    private JLabel lbltasaocupacion;
    private JLabel lblestadiascompletadas;
    private JLabel lblticketspendientes;

    //filtros
    private JTextField txtfechainicio;
    private JTextField txtfechafin;

    //tabla
    private JTable tablahistorial;
    private DefaultTableModel modelotabla;

    //paleta del proyecto
    private final Color clrfondo = new Color(248, 249, 250);
    private final Color clrprimario = new Color(13, 110, 253);
    private final Color clrexito = new Color(25, 135, 84);
    private final Color clralerta = new Color(230, 126, 34);
    private final Color clrinfo = new Color(52, 152, 219);

    /**
     * Inicializa los filtros de fecha, tarjetas KPI y la tabla de historial
     * facturado.
     */
    public PanelReportes() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(clrfondo);

        construirInterfaz();
        cargarDatos();
    }

    private void construirInterfaz() {

        //panel donde se ve titulo, filtros y trajetas kpi
        JPanel panelnorte = new JPanel(new BorderLayout());
        panelnorte.setOpaque(false);

        JPanel barrasuperior = new JPanel(new BorderLayout(15, 0));
        barrasuperior.setOpaque(false);

        JLabel lbltitulo = new JLabel("Reportes e Ingresos");
        lbltitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        barrasuperior.add(lbltitulo, BorderLayout.WEST);

        JPanel panelfiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelfiltros.setOpaque(false);

        LocalDate hoy = LocalDate.now();
        txtfechainicio = new JTextField(hoy.withDayOfMonth(1).toString(), 9);
        txtfechafin = new JTextField(hoy.toString(), 9);
        txtfechainicio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtfechafin.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton filtrar = new JButton("Filtar");
        filtrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filtrar.setBackground(clrprimario);
        filtrar.setForeground(Color.WHITE);
        filtrar.addActionListener(e -> cargarDatos());

        JButton exportar = new JButton("Exportar");
        exportar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportar.setBackground(clrexito);
        exportar.setForeground(Color.WHITE);
        exportar.addActionListener(e -> exportartabla());

        panelfiltros.add(new JLabel("Desde(AAAA-MM-DD):"));
        panelfiltros.add(txtfechainicio);
        panelfiltros.add(new JLabel("Hasta:"));
        panelfiltros.add(txtfechafin);
        panelfiltros.add(filtrar);
        panelfiltros.add(exportar);

        barrasuperior.add(panelfiltros, BorderLayout.EAST);
        panelnorte.add(barrasuperior, BorderLayout.NORTH);

        JPanel panelkpi = new JPanel(new GridLayout(1, 4, 15, 0));
        panelkpi.setOpaque(false);

        lblingresostotales = new JLabel("$0.00");
        lbltasaocupacion = new JLabel("0% (0/0)");
        lblestadiascompletadas = new JLabel("0");
        lblticketspendientes = new JLabel("0");

        panelkpi.add(creartarjetakpi("INGRESOS DEL PERIODO", lblingresostotales, clrexito));
        panelkpi.add(creartarjetakpi("OCUPACION ACTUAL", lbltasaocupacion, clrinfo));
        panelkpi.add(creartarjetakpi("ESTADIAS FINALIZADAS", lblestadiascompletadas, clrprimario));
        panelkpi.add(creartarjetakpi("TICKETS MANTENIMIENTO", lblticketspendientes, clralerta));

        panelnorte.add(panelkpi, BorderLayout.CENTER);
        add(panelnorte, BorderLayout.NORTH);

        String[] columnas = {
            "ID Reserva", "Habitacion", "Tipo", "Huesped", "Categoria",
            "Entrada", "Salida", "Hospedaje ($)", "Consumos ($)", "Total Facturado ($)"
        };

        modelotabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablahistorial = new JTable(modelotabla);
        tablahistorial.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablahistorial.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablahistorial.setRowHeight(26);

        JScrollPane scrolltabla = new JScrollPane(tablahistorial);
        scrolltabla.setBorder(BorderFactory.createTitledBorder("Detalle de Estadias Finalizadas en el Periodo"));
        add(scrolltabla, BorderLayout.CENTER);
    }

    private JPanel creartarjetakpi(String titulo, JLabel lblvalor, Color colorborde) {
        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(colorborde, 2, true),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel lbltit = new JLabel(titulo);
        lbltit.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbltit.setForeground(Color.GRAY);

        lblvalor.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblvalor.setForeground(colorborde);

        card.add(lbltit, BorderLayout.NORTH);
        card.add(lblvalor, BorderLayout.CENTER);
        return card;

    }

    /**
     * Valida el rango de fechas ingresado y actualiza tanto los indicadores KPI
     * como el detalle de estadías finalizadas en el período.
     */
    //metodo cargar y refrescar datos
    public void cargarDatos() {
        String fInicio = txtfechainicio.getText().trim();
        String fFin = txtfechafin.getText().trim();

        try {
            LocalDate.parse(fInicio);
            LocalDate.parse(fFin);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Formato de fecha invalido. Use AAAA-MM-DD (ej. 2026-01-01).",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        cargarkpiactual();
        cargartablaresumenperiodo(fInicio, fFin);
    }

    private void cargarkpiactual() {

        String sqlocupacion = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN estado = 'OCUPADA' THEN 1 ELSE 0 END) AS ocupadas "
                + "FROM Habitaciones";
        String sqltickets = "SELECT COUNT(*) AS pendientes FROM Reportes WHERE estado = 'PENDIENTE'";

        try {
            try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sqlocupacion); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int ocupadas = rs.getInt("ocupadas");
                    double porcentaje = (total > 0) ? (ocupadas * 100.0 / total) : 0.0;
                    lbltasaocupacion.setText(String.format("%.1f%% (%d/%d)", porcentaje, ocupadas, total));
                }
            }

            try (PreparedStatement ps2 = ConexionSQL.getConexion().prepareStatement(sqltickets); ResultSet rs2 = ps2.executeQuery()) {
                if (rs2.next()) {
                    lblticketspendientes.setText(String.valueOf(rs2.getInt("pendientes")));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar indicadores: " + ex.getMessage(),
                    "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargartablaresumenperiodo(String fInicio, String fFin) {
        modelotabla.setRowCount(0);

        String sql = "SELECT r.id_reserva, h.numero, h.tipo, hu.nombre_completo, hu.categoria, "
                + "r.fecha_entrada, r.fecha_salida, r.total_hospedaje, "
                + "ISNULL((SELECT SUM(c.cantidad * c.precio_unitario) FROM Consumos c WHERE c.id_reserva = r.id_reserva), 0) AS total_consumos "
                + "FROM Reservas r "
                + "INNER JOIN Habitaciones h ON r.id_habitacion = h.id_habitacion "
                + "INNER JOIN Huespedes hu ON r.id_huesped = hu.id_huesped "
                + "WHERE r.estado = 'FINALIZADA' AND r.fecha_salida BETWEEN ? AND ? "
                + "ORDER BY r.fecha_salida DESC";

        double sumaingresosperiodo = 0.0;
        int conteoestadias = 0;

        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fInicio));
            ps.setDate(2, Date.valueOf(fFin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double hospedaje = rs.getDouble("total_hospedaje");
                    double consumos = rs.getDouble("total_consumos");
                    double totalFila = hospedaje + consumos;

                    sumaingresosperiodo += totalFila;
                    conteoestadias++;

                    Object[] fila = {
                        rs.getInt("id_reserva"),
                        rs.getString("numero"),
                        rs.getString("tipo"),
                        rs.getString("nombre_completo"),
                        rs.getString("categoria"),
                        rs.getDate("fecha_entrada"),
                        rs.getDate("fecha_salida"),
                        String.format("%.2f", hospedaje),
                        String.format("%.2f", consumos),
                        String.format("%.2f", totalFila)
                    };
                    modelotabla.addRow(fila);
                }
            }

            lblingresostotales.setText(String.format("$%,.2f", sumaingresosperiodo));
            lblestadiascompletadas.setText(String.valueOf(conteoestadias));

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar historial de reportes: " + ex.getMessage(),
                    "Error SQL", JOptionPane.ERROR_MESSAGE);
        }

    }

    /**
     * Exporta el contenido actual de la tabla de estadías finalizadas a un
     * archivo CSV.
     */
    private void exportartabla() {
        if (modelotabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos en la tabla para exportar.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte CSV");
        fileChooser.setSelectedFile(new File("Reporte_Hotel_" + LocalDate.now() + ".csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            try (FileWriter fw = new FileWriter(archivo)) {

                for (int i = 0; i < modelotabla.getColumnCount(); i++) {
                    fw.write(modelotabla.getColumnName(i) + (i < modelotabla.getColumnCount() - 1 ? "," : ""));
                }
                fw.write("\n");

                for (int row = 0; row < modelotabla.getRowCount(); row++) {
                    for (int col = 0; col < modelotabla.getColumnCount(); col++) {
                        String valor = String.valueOf(modelotabla.getValueAt(row, col)).replace(",", ".");
                        fw.write(valor + (col < modelotabla.getColumnCount() - 1 ? "," : ""));
                    }
                    fw.write("\n");
                }

                JOptionPane.showMessageDialog(this, "Reporte exportado exitosamente en:\n" + archivo.getAbsolutePath(), "Exito", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
