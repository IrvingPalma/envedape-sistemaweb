package org.inicio.sistemaweb.models.entities;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public class EspecieCalDTO {

    public EspecieCalDTO(String nombre_comun, LocalDate fecha_inicio, LocalDate fecha_fin, String url_foto) {
        this.nombre_comun = nombre_comun;
        this.fecha_inicio = fecha_inicio;
        this.fecha_fin = fecha_fin;
        this.url_foto = url_foto;
    }

    private String nombre_comun;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha_inicio;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha_fin;

    private String url_foto;

    public String getNombre_comun() {
        return nombre_comun;
    }

    public void setNombre_comun(String nombre_comun) {
        this.nombre_comun = nombre_comun;
    }

    public LocalDate getFecha_inicio() {
        return fecha_inicio;
    }

    public void setFecha_inicio(LocalDate fecha_inicio) {
        this.fecha_inicio = fecha_inicio;
    }

    public LocalDate getFecha_fin() {
        return fecha_fin;
    }

    public void setFecha_fin(LocalDate fecha_fin) {
        this.fecha_fin = fecha_fin;
    }

    public String getUrl_foto() {
        return url_foto;
    }

    public void setUrl_foto(String url_foto) {
        this.url_foto = url_foto;
    }
}
