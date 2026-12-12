package org.example.calendar;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Правила расчёта времени и замены единственного напоминания. */
class ReminderTest extends OwnerTest {
    /** Сравнивает все интервалы с ожидаемыми датами на границе года. */
    @ParameterizedTest
    @CsvSource({"AT_START,0", "FIVE,5", "FIFTEEN,15", "HOUR,60", "DAY,1440"})
    void calculatesAllOffsets(String choice, int minutes) throws Exception {
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Бег").param("date", "2030-01-01").param("start", "00:02")
                        .param("reminder", choice)).andExpect(status().is3xxRedirection());
        assertThat(db.queryForObject("select due_at from reminders where status='PENDING'", LocalDateTime.class))
                .isEqualTo(LocalDateTime.parse("2030-01-01T00:02").minusMinutes(minutes));
    }

    /** Защищает от подстановки произвольного интервала. */
    @Test
    void rejectsUnknownChoice() throws Exception {
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Бег").param("date", "2030-01-01").param("start", "00:02")
                        .param("reminder", "NEVER_HEARD_OF")).andExpect(model().attributeHasFieldErrors("form", "reminder"));
    }

    /** Проверяет смену интервала, отключение и удаление напоминания. */
    @Test
    void replaceCancelAndDelete() throws Exception {
        change("HOUR");
        mvc.perform(get("/events/{id}/edit", id).with(user("anna")))
                .andExpect(content().string(containsString("За 1 час")));
        change("FIVE");
        assertThat(db.queryForObject("select due_at from reminders", LocalDateTime.class))
                .isEqualTo(LocalDateTime.parse("2030-01-03T15:25"));
        change("NONE");
        assertThat(db.queryForObject("select count(*) from reminders", Integer.class)).isZero();
        change("DAY");
        mvc.perform(post("/events/{id}/delete", id).with(user("anna")).with(csrf()));
        assertThat(db.queryForObject("select count(*) from reminders", Integer.class)).isZero();
    }

    /** Меняет только настройку напоминания. */
    private void change(String choice) throws Exception {
        mvc.perform(post("/events/{id}", id).with(user("anna")).with(csrf())
                        .param("title", "Урок").param("date", "2030-01-03").param("start", "15:30")
                        .param("reminder", choice)).andExpect(status().is3xxRedirection());
    }
}
