package org.inicio.sistemaweb.models.entities;

import java.util.HashSet;
import java.util.Set;

public class Pesca {
    private Long id_pesca;
    private double peso;
    private Set<String> fotos= new HashSet<>();
    private boolean veda;
    private int activo;
    private Long inspeccionId;
    private Long multaId;

    // Getters y Setters

    public Long getId_pesca() {
        return id_pesca;
    }

    public void setId_pesca(Long id_pesca) {
        this.id_pesca = id_pesca;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Set<String> getFotos() {
        return fotos;
    }

    public void setFotos(Set<String> fotos) {
        this.fotos = fotos;
    }

    public boolean isVeda() {
        return veda;
    }

    public void setVeda(boolean veda) {
        this.veda = veda;
    }

    public int getActivo() {
        return activo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public Long getInspeccionId() {
        return inspeccionId;
    }

    public void setInspeccionId(Long inspeccionId) {
        this.inspeccionId = inspeccionId;
    }

    public Long getMultaId() {
        return multaId;
    }

    public void setMultaId(Long multaId) {
        this.multaId = multaId;
    }
}
