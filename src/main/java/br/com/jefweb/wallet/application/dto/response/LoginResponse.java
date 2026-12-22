package br.com.jefweb.wallet.application.dto.response;

import java.util.UUID;

public record LoginResponse(
    String accessToken,
    String tokenType,
    Long expiresIn,
    UUID userId,
    String email
) {}
