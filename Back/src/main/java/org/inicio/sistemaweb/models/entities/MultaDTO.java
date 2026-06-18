package org.inicio.sistemaweb.models.entities;

import java.time.LocalDate;
import java.time.LocalTime;

public class MultaDTO {
    private Long id_multa;
    private Double monto;
    private LocalDate fechaEmision;
    private String motivo;
    private Long pescaId;
    private String dniInspector;
    private String matriculaEmbarcacion;
    private LocalTime horaEmision;
    private String fotoUrl;

    private String codigo;
    private int activo;

    // Detalles del inspector
    private String inspectorNombres;
    private String inspectorApellidoPaterno;
    private String inspectorApellidoMaterno;
    private String inspectorCelular;
    private String inspectorCorreo;
    private String inspectorFotoUrl;

    // Detalles de la embarcación
    private String embarcacionNombres;
    private String embarcacionCelular;
    private String embarcacionFotoUrl;
    // Detalles de la pesca
    private Double pescaPeso;


    // Getters y setters


    public String getInspectorNombres() {
        return inspectorNombres;
    }

    public Double getPescaPeso() {
        return pescaPeso;
    }

    public void setPescaPeso(Double pescaPeso) {
        this.pescaPeso = pescaPeso;
    }

    public void setInspectorNombres(String inspectorNombres) {
        this.inspectorNombres = inspectorNombres;
    }

    public String getInspectorApellidoPaterno() {
        return inspectorApellidoPaterno;
    }

    public void setInspectorApellidoPaterno(String inspectorApellidoPaterno) {
        this.inspectorApellidoPaterno = inspectorApellidoPaterno;
    }

    public String getInspectorApellidoMaterno() {
        return inspectorApellidoMaterno;
    }

    public void setInspectorApellidoMaterno(String inspectorApellidoMaterno) {
        this.inspectorApellidoMaterno = inspectorApellidoMaterno;
    }

    public String getInspectorCelular() {
        return inspectorCelular;
    }

    public void setInspectorCelular(String inspectorCelular) {
        this.inspectorCelular = inspectorCelular;
    }

    public String getInspectorCorreo() {
        return inspectorCorreo;
    }

    public void setInspectorCorreo(String inspectorCorreo) {
        this.inspectorCorreo = inspectorCorreo;
    }

    public String getInspectorFotoUrl() {
        return inspectorFotoUrl;
    }

    public void setInspectorFotoUrl(String inspectorFotoUrl) {
        this.inspectorFotoUrl = inspectorFotoUrl;
    }

    public String getEmbarcacionNombres() {
        return embarcacionNombres;
    }

    public void setEmbarcacionNombres(String embarcacionNombres) {
        this.embarcacionNombres = embarcacionNombres;
    }

    public String getEmbarcacionCelular() {
        return embarcacionCelular;
    }

    public void setEmbarcacionCelular(String embarcacionCelular) {
        this.embarcacionCelular = embarcacionCelular;
    }

    public String getEmbarcacionFotoUrl() {
        return embarcacionFotoUrl;
    }

    public void setEmbarcacionFotoUrl(String embarcacionFotoUrl) {
        this.embarcacionFotoUrl = embarcacionFotoUrl;
    }

    public LocalTime getHoraEmision() {
        return horaEmision;
    }

    public void setHoraEmision(LocalTime horaEmision) {
        this.horaEmision = horaEmision;
    }

    public Long getId_multa() {
        return id_multa;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setId_multa(Long id_multa) {
        this.id_multa = id_multa;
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

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Long getPescaId() {
        return pescaId;
    }

    public void setPescaId(Long pescaId) {
        this.pescaId = pescaId;
    }

    public String getDniInspector() {
        return dniInspector;
    }

    public void setDniInspector(String dniInspector) {
        this.dniInspector = dniInspector;
    }

    public String getMatriculaEmbarcacion() {
        return matriculaEmbarcacion;
    }

    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) {
        this.matriculaEmbarcacion = matriculaEmbarcacion;
    }
}
