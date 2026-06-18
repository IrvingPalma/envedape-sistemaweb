package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.RepresentanteEntidadPublica;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Service
public class RepresentanteEntidadPublicaServiceImpl implements RepresentanteEntidadPublicaService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<RepresentanteEntidadPublica> representanteRowMapper = new RowMapper<RepresentanteEntidadPublica>() {
        @Override
        public RepresentanteEntidadPublica mapRow(ResultSet rs, int rowNum) throws SQLException {
            RepresentanteEntidadPublica representante = new RepresentanteEntidadPublica();
            representante.setId_representante(rs.getLong("id_representante"));
            representante.setNombre(rs.getString("nombre"));
            representante.setApellidoPaterno(rs.getString("apellido_paterno"));
            representante.setApellidoMaterno(rs.getString("apellido_materno"));
            representante.setEntidad(rs.getString("entidad"));
            representante.setCorreo(rs.getString("correo"));
            representante.setContrasena(rs.getString("contrasena"));
            representante.setImageUrl(rs.getString("url"));
            representante.setActivo(rs.getInt("activo"));
            return representante;
        }
    };

    @Override
    public Optional<RepresentanteEntidadPublica> findById(Long id) {
        String sql = "SELECT * FROM representante_entidad_publica WHERE id_representante = ?";
        List<RepresentanteEntidadPublica> result = jdbcTemplate.query(sql, new Object[]{id}, representanteRowMapper);
        if (result.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.get(0));
        }
    }

    @Override
    public List<RepresentanteEntidadPublica> findAll() {
        String sql = "SELECT * FROM representante_entidad_publica";
        return jdbcTemplate.query(sql, representanteRowMapper);
    }

    @Override
    public void save(RepresentanteEntidadPublica representante) {
        String sql = "INSERT INTO representante_entidad_publica (nombre, apellido_paterno, apellido_materno, entidad, correo, contrasena, url, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, representante.getNombre(), representante.getApellidoPaterno(), representante.getApellidoMaterno(), representante.getEntidad(), representante.getCorreo(), representante.getContrasena(), representante.getImageUrl(), representante.getActivo());
    }

    @Override
    public void update(RepresentanteEntidadPublica representante) {
        String sql = "UPDATE representante_entidad_publica SET nombre = ?, apellido_paterno = ?, apellido_materno = ?, entidad = ?, correo = ?, contrasena = ?, url = ?, activo = ? WHERE id_representante = ?";
        jdbcTemplate.update(sql, representante.getNombre(), representante.getApellidoPaterno(), representante.getApellidoMaterno(), representante.getEntidad(), representante.getCorreo(), representante.getContrasena(), representante.getImageUrl(), representante.getActivo(), representante.getId_representante());
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM representante_entidad_publica WHERE id_representante = ?";
        jdbcTemplate.update(sql, id);
    }
}
