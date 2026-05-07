package com.proyecto.progress.domain.model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Resume el estado general del avance de un usuario.
 *
 * Aqui se concentra la informacion mas importante del recorrido:
 * cuantos nodos lleva, cuanto ha avanzado y cuantas insignias tiene.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResumenProgreso {
    private String emailUsuario;
    private int totalNodos;
    private int nodosDesbloqueados;
    private double porcentajeProgreso;
    private int insigniasDesbloqueadas;
}
