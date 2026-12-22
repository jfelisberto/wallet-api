package br.com.jefweb.wallet.infrastructure.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.jefweb.wallet.application.dto.request.LoginRequest;
import br.com.jefweb.wallet.application.dto.response.LoginResponse;
import br.com.jefweb.wallet.application.service.AuthService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login e revogação de tokens JWT")
public class AuthController {

    private final AuthService authService;

    @Operation(operationId = "authLogin", summary = "Realiza login", description = "Valida credenciais com e retorna um JWT.")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(operationId = "authLogout", summary = "Logout da sessão atual", description = "Revoga o JTI do token atual no Redis")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorizationHeader) {
        authService.logout(authorizationHeader);
        return ResponseEntity.noContent().build();
    }

    @Hidden
    @Operation(operationId = "authLogoutAll", summary = "Logout de todas as sessões")
    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(@RequestHeader("Authorization") String authorizationHeader) {
        authService.logoutAll(authorizationHeader);
        return ResponseEntity.noContent().build();
    }
}
