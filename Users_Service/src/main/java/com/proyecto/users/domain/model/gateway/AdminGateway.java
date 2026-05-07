package com.proyecto.users.domain.model.gateway;

import com.proyecto.users.domain.model.Admin;

import java.util.List;

/**
 * Define las operaciones basicas para trabajar con administradores.
 *
 * Esta interfaz describe lo que se puede hacer con un administrador
 * sin entrar todavia en detalles de base de datos.
 */
public interface AdminGateway {

    Admin guardarAdmin(Admin admin);

    Admin buscarPorEmail(String email);
    void eliminarAdmin(String email);

    List<Admin> listarAdmins();
}
