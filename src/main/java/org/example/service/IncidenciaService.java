package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.CambioEstadoRequest;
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
        // Validaciones de seguridad
        usuarioAutenticadoService.comprobarUsuarioAutenticado(authentication);
        validarRequestIncidencia(request);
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
        usuarioAutenticadoService.comprobarUsuarioAutenticado(authentication);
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
        // Validaciones de seguridad por si se llama al servicio directamente sin pasar por el controlador
        validarId(id);
        usuarioAutenticadoService.comprobarUsuarioAutenticado(authentication);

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

    @Transactional
    public IncidenciaResponse updateEstado(
            Long id,
            CambioEstadoRequest request,
            Authentication authentication
    ) {
        // Validaciones de seguridad
        validarId(id);
        usuarioAutenticadoService.comprobarTecnicoOAdmin(authentication);
        if (request == null || request.getEstado() == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la incidencia con id " + id));

        // Existe la incidencia y se ejecuta la operación
        incidencia.setEstado(request.getEstado());
        return toIncidenciaResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional
    public void deleteById(Long id, Authentication authentication) {
        // Se valida que el usuario tenga una sesión activa y que el ID sea positivo
        validarId(id);
        usuarioAutenticadoService.comprobarUsuarioAutenticado(authentication);
        usuarioAutenticadoService.comprobarAdministrador(authentication);

        // Se guarda la incidencia si existe y luego se elimina
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró la incidencia con id " + id
                ));

        incidenciaRepository.delete(incidencia);
    }



    // =================================================================================================================
    // MÉTODOS AUXILIARES PRIVADOS
    // =================================================================================================================

    /** Valida los mismos límites del DTO para cubrir invocaciones directas al servicio. */
    private void validarRequestIncidencia(IncidenciaRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos de la incidencia son obligatorios");
        }
        if (request.getTitulo() == null || request.getTitulo().isBlank()
                || request.getTitulo().length() < 3 || request.getTitulo().length() > 120) {
            throw new IllegalArgumentException("El título debe tener entre 3 y 120 caracteres");
        }
        if (request.getDescripcion() == null || request.getDescripcion().isBlank()
                || request.getDescripcion().length() < 10 || request.getDescripcion().length() > 2000) {
            throw new IllegalArgumentException("La descripción debe tener entre 10 y 2000 caracteres");
        }
    }

    /** Evita consultas con identificadores nulos o fuera del rango válido. */
    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El id de la incidencia debe ser un número positivo");
        }
    }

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
