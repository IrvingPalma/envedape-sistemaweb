package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Inspector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class InspectorServiceImpl implements InspectorService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<Inspector> inspectorRowMapper = new RowMapper<Inspector>() {
        @Override
        public Inspector mapRow(ResultSet rs, int rowNum) throws SQLException {
            Inspector inspector = new Inspector();
            inspector.setId_inspector(rs.getLong("id_inspector"));
            inspector.setDni(rs.getString("dni"));
            inspector.setNombres(rs.getString("nombres"));
            inspector.setApellidoPaterno(rs.getString("apellido_paterno"));
            inspector.setApellidoMaterno(rs.getString("apellido_materno"));
            inspector.setCelular(rs.getString("celular"));
            inspector.setCorreo(rs.getString("correo"));
            inspector.setContrasena(rs.getString("contrasena"));  // Asegúrate de incluir esto si es necesario
            inspector.setActivo(rs.getInt("activo"));
            inspector.setImageUrl(rs.getString("url"));
            inspector.setRepresentanteId(rs.getLong("representante_id"));
            inspector.setCodigoRecuperacion(rs.getString("codigo_recuperacion"));
            return inspector;
        }
    };

    public List<Inspector> findAll() {
        String sql = "SELECT * FROM inspector";
        return jdbcTemplate.query(sql, inspectorRowMapper);
    }

    public Optional<Inspector> findById(Long id) {
        String sql = "SELECT * FROM inspector WHERE id_inspector = ?";
        try {
            return Optional.of(jdbcTemplate.queryForObject(sql, new Object[]{id}, inspectorRowMapper));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    @Override
    public void addEmbarcacionToInspector(Long inspectorId, Long embarcacionId) {
        String sql = "INSERT INTO inspector_embarcacion (id_inspector, id_embarcacion) VALUES (?, ?)";
        jdbcTemplate.update(sql, inspectorId, embarcacionId);
    }
    @Override
    public List<Inspector> findByCorreo(String correo) {
        String sql = "SELECT * FROM inspector WHERE correo = ?";
        return jdbcTemplate.query(sql, new Object[]{correo}, inspectorRowMapper);
    }
    public List<Inspector> findByDni(String dni) {
        String sql = "SELECT * FROM inspector WHERE dni = ?";
        return jdbcTemplate.query(sql, new Object[]{dni}, inspectorRowMapper);
    }

    public List<Inspector> findByCadena(String cadena) {
        String sql = "SELECT * FROM inspector WHERE nombres LIKE ? OR apellido_paterno LIKE ? OR apellido_materno LIKE ?";
        String cadenaParam = "%" + cadena + "%";
        return jdbcTemplate.query(sql, new Object[]{cadenaParam, cadenaParam, cadenaParam}, inspectorRowMapper);
    }

    public void save(Inspector inspector) {
        String sql = "INSERT INTO inspector (dni, nombres, apellido_paterno, apellido_materno, celular, correo, contrasena, activo, url, representante_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id_inspector"});
            ps.setString(1, inspector.getDni());
            ps.setString(2, inspector.getNombres());
            ps.setString(3, inspector.getApellidoPaterno());
            ps.setString(4, inspector.getApellidoMaterno());
            ps.setString(5, inspector.getCelular());
            ps.setString(6, inspector.getCorreo());
            ps.setString(7, inspector.getContrasena());
            ps.setInt(8, inspector.getActivo());
            ps.setString(9, inspector.getImageUrl());
            ps.setLong(10, inspector.getRepresentanteId());
            return ps;
        }, keyHolder);

        // Set the generated ID to the inspector object
        if (keyHolder.getKey() != null) {
            inspector.setId_inspector(keyHolder.getKey().longValue());
        }
    }

    public void update(Inspector inspector) {
        String sql = "UPDATE inspector SET dni = ?, nombres = ?, apellido_paterno = ?, apellido_materno = ?, celular = ?, correo = ?, contrasena = ?, activo = ?, url = ?, representante_id = ? WHERE id_inspector = ?";
        jdbcTemplate.update(sql, inspector.getDni(), inspector.getNombres(), inspector.getApellidoPaterno(), inspector.getApellidoMaterno(), inspector.getCelular(), inspector.getCorreo(), inspector.getContrasena(), inspector.getActivo(), inspector.getImageUrl(), inspector.getRepresentanteId(), inspector.getId_inspector());
    }

    public void update2(Inspector inspector) {
        String sql = "UPDATE inspector SET dni = ?, nombres = ?, apellido_paterno = ?, apellido_materno = ?, celular = ?, correo = ?, contrasena = ?, activo = ?, url = ?, representante_id = ?, codigo_recuperacion = ? WHERE id_inspector = ?";
        jdbcTemplate.update(sql, inspector.getDni(), inspector.getNombres(), inspector.getApellidoPaterno(), inspector.getApellidoMaterno(), inspector.getCelular(), inspector.getCorreo(), inspector.getContrasena(), inspector.getActivo(), inspector.getImageUrl(), inspector.getRepresentanteId(), inspector.getCodigoRecuperacion(), inspector.getId_inspector());
    }

    public void updateInspectorEmbarcaciones(Long inspectorId, Set<Long> embarcacionesIds) {
        String deleteSql = "DELETE FROM inspector_embarcacion WHERE id_inspector = ?";
        jdbcTemplate.update(deleteSql, inspectorId);

        if (embarcacionesIds != null && !embarcacionesIds.isEmpty()) {
            String insertSql = "INSERT INTO inspector_embarcacion (id_inspector, id_embarcacion) VALUES (?, ?)";
            for (Long embarcacionId : embarcacionesIds) {
                jdbcTemplate.update(insertSql, inspectorId, embarcacionId);
            }
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM inspector WHERE id_inspector = ?";
        jdbcTemplate.update(sql, id);
    }

    public void disable(Long id) {
        String sql = "UPDATE inspector SET activo = 0 WHERE id_inspector = ?";
        jdbcTemplate.update(sql, id);
    }
}
