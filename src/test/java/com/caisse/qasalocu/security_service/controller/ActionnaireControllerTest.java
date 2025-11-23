package com.caisse.qasalocu.security_service.controller;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.ActionnaireResponseDTO;
import com.caisse.qasalocu.security_service.service.IServiceActionnaire;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ActionnaireController.class)
@AutoConfigureMockMvc(addFilters = false)
class ActionnaireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IServiceActionnaire serviceActionnaire;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerActionnaire_ShouldReturnCreated() throws Exception {
        // 1. ARRANGE
        ActionnaireRequestDTO request = new ActionnaireRequestDTO(
                "john@test.com",           // email
                "password123",             // password (CORRIGÉ : > 8 caractères)
                "Doe",                     // nom
                "John",                    // prenom
                "Dev",                     // profession
                LocalDate.of(1995, 5, 20), // dateNaissance
                "Bafoussam",               // lieuNaissance
                "1122334455",              // numeroCNI
                "699999999",               // telephone
                "Douala"                   // villeResidence
        );

        ActionnaireResponseDTO response = new ActionnaireResponseDTO(
                "mongo-id-1",
                "keycloak-id-123",
                "john@test.com",
                "Doe",
                "John",
                "Dev",
                "1122334455",
                "699999999",
                "Douala",
                LocalDate.now(),
                com.caisse.qasalocu.security_service.model.enums.StatutFichage.NON_FICHE
        );

        when(serviceActionnaire.creerActionnaire(any(ActionnaireRequestDTO.class))).thenReturn(response);

        // 2. ACT & ASSERT
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john@test.com"))
                .andExpect(jsonPath("$.keycloakId").value("keycloak-id-123"));
    }

    @Test
    void registerActionnaire_WhenServiceThrowsError_ShouldReturnBadRequest() throws Exception {
        // 1. ARRANGE
        ActionnaireRequestDTO request = new ActionnaireRequestDTO(
                "duplicate@test.com",
                "password123",             // password (CORRIGÉ ici aussi pour éviter l'erreur de validation)
                "Duplicate",
                "User",
                "Manager",
                LocalDate.of(1980, 1, 1),
                "Yaoundé",
                "CNI998877",
                "677777777",
                "Yaoundé"
        );

        // Ici, on veut simuler une erreur métier (Email existe déjà), pas une erreur de validation
        when(serviceActionnaire.creerActionnaire(any(ActionnaireRequestDTO.class)))
                .thenThrow(new RuntimeException("Cet email est déjà utilisé"));

        // 2. ACT & ASSERT
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}