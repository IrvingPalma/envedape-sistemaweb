package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.RepresentanteEntidadPublica;

import java.util.List;
import java.util.Optional;

public interface RepresentanteEntidadPublicaService {
    Optional<RepresentanteEntidadPublica> findById(Long id);
    List<RepresentanteEntidadPublica> findAll();
    void save(RepresentanteEntidadPublica representante);
    void update(RepresentanteEntidadPublica representante);
    void delete(Long id);
}
