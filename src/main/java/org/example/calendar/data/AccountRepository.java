package org.example.calendar.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Доступ к учётным записям. */
public interface AccountRepository extends JpaRepository<Account, Long> {
    /** Находит владельца календаря по нормализованному логину. */
    Optional<Account> findByLogin(String login);

    /** Проверяет занятость хотя бы одного из двух уникальных полей. */
    boolean existsByLoginOrEmail(String login, String email);
}
