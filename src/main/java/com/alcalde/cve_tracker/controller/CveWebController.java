package com.alcalde.cve_tracker.controller;

import com.alcalde.cve_tracker.entity.Vulnerability;
import com.alcalde.cve_tracker.repository.VulnerabilityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CveWebController {

    private final VulnerabilityRepository repository;

    public CveWebController(VulnerabilityRepository repository, com.alcalde.cve_tracker.service.GeminiAiService aiService) {
        this.repository = repository;
        this.aiService = aiService;
    }

    @GetMapping("/")
    public String mostrarInicio(
            // Pedimos en qué página estamos (por defecto la 0, que es la primera)
            @RequestParam(defaultValue = "0") int page,
            // Pedimos una palabra clave para buscar (puede ser nula si no buscaron nada)
            @RequestParam(required = false) String keyword,
            Model model) {

        // Configuramos la página: queremos la página actual y mostrar 10 registros por página
        Pageable pageable = PageRequest.of(page, 10);
        Page<Vulnerability> cvePage;

        // Si el usuario escribió algo en el buscador, usamos el método nuevo
        if (keyword != null && !keyword.isEmpty()) {
            cvePage = repository.findByDescriptionContainingIgnoreCase(keyword, pageable);
        } else {
            // Si no buscó nada, traemos todos, pero paginados
            cvePage = repository.findAll(pageable);
        }

        // Enviamos los datos al HTML
        model.addAttribute("cvePage", cvePage);
        model.addAttribute("keyword", keyword); // Devolvemos la palabra para que quede en la barra de búsqueda

        return "index";
    }

    // Inyectá el nuevo servicio en el constructor de tu CveWebController
    private final com.alcalde.cve_tracker.service.GeminiAiService aiService;

    // Acordate de actualizar el constructor para recibir ambos:
    // public CveWebController(VulnerabilityRepository repository, GeminiAiService aiService) { ... }

    @GetMapping("/cve/{id}")
    public String mostrarDetalleCve(@org.springframework.web.bind.annotation.PathVariable String id, Model model) {
        var cveOptional = repository.findById(id);

        if (cveOptional.isPresent()) {
            model.addAttribute("cve", cveOptional.get());
            // YA NO llamamos a aiService acá. Retornamos la vista inmediatamente.
            return "detalle";
        }
        return "redirect:/";
    }
}