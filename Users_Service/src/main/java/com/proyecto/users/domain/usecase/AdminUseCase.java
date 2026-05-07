package com.proyecto.users.domain.usecase;

import com.proyecto.users.domain.exceptions.AdminNotFoundException;
import com.proyecto.users.domain.exceptions.EmailAlreadyExistException;
import com.proyecto.users.domain.exceptions.IncorrectCredentialsException;
import com.proyecto.users.domain.model.Admin;
import com.proyecto.users.domain.model.gateway.AdminGateway;
import com.proyecto.users.domain.model.gateway.EncrypterGateway;
import lombok.RequiredArgsConstructor;

/**
 * Reune la logica principal del manejo de administradores.
 *
 * Aqui se validan datos, se protege la contrasena y se decide
 * que hacer antes de guardar o consultar informacion.
 */
@RequiredArgsConstructor
public class AdminUseCase {

    private final AdminGateway adminGateway;
    private final EncrypterGateway encrypterGateway;

    /**
     * Revisa los datos del administrador y lo guarda si todo esta correcto.
     */
    public String guadarAdmin(Admin admin) {
        if (admin.getEmail() == null || admin.getEmail().trim().isEmpty()) {
            return "El email es obligatorio";
        }
        if (admin.getPassword() == null || admin.getPassword().trim().isEmpty()) {
            return "El campo password es obligatorio";
        }

        Admin existente = adminGateway.buscarPorEmail(admin.getEmail());
        if (existente != null) {
            throw new EmailAlreadyExistException("Ya existe un admin con esa email");
        }

        admin.setPassword(encrypterGateway.encrypt(admin.getPassword()));
        adminGateway.guardarAdmin(admin);

        return "Admin guardado correctamente";
    }

    /**
     * Busca un administrador a partir de su correo.
     */
    public Admin buscarAdmin (String email) {
        try {
            Admin admin = adminGateway.buscarPorEmail(email);
            return admin; // puede venir nulo si no existe
        } catch (Exception e) {
            System.out.println("Error al buscar usuario: " + e.getMessage());
            return null;
        }
    }

    /**
     * Elimina un administrador solo si ya existe en el sistema.
     */
    public void eliminarAdmin(String email) {
        try{
            Admin admin= adminGateway.buscarPorEmail(email);
            if(admin==null){
                throw new AdminNotFoundException("No existe un admin con el correo: " + email);
            }
            adminGateway.eliminarAdmin(email);
            System.out.println("Admin eliminado con éxito: " + email);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
    }


    /**
     * Verifica si el administrador puede iniciar sesion.
     */
    public String loginAdmin(String email, String password) {

        Admin adminLogueado = adminGateway.buscarPorEmail(email);

        if (adminLogueado == null) {
            throw new AdminNotFoundException(
                    "No existe un admin registrado con el email: " + email
            );
        }

        boolean passwordCorrecta = encrypterGateway.checkPass(password, adminLogueado.getPassword());

        if (!passwordCorrecta) {
            throw new IncorrectCredentialsException("La contraseña es incorrecta");
        }

        return "Credenciales correctas"; // <- mantener así
    }


}
