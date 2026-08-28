package com.banco.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cliente HTTP hacia la API de Grok (xAI), compatible con el formato
 * de "chat completions" estilo OpenAI.
 *
 * Responsabilidades:
 *  1) Clasificar la descripción en lenguaje natural de un cliente en
 *     una de las familias del Abstract Factory: PERSONAL, EMPRESA o PREMIUM.
 *  2) Generar una recomendación personalizada en texto libre sobre los
 *     productos que la fábrica concreta le asignó al cliente.
 *
 * No depende de librerías externas (solo java.net.http y regex del JDK),
 * de modo que el proyecto se pueda compilar/empaquetar sin gestor de
 * dependencias.
 *
 * IMPORTANTE: el nombre del modelo puede cambiar con el tiempo.
 * Verifique el catálogo vigente en https://docs.x.ai antes de desplegar
 * a producción, o sobrescríbalo con la variable de entorno GROK_MODEL.
 */
public class GrokService {

    private static final String API_URL = "https://api.x.ai/v1/chat/completions";
    private static final String DEFAULT_MODEL = "grok-4.5";

    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;

    public GrokService(String apiKey) {
        this(apiKey, System.getenv().getOrDefault("GROK_MODEL", DEFAULT_MODEL));
    }

    public GrokService(String apiKey, String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Se requiere una API Key válida de Grok (xAI).");
        }
        this.apiKey = apiKey;
        this.model = (model == null || model.isBlank()) ? DEFAULT_MODEL : model;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    /**
     * Envía la descripción del cliente a Grok y solicita una clasificación
     * estructurada dentro de la familia del Abstract Factory.
     */
    public ClasificacionCliente clasificarCliente(String descripcionCliente) throws Exception {
        String systemPrompt =
                "Eres un asistente experto en banca que clasifica clientes en una de tres " +
                "categorias EXACTAS: PERSONAL, EMPRESA o PREMIUM, segun la descripcion del usuario. " +
                "Reglas: PERSONAL para personas naturales con ingresos estandar; EMPRESA para negocios, " +
                "companias, pymes o personas juridicas; PREMIUM para clientes de alto patrimonio, altos " +
                "ingresos o que soliciten servicios exclusivos/banca privada. " +
                "Responde EXCLUSIVAMENTE con un objeto JSON valido, sin texto adicional ni bloques de " +
                "codigo, con este formato exacto: " +
                "{\"tipoCliente\": \"PERSONAL\", \"justificacion\": \"explicacion breve en espanol\"}";

        String userPrompt = "Descripcion del cliente: " + descripcionCliente;

        String responseBody = enviarChat(systemPrompt, userPrompt, 0.2);
        String content = extraerContenido(responseBody);
        return parsearClasificacion(content);
    }

    /**
     * Solicita a Grok una recomendación personalizada en texto libre sobre
     * los productos que ya fueron creados por la fábrica concreta.
     */
    public String generarRecomendacion(String tipoCliente, String descripcionCliente,
                                        String resumenProductos) throws Exception {
        String systemPrompt =
                "Eres un asesor bancario virtual. Con base en el perfil del cliente y los " +
                "productos que ya se le asignaron mediante una fabrica de productos bancarios, " +
                "redacta una recomendacion breve (maximo 5 lineas), cordial y profesional en " +
                "espanol, explicando por que esos productos se ajustan a su perfil y un consejo " +
                "practico de uso.";

        String userPrompt = "Tipo de cliente: " + tipoCliente + "\n" +
                "Descripcion del cliente: " + descripcionCliente + "\n" +
                "Productos asignados:\n" + resumenProductos;

        String responseBody = enviarChat(systemPrompt, userPrompt, 0.7);
        return extraerContenido(responseBody).trim();
    }

    // ---------------------------------------------------------------
    // Infraestructura HTTP / JSON de bajo nivel (sin dependencias externas)
    // ---------------------------------------------------------------

    private String enviarChat(String systemPrompt, String userPrompt, double temperature) throws Exception {
        String jsonBody = buildChatRequestBody(systemPrompt, userPrompt, temperature);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Error API Grok (HTTP " + response.statusCode() + "): " + response.body());
        }
        return response.body();
    }

    private String buildChatRequestBody(String systemPrompt, String userPrompt, double temperature) {
        return "{"
                + "\"model\":" + jsonEscape(model) + ","
                + "\"temperature\":" + temperature + ","
                + "\"messages\":["
                + "{\"role\":\"system\",\"content\":" + jsonEscape(systemPrompt) + "},"
                + "{\"role\":\"user\",\"content\":" + jsonEscape(userPrompt) + "}"
                + "]"
                + "}";
    }

    private String jsonEscape(String text) {
        String escaped = text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
        return "\"" + escaped + "\"";
    }

    /** Extrae el campo "content" del primer choice de una respuesta estilo OpenAI/xAI. */
    private String extraerContenido(String responseBody) {
        Pattern pattern = Pattern.compile("\"content\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        Matcher matcher = pattern.matcher(responseBody);
        if (matcher.find()) {
            String raw = matcher.group(1);
            return raw.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
        }
        throw new RuntimeException("No se pudo extraer el contenido de la respuesta de Grok: " + responseBody);
    }

    private ClasificacionCliente parsearClasificacion(String content) {
        String clean = content.trim()
                .replaceAll("(?s)```json", "")
                .replaceAll("(?s)```", "")
                .trim();

        Pattern tipoPattern = Pattern.compile("\"tipoCliente\"\\s*:\\s*\"(PERSONAL|EMPRESA|PREMIUM)\"");
        Pattern justPattern = Pattern.compile("\"justificacion\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

        Matcher tipoMatcher = tipoPattern.matcher(clean);
        Matcher justMatcher = justPattern.matcher(clean);

        String tipo = tipoMatcher.find() ? tipoMatcher.group(1) : "PERSONAL";
        String justificacion = justMatcher.find()
                ? justMatcher.group(1).replace("\\n", "\n").replace("\\\"", "\"")
                : "La IA no devolvio una justificacion estructurada; se asigno PERSONAL por defecto.";

        return new ClasificacionCliente(tipo, justificacion);
    }

    /** Resultado inmutable de la clasificación hecha por la IA. */
    public static class ClasificacionCliente {
        public final String tipoCliente;
        public final String justificacion;

        public ClasificacionCliente(String tipoCliente, String justificacion) {
            this.tipoCliente = tipoCliente;
            this.justificacion = justificacion;
        }
    }
}
