package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.RepresentanteEntidadPublica;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Service("representanteUserDetailsService")
public class RepresentanteUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(RepresentanteUserDetailsService.class);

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
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("Loading user by username: {}", username);
        RepresentanteEntidadPublica representante = findByEmail(username);
        if (representante == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        logger.info("User found: {}", representante.getCorreo());
        return new org.springframework.security.core.userdetails.User(representante.getCorreo(), representante.getContrasena(), new ArrayList<>());
    }

    public RepresentanteEntidadPublica findByEmail(String email) {
        logger.info("Finding representante by email: {}", email);
        String sql = "SELECT * FROM representante_entidad_publica WHERE correo = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{email}, representanteRowMapper);
        } catch (EmptyResultDataAccessException e) {
            logger.error("Representante not found with email: {}", email);
            return null;
        } catch (Exception e) {
            logger.error("Error finding representante by email: {}", email, e);
            return null;
        }
    }
}