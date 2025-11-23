package com.caisse.qasalocu.security_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ActionnaireRequestDTO(
        @NotBlank(message = "Le mail est obligatoire")
        @Email(message = "Format email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
        String password,

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,

        String profession,
        LocalDate dateNaissance,
        String lieuNaissance,
        @NotBlank(message = "Le numéro CNI est obligatoire")
        String numeroCNI,

        String telephone,
        String villeResidence
) {}