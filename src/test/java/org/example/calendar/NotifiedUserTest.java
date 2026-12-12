package org.example.calendar;

import java.time.LocalDateTime;
import org.example.calendar.service.DeliveryService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Общие данные для проверки истории и отметок о прочтении. */
abstract class NotifiedUserTest extends OwnerTest {
    @Autowired DeliveryService delivery;

    /** Доставляет напоминание Анны. */
    @BeforeEach
    void notifyOwner() throws Exception {
        mvc.perform(post("/events/{id}", id).with(user("anna")).with(csrf())
                .param("title", "Урок").param("date", "2030-01-03").param("start", "15:30")
                .param("reminder", "AT_START"));
        delivery.deliverDue(LocalDateTime.parse("2030-01-03T15:30"));
    }
}
