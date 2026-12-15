package org.example.calendar;

import java.time.*;
import org.example.calendar.service.DeliveryService;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/** Проверяет передачу локального времени планировщиком без ожидания таймера. */
class SchedulerTest {
    /** Сверяет частоту и часовой пояс на фиксированном времени. */
    @Test
    void checksAtLeastEveryMinuteUsingCalendarClock() throws Exception {
        var clock = Clock.fixed(Instant.parse("2030-01-01T22:00:00Z"), ZoneId.of("Asia/Yekaterinburg"));
        var delivery = mock(DeliveryService.class);
        new ReminderScheduler(delivery, clock).tick();
        verify(delivery).deliverDue(LocalDateTime.parse("2030-01-02T03:00"));
        var schedule = ReminderScheduler.class.getDeclaredMethod("tick").getAnnotation(Scheduled.class);
        assertThat(schedule.fixedRate()).isBetween(1L, 60_000L);
    }
}
