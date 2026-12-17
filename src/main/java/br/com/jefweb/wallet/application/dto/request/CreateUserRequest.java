package br.com.jefweb.wallet.application.dto.request;

import br.com.jefweb.wallet.application.dto.validation.PasswordMatches;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@PasswordMatches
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

    @NotBlank(message = "A senha de confirmação é obrigatória")
    @Size(min = 6, max = 100)
    String passwordConfirmation,

    @Size(max = 2048)
    String avatar
) {}
