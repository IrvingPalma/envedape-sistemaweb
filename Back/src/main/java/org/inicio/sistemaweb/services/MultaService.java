package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Multa;
import org.inicio.sistemaweb.models.entities.MultaDTO;

import java.util.List;
import java.util.Optional;

public interface MultaService {
    Optional<MultaDTO> findById(Long id);

    void save(Multa multa);
    void update(Multa multa);
    void delete(Long id);
    List<MultaDTO> findByInspectorId(Long inspectorId);

 List<MultaDTO> findByEmbarcacionId(Long embarcacionId);

 List<MultaDTO> findAll();


}
