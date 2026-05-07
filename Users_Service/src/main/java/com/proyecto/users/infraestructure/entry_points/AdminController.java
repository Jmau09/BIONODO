package com.proyecto.users.infraestructure.entry_points;

import com.proyecto.users.domain.model.Admin;
import com.proyecto.users.domain.model.Usuario;
import com.proyecto.users.domain.usecase.AdminUseCase;
import com.proyecto.users.domain.usecase.UsuarioUseCase;
import com.proyecto.users.infraestructure.driver_adapter.jpa_repository.admin.AdminData;
import com.proyecto.users.infraestructure.mapper.MapperAdmin;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Expone las rutas para administrar cuentas con permisos altos.
 *
 * Esta clase recibe peticiones del front y las convierte en acciones
 * como guardar, buscar, eliminar administradores y consultar usuarios.
 */
@RestController
@RequestMapping("/api/proyecto/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminUseCase adminUseCase;
    private final UsuarioUseCase usuarioUseCase;
    private final MapperAdmin mapperAdmin;

    /**
     * Crea un nuevo administrador en el sistema.
     */
    @PostMapping("/save")
    public ResponseEntity<String> saveAdmin(@RequestBody AdminData adminData) {
        try {
            Admin admin = mapperAdmin.toAdmin(adminData);
            String resultado = adminUseCase.guadarAdmin(admin);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.ok(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al guardar el administrador");
        }
    }

    /**
     * Busca un administrador usando su correo.
     */
    @GetMapping("buscar/{email}")
    public ResponseEntity<Admin> buscarAdminPorEmail(@PathVariable String email) {
        try {
            Admin adminEncontrado = adminUseCase.buscarAdmin(email);
            if (adminEncontrado == null) {
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.ok(adminEncontrado);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Elimina un administrador usando el correo enviado en la URL.
     */
    @DeleteMapping("/eliminar/{email}")
    public ResponseEntity<String> eliminarAdmin(@PathVariable String email) {
        try {
            Admin admin = adminUseCase.buscarAdmin(email);
            if (admin == null) {
                return ResponseEntity.ok("El admin con el email:" + email + " no exite en la BD");
            }
            adminUseCase.eliminarAdmin(email);
            return ResponseEntity.ok("Admin eliminado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.ok(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al eliminar el administrador");
        }
    }

    /**
     * Lista los usuarios para apoyo del panel administrativo.
     */
    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return usuarioUseCase.listarUsuarios();
    }
}
