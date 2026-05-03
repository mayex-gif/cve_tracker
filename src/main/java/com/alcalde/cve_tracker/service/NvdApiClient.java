package com.alcalde.cve_tracker.service;

import com.alcalde.cve_tracker.dto.NvdResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;

@Service
public class NvdApiClient {

    private static final Logger logger = LoggerFactory.getLogger(NvdApiClient.class);
    private final RestClient restClient;

    public NvdApiClient(
            @Value("${nvd.api.base-url}") String baseUrl,
            @Value("${nvd.api.key}") String apiKey) {

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
        factory.setReadTimeout(10000);

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(baseUrl)
                .defaultHeader("apiKey", apiKey)
                .build();
    }

    // AHORA RECIBE INICIO Y FIN
    public NvdResponse fetchRecentCves(String startDate, String endDate) {
        logger.info("Iniciando conexión con NVD (Desde: {} Hasta: {})", startDate, endDate);

        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/rest/json/cves/2.0") // Ruta exacta
                            .queryParam("resultsPerPage", 100)
                            .queryParam("pubStartDate", startDate) // Fecha inicio
                            .queryParam("pubEndDate", endDate)     // Fecha fin (OBLIGATORIO)
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        logger.error("Error API NVD: {} - {}", response.getStatusCode(), response.getStatusText());
                    })
                    .body(NvdResponse.class);
        } catch (Exception e) {
            logger.error("Error crítico en NvdApiClient: {}", e.getMessage());
            return null;
        }
    }
}