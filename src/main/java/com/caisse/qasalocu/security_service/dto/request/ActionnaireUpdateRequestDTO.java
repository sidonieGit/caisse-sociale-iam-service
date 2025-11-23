package com.caisse.qasalocu.security_service.dto.request;

import java.time.LocalDate;

public record ActionnaireUpdateRequestDTO(
        String nom,
        String prenom,
        String profession,
        String adresse,
        String telephone,
        String villeResidence,
        String lieuNaissance, // En cas de correction
        LocalDate dateNaissance // En cas de correction
) {}