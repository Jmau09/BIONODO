package com.proyecto.progress.infraestructure.driver_adapter.jpa_repository.nodomapa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio JPA para consultar y guardar nodos del mapa.
 */
public interface NodoMapaDataJpaRepository extends JpaRepository<NodoMapaData, Long> {

    Optional<NodoMapaData> findByCodigoNodo(String codigoNodo);

    Optional<NodoMapaData> findByNombreCientificoPlantaIgnoreCase(String nombreCientificoPlanta);
}
