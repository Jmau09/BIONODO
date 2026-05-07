package com.proyecto.users.infraestructure.security;

import com.proyecto.users.domain.model.gateway.EncrypterGateway;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
/**
 * Implementa la proteccion de contrasenas usando BCrypt.
 *
 * Gracias a esta clase, las claves no se guardan en texto plano y pueden
 * compararse de forma segura cuando alguien inicia sesion.
 */
@Service
public class EncrypterGatewayImpl implements EncrypterGateway {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String encrypt(String password) {

        return encoder.encode(password);
    }

    @Override
    public boolean checkPass(String passUser, String passBD) {
        return encoder.matches(passUser, passBD);
    }

}
