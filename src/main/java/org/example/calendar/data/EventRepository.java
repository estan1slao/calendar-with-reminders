package org.example.calendar.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

/** Выборки личного календаря с ограничением по владельцу. */
public interface EventRepository extends JpaRepository<Event, Long> {
    /** События от начала первого дня до начала следующего за диапазоном дня. */
    List<Event> findByOwnerLoginAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAscIdAsc(
            String login, LocalDateTime from, LocalDateTime until);
}
