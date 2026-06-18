package org.inicio.sistemaweb.models.entities;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public class EspecieConPeriodoVeda {

    private int id;
    private String nombreComun;
    private String nombreCientifico;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicioVeda;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFinVeda;

    private String ubicacion;
    private String urlFoto;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreComun() {
        return nombreComun;
    }

    public void setNombreComun(String nombreComun) {
        this.nombreComun = nombreComun;
    }

    public String getNombreCientifico() {
        return nombreCientifico;
    }

    public void setNombreCientifico(String nombreCientifico) {
        this.nombreCientifico = nombreCientifico;
    }

    public LocalDate getFechaInicioVeda() {
        return fechaInicioVeda;
    }

    public void setFechaInicioVeda(LocalDate fechaInicioVeda) {
        this.fechaInicioVeda = fechaInicioVeda;
    }

    public LocalDate getFechaFinVeda() {
        return fechaFinVeda;
    }

    public void setFechaFinVeda(LocalDate fechaFinVeda) {
        this.fechaFinVeda = fechaFinVeda;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }
}
