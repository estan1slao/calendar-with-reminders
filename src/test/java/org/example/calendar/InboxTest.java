package org.example.calendar;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Непрочитанные уведомления переживают выход и видны только адресату. */
class InboxTest extends NotifiedUserTest {
    /** Проверяет сохранность непрочитанных сообщений и изоляцию списка. */
    @Test
    void survivesLogoutAndNewLogin() throws Exception {
        var session = signIn();
        mvc.perform(get("/notifications").session(session))
                .andExpect(jsonPath("$[0].message", containsString("Урок")))
                .andExpect(jsonPath("$[0].read").value(false));
        mvc.perform(post("/logout").session(session).with(csrf()));
        mvc.perform(get("/notifications").session(signIn()))
                .andExpect(jsonPath("$[0].read").value(false));
        mvc.perform(get("/notifications").with(user("ivan"))).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/notifications")).andExpect(status().isUnauthorized());
    }

    /** Входит через фильтр авторизации. */
    private MockHttpSession signIn() throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", "anna").param("password", "пароль123"))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
    }
}
