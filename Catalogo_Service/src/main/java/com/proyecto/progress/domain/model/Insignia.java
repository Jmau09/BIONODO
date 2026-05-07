package com.proyecto.progress.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa una insignia que el sistema puede entregar.
 *
 * Estas insignias se usan para reconocer avances o logros
 * dentro del recorrido del usuario.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Insignia {
    private Long id;
    private String codigoInsignia;
    private String nombre;
    private String descripcion;
    private String imagenUrl;
}
