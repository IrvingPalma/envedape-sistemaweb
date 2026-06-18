package org.inicio.sistemaweb.models.entities;

public class InspeccionResponseDTO {
    private Long idInspeccion;
    private Long idPesca;

    // Getters y Setters
    public Long getIdInspeccion() {
        return idInspeccion;
    }

    public void setIdInspeccion(Long idInspeccion) {
        this.idInspeccion = idInspeccion;
    }

    public Long getIdPesca() {
        return idPesca;
    }

    public void setIdPesca(Long idPesca) {
        this.idPesca = idPesca;
    }
}