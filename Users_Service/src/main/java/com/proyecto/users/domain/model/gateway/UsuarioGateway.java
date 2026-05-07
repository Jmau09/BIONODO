package com.proyecto.users.domain.model.gateway;

import com.proyecto.users.domain.model.Usuario;

import java.util.List;

/**
 * Define las operaciones basicas para trabajar con usuarios.
 *
 * Sirve como puente entre la logica del negocio y el acceso
 * real a la informacion guardada.
 */
public interface UsuarioGateway {
    Usuario guardarUsuario(Usuario usuario);
    Usuario actualizarUsuario(Usuario usuario);
    Usuario buscarPorEmail(String email);
    void eliminarUsuario(String email);
    List<Usuario> listarUsuarios();

}

