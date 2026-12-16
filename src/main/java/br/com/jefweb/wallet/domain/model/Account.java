package br.com.jefweb.wallet.domain.model;

import java.math.BigDecimal;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;

import br.com.jefweb.wallet.domain.model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@SoftDelete(strategy = SoftDeleteType.TIMESTAMP, columnName = "deleted_at")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Account extends BaseEntity {

    @Column(name = "holder_name", nullable = false, length = 150)
    private String holderName;

    @Column(nullable = false, unique = true, length = 20)
    private String document;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @PrePersist
    protected void prePersist() {
        if (this.balance == null) {
            this.balance = BigDecimal.ZERO;
        }
    }
}
