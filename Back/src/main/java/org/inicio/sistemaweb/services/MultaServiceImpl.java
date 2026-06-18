package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Multa;
import org.inicio.sistemaweb.models.entities.MultaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;
import java.util.Optional;

@Service
public class MultaServiceImpl implements MultaService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<MultaDTO> multaRowMapper = new RowMapper<MultaDTO>() {
        @Override
        public MultaDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
            MultaDTO multa = new MultaDTO();
            multa.setId_multa(rs.getLong("id_multa"));
            multa.setCodigo(rs.getString("codigo"));
            multa.setMonto(rs.getDouble("monto"));
            Date date = rs.getDate("fecha_emision");
            Time time = rs.getTime("hora_emision");
            if (date != null) {
                multa.setFechaEmision(date.toLocalDate());
            }
            if (time != null) {
                multa.setHoraEmision(time.toLocalTime());
            }
            multa.setMotivo(rs.getString("motivo"));
            multa.setPescaId(rs.getLong("pesca_id"));
            multa.setDniInspector(rs.getString("dni"));
            multa.setMatriculaEmbarcacion(rs.getString("matricula"));
            multa.setFotoUrl(rs.getString("foto_url"));
            multa.setActivo(rs.getInt("activo"));

            // Detalles del inspector
            multa.setInspectorNombres(rs.getString("inspector_nombres"));
            multa.setInspectorApellidoPaterno(rs.getString("inspector_apellido_paterno"));
            multa.setInspectorApellidoMaterno(rs.getString("inspector_apellido_materno"));
            multa.setInspectorCelular(rs.getString("inspector_celular"));
            multa.setInspectorCorreo(rs.getString("inspector_correo"));
            multa.setInspectorFotoUrl(rs.getString("inspector_foto_url"));

            // Detalles de la embarcación
            multa.setEmbarcacionNombres(rs.getString("embarcacion_nombres"));
            multa.setEmbarcacionCelular(rs.getString("embarcacion_celular"));
            multa.setEmbarcacionFotoUrl(rs.getString("embarcacion_foto_url"));

            // Detalles de la pesca
            multa.setPescaPeso(rs.getDouble("peso"));

            return multa;
        }
    };

    @Override
    public List<MultaDTO> findByInspectorId(Long inspectorId) {
        String sql = "SELECT m.*, i2.dni, e.matricula, p.peso, " +
                "i2.nombres AS inspector_nombres, i2.apellido_paterno AS inspector_apellido_paterno, " +
                "i2.apellido_materno AS inspector_apellido_materno, i2.celular AS inspector_celular, " +
                "i2.correo AS inspector_correo, i2.url AS inspector_foto_url, " +
                "e.nombres AS embarcacion_nombres, e.celular AS embarcacion_celular, e.url AS embarcacion_foto_url " +
                "FROM multa m " +
                "JOIN pesca p ON m.pesca_id = p.id_pesca " +
                "JOIN inspeccion i ON p.inspeccion_id = i.id_inspeccion " +
                "JOIN inspector i2 ON i.inspector_id = i2.id_inspector " +
                "JOIN embarcacion e ON i.embarcacion_id = e.id_embarcacion " +
                "WHERE i2.id_inspector = ?";
        return jdbcTemplate.query(sql, new Object[]{inspectorId}, multaRowMapper);
    }

    @Override
    public List<MultaDTO> findByEmbarcacionId(Long embarcacionId) {
        String sql = "SELECT m.*, i2.dni, e.matricula, p.peso, " +
                "i2.nombres AS inspector_nombres, i2.apellido_paterno AS inspector_apellido_paterno, " +
                "i2.apellido_materno AS inspector_apellido_materno, i2.celular AS inspector_celular, " +
                "i2.correo AS inspector_correo, i2.url AS inspector_foto_url, " +
                "e.nombres AS embarcacion_nombres, e.celular AS embarcacion_celular, e.url AS embarcacion_foto_url " +
                "FROM multa m " +
                "JOIN pesca p ON m.pesca_id = p.id_pesca " +
                "JOIN inspeccion i ON p.inspeccion_id = i.id_inspeccion " +
                "JOIN inspector i2 ON i.inspector_id = i2.id_inspector " +
                "JOIN embarcacion e ON i.embarcacion_id = e.id_embarcacion " +
                "WHERE e.id_embarcacion = ?";
        return jdbcTemplate.query(sql, new Object[]{embarcacionId}, multaRowMapper);
    }

    @Override
    public List<MultaDTO> findAll() {
        String sql = "SELECT m.*, i2.dni, e.matricula, p.peso, " +
                "i2.nombres AS inspector_nombres, i2.apellido_paterno AS inspector_apellido_paterno, " +
                "i2.apellido_materno AS inspector_apellido_materno, i2.celular AS inspector_celular, " +
                "i2.correo AS inspector_correo, i2.url AS inspector_foto_url, " +
                "e.nombres AS embarcacion_nombres, e.celular AS embarcacion_celular, e.url AS embarcacion_foto_url " +
                "FROM multa m " +
                "JOIN pesca p ON m.pesca_id = p.id_pesca " +
                "JOIN inspeccion i ON p.inspeccion_id = i.id_inspeccion " +
                "JOIN inspector i2 ON i.inspector_id = i2.id_inspector " +
                "JOIN embarcacion e ON i.embarcacion_id = e.id_embarcacion";
        return jdbcTemplate.query(sql, multaRowMapper);
    }

    @Override
    public Optional<MultaDTO> findById(Long id) {
        String sql = "SELECT m.*, i2.dni, e.matricula, p.peso, " +
                "i2.nombres AS inspector_nombres, i2.apellido_paterno AS inspector_apellido_paterno, " +
                "i2.apellido_materno AS inspector_apellido_materno, i2.celular AS inspector_celular, " +
                "i2.correo AS inspector_correo, i2.url AS inspector_foto_url, " +
                "e.nombres AS embarcacion_nombres, e.celular AS embarcacion_celular, e.url AS embarcacion_foto_url " +
                "FROM multa m " +
                "JOIN pesca p ON m.pesca_id = p.id_pesca " +
                "JOIN inspeccion i ON p.inspeccion_id = i.id_inspeccion " +
                "JOIN inspector i2 ON i.inspector_id = i2.id_inspector " +
                "JOIN embarcacion e ON i.embarcacion_id = e.id_embarcacion " +
                "WHERE m.id_multa = ?";
        List<MultaDTO> result = jdbcTemplate.query(sql, new Object[]{id}, multaRowMapper);
        if (result.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.get(0));
        }
    }

    @Override
    public void save(Multa multa) {
        String sql = "INSERT INTO multa (codigo, fecha_emision, hora_emision, monto, motivo, foto_url, activo, pesca_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        multa.setCodigo("MULT" + multa.getId_multa());
        jdbcTemplate.update(sql, multa.getCodigo(), Date.valueOf(multa.getFechaEmision()), Time.valueOf(multa.getHoraEmision()), multa.getMonto(), multa.getMotivo(), multa.getFotoUrl(), multa.getActivo(), multa.getPescaId());
    }

    @Override
    public void update(Multa multa) {
        String sql = "UPDATE multa SET codigo = ?, fecha_emision = ?, hora_emision = ?, monto = ?, motivo = ?, foto_url = ?, activo = ?, pesca_id = ? WHERE id_multa = ?";
        multa.setCodigo("MULT" + multa.getId_multa());
        jdbcTemplate.update(sql, multa.getCodigo(), Date.valueOf(multa.getFechaEmision()), Time.valueOf(multa.getHoraEmision()), multa.getMonto(), multa.getMotivo(), multa.getFotoUrl(), multa.getActivo(), multa.getPescaId(), multa.getId_multa());
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM multa WHERE id_multa = ?";
        jdbcTemplate.update(sql, id);
    }
}
