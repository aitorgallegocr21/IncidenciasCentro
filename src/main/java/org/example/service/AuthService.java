package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.LoginRequest;
import org.example.dto.LoginResponse;
import org.example.dto.UsuarioRequest;
import org.example.dto.UsuarioResponse;
import org.example.entity.Rol;
import org.example.entity.Usuario;
import org.example.exception.DuplicateResourceException;
import org.example.mapper.UsuarioMapper;
import org.example.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Contiene las operaciones de autenticación, empezando por el registro. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /** Valida duplicados, cifra la contraseña y registra un usuario normal. */
    @Transactional
    public UsuarioResponse registrar(UsuarioRequest request) {
        comprobarRequest(request);

        // Si existe ya el email o el DNI en otro ususario, excepción
        if (usuarioRepository.existsByEmailIgnoreCase(request.getEmail()) ||
            usuarioRepository.existsByDniIgnoreCase(request.getDni())
        ) {
            throw new DuplicateResourceException("El email o el DNI ya están registrados");
        }

        // Se construye el usuario con la contraseña cifrada y el rol de usuario por defecto
        Usuario usuario = Usuario.builder()
                .email(request.getEmail())
                .dni(request.getDni())
                .nombre(request.getNombre())
                .apellidos(request.getApellidos())
                .fechaNacimiento(request.getFechaNacimiento())
                // La base de datos recibe el hash BCrypt, nunca la contraseña original.
                .password(passwordEncoder.encode(request.getPassword()))
                // El registro público no permite elegir un rol privilegiado.
                .rol(Rol.ROLE_USER)
                .activo(true)
                .build();

        // Se guarda y se devuelve el UsuarioResponse
        Usuario guardado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponse(guardado);
    }

    public LoginResponse login(LoginRequest request) {
        comprobarRequest(request);
        // El token de entrada aún no está autenticado; Spring verifica email y contraseña.
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        // Solo se emite un JWT después de que AuthenticationManager valide las credenciales.
        return new LoginResponse(jwtService.generarToken(authentication));
    }



    // =================================================================================================================
    // FUNCIONES AUXILIARES PRIVADAS
    // =================================================================================================================

    private static void comprobarRequest(Object request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos del usuario son obligatorios");
        }
    }

}
