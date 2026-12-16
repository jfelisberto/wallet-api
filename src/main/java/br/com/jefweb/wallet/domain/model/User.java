package br.com.jefweb.wallet.domain.model;

import java.time.OffsetDateTime;

import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;

import br.com.jefweb.wallet.domain.model.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@SoftDelete(strategy = SoftDeleteType.TIMESTAMP, columnName = "deleted_at")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class User extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", unique = true, nullable = false, length = 155)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "admin", nullable = true, length = 1)
    private Integer admin;

    @Column(name = "email_verified_at", nullable = true, updatable = false)
    private OffsetDateTime emailVerifiedAt;

    @Column(name = "avatar", nullable = true, length = 2048)
    private String avatar;

    @Column(name = "active", nullable = true, length = 1)
    private Integer active;

}
