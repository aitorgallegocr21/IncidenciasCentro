package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Usuario;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

/** Utilidades comunes para consultar al usuario autenticado y comprobar sus roles. */
@Service
@RequiredArgsConstructor
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    /** Busca en la base de datos al usuario que corresponde a la autenticación actual. */
    public Usuario obtenerUsuario(Authentication authentication) {
        return usuarioRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario autenticado"
                ));
    }

    /** Comprueba si la autenticación tiene el rol de administrador. */
    public boolean esAdmin(Authentication authentication) {
        return tieneRol(authentication, "ROLE_ADMIN");
    }

    /** Comprueba si puede realizar operaciones reservadas a técnicos y administradores. */
    public boolean esTecnicoOAdmin(Authentication authentication) {
        return tieneRol(authentication, "ROLE_TECNICO") || esAdmin(authentication);
    }

    /** Busca un usuario de la ruta y permite acceder solo al propio usuario o a ADMIN. */
    public Usuario obtenerUsuarioAutorizado(Long usuarioId, Authentication authentication) {
        Usuario solicitante = obtenerUsuario(authentication);

        // Se valida antes de buscar el destino para no revelar si existe un ID ajeno.
        if (!esAdmin(authentication) && !solicitante.getId().equals(usuarioId)) {
            throw new AccessDeniedException(
                    "No tienes permiso para acceder al detalle de otro usuario"
            );
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario con id " + usuarioId
                ));
    }

    private boolean tieneRol(Authentication authentication, String rol) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> rol.equals(authority.getAuthority()));
    }
}
