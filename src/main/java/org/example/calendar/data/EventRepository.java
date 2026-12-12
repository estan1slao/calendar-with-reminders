package org.example.calendar.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Выборки личного календаря с ограничением по владельцу. */
public interface EventRepository extends JpaRepository<Event, Long> {
    /** Блокирует событие владельца на время изменения. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Event> findByIdAndOwnerLogin(long id, String login);

    /** События от начала первого дня до начала следующего за диапазоном дня. */
    List<Event> findByOwnerLoginAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAscIdAsc(
            String login, LocalDateTime from, LocalDateTime until);

    /** Блокирует только события с наступившими напоминаниями, по возрастанию ключа. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select e from Event e where e.id in
            (select r.event.id from Reminder r where r.status = :status and r.dueAt <= :now)
            order by e.id
            """)
    List<Event> lockDue(Reminder.Status status, LocalDateTime now);
}
