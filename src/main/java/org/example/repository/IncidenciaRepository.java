package org.example.repository;

import org.example.entity.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    // Devuelve las incidencias creadas por un usuario concreto.
    List<Incidencia> findByAutorId(Long autorId);

}
