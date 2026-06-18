package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.models.entities.*;
import org.inicio.sistemaweb.services.EspecieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/especies")
public class EspecieController {

    @Autowired
    private EspecieService especieService;

    @GetMapping
    public List<EspecieConPeriodoVeda> listarEspecies(@RequestParam(defaultValue = "mas_cercanas") String filtro) {
        return especieService.listarEspeciesConPeriodoVeda(filtro);
    }

    @GetMapping("/todas")
    public List<EspecieDTO> getAllEspecies() {
        return especieService.getAllEspecies();
    }

    @GetMapping("/favoritas/{inspectorId}")
    public List<EspecieDTO> getFavoritasByInspectorId(@PathVariable Long inspectorId) {
        return especieService.getFavoritasByInspectorId(inspectorId);
    }

    @GetMapping("/mes/{month}")
    public List<EspecieVedaDTO> getEspeciesByVedaMonth(@PathVariable int month) {
        return especieService.findEspeciesByVedaMonth(month);
    }

    @PostMapping("/favoritas")
    public ResponseEntity<Map<String, Object>> gestionarFavorita(@RequestBody FavoritaRequest request) {
        boolean resultado = especieService.gestionarFavorita(request.getInspectorId(), request.getEspecieId(), request.isFavorita());
        Map<String, Object> response = new HashMap<>();
        response.put("success", resultado);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EspecieDTO2> getEspecieById(@PathVariable int id, @RequestParam Long inspectorId) {
        EspecieDTO2 especie = especieService.getEspecieById(id, inspectorId);
        if (especie != null) {
            return ResponseEntity.ok(especie);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }





}