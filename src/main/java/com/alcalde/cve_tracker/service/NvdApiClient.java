package com.alcalde.cve_tracker.service;

import com.alcalde.cve_tracker.dto.NvdResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class NvdApiClient {

    private final RestClient restClient;

    // Spring inyecta automáticamente los valores que pusimos en application.properties
    public NvdApiClient(
            @Value("${nvd.api.base-url}") String baseUrl,
            @Value("${nvd.api.key}") String apiKey) {

        // Configuramos el cliente HTTP una sola vez con la URL y la cabecera de la API Key
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("apiKey", apiKey)
                .build();
    }

    // Método de prueba para traer las últimas vulnerabilidades
    // Cambiamos el tipo de retorno de String a NvdResponse
    public NvdResponse fetchRecentCves() {
        System.out.println("Iniciando conexión con NVD...");

        return restClient.get()
                .uri("?resultsPerPage=25")
                .retrieve()
                .body(NvdResponse.class); // <--- Acá ocurre la conversión automática
    }
}