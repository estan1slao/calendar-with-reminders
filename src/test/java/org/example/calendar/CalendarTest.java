package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Проверка календарной сетки, переходов по месяцам и неверной даты. */
class CalendarTest extends WebTest {
    /** Проверяет високосный февраль и переходы по соседним месяцам. */
    @Test
    void leapFebruaryAndAdjacentMonths() throws Exception {
        register("anna", "a@example.org", "пароль123");
        mvc.perform(get("/?date=2028-02-29").with(user("anna")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("<table")))
                .andExpect(content().string(containsString("Февраль 2028")))
                .andExpect(content().string(containsString("29 февраля")))
                .andExpect(content().string(containsString("date=2028-01-01")))
                .andExpect(content().string(containsString("date=2028-03-01")))
                .andExpect(content().string(containsString("Событий нет")));
    }

    /** Отклоняет 29 февраля невисокосного года. */
    @Test
    void invalidDateReturnsBadRequest() throws Exception {
        mvc.perform(get("/?date=2027-02-29").with(user("anna"))).andExpect(status().isBadRequest());
    }
}
