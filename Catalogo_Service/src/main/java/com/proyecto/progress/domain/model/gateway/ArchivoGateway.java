package com.proyecto.progress.domain.model.gateway;

/**
 * Define como se guardan y eliminan archivos del sistema.
 */
public interface ArchivoGateway {

    String guardarArchivo(byte[] contenido, String nombreOriginal, String carpeta);

    void eliminarArchivo(String rutaArchivo);
}
