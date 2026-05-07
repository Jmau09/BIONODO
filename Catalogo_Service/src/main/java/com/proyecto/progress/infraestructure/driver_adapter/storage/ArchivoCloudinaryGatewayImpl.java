package com.proyecto.progress.infraestructure.driver_adapter.storage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.proyecto.progress.domain.model.gateway.ArchivoGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "storage.provider", havingValue = "cloudinary")
/**
 * Guarda archivos en Cloudinary.
 */
public class ArchivoCloudinaryGatewayImpl implements ArchivoGateway {

    private static final String CRLF = "\r\n";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final String folderPrefix;

    public ArchivoCloudinaryGatewayImpl(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret,
            @Value("${cloudinary.url:}") String cloudinaryUrl,
            @Value("${cloudinary.folder-prefix:bionodo}") String folderPrefix,
            ObjectMapper objectMapper
    ) {
        CloudinaryCredentials credentials = resolverCredenciales(cloudName, apiKey, apiSecret, cloudinaryUrl);
        this.cloudName = credentials.cloudName();
        this.apiKey = credentials.apiKey();
        this.apiSecret = credentials.apiSecret();
        this.folderPrefix = folderPrefix;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    @Override
    public String guardarArchivo(byte[] contenido, String nombreOriginal, String carpeta) {
        validarConfiguracion();

        String boundary = "----BIONODO-" + UUID.randomUUID();
        String publicId = construirPublicId(carpeta);
        String nombreSeguro = limpiarNombreArchivo(nombreOriginal);

        try {
            byte[] requestBody = construirMultipart(boundary, contenido, nombreSeguro, publicId);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(
                            "https://api.cloudinary.com/v1_1/%s/image/upload",
                            urlEncode(cloudName)
                    )))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", construirBasicAuth())
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Cloudinary no acepto la carga: " + response.body());
            }

            JsonNode json = objectMapper.readTree(response.body());
            String secureUrl = textoJson(json, "secure_url");

            if (secureUrl == null || secureUrl.isBlank()) {
                throw new RuntimeException("Cloudinary no devolvio una URL valida.");
            }

            return secureUrl;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("Error al subir archivo a Cloudinary.", e);
        }
    }

    @Override
    public void eliminarArchivo(String rutaArchivo) {
        validarConfiguracion();

        if (rutaArchivo == null || rutaArchivo.isBlank() || !rutaArchivo.startsWith("http")) {
            return;
        }

        String publicId = extraerPublicIdDesdeUrl(rutaArchivo);
        if (publicId == null || publicId.isBlank()) {
            return;
        }

        String body = "public_id=" + urlEncode(publicId) + "&invalidate=true";

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(
                            "https://api.cloudinary.com/v1_1/%s/image/destroy",
                            urlEncode(cloudName)
                    )))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", construirBasicAuth())
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Cloudinary no pudo eliminar el archivo: " + response.body());
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("Error al eliminar archivo en Cloudinary.", e);
        }
    }

    private void validarConfiguracion() {
        if (vacio(cloudName) || vacio(apiKey) || vacio(apiSecret)) {
            throw new IllegalStateException(
                    "Falta configurar Cloudinary. Revisa cloudinary.url o las propiedades cloudinary.cloud-name, cloudinary.api-key y cloudinary.api-secret."
            );
        }
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private String construirPublicId(String carpeta) {
        String carpetaLimpia = carpeta == null || carpeta.isBlank() ? "general" : carpeta.trim().toLowerCase();
        return folderPrefix + "/" + carpetaLimpia + "/" + UUID.randomUUID();
    }

    private String limpiarNombreArchivo(String nombreOriginal) {
        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            return "archivo";
        }

        return nombreOriginal
                .trim()
                .replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private byte[] construirMultipart(String boundary, byte[] contenido, String nombreArchivo, String publicId) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        escribirCampo(output, boundary, "public_id", publicId);
        escribirCampo(output, boundary, "overwrite", "false");

        output.write(("--" + boundary + CRLF).getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + nombreArchivo + "\"" + CRLF)
                .getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Type: application/octet-stream" + CRLF + CRLF).getBytes(StandardCharsets.UTF_8));
        output.write(contenido);
        output.write(CRLF.getBytes(StandardCharsets.UTF_8));
        output.write(("--" + boundary + "--" + CRLF).getBytes(StandardCharsets.UTF_8));

        return output.toByteArray();
    }

    private void escribirCampo(ByteArrayOutputStream output, String boundary, String nombre, String valor) throws IOException {
        output.write(("--" + boundary + CRLF).getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"" + nombre + "\"" + CRLF + CRLF)
                .getBytes(StandardCharsets.UTF_8));
        output.write(valor.getBytes(StandardCharsets.UTF_8));
        output.write(CRLF.getBytes(StandardCharsets.UTF_8));
    }

    private String construirBasicAuth() {
        String credentials = apiKey + ":" + apiSecret;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String textoJson(JsonNode json, String key) {
        JsonNode node = json.get(key);
        return node == null || node.isNull() ? null : node.asText();
    }

    private CloudinaryCredentials resolverCredenciales(
            String cloudName,
            String apiKey,
            String apiSecret,
            String cloudinaryUrl
    ) {
        if (!vacio(cloudName) && !vacio(apiKey) && !vacio(apiSecret)) {
            return new CloudinaryCredentials(cloudName.trim(), apiKey.trim(), apiSecret.trim());
        }

        if (vacio(cloudinaryUrl)) {
            return new CloudinaryCredentials(cloudName, apiKey, apiSecret);
        }

        try {
            URI uri = new URI(cloudinaryUrl.trim());
            String userInfo = uri.getUserInfo();
            String host = uri.getHost();

            if (vacio(userInfo) || vacio(host) || !userInfo.contains(":")) {
                throw new IllegalStateException("La variable cloudinary.url no tiene el formato esperado.");
            }

            String[] credenciales = userInfo.split(":", 2);
            return new CloudinaryCredentials(host.trim(), credenciales[0].trim(), credenciales[1].trim());
        } catch (URISyntaxException e) {
            throw new IllegalStateException("No se pudo interpretar cloudinary.url.", e);
        }
    }

    private String extraerPublicIdDesdeUrl(String url) {
        try {
            String path = URI.create(url).getPath();
            int uploadIndex = path.indexOf("/upload/");
            if (uploadIndex < 0) {
                return null;
            }

            String restante = path.substring(uploadIndex + "/upload/".length());

            if (restante.startsWith("v")) {
                int slashIndex = restante.indexOf('/');
                if (slashIndex > 0) {
                    String posibleVersion = restante.substring(1, slashIndex);
                    if (posibleVersion.chars().allMatch(Character::isDigit)) {
                        restante = restante.substring(slashIndex + 1);
                    }
                }
            }

            int queryIndex = restante.indexOf('?');
            if (queryIndex >= 0) {
                restante = restante.substring(0, queryIndex);
            }

            int ultimoSlash = restante.lastIndexOf('/');
            int ultimoPunto = restante.lastIndexOf('.');

            if (ultimoPunto > ultimoSlash) {
                restante = restante.substring(0, ultimoPunto);
            }

            return restante;
        } catch (Exception e) {
            return null;
        }
    }

    private record CloudinaryCredentials(String cloudName, String apiKey, String apiSecret) {
    }
}
