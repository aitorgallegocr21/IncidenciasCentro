package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.EstadoIncidencia;

import java.time.LocalDateTime;

// DTO de salida para devolver los datos de una incidencia sin exponer la entidad JPA completa
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaResponse {
    private Long id;
    private String titulo;
    private String descripcion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaResolucion;
    private EstadoIncidencia estado;
    private Long autorId;
    private String autorNombre;
    private String autorEmail;
}
