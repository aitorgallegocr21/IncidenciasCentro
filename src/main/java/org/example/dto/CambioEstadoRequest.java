package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.EstadoIncidencia;

// DTO de entrada para cambiar el estado de una incidencia en PATCH /incidencias/{id}/estado
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoIncidencia estado;

}
