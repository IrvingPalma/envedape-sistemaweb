package org.inicio.sistemaweb.models.entities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;

public class Multa {
    private Long id_multa;
    private LocalDate fechaEmision;

    private LocalTime horaEmision;
    private double monto;
    private String motivo;
    private String fotoUrl;
    private int activo;

    private String codigo;
    private Long pescaId;
    private Pesca pesca; // Añadir relación con pesca
    private Inspector inspector; // Añadir relación con inspector


    // Getters y Setters

    public Long getId_multa() {
        return id_multa;
    }

    public void setId_multa(Long id_multa) {
        this.id_multa = id_multa;
    }

    public Pesca getPesca() {
        return pesca;
    }

    public void setPesca(Pesca pesca) {
        this.pesca = pesca;
    }

    public Inspector getInspector() {
        return inspector;
    }

    public void setInspector(Inspector inspector) {
        this.inspector = inspector;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public LocalTime getHoraEmision() {
        return horaEmision;
    }

    public void setHoraEmision(LocalTime horaEmision) {
        this.horaEmision = horaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public int getActivo() {
        return activo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public Long getPescaId() {
        return pescaId;
    }

    public void setPescaId(Long pescaId) {
        this.pescaId = pescaId;
    }
}
