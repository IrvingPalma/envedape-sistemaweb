package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.models.entities.Embarcacion;
import org.inicio.sistemaweb.models.entities.Inspector;
import org.inicio.sistemaweb.models.entities.Multa;
import org.inicio.sistemaweb.models.entities.MultaDTO;
import org.inicio.sistemaweb.services.EmbarcacionService;
import org.inicio.sistemaweb.services.InspectorService;
import org.inicio.sistemaweb.services.MultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/multas")
public class MultaController {

    @Autowired
    private MultaService service;

    @Autowired
    private InspectorService inspectorService;

    @Autowired
    private EmbarcacionService embarcacionService;

    @GetMapping
    public ResponseEntity<List<MultaDTO>> listarTodasMultas(
            @RequestParam(required = false) String dniInspector,
            @RequestParam(required = false) String matriculaEmbarcacion) {

        List<MultaDTO> multas;
        if (dniInspector != null && !dniInspector.isEmpty()) {
            Optional<Inspector> inspector = inspectorService.findByDni(dniInspector).stream().findFirst();
            if (inspector.isPresent()) {
                multas = service.findByInspectorId(inspector.get().getId_inspector());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
            }
        } else if (matriculaEmbarcacion != null && !matriculaEmbarcacion.isEmpty()) {
            Optional<Embarcacion> embarcacion = embarcacionService.findByMatricula(matriculaEmbarcacion).stream().findFirst();
            if (embarcacion.isPresent()) {
                multas = service.findByEmbarcacionId(embarcacion.get().getId_embarcacion());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
            }
        } else {
            multas = service.findAll();
        }
        return ResponseEntity.ok(multas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Optional<MultaDTO> multaOptional = service.findById(id);
        if (multaOptional.isPresent()) {
            return ResponseEntity.ok(multaOptional.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Multa no encontrada");
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody MultaDTO multaDTO) {
        Multa multa = new Multa();
        multa.setMonto(multaDTO.getMonto());
        multa.setFechaEmision(multaDTO.getFechaEmision());
        multa.setHoraEmision(multaDTO.getHoraEmision());
        multa.setMotivo(multaDTO.getMotivo());
        multa.setPescaId(multaDTO.getPescaId());
        multa.setFotoUrl(multaDTO.getFotoUrl());
        multa.setActivo(multaDTO.getActivo());
        multa.setCodigo("MULT" + multa.getId_multa());
        service.save(multa);
        return ResponseEntity.status(HttpStatus.CREATED).body("Multa creada con éxito");
    }

    // MultaController.java
    @GetMapping("/detalle/{id}")
    public ResponseEntity<?> getMultaDetalle(@PathVariable Long id) {
        Optional<MultaDTO> multaOptional = service.findById(id);
        if (multaOptional.isPresent()) {
            return ResponseEntity.ok(multaOptional.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Multa no encontrada");
    }



    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestBody MultaDTO multaDTO, @PathVariable Long id) {
        Optional<MultaDTO> o = service.findById(id);
        if (o.isPresent()) {
            Multa multa = new Multa();
            multa.setId_multa(id);
            multa.setMonto(multaDTO.getMonto());
            multa.setFechaEmision(multaDTO.getFechaEmision());
            multa.setHoraEmision(multaDTO.getHoraEmision());
            multa.setMotivo(multaDTO.getMotivo());
            multa.setPescaId(multaDTO.getPescaId());
            multa.setFotoUrl(multaDTO.getFotoUrl());
            multa.setActivo(multaDTO.getActivo());
            multa.setCodigo("MULT" + id);
            service.update(multa);
            return ResponseEntity.status(HttpStatus.OK).body("Multa actualizada con éxito");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Multa no encontrada");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/inspector/{dni}")
    public ResponseEntity<List<MultaDTO>> getMultasByInspectorDni(@PathVariable String dni) {
        Optional<Inspector> inspector = inspectorService.findByDni(dni).stream().findFirst();
        if (inspector.isPresent()) {
            List<MultaDTO> multas = service.findByInspectorId(inspector.get().getId_inspector());
            return ResponseEntity.ok(multas);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }
    }

    @GetMapping("/embarcacion/{matricula}")
    public ResponseEntity<List<MultaDTO>> getMultasByEmbarcacionMatricula(@PathVariable String matricula) {
        Optional<Embarcacion> embarcacion = embarcacionService.findByMatricula(matricula).stream().findFirst();
        if (embarcacion.isPresent()) {
            List<MultaDTO> multas = service.findByEmbarcacionId(embarcacion.get().getId_embarcacion());
            return ResponseEntity.ok(multas);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }
    }
}
