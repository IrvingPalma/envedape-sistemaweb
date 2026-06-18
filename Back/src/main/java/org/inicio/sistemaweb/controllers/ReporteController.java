package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.models.entities.*;
import org.inicio.sistemaweb.services.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.Logger;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private final JdbcTemplate jdbcTemplate;
    @Autowired
    private final ReportService reportService;
    private static final Logger logger = Logger.getLogger(ReporteController.class.getName());

    public ReporteController(JdbcTemplate jdbcTemplate, ReportService reportService) {
        this.jdbcTemplate = jdbcTemplate;
        this.reportService = reportService;
    }
    @GetMapping("/multas")
    public ResponseEntity<byte[]> generarReporteMultas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String matricula,
            @RequestParam Long representanteId) {

        logger.info("Generando reporte de multas para las fechas: " + fechaInicio + " - " + fechaFin);
        List<Embarcacion> embarcaciones = getEmbarcacionesConMultas(fechaInicio, fechaFin, matricula);
        RepresentanteEntidadPublica representante = getRepresentante(representanteId);

        if (representante == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("nombreRepresentante", representante.getNombre());
        data.put("fechaInicio", fechaInicio.toString());
        data.put("fechaFin", fechaFin.toString());

        // Transformar embarcaciones y multas a la estructura requerida
        List<Map<String, Object>> embarcacionesList = transformEmbarcaciones(embarcaciones);
        if (embarcacionesList.isEmpty()) {
            logger.warning("No se encontraron multas para las fechas proporcionadas.");
        }
        data.put("embarcaciones", embarcacionesList);

        // Log de los datos
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            logger.info("Clave: " + entry.getKey() + " - Valor: " + entry.getValue());
        }

        byte[] pdfBytes = reportService.generatePdfFromTemplate(data, "reportes/plantillaMultas.docx", true);

        if (pdfBytes == null || pdfBytes.length == 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=\"reporte_multas.pdf\"")
                .body(pdfBytes);
    }

    public List<Embarcacion> getEmbarcacionesConMultas(LocalDate fechaInicio, LocalDate fechaFin, String matricula) {
        String sql = "SELECT e.id_embarcacion, e.matricula, e.nombres, e.celular, " +
                "m.id_multa, m.fecha_emision, m.hora_emision, m.monto, m.motivo, m.foto_url, m.codigo, " +
                "p.id_pesca, p.peso, " +
                "i.id_inspector, i.dni " +  // Incluir las columnas del inspector
                "FROM embarcacion e " +
                "LEFT JOIN inspeccion ins ON e.id_embarcacion = ins.embarcacion_id " +
                "LEFT JOIN pesca p ON ins.id_inspeccion = p.inspeccion_id " +
                "LEFT JOIN multa m ON p.id_pesca = m.pesca_id " +
                "LEFT JOIN inspector i ON ins.inspector_id = i.id_inspector " +  // Unirse con la tabla de inspectores
                "WHERE m.fecha_emision BETWEEN ? AND ? " +
                (matricula != null && !matricula.isEmpty() ? "AND e.matricula = ?" : "");

        Object[] params;
        if (matricula != null && !matricula.isEmpty()) {
            params = new Object[]{fechaInicio, fechaFin, matricula};
        } else {
            params = new Object[]{fechaInicio, fechaFin};
        }

        return jdbcTemplate.query(sql, params, new EmbarcacionMultaExtractor());
    }


    private static class EmbarcacionMultaExtractor implements ResultSetExtractor<List<Embarcacion>> {
        @Override
        public List<Embarcacion> extractData(ResultSet rs) throws SQLException, DataAccessException {
            Map<Long, Embarcacion> embarcacionMap = new HashMap<>();
            while (rs.next()) {
                Long idEmbarcacion = rs.getLong("id_embarcacion");
                Embarcacion embarcacion = embarcacionMap.get(idEmbarcacion);
                if (embarcacion == null) {
                    embarcacion = new Embarcacion();
                    embarcacion.setId_embarcacion(idEmbarcacion);
                    embarcacion.setMatricula(rs.getString("matricula"));
                    embarcacion.setNombres(rs.getString("nombres"));
                    embarcacion.setCelular(rs.getString("celular"));
                    embarcacion.setMultas(new HashSet<>());
                    embarcacionMap.put(idEmbarcacion, embarcacion);
                }

                Long idMulta = rs.getLong("id_multa");
                if (idMulta != null && idMulta > 0) {
                    Multa multa = new Multa();
                    multa.setId_multa(idMulta);
                    multa.setFechaEmision(rs.getDate("fecha_emision").toLocalDate());
                    multa.setHoraEmision(rs.getTime("hora_emision").toLocalTime());
                    multa.setMonto(rs.getDouble("monto"));
                    multa.setMotivo(rs.getString("motivo"));
                    multa.setFotoUrl(rs.getString("foto_url"));
                    multa.setCodigo(rs.getString("codigo"));

                    // Crear la relación con Pesca
                    Pesca pesca = new Pesca();
                    pesca.setId_pesca(rs.getLong("id_pesca"));
                    pesca.setPeso(rs.getDouble("peso"));
                    multa.setPesca(pesca);  // Establecer la relación

                    // Crear la relación con Inspector
                    Inspector inspector = new Inspector();
                    inspector.setId_inspector(rs.getLong("id_inspector"));
                    inspector.setDni(rs.getString("dni"));
                    multa.setInspector(inspector);  // Establecer la relación

                    embarcacion.getMultas().add(multa);
                }
            }
            return new ArrayList<>(embarcacionMap.values());
        }
    }





    private List<Map<String, Object>> transformEmbarcaciones(List<Embarcacion> embarcaciones) {
        List<Map<String, Object>> embarcacionesList = new ArrayList<>();
        for (Embarcacion embarcacion : embarcaciones) {
            Map<String, Object> embarcacionData = new HashMap<>();
            embarcacionData.put("matricula", embarcacion.getMatricula());
            embarcacionData.put("nombres", embarcacion.getNombres());
            embarcacionData.put("celular", embarcacion.getCelular());

            List<Map<String, Object>> multasList = new ArrayList<>();
            for (Multa multa : embarcacion.getMultas()) {
                Map<String, Object> multaData = new HashMap<>();
                multaData.put("fechaEmision", multa.getFechaEmision().toString());
                multaData.put("horaEmision", multa.getHoraEmision().toString());
                multaData.put("monto", multa.getMonto());
                multaData.put("motivo", multa.getMotivo());
                multaData.put("codigo", multa.getCodigo());
                multaData.put("peso", multa.getPesca().getPeso());
                multaData.put("DNI", multa.getInspector().getDni());
                multaData.put("fotoUrl", multa.getFotoUrl());
                multasList.add(multaData);
            }
            embarcacionData.put("multas", multasList);
            embarcacionesList.add(embarcacionData);
        }
        return embarcacionesList;
    }

    @GetMapping("/inspecciones")
    public ResponseEntity<byte[]> generarReporteInspecciones(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String dniInspector,
            @RequestParam Long representanteId) {

        logger.info("Generando reporte para las fechas: " + fechaInicio + " - " + fechaFin);
        List<Inspector> inspectores = getInspectores(fechaInicio, fechaFin, dniInspector);
        RepresentanteEntidadPublica representante = getRepresentante(representanteId);

        if (representante == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("nombreRepresentante", representante.getNombre());
        data.put("fechaInicio", fechaInicio.toString());
        data.put("fechaFin", fechaFin.toString());

        // Transformar inspectores a la estructura requerida
        List<Map<String, Object>> inspectoresList = transformInspectores(inspectores, fechaInicio, fechaFin);
        if (inspectoresList.isEmpty()) {
            logger.warning("No se encontraron inspectores para las fechas proporcionadas.");
        }
        data.put("inspectores", inspectoresList);

        // Log de los datos
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            logger.info("Clave: " + entry.getKey() + " - Valor: " + entry.getValue());
        }

        byte[] pdfBytes = reportService.generatePdfFromTemplate(data, "reportes/plantillaInspecciones.docx", false);

        if (pdfBytes == null || pdfBytes.length == 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=\"reporte_inspecciones.pdf\"")
                .body(pdfBytes);
    }



    private List<Map<String, Object>> transformInspectores(List<Inspector> inspectores, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Map<String, Object>> inspectoresList = new ArrayList<>();
        for (Inspector inspector : inspectores) {
            Map<String, Object> inspectorData = new HashMap<>();
            inspectorData.put("nombres", inspector.getNombres());
            inspectorData.put("apellidoPaterno", inspector.getApellidoPaterno());
            inspectorData.put("apellidoMaterno", inspector.getApellidoMaterno());
            inspectorData.put("DNI", inspector.getDni());

            List<Map<String, Object>> inspeccionesList = new ArrayList<>();
            for (Inspeccion inspeccion : inspector.getInspecciones()) {
                logger.info("Evaluando inspección: " + inspeccion.getId_inspeccion() + " con fecha: " + inspeccion.getFecha());

                // Filtrar inspecciones fuera del rango de fechas
                if (inspeccion.getFecha().isBefore(fechaInicio) || inspeccion.getFecha().isAfter(fechaFin)) {
                    logger.info("Inspección fuera del rango: " + inspeccion.getId_inspeccion());
                    continue; // Omitir inspecciones fuera del rango de fechas
                }

                Map<String, Object> inspeccionData = new HashMap<>();
                inspeccionData.put("fechaInspeccion", inspeccion.getFecha().toString());
                inspeccionData.put("horaInspeccion", inspeccion.getHora().toString());
                inspeccionData.put("resultado", inspeccion.isResultado() ? "En Veda" : "No infringió en veda");
                inspeccionData.put("matricula", inspeccion.getEmbarcacion().getMatricula());
                inspeccionData.put("nombreEmbarcacion", inspeccion.getEmbarcacion().getNombres());
                inspeccionData.put("celularEmbarcacion", inspeccion.getEmbarcacion().getCelular());
                inspeccionData.put("ubicacionInspeccion", inspeccion.getUbicacion());

                List<Map<String, Object>> pescasList = new ArrayList<>();
                for (Pesca pesca : inspeccion.getPescas()) {
                    Map<String, Object> pescaData = new HashMap<>();
                    pescaData.put("pesoPesca", String.valueOf(pesca.getPeso()));
                    pescaData.put("estadoVeda", pesca.isVeda() ? "En Veda" : "No infringió en veda");

                    List<Map<String, String>> fotosList = new ArrayList<>();
                    for (String foto : pesca.getFotos()) {
                        Map<String, String> fotoData = new HashMap<>();
                        fotoData.put("fotoPesca", foto);
                        fotosList.add(fotoData);
                    }
                    pescaData.put("fotos", fotosList);
                    pescasList.add(pescaData);
                }
                inspeccionData.put("pescas", pescasList);
                inspeccionesList.add(inspeccionData);
            }
            inspectorData.put("inspecciones", inspeccionesList);
            inspectoresList.add(inspectorData);
        }
        return inspectoresList;
    }



    private List<Inspector> getInspectores(LocalDate fechaInicio, LocalDate fechaFin, String dniInspector) {
        String sql = "SELECT * FROM inspector WHERE id_inspector IN (SELECT DISTINCT inspector_id FROM inspeccion WHERE fecha BETWEEN ? AND ?)";
        logger.info("SQL Query: " + sql);
        logger.info("Fecha Inicio: " + fechaInicio);
        logger.info("Fecha Fin: " + fechaFin);

        List<Inspector> inspectors;
        if (dniInspector != null && !dniInspector.isEmpty()) {
            sql += " AND dni = ?";
            logger.info("DNI Inspector: " + dniInspector);
            inspectors = jdbcTemplate.query(sql, new Object[]{fechaInicio, fechaFin, dniInspector}, new InspectorRowMapper(jdbcTemplate));
        } else {
            inspectors = jdbcTemplate.query(sql, new Object[]{fechaInicio, fechaFin}, new InspectorRowMapper(jdbcTemplate));
        }
        logger.info("Inspectores encontrados: " + inspectors.size());
        return inspectors;
    }






    private RepresentanteEntidadPublica getRepresentante(Long representanteId) {
        String sql = "SELECT * FROM representante_entidad_publica WHERE id_representante = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{representanteId}, new RepresentanteRowMapper());
    }

    private static class InspectorRowMapper implements RowMapper<Inspector> {
        private final JdbcTemplate jdbcTemplate;

        public InspectorRowMapper(JdbcTemplate jdbcTemplate) {
            this.jdbcTemplate = jdbcTemplate;
        }

        @Override
        public Inspector mapRow(ResultSet rs, int rowNum) throws SQLException {
            Inspector inspector = new Inspector();
            inspector.setId_inspector(rs.getLong("id_inspector"));
            inspector.setNombres(rs.getString("nombres"));
            inspector.setApellidoPaterno(rs.getString("apellido_paterno"));
            inspector.setApellidoMaterno(rs.getString("apellido_materno"));
            inspector.setDni(rs.getString("dni"));
            inspector.setCorreo(rs.getString("correo"));
            inspector.setCelular(rs.getString("celular"));
            inspector.setInspecciones(new HashSet<>(getInspeccionesForInspector(inspector.getId_inspector())));
            return inspector;
        }

        private List<Inspeccion> getInspeccionesForInspector(Long inspectorId) {
            String sql = "SELECT * FROM inspeccion WHERE inspector_id = ?";
            return jdbcTemplate.query(sql, new Object[]{inspectorId}, new InspeccionRowMapper(jdbcTemplate));
        }
    }

    private static class InspeccionRowMapper implements RowMapper<Inspeccion> {
        private final JdbcTemplate jdbcTemplate;

        public InspeccionRowMapper(JdbcTemplate jdbcTemplate) {
            this.jdbcTemplate = jdbcTemplate;
        }

        @Override
        public Inspeccion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Inspeccion inspeccion = new Inspeccion();
            inspeccion.setId_inspeccion(rs.getLong("id_inspeccion"));
            inspeccion.setFecha(rs.getTimestamp("fecha").toLocalDateTime().toLocalDate());
            inspeccion.setHora(rs.getTimestamp("fecha").toLocalDateTime().toLocalTime());
            inspeccion.setResultado(rs.getBoolean("resultado"));
            inspeccion.setUbicacion(rs.getString("ubicacion"));
            inspeccion.setEmbarcacion(getEmbarcacionForInspeccion(inspeccion.getId_inspeccion()));
            inspeccion.setPescas(new HashSet<>(getPescasForInspeccion(inspeccion.getId_inspeccion())));
            return inspeccion;
        }

        private Embarcacion getEmbarcacionForInspeccion(Long inspeccionId) {
            String sql = "SELECT * FROM embarcacion WHERE id_embarcacion = (SELECT embarcacion_id FROM inspeccion WHERE id_inspeccion = ?)";
            return jdbcTemplate.queryForObject(sql, new Object[]{inspeccionId}, new EmbarcacionRowMapper());
        }

        private List<Pesca> getPescasForInspeccion(Long inspeccionId) {
            String sql = "SELECT * FROM pesca WHERE inspeccion_id = ?";
            return jdbcTemplate.query(sql, new Object[]{inspeccionId}, new PescaRowMapper(jdbcTemplate));
        }
    }

    private static class EmbarcacionRowMapper implements RowMapper<Embarcacion> {
        @Override
        public Embarcacion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Embarcacion embarcacion = new Embarcacion();
            embarcacion.setId_embarcacion(rs.getLong("id_embarcacion"));
            embarcacion.setMatricula(rs.getString("matricula"));
            embarcacion.setNombres(rs.getString("nombres"));
            embarcacion.setCelular(rs.getString("celular"));
            return embarcacion;
        }
    }

    private static class PescaRowMapper implements RowMapper<Pesca> {
        private final JdbcTemplate jdbcTemplate;

        public PescaRowMapper(JdbcTemplate jdbcTemplate) {
            this.jdbcTemplate = jdbcTemplate;
        }

        @Override
        public Pesca mapRow(ResultSet rs, int rowNum) throws SQLException {
            Pesca pesca = new Pesca();
            pesca.setId_pesca(rs.getLong("id_pesca"));
            pesca.setPeso(rs.getDouble("peso"));
            pesca.setVeda(rs.getBoolean("veda"));
            pesca.setFotos(getFotosForPesca(pesca.getId_pesca()));
            return pesca;
        }

        private Set<String> getFotosForPesca(Long pescaId) {
            String sql = "SELECT * FROM pesca_fotos WHERE pesca_id = ?";
            return new HashSet<>(jdbcTemplate.query(sql, new Object[]{pescaId}, (rs, rowNum) -> rs.getString("foto_url")));
        }
    }

    private static class RepresentanteRowMapper implements RowMapper<RepresentanteEntidadPublica> {
        @Override
        public RepresentanteEntidadPublica mapRow(ResultSet rs, int rowNum) throws SQLException {
            RepresentanteEntidadPublica representante = new RepresentanteEntidadPublica();
            representante.setId_representante(rs.getLong("id_representante"));
            representante.setNombre(rs.getString("nombre"));
            representante.setApellidoPaterno(rs.getString("apellido_paterno"));
            representante.setApellidoMaterno(rs.getString("apellido_materno"));
            representante.setEntidad(rs.getString("entidad"));
            return representante;
        }
    }
}