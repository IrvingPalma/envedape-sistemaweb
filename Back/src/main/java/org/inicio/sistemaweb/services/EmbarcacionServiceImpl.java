package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Embarcacion;
import org.inicio.sistemaweb.models.entities.EmbarcacionDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmbarcacionServiceImpl implements EmbarcacionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<Embarcacion> embarcacionRowMapper = new RowMapper<Embarcacion>() {
        @Override
        public Embarcacion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Embarcacion embarcacion = new Embarcacion();
            embarcacion.setId_embarcacion(rs.getLong("id_embarcacion"));
            embarcacion.setMatricula(rs.getString("matricula"));
            embarcacion.setNombres(rs.getString("nombres"));
            embarcacion.setCelular(rs.getString("celular"));
            embarcacion.setTripulacion(rs.getInt("tripulacion"));
            embarcacion.setCarga(rs.getDouble("carga"));
            embarcacion.setActivo(rs.getInt("activo"));
            embarcacion.setImageUrl(rs.getString("url"));
            embarcacion.setRepresentanteId(rs.getLong("representante_id"));
            embarcacion.setInspectoresIds(new HashSet<>(getInspectoresIds(embarcacion.getId_embarcacion())));
            embarcacion.setInspeccionesIds(new HashSet<>(getInspeccionesIds(embarcacion.getId_embarcacion())));
            return embarcacion;
        }

        private List<Long> getInspectoresIds(Long embarcacionId) {
            String sql = "SELECT id_inspector FROM inspector_embarcacion WHERE id_embarcacion = ?";
            return jdbcTemplate.query(sql, new Object[]{embarcacionId}, (rs, rowNum) -> rs.getLong("id_inspector"));
        }

        private List<Long> getInspeccionesIds(Long embarcacionId) {
            String sql = "SELECT id_inspeccion FROM inspeccion WHERE embarcacion_id = ?";
            return jdbcTemplate.query(sql, new Object[]{embarcacionId}, (rs, rowNum) -> rs.getLong("id_inspeccion"));
        }
    };

    @Override
    public List<Embarcacion> findAll() {
        String sql = "SELECT * FROM embarcacion";
        return jdbcTemplate.query(sql, embarcacionRowMapper);
    }

    @Override
    public Optional<Embarcacion> findById(Long id) {
        String sql = "SELECT * FROM embarcacion WHERE id_embarcacion = ?";
        try {
            return Optional.of(jdbcTemplate.queryForObject(sql, new Object[]{id}, embarcacionRowMapper));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<EmbarcacionDTO> getEmbarcacionesByInspectorId(Long inspectorId) {
        String sql = "SELECT e.id_embarcacion, e.nombres AS nombre, e.matricula, e.url " +
                "FROM embarcacion e " +
                "INNER JOIN inspector_embarcacion ie ON e.id_embarcacion = ie.id_embarcacion " +
                "WHERE ie.id_inspector = ?";

        return jdbcTemplate.query(sql, new Object[]{inspectorId}, (rs, rowNum) -> {
            EmbarcacionDTO embarcacion = new EmbarcacionDTO();
            embarcacion.setIdEmbarcacion(rs.getLong("id_embarcacion"));
            embarcacion.setNombre(rs.getString("nombre"));
            embarcacion.setMatricula(rs.getString("matricula"));
            embarcacion.setUrlFoto(rs.getString("url"));
            return embarcacion;
        });
    }


    @Override
    public Embarcacion save(Embarcacion embarcacion) {
        if (embarcacion.getId_embarcacion() == null) {
            String sql = "INSERT INTO embarcacion (matricula, nombres, celular, tripulacion, carga, activo, url, representante_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(sql, embarcacion.getMatricula(), embarcacion.getNombres(), embarcacion.getCelular(), embarcacion.getTripulacion(), embarcacion.getCarga(), embarcacion.getActivo(), embarcacion.getImageUrl(), embarcacion.getRepresentanteId());
        } else {
            update(embarcacion);
        }
        updateEmbarcacionInspectores(embarcacion);
        updateEmbarcacionInspecciones(embarcacion);
        return embarcacion;
    }

    @Override
    public void update(Embarcacion embarcacion) {
        String sql = "UPDATE embarcacion SET matricula = ?, nombres = ?, celular = ?, tripulacion = ?, carga = ?, activo = ?, url = ?, representante_id = ? WHERE id_embarcacion = ?";
        jdbcTemplate.update(sql, embarcacion.getMatricula(), embarcacion.getNombres(), embarcacion.getCelular(), embarcacion.getTripulacion(), embarcacion.getCarga(), embarcacion.getActivo(), embarcacion.getImageUrl(), embarcacion.getRepresentanteId(), embarcacion.getId_embarcacion());
        updateEmbarcacionInspectores(embarcacion);
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM embarcacion WHERE id_embarcacion = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public List<Embarcacion> findByInspectorId(Long idInspector) {
        String sql = "SELECT e.* FROM embarcacion e JOIN inspector_embarcacion ie ON e.id_embarcacion = ie.id_embarcacion WHERE ie.id_inspector = ?";
        return jdbcTemplate.query(sql, new Object[]{idInspector}, embarcacionRowMapper);
    }

    @Override
    public List<Embarcacion> findByMatricula(String matricula) {
        String sql = "SELECT * FROM embarcacion WHERE matricula LIKE ?";
        return jdbcTemplate.query(sql, new Object[]{"%" + matricula + "%"}, embarcacionRowMapper);
    }

    @Override
    public List<Embarcacion> findByRepresentanteId(Long idRepresentante) {
        String sql = "SELECT * FROM embarcacion WHERE representante_id = ?";
        return jdbcTemplate.query(sql, new Object[]{idRepresentante}, embarcacionRowMapper);
    }

    @Override
    public List<Embarcacion> findByName(String nombres) {
        String sql = "SELECT * FROM embarcacion WHERE nombres LIKE ?";
        return jdbcTemplate.query(sql, new Object[]{"%" + nombres + "%"}, embarcacionRowMapper);
    }

    @Override
    public List<Embarcacion> findAllById(List<Long> ids) {
        String sql = "SELECT * FROM embarcacion WHERE id_embarcacion IN (" + String.join(",", ids.stream().map(String::valueOf).collect(Collectors.toList())) + ")";
        return jdbcTemplate.query(sql, embarcacionRowMapper);
    }

    private void updateEmbarcacionInspectores(Embarcacion embarcacion) {
        String deleteSql = "DELETE FROM inspector_embarcacion WHERE id_embarcacion = ?";
        jdbcTemplate.update(deleteSql, embarcacion.getId_embarcacion());

        if (embarcacion.getInspectoresIds() != null && !embarcacion.getInspectoresIds().isEmpty()) {
            String insertSql = "INSERT INTO inspector_embarcacion (id_embarcacion, id_inspector) VALUES (?, ?)";
            for (Long inspectorId : embarcacion.getInspectoresIds()) {
                jdbcTemplate.update(insertSql, embarcacion.getId_embarcacion(), inspectorId);
            }
        }
    }

    private void updateEmbarcacionInspecciones(Embarcacion embarcacion) {
        // No need to update inspections as they are mapped separately.
    }
}
