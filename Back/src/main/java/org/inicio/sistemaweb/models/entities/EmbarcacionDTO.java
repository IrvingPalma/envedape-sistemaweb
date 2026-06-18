package org.inicio.sistemaweb.models.entities;

import java.util.List;

public class EmbarcacionDTO {
    private Long idEmbarcacion;
    private String nombre;
    private String matricula;
    private String urlFoto;

    public Long getIdEmbarcacion() {
        return idEmbarcacion;
    }

    public void setIdEmbarcacion(Long idEmbarcacion) {
        this.idEmbarcacion = idEmbarcacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public void setUrlFoto(String urlFoto) {
        this.urlFoto = urlFoto;
    }

// Getters y Setters
}
