package com.hotel.app.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla "Acerca de" del Sistema de Gestión Hotelera.
 * Muestra el nombre y la versión del software, una descripción breve de su propósito,
 * un manual de usuario simplificado y la información del equipo que lo desarrolló.
 *
 * @author Camil Santana
 * @version 1.0
 */
public class PanelAcercaDe extends JPanel {

    // ===== Paleta estándar del proyecto =====
    private static final Color FONDO = Color.decode("#F8F9FA");
    private static final Color TEXTO_OSCURO = Color.decode("#212529");
    private static final Color TEXTO_SUAVE = Color.decode("#6C757D");
    private static final Color AZUL_ACCION = Color.decode("#0D6EFD");
    private static final Color BORDE_TARJETA = Color.decode("#DEE2E6");

    // ===== Fuentes estándar =====
    private static final Font F_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font F_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font F_TEXTO = new Font("Segoe UI", Font.PLAIN, 13);

    // ===== Datos del software =====
    private static final String NOMBRE_SOFTWARE = "Sistema de Gestión Hotelera";
    private static final String VERSION = "1.0";

    private JScrollPane scrollContenido;

    /**
     * Construye la pantalla con el encabezado y las secciones informativas:
     * software, descripción, manual de usuario y equipo de desarrollo.
     */
    public PanelAcercaDe() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(FONDO);

        add(crearNorte(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
    }

    /**
     * Método del estándar del proyecto. Esta pantalla no consulta la base de datos;
     * solo regresa el desplazamiento al inicio cada vez que se abre desde el menú.
     */
    public void cargarDatos() {
        SwingUtilities.invokeLater(() -> scrollContenido.getVerticalScrollBar().setValue(0));
    }

    // =====================================================================
    //  CONSTRUCCIÓN DE LA INTERFAZ
    // =====================================================================

    /** Encabezado: título del módulo y nombre/versión del software. */
    private JPanel crearNorte() {
        JPanel norte = new JPanel(new BorderLayout(0, 4));
        norte.setOpaque(false);

        JLabel lblTitulo = new JLabel("Acerca del Sistema");
        lblTitulo.setFont(F_TITULO);
        lblTitulo.setForeground(TEXTO_OSCURO);

        JLabel lblSubtitulo = new JLabel(NOMBRE_SOFTWARE + "  ·  Versión " + VERSION);
        lblSubtitulo.setFont(F_TEXTO);
        lblSubtitulo.setForeground(TEXTO_SUAVE);

        norte.add(lblTitulo, BorderLayout.NORTH);
        norte.add(lblSubtitulo, BorderLayout.SOUTH);
        return norte;
    }

    /** Centro: las secciones apiladas dentro de un panel con desplazamiento. */
    private JScrollPane crearCentro() {
        JPanel contenido = new PanelDesplazable();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(FONDO);

        contenido.add(crearTarjeta("Software", crearSeccionSoftware()));
        contenido.add(Box.createVerticalStrut(15));
        contenido.add(crearTarjeta("Descripción", crearTexto(
                "Aplicación de escritorio que centraliza la operación diaria de la recepción de un hotel: "
              + "monitoreo visual del estado de las habitaciones, registro de huéspedes, reservas sin "
              + "solapamiento de fechas, Check-In y Check-Out con facturación, control de limpieza y "
              + "mantenimiento, administración de habitaciones y usuarios por roles, y reportes de ingresos.")));
        contenido.add(Box.createVerticalStrut(15));
        contenido.add(crearTarjeta("Manual de usuario", crearTexto(
                "1. Inicio de sesión: escriba su usuario y contraseña y presione Ingresar. "
              + "El menú muestra solo las opciones permitidas para su rol (ADMIN, RECEPCION o MANTENIMIENTO).\n\n"
              + "2. Dashboard: vea todas las habitaciones por color (verde disponible, rojo ocupada, azul reservada, "
              + "amarillo limpieza, naranja mantenimiento). Filtre por piso o estado y haga clic en una tarjeta para ver su detalle.\n\n"
              + "3. Huéspedes: busque clientes por cédula o nombre, regístrelos o actualice sus datos y categoría (REGULAR o VIP).\n\n"
              + "4. Reservas: elija las fechas de entrada y salida, busque habitaciones libres, revise la cotización y confirme la reserva.\n\n"
              + "5. Recepción: haga el Check-In de una reserva o de un cliente sin reserva (Walk-In), cargue consumos "
              + "a la habitación y realice el Check-Out para cobrar y generar el recibo.\n\n"
              + "6. Mantenimiento: reporte averías o tareas de limpieza y finalice los tickets para liberar la habitación.\n\n"
              + "7. Administración: cree, modifique, busque o elimine habitaciones y usuarios del sistema.\n\n"
              + "8. Reportes: consulte los ingresos y la ocupación por rango de fechas y exporte el resultado a CSV.\n\n"
              + "9. Cerrar Sesión: vuelve a la pantalla de inicio de sesión.")));
        contenido.add(Box.createVerticalStrut(15));
        contenido.add(crearTarjeta("Equipo de desarrollo", crearTablaEquipo()));

        scrollContenido = new JScrollPane(contenido);
        scrollContenido.setBorder(BorderFactory.createEmptyBorder());
        scrollContenido.getViewport().setBackground(FONDO);
        scrollContenido.getVerticalScrollBar().setUnitIncrement(16);
        return scrollContenido;
    }

    /** Datos técnicos del software en formato etiqueta: valor. */
    private JPanel crearSeccionSoftware() {
        JPanel datos = new JPanel();
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        datos.setOpaque(false);

        datos.add(crearFilaDato("Nombre:", NOMBRE_SOFTWARE));
        datos.add(crearFilaDato("Versión:", VERSION));
        datos.add(crearFilaDato("Tecnologías:", "Java Swing (FlatLaf) · JDBC · Microsoft SQL Server"));
        datos.add(crearFilaDato("Institución:", "Instituto Tecnológico de Las Américas (ITLA)"));
        return datos;
    }

    /** Tabla de solo lectura con los integrantes del equipo, su rol y su matrícula. */
    private JScrollPane crearTablaEquipo() {
        String[] columnas = {"#", "Integrante", "Rol", "Matrícula"};
        Object[][] filas = {
            {1, "Walbert Lorenzo", "Líder del equipo", "2026-1031"},
            {2, "Camil Santana", "Diseñador", "2024-2443"},
            {3, "Juan Naveo", "Analista", "2026-0123"},
            {4, "Ashley Chalas", "Tester", "2026-0038"},
            {5, "Juan De La Cruz", "Project Manager", "2026-1033"},
            {6, "Luis Ernesto Vargas", "Base de datos", "2025-1071"}
        };

        DefaultTableModel modelo = new DefaultTableModel(filas, columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false; // pantalla informativa: no se edita
            }
        };

        JTable tabla = new JTable(modelo);
        tabla.setFont(F_TEXTO);
        tabla.getTableHeader().setFont(F_SUBTITULO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setRowHeight(28);
        tabla.setFocusable(false);
        tabla.setRowSelectionAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(3).setMaxWidth(180);

        JScrollPane scrollTabla = new JScrollPane(tabla);
        int alto = tabla.getRowHeight() * filas.length + 34;
        scrollTabla.setPreferredSize(new Dimension(600, alto));
        scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE_TARJETA));
        return scrollTabla;
    }

    // =====================================================================
    //  UTILIDADES DE DISEÑO
    // =====================================================================

    /** Tarjeta blanca con borde suave, un título de sección y su contenido. */
    private JPanel crearTarjeta(String titulo, Component cuerpo) {
        // La altura máxima sigue a la preferida para que BoxLayout no estire la tarjeta
        JPanel tarjeta = new JPanel(new BorderLayout(0, 10)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }

            @Override
            public Dimension getMinimumSize() {
                // Permite que la tarjeta se ajuste al ancho visible y el texto haga salto de línea
                return new Dimension(0, 0);
            }
        };
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_TARJETA),
                new EmptyBorder(15, 18, 15, 18)));
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(F_SUBTITULO);
        lblTitulo.setForeground(AZUL_ACCION);

        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(cuerpo, BorderLayout.CENTER);
        return tarjeta;
    }

    /** Fila "Etiqueta: valor" para la sección de software. */
    private JPanel crearFilaDato(String etiqueta, String valor) {
        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(3, 0, 3, 0));
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEtiqueta = new JLabel(etiqueta);
        lblEtiqueta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEtiqueta.setForeground(TEXTO_OSCURO);
        lblEtiqueta.setPreferredSize(new Dimension(110, 20));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(F_TEXTO);
        lblValor.setForeground(TEXTO_OSCURO);

        fila.add(lblEtiqueta, BorderLayout.WEST);
        fila.add(lblValor, BorderLayout.CENTER);
        return fila;
    }

    /** Texto de varias líneas, de solo lectura, que se ajusta al ancho de la ventana. */
    private JTextArea crearTexto(String texto) {
        JTextArea area = new JTextArea(texto);
        area.setFont(F_TEXTO);
        area.setForeground(TEXTO_OSCURO);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setMinimumSize(new Dimension(0, 0));
        return area;
    }

    /**
     * Panel que se ajusta al ancho visible del desplazamiento, para que los textos largos
     * hagan salto de línea en vez de crear una barra horizontal.
     */
    private static class PanelDesplazable extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
