package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Подключение панели уведомлений на обеих личных страницах. */
class LiveTest extends WebTest {
    /** Проверяет подключение панели и скрипта на личных страницах. */
    @Test
    void pagesLoadAutomaticUpdates() throws Exception {
        register("anna", "a@example.org", "пароль123");
        for (String page : new String[]{"/", "/events/new?date=2030-01-01"}) {
            mvc.perform(get(page).with(user("anna")))
                    .andExpect(content().string(containsString("Уведомления")))
                    .andExpect(content().string(containsString("notifications.js")))
                    .andExpect(content().string(containsString("aria-live")));
        }
        mvc.perform(get("/notifications.js").with(user("anna"))).andExpect(status().isOk());
    }
}
