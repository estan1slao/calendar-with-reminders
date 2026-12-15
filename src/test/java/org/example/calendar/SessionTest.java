package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Защита от смешивания календарей при смене аккаунта во второй вкладке. */
class SessionTest extends WebTest {
    /** Проверяет кодирование логина в заголовке ответа. */
    @Test
    void inboxIdentifiesCurrentAccountEvenForCyrillicLogin() throws Exception {
        mvc.perform(get("/notifications").with(user("анна")))
                .andExpect(header().string("X-Calendar-User", "%D0%B0%D0%BD%D0%BD%D0%B0"));
    }
}
