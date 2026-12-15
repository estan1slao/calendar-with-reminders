package org.example.calendar.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Хранение расписания напоминаний. */
public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    /** Возвращает настройку события, если напоминание включено. */
    Optional<Reminder> findByEventId(long id);
}
