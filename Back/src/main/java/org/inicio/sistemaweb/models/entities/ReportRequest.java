package org.inicio.sistemaweb.models.entities;

public class ReportRequest {
    private String nombreRepresentante;
    private String fechaInicio;
    private String fechaFin;
    private String dniInspector;

    public String getNombreRepresentante() {
        return nombreRepresentante;
    }

    public void setNombreRepresentante(String nombreRepresentante) {
        this.nombreRepresentante = nombreRepresentante;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getDniInspector() {
        return dniInspector;
    }

    public void setDniInspector(String dniInspector) {
        this.dniInspector = dniInspector;
    }
// Getters y setters
}
