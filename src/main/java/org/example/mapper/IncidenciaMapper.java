package org.example.mapper;

import org.example.dto.IncidenciaResponse;
import org.example.entity.Incidencia;
import org.example.entity.Usuario;
import org.springframework.stereotype.Component;

/** Convierte entidades Incidencia en respuestas públicas. */
@Component
public class IncidenciaMapper {

    public IncidenciaResponse toResponse(Incidencia incidencia) {
        Usuario autor = incidencia.getAutor();
        return IncidenciaResponse.builder()
                .id(incidencia.getId())
                .titulo(incidencia.getTitulo())
                .descripcion(incidencia.getDescripcion())
                .fechaCreacion(incidencia.getFechaCreacion())
                .fechaResolucion(incidencia.getFechaResolucion())
                .estado(incidencia.getEstado())
                .autorId(autor.getId())
                .autorNombre(autor.getNombre())
                .autorEmail(autor.getEmail())
                .build();
    }
}
