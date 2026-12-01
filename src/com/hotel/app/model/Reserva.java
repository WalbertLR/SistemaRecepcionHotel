/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hotel.app.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 *
 * @author walbe
 */
public class Reserva {

    private int idReserva;
    private int idHuesped;
    private int idHabitacion;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private String estado;
    private double totalHospedaje;

    public Reserva() {
    }

    public long getCantidadNoches() {
        if (fechaEntrada == null || fechaSalida == null) {
            return 1;
        }
        long dias = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
        return dias <= 0 ? 1 : dias;
    }

    public double calcularCotizacion(double precioBaseNoche) {
        double subtotal = getCantidadNoches() * precioBaseNoche;
        if (fechaEntrada != null && (fechaEntrada.getDayOfWeek() == DayOfWeek.FRIDAY || fechaEntrada.getDayOfWeek() == DayOfWeek.SATURDAY)) {
            subtotal *= 1.15; // +15% tarifa dinámica fin de semana
        }
        return subtotal;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(int idReserva) {
        this.idReserva = idReserva;
    }

    public int getIdHuesped() {
        return idHuesped;
    }

    public void setIdHuesped(int idHuesped) {
        this.idHuesped = idHuesped;
    }

    public int getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(int idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getTotalHospedaje() {
        return totalHospedaje;
    }

    public void setTotalHospedaje(double totalHospedaje) {
        this.totalHospedaje = totalHospedaje;
    }

}
