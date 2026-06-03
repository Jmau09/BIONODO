package com.proyecto.users.infraestructure.entry_points;

import com.proyecto.users.domain.model.Usuario;
import com.proyecto.users.domain.usecase.UsuarioUseCase;
import com.proyecto.users.infraestructure.driver_adapter.jpa_repository.usuario.UsuarioData;
import com.proyecto.users.infraestructure.mapper.MapperUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Expone las rutas del microservicio de usuarios.
 *
 * Esta clase recibe las peticiones del front y las convierte en acciones
 * como guardar, buscar, actualizar o listar usuarios.
 */
@RestController
@RequestMapping("/api/proyecto/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioUseCase usuarioUseCase;
    private final MapperUsuario mapperUsuario;

    /**
     * Crea un nuevo usuario con la informacion enviada desde el front.
     */
    @PostMapping("/save")
    public ResponseEntity<String> saveUsuario(@RequestBody UsuarioData usuarioData) {
        try {
            Usuario usuario = mapperUsuario.toUsuario(usuarioData);
            String resultado = usuarioUseCase.guardarUsuario(usuario);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.ok(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al guardar el usuario");
        }
    }

    /**
     * Busca un usuario por su correo.
     */
    @GetMapping("buscar/{email}")
    public ResponseEntity<Usuario> buscarPorEmail(@PathVariable String email) {
        try {
            Usuario usuarioEncontrado = usuarioUseCase.buscarPorIdUsuario(email);
            if (usuarioEncontrado == null) {
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.ok(ocultarPassword(usuarioEncontrado));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Elimina un usuario usando el correo que llega en la URL.
     */
    @DeleteMapping("/eliminar/{email}")
    public ResponseEntity<String> eliminarUsuario(@PathVariable String email) {
        try {
            Usuario usuario = usuarioUseCase.buscarPorIdUsuario(email);
            if (usuario == null) {
                return ResponseEntity.ok("El usuario con el email:" + email + " no exite en la BD");
            }
            usuarioUseCase.eliminarUsuario(email);
            return ResponseEntity.ok("Usuario eliminado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.ok(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al eliminar el usuario");
        }
    }

    /**
     * Actualiza los datos de un usuario ya registrado.
     */
    @PutMapping("/update")
    public ResponseEntity<String> updateUsuario(@RequestBody UsuarioData usuarioData) {
        try {
            Usuario usuario = mapperUsuario.toUsuario(usuarioData);
            usuarioUseCase.actualizarUsuario(usuario);
            return ResponseEntity.ok("Usuario actualizado correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.ok(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al actualizar el usuario");
        }
    }

    /**
     * Devuelve la lista completa de usuarios registrados.
     */
    @GetMapping("/listar")
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(
                usuarioUseCase.listarUsuarios()
                        .stream()
                        .map(this::ocultarPassword)
                        .toList()
        );
    }

    /**
     * Evita exponer la contrasena cifrada en las respuestas del API.
     */
    private Usuario ocultarPassword(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        usuario.setPassword(null);
        return usuario;
    }
}
