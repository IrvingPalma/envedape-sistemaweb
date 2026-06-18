package org.inicio.sistemaweb.models.entities;

import java.util.List;

public class InspectorDTO {
    private Long id_inspector;
    private String dni;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String celular;
    private String correo;
    private int activo;
    private String imageUrl;
    private Long representanteId;
    private List<Long> embarcacionesIds;

    // Getters y Setters

    public Long getId_inspector() {
        return id_inspector;
    }

    public void setId_inspector(Long id_inspector) {
        this.id_inspector = id_inspector;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public int getActivo() {
        return activo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getRepresentanteId() {
        return representanteId;
    }

    public void setRepresentanteId(Long representanteId) {
        this.representanteId = representanteId;
    }

    public List<Long> getEmbarcacionesIds() {
        return embarcacionesIds;
    }

    public void setEmbarcacionesIds(List<Long> embarcacionesIds) {
        this.embarcacionesIds = embarcacionesIds;
    }
}
