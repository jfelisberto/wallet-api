package br.com.jefweb.wallet.application.dto.response;

import br.com.jefweb.wallet.domain.model.Account;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountResponse(
    UUID id,
    String holderName,
    String document,
    BigDecimal balance,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    public static AccountResponse fromEntity(Account account) {
        return new AccountResponse(
            account.getId(),
            account.getHolderName(),
            account.getDocument(),
            account.getBalance(),
            account.getCreatedAt(),
            account.getUpdatedAt()
        );
    }
}
