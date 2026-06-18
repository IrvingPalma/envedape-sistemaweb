package org.inicio.sistemaweb.services;

import org.inicio.sistemaweb.models.entities.Inspector;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface InspectorService {


     List<Inspector> findAll() ;

     Optional<Inspector> findById(Long id) ;

     List<Inspector> findByCorreo(String correo);
     List<Inspector> findByDni(String dni);

     List<Inspector> findByCadena(String cadena);

     void save(Inspector inspector);

     void update(Inspector inspector);
     void update2(Inspector inspector);
     void updateInspectorEmbarcaciones(Long inspectorId, Set<Long> embarcacionesIds);

     void delete(Long id);
     void addEmbarcacionToInspector(Long inspectorId, Long embarcacionId);
     void disable(Long id);

}
