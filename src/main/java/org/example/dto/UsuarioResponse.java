package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Rol;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data   // Como no son entidades y no hay relaciones se puede usar @Data para generar los getters y setters
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String email;
    private String dni;
    private String nombre;
    private String apellidos;
    private Rol rol;
    private boolean activo;
    private LocalDate fechaNacimiento;
    private LocalDateTime fechaRegistro;
}
