package com.alcalde.cve_tracker;

import com.alcalde.cve_tracker.dto.NvdResponse;
import com.alcalde.cve_tracker.entity.Vulnerability;
import com.alcalde.cve_tracker.service.CveService;
import com.alcalde.cve_tracker.service.NvdApiClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class CveTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CveTrackerApplication.class, args);
	}

	@Bean
	public CommandLineRunner inicializar(CveService cveService) {
		return args -> {
			// Solo damos la orden, el "cómo" lo sabe el Service
//			cveService.sincronizarConNvd();
//			cveService.ejecutarVigilanteDeAlertas();
		};
	}
}