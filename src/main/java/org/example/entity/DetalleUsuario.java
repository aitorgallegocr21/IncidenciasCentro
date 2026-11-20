package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "detalles_usuario",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_detalles_usuario_id", columnNames = "usuario_id")
        }
)
public class DetalleUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La calle es obligatoria")
    @Size(min = 2, max = 120, message = "La calle debe tener entre 2 y 120 caracteres")
    @Pattern(
            regexp = "^[\\p{L}0-9 .,'ºª/\\-]+$",
            message = "La calle contiene caracteres no válidos"
    )
    @Column(nullable = false, length = 120)
    private String calle;

    @NotBlank(message = "El número es obligatorio")
    @Size(max = 20, message = "El número no puede superar los 20 caracteres")
    @Pattern(
            regexp = "^[0-9A-Za-zºª/\\- ]+$",
            message = "El número de vía no tiene un formato válido"
    )
    @Column(nullable = false, length = 20)
    private String numero;

    @NotBlank(message = "La población es obligatoria")
    @Size(min = 2, max = 80, message = "La población debe tener entre 2 y 80 caracteres")
    @Pattern(
            regexp = "^[\\p{L}0-9 '\\-]+$",
            message = "La población contiene caracteres no válidos"
    )
    @Column(nullable = false, length = 80)
    private String poblacion;

    @NotBlank(message = "La provincia es obligatoria")
    @Size(min = 2, max = 60, message = "La provincia debe tener entre 2 y 60 caracteres")
    @Pattern(
            regexp = "^[\\p{L} '\\-]+$",
            message = "La provincia solo puede contener letras, espacios, apóstrofes o guiones"
    )
    @Column(nullable = false, length = 60)
    private String provincia;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(
            regexp = "^(?:\\+34)?[6789][0-9]{8}$",
            message = "El teléfono debe ser un número español válido (9 dígitos empezando por 6, 7, 8 o 9, opcionalmente con +34)"
    )
    @Column(nullable = false, length = 15)
    private String telefono;

    @NotBlank(message = "El código postal es obligatorio")
    @Size(min = 5, max = 5, message = "El código postal debe tener exactamente 5 dígitos")
    @Pattern(
            regexp = "^(?:0[1-9]|[1-4][0-9]|5[0-2])[0-9]{3}$",
            message = "El código postal debe ser un código postal español válido (01000-52999)"
    )
    @Column(name = "codigo_postal", nullable = false, length = 5)
    private String codigoPostal;

    @Size(max = 500, message = "Los comentarios no pueden superar los 500 caracteres")
    @Column(length = 500)
    private String comentarios;

    @JsonIgnore // Evita bucles infinitos al serializar a JSON
    @NotNull(message = "El detalle debe pertenecer a un usuario")
    // LAZY: no carga el usuario hasta que se llama a getUsuario(); optional=false: relación obligatoria
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    // Define la columna FK (usuario_id) en esta tabla detalles_usuario
    @JoinColumn(
            name = "usuario_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_detalle_usuario")
    )
    private Usuario usuario;

}
