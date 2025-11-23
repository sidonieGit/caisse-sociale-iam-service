package com.caisse.qasalocu.security_service.mapper;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.ActionnaireResponseDTO;
import com.caisse.qasalocu.security_service.model.Actionnaire;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ActionnaireMapper {

    // 1. Mappage Request DTO -> Entity (Utilisé lors de l'inscription)
    // Nous ignorons l'ID, Keycloak ID, et la date d'inscription
    // car ils sont générés ou ajoutés par la logique du service.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "keycloakId", ignore = true)
    @Mapping(target = "dateInscription", ignore = true)
    @Mapping(target = "statutFichage", ignore = true)
    Actionnaire toEntity(ActionnaireRequestDTO dto);

    // Assurez-vous que la signature est correcte: ActionnaireResponseDTO toDto(Actionnaire entity)
    ActionnaireResponseDTO toDto(Actionnaire entity);
}