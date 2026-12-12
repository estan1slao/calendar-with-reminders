package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.assertThat;

import org.example.calendar.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;

/** Проверка границы времени, повторных запусков и отмены расписания. */
class DeliveryTest extends OwnerTest {
    @Autowired DeliveryService delivery;
    final LocalDateTime due = LocalDateTime.parse("2030-01-03T15:25");

    @Test
    void createsOnceAtDeadlineEvenAfterReopening() throws Exception {
        reschedule("FIVE");
        delivery.deliverDue(due.minusSeconds(1));
        assertThat(total()).isZero();
        delivery.deliverDue(due);
        assertThat(total()).isOne();
        delivery.deliverDue(due.plusMinutes(1));
        reschedule("FIVE");
        delivery.deliverDue(due.plusMinutes(2));
        reschedule("NONE");
        reschedule("FIVE");
        delivery.deliverDue(due.plusMinutes(3));
        assertThat(total()).isOne();
        assertThat(db.queryForObject("select status from reminders", String.class)).isEqualTo("SENT");
    }

    @Test
    void skipsSupersededTimeAndCatchesUpAfterDowntime() throws Exception {
        reschedule("FIVE");
        reschedule("AT_START");
        delivery.deliverDue(due);
        assertThat(total()).isZero();
        delivery.deliverDue(due.plusDays(1));
        assertThat(total()).isOne();
        mvc.perform(post("/events/{id}/delete", id).with(user("anna")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(total()).isZero();
    }

    /** Проверяет фактическое состояние таблицы. */
    private int total() {
        return db.queryForObject("select count(*) from notifications", Integer.class);
    }

    /** Имитирует сохранение изменений из формы. */
    private void reschedule(String option) throws Exception {
        mvc.perform(post("/events/{id}", id).with(user("anna")).with(csrf())
                        .param("title", "Урок").param("date", "2030-01-03").param("start", "15:30")
                        .param("reminder", option)).andExpect(status().is3xxRedirection());
    }
}
