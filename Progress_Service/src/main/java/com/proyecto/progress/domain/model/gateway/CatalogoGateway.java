package com.proyecto.progress.domain.model.gateway;


/**
 * Define las consultas minimas que progreso necesita hacer al catalogo.
 */
public interface CatalogoGateway {

    boolean existeNodoPorCodigo(String codigoNodo);

    boolean existeInsigniaPorCodigo(String codigoInsignia);
}
