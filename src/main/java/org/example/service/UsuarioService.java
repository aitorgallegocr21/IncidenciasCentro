package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.DetalleUsuarioRequest;
import org.example.dto.DetalleUsuarioResponse;
import org.example.dto.UsuarioResponse;
import org.example.entity.DetalleUsuario;
import org.example.entity.Rol;
import org.example.entity.Usuario;
import org.example.repository.DetalleUsuarioRepository;
import org.example.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // Genera un constructor con los atributos 'final' para la inyección de dependencias
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final DetalleUsuarioRepository detalleUsuarioRepository;

    @Transactional // Abre una transacción de BD; si algo falla hace rollback automático
    public Optional<DetalleUsuarioResponse> createDetalleUsuario(Long usuarioId, DetalleUsuarioRequest request) {
        // Si el usuario no existe, devuelve un Optional.empty()
        return usuarioRepository.findById(usuarioId).map(usuario -> {
            DetalleUsuario destino = usuario.getDetalleUsuario();
            if (destino == null) {
                // Crea nuevo Detalle y vincula las claves foráneas para que no queden nulas con la función de Usuario
                destino = new DetalleUsuario();
                usuario.asignarDetalleUsuario(destino);
            }
            destino.setCalle(request.getCalle());
            destino.setNumero(request.getNumero());
            destino.setPoblacion(request.getPoblacion());
            destino.setProvincia(request.getProvincia());
            destino.setTelefono(request.getTelefono());
            destino.setCodigoPostal(request.getCodigoPostal());
            destino.setComentarios(request.getComentarios());

            DetalleUsuario guardado = detalleUsuarioRepository.save(destino);
            return toDetalleResponse(guardado);
        });
    }

    @Transactional(readOnly = true) // Transacción de solo lectura (más eficiente para consultas)
    public Optional<DetalleUsuarioResponse> findDetalleUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .map(Usuario::getDetalleUsuario)
                .map(this::toDetalleResponse);
    }

    @Transactional
    public boolean deleteDetalleUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId).map(usuario -> {
            DetalleUsuario detalleUsuario = usuario.getDetalleUsuario();
            if (detalleUsuario == null) return false;
            usuario.setDetalleUsuario(null);
            detalleUsuarioRepository.delete(detalleUsuario);
            return true;
        }).orElse(false);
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



    // Métodos auxiliares para convertir entidades JPA en DTOs seguros de respuesta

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
