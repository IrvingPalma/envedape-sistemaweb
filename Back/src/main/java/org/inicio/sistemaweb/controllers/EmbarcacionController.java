package org.inicio.sistemaweb.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.inicio.sistemaweb.models.entities.Embarcacion;
import org.inicio.sistemaweb.models.entities.EmbarcacionDTO;
import org.inicio.sistemaweb.services.EmbarcacionService;
import org.inicio.sistemaweb.services.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/embarcaciones")
public class EmbarcacionController {

    private static final Logger logger = LoggerFactory.getLogger(EmbarcacionController.class);

    @Autowired
    private EmbarcacionService service;

    @Autowired
    private StorageService storageService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<List<Embarcacion>> listarTodasEmbarcaciones() {
        List<Embarcacion> embarcaciones = service.findAll();
        return ResponseEntity.ok(embarcaciones);
    }

    @GetMapping("/representante/{idRepresentante}")
    public ResponseEntity<List<Embarcacion>> listarEmbarcacionesPorRepresentante(@PathVariable Long idRepresentante) {
        List<Embarcacion> embarcaciones = service.findByRepresentanteId(idRepresentante);
        if (embarcaciones != null && !embarcaciones.isEmpty()) {
            return ResponseEntity.ok(embarcaciones);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }
    }

    @GetMapping("/inspector/{idInspector}")
    public ResponseEntity<List<Embarcacion>> listarEmbarcacionesPorInspector(@PathVariable Long idInspector) {
        List<Embarcacion> embarcaciones = service.findByInspectorId(idInspector);
        return ResponseEntity.ok(embarcaciones);
    }

    @GetMapping("/informacion/inspector/{inspectorId}")
    public ResponseEntity<List<EmbarcacionDTO>> getEmbarcacionesByInspectorId(@PathVariable Long inspectorId) {
        List<EmbarcacionDTO> embarcaciones = service.getEmbarcacionesByInspectorId(inspectorId);
        return ResponseEntity.ok(embarcaciones);
    }

    @PutMapping("/habilitar/{id}")
    public ResponseEntity<?> enableEmbarcacion(@PathVariable Long id) {
        Optional<Embarcacion> embarcacionOptional = service.findById(id);
        if (embarcacionOptional.isPresent()) {
            Embarcacion embarcacion = embarcacionOptional.get();
            if (embarcacion.getActivo() == 0) {
                embarcacion.setActivo(1);
                service.save(embarcacion);
                return ResponseEntity.ok(Map.of("success", true, "message", "Embarcación habilitada correctamente"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Embarcación ya está activa"));
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Embarcación no encontrada"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Optional<Embarcacion> embarcacionOptional = service.findById(id);
        if (embarcacionOptional.isPresent()) {
            return ResponseEntity.ok(embarcacionOptional.orElseThrow());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/buscar")
    public ResponseEntity<?> buscarEmbarcacion(@RequestBody Map<String, String> criterioBusqueda) {
        String cadena = criterioBusqueda.get("cadena");
        List<Embarcacion> embarcaciones = service.findByMatricula(cadena);

        if (embarcaciones == null || embarcaciones.isEmpty()) {
            embarcaciones = service.findByName("%" + cadena + "%");
        }

        if (embarcaciones != null && !embarcaciones.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", true, "data", embarcaciones));
        } else {
            return ResponseEntity.ok(Map.of("success", false, "reason", "Embarcación no encontrada"));
        }
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> create(@RequestPart("embarcacion") String embarcacionJson,
                                    @RequestPart("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        Embarcacion embarcacion;
        try {
            embarcacion = objectMapper.readValue(embarcacionJson, Embarcacion.class);
        } catch (IOException e) {
            logger.error("Error parsing embarcacion JSON", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Invalid JSON format for embarcacion"));
        }

        List<Embarcacion> embarcaciones = service.findByMatricula(embarcacion.getMatricula());
        if (embarcaciones != null && !embarcaciones.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Matrícula ya existente"));
        }

        embarcacion.setActivo(1);

        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));

        // Generate the file name and upload the file
        String fileName = "embarcaciones/" + UUID.randomUUID() + fileExtension;  // Use a UUID to avoid duplicate file names
        String imageUrl = storageService.uploadFile(file, fileName);
        embarcacion.setImageUrl(imageUrl);

        Embarcacion savedEmbarcacion = service.save(embarcacion);

        response.put("success", true);
        response.put("embarcacion", savedEmbarcacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestPart("embarcacion") String embarcacionJson,
                                    @RequestPart(value = "file", required = false) MultipartFile file,
                                    @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        Optional<Embarcacion> o = service.findById(id);

        if (!o.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Embarcación no encontrada"));
        }

        Embarcacion embarcacionDb = o.orElseThrow();
        logger.info("Received embarcacion JSON: {}", embarcacionJson);

        Embarcacion embarcacion;
        try {
            embarcacion = objectMapper.readValue(embarcacionJson, Embarcacion.class);
        } catch (IOException e) {
            logger.error("Error parsing embarcacion JSON", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Invalid JSON format"));
        }

        embarcacionDb.setCarga(embarcacion.getCarga());
        embarcacionDb.setMatricula(embarcacion.getMatricula());
        embarcacionDb.setNombres(embarcacion.getNombres());
        embarcacionDb.setTripulacion(embarcacion.getTripulacion());
        embarcacionDb.setCelular(embarcacion.getCelular());
        embarcacionDb.setRepresentanteId(embarcacion.getRepresentanteId());
        embarcacionDb.setInspectoresIds(embarcacion.getInspectoresIds());

        if (file != null) {
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));

            String oldImageUrl = embarcacionDb.getImageUrl();
            if (oldImageUrl != null && !oldImageUrl.isEmpty()) {
                storageService.deleteFile("embarcaciones/" + id + oldImageUrl.substring(oldImageUrl.lastIndexOf(".")));
            }

            String fileName = "embarcaciones/" + id + fileExtension;
            String imageUrl = storageService.uploadFile(file, fileName);
            embarcacionDb.setImageUrl(imageUrl);
        }

        service.save(embarcacionDb);
        response.put("success", true);
        response.put("embarcacion", embarcacionDb);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/eliminar")
    public ResponseEntity<?> remove(@RequestBody Embarcacion embarcacion) {
        Long id = embarcacion.getId_embarcacion();

        Optional<Embarcacion> embarcacionOptional = service.findById(id);
        if (embarcacionOptional.isPresent()) {
            Embarcacion embarcacion2 = embarcacionOptional.get();
            embarcacion2.setActivo(0);
            service.save(embarcacion2);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("reason", "Embarcación no encontrada");
            return ResponseEntity.ok(response);
        }
    }
}
