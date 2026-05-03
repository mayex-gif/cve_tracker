package com.alcalde.cve_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 1. EL ENCRIPTADOR: Le decimos a Spring que use BCrypt para los hashes de contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. EL USUARIO: Creamos un usuario "admin" en la memoria de la aplicación
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.builder()
                .username("admin")
                // En un caso real, este hash vendría de la base de datos.
                // Acá estamos hasheando la palabra "seguridad123" en tiempo de ejecución.
                .password(passwordEncoder().encode("admin123"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }

    // 3. LAS REGLAS: Qué rutas están protegidas y cómo entramos
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Agregamos rutas comunes de navegadores que no deben requerir login ni guardarse
                        .requestMatchers("/", "/css/**", "/js/**", "/favicon.ico", "/.well-known/**").permitAll()

                        .requestMatchers("/suscribirse", "/api/cve/**", "/cve/{id}").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        // El 'false' es clave: si venía de una URL guardada, va a esa URL.
                        // Si entró directo al login, va al "/"
                        .defaultSuccessUrl("/", false)
                        .permitAll()
                )
                .logout(logout -> logout.permitAll());

        return http.build();
    }
}