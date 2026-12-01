/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app.model;
import java.awt.Color;
/**
 *
 * @author walbe
 */
public class Habitacion {
    private int idHabitacion;
    private String numero;
    private int piso;
    private String tipo;
    private double precioNoche;
    private String estado;

    public Habitacion() {}

    public Habitacion(int idHabitacion, String numero, int piso, String tipo, double precioNoche, String estado) {
        this.idHabitacion = idHabitacion;
        this.numero = numero;
        this.piso = piso;
        this.tipo = tipo;
        this.precioNoche = precioNoche;
        this.estado = estado;
    }

    public Color getColorEstado() {
        return switch (estado != null ? estado : "") {
            case "DISPONIBLE" -> new Color(46, 204, 113);     // Verde
            case "OCUPADA" -> new Color(231, 76, 60);         // Rojo
            case "LIMPIEZA" -> new Color(241, 196, 15);       // Amarillo
            case "RESERVADA" -> new Color(52, 152, 219);      // Azul
            case "MANTENIMIENTO" -> new Color(230, 126, 34);  // Naranja
            default -> Color.LIGHT_GRAY;
        };
    }

    @Override
    public String toString() {
        return "Hab. " + numero + " (" + tipo + " - RD$" + precioNoche + ")";
    }

    // Getters y Setters
    public int getIdHabitacion() { return idHabitacion; }
    public void setIdHabitacion(int idHabitacion) { this.idHabitacion = idHabitacion; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public int getPiso() { return piso; }
    public void setPiso(int piso) { this.piso = piso; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getPrecioNoche() { return precioNoche; }
    public void setPrecioNoche(double precioNoche) { this.precioNoche = precioNoche; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    
}
