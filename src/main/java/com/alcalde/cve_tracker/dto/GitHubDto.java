package com.alcalde.cve_tracker.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class GitHubDto {

    public record GitHubResponse(
            @JsonProperty("total_count") int totalCount,
            List<Repository> items
    ) {}

    public record Repository(
            @JsonProperty("full_name") String fullName,
            @JsonProperty("html_url") String htmlUrl,
            String description,
            @JsonProperty("stargazers_count") int stars
    ) {}
}