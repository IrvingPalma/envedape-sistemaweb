package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Service
public class EspecieService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<EspecieConPeriodoVeda> listarEspeciesConPeriodoVeda(String filtro) {
        String sql = "SELECT e.id, e.nombre_comun, e.nombre_cientifico, p.fecha_inicio, p.fecha_fin, e.ubicacion, e.url_foto " +
                "FROM especie e " +
                "JOIN periodos_veda p ON e.id = p.especie_id " +
                "WHERE e.activo = true ";

        if ("mas_cercanas".equals(filtro)) {
            sql += "ORDER BY CASE WHEN p.fecha_inicio >= CURDATE() THEN 1 ELSE 2 END, p.fecha_inicio ASC";
        } else if ("mas_antiguas".equals(filtro)) {
            sql += "ORDER BY CASE WHEN p.fecha_inicio < CURDATE() THEN 1 ELSE 2 END, p.fecha_inicio ASC";
        } else if ("ubicacion".equals(filtro)) {
            sql += "ORDER BY e.ubicacion ASC";
        }

        return jdbcTemplate.query(sql, new RowMapper<EspecieConPeriodoVeda>() {
            @Override
            public EspecieConPeriodoVeda mapRow(ResultSet rs, int rowNum) throws SQLException {
                EspecieConPeriodoVeda especie = new EspecieConPeriodoVeda();
                especie.setId(rs.getInt("id"));
                especie.setNombreComun(rs.getString("nombre_comun"));
                especie.setNombreCientifico(rs.getString("nombre_cientifico"));
                especie.setFechaInicioVeda(rs.getObject("fecha_inicio", LocalDate.class));
                especie.setFechaFinVeda(rs.getObject("fecha_fin", LocalDate.class));
                especie.setUbicacion(rs.getString("ubicacion"));
                especie.setUrlFoto(rs.getString("url_foto"));
                return especie;
            }
        });
    }


    public List<EspecieVedaDTO> findEspeciesByVedaMonth(int month) {
        String sql = "SELECT e.nombre_comun, e.url_foto, pv.fecha_inicio, pv.fecha_fin " +
                "FROM especie e " +
                "JOIN periodos_veda pv ON e.id = pv.especie_id " +
                "WHERE EXTRACT(MONTH FROM pv.fecha_inicio) = ?";

        return jdbcTemplate.query(sql, new Object[]{month}, this::mapRowToEspecieVedaDTO);
    }

    private EspecieVedaDTO mapRowToEspecieVedaDTO(ResultSet rs, int rowNum) throws SQLException {
        EspecieVedaDTO dto = new EspecieVedaDTO();
        dto.setNombreComun(rs.getString("nombre_comun"));
        dto.setUrlFoto(rs.getString("url_foto"));
        dto.setFechaInicio(rs.getObject("fecha_inicio", LocalDate.class));
        dto.setFechaFin(rs.getObject("fecha_fin", LocalDate.class));
        return dto;
    }

    public boolean gestionarFavorita(Long inspectorId, Long especieId, boolean favorita) {
        if (favorita) {
            return agregarFavorita(inspectorId, especieId);
        } else {
            return quitarFavorita(inspectorId, especieId);
        }
    }

    private boolean agregarFavorita(Long inspectorId, Long especieId) {
        String sql = "INSERT INTO inspector_especie_favorita (inspector_id, especie_id) VALUES (?, ?)";
        int rowsAffected = jdbcTemplate.update(sql, inspectorId, especieId);
        return rowsAffected > 0;
    }

    private boolean quitarFavorita(Long inspectorId, Long especieId) {
        String sql = "DELETE FROM inspector_especie_favorita WHERE inspector_id = ? AND especie_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, inspectorId, especieId);
        return rowsAffected > 0;
    }

    public EspecieDTO2 getEspecieById(int id, Long inspectorId) {
        String sql = "SELECT e.id, e.nombre_comun AS nombreComun, e.nombre_cientifico AS nombreCientifico, e.url_foto AS urlFoto, e.ubicacion, e.descripcion, e.habitat, e.anatomia, " +
                "CASE WHEN f.id IS NOT NULL THEN true ELSE false END AS favorita " +
                "FROM especie e " +
                "LEFT JOIN inspector_especie_favorita f ON e.id = f.especie_id AND f.inspector_id = ? " +
                "WHERE e.id = ? AND e.activo = 1";
        List<EspecieDTO2> especies = jdbcTemplate.query(sql, new Object[]{inspectorId, id}, new BeanPropertyRowMapper<>(EspecieDTO2.class));
        return especies.isEmpty() ? null : especies.get(0);
    }


    public List<EspecieDTO> getAllEspecies() {
        String sql = "SELECT id, nombre_comun AS nombreComun, nombre_cientifico AS nombreCientifico, url_foto AS urlFoto FROM especie WHERE activo = 1";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EspecieDTO.class));
    }

    public List<EspecieDTO> getFavoritasByInspectorId(Long inspectorId) {
        String sql = "SELECT e.id, e.nombre_comun AS nombreComun, e.nombre_cientifico AS nombreCientifico, e.url_foto AS urlFoto " +
                "FROM especie e " +
                "JOIN inspector_especie_favorita f ON e.id = f.especie_id " +
                "WHERE f.inspector_id = ? AND e.activo = 1";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(EspecieDTO.class), inspectorId);
    }


}