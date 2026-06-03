package com.proyecto.progress.infraestructure.entry_points;

import com.proyecto.progress.domain.model.NodoMapa;
import com.proyecto.progress.domain.usecase.NodoMapaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Expone las rutas para trabajar con nodos del mapa.
 *
 * Esta clase recibe peticiones del front para guardar, buscar,
 * actualizar y listar los puntos del recorrido.
 */
@RestController
@RequestMapping("/api/proyecto/nodomapa")
@RequiredArgsConstructor
public class NodoMapaController {

    private final NodoMapaUseCase nodoMapaUseCase;

    /**
     * Guarda un nuevo nodo del mapa.
     */
    @PostMapping("/save")
    public ResponseEntity<String> saveNodoMapa(@RequestBody NodoMapa nodoMapa) {
        try {
            String resultado = nodoMapaUseCase.guardarNodoMapa(nodoMapa);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.ok("Error al guardar el nodo: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al guardar el nodo");
        }
    }

    /**
     * Busca un nodo usando su id.
     */
    @GetMapping("/buscar/{id}")
    public ResponseEntity<NodoMapa> buscarPorId(@PathVariable Long id) {
        try {
            NodoMapa nodoMapa = nodoMapaUseCase.buscarPorId(id);
            if (nodoMapa != null) {
                return ResponseEntity.ok(nodoMapa);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Busca un nodo usando su codigo visible.
     */
    @GetMapping("/buscar-codigo/{codigoNodo}")
    public ResponseEntity<NodoMapa> buscarPorCodigoNodo(@PathVariable String codigoNodo) {
        try {
            NodoMapa nodoMapa = nodoMapaUseCase.buscarPorCodigoNodo(codigoNodo);
            if (nodoMapa != null) {
                return ResponseEntity.ok(nodoMapa);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Actualiza los datos de un nodo.
     */
    @PutMapping("/update")
    public ResponseEntity<String> updateNodoMapa(@RequestBody NodoMapa nodoMapa) {
        try {
            nodoMapaUseCase.actualizarNodoMapa(nodoMapa);
            return ResponseEntity.ok("NodoMapa actualizado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.ok("Error al actualizar el nodo: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al actualizar el nodo");
        }
    }

    /**
     * Elimina un nodo del sistema.
     */
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<String> eliminarNodoMapa(@PathVariable Long id) {
        try {
            String resultado = nodoMapaUseCase.eliminarNodoMapa(id);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.ok("Error al eliminar el nodo: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al eliminar el nodo");
        }
    }

    /**
     * Devuelve todos los nodos registrados.
     */
    @GetMapping("/listar")
    public ResponseEntity<List<NodoMapa>> listarNodosMapa() {
        return ResponseEntity.ok(nodoMapaUseCase.listarNodosMapa());
    }

    /**
     * Devuelve los nombres cientificos de plantas que todavia no tienen nodo.
     */
    @GetMapping("/plantas-disponibles")
    public ResponseEntity<List<String>> listarPlantasDisponibles() {
        return ResponseEntity.ok(nodoMapaUseCase.listarPlantasDisponibles());
    }
}
