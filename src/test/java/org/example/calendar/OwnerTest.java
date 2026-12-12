package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.assertThat;

/** Исходные данные для проверки операций с существующим событием. */
abstract class OwnerTest extends WebTest {
    long id;

    /** Создаёт два аккаунта и личное событие Анны. */
    @BeforeEach
    void seed() throws Exception {
        register("anna", "a@example.org", "пароль123");
        register("ivan", "i@example.org", "пароль123");
        mvc.perform(post("/events").with(user("anna")).with(csrf())
                        .param("title", "Урок").param("date", "2030-01-03").param("start", "15:30"))
                .andExpect(status().is3xxRedirection());
        id = db.queryForObject("select id from events", Long.class);
    }
}
