package br.com.jefweb.wallet.application.service;

import br.com.jefweb.wallet.application.dto.request.CreateAccountRequest;
import br.com.jefweb.wallet.application.dto.response.AccountResponse;
import br.com.jefweb.wallet.domain.model.Account;
import br.com.jefweb.wallet.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor

public class AccountService {
    private final AccountRepository accountRepository;

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        if (accountRepository.existsByDocument(request.document())) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este documento.");
        }

        Account account = Account.builder()
            .holderName(request.holderName())
            .document(request.document())
            .balance(request.initialBalance() != null ? request.initialBalance() : BigDecimal.ZERO)
            .build();

        Account saved = accountRepository.save(account);

        return AccountResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAll() {
        return accountRepository.findAll()
            .stream()
            .map(AccountResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse findById(UUID id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Conta não encontrada: " + id));

        return AccountResponse.fromEntity(account);
    }

    @Transactional
    public void delete(UUID id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Conta não encontrada: " + id));
        accountRepository.delete(account);
    }
}
