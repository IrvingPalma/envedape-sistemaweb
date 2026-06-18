package org.inicio.sistemaweb.models.entities;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public class EspecieVedaDTO {

    private String nombreComun;
    private String urlFoto;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFin;

    public EspecieVedaDTO() {
    }

    public EspecieVedaDTO(String nombreComun, String urlFoto, LocalDate fechaInicio, LocalDate fechaFin) {
        this.nombreComun = nombreComun;
        this.urlFoto = urlFoto;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public String getNombreComun() {
        return nombreComun;
    }

    public void setNombreComun(String nombreComun) {
        this.nombreComun = nombreComun;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }
}
