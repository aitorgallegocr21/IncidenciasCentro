package org.example.mapper;

import org.example.dto.UsuarioResponse;
import org.example.entity.Usuario;
import org.springframework.stereotype.Component;

/** Convierte entidades Usuario en respuestas públicas sin incluir la contraseña. */
@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario usuario) {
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
}
