package com.alcalde.cve_tracker.dto;

import java.util.List;

// El molde principal que atrapa la lista "vulnerabilities"
public record NvdResponse(List<VulnerabilityItem> vulnerabilities) {

    public record VulnerabilityItem(Cve cve) {}

    public record Cve(
            String id,
            List<Description> descriptions,
            Metrics metrics
    ) {}

    public record Description(
            String lang,
            String value
    ) {}

    public record Metrics(
            // Nota: Las vulnerabilidades viejas (como las de 1999 de tu consola) usan V2.
            // Las modernas usan cvssMetricV31. Mapeamos V2 por ahora para tu prueba.
            List<CvssMetricV2> cvssMetricV2
    ) {}

    public record CvssMetricV2(CvssData cvssData) {}

    public record CvssData(double baseScore) {}
}