package com.proyecto.progress.infraestructure.entry_points;

import com.proyecto.progress.domain.model.Planta;
import com.proyecto.progress.domain.usecase.PlantaUseCase;
import com.proyecto.progress.infraestructure.driver_adapter.jpa_repository.planta.PlantaData;
import com.proyecto.progress.infraestructure.mapper.MapperPlanta;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Expone las rutas para crear, buscar, actualizar y listar plantas.
 *
 * Esta clase recibe peticiones del front y las envia a la logica
 * principal encargada del catalogo botanico.
 */
@RestController
@RequestMapping("/api/proyecto/planta")
@RequiredArgsConstructor
public class PlantaController {

    private final PlantaUseCase plantaUseCase;
    private final MapperPlanta mapperPlanta;

    /**
     * Guarda una planta cuando llega en formato JSON.
     */
    @PostMapping("/save")
    public ResponseEntity<String> savePlanta(@RequestBody PlantaData plantaData) {
        try {
            Planta planta = mapperPlanta.toPlanta(plantaData);
            String resultado = plantaUseCase.guardarPlanta(planta);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.ok(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al guardar la planta");
        }
    }

    /**
     * Busca una planta por su nombre cientifico.
     */
    @GetMapping("/buscar/{nombreCientifico}")
    public ResponseEntity<Planta> buscarPorNombreCientifico(@PathVariable String nombreCientifico) {
        try {
            Planta plantaEncontrada = plantaUseCase.buscarPorNombre(nombreCientifico);
            if (plantaEncontrada != null) {
                return ResponseEntity.ok(plantaEncontrada);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Elimina una planta existente.
     */
    @DeleteMapping("/eliminar/{nombreCientifico}")
    public ResponseEntity<String> eliminarPlanta(@PathVariable String nombreCientifico) {
        try {
            plantaUseCase.eliminarPlanta(nombreCientifico);
            return ResponseEntity.ok("Planta eliminada exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.ok("Error al eliminar la planta: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al eliminar la planta");
        }
    }

    /**
     * Actualiza una planta usando la informacion enviada desde el front.
     */
    @PutMapping("/update")
    public ResponseEntity<String> updatePlanta(@RequestBody PlantaData plantaData) {
        try {
            Planta planta = mapperPlanta.toPlanta(plantaData);
            plantaUseCase.actualizarPlanta(planta);
            return ResponseEntity.ok("Planta actualizada exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.ok("Error al actualizar la planta: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al actualizar la planta");
        }
    }

    /**
     * Devuelve el listado completo de plantas.
     */
    @GetMapping("/listar")
    public ResponseEntity<List<Planta>> listarPlantas() {
        return ResponseEntity.ok(plantaUseCase.listarPlantas());
    }

    /**
     * Guarda una planta y tambien sus imagenes cuando llegan como formulario.
     */
    @PostMapping(value = "/saveimg", consumes = "multipart/form-data")
    public ResponseEntity<String> savePlantaConImagenes(
            @RequestParam String nombreCientifico,
            @RequestParam String nombreComun,
            @RequestParam String morfologia,
            @RequestParam String origen,
            @RequestParam String tipoDeReproduccion,
            @RequestParam String biodiversidad,
            @RequestParam String beneficiosAmbientales,
            @RequestParam String recomendacionesDeCuidado,
            @RequestParam("imagenes") MultipartFile[] imagenes
    ) {
        try {
            Planta planta = new Planta();
            planta.setNombreCientifico(nombreCientifico);
            planta.setNombreComun(nombreComun);
            planta.setMorfologia(morfologia);
            planta.setOrigen(origen);
            planta.setTipoDeReproduccion(tipoDeReproduccion);
            planta.setBiodiversidad(biodiversidad);
            planta.setBeneficiosAmbientales(beneficiosAmbientales);
            planta.setRecomendacionesDeCuidado(recomendacionesDeCuidado);

            List<byte[]> contenidos = new java.util.ArrayList<>();
            List<String> nombres = new java.util.ArrayList<>();

            if (imagenes != null) {
                for (MultipartFile imagen : imagenes) {
                    if (!imagen.isEmpty()) {
                        contenidos.add(imagen.getBytes());
                        nombres.add(imagen.getOriginalFilename());
                    }
                }
            }

            String resultado = plantaUseCase.guardarPlanta(planta, contenidos, nombres);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.ok("Error al guardar la planta con imagenes: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al guardar la planta con imagenes");
        }
    }
}
