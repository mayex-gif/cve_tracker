package com.alcalde.cve_tracker.repository;

import com.alcalde.cve_tracker.entity.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {
    // Si más adelante queremos buscar si un mail ya existe, este método lo hace solo
    boolean existsByEmail(String email);
}