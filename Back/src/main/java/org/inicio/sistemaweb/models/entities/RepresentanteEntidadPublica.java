package org.inicio.sistemaweb.models.entities;

import java.util.HashSet;
import java.util.Set;

public class RepresentanteEntidadPublica {
    private Long id_representante;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String entidad;
    private String correo;
    private String contrasena;
    private String imageUrl;
    private int activo;
    private Set<Long> embarcacionesIds = new HashSet<>();
    private Set<Long> inspectoresIds = new HashSet<>();

    // Getters y setters
    public Long getId_representante() {
        return id_representante;
    }

    public void setId_representante(Long id_representante) {
        this.id_representante = id_representante;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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

    public Set<Long> getInspectoresIds() {
        return inspectoresIds;
    }

    public void setInspectoresIds(Set<Long> inspectoresIds) {
        this.inspectoresIds = inspectoresIds;
    }
}
