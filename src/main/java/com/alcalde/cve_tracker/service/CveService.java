package com.alcalde.cve_tracker.service;

import com.alcalde.cve_tracker.dto.NvdResponse;
import com.alcalde.cve_tracker.entity.Subscriber;
import com.alcalde.cve_tracker.entity.Vulnerability;
import com.alcalde.cve_tracker.repository.SubscriberRepository;
import com.alcalde.cve_tracker.repository.VulnerabilityRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger; // <-- IMPORTANTE
import org.slf4j.LoggerFactory; // <-- IMPORTANTE
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CveService {

    // 1. CREAMOS EL LOGGER PARA ESTA CLASE
    private static final Logger logger = LoggerFactory.getLogger(CveService.class);

    private final NvdApiClient apiClient;
    private final VulnerabilityRepository repository;
    private final SubscriberRepository subscriberRepository;
    private final EmailService emailService;

    public CveService(NvdApiClient apiClient, VulnerabilityRepository repository,
                      SubscriberRepository subscriberRepository, EmailService emailService) {
        this.apiClient = apiClient;
        this.repository = repository;
        this.subscriberRepository = subscriberRepository;
        this.emailService = emailService;
    }

    @Transactional
    public void sincronizarConNvd() {
        logger.info("🔄 Iniciando sincronización con NVD...");

        LocalDateTime ahora = LocalDateTime.now(ZoneOffset.UTC);

        // Volvemos a la 'Z' literal que es a prueba de errores de URL en HTTP
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

        String fechaInicio = ahora.minusMinutes(35).format(formatter);
        String fechaFin = ahora.format(formatter);

        // Se envía con inicio y fin, ambos con formato válido: 2026-05-03T03:45:56.866Z
        NvdResponse response = apiClient.fetchRecentCves(fechaInicio, fechaFin);

        if (response == null || response.vulnerabilities() == null) {
            logger.warn("⚠️ No se pudo obtener respuesta de la NVD.");
            return;
        }

        if (response.vulnerabilities() != null) {
            // 1. Traemos los IDs en un SET (es mucho más rápido para búsquedas que una List)
            // Usamos un Set<String> porque el método .contains() es O(1) en lugar de O(n)
            Set<String> idsExistentes = repository.findAll().stream()
                    .map(Vulnerability::getCveId)
                    .collect(Collectors.toSet());

            // Variables para tus nuevas métricas
            List<String> nuevosIds = new ArrayList<>();

            response.vulnerabilities().forEach(item -> {
                String id = item.cve().id();

                // 2. ¡ACÁ ESTÁ EL TRUCO! Chequeamos contra la memoria, NO contra la base de datos
                if (!idsExistentes.contains(id)) {
                    String descripcion = item.cve().descriptions().stream()
                            .filter(desc -> desc.lang().equals("en"))
                            .map(NvdResponse.Description::value)
                            .findFirst()
                            .orElse("Sin descripción");

                    double score = 0.0;
                    if (item.cve().metrics() != null &&
                            item.cve().metrics().cvssMetricV2() != null &&
                            !item.cve().metrics().cvssMetricV2().isEmpty()) {
                        score = item.cve().metrics().cvssMetricV2().get(0).cvssData().baseScore();
                    }

                    Vulnerability vuln = new Vulnerability();
                    vuln.setCveId(id);
                    vuln.setDescription(descripcion);
                    vuln.setBaseScore(score);
                    vuln.setNotificado(false);

                    repository.save(vuln);
                    logger.info("✅ Nuevo CVE guardado: {}", id); // Usamos {} para inyectar variables en SLF4J

                    // Cosechamos métricas
                    nuevosIds.add(id);

                    // Importante: lo agregamos al Set para no procesarlo dos veces
                    // si la API mandara duplicados en la misma respuesta
                    idsExistentes.add(id);
                }
            });

            if (!idsExistentes.isEmpty()) {
                logger.info("--------------------------------------------------");
                logger.info("CVEs guardados totales: {}", idsExistentes.size());
                logger.info("--------------------------------------------------");
            }

            if (!nuevosIds.isEmpty()) {
                logger.info("--------------------------------------------------");
                logger.info("📂 NUEVAS VULNERABILIDADES DETECTADAS: {}", nuevosIds);
                logger.info("--------------------------------------------------");
            } else {
                logger.info("✅ Sincronización completa: No se encontraron CVEs nuevos.");
            }
        }
        logger.info("✅ Finalizando sincronización con NVD.");
    }

    @Async
    @Transactional
    public void ejecutarVigilanteDeAlertas() {
        logger.info("🛡️ Vigilante procesando alertas en segundo plano...");
        List<Vulnerability> pendientes = repository.findByNotificadoFalse();

        if (pendientes.isEmpty()) {
            logger.info("✅ No hay alertas pendientes. Vigilante en espera.");
            return;
        }

        List<Subscriber> suscriptores = subscriberRepository.findAll();
        int correosEnviados = 0;

        for (Vulnerability vuln : pendientes) {
            String descLow = vuln.getDescription().toLowerCase();
            for (Subscriber sub : suscriptores) {
                for (String tech : sub.getTechnologies().split(",")) {
                    String t = tech.trim().toLowerCase();
                    if (!t.isEmpty() && descLow.contains(t)) {
                        emailService.enviarAlerta(sub.getEmail(), vuln.getCveId(), vuln.getDescription());
                        correosEnviados++;
                        break;
                    }
                }
            }
            vuln.setNotificado(true);
        }
        repository.saveAll(pendientes);
        logger.info("🚀 Proceso terminado. Alertas enviadas: {}", correosEnviados);
    }

    // 30mins
    @Scheduled(initialDelay = 5000, fixedRate = 1800000)
    // 1 min
    // @Scheduled(initialDelay = 5000, fixedRate = 60000)
    public void tareaAutomaticaDeMonitoreo() {
        logger.info("🕒 [Tarea Programada] Iniciando monitoreo de red...");

        try {
            sincronizarConNvd();
            ejecutarVigilanteDeAlertas();
        } catch (Exception e) {
            // El logger.error guarda la traza entera si querés revisar el archivo de log después
            logger.error("❌ Error en la tarea automática: ", e);
        }
    }
}