package org.example.calendar.data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Личное событие. Время хранится в часовом поясе календаря. */
@Entity
@Table(name = "events", indexes = @Index(columnList = "owner_id, starts_at"))
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", updatable = false)
    private Account owner;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(length = 2000)
    private String description;
    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;
    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    /** Конструктор для Hibernate. */
    protected Event() {}

    /** Создаёт событие у указанного владельца. */
    public Event(Account owner, String title, String description, LocalDateTime start, LocalDateTime end) {
        this.owner = owner;
        change(title, description, start, end);
    }

    /** Изменяет данные без переназначения владельца. */
    public void change(String title, String description, LocalDateTime start, LocalDateTime end) {
        this.title = title;
        this.description = description;
        this.startsAt = start;
        this.endsAt = end;
    }

    /** Идентификатор для ссылок. */
    public Long getId() { return id; }
    /** Заголовок события. */
    public String getTitle() { return title; }
    /** Дополнительные сведения. */
    public String getDescription() { return description; }
    /** Обязательное время начала. */
    public LocalDateTime getStartsAt() { return startsAt; }
    /** Время окончания, если указано. */
    public LocalDateTime getEndsAt() { return endsAt; }
    /** Адресат напоминания. */
    public Account getOwner() { return owner; }
}
