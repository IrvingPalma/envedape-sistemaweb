package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.services.StorageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/imagenes")
public class ImagenController {

    private final StorageService storageService;

    public ImagenController(StorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/inspectores")
    public List<String> listarImagenesInspectores() {
        return storageService.listFiles("inspectores/");
    }

    @GetMapping("/embarcaciones")
    public List<String> listarImagenesEmbarcaciones() {
        return storageService.listFiles("embarcaciones/");
    }
}
