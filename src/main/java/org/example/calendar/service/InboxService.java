package org.example.calendar.service;

import org.example.calendar.data.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/** Доступ к истории оповещений текущего пользователя. */
@Service
public class InboxService {
    private final NotificationRepository notifications;

    /** Принимает репозиторий уведомлений. */
    public InboxService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    /** Публичные поля без данных аккаунта и связанных сущностей. */
    public record Item(long id, String message, LocalDateTime createdAt, boolean read) {}

    /** Возвращает уведомления только адресату. */
    @Transactional(readOnly = true)
    public List<Item> list(String login) {
        return notifications.findByOwnerLoginOrderByCreatedAtDescIdDesc(login).stream()
                .map(n -> new Item(n.getId(), n.getMessage(), n.getCreatedAt(), n.isRead()))
                .toList();
    }
}
