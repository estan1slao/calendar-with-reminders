package org.example.calendar.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

/** Хранение персональных уведомлений. */
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    /** Проверяет, был ли уже доставлен этот срок события. */
    boolean existsByEventIdAndDueAt(long eventId, LocalDateTime dueAt);

    /** Только входящие уведомления владельца, сначала свежие. */
    List<Notification> findByOwnerLoginOrderByCreatedAtDescIdDesc(String login);

    /** Блокирует запись адресата для одновременных запросов из разных вкладок. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Notification> findByIdAndOwnerLogin(long id, String login);
}
