package com.alcalde.cve_tracker;

import com.alcalde.cve_tracker.dto.NvdResponse;
import com.alcalde.cve_tracker.entity.Vulnerability;
import com.alcalde.cve_tracker.service.NvdApiClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CveTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CveTrackerApplication.class, args);
	}

	// Este Bean se ejecuta automáticamente al iniciar la aplicación
	@Bean
	public CommandLineRunner probarConexion(NvdApiClient apiClient,
											com.alcalde.cve_tracker.repository.VulnerabilityRepository repository) {
		return args -> {
			System.out.println("=========================================");
			System.out.println("Descargando y guardando CVEs en la Base de Datos...");

			// 1. Traemos los datos de la API (DTO)
			NvdResponse response = apiClient.fetchRecentCves();

			if (response != null && response.vulnerabilities() != null) {
				response.vulnerabilities().forEach(item -> {

					// Extraemos los datos que nos interesan
					String id = item.cve().id();
					String descripcion = item.cve().descriptions().stream()
							.filter(desc -> desc.lang().equals("en"))
							.map(NvdResponse.Description::value)
							.findFirst()
							.orElse("Sin descripción");

					// Extraemos el puntaje (con cuidado de que no venga nulo)
					double score = 0.0;
					if (item.cve().metrics() != null &&
							item.cve().metrics().cvssMetricV2() != null &&
							!item.cve().metrics().cvssMetricV2().isEmpty()) {

						score = item.cve().metrics().cvssMetricV2().get(0).cvssData().baseScore();
					}

					// 2. Armamos la Entidad (El modelo de la tabla)
					Vulnerability vuln = new Vulnerability();
					vuln.setCveId(id);
					vuln.setDescription(descripcion);
					vuln.setBaseScore(score);

					// 3. ¡Guardamos en MySQL!
					repository.save(vuln);

					System.out.println("✅ Guardado exitosamente en DB: " + id);
				});
			}
			System.out.println("=========================================");
		};
	}
}