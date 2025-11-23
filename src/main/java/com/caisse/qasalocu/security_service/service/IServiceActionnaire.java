package com.caisse.qasalocu.security_service.service;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.ActionnaireUpdateRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.LoginRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.ActionnaireResponseDTO;
import com.caisse.qasalocu.security_service.dto.response.LoginResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface IServiceActionnaire {
    ActionnaireResponseDTO creerActionnaire(ActionnaireRequestDTO request);
    LoginResponseDTO login(LoginRequestDTO request);
    ActionnaireResponseDTO getActionnaireByEmail(String email);
    Page<ActionnaireResponseDTO> getAllActionnaires(Pageable pageable);
    void assignRole(String userId, String roleName);
    ActionnaireResponseDTO updateActionnaire(String id, ActionnaireUpdateRequestDTO dto);
    void deleteActionnaire(String id);
    void ficherActionnaire(String id, boolean estFiche); // True = FICHE, False = NON_FICHE

    LoginResponseDTO refreshToken(String refreshToken);
    void removeRole(String userId, String roleName);
    List<String> getAvailableRoles();
}
