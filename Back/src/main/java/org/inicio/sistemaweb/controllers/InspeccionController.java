package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.models.entities.*;
import org.inicio.sistemaweb.services.InspeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/inspecciones")
public class InspeccionController {

    @Autowired
    private InspeccionService service;

    @GetMapping
    public ResponseEntity<List<Inspeccion>> listarTodasInspecciones() {
        List<Inspeccion> inspecciones = service.findAll();
        return ResponseEntity.ok(inspecciones);
    }
    @GetMapping("/porInspector")
    public ResponseEntity<List<InspeccionDTO>> listarInspeccionesPorInspector(
            @RequestParam Long inspectorId,
            @RequestParam(required = false, defaultValue = "mas_recientes") String filtro) {
        List<InspeccionDTO> inspecciones = service.listarInspeccionesPorInspector(inspectorId, filtro);
        return ResponseEntity.ok(inspecciones);
    }
    @PostMapping("/registrar")
    public ResponseEntity<InspeccionResponseDTO> registrarInspeccionYpesca(@RequestBody InspeccionRequestDTO inspeccionRequest) {
        InspeccionResponseDTO response = service.registrarInspeccionYpesca(inspeccionRequest);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Optional<Inspeccion> inspeccionOptional = service.findById(id);
        if (inspeccionOptional.isPresent()) {
            return ResponseEntity.ok(inspeccionOptional.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Inspección no encontrada");
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Inspeccion inspeccion) {
        service.save(inspeccion);
        return ResponseEntity.status(HttpStatus.CREATED).body("Inspección creada con éxito");
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestBody Inspeccion inspeccion, @PathVariable Long id) {
        Optional<Inspeccion> o = service.findById(id);
        if (o.isPresent()) {
            inspeccion.setId_inspeccion(id);
            service.update(inspeccion);
            return ResponseEntity.status(HttpStatus.OK).body("Inspección actualizada con éxito");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Inspección no encontrada");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/detalle/{id}")
    public ResponseEntity<?> getInspeccionDetalle(@PathVariable Long id) {
        InspeccionDetailDTO inspeccionDetail = service.getInspeccionDetalle(id);
        if (inspeccionDetail != null) {
            return ResponseEntity.ok(inspeccionDetail);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Inspección no encontrada");
    }


}
