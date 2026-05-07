package com.proyecto.users.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * Representa a una persona registrada en la plataforma.
 *
 * Aqui se guardan los datos basicos que el sistema usa
 * para identificar al usuario y permitir su acceso.
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Usuario {
    private String email;
    private String nombre;
    private String apellido;
    private String telefono;
    private String password;
    private Integer edad;

}
