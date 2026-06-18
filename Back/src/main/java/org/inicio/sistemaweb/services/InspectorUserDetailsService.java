package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Inspector;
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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Service("inspectorUserDetailsService")
public class InspectorUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(InspectorUserDetailsService.class);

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
            inspector.setContrasena(rs.getString("contrasena"));
            inspector.setActivo(rs.getInt("activo"));
            inspector.setImageUrl(rs.getString("url"));
            inspector.setRepresentanteId(rs.getLong("representante_id"));
            return inspector;
        }
    };

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("Loading user by username: {}", username);
        Inspector inspector = findByCorreo(username);
        if (inspector == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        logger.info("User found: {}", inspector.getCorreo());
        return new org.springframework.security.core.userdetails.User(inspector.getCorreo(), inspector.getContrasena(), new ArrayList<>());
    }

    public Inspector findByCorreo(String correo) {
        logger.info("Finding inspector by email: {}", correo);
        String sql = "SELECT * FROM inspector WHERE correo = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{correo}, inspectorRowMapper);
        } catch (EmptyResultDataAccessException e) {
            logger.error("Inspector not found with email: {}", correo);
            return null;
        } catch (Exception e) {
            logger.error("Error finding inspector by email: {}", correo, e);
            return null;
        }
    }
}