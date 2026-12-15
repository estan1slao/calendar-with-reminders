package org.example.calendar.data;

import jakarta.persistence.*;
import java.time.Instant;

/** Учётная запись. Логин и адрес хранятся в нижнем регистре. */
@Entity
@Table(name = "accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 32)
    private String login;
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @Column(nullable = false)
    private String passwordHash;
    @Column(nullable = false, updatable = false)
    private Instant registeredAt;

    /** Конструктор для Hibernate. */
    protected Account() {}

    /** Создаёт запись с готовым хешем пароля. */
    public Account(String login, String email, String passwordHash) {
        this.login = login;
        this.email = email;
        this.passwordHash = passwordHash;
        this.registeredAt = Instant.now();
    }

    /** Возвращает уникальный логин. */
    public String getLogin() { return login; }

    /** Возвращает хеш для сверки при входе. */
    public String getPasswordHash() { return passwordHash; }
}
