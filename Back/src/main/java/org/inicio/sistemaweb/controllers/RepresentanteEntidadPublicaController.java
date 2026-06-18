package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.models.entities.RepresentanteEntidadPublica;
import org.inicio.sistemaweb.services.RepresentanteEntidadPublicaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/representantes")
public class RepresentanteEntidadPublicaController {

    @Autowired
    private RepresentanteEntidadPublicaService service;

    @GetMapping
    public ResponseEntity<List<RepresentanteEntidadPublica>> listarTodosRepresentantes() {
        List<RepresentanteEntidadPublica> representantes = service.findAll();
        return ResponseEntity.ok(representantes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Optional<RepresentanteEntidadPublica> representanteOptional = service.findById(id);
        if (representanteOptional.isPresent()) {
            return ResponseEntity.ok(representanteOptional.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Representante no encontrado");
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody RepresentanteEntidadPublica representante) {
        service.save(representante);
        return ResponseEntity.status(HttpStatus.CREATED).body("Representante creado con éxito");
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestBody RepresentanteEntidadPublica representante, @PathVariable Long id) {
        Optional<RepresentanteEntidadPublica> o = service.findById(id);
        if (o.isPresent()) {
            representante.setId_representante(id);
            service.update(representante);
            return ResponseEntity.status(HttpStatus.OK).body("Representante actualizado con éxito");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Representante no encontrado");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
