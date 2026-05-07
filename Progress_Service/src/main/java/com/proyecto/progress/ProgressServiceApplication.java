package com.proyecto.progress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de inicio del microservicio de progreso.
 *
 * Desde aqui se levantan las rutas y servicios que registran
 * avance, nodos desbloqueados e insignias del usuario.
 */
@SpringBootApplication
public class ProgressServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgressServiceApplication.class, args);
    }
}
