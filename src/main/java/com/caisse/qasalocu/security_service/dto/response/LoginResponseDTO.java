package com.caisse.qasalocu.security_service.dto.response;

public record LoginResponseDTO(
        String accessToken,
        String refreshToken, // Optionnel pour l'instant
        String expiresIn,
        String tokenType
) {}