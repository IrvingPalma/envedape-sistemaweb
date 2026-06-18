package org.inicio.sistemaweb.models.entities;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
public class MultaDetailDTO {
    private String nombreEspecie;
    private double peso;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicioVeda;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFinVeda;
    private String urlFotoEvidencia;

    public String getNombreEspecie() {
        return nombreEspecie;
    }

    public void setNombreEspecie(String nombreEspecie) {
        this.nombreEspecie = nombreEspecie;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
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

    public String getUrlFotoEvidencia() {
        return urlFotoEvidencia;
    }

    public void setUrlFotoEvidencia(String urlFotoEvidencia) {
        this.urlFotoEvidencia = urlFotoEvidencia;
    }
}
