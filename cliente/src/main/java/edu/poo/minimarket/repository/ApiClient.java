package edu.poo.minimarket.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ApiClient {

    private static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(10);
    private static final int CODIGO_SIN_RESPUESTA = 0;

    private final String urlBase;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

   
    public ApiClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1) // Uvicorn no admite la mejora a HTTP/2
                .connectTimeout(TIEMPO_MAXIMO)
                .build();
        this.mapper = new ObjectMapper();
    }

    /**
     * Ejecuta un GET y convierte la respuesta en una lista de objetos.
     *
     * @param ruta ruta del recurso, con su query string si la tiene
     * @param tipo clase de los elementos de la lista
     * @param <T>  tipo de los elementos
     * @return lista de objetos recibidos
     * @throws ApiException si la petición falla o la respuesta no es válida
     */
    public <T> List<T> obtenerLista(String ruta, Class<T> tipo) {
        String json = enviar(peticion(ruta).GET().build());
        try {
            return mapper.readValue(json,
                    mapper.getTypeFactory().constructCollectionType(List.class, tipo));
        } catch (JsonProcessingException e) {
            throw respuestaInvalida(e);
        }
    }

    /**
     * Ejecuta un GET y convierte la respuesta en un objeto.
     *
     * @param ruta ruta del recurso
     * @param tipo clase del objeto esperado
     * @param <T>  tipo del objeto
     * @return objeto recibido
     * @throws ApiException si la petición falla o la respuesta no es válida
     */
    public <T> T obtener(String ruta, Class<T> tipo) {
        return convertir(enviar(peticion(ruta).GET().build()), tipo);
    }

    /**
     * Ejecuta un POST con el objeto recibido como cuerpo JSON.
     *
     * @param ruta   ruta del recurso
     * @param cuerpo objeto que se envía
     * @param tipo   clase del objeto que responde la API
     * @param <T>    tipo del objeto
     * @return objeto creado, tal como lo devuelve la API
     * @throws ApiException si la petición falla o la respuesta no es válida
     */
    public <T> T crear(String ruta, T cuerpo, Class<T> tipo) {
        HttpRequest request = peticion(ruta)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(aJson(cuerpo)))
                .build();
        return convertir(enviar(request), tipo);
    }

    /**
     * Ejecuta un PUT con el objeto recibido como cuerpo JSON.
     *
     * @param ruta   ruta del recurso, incluido el id
     * @param cuerpo objeto que reemplaza al existente
     * @param tipo   clase del objeto que responde la API
     * @param <T>    tipo del objeto
     * @return objeto actualizado, tal como lo devuelve la API
     * @throws ApiException si la petición falla o la respuesta no es válida
     */
    public <T> T actualizar(String ruta, T cuerpo, Class<T> tipo) {
        HttpRequest request = peticion(ruta)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(aJson(cuerpo)))
                .build();
        return convertir(enviar(request), tipo);
    }

    /**
     * Ejecuta un DELETE sobre la ruta indicada.
     *
     * @param ruta ruta del recurso, incluido el id
     * @throws ApiException si la API rechaza la eliminación o no responde
     */
    public void eliminar(String ruta) {
        enviar(peticion(ruta).DELETE().build());
    }

    private HttpRequest.Builder peticion(String ruta) {
        try {
            return HttpRequest.newBuilder()
                    .uri(URI.create(urlBase + ruta))
                    .timeout(TIEMPO_MAXIMO)
                    .header("Accept", "application/json");
        } catch (IllegalArgumentException e) {
            throw new ApiException(CODIGO_SIN_RESPUESTA, "La dirección de la API no es válida: " + urlBase);
        }
    }

    private String enviar(HttpRequest request) {
        try {
            HttpResponse<String> respuesta =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int codigo = respuesta.statusCode();
            if (codigo < 200 || codigo >= 300) {
                throw new ApiException(codigo, extraerDetalle(codigo, respuesta.body()));
            }
            return respuesta.body();
        } catch (HttpTimeoutException e) {
            throw new ApiException(CODIGO_SIN_RESPUESTA, "La API tardó demasiado en responder");
        } catch (IOException e) {
            throw new ApiException(CODIGO_SIN_RESPUESTA,
                    "No fue posible conectarse con la API en " + urlBase
                            + ". Verifique que esté en ejecución");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(CODIGO_SIN_RESPUESTA, "La petición fue interrumpida");
        }
    }

    /**
     * Obtiene un mensaje legible a partir del error que responde la API.
     * FastAPI envía el campo detail como texto en los errores propios (404, 409)
     * y como arreglo en los errores de validación (422).
     */
    private String extraerDetalle(int codigo, String cuerpo) {
        if (codigo >= 500) {
            return "Error interno del servidor de la API (HTTP " + codigo + ")";
        }
        try {
            JsonNode detalle = mapper.readTree(cuerpo).path("detail");
            if (detalle.isTextual()) {
                return detalle.asText();
            }
            if (detalle.isArray() && !detalle.isEmpty()) {
                return describirErroresDeValidacion(detalle);
            }
        } catch (JsonProcessingException e) {
            return "Respuesta de error no reconocida (HTTP " + codigo + ")";
        }
        return "La API respondió con el código HTTP " + codigo;
    }

    private String describirErroresDeValidacion(JsonNode errores) {
        List<String> mensajes = new ArrayList<>();
        for (JsonNode error : errores) {
            JsonNode ubicacion = error.path("loc");
            String campo = ubicacion.isEmpty() ? "?" : ubicacion.get(ubicacion.size() - 1).asText();
            mensajes.add("Dato inválido en '" + campo + "': " + error.path("msg").asText());
        }
        return String.join("; ", mensajes);
    }

    private String aJson(Object objeto) {
        try {
            return mapper.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new ApiException(CODIGO_SIN_RESPUESTA,
                    "No fue posible generar el JSON: " + e.getOriginalMessage());
        }
    }

    private <T> T convertir(String json, Class<T> tipo) {
        try {
            return mapper.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw respuestaInvalida(e);
        }
    }

    private ApiException respuestaInvalida(JsonProcessingException e) {
        return new ApiException(CODIGO_SIN_RESPUESTA,
                "La respuesta de la API no es válida: " + e.getOriginalMessage());
    }
}
