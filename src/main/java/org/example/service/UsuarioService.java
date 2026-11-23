package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.DetalleUsuarioRequest;
import org.example.dto.DetalleUsuarioResponse;
import org.example.dto.UsuarioResponse;
import org.example.entity.DetalleUsuario;
import org.example.entity.Rol;
import org.example.entity.Usuario;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.DetalleUsuarioRepository;
import org.example.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // Genera un constructor con los atributos 'final' para la inyección de dependencias
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final DetalleUsuarioRepository detalleUsuarioRepository;

    @Transactional
    public DetalleUsuarioResponse createDetalleUsuario(
            Long usuarioId,
            DetalleUsuarioRequest request,
            Authentication authentication
    ) {
        Usuario destino = obtenerUsuarioAutorizado(usuarioId, authentication);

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
        Usuario destino = obtenerUsuarioAutorizado(usuarioId, authentication);

        // Se devuelve el detalle o excepción dependiendo de su existencia o no
        DetalleUsuario detalle = destino.getDetalleUsuario();
        if (detalle == null) throw new ResourceNotFoundException("Este usuario no tiene datos de detalle");
        return toDetalleResponse(detalle);
    }

    @Transactional
    public void deleteDetalleUsuario(Long usuarioId, Authentication authentication) {
        Usuario destino = obtenerUsuarioAutorizado(usuarioId, authentication);
        DetalleUsuario detalle = destino.getDetalleUsuario();
        if (detalle == null) {
            throw new ResourceNotFoundException("Este usuario no tiene datos de detalle");
        }

        destino.setDetalleUsuario(null);
        detalleUsuarioRepository.delete(detalle);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findByNombre(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(this::toUsuarioResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll() {
        return usuarioRepository.findAll().stream()
                .map(this::toUsuarioResponse)
                .toList();
    }

    @Transactional
    public Optional<UsuarioResponse> updateRol(Long id, Rol nuevoRol) {
        return usuarioRepository.findById(id).map(usuario -> {
            usuario.setRol(nuevoRol);
            return toUsuarioResponse(usuarioRepository.save(usuario));
        });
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

    /**
     * Busca el usuario de la ruta y comprueba que quien llama sea ese usuario o ADMIN.
     * Se comparte entre las operaciones de crear, consultar y borrar el detalle.
     */
    private Usuario obtenerUsuarioAutorizado(Long usuarioId, Authentication authentication) {
        Usuario solicitante = usuarioRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario autenticado"
                ));

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        // Se comprueba antes de buscar el destino para no revelar si existe un ID ajeno.
        if (!esAdmin && !solicitante.getId().equals(usuarioId)) {
            throw new AccessDeniedException(
                    "No tienes permiso para acceder al detalle de otro usuario"
            );
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario con id " + usuarioId
                ));
    }

}
