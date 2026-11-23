package org.example.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.dto.IncidenciaRequest;
import org.example.dto.IncidenciaResponse;
import org.example.entity.Incidencia;
import org.example.entity.Usuario;
import org.example.repository.IncidenciaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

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

    public List<IncidenciaResponse> findAll(Authentication authentication) {
        boolean puedeVerTodas = usuarioAutenticadoService.esTecnicoOAdmin(authentication);
        Usuario solicitante = usuarioAutenticadoService.obtenerUsuario(authentication);

        // Se guarda las listas de incidencias dependiendo de los permisos
        List<Incidencia> incidencias = puedeVerTodas
                ? incidenciaRepository.findAll()
                : incidenciaRepository.findByAutorId(solicitante.getId());

        // Por cada incidencia se crea el DTO y se devuelve la lista
        return incidencias.stream()
                .map(this::toIncidenciaResponse)
                .toList();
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
