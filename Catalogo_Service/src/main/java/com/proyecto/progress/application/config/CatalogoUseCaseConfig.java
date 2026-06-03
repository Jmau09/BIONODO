package com.proyecto.progress.application.config;

import com.proyecto.progress.domain.model.gateway.ArchivoGateway;
import com.proyecto.progress.domain.model.gateway.InsigniaGateway;
import com.proyecto.progress.domain.model.gateway.NodoMapaGateway;
import com.proyecto.progress.domain.model.gateway.PlantaGateway;
import com.proyecto.progress.domain.usecase.InsigniaUseCase;
import com.proyecto.progress.domain.usecase.NodoMapaUseCase;
import com.proyecto.progress.domain.usecase.PlantaUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/**
 * Conecta los casos de uso del microservicio de catalogo.
 */
public class CatalogoUseCaseConfig {//por cada caso de uso se agrega eso
    @Bean //indicar a spring que esa clase es un componente
    //por cada caso de uso se agrega eso
    public PlantaUseCase plantaUseCase(
            PlantaGateway plantaGateway,
            ArchivoGateway archivoGateway,
            NodoMapaGateway nodoMapaGateway
    ) {
        return new PlantaUseCase(plantaGateway, archivoGateway, nodoMapaGateway);
    }

    @Bean
    public NodoMapaUseCase nodoMapaUseCase(NodoMapaGateway nodoMapaGateway, PlantaGateway plantaGateway)  {
        return new NodoMapaUseCase(nodoMapaGateway, plantaGateway);
    }
    @Bean
    public InsigniaUseCase insigniaUseCase(InsigniaGateway insigniaGateway) {
        return new InsigniaUseCase(insigniaGateway);
    }





}
