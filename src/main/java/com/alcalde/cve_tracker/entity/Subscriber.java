package com.alcalde.cve_tracker.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subscriber")
public class Subscriber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // Acá guardaremos lo que le interesa separado por comas. Ej: "linux, apache, java"
    @Column(nullable = false)
    private String technologies;

    // Constructores, Getters y Setters
    public Subscriber() {}

    public Subscriber(String email, String technologies) {
        this.email = email;
        this.technologies = technologies;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTechnologies() { return technologies; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }
}