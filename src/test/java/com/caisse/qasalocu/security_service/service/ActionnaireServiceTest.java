package com.caisse.qasalocu.security_service.service;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.ActionnaireResponseDTO;
import com.caisse.qasalocu.security_service.model.Actionnaire;
import com.caisse.qasalocu.security_service.repository.ActionnaireRepository;
import com.caisse.qasalocu.security_service.service.impl.ActionnaireServiceImpl;
import com.caisse.qasalocu.security_service.mapper.ActionnaireMapper;
import com.caisse.qasalocu.security_service.service.KeycloakService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionnaireServiceImplTest {

    @Mock
    private ActionnaireRepository repository;
    @Mock
    private KeycloakService keycloakService;
    @Mock
    private ActionnaireMapper mapper;

    @InjectMocks
    private ActionnaireServiceImpl service;

    @Test
    void shouldCreateActionnaire_WhenValidRequest() {
        // GIVEN
        // Correction : Ajout des nouveaux champs (CNI, DateNaissance, Lieu, etc.)
        ActionnaireRequestDTO request = new ActionnaireRequestDTO(
                "test@caisse.com", "password123", "Doe", "John",
                "Dev", LocalDate.of(1990, 1, 1), "Yaoundé",
                "CNI123", "699000000", "Douala"
        );

        Actionnaire actionnaireEntity = Actionnaire.builder().email("test@caisse.com").build();
        Actionnaire savedEntity = Actionnaire.builder().id("mongo-id").email("test@caisse.com").keycloakId("keycloak-id").build();

        // Correction : Ajout des champs dans la réponse attendue
        ActionnaireResponseDTO expectedResponse = new ActionnaireResponseDTO(
                "mongo-id",
                "keycloak-id",
                "test@caisse.com",
                "Doe",
                "John",
                "Dev",
                "CNI123456789",
                "699000000",
                "Douala",
                LocalDate.now(),
                com.caisse.qasalocu.security_service.model.enums.StatutFichage.NON_FICHE
        );

        // Mocking behaviors
        when(repository.existsByEmail(request.email())).thenReturn(false);
        when(keycloakService.createUser(request)).thenReturn("keycloak-id");
        when(mapper.toEntity(request)).thenReturn(actionnaireEntity);
        when(repository.save(any(Actionnaire.class))).thenReturn(savedEntity);
        when(mapper.toDto(savedEntity)).thenReturn(expectedResponse);

        // WHEN
        ActionnaireResponseDTO result = service.creerActionnaire(request);

        // THEN
        assertNotNull(result);
        assertEquals("mongo-id", result.id());
        assertEquals("keycloak-id", result.keycloakId());
        assertEquals("CNI123456789", result.numeroCNI()); // Vérif supplémentaire

        // Vérifier que les méthodes ont bien été appelées
        verify(keycloakService).createUser(request);
        verify(repository).save(actionnaireEntity);
    }
}