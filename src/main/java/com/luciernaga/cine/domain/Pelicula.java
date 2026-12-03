package com.luciernaga.cine.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import lombok.Data;

/**
 *
 * @author mafer
 */
@Data
@Entity
@Table(name = "pelicula")
public class Pelicula implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio.")
    @Size(max = 150, message = "El título no puede superar 150 caracteres.")
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "El género es obligatorio.")
    @Size(max = 80, message = "El género no puede superar 80 caracteres.")
    @Column(nullable = false, length = 80)
    private String genero;

    @NotNull(message = "La duración es obligatoria.")
    @Min(value = 1, message = "La duración debe ser mayor a 0.")
    @Column(name = "duracion_min", nullable = false, columnDefinition = "SMALLINT UNSIGNED")
    private Integer duracionMin;

    @NotBlank(message = "La sinopsis es obligatoria.")
    @Size(max = 1000, message = "La sinopsis no puede superar 1000 caracteres.")
    @Column(nullable = false, length = 1000)
    private String sinopsis;

    @Column(nullable = false)
    private boolean activa = true;
}
