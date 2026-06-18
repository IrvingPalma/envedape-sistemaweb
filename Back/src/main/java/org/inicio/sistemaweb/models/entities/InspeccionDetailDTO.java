package org.inicio.sistemaweb.models.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
public class InspeccionDetailDTO {
    private String nombreEmbarcacion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInspeccion;
    private String ubicacion;
    private String estadoVeda;
    private String matricula;
    private int tripulacion;
    private double carga;
    private String celular;
    private String urlFotoEmbarcacion;
    private List<MultaDetailDTO> multas;

    public String getNombreEmbarcacion() {
        return nombreEmbarcacion;
    }

    public void setNombreEmbarcacion(String nombreEmbarcacion) {
        this.nombreEmbarcacion = nombreEmbarcacion;
    }

    public LocalDate getFechaInspeccion() {
        return fechaInspeccion;
    }

    public void setFechaInspeccion(LocalDate fechaInspeccion) {
        this.fechaInspeccion = fechaInspeccion;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getEstadoVeda() {
        return estadoVeda;
    }

    public void setEstadoVeda(String estadoVeda) {
        this.estadoVeda = estadoVeda;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getTripulacion() {
        return tripulacion;
    }

    public void setTripulacion(int tripulacion) {
        this.tripulacion = tripulacion;
    }

    public double getCarga() {
        return carga;
    }

    public void setCarga(double carga) {
        this.carga = carga;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getUrlFotoEmbarcacion() {
        return urlFotoEmbarcacion;
    }

    public void setUrlFotoEmbarcacion(String urlFotoEmbarcacion) {
        this.urlFotoEmbarcacion = urlFotoEmbarcacion;
    }

    public List<MultaDetailDTO> getMultas() {
        return multas;
    }

    public void setMultas(List<MultaDetailDTO> multas) {
        this.multas = multas;
    }
}
