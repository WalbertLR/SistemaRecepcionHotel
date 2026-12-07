/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app.db;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author walbe
 */


public class ConexionSQL {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=HotelDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASS = "LaPasswordSQL"; 
    private static Connection conexion = null;

   public static Connection getConexion() {
    try {
        if (conexion == null || conexion.isClosed()) {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conexion = DriverManager.getConnection(URL, USER, PASS);
        }
    } catch (Exception e) {
        System.out.println("Error de conexión: " + e.getMessage());
    }
    return conexion;
}
}
    

