package org.inicio.sistemaweb.models.entities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class Inspeccion {
    private Long id_inspeccion;
    private LocalDate fecha;
    private LocalTime hora;
    private String ubicacion;
    private boolean resultado;
    private int activo;
    private Long inspectorId;
    private Long embarcacionId;
    private Embarcacion embarcacion; // Añadir esto
    private Set<Pesca> pescas = new HashSet<>();

    // Getters y Setters

    public Long getId_inspeccion() {
        return id_inspeccion;
    }

    public void setId_inspeccion(Long id_inspeccion) {
        this.id_inspeccion = id_inspeccion;
    }

    public Embarcacion getEmbarcacion() {
        return embarcacion;
    }

    public void setEmbarcacion(Embarcacion embarcacion) {
        this.embarcacion = embarcacion;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public boolean isResultado() {
        return resultado;
    }

    public void setResultado(boolean resultado) {
        this.resultado = resultado;
    }

    public int getActivo() {
        return activo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public Long getInspectorId() {
        return inspectorId;
    }

    public void setInspectorId(Long inspectorId) {
        this.inspectorId = inspectorId;
    }

    public Long getEmbarcacionId() {
        return embarcacionId;
    }

    public void setEmbarcacionId(Long embarcacionId) {
        this.embarcacionId = embarcacionId;
    }

    public Set<Pesca> getPescas() {
        return pescas;
    }

    public void setPescas(Set<Pesca> pescas) {
        this.pescas = pescas;
    }
}
