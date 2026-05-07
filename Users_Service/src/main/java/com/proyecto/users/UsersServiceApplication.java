package com.proyecto.users;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de inicio del microservicio de usuarios.
 *
 * Desde aqui Spring Boot levanta las rutas y servicios encargados
 * de manejar usuarios, administradores y autenticacion.
 */
@SpringBootApplication
public class UsersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsersServiceApplication.class, args);
    }

}
