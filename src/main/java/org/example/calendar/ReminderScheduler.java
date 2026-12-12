package org.example.calendar;

import org.example.calendar.service.DeliveryService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.*;
import java.time.Clock;
import java.time.LocalDateTime;

/** Запускает доставку каждые 15 секунд, в том числе после перезапуска приложения. */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "calendar.scheduling", havingValue = "true", matchIfMissing = true)
public class ReminderScheduler {
    private final DeliveryService delivery;
    private final Clock clock;

    /** Получает часы календаря и транзакционный сервис. */
    public ReminderScheduler(DeliveryService delivery, Clock clock) {
        this.delivery = delivery;
        this.clock = clock;
    }

    /** Запускает одну проверку очереди. */
    @Scheduled(fixedRate = 15_000)
    public void tick() {
        delivery.deliverDue(LocalDateTime.now(clock));
    }
}
