package com.caisse.qasalocu.security_service.config;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration pour initialiser et fournir l'instance Keycloak Admin Client
 * utilisée pour interagir avec l'API REST Keycloak (ex: création d'utilisateurs).
 * * L'authentification est effectuée via 'Client Credentials Grant' (client-id et client-secret).
 */
@Configuration
public class KeycloakAdminClientConfig {

    // Injecte les propriétés définies dans application.yml sous 'app.keycloak'

    @Value("${app.keycloak.server-url}")
    private String serverUrl;

    @Value("${app.keycloak.admin-realm}")
    private String adminRealm; // Généralement 'master'

    @Value("${app.keycloak.client-id}")
    private String clientId;

    @Value("${app.keycloak.client-secret}")
    private String clientSecret;

    @Bean
    public Keycloak keycloakAdminClient() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(adminRealm) // IMPORTANT: Le realm pour l'authentification est le MASTER realm
                .clientId(clientId) // L'ID du client (security-service-client)
                .clientSecret(clientSecret) // Le secret du client
                .grantType("client_credentials") // Le type d'octroi de jeton
                .build();
    }
}