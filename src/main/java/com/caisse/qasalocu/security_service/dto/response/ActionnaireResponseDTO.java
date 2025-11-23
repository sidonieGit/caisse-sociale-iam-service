package com.caisse.qasalocu.security_service.dto.response;

import com.caisse.qasalocu.security_service.model.enums.StatutFichage;

import java.time.LocalDate;

/**
 * Représente les données de l'actionnaire renvoyées après une opération réussie (ex: inscription, consultation).
 * Cette classe exclut les informations sensibles comme le mot de passe.
 *
 * Nous utilisons un record pour cette DTO, car il est immuable et concis.
 */
public record ActionnaireResponseDTO(
        String id,// ID MongoDB (technique) ou Keycloak (technique)
        String keycloakId,// ID Keycloak (technique)
        String email,
        String nom,
        String prenom,
        String profession,
        String numeroCNI,
        String telephone,
        String villeResidence,
        LocalDate dateInscription,
        StatutFichage statutFichage

) {
    // Le corps du record est vide car les getters, le constructeur, equals, hashCode et toString sont générés automatiquement.
}