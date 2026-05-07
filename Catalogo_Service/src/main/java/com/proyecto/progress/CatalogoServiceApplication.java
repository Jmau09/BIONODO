package com.proyecto.progress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de inicio del microservicio de catalogo.
 *
 * Desde aqui se levantan las rutas y servicios que manejan plantas,
 * nodos e insignias dentro de BIONODO.
 */
@SpringBootApplication
public class CatalogoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogoServiceApplication.class, args);
    }

}
