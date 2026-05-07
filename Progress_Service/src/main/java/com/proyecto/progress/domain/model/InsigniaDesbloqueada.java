package com.proyecto.progress.domain.model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Representa una insignia obtenida por un usuario.
 *
 * Sirve para guardar el logro alcanzado y la fecha en la que fue entregado.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InsigniaDesbloqueada {
    private Long id;
    private String emailUsuario;
    private String codigoInsignia;
    private LocalDateTime fechaObtencion;
}
