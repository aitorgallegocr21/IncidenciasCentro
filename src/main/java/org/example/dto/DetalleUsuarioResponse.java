package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO de salida para devolver los datos del detalle de usuario en la API
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleUsuarioResponse {
    private Long id;
    private Long usuarioId;
    private String calle;
    private String numero;
    private String poblacion;
    private String provincia;
    private String telefono;
    private String codigoPostal;
    private String comentarios;
}
