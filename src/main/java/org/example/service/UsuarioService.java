package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.DetalleUsuarioRequest;
import org.example.dto.DetalleUsuarioResponse;
import org.example.dto.CambioRolRequest;
import org.example.dto.UsuarioResponse;
import org.example.entity.DetalleUsuario;
import org.example.entity.Usuario;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.DetalleUsuarioRepository;
import org.example.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor // Genera un constructor con los atributos 'final' para la inyección de dependencias
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final DetalleUsuarioRepository detalleUsuarioRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @Transactional
    public DetalleUsuarioResponse createDetalleUsuario(
            Long usuarioId,
            DetalleUsuarioRequest request,
            Authentication authentication
    ) {
        Usuario destino = usuarioAutenticadoService.obtenerUsuarioAutorizado(usuarioId, authentication);

        // Se crea el detalle de usuario con todos los datos que se hayan puesto en el request si todo es correcto
        DetalleUsuario detalle = destino.getDetalleUsuario();
        if (detalle == null) {
            detalle = new DetalleUsuario();
            destino.asignarDetalleUsuario(detalle);
        }

        detalle.setCalle(request.getCalle());
        detalle.setNumero(request.getNumero());
        detalle.setPoblacion(request.getPoblacion());
        detalle.setProvincia(request.getProvincia());
        detalle.setTelefono(request.getTelefono());
        detalle.setCodigoPostal(request.getCodigoPostal());
        detalle.setComentarios(request.getComentarios());

        // Y se devuelve el DTO
        return toDetalleResponse(detalleUsuarioRepository.save(detalle));
    }

    @Transactional(readOnly = true) // Transacción de solo lectura (más eficiente para consultas)
    public DetalleUsuarioResponse findDetalleUsuario(Long usuarioId, Authentication authentication) {
        Usuario destino = usuarioAutenticadoService.obtenerUsuarioAutorizado(usuarioId, authentication);

        // Se devuelve el detalle o excepción dependiendo de su existencia o no
        DetalleUsuario detalle = destino.getDetalleUsuario();
        if (detalle == null) throw new ResourceNotFoundException("Este usuario no tiene datos de detalle");
        return toDetalleResponse(detalle);
    }

    @Transactional
    public void deleteDetalleUsuario(Long usuarioId, Authentication authentication) {
        Usuario destino = usuarioAutenticadoService.obtenerUsuarioAutorizado(usuarioId, authentication);
        DetalleUsuario detalle = destino.getDetalleUsuario();
        if (detalle == null) {
            throw new ResourceNotFoundException("Este usuario no tiene datos de detalle");
        }

        destino.setDetalleUsuario(null);
        detalleUsuarioRepository.delete(detalle);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findByNombre(String nombre, Authentication authentication) {
        usuarioAutenticadoService.comprobarAdministrador(authentication);
        if (nombre == null || nombre.isBlank()) {
            return List.of();
        }
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(this::toUsuarioResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll(Authentication authentication) {
        usuarioAutenticadoService.comprobarAdministrador(authentication);
        return usuarioRepository.findAll().stream()
                .map(this::toUsuarioResponse)
                .toList();
    }

    @Transactional
    public UsuarioResponse updateRol(Long id, CambioRolRequest request, Authentication authentication) {
        usuarioAutenticadoService.comprobarAdministrador(authentication);

        // Validación de seguridad para llamadas directas al service
        if (request == null || request.getRol() == null) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario con id " + id));
        usuario.setRol(request.getRol());
        return toUsuarioResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll(String nombre, Authentication authentication) {
        usuarioAutenticadoService.comprobarAdministrador(authentication);
        return nombre != null && !nombre.isBlank()
                ? findByNombre(nombre.trim(), authentication)
                : findAll(authentication);
    }



    // =================================================================================================================
    // MÉTODOS AUXILIARES PRIVADOS
    // =================================================================================================================

    private UsuarioResponse toUsuarioResponse(Usuario usuario) {
        return UsuarioResponse.builder()
                .id(usuario.getId())
                .email(usuario.getEmail())
                .dni(usuario.getDni())
                .nombre(usuario.getNombre())
                .apellidos(usuario.getApellidos())
                .rol(usuario.getRol())
                .activo(usuario.isActivo())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .fechaRegistro(usuario.getFechaRegistro())
                .build();
    }

    private DetalleUsuarioResponse toDetalleResponse(DetalleUsuario detalle) {
        return DetalleUsuarioResponse.builder()
                .id(detalle.getId())
                .usuarioId(detalle.getUsuario().getId())
                .calle(detalle.getCalle())
                .numero(detalle.getNumero())
                .poblacion(detalle.getPoblacion())
                .provincia(detalle.getProvincia())
                .telefono(detalle.getTelefono())
                .codigoPostal(detalle.getCodigoPostal())
                .comentarios(detalle.getComentarios())
                .build();
    }

}
