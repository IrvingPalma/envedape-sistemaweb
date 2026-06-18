package org.inicio.sistemaweb.models.entities;

import java.util.HashSet;
import java.util.Set;

public class Inspector {
    private Long id_inspector;
    private Long representanteId;
    private String dni;
    private String imageUrl;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String celular;
    private String correo;
    private String contrasena;
    private String codigoRecuperacion; // Añadir este campo
    private int activo;
    private Set<Long> embarcacionesIds = new HashSet<>();

    private Set<Inspeccion> inspecciones = new HashSet<>();

    // Getters y Setters...

    public Long getId_inspector() {
        return id_inspector;
    }

    public void setId_inspector(Long id_inspector) {
        this.id_inspector = id_inspector;
    }

    public String getCodigoRecuperacion() {
        return codigoRecuperacion;
    }

    public void setCodigoRecuperacion(String codigoRecuperacion) {
        this.codigoRecuperacion = codigoRecuperacion;
    }

    public Long getRepresentanteId() {
        return representanteId;
    }

    public void setRepresentanteId(Long representanteId) {
        this.representanteId = representanteId;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public int getActivo() {
        return activo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public Set<Long> getEmbarcacionesIds() {
        return embarcacionesIds;
    }

    public void setEmbarcacionesIds(Set<Long> embarcacionesIds) {
        this.embarcacionesIds = embarcacionesIds;
    }

    public Set<Inspeccion> getInspecciones() {
        return inspecciones;
    }

    public void setInspecciones(Set<Inspeccion> inspecciones) {
        this.inspecciones = inspecciones;
    }
}
