package com.proyecto.progress.domain.usecase;

import com.proyecto.progress.domain.exceptions.NodoMapaAlreadyExistException;
import com.proyecto.progress.domain.exceptions.NodoMapaEmptyException;
import com.proyecto.progress.domain.exceptions.NodoMapaNotFoundException;
import com.proyecto.progress.domain.exceptions.PlantaNotFoundException;
import com.proyecto.progress.domain.model.NodoMapa;
import com.proyecto.progress.domain.model.Planta;
import com.proyecto.progress.domain.model.gateway.NodoMapaGateway;
import com.proyecto.progress.domain.model.gateway.PlantaGateway;
import lombok.RequiredArgsConstructor;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reune la logica principal relacionada con los nodos del mapa.
 *
 * Aqui se revisa que cada nodo tenga datos completos y que la planta
 * asociada exista antes de guardar o actualizar informacion.
 */
@RequiredArgsConstructor
public class NodoMapaUseCase {

    private final NodoMapaGateway nodoMapaGateway;
    private final PlantaGateway plantaGateway;

    /**
     * Valida y guarda un nuevo nodo del mapa.
     */
    public String guardarNodoMapa(NodoMapa nodoMapa) {

        validarCamposObligatorios(nodoMapa, false);

        NodoMapa existente = nodoMapaGateway.buscarPorCodigoNodo(nodoMapa.getCodigoNodo().trim());

        if (existente != null) {
            throw new NodoMapaAlreadyExistException("Ya existe un nodo con ese codigoNodo");
        }

        validarPlantaAsociadaDisponible(
                nodoMapa.getNombreCientificoPlanta().trim(),
                null
        );

        nodoMapaGateway.guardarNodoMapa(nodoMapa);

        return "NodoMapa guardado correctamente";
    }

    /**
     * Busca un nodo usando su identificador interno.
     */
    public NodoMapa buscarPorId(Long id) {
        return nodoMapaGateway.buscarPorId(id);
    }

    /**
     * Busca un nodo usando el codigo visible en el sistema.
     */
    public NodoMapa buscarPorCodigoNodo(String codigoNodo) {
        if (codigoNodo == null || codigoNodo.trim().isEmpty()) {
            return null;
        }

        return nodoMapaGateway.buscarPorCodigoNodo(codigoNodo.trim());
    }

    /**
     * Devuelve los nombres cientificos que aun no tienen nodo asignado.
     */
    public List<String> listarPlantasDisponibles() {
        Set<String> plantasConNodo = nodoMapaGateway.listarNodosMapa()
                .stream()
                .map(NodoMapa::getNombreCientificoPlanta)
                .filter(this::textoValido)
                .map(this::normalizarTexto)
                .collect(Collectors.toSet());

        return plantaGateway.listarPlantas()
                .stream()
                .map(Planta::getNombreCientifico)
                .filter(this::textoValido)
                .filter(nombre -> !plantasConNodo.contains(normalizarTexto(nombre)))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    /**
     * Actualiza un nodo ya existente y revisa que la planta asociada exista.
     */
    public NodoMapa actualizarNodoMapa(NodoMapa nodoMapa) {

        validarCamposObligatorios(nodoMapa, true);

        NodoMapa existente = nodoMapaGateway.buscarPorId(nodoMapa.getId());

        if (existente == null) {
            throw new NodoMapaNotFoundException("El nodo no existe");
        }

        validarPlantaAsociadaDisponible(
                nodoMapa.getNombreCientificoPlanta().trim(),
                nodoMapa.getId()
        );

        return nodoMapaGateway.actualizarNodoMapa(nodoMapa);
    }

    /**
     * Elimina un nodo del mapa si ya existe.
     */
    public String eliminarNodoMapa(Long id) {

        if (id == null) {
            return "El id es obligatorio";
        }

        NodoMapa existente = nodoMapaGateway.buscarPorId(id);

        if (existente == null) {
            throw new NodoMapaNotFoundException("El nodo no existe");
        }

        nodoMapaGateway.eliminarNodoMapa(id);

        return "NodoMapa eliminado correctamente";
    }

    /**
     * Devuelve todos los nodos registrados.
     */
    public List<NodoMapa> listarNodosMapa() {
        return nodoMapaGateway.listarNodosMapa()
                .stream()
                .sorted(Comparator.comparing(
                        nodo -> normalizarTexto(nodo.getCodigoNodo())
                ))
                .toList();
    }

    private void validarCamposObligatorios(NodoMapa nodoMapa, boolean requiereId) {
        if (requiereId && nodoMapa.getId() == null) {
            throw new NodoMapaEmptyException("El id es obligatorio para actualizar");
        }

        if (!textoValido(nodoMapa.getCodigoNodo())) {
            throw new NodoMapaEmptyException("El codigoNodo es obligatorio");
        }

        if (!textoValido(nodoMapa.getNombreNodo())) {
            throw new NodoMapaEmptyException("El nombreNodo es obligatorio");
        }

        if (nodoMapa.getPosicionX() == null) {
            throw new NodoMapaEmptyException("La posicionX es obligatoria");
        }

        if (nodoMapa.getPosicionY() == null) {
            throw new NodoMapaEmptyException("La posicionY es obligatoria");
        }

        if (!textoValido(nodoMapa.getVideoUrl())) {
            throw new NodoMapaEmptyException("La videoUrl es obligatoria");
        }

        if (!textoValido(nodoMapa.getNombreCientificoPlanta())) {
            throw new NodoMapaEmptyException("El nombreCientificoPlanta es obligatorio");
        }
    }

    private void validarPlantaAsociadaDisponible(String nombreCientificoPlanta, Long nodoActualId) {
        Planta plantaExistente = plantaGateway.buscarPorNombreCientifico(nombreCientificoPlanta);

        if (plantaExistente == null) {
            throw new PlantaNotFoundException("La planta asociada no existe");
        }

        NodoMapa nodoConPlanta = nodoMapaGateway.buscarPorNombreCientificoPlanta(nombreCientificoPlanta);

        if (nodoConPlanta != null && !nodoConPlanta.getId().equals(nodoActualId)) {
            throw new NodoMapaAlreadyExistException(
                    "La planta " + nombreCientificoPlanta + " ya tiene un nodo asignado"
            );
        }
    }

    private boolean textoValido(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    private String normalizarTexto(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }
}
