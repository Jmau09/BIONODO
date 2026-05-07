package com.proyecto.users.domain.usecase;


import com.proyecto.users.domain.exceptions.EmailAlreadyExistException;
import com.proyecto.users.domain.exceptions.EmailEmptyException;
import com.proyecto.users.domain.exceptions.IncorrectCredentialsException;
import com.proyecto.users.domain.exceptions.UserNotFoundException;
import com.proyecto.users.domain.model.Usuario;
import com.proyecto.users.domain.model.gateway.EncrypterGateway;
import com.proyecto.users.domain.model.gateway.UsuarioGateway;
import lombok.RequiredArgsConstructor;

import java.util.List;


/**
 * Reune la logica principal del manejo de usuarios.
 *
 * En esta clase se validan datos, se protege la contrasena y se
 * decide como debe responder el sistema antes de usar la base de datos.
 */
@RequiredArgsConstructor
public class UsuarioUseCase {
    private final UsuarioGateway usuarioGateway;
    private final EncrypterGateway encrypterGateway;


    /**
     * Valida la informacion del usuario y lo guarda si cumple las reglas.
     */
    public String guardarUsuario(Usuario usuario){
        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()){
            return "El email es obligatorio";
        }
        if (usuario.getNombre()==null || usuario.getNombre().trim().isEmpty()){
            return "El campo nombre es obligatorio";
        }
        if (usuario.getApellido()==null || usuario.getApellido().trim().isEmpty()){
            return "El campo apellido es obligatorio";
        }
        if (usuario.getEmail()==null || usuario.getEmail().trim().isEmpty()){
            return "El campo email es obligatorio";
        }
        if (usuario.getPassword()==null || usuario.getPassword().trim().isEmpty()){
            return "El campo password es obligatorio";
        }
        if (usuario.getEdad()==null || usuario.getEdad() <= 0){
            return "El campo edad es obligatorio y debe ser mayor que 0";
        }

        Usuario existente = usuarioGateway.buscarPorEmail(usuario.getEmail());
        if (existente!=null){
            throw new EmailAlreadyExistException("Ya existe un usuario con esa email");
        }

        usuario.setPassword(encrypterGateway.encrypt(usuario.getPassword()));
        usuarioGateway.guardarUsuario(usuario);
        Usuario usuarioGuardado = usuarioGateway.guardarUsuario(usuario);



        return "Usuario guardado correctamente";
    }

    /**
     * Busca un usuario usando su correo.
     */
    public Usuario buscarPorIdUsuario(String email) {
        try {
            Usuario usuario = usuarioGateway.buscarPorEmail(email);
            return usuario; // puede venir nulo si no existe
        } catch (Exception e) {
            System.out.println("Error al buscar usuario: " + e.getMessage());
            return null;
        }
    }


    /**
     * Elimina un usuario solo si ya existe en el sistema.
     */
    public void eliminarUsuario(String email) {
        try{
            Usuario usuario = usuarioGateway.buscarPorEmail(email);
            if(usuario==null){
                throw new UserNotFoundException("No existe usuario con el correo: " + email);
            }
            usuarioGateway.eliminarUsuario(email);
            System.out.println("Usuario eliminado con éxito: " + email);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
    }


    /**
     * Actualiza los datos de un usuario y conserva la contrasena anterior
     * cuando no se envia una nueva.
     */
    public Usuario actualizarUsuario(Usuario usuario) {
        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
            throw new EmailEmptyException("El email es obligatorio para actualizar");
        }

        Usuario usuarioExistente = usuarioGateway.buscarPorEmail(usuario.getEmail());
        if (usuarioExistente == null) {
            // Retorna null si no existe
            throw new UserNotFoundException("Usuario no encontrado");
        }

        // Mantener el ID original del usuario existente
        usuario.setEmail(usuarioExistente.getEmail());

        // Encriptar la contraseña solo si se envía una nueva
        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            String passwordEncrypt = encrypterGateway.encrypt(usuario.getPassword());
            usuario.setPassword(passwordEncrypt);
        } else {
            // Mantener la contraseña anterior si no se envía una nueva
            usuario.setPassword(usuarioExistente.getPassword());
        }

        // Actualizar en base de datos
        return usuarioGateway.actualizarUsuario(usuario);
    }


    /**
     * Verifica si un usuario puede iniciar sesion con sus credenciales.
     */
    public String loginUsuario(String email, String password) {

        Usuario usuarioLogueado = usuarioGateway.buscarPorEmail(email);

        if (usuarioLogueado == null) {
            throw new UserNotFoundException(
                    "No existe un usuario registrado con el email: " + email
            );
        }

        boolean passwordCorrecta = encrypterGateway.checkPass(password, usuarioLogueado.getPassword());

        if (!passwordCorrecta) {
            throw new IncorrectCredentialsException("La contraseña es incorrecta");
        }

        return "Credenciales correctas";
    }


    /**
     * Devuelve la lista completa de usuarios registrados.
     */
    public List<Usuario> listarUsuarios() {
        return usuarioGateway.listarUsuarios();
    }


}

