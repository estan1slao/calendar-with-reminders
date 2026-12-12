package org.example.calendar.service;

import org.example.calendar.data.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** Доставка просроченных и наступивших напоминаний без повторов. */
@Service
public class DeliveryService {
    /** В журнал попадают только суммарные сведения, без содержимого событий. */
    private static final Logger LOG = LoggerFactory.getLogger(DeliveryService.class);
    private final EventRepository events;
    private final ReminderRepository reminders;
    private final NotificationRepository notifications;

    /** Подключает три хранилища в одной транзакции. */
    public DeliveryService(EventRepository events, ReminderRepository reminders, NotificationRepository notifications) {
        this.events = events;
        this.reminders = reminders;
        this.notifications = notifications;
    }

    /** Блокирует события в одном порядке и повторно проверяет срок после получения блокировки. */
    @Transactional
    public void deliverDue(LocalDateTime now) {
        int created = 0;
        for (Event event : events.lockDue(Reminder.Status.PENDING, now)) {
            var reminder = reminders.findByEventId(event.getId()).orElse(null);
            if (reminder == null || !reminder.isDue(now)) {
                continue;
            }
            if (!notifications.existsByEventIdAndDueAt(event.getId(), reminder.getDueAt())) {
                notifications.save(new Notification(event, reminder.getDueAt(), now));
                created++;
            }
            reminder.markSent();
        }
        reminders.flush();
        if (created > 0) {
            LOG.info("Создано уведомлений — {}", created);
        }
    }
}
