/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app.ui;

import com.hotel.app.model.Sesion;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Ventana principal del Sistema de Gestión Hotelera.
 * Administra el menú lateral, el contenedor central con {@link CardLayout} para alternar
 * entre los módulos operativos y el control de permisos según el rol activo en {@link Sesion}.
 *
 * @author Walbert Lorenzo 
 * @version 1.0
 */
public class FrmPrincipal extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelContenido;

    private PanelDashboard panelDashboard;
    private PanelRecepcion panelRecepcion;
    private PanelReservas panelReservas;
    private PanelHuespedes panelHuespedes;
    private PanelMantenimiento panelMantenimiento;
    private PanelHabitaciones panelHabitaciones;
    private PanelReportes panelReportes;
    private PanelAcercaDe panelAcercaDe;
    /**
     * Inicializa la ventana principal, instancia todos los paneles de módulos,
     * aplica restricciones de acceso por rol ({@code ADMIN}, {@code RECEPCION}, {@code MANTENIMIENTO})
     * y carga por defecto el panel Dashboard.
     */
    public FrmPrincipal() {
        setTitle("Sistema de Gestión Hotelera - Usuario: " + Sesion.nombre + " [" + Sesion.rol + "]");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Menú lateral
        JPanel menuLateral = new JPanel();
        menuLateral.setLayout(new GridLayout(10, 1, 5, 8));
        menuLateral.setBackground(new Color(33, 37, 41));
        menuLateral.setBorder(new EmptyBorder(15, 10, 15, 10));
        menuLateral.setPreferredSize(new Dimension(210, 0));

        JLabel lblLogo = new JLabel("HOTEL SYSTEM", SwingConstants.CENTER);
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        menuLateral.add(lblLogo);

        JButton btnDashboard = crearBotonMenu("Dashboard");
        JButton btnRecepcion = crearBotonMenu("Recepción (In/Out)");
        JButton btnReservas = crearBotonMenu("Reservas");
        JButton btnHuespedes = crearBotonMenu("Huéspedes");
        JButton btnMantenimiento = crearBotonMenu("Mantenimiento");
        JButton btnHabitaciones = crearBotonMenu("Administración");
        JButton btnReportes = crearBotonMenu("Reportes");
        JButton btnAcercaDe = crearBotonMenu("Acerca de");
        JButton btnSalir = crearBotonMenu("Cerrar Sesión");

        menuLateral.add(btnDashboard);
        menuLateral.add(btnRecepcion);
        menuLateral.add(btnReservas);
        menuLateral.add(btnHuespedes);
        menuLateral.add(btnMantenimiento);
        menuLateral.add(btnHabitaciones);
        menuLateral.add(btnReportes);
        menuLateral.add(btnAcercaDe);
        menuLateral.add(btnSalir);

        // Control de permisos por rol
        if ("RECEPCION".equals(Sesion.rol)) {
            btnHabitaciones.setEnabled(true);
            btnReportes.setEnabled(false);
        } else if ("MANTENIMIENTO".equals(Sesion.rol)) {
            btnRecepcion.setEnabled(false);
            btnReservas.setEnabled(false);
            btnHuespedes.setEnabled(false);
            btnHabitaciones.setEnabled(false);
            btnReportes.setEnabled(false);
        }

        // Contenedor central con CardLayout
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        panelDashboard = new PanelDashboard();
        panelRecepcion = new PanelRecepcion();
        panelReservas = new PanelReservas();
        panelHuespedes = new PanelHuespedes();
        panelMantenimiento = new PanelMantenimiento();
        panelHabitaciones = new PanelHabitaciones();
        panelReportes = new PanelReportes();
        panelAcercaDe = new PanelAcercaDe();

        panelContenido.add(panelDashboard, "DASHBOARD");
        panelContenido.add(panelRecepcion, "RECEPCION");
        panelContenido.add(panelReservas, "RESERVAS");
        panelContenido.add(panelHuespedes, "HUESPEDES");
        panelContenido.add(panelMantenimiento, "MANTENIMIENTO");
        panelContenido.add(panelHabitaciones, "HABITACIONES");
        panelContenido.add(panelReportes, "REPORTES");
        panelContenido.add(panelAcercaDe, "ACERCA_DE");

        // Eventos de navegación (refrescan datos automáticamente al entrar)
        btnDashboard.addActionListener(e -> { panelDashboard.cargarDatos(); cardLayout.show(panelContenido, "DASHBOARD"); });
        btnRecepcion.addActionListener(e -> { panelRecepcion.cargarDatos(); cardLayout.show(panelContenido, "RECEPCION"); });
        btnReservas.addActionListener(e -> { panelReservas.cargarDatos(); cardLayout.show(panelContenido, "RESERVAS"); });
        btnHuespedes.addActionListener(e -> { panelHuespedes.cargarDatos(); cardLayout.show(panelContenido, "HUESPEDES"); });
        btnMantenimiento.addActionListener(e -> { panelMantenimiento.cargarDatos(); cardLayout.show(panelContenido, "MANTENIMIENTO"); });
        btnHabitaciones.addActionListener(e -> { panelHabitaciones.cargarDatos(); cardLayout.show(panelContenido, "HABITACIONES"); });
        btnReportes.addActionListener(e -> { panelReportes.cargarDatos(); cardLayout.show(panelContenido, "REPORTES"); });
        btnAcercaDe.addActionListener(e -> { panelAcercaDe.cargarDatos(); cardLayout.show(panelContenido, "ACERCA_DE"); });
        btnSalir.addActionListener(e -> { new FrmLogin().setVisible(true); dispose(); });

        add(menuLateral, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);
        panelDashboard.cargarDatos();
    }
    /**
     * Crea un botón estandarizado para la barra de navegación lateral.
     *
     * @param texto Etiqueta visible del botón en el menú.
     * @return Instancia de {@link JButton} con el estilo visual del menú.
     */

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }
    
}
