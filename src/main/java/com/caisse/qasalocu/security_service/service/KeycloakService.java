package com.caisse.qasalocu.security_service.service;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.ActionnaireUpdateRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.LoginRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.LoginResponseDTO;

import java.util.List;

public interface KeycloakService {
    String createUser(ActionnaireRequestDTO request);
    LoginResponseDTO login(LoginRequestDTO request);
    void assignRole(String userId, String roleName);
    LoginResponseDTO refreshToken(String refreshToken);
    void updateUser(String keycloakId, ActionnaireUpdateRequestDTO dto);
    void deleteUser(String keycloakId);
    // Ajoute ces deux signatures
    void removeRole(String userId, String roleName);
    List<String> getAllRoles();
}
