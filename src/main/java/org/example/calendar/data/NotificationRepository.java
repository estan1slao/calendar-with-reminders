package org.example.calendar.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

/** Хранение персональных уведомлений. */
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    /** Проверяет, был ли уже доставлен этот срок события. */
    boolean existsByEventIdAndDueAt(long eventId, LocalDateTime dueAt);
}
