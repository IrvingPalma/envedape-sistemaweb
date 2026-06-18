package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.MultipartInputStreamFileResource;
import org.inicio.sistemaweb.models.entities.Pesca;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Service
public class PescaServiceImpl implements PescaService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private S3Service s3Service;

    @Autowired
    private RestTemplate restTemplate;


    @Value("${fastapi.url}")
    private String fastApiUrl;

    private RowMapper<Pesca> pescaRowMapper = new RowMapper<Pesca>() {
        @Override
        public Pesca mapRow(ResultSet rs, int rowNum) throws SQLException {
            Pesca pesca = new Pesca();
            pesca.setId_pesca(rs.getLong("id_pesca"));
            pesca.setPeso(rs.getDouble("peso"));
            pesca.setVeda(rs.getBoolean("veda"));
            pesca.setActivo(rs.getInt("activo"));
            pesca.setInspeccionId(rs.getLong("inspeccion_id"));
            // Mapear fotos y multa si es necesario
            return pesca;
        }
    };

    @Override
    public Optional<Pesca> findById(Long id) {
        String sql = "SELECT * FROM pesca WHERE id_pesca = ?";
        List<Pesca> result = jdbcTemplate.query(sql, new Object[]{id}, pescaRowMapper);
        if (result.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.get(0));
        }
    }

    @Override
    public List<Pesca> findAll() {
        String sql = "SELECT * FROM pesca";
        return jdbcTemplate.query(sql, pescaRowMapper);
    }

    @Override
    public Long save(Pesca pesca) {
        String sqlPesca = "INSERT INTO pesca (inspeccion_id, peso, activo, veda) VALUES (?, ?, 1, null)";
        jdbcTemplate.update(sqlPesca, pesca.getInspeccionId(), pesca.getPeso());

        // Obtener el ID de la pesca insertada
        Long idPesca = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);

        return idPesca;
    }

    @Override
    public void update(Pesca pesca) {
        String sql = "UPDATE pesca SET peso = ?, veda = ?, activo = ?, inspeccion_id = ? WHERE id_pesca = ?";
        jdbcTemplate.update(sql, pesca.getPeso(), pesca.isVeda(), pesca.getActivo(), pesca.getInspeccionId(), pesca.getId_pesca());
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM pesca WHERE id_pesca = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    @Transactional
    public Map<String, Object> registrarFotos(Long pescaId, Long inspeccionId, List<MultipartFile> files) {
        Map<Long, Map<String, Object>> resultados = new HashMap<>();
        boolean successFound = false;
        Map<String, Object> resultadoPositivo = null;

        // Crear la carpeta en S3
        String folderName = "pescas/" + pescaId;
        s3Service.createFolder(folderName);
        System.out.println("fotos: " + files.size());

        for (MultipartFile file : files) {
            // Insertar un registro vacío en la tabla pesca_fotos
            String insertQuery = "INSERT INTO pesca_fotos (pesca_id) VALUES (?)";
            jdbcTemplate.update(insertQuery, pescaId);

            // Obtener el ID generado
            String selectQuery = "SELECT id FROM pesca_fotos WHERE pesca_id = ? ORDER BY id DESC LIMIT 1";
            Long fotoId = jdbcTemplate.queryForObject(selectQuery, new Object[]{pescaId}, Long.class);

            // Cambiar el nombre del archivo al ID generado
            String originalFilename = file.getOriginalFilename();
            String newFilename = fotoId.toString() + "." + getFileExtension(originalFilename);
            File newFile = new File(System.getProperty("java.io.tmpdir") + "/" + newFilename);
            try {
                file.transferTo(newFile);
            } catch (IOException e) {
                throw new RuntimeException("Error al transferir el archivo", e);
            }

            // Subir el archivo a S3
            String fileName = folderName + "/" + newFilename;
            String url = s3Service.uploadFile(newFile, fileName);

            // Actualizar el registro con la URL
            String updateQuery = "UPDATE pesca_fotos SET foto_url = ? WHERE id = ?";
            jdbcTemplate.update(updateQuery, url, fotoId);

            // Enviar la foto al servidor FastAPI para detección
            ResponseEntity<List> response = enviarFotoAFastAPI(newFile, newFilename);
            if (response.getStatusCode().is2xxSuccessful()) {
                List<Map<String, Object>> responseBody = response.getBody();
                if (responseBody != null && !responseBody.isEmpty()) {
                    Map<String, Object> firstResult = responseBody.get(0);
                    resultados.put(fotoId, firstResult);
                    if (Boolean.TRUE.equals(firstResult.get("result"))) {
                        successFound = true;
                        resultadoPositivo = firstResult;

                        // Procesar la imagen generada
                        String imageContentBase64 = (String) firstResult.get("image_content");
                        byte[] imageContent = Base64.getDecoder().decode(imageContentBase64);

                        // Guardar la nueva imagen en S3 con el mismo nombre que la imagen original
                        try (FileOutputStream fos = new FileOutputStream(newFile)) {
                            fos.write(imageContent);
                        } catch (IOException e) {
                            throw new RuntimeException("Error al escribir la nueva imagen en el sistema de archivos", e);
                        }
                        String newUrl = s3Service.uploadFile(newFile, fileName);
                        jdbcTemplate.update(updateQuery, newUrl, fotoId);

                        // Eliminar la imagen original del S3
                        s3Service.deleteFile(url);

                        // Reemplazar la URL en la respuesta
                        firstResult.put("foto_url", newUrl);
                    }
                }
            } else {
                throw new RuntimeException("Error al procesar la imagen en FastAPI: " + response.getBody());
            }
        }

        // Obtener el estado actual de la inspección
        String selectInspeccionQuery = "SELECT resultado FROM inspeccion WHERE id_inspeccion = ?";
        Integer inspeccionResultado = jdbcTemplate.queryForObject(selectInspeccionQuery, new Object[]{inspeccionId}, Integer.class);

        // Si se encontró un resultado positivo, generar la multa
        if (successFound) {
            if (resultadoPositivo != null) {
                String species = (String) resultadoPositivo.get("species");
                double monto = species.equals("Chitas") ? 1600 : 1500.5;
                Long especieId = species.equals("Chitas") ? 1L : 2L;
                String motivo = "Pesca de " + species + " en periodo de veda";
                String fotoUrl = (String) resultadoPositivo.get("foto_url");
                String insertMultaQuery = "INSERT INTO multa (activo,monto, fecha_emision, hora_emision, pesca_id, foto_url, motivo, id_especie) VALUES (1,?, NOW(), NOW(), ?, ?, ?, ?)";
                jdbcTemplate.update(insertMultaQuery, monto, pescaId, fotoUrl, motivo, especieId);

                // Obtener el ID generado de la multa
                String selectMultaIdQuery = "SELECT id_multa FROM multa WHERE pesca_id = ? ORDER BY id_multa DESC LIMIT 1";
                Long multaId = jdbcTemplate.queryForObject(selectMultaIdQuery, new Object[]{pescaId}, Long.class);

                // Actualizar el campo codigo en la tabla multa
                String codigo = "MULT" + multaId;
                String updateMultaQuery = "UPDATE multa SET codigo = ? WHERE id_multa = ?";
                jdbcTemplate.update(updateMultaQuery, codigo, multaId);

                // Actualizar la tabla inspeccion
                if (inspeccionResultado == null || inspeccionResultado == 0) {
                    String updateInspeccionQuery = "UPDATE inspeccion SET resultado = 1 WHERE id_inspeccion = ?";
                    jdbcTemplate.update(updateInspeccionQuery, inspeccionId);
                }

                // Actualizar la tabla pesca
                String updatePescaQuery = "UPDATE pesca SET veda = 1 WHERE id_pesca = ?";
                jdbcTemplate.update(updatePescaQuery, pescaId);

                return Map.of(
                        "species", resultadoPositivo.get("species"),
                        "count", resultadoPositivo.get("count"),
                        "result", resultadoPositivo.get("result"),
                        "foto_url", resultadoPositivo.get("foto_url")
                );
            }
        }

        // Si todos los resultados fueron negativos, actualizar pesca y posiblemente inspección
        String updatePescaQuery = "UPDATE pesca SET veda = 0 WHERE id_pesca = ?";
        jdbcTemplate.update(updatePescaQuery, pescaId);

        if (inspeccionResultado == null || inspeccionResultado == 0) {
            String updateInspeccionQuery = "UPDATE inspeccion SET resultado = 0 WHERE id_inspeccion = ?";
            jdbcTemplate.update(updateInspeccionQuery, inspeccionId);
        }

        return Map.of("result", false);
    }


    private ResponseEntity<List> enviarFotoAFastAPI(File file, String fileName) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new MultipartInputStreamFileResource(new FileInputStream(file), fileName));

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            return restTemplate.postForEntity(fastApiUrl + "/detect/", requestEntity, List.class);
        } catch (IOException e) {
            throw new RuntimeException("Error al enviar la imagen a FastAPI", e);
        }
    }

    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex == -1) ? "" : filename.substring(dotIndex + 1);
    }



}
