package com.proyecto.progress.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Representa una planta registrada en el sistema.
 *
 * Este objeto guarda la informacion botanica y visual que luego
 * se muestra en el catalogo y en los nodos del mapa.
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Planta {
    private Long id;
    private String nombreCientifico;
    private String nombreComun;
    private String morfologia;
    private String origen;
    private String tipoDeReproduccion;
    private String biodiversidad;
    private String beneficiosAmbientales;
    private String recomendacionesDeCuidado;
    private List<String> fotos;

}


