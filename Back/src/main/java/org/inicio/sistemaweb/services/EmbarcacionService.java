package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Embarcacion;
import org.inicio.sistemaweb.models.entities.EmbarcacionDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface EmbarcacionService {

   List<Embarcacion> findAll();

    Optional<Embarcacion> findById(Long id);

   Embarcacion save(Embarcacion embarcacion);

    List<EmbarcacionDTO> getEmbarcacionesByInspectorId(Long inspectorId);
   void deleteById(Long id);
    void update(Embarcacion embarcacion);
    List<Embarcacion> findByInspectorId(Long idInspector);

     List<Embarcacion> findByMatricula(String matricula);

    List<Embarcacion> findByRepresentanteId(Long idRepresentante);

     List<Embarcacion> findByName(String nombres);

    List<Embarcacion> findAllById(List<Long> ids);

}
