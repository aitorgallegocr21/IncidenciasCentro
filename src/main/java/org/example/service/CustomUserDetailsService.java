package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Usuario;
import org.example.repository.UsuarioRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Busca en la base de datos la cuenta que Spring Security necesita autenticar. */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    /** Spring llama a este método con el email recibido durante el login. */
    @Override
    public Usuario loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales incorrectas"));
    }
}
