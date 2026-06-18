package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.models.entities.Pesca;
import org.inicio.sistemaweb.services.PescaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/pescas")
public class PescaController {

    @Autowired
    private PescaService service;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Pesca pesca) {
        Long idPesca = service.save(pesca);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "id", idPesca));
    }


    @GetMapping
    public ResponseEntity<List<Pesca>> listarTodasPescas() {
        List<Pesca> pescas = service.findAll();
        return ResponseEntity.ok(pescas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Optional<Pesca> pescaOptional = service.findById(id);
        if (pescaOptional.isPresent()) {
            return ResponseEntity.ok(pescaOptional.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Pesca no encontrada");
    }
    @PostMapping("/subir")
    public ResponseEntity<?> subirFotos(@RequestParam("files") List<MultipartFile> files, @RequestParam("pescaId") Long pescaId, @RequestParam("inspeccionId") Long inspeccionId) {
        long startTime = System.nanoTime();
        try {
            // Imprimir los IDs en la consola

            Map<String, Object> resultado = service.registrarFotos(pescaId, inspeccionId, files);
            long endTime = System.nanoTime();  // Captura el tiempo final
            long durationInSeconds = (endTime - startTime) / 1_000_000_000;  // Convierte la duración a segundos
            System.out.println("Tiempo total en segundos: " + durationInSeconds);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error al subir las fotos: " + e.getMessage());
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestBody Pesca pesca, @PathVariable Long id) {
        Optional<Pesca> o = service.findById(id);
        if (o.isPresent()) {
            pesca.setId_pesca(id);
            service.update(pesca);
            return ResponseEntity.status(HttpStatus.OK).body("Pesca actualizada con éxito");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Pesca no encontrada");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
