package com.alcalde.cve_tracker.controller;

import com.alcalde.cve_tracker.repository.VulnerabilityRepository;
import com.alcalde.cve_tracker.service.GeminiAiService;
import com.alcalde.cve_tracker.service.GitHubExploitService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController // OJO ACÁ: Usamos @RestController porque esto devuelve puros datos, no páginas HTML
public class CveApiController {

    private final VulnerabilityRepository repository;
    private final GeminiAiService aiService;
    private final GitHubExploitService githubService; // <-- Agregar

    public CveApiController(VulnerabilityRepository repository, GeminiAiService aiService, GitHubExploitService githubService) {
        this.repository = repository;
        this.aiService = aiService;
        this.githubService = githubService;
    }

    // Esta URL es invisible para el usuario. Solo la usa nuestro JavaScript.
    @GetMapping("/api/cve/{id}/mitigacion")
    public String obtenerMitigacionAsincrona(@PathVariable String id) {
        var cveOptional = repository.findById(id);

        if (cveOptional.isPresent()) {
            var cve = cveOptional.get();
            // Llamamos a la IA y devolvemos el texto puro
            return aiService.obtenerMitigacion(cve.getCveId(), cve.getDescription());
        }

        return "<b>Error:</b> CVE no encontrado en la base de datos.";
    }

    // NUEVO MÉTODO PARA BUSCAR EXPLOITS
    @GetMapping("/api/cve/{id}/exploit")
    public String buscarExploitPoC(@PathVariable String id) {
        var exploitOpt = githubService.buscarExploitPoC(id);

        if (exploitOpt.isPresent()) {
            var repo = exploitOpt.get();
            // Devolvemos HTML ya formateado con la alerta y el link
            return String.format(
                    "<div class='alert alert-danger mt-3' role='alert'>" +
                            "  <h5 class='alert-heading'>⚠️ ¡Alerta Crítica! Posible Exploit Público Detectado</h5>" +
                            "  <p>Se ha encontrado un repositorio en GitHub que podría contener código para explotar esta vulnerabilidad (Proof of Concept).</p>" +
                            "  <hr>" +
                            "  <p class='mb-0'><strong>Repositorio:</strong> %s</p>" +
                            "  <p class='mb-0'><strong>Descripción:</strong> %s</p>" +
                            "  <a href='%s' target='_blank' class='btn btn-danger btn-sm mt-2'>Ver en GitHub</a>" +
                            "</div>",
                    repo.fullName(), (repo.description() != null ? repo.description() : "Sin descripción"), repo.htmlUrl()
            );
        }

        // Si no hay exploit, devolvemos un mensaje tranquilizador
        return "<div class='alert alert-secondary mt-3' role='alert'>" +
                "  <small>🛡️ No se encontraron exploits públicos (PoC) recientes en GitHub para este CVE.</small>" +
                "</div>";
    }
}