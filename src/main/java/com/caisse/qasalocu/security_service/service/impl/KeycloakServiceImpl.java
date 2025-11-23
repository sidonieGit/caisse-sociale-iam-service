package com.caisse.qasalocu.security_service.service.impl;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.ActionnaireUpdateRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.LoginRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.LoginResponseDTO;
import com.caisse.qasalocu.security_service.service.KeycloakService;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

/*
@Service
public class KeycloakService {

    /**
     * Méthode squelette pour satisfaire le compilateur.
     * Sera implémentée réellement plus tard.

    public String createUser(ActionnaireRequestDTO request) {
        // Pour l'instant, on ne fait rien, on simule juste l'existence de la méthode
        return "id-keycloak-simule";
    }*/
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class KeycloakServiceImpl implements KeycloakService {

    @Value("${app.keycloak.server-url}")
    private String serverUrl;

    @Value("${app.keycloak.realm}")
    private String userRealm; // Realm métier

    @Value("${app.keycloak.admin-realm}")
    private String adminRealm; // "master"

    @Value("${app.keycloak.client-id}")
    private String clientId;

    @Value("${app.keycloak.client-secret}")
    private String clientSecret;

    private Keycloak getKeycloakInstance() {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(userRealm)  // On doit s'authentifier sur "caisse-sociale-realm" car c'est là qu'est le client//
                .clientId(clientId)
                .clientSecret(clientSecret)
                .grantType("client_credentials")
                .build();
    }

    @Override
    public String createUser(ActionnaireRequestDTO request) {
        log.info("Création de l'utilisateur Keycloak : {}", request.email());

        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(request.email());
        user.setEmail(request.email());
        user.setFirstName(request.prenom());
        user.setLastName(request.nom());
        user.setEmailVerified(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setTemporary(false);
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.password());
        user.setCredentials(List.of(credential));

        Keycloak keycloak = getKeycloakInstance();

        try (Response response = keycloak.realm(userRealm).users().create(user)) {

            if (response.getStatus() == 201) {
                String path = response.getLocation().getPath();
                String userId = path.substring(path.lastIndexOf("/") + 1);
                log.info("Utilisateur Keycloak créé avec succès. ID: {}", userId);
                return userId;
            }

            if (response.getStatus() == 409) {
                throw new RuntimeException("Cet utilisateur existe déjà.");
            }

            log.error("Keycloak Error {}: {}", response.getStatus(), response);
            throw new RuntimeException("Erreur Keycloak");
        }
    }


    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        try {
            // On crée une instance temporaire de Keycloak juste pour cet utilisateur
            // Cela simule une connexion directe
            Keycloak keycloakUser = KeycloakBuilder.builder()
                    .serverUrl(serverUrl)
                    .realm(userRealm) // caisse-sociale-realm
                    .clientId(clientId)
                    .clientSecret(clientSecret)
                    .grantType("password") // Important : on utilise le grant password
                    .username(request.email())
                    .password(request.password())
                    .build();

            // On demande le token manager pour récupérer l'access token
            AccessTokenResponse tokenResponse = keycloakUser.tokenManager().getAccessToken();

            return new LoginResponseDTO(
                    tokenResponse.getToken(),
                    tokenResponse.getRefreshToken(),
                    String.valueOf(tokenResponse.getExpiresIn()),
                    tokenResponse.getTokenType()
            );

        } catch (Exception e) {
            log.error("Erreur lors du login Keycloak pour {}: {}", request.email(), e.getMessage());
            throw new RuntimeException("Identifiants incorrects ou erreur Keycloak");
        }
    }

    @Override
    public void assignRole(String userId, String roleName) {
        Keycloak keycloak = getKeycloakInstance();

        // Attention : Le rôle doit exister dans Keycloak AVANT de l'assigner
        // Va dans Keycloak -> Realm Roles -> Create Role -> "ADMINISTRATEUR"

        try {
            var userResource = keycloak.realm(userRealm).users().get(userId);
            var roleRepresentation = keycloak.realm(userRealm).roles().get(roleName).toRepresentation();

            userResource.roles().realmLevel().add(Collections.singletonList(roleRepresentation));
            log.info("Rôle {} ajouté à l'user {}", roleName, userId);
        } catch (Exception e) {
            log.error("Erreur lors de l'assignation du rôle", e);
            throw new RuntimeException("Impossible d'assigner le rôle (Vérifiez qu'il existe dans Keycloak)");
        }
    }

    @Override
    public LoginResponseDTO refreshToken(String refreshToken) {
        String url = serverUrl + "/realms/" + userRealm + "/protocol/openid-connect/token";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", clientId);
        map.add("client_secret", clientSecret);
        map.add("grant_type", "refresh_token");
        map.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

        try {
            // On appelle l'URL de Keycloak comme si on était Postman
            ResponseEntity<AccessTokenResponse> response = restTemplate.postForEntity(url, request, AccessTokenResponse.class);
            AccessTokenResponse body = response.getBody();

            if (body == null) throw new RuntimeException("Réponse vide de Keycloak");

            return new LoginResponseDTO(
                    body.getToken(),
                    body.getRefreshToken(),
                    String.valueOf(body.getExpiresIn()),
                    body.getTokenType()
            );
        } catch (Exception e) {
            log.error("Impossible de rafraîchir le token", e);
            throw new RuntimeException("Refresh token invalide ou expiré");
        }
    }

    @Override
    public void updateUser(String keycloakId, ActionnaireUpdateRequestDTO dto) {
        Keycloak keycloak = getKeycloakInstance();
        UserResource userResource = keycloak.realm(userRealm).users().get(keycloakId);

        UserRepresentation user = userResource.toRepresentation();
        if (dto.nom() != null) user.setLastName(dto.nom());
        if (dto.prenom() != null) user.setFirstName(dto.prenom());

        userResource.update(user);
    }

    @Override
    public void deleteUser(String keycloakId) {
        Keycloak keycloak = getKeycloakInstance();
        keycloak.realm(userRealm).users().delete(keycloakId);
        log.info("Utilisateur Keycloak supprimé : {}", keycloakId);
    }

    @Override
    public void removeRole(String userId, String roleName) {
        Keycloak keycloak = getKeycloakInstance();
        UserResource userResource = keycloak.realm(userRealm).users().get(userId);

        try {
            RoleRepresentation roleRepresentation = keycloak.realm(userRealm).roles().get(roleName).toRepresentation();
            userResource.roles().realmLevel().remove(Collections.singletonList(roleRepresentation));
            log.info("Rôle {} retiré de l'utilisateur {}", roleName, userId);
        } catch (Exception e) {
            log.error("Erreur lors du retrait du rôle", e);
            throw new RuntimeException("Impossible de retirer le rôle");
        }
    }

    @Override
    public List<String> getAllRoles() {
        Keycloak keycloak = getKeycloakInstance();
        return keycloak.realm(userRealm).roles().list().stream()
                .map(RoleRepresentation::getName)
                .filter(role -> !role.startsWith("default-")) // On filtre les rôles techniques Keycloak
                .filter(role -> !role.equals("uma_authorization"))
                .toList();
    }

}
