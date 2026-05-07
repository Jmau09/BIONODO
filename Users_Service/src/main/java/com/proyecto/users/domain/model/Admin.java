package com.proyecto.users.domain.model;

import lombok.*;

/**
 * Representa a una cuenta con permisos de administracion.
 *
 * Este objeto guarda los datos minimos que el sistema necesita
 * para reconocer a quien puede gestionar el contenido.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Admin {
    private String email;
    private String password;
}
