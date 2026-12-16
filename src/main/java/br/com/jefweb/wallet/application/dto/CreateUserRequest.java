package br.com.jefweb.wallet.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 255)
    String name,

    @NotBlank(message = "O e-mail é obrigatório")
    @Size(max = 155)
    String email,

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 6, max = 100)
    String password,

    @Size(max = 2048)
    String avatar
) {}
