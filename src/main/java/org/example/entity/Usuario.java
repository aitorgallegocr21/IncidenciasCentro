package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.apache.logging.log4j.util.Lazy;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

// En entidades JPA usamos @Getter/@Setter en vez de @Data para evitar bucles en relaciones
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder // Permite construir objetos con Usuario.builder()...build()
@Entity
@Table(
        // Restricciones con nombre para su correcta ubicación en la BD
        name = "usuarios",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_usuarios_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_usuarios_dni", columnNames = "dni")
        }
)
// Implementa UserDetails para que Spring Security pueda autenticar a Usuario directamente
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // En la entidad validamos longitud compatible con el hash BCrypt (60 chars).
    // La complejidad de la contraseña en texto plano se valida en el DTO de entrada.
    @JsonIgnore
    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 8, max = 255, message = "La contraseña debe tener al menos 8 caracteres")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "El email debe tener un dominio válido (ej. usuario@centro.es)"
    )
    @Size(max = 150, message = "El email no puede superar los 150 caracteres")
    @Column(nullable = false, length = 150)
    private String email;

    @NotBlank(message = "El DNI/NIE es obligatorio")
    @Size(min = 9, max = 9, message = "El DNI/NIE debe tener exactamente 9 caracteres")
    @Pattern(
            regexp = "^(?:[0-9]{8}|[XYZxyz][0-9]{7})[TRWAGMYFPDXBNJZSQVHLCKEtrwagmyfpdxbnjzsqvhlcke]$",
            message = "El DNI o NIE no tiene un formato válido"
    ) // Patrón válido para DNI y NIE
    @Column(nullable = false, length = 9)
    private String dni;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres")
    @Pattern(
            regexp = "^[\\p{L} '\\-]+$",
            message = "El nombre solo puede contener letras, espacios, apóstrofes o guiones"
    )
    @Column(nullable = false, length = 60)
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres")
    @Pattern(
            regexp = "^[\\p{L} '\\-]+$",
            message = "Los apellidos solo pueden contener letras, espacios, apóstrofes o guiones"
    )
    @Column(nullable = false, length = 100)
    private String apellidos;

    @NotNull(message = "El rol es obligatorio")
    @Enumerated(EnumType.STRING) // Guarda el Enum como String en vez de números
    @Column(nullable = false, length = 20)
    @Builder.Default // Por defecto ROLE_USER
    private Rol rol = Rol.ROLE_USER;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual")
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    @Builder.Default // Por defecto activo
    private boolean activo = true;

    // No se puede actualizar tras el alta
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_ultima_modificacion", nullable = false)
    private LocalDateTime fechaUltimaModificacion;

    @Valid // Propaga la validación al detalle
    // mappedBy: la FK está en DetalleUsuario.usuario; cascade=ALL: guarda/borra el detalle junto al usuario; orphanRemoval=true: borra el detalle si se desvincula (null)
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private DetalleUsuario detalleUsuario;

    @OneToMany(mappedBy = "autor", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Incidencia> incidencias;

    // Función auxiliar para mantener sincronizada la relación bidireccional 1:1
    public void asignarDetalleUsuario(DetalleUsuario detalle) {
        this.detalleUsuario = detalle;
        if (detalle != null) detalle.setUsuario(this);
    }



    // FUNCIONES PARA ACTUALIZAR O INSTANCIAR DATOS AUTOMÁTICOS

    // Se ejecuta automáticamente antes de insertar un nuevo usuario
    @PrePersist
    protected void onCreate() {
        normalizarDatos();
        if (this.rol == null) this.rol = Rol.ROLE_USER;
        this.fechaRegistro = LocalDateTime.now();
        this.fechaUltimaModificacion = LocalDateTime.now();
    }

    // Se ejecuta automáticamente antes de actualizar un usuario existente
    @PreUpdate
    protected void onUpdate() {
        normalizarDatos();
        this.fechaUltimaModificacion = LocalDateTime.now();
    }

    // Normaliza los email y dni al formato clásico de cada uno de ellos
    private void normalizarDatos() {
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase();
        }
        if (this.dni != null) {
            this.dni = this.dni.trim().toUpperCase();
        }
    }



    // FUNCIONES DE UserDetails (Spring Security) — @JsonIgnore evita exponerlas si se serializa Usuario

    @JsonIgnore
    @NullMarked // No acepta ni devuelve null
    @Override
    // Devuelve los permisos/roles del usuario en el formato que espera Spring Security
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(rol.name()));
    }

    @JsonIgnore
    @NullMarked
    @Override
    // Identificador de login: en esta app el usuario inicia sesión con su email
    public String getUsername() {
        return this.email;
    }

    @JsonIgnore
    @Override
    // Indica si la cuenta no ha caducado (no gestionamos caducidad de cuentas)
    public boolean isAccountNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    // Indica si la cuenta no está bloqueada
    public boolean isAccountNonLocked() {
        return true;
    }

    @JsonIgnore
    @Override
    // Indica si la contraseña no ha caducado
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    // Si activo = false, Spring Security rechaza el login automáticamente
    public boolean isEnabled() {
        return this.activo;
    }

}
