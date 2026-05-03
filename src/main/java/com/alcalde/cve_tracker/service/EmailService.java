package com.alcalde.cve_tracker.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Agregamos el Value para traer tu mail desde el properties
    @org.springframework.beans.factory.annotation.Value("${spring.mail.username}")
    private String remitente;

    public void enviarAlerta(String destinatario, String cveId, String descripcion) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(remitente); // <--- ESTO ES CLAVE
        message.setTo(destinatario);
        message.setSubject("⚠️ ALERTA DE SEGURIDAD: " + cveId);
        message.setText(descripcion);

        mailSender.send(message);
        System.out.println("📧 Alerta enviada con éxito a: " + destinatario);
    }
}