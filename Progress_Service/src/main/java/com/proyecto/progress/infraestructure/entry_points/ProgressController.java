package com.proyecto.progress.infraestructure.entry_points;

import com.proyecto.progress.domain.model.InsigniaDesbloqueada;
import com.proyecto.progress.domain.model.NodoDesbloqueado;
import com.proyecto.progress.domain.model.ResumenProgreso;
import com.proyecto.progress.domain.usecase.ProgressUseCase;
import com.proyecto.progress.infraestructure.entry_points.dto.ApiResponse;
import com.proyecto.progress.infraestructure.entry_points.dto.DesbloquearInsigniaRequest;
import com.proyecto.progress.infraestructure.entry_points.dto.DesbloquearNodoRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Expone las rutas del microservicio de progreso.
 *
 * Esta clase recibe peticiones del front relacionadas con avance,
 * insignias y resumen del recorrido de cada usuario.
 */
@RestController
@RequestMapping("/api/proyecto/progreso")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressUseCase progressUseCase;

    /**
     * Marca un nodo como desbloqueado para un usuario.
     */
    @PostMapping("/nodo/desbloquear")
    public ResponseEntity<ApiResponse<NodoDesbloqueado>> desbloquearNodo(
            @RequestBody DesbloquearNodoRequest request) {

        NodoDesbloqueado nodoDesbloqueado = progressUseCase.desbloquearNodo(
                request.getEmailUsuario(),
                request.getCodigoNodo()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Nodo desbloqueado correctamente",
                        nodoDesbloqueado
                )
        );
    }

    /**
     * Registra una insignia para un usuario.
     */
    @PostMapping("/insignia/desbloquear")
    public ResponseEntity<ApiResponse<InsigniaDesbloqueada>> desbloquearInsignia(
            @RequestBody DesbloquearInsigniaRequest request) {

        InsigniaDesbloqueada insigniaDesbloqueada = progressUseCase.desbloquearInsignia(
                request.getEmailUsuario(),
                request.getCodigoInsignia()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Insignia desbloqueada correctamente",
                        insigniaDesbloqueada
                )
        );
    }

    /**
     * Devuelve todos los nodos desbloqueados por un usuario.
     */
    @GetMapping("/usuario/{emailUsuario}/nodos")
    public ResponseEntity<ApiResponse<List<NodoDesbloqueado>>> obtenerNodosPorUsuario(
            @PathVariable String emailUsuario) {

        List<NodoDesbloqueado> nodos = progressUseCase.obtenerNodosPorUsuario(emailUsuario);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Listado de nodos desbloqueados",
                        nodos
                )
        );
    }

    /**
     * Devuelve todas las insignias desbloqueadas por un usuario.
     */
    @GetMapping("/usuario/{emailUsuario}/insignias")
    public ResponseEntity<ApiResponse<List<InsigniaDesbloqueada>>> obtenerInsigniasPorUsuario(
            @PathVariable String emailUsuario) {

        List<InsigniaDesbloqueada> insignias = progressUseCase.obtenerInsigniasPorUsuario(emailUsuario);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Listado de insignias desbloqueadas",
                        insignias
                )
        );
    }

    /**
     * Devuelve un resumen general del avance del usuario.
     */
    @GetMapping("/usuario/{emailUsuario}/resumen")
    public ResponseEntity<ApiResponse<ResumenProgreso>> obtenerResumen(
            @PathVariable String emailUsuario,
            @RequestParam(defaultValue = "40") int totalNodos) {

        ResumenProgreso resumen = progressUseCase.obtenerResumen(emailUsuario, totalNodos);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Resumen de progreso obtenido correctamente",
                        resumen
                )
        );
    }

    /**
     * Convierte errores simples en respuestas claras para el front.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        false,
                        ex.getMessage(),
                        null
                )
        );
    }

    /**
     * Devuelve 500 solo cuando ocurre un fallo interno inesperado.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGeneralException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(
                        false,
                        "Error interno en el servidor: " + ex.getMessage(),
                        null
                ));
    }
}
