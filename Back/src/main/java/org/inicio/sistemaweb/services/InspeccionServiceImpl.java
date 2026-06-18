package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InspeccionServiceImpl implements InspeccionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RowMapper<Inspeccion> inspeccionRowMapper = new RowMapper<Inspeccion>() {
        @Override
        public Inspeccion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Inspeccion inspeccion = new Inspeccion();
            inspeccion.setId_inspeccion(rs.getLong("id_inspeccion"));
            Date date = rs.getDate("fecha");
            Time time = rs.getTime("hora");
            if (date != null) {
                inspeccion.setFecha(date.toLocalDate());
            }
            if (time != null) {
                inspeccion.setHora(time.toLocalTime());
            }
            inspeccion.setUbicacion(rs.getString("ubicacion"));
            inspeccion.setResultado(rs.getBoolean("resultado"));
            inspeccion.setActivo(rs.getInt("activo"));
            inspeccion.setInspectorId(rs.getLong("inspector_id"));
            inspeccion.setEmbarcacionId(rs.getLong("embarcacion_id"));
            return inspeccion;
        }
    };

    @Override
    public Optional<Inspeccion> findById(Long id) {
        String sql = "SELECT * FROM inspeccion WHERE id_inspeccion = ?";
        List<Inspeccion> result = jdbcTemplate.query(sql, new Object[]{id}, inspeccionRowMapper);
        if (result.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.get(0));
        }
    }
    @Override
    public List<InspeccionDTO> listarInspeccionesPorInspector(Long inspectorId, String filtro) {
        String sql = "SELECT i.id_inspeccion, e.nombres AS nombre_embarcacion, i.fecha, i.resultado, e.matricula, e.url " +
                "FROM inspeccion i " +
                "JOIN embarcacion e ON i.embarcacion_id = e.id_embarcacion " +
                "WHERE i.inspector_id = ? AND i.activo = 1 ";

        switch (filtro) {
            case "mas_recientes":
                sql += "ORDER BY i.fecha DESC";
                break;
            case "embarcacion":
                sql += "ORDER BY e.nombres ASC";
                break;
            case "infractores":
                sql += "AND i.resultado = 1 ORDER BY i.fecha DESC";
                break;
            default:
                sql += "ORDER BY i.fecha DESC";
                break;
        }

        return jdbcTemplate.query(sql, new Object[]{inspectorId}, (rs, rowNum) -> {
            InspeccionDTO inspeccion = new InspeccionDTO();
            inspeccion.setId(rs.getLong("id_inspeccion"));
            inspeccion.setNombreEmbarcacion(rs.getString("nombre_embarcacion"));
            inspeccion.setFecha(rs.getDate("fecha").toLocalDate());
            inspeccion.setResultado(rs.getBoolean("resultado"));
            inspeccion.setMatricula(rs.getString("matricula"));
            inspeccion.setUrlFoto(rs.getString("url"));
            return inspeccion;
        });
    }

    @Override
    public InspeccionDetailDTO getInspeccionDetalle(Long id) {
        // Consultar detalles de la inspección
        String sqlInspeccion = "SELECT i.fecha, i.ubicacion, i.resultado, e.nombres AS nombreEmbarcacion, e.matricula, e.tripulacion, e.carga, e.celular, e.url AS urlFotoEmbarcacion " +
                "FROM inspeccion i " +
                "JOIN embarcacion e ON i.embarcacion_id = e.id_embarcacion " +
                "WHERE i.id_inspeccion = ?";
        InspeccionDetailDTO inspeccionDetail = jdbcTemplate.queryForObject(sqlInspeccion, new Object[]{id}, (rs, rowNum) -> {
            InspeccionDetailDTO detail = new InspeccionDetailDTO();
            detail.setFechaInspeccion(rs.getDate("fecha").toLocalDate());
            detail.setUbicacion(rs.getString("ubicacion"));
            detail.setNombreEmbarcacion(rs.getString("nombreEmbarcacion"));
            detail.setMatricula(rs.getString("matricula"));
            detail.setTripulacion(rs.getInt("tripulacion"));
            detail.setCarga(rs.getDouble("carga"));
            detail.setCelular(rs.getString("celular"));
            detail.setUrlFotoEmbarcacion(rs.getString("urlFotoEmbarcacion"));
            detail.setEstadoVeda(rs.getBoolean("resultado") ?
                    "La embarcación ha presentado casos de una o varias especies en periodo de veda. Se procedió a la generación de multa correspondiente." :
                    "La embarcación no presento capturas de especies en periodo de veda durante su ultima inspección");
            return detail;
        });

        if (inspeccionDetail == null) {
            return null;
        }

        // Si el resultado es 1, obtener las multas asociadas a través de la relación pesca
        if (inspeccionDetail.getEstadoVeda().contains("generación de multa")) {
            String sqlMultas = "SELECT ps.peso, m.foto_url AS urlFotoEvidencia, e.nombre_comun AS nombreEspecie, pv.fecha_inicio AS fechaInicioVeda, pv.fecha_fin AS fechaFinVeda " +
                    "FROM multa m " +
                    "JOIN pesca ps ON m.pesca_id = ps.id_pesca " +
                    "JOIN especie e ON m.id_especie = e.id " +
                    "JOIN periodos_veda pv ON e.id = pv.especie_id " +
                    "WHERE ps.inspeccion_id = ?";
            List<MultaDetailDTO> multas = jdbcTemplate.query(sqlMultas, new Object[]{id}, (rs, rowNum) -> {
                MultaDetailDTO multa = new MultaDetailDTO();
                multa.setPeso(rs.getDouble("peso"));
                multa.setUrlFotoEvidencia(rs.getString("urlFotoEvidencia"));
                multa.setNombreEspecie(rs.getString("nombreEspecie"));
                multa.setFechaInicioVeda(rs.getDate("fechaInicioVeda").toLocalDate());
                multa.setFechaFinVeda(rs.getDate("fechaFinVeda").toLocalDate());
                return multa;
            });
            inspeccionDetail.setMultas(multas);
        }

        return inspeccionDetail;
    }

    @Override
    @Transactional
    public InspeccionResponseDTO registrarInspeccionYpesca(InspeccionRequestDTO inspeccionRequest) {
        // Insertar la inspección
        String sqlInspeccion = "INSERT INTO inspeccion (embarcacion_id, inspector_id, ubicacion, fecha, hora, activo) VALUES (?, ?, ?, ?, ?, 1)";
        jdbcTemplate.update(sqlInspeccion, inspeccionRequest.getIdEmbarcacion(), inspeccionRequest.getIdInspector(), inspeccionRequest.getUbicacion(),
                Timestamp.valueOf(LocalDateTime.now()), Timestamp.valueOf(LocalDateTime.now()));

        // Obtener el ID de la inspección insertada
        Long idInspeccion = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);

        // Insertar la pesca
        String sqlPesca = "INSERT INTO pesca (inspeccion_id, peso, activo, veda) VALUES (?, ?, 1, null)";
        jdbcTemplate.update(sqlPesca, idInspeccion, inspeccionRequest.getPesoPesca());

        // Obtener el ID de la pesca insertada
        Long idPesca = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);

        // Retornar los IDs
        InspeccionResponseDTO response = new InspeccionResponseDTO();
        response.setIdInspeccion(idInspeccion);
        response.setIdPesca(idPesca);

        return response;
    }

    @Override
    public List<Inspeccion> findAll() {
        String sql = "SELECT * FROM inspeccion";
        return jdbcTemplate.query(sql, inspeccionRowMapper);
    }

    @Override
    public void save(Inspeccion inspeccion) {
        String sql = "INSERT INTO inspeccion (fecha, hora, ubicacion, resultado, activo, inspector_id, embarcacion_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, Date.valueOf(inspeccion.getFecha()), Time.valueOf(inspeccion.getHora()), inspeccion.getUbicacion(), inspeccion.isResultado(), inspeccion.getActivo(), inspeccion.getInspectorId(), inspeccion.getEmbarcacionId());
    }

    @Override
    public void update(Inspeccion inspeccion) {
        String sql = "UPDATE inspeccion SET fecha = ?, hora = ?, ubicacion = ?, resultado = ?, activo = ?, inspector_id = ?, embarcacion_id = ? WHERE id_inspeccion = ?";
        jdbcTemplate.update(sql, Date.valueOf(inspeccion.getFecha()), Time.valueOf(inspeccion.getHora()), inspeccion.getUbicacion(), inspeccion.isResultado(), inspeccion.getActivo(), inspeccion.getInspectorId(), inspeccion.getEmbarcacionId(), inspeccion.getId_inspeccion());
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM inspeccion WHERE id_inspeccion = ?";
        jdbcTemplate.update(sql, id);
    }
}
