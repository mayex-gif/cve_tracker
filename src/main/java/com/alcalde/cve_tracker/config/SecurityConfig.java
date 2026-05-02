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
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Cualquier petición a nuestra app requiere estar autenticado
                        .anyRequest().authenticated()
                )
                // Usamos el formulario de login que trae Spring por defecto
                .formLogin(form -> form
                        .permitAll()
                )
                // Permitimos que cualquiera pueda desloguearse
                .logout(logout -> logout
                        .permitAll()
                );

        return http.build();
    }
}