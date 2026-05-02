package com.alcalde.cve_tracker.dto;

import java.util.List;

public class GeminiDto {

    // Molde para ENVIAR la pregunta
    public record GeminiRequest(List<Content> contents) {}

    public record Content(List<Part> parts) {}

    public record Part(String text) {}

    // Molde para RECIBIR la respuesta
    public record GeminiResponse(List<Candidate> candidates) {}

    public record Candidate(Content content) {}
}