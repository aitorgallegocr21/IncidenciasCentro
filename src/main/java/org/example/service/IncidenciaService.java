package org.example.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.dto.IncidenciaRequest;
import org.example.dto.IncidenciaResponse;
import org.example.entity.Incidencia;
import org.example.entity.Usuario;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.IncidenciaRepository;
import org.example.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public IncidenciaResponse createIncidencia(IncidenciaRequest request, String email) {
        // Primero se valida el usuario, que exista
        Usuario autor = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario autenticado"
                ));

        // Se crea la incidencia con el autor
        Incidencia incidencia = Incidencia.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .autor(autor)
                .build();

        // Se devuelve el DTO de Incidencia
        return toIncidenciaResponse(incidenciaRepository.save(incidencia));
    }



    // Métodos auxiliares para convertir entidades JPA en DTOs seguros de respuesta

    private IncidenciaResponse toIncidenciaResponse(Incidencia incidencia) {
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
