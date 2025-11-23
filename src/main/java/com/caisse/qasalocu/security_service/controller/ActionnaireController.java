package com.caisse.qasalocu.security_service.controller;

import com.caisse.qasalocu.security_service.dto.request.ActionnaireRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.ActionnaireUpdateRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.LoginRequestDTO;
import com.caisse.qasalocu.security_service.dto.request.RefreshTokenRequestDTO;
import com.caisse.qasalocu.security_service.dto.response.ActionnaireResponseDTO;
import com.caisse.qasalocu.security_service.dto.response.LoginResponseDTO;
import com.caisse.qasalocu.security_service.service.IServiceActionnaire;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class ActionnaireController {

    private final IServiceActionnaire serviceActionnaire;

    @PostMapping("/register")
    public ResponseEntity<ActionnaireResponseDTO> register(@Valid @RequestBody ActionnaireRequestDTO request) {
        ActionnaireResponseDTO createdUser = serviceActionnaire.creerActionnaire(request);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        LoginResponseDTO response = serviceActionnaire.login(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/me")
    public ResponseEntity<ActionnaireResponseDTO> getMyProfile(@AuthenticationPrincipal Jwt principal) {
        // Keycloak met l'email dans le claim "email" ou "preferred_username"
        String email = principal.getClaimAsString("email");

        ActionnaireResponseDTO response = serviceActionnaire.getActionnaireByEmail(email);
        return ResponseEntity.ok(response);
    }
    // Seul l'admin devrait pouvoir faire ça (on sécurisera les rôles plus tard)
    @GetMapping
    public ResponseEntity<Page<ActionnaireResponseDTO>> getAllActionnaires(Pageable pageable) {
        return ResponseEntity.ok(serviceActionnaire.getAllActionnaires(pageable));
    }

    // Ajouter un rôle à un utilisateur
    @PutMapping("/{userId}/role/{roleName}")
    public ResponseEntity<Void> assignRole(@PathVariable String userId, @PathVariable String roleName) {
        serviceActionnaire.assignRole(userId, roleName);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refresh(@RequestBody RefreshTokenRequestDTO request) {
        return ResponseEntity.ok(serviceActionnaire.refreshToken(request.refreshToken()));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ActionnaireResponseDTO> updateActionnaire(@PathVariable String id, @RequestBody ActionnaireUpdateRequestDTO request) {
        return ResponseEntity.ok(serviceActionnaire.updateActionnaire(id, request));
    }

    @PatchMapping("/{id}/fichage")
    public ResponseEntity<Void> changerStatutFichage(@PathVariable String id, @RequestParam boolean status) {
        serviceActionnaire.ficherActionnaire(id, status);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActionnaire(@PathVariable String id) {
        serviceActionnaire.deleteActionnaire(id);
        return ResponseEntity.noContent().build();
    }
    // RETIRER un rôle (DELETE)
    @DeleteMapping("/{userId}/role/{roleName}")
    public ResponseEntity<Void> removeRole(@PathVariable String userId, @PathVariable String roleName) {
        serviceActionnaire.removeRole(userId, roleName);
        return ResponseEntity.noContent().build();
    }

    // LISTER les rôles (Pour le menu déroulant de l'Admin)
    @GetMapping("/roles")
    public ResponseEntity<List<String>> getAllRoles() {
        return ResponseEntity.ok(serviceActionnaire.getAvailableRoles());
    }
}
