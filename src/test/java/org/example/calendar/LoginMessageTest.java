package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Проверка страниц, на которые направляют регистрация и выход. */
class LoginMessageTest extends WebTest {
    /** Проверяет доступность сообщений после регистрации и выхода. */
    @Test
    void publicMessagesDoNotRequireLogin() throws Exception {
        mvc.perform(get("/login?registered")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Аккаунт создан")));
        mvc.perform(get("/login?logout")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Вы вышли")));
    }
}
