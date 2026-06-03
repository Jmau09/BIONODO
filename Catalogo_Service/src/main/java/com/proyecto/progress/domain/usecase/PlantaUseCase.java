package com.proyecto.progress.domain.usecase;

import com.proyecto.progress.domain.exceptions.PlantaAlreadyExistException;
import com.proyecto.progress.domain.exceptions.PlantaEmptyException;
import com.proyecto.progress.domain.exceptions.PlantaNotFoundException;
import com.proyecto.progress.domain.model.NodoMapa;
import com.proyecto.progress.domain.model.Planta;
import com.proyecto.progress.domain.model.gateway.ArchivoGateway;
import com.proyecto.progress.domain.model.gateway.NodoMapaGateway;
import com.proyecto.progress.domain.model.gateway.PlantaGateway;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Reune la logica principal relacionada con las plantas.
 *
 * Aqui se validan los datos, se guardan imagenes y se decide
 * como responder antes de usar la base de datos.
 */
@RequiredArgsConstructor
public class PlantaUseCase {

    private final PlantaGateway plantaGateway;
    private final ArchivoGateway archivoGateway;
    private final NodoMapaGateway nodoMapaGateway;

    /**
     * Valida la informacion de una planta y la guarda si todo esta correcto.
     */
    public String guardarPlanta(Planta planta) {

        if (planta.getNombreCientifico() == null || planta.getNombreCientifico().trim().isEmpty()) {
            throw new PlantaEmptyException("El nombre cientifico es obligatorio");
        }
        if (planta.getNombreComun() == null || planta.getNombreComun().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo nombre comun es obligatorio");
        }
        if (planta.getMorfologia() == null || planta.getMorfologia().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo morfologia es obligatorio");
        }
        if (planta.getOrigen() == null || planta.getOrigen().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo origen es obligatorio");
        }
        if (planta.getTipoDeReproduccion() == null || planta.getTipoDeReproduccion().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo tipo de reproduccion es obligatorio");
        }
        if (planta.getBiodiversidad() == null || planta.getBiodiversidad().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo biodiversidad es obligatorio");
        }
        if (planta.getBeneficiosAmbientales() == null || planta.getBeneficiosAmbientales().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo beneficios ambientales es obligatorio");
        }
        if (planta.getRecomendacionesDeCuidado() == null || planta.getRecomendacionesDeCuidado().trim().isEmpty()) {
            throw new PlantaEmptyException("El campo recomendaciones de cuidado es obligatorio");
        }

        Planta existente = plantaGateway.buscarPorNombreCientifico(planta.getNombreCientifico());
        if (existente != null) {
            throw new PlantaAlreadyExistException("Ya existe una planta con ese nombre cientifico");
        }

        plantaGateway.guardarPlanta(planta);

        return "Planta guardada correctamente";
    }

    /**
     * Guarda una planta junto con las imagenes que llegan desde el formulario.
     */
    public String guardarPlanta(Planta planta, List<byte[]> imagenes, List<String> nombresOriginales) {
        List<String> rutas = new java.util.ArrayList<>();

        if (imagenes != null && nombresOriginales != null && imagenes.size() == nombresOriginales.size()) {
            for (int i = 0; i < imagenes.size(); i++) {
                String rutaImagen = archivoGateway.guardarArchivo(
                        imagenes.get(i),
                        nombresOriginales.get(i),
                        "plantas"
                );
                rutas.add(rutaImagen);
            }
        }

        planta.setFotos(rutas);
        return guardarPlanta(planta);
    }

    /**
     * Busca una planta por su nombre cientifico.
     */
    public Planta buscarPorNombre(String nombreCientifico) {
        try {
            return plantaGateway.buscarPorNombreCientifico(nombreCientifico);
        } catch (Exception e) {
            System.out.println("Error al buscar planta: " + e.getMessage());
            return null;
        }
    }

    /**
     * Elimina una planta y tambien sus imagenes asociadas.
     */
    public void eliminarPlanta(String nombreCientifico) {
        Planta planta = plantaGateway.buscarPorNombreCientifico(nombreCientifico);

        if (planta == null) {
            throw new PlantaNotFoundException("No existe planta con el nombre cientifico: " + nombreCientifico);
        }

        NodoMapa nodoAsociado = nodoMapaGateway.buscarPorNombreCientificoPlanta(nombreCientifico);
        if (nodoAsociado != null) {
            throw new IllegalStateException(
                    "La planta esta asociada al nodo " + nodoAsociado.getCodigoNodo() + ". Primero elimina ese nodo."
            );
        }

        if (planta.getFotos() != null && !planta.getFotos().isEmpty()) {
            for (String rutaFoto : planta.getFotos()) {
                archivoGateway.eliminarArchivo(rutaFoto);
            }
        }

        plantaGateway.eliminarPorNombreCientifico(nombreCientifico);
    }

    /**
     * Actualiza una planta ya existente.
     */
    public Planta actualizarPlanta(Planta planta) {
        if (planta.getNombreCientifico() == null || planta.getNombreCientifico().trim().isEmpty()) {
            throw new PlantaNotFoundException("El nombre cientifico es obligatorio para actualizar");
        }

        Planta plantaExistente = plantaGateway.buscarPorNombreCientifico(planta.getNombreCientifico());
        if (plantaExistente == null) {
            throw new PlantaNotFoundException("Planta no encontrada");
        }

        // Mantener el ID original para que se actualice el registro correcto
        planta.setId(plantaExistente.getId());

        return plantaGateway.actualizarPlanta(planta);
    }

    /**
     * Devuelve todas las plantas registradas.
     */
    public List<Planta> listarPlantas() {
        return plantaGateway.listarPlantas();
    }
}
