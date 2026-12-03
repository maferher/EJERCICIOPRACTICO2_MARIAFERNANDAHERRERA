package com.luciernaga.cine.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @author mafer
 */
@Data
@Entity
@Table(name = "funcion")
public class Funcion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pelicula_id", nullable = false)
    private Pelicula pelicula;

    @NotBlank(message = "La sala es obligatoria.")
    @Size(max = 50, message = "La sala no puede superar 50 caracteres.")
    @Column(nullable = false, length = 50)
    private String sala;

    @NotNull(message = "La fecha y hora son obligatorias.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "La capacidad es obligatoria.")
    @Min(value = 1, message = "La capacidad debe ser mayor a 0.")
    @Column(nullable = false, columnDefinition = "SMALLINT UNSIGNED")
    private Integer capacidad;

    @Column(nullable = false)
    private boolean activa = true;
}
