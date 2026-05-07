package com.proyecto.progress.infraestructure.entry_points.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
/**
 * Representa los datos que llegan cuando se quiere registrar una insignia.
 */
public class DesbloquearInsigniaRequest {

    private String emailUsuario;
    private String codigoInsignia;
}
