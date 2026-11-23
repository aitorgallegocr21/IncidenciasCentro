package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.IncidenciaRequest;
import org.example.dto.IncidenciaResponse;
import org.example.entity.Incidencia;
import org.example.entity.Usuario;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.IncidenciaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Transactional
    public IncidenciaResponse createIncidencia(IncidenciaRequest request, Authentication authentication) {
        Usuario autor = usuarioAutenticadoService.obtenerUsuario(authentication);

        // Se crea la incidencia con el autor
        Incidencia incidencia = Incidencia.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .autor(autor)
                .build();

        // Se devuelve el DTO de Incidencia
        return toIncidenciaResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> findAll(Authentication authentication) {
        boolean puedeVerTodas = usuarioAutenticadoService.esTecnicoOAdmin(authentication);

        // Se guarda la lista de incidencias dependiendo de los permisos
        List<Incidencia> incidencias = puedeVerTodas
                ? incidenciaRepository.findAll()
                : incidenciaRepository.findByAutorId(
                        usuarioAutenticadoService.obtenerUsuario(authentication).getId()
                );

        // Por cada incidencia se crea el DTO y se devuelve la lista
        return incidencias.stream()
                .map(this::toIncidenciaResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidenciaResponse findById(Long id, Authentication authentication) {
        // Primero comprobamos si existe (404 si no)
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró la incidencia con id " + id
                ));

        // Si es USER, solo puede consultar incidencias de las que sea autor
        if (!usuarioAutenticadoService.esTecnicoOAdmin(authentication)) {
            Usuario solicitante = usuarioAutenticadoService.obtenerUsuario(authentication);
            if (!incidencia.getAutor().getId().equals(solicitante.getId())) {
                throw new AccessDeniedException(
                        "No tienes permiso para acceder a esta incidencia"
                );
            }
        }

        return toIncidenciaResponse(incidencia);
    }



    // =================================================================================================================
    // MÉTODOS AUXILIARES PRIVADOS
    // =================================================================================================================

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
