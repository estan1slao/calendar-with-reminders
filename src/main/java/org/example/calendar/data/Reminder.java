package org.example.calendar.data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Единственное напоминание события. Изменение текста не запускает его повторно. */
@Entity
@Table(name = "reminders", indexes = @Index(columnList = "status, due_at"))
public class Reminder {
    /** Состояние доставки. */
    public enum Status {
        /** Ожидает проверки. */
        PENDING,
        /** Уведомление создано. */
        SENT
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", unique = true)
    private Event event;
    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private ReminderOption choice;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Status status;

    /** Конструктор для Hibernate. */
    protected Reminder() {}

    /** Связывает новое напоминание с событием. */
    public Reminder(Event event) {
        this.event = event;
    }

    /** Пересчитывает срок и отменяет прежнее расписание при переносе. */
    public void schedule(ReminderOption option) {
        LocalDateTime updated = option.dueAt(event.getStartsAt());
        if (!updated.equals(dueAt)) {
            status = Status.PENDING;
        }
        dueAt = updated;
        choice = option;
    }

    /** Текущее значение для формы изменения. */
    public ReminderOption getChoice() { return choice; }

    /** Плановая дата и время. */
    public LocalDateTime getDueAt() { return dueAt; }

    /** Проверяет статус и включительную границу срока. */
    public boolean isDue(LocalDateTime now) {
        return status == Status.PENDING && !dueAt.isAfter(now);
    }

    /** Завершает доставку в транзакции создания уведомления. */
    public void markSent() { status = Status.SENT; }
}
