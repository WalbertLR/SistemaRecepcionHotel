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

/**
 * Ventana de inicio de sesión y autenticación de usuarios del Sistema de Gestión Hotelera.
 * Valida las credenciales contra la tabla {@code Usuarios} e inicializa la sesión global.
 *
 * @author Walbert Lorenzo 
 * @version 1.0
 */
public class FrmLogin extends JFrame{
    private JTextField txtUsuario;
    private JPasswordField txtClave;
    /**
     * Construye y configura la interfaz gráfica del formulario de acceso.
     */
    public FrmLogin() {
        setTitle("Acceso al Sistema Hotelero");
        setSize(380, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel lblTitulo = new JLabel("INICIAR SESIÓN", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        txtUsuario = new JTextField();
        txtUsuario.setBorder(BorderFactory.createTitledBorder("Usuario"));

        txtClave = new JPasswordField();
        txtClave.setBorder(BorderFactory.createTitledBorder("Contraseña"));

        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.setBackground(new Color(13, 110, 253));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIngresar.addActionListener(e -> autenticar());

        panel.add(lblTitulo);
        panel.add(txtUsuario);
        panel.add(txtClave);
        panel.add(btnIngresar);
        add(panel);
    }
    /**
     * Consulta las credenciales ingresadas en SQL Server y abre {@link FrmPrincipal}
     * si la autenticación es exitosa, almacenando los datos del empleado en {@link Sesion}.
     */
    private void autenticar() {
        String sql = "SELECT id_usuario, nombre, rol FROM Usuarios WHERE usuario = ? AND clave = ?";
        try (PreparedStatement ps = ConexionSQL.getConexion().prepareStatement(sql)) {
            ps.setString(1, txtUsuario.getText().trim());
            ps.setString(2, new String(txtClave.getPassword()));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Sesion.idUsuario = rs.getInt("id_usuario");
                Sesion.nombre = rs.getString("nombre");
                Sesion.rol = rs.getString("rol");
                new FrmPrincipal().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }
    
}
