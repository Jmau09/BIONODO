package com.proyecto.progress.infraestructure.entry_points.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
/**
 * Representa los datos que llegan cuando se quiere desbloquear un nodo.
 */
public class DesbloquearNodoRequest {

    private String emailUsuario;
    private String codigoNodo;
}
