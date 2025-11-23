package com.caisse.qasalocu.security_service.model;
import com.caisse.qasalocu.security_service.model.enums.StatutFichage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
@Document(collection = "actionnaires")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Actionnaire {
    @Id
    private String id;

    @Indexed(unique = true)
    private String keycloakId;

    @Indexed(unique = true)
    private String email; // L'email sert d'identifiant unique métier

    private String nom;
    private String prenom;
    private String profession;

    private LocalDate dateNaissance;
    private String lieuNaissance;

    private String numeroCNI;
    private LocalDate dateDelivranceCNI;
    private String lieuDelivranceCNI;

    private String adresse;
    private String telephone;
    private String villeResidence; // Yaoundé, Douala, etc.

    private String photoProfilUrl; // Stockage de l'URL après upload

    @Builder.Default
    private StatutFichage statutFichage = StatutFichage.NON_FICHE;

    @Builder.Default
    private LocalDate dateInscription = LocalDate.now();


}