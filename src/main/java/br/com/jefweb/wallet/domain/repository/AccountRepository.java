package br.com.jefweb.wallet.domain.repository;

import br.com.jefweb.wallet.domain.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    boolean existsByDocument(String documment);
}
