package br.com.jefweb.wallet.infrastructure.web;

import br.com.jefweb.wallet.application.dto.request.CreateAccountRequest;
import br.com.jefweb.wallet.application.dto.response.AccountResponse;
import br.com.jefweb.wallet.application.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Contas bancárias", description = "Manipulação das contas")
public class AccountController {
    private final AccountService accountService;

    @Operation(summary = "Cadastro da conta", description = "Realiza o cadastro da conta")
    @PostMapping
    public ResponseEntity<AccountResponse> create(@RequestBody @Valid CreateAccountRequest request) {
        AccountResponse response = accountService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Listar contas", description = "Lista contas cadastradas")
    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAll() {
        return ResponseEntity.ok(accountService.findAll());
    }

    @Operation(summary = "Listar uma conta", description = "Lista conta ativa informada pelo UUID")
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(accountService.findById(id));
    }

    @Operation(summary = "Apaga uma conta", description = "Apaga logicamente uma conta informada pelo UUID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
