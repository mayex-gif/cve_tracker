package com.alcalde.cve_tracker.service;

import com.alcalde.cve_tracker.dto.GeminiDto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class GeminiAiService {

    private final RestClient restClient;
    private final String apiKey;

    public GeminiAiService(
            @Value("${gemini.api.url}") String apiUrl,
            @Value("${gemini.api.key}") String apiKey) {

        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .build();
    }

    public String obtenerMitigacion(String cveId, String descripcion) {
        // 1. Armamos el "Prompt" (La instrucción para la IA)
        String prompt = String.format(
                "Actúa como un experto en ciberseguridad (Blue Team). " +
                        "Tengo la vulnerabilidad %s con esta descripción: '%s'. " +
                        "Explicame brevemente el impacto y dame 3 pasos técnicos concretos para mitigarla. " +
                        "Formatea la respuesta en HTML simple (usando <b> para negritas y <ul>/<li> para listas) para inyectarlo directo en mi web.",
                cveId, descripcion);

        // 2. Armamos el objeto Java que Spring convertirá a JSON
        GeminiRequest request = new GeminiRequest(List.of(
                new Content(List.of(new Part(prompt)))
        ));

        try {
            // 3. Hacemos la petición POST a Google
            GeminiResponse response = restClient.post()
                    .uri("?key=" + apiKey) // La API de Gemini pide la clave en la URL
                    .body(request)
                    .retrieve()
                    .body(GeminiResponse.class);

            // 4. Navegamos por los Records para extraer solo el texto de la respuesta
            return response.candidates().get(0).content().parts().get(0).text();

        } catch (Exception e) {
        // Imprimimos el error exacto en la consola con letras rojas
        System.err.println("🚨 ERROR DE COMUNICACIÓN CON GEMINI: " + e.getMessage());
        e.printStackTrace();

        // Le mandamos el error real al frontend para leerlo ahí también
        return "<b>Error de IA:</b> No se pudo conectar. Motivo: " + e.getMessage();
    }
    }
}