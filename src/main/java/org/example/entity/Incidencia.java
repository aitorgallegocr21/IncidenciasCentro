package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

// En entidades JPA usamos @Getter/@Setter en vez de @Data para evitar bucles en relaciones
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder // Permite construir objetos con Incidencia.builder()...build()
@Entity
@Table(name = "incidencias")
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 120, message = "El título debe tener entre 3 y 120 caracteres")
    @Column(nullable = false, length = 120)
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10, max = 2000, message = "La descripción debe tener entre 10 y 2000 caracteres")
    @Column(nullable = false, length = 2000)
    private String descripcion;

    // Se asigna automáticamente al crear la incidencia y no se modifica después
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_resolucion")
    @Builder.Default // Por defecto null
    private LocalDateTime fechaResolucion = null;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING) // Guarda el Enum como texto ('ABIERTA', 'EN_PROCESO', 'RESUELTA')
    @Column(nullable = false, length = 20)
    @Builder.Default // Estado inicial por defecto al usar Incidencia.builder()
    private EstadoIncidencia estado = EstadoIncidencia.ABIERTA;

    @NotNull(message = "El autor no puede estar vacío")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false, foreignKey = @ForeignKey(name = "fk_incidencia_autor"))
    private Usuario autor;



    // FUNCIONES PARA ACTUALIZAR O INSTANCIAR DATOS AUTOMÁTICOS

    // Se ejecuta automáticamente antes de insertar una nueva incidencia en BD
    @PrePersist
    protected void onCreate() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = EstadoIncidencia.ABIERTA;
        }
    }

    // Actualiza la fecha de resolución de cada incidencia cuando se resuelve
    @PreUpdate
    protected void onUpdate() {
        if (this.estado == EstadoIncidencia.RESUELTA) {
            if (this.fechaResolucion == null) {
                this.fechaResolucion = LocalDateTime.now();
            }
        } else {
            this.fechaResolucion = null;
        }
    }

}
