package br.com.jefweb.wallet.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateAccountRequest(
    @NotBlank(message = "O nome do titular é obrigatório")
    @Size(max = 150)
    String holderName,

    @NotBlank(message = "O documento é obrigatório")
    @Size(max = 20)
    String document,

    @PositiveOrZero(message = "O saldo inicial não pode ser negativo")
    BigDecimal initialBalance
) {}
