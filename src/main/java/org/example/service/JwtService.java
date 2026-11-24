package org.example.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.entity.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/** Crea los JWT que la API devuelve después de un login correcto. */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;
    private final String issuer;

    public JwtService(
            @Value("${jwt.secret}") String secretBase64,
            @Value("${jwt.expiration}") long expirationMillis,
            @Value("${jwt.issuer}") String issuer
    ) {
        // La propiedad está en Base64; se decodifica para reconstruir la misma clave usada al validar tokens.
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
        this.expirationMillis = expirationMillis;
        this.issuer = issuer;
    }

    /** Firma un token con la identidad y los roles del usuario que Spring autenticó. */
    public String generarToken(Authentication authentication) {
        // El principal es Usuario porque CustomUserDetailsService devuelve esa entidad.
        Usuario usuario = (Usuario) authentication.getPrincipal();
        Instant ahora = Instant.now();
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).filter(Objects::nonNull)
                // Spring Security también puede añadir autoridades técnicas como FACTOR_PASSWORD.
                .filter(authority -> authority.startsWith("ROLE_"))
                .toList();

        assert usuario != null;
        // Los claims identifican al usuario y fijan quién emitió el token y cuándo caduca.
        return Jwts.builder()
                .issuer(issuer)
                .subject(authentication.getName())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusMillis(expirationMillis)))
                .claim("id", usuario.getId())
                .claim("roles", roles)
                .claim("nombre", usuario.getNombre())
                // La firma permite detectar si alguien altera el contenido del token.
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }
}
