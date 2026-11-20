package org.example.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// DTO de entrada para recibir y validar los datos de registro/creación de usuario
@Data // Genera getters, setters, equals, hashCode y toString (seguro en DTOs sin relaciones JPA)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequest {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "El email debe tener un dominio válido (ej. usuario@centro.es)"
    )
    @Size(max = 150, message = "El email no puede superar los 150 caracteres")
    private String email;

    @NotBlank(message = "El DNI/NIE es obligatorio")
    @Size(min = 9, max = 9, message = "El DNI/NIE debe tener exactamente 9 caracteres")
    @Pattern(
            regexp = "^(?:[0-9]{8}|[XYZxyz][0-9]{7})[TRWAGMYFPDXBNJZSQVHLCKEtrwagmyfpdxbnjzsqvhlcke]$",
            message = "El DNI o NIE no tiene un formato válido"
    )
    private String dni;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres")
    @Pattern(
            regexp = "^[\\p{L} '\\-]+$",
            message = "El nombre solo puede contener letras, espacios, apóstrofes o guiones"
    )
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres")
    @Pattern(
            regexp = "^[\\p{L} '\\-]+$",
            message = "Los apellidos solo pueden contener letras, espacios, apóstrofes o guiones"
    )
    private String apellidos;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual")
    private LocalDate fechaNacimiento;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String password;

}
