package com.proyecto.progress.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa un punto del mapa relacionado con una planta.
 *
 * Sirve para ubicar especies dentro del campus y conectar el
 * recorrido fisico con la informacion digital.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class NodoMapa {

    private Long id;
    private String codigoNodo;
    private String nombreNodo;
    private Double posicionX;
    private Double posicionY;
    private String videoUrl;
    private String nombreCientificoPlanta;
}
