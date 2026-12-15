package org.example.calendar.data;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Снимок напоминания. Уникальность пары «событие, срок» защищает от дублей. */
@Entity
@Table(name = "notifications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "due_at"}),
        indexes = @Index(columnList = "owner_id, created_at"))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private Account owner;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Event event;
    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;
    @Column(nullable = false)
    private String message;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    /** Конструктор для Hibernate. */
    protected Notification() {}

    /** Сохраняет название и дату на момент доставки, даже если событие позже изменится. */
    public Notification(Event event, LocalDateTime dueAt, LocalDateTime now) {
        this.owner = event.getOwner();
        this.event = event;
        this.dueAt = dueAt;
        this.createdAt = now;
        this.message = event.getTitle() + " · " + event.getStartsAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    /** Идентификатор для отметки о прочтении. */
    public Long getId() { return id; }
    /** Текст для списка. */
    public String getMessage() { return message; }
    /** Время доставки. */
    public LocalDateTime getCreatedAt() { return createdAt; }
    /** Прочитано ли сообщение. */
    public boolean isRead() { return readAt != null; }

    /** Сохраняет время первого прочтения. */
    public void markRead(LocalDateTime now) {
        if (readAt == null) {
            readAt = now;
        }
    }
}
