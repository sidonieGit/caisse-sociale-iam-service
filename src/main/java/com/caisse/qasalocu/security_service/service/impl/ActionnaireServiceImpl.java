package com.caisse.qasalocu.security_service.service.impl;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.ActionnaireUpdateRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.LoginRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.ActionnaireResponseDTO;
import com.caisse.qasalocu.security_service.dto.response.LoginResponseDTO;
import com.caisse.qasalocu.security_service.mapper.ActionnaireMapper;
import com.caisse.qasalocu.security_service.model.Actionnaire;
import com.caisse.qasalocu.security_service.model.enums.StatutFichage;
import com.caisse.qasalocu.security_service.repository.ActionnaireRepository;
import com.caisse.qasalocu.security_service.service.IServiceActionnaire;
import com.caisse.qasalocu.security_service.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActionnaireServiceImpl implements IServiceActionnaire {

    private final ActionnaireRepository actionnaireRepository;
    private final KeycloakService keycloakService;
    private final ActionnaireMapper actionnaireMapper;

    @Override
    public ActionnaireResponseDTO creerActionnaire(ActionnaireRequestDTO request) {
        log.info("Tentative d'inscription pour l'email : {}", request.email());

        // 1. Vérification de l'existence de l'email
        if (actionnaireRepository.existsByEmail(request.email())) {
            log.warn("Tentative de création d'actionnaire avec un email déjà existant: {}", request.email());
            throw new RuntimeException("Cet email est déjà utilisé par un autre actionnaire");
        }

        String keycloakId;
        // 2. Création de l'utilisateur Keycloak avec gestion d'erreur pour le debug
        try {
            keycloakId = keycloakService.createUser(request);
        } catch (Exception e) {
            log.error("Échec de la création de l'utilisateur Keycloak pour l'email {}: {}", request.email(), e.getMessage());
            // Relancer une exception qui peut être interceptée par un @ControllerAdvice
            // Si vous recevez 400 Bad Request, c'est probablement ici que ça se passe
            throw new RuntimeException("Erreur lors de la création du compte Keycloak: " + e.getMessage(), e);
        }


        // 3. Mapping DTO vers Entité
        Actionnaire actionnaire = actionnaireMapper.toEntity(request);

        // 4. Complément des données de l'entité
        actionnaire.setKeycloakId(keycloakId);
        actionnaire.setDateInscription(LocalDate.now());

        // 5. Sauvegarde dans MongoDB
        Actionnaire savedActionnaire = actionnaireRepository.save(actionnaire);
        log.info("Actionnaire enregistré en DB avec ID: {}", savedActionnaire.getId());

        // 6. Mapping Entité vers DTO de Réponse et retour
        return actionnaireMapper.toDto(savedActionnaire);
    }


    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        log.info("Tentative de connexion pour : {}", request.email());
        // On délègue simplement à KeycloakService
        return keycloakService.login(request);
    }

    @Override
    public ActionnaireResponseDTO getActionnaireByEmail(String email) {
        Actionnaire actionnaire = actionnaireRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + email));
        return actionnaireMapper.toDto(actionnaire);
    }
    @Override
    public Page<ActionnaireResponseDTO> getAllActionnaires(Pageable pageable) {
        return actionnaireRepository.findAll(pageable)
                .map(actionnaireMapper::toDto);
    }
    @Override
    public void assignRole(String userId, String roleName) {
        keycloakService.assignRole(userId, roleName);
    }
    @Override
    public LoginResponseDTO refreshToken(String refreshToken) {
        return keycloakService.refreshToken(refreshToken);
    }
    @Override
    public ActionnaireResponseDTO updateActionnaire(String id, ActionnaireUpdateRequestDTO dto) {
        // 1. Récupérer l'actionnaire en DB
        Actionnaire actionnaire = actionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Actionnaire introuvable"));

        // 2. Mise à jour des champs (si non nuls)
        if (dto.nom() != null) actionnaire.setNom(dto.nom());
        if (dto.prenom() != null) actionnaire.setPrenom(dto.prenom());
        if (dto.profession() != null) actionnaire.setProfession(dto.profession());
        if (dto.telephone() != null) actionnaire.setTelephone(dto.telephone());
        if (dto.villeResidence() != null) actionnaire.setVilleResidence(dto.villeResidence());
        // ... autres champs si besoin

        // 3. Propager la modif (Nom/Prénom) vers Keycloak
        try {
            keycloakService.updateUser(actionnaire.getKeycloakId(), dto);
        } catch (Exception e) {
            log.warn("Erreur lors de la mise à jour Keycloak (non critique): {}", e.getMessage());
        }

        // 4. Sauvegarder Mongo
        Actionnaire saved = actionnaireRepository.save(actionnaire);
        return actionnaireMapper.toDto(saved);
    }

    @Override
    public void deleteActionnaire(String id) {
        Actionnaire actionnaire = actionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Actionnaire introuvable"));

        // 1. Supprimer dans Keycloak d'abord
        try {
            keycloakService.deleteUser(actionnaire.getKeycloakId());
        } catch (Exception e) {
            log.error("Impossible de supprimer l'utilisateur Keycloak", e);
            // On continue quand même pour nettoyer la DB locale ?
            // Ou on bloque ? Ici on continue.
        }

        // 2. Supprimer dans MongoDB
        actionnaireRepository.delete(actionnaire);
    }

    @Override
    public void ficherActionnaire(String id, boolean estFiche) {
        Actionnaire actionnaire = actionnaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Actionnaire introuvable"));

// Assure-toi d'avoir : import com.caisse.qasalocu.security_service.model.enums.StatutFichage; ou qu'elle soit statique dans Actionnaire
        actionnaire.setStatutFichage(estFiche ? StatutFichage.FICHE : StatutFichage.NON_FICHE);
        actionnaireRepository.save(actionnaire);
        log.info("Statut fichage mis à jour pour l'utilisateur {} : {}", id, estFiche);
    }
    @Override
    public void removeRole(String userId, String roleName) {
        keycloakService.removeRole(userId, roleName);
    }

    @Override
    public List<String> getAvailableRoles() {
        return keycloakService.getAllRoles();
    }
}