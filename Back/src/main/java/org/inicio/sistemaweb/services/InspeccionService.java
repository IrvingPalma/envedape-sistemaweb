package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface InspeccionService {
    Optional<Inspeccion> findById(Long id);
    List<Inspeccion> findAll();
    void save(Inspeccion inspeccion);
    void update(Inspeccion inspeccion);
    InspeccionResponseDTO registrarInspeccionYpesca(InspeccionRequestDTO inspeccionRequest);
    List<InspeccionDTO> listarInspeccionesPorInspector(Long inspectorId, String filtro) ;
    void delete(Long id);
    InspeccionDetailDTO getInspeccionDetalle(Long id);
}
