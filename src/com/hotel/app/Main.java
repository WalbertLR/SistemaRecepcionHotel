/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app;

import com.formdev.flatlaf.FlatLightLaf;
import com.hotel.app.ui.FrmLogin;
import javax.swing.SwingUtilities;

/**
 *
 * @author walbe
 */
public class Main {
    
    public static void main(String[] args) {
        // Activa el tema visual moderno de FlatLaf antes de abrir cualquier ventana
        FlatLightLaf.setup();
        
        // Inicia la interfaz gráfica en el hilo seguro de Swing (EDT)
        SwingUtilities.invokeLater(() -> {
            new FrmLogin().setVisible(true);
        });
    }
    
}
