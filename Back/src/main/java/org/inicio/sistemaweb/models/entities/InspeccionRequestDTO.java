package org.inicio.sistemaweb.models.entities;

public class InspeccionRequestDTO {
    private Long idEmbarcacion;
    private Long idInspector;
    private String ubicacion;
    private Double pesoPesca;

    // Getters y Setters
    public Long getIdEmbarcacion() {
        return idEmbarcacion;
    }

    public void setIdEmbarcacion(Long idEmbarcacion) {
        this.idEmbarcacion = idEmbarcacion;
    }

    public Long getIdInspector() {
        return idInspector;
    }

    public void setIdInspector(Long idInspector) {
        this.idInspector = idInspector;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Double getPesoPesca() {
        return pesoPesca;
    }

    public void setPesoPesca(Double pesoPesca) {
        this.pesoPesca = pesoPesca;
    }
}