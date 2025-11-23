package com.caisse.qasalocu.security_service.config;

import com.caisse.qasalocu.security_service.utils.KeycloakJwtRoleConverter;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Cette configuration est temporaire. Elle sera modifiée pour gérer les tokens JWT (OAuth2) plus tard.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Désactive le CSRF (typiquement désactivé pour les APIs REST)
                .authorizeHttpRequests(authorize -> authorize
                        // 1. Autorise l'accès sans authentification à la route d'inscription
                        .requestMatchers(HttpMethod.POST,"/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh").permitAll()
                        // Exemple : Seul l'admin peut voir la liste
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth").hasRole("ADMINISTRATEUR")
                        // 2. Bloque toutes les autres requêtes (pour l'instant, c'est notre comportement par défaut)
                        .anyRequest().authenticated()
                )
                // On active la validation des JWT via le Resource Server configuré dans le yml
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));


        return http.build();
    }
    // Bean pour faire le lien
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakJwtRoleConverter());
        return converter;
    }
}