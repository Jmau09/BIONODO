package com.proyecto.progress.domain.model.gateway;



import com.proyecto.progress.domain.model.InsigniaDesbloqueada;

import java.util.List;

/**
 * Define las operaciones para guardar y consultar insignias obtenidas.
 */
public interface InsigniaDesbloqueadaGateway {

    InsigniaDesbloqueada save(InsigniaDesbloqueada insigniaDesbloqueada);

    InsigniaDesbloqueada findByEmailUsuarioAndCodigoInsignia(String emailUsuario, String codigoInsignia);

    List<InsigniaDesbloqueada> findByEmailUsuario(String emailUsuario);

    long countByEmailUsuario(String emailUsuario);
}
