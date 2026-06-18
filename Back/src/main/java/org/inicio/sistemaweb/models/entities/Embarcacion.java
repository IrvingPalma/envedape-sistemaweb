package org.inicio.sistemaweb.models.entities;

import java.util.HashSet;
import java.util.Set;

public class Embarcacion {
    private Long id_embarcacion;
    private String matricula;
    private String nombres;
    private String celular;
    private int tripulacion;
    private double carga;
    private int activo;
    private String imageUrl;
    private Long representanteId;
    private Set<Long> inspectoresIds = new HashSet<>();
    private Set<Long> inspeccionesIds = new HashSet<>();
    private Set<Multa> multas = new HashSet<>(); // Añadir relación con multas

    // Getters y setters

    public Long getId_embarcacion() {
        return id_embarcacion;
    }

    public void setId_embarcacion(Long id_embarcacion) {
        this.id_embarcacion = id_embarcacion;
    }

    public Set<Multa> getMultas() {
        return multas;
    }

    public void setMultas(Set<Multa> multas) {
        this.multas = multas;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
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

    public Set<Long> getInspectoresIds() {
        return inspectoresIds;
    }

    public void setInspectoresIds(Set<Long> inspectoresIds) {
        this.inspectoresIds = inspectoresIds;
    }

    public Set<Long> getInspeccionesIds() {
        return inspeccionesIds;
    }

    public void setInspeccionesIds(Set<Long> inspeccionesIds) {
        this.inspeccionesIds = inspeccionesIds;
    }
}
