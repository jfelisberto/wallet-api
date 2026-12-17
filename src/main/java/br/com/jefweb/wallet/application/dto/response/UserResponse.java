package br.com.jefweb.wallet.application.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

import br.com.jefweb.wallet.domain.model.User;

public record UserResponse(
    UUID id,
    String name,
    String email,
    OffsetDateTime emailVerifiedAt,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getEmailVerifiedAt(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
