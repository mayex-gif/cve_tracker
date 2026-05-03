package com.alcalde.cve_tracker.controller;

import com.alcalde.cve_tracker.entity.Subscriber;
import com.alcalde.cve_tracker.entity.Vulnerability;
import com.alcalde.cve_tracker.repository.VulnerabilityRepository;
import com.alcalde.cve_tracker.repository.SubscriberRepository;
import com.alcalde.cve_tracker.service.EmailService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CveWebController {

    private final VulnerabilityRepository repository;
    private final SubscriberRepository subscriberRepository;
    private final EmailService emailService;

    public CveWebController(VulnerabilityRepository repository, com.alcalde.cve_tracker.service.GeminiAiService aiService
    , SubscriberRepository subscriberRepository, EmailService emailService) {
        this.repository = repository;
        this.aiService = aiService;
        this.subscriberRepository = subscriberRepository;
        this.emailService = emailService;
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

//    @PostMapping("/suscribirse")
//    public String procesarSuscripcion(@RequestParam String email, @RequestParam String technologies) {
//        // Limpiamos espacios y pasamos a minúsculas para que la búsqueda sea más robusta
//        String techLimpia = technologies.toLowerCase().trim();
//        subscriberRepository.save(new Subscriber(email, techLimpia));
//        return "redirect:/?suscrito=true";
//    }
    @PostMapping("/suscribirse")
    public String procesarSuscripcion(@RequestParam String email, @RequestParam String technologies) {
        // 1. Guardamos en la DB
        String techLimpia = technologies.toLowerCase().trim();
        subscriberRepository.save(new Subscriber(email, techLimpia));

        // 2. PRUEBA DE ENVÍO: Mandamos un mail de confirmación inmediato
        try {
            emailService.enviarAlerta(email, "BIENVENIDA", "Has activado las alertas para: " + techLimpia);
        } catch (Exception e) {
            System.err.println("❌ Error enviando mail de prueba: " + e.getMessage());
        }

        return "redirect:/?suscrito=true";
    }
}