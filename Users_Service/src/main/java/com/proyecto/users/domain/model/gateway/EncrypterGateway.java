package com.proyecto.users.domain.model.gateway;

/**
 * Define las operaciones para proteger y validar contrasenas.
 *
 * Gracias a esta interfaz, la logica del sistema no depende
 * directamente de una libreria especifica de seguridad.
 */
public interface EncrypterGateway {
    //en los puertos se implementan los metodos para realizar la conexion

    String encrypt (String password);

    boolean checkPass (String passUser, String passBD);


}
