package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Rol;

// DTO de entrada para cambiar el rol de un usuario en PATCH /usuarios/{id}/rol
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioRolRequest {

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;

}
