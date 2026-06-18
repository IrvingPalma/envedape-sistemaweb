package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Pesca;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PescaService {
    Optional<Pesca> findById(Long id);
    List<Pesca> findAll();
    Long save(Pesca pesca);
    void update(Pesca pesca);
    Map<String, Object> registrarFotos(Long pescaId, Long inspeccionId, List<MultipartFile> files);
    void delete(Long id);
}
