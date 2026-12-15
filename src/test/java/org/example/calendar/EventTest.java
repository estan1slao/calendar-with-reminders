package org.example.calendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Создание событий, выборка по дню и обязательные поля. */
class EventTest extends WebTest {
    /** Регистрирует владельца и второго пользователя. */
    @BeforeEach
    void accounts() throws Exception {
        register("anna", "a@example.org", "пароль123");
        register("ivan", "i@example.org", "пароль123");
    }

    /** Проверяет дату, изоляцию и экранирование разметки в описании. */
    @Test
    void onlyOwnerSeesEventOnChosenDate() throws Exception {
        mvc.perform(get("/events/new?date=2030-01-03").with(user("anna")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("2030-01-03")));
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Лекция").param("date", "2030-01-03").param("start", "15:30")
                        .param("end", "17:00").param("description", "<b>Аудитория</b>"))
                .andExpect(redirectedUrl("/?date=2030-01-03"));
        mvc.perform(get("/?date=2030-01-03").with(user("anna")))
                .andExpect(content().string(containsString("Лекция")))
                .andExpect(content().string(containsString("&lt;b&gt;Аудитория&lt;/b&gt;")))
                .andExpect(content().string(containsString("17:00")));
        mvc.perform(get("/?date=2030-01-03").with(user("ivan")))
                .andExpect(content().string(not(containsString("Лекция"))));
        mvc.perform(get("/?date=2030-01-04").with(user("anna")))
                .andExpect(content().string(not(containsString("Лекция"))));
    }

    /** Позволяет создать событие без описания и окончания. */
    @Test
    void acceptsMinimalFields() throws Exception {
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Завтрак").param("date", "2030-01-01").param("start", "08:00"))
                .andExpect(redirectedUrl("/?date=2030-01-01"));
        assertThat(db.queryForObject("select count(*) from events where ends_at is null", Integer.class)).isOne();
    }

    /** Отклоняет пустые поля, неверную дату и обратный интервал. */
    @Test
    void rejectsBlankMissingInvalidAndReversedFields() throws Exception {
        mvc.perform(post("/events").with(user("anna")).with(csrf()).param("title", " "))
                .andExpect(model().attributeHasFieldErrors("form", "title", "date", "start"));
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Урок").param("date", "2030-02-30").param("start", "26:01"))
                .andExpect(model().attributeHasFieldErrors("form", "date", "start"));
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Урок").param("date", "2030-01-03").param("start", "16:00").param("end", "15:30"))
                .andExpect(model().attributeHasFieldErrors("form", "end"));
        assertThat(db.queryForObject("select count(*) from events", Integer.class)).isZero();
    }
}
