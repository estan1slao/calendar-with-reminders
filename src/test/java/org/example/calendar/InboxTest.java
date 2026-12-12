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
import org.springframework.mock.web.MockHttpSession;
import java.time.LocalDateTime;

/** Непрочитанные уведомления переживают выход и видны только адресату. */
class InboxTest extends OwnerTest {
    @Autowired DeliveryService delivery;

    /** Доставляет напоминание Анны. */
    @BeforeEach
    void notifyOwner() throws Exception {
        mvc.perform(post("/events/{id}", id).with(user("anna")).with(csrf())
                .param("title", "Урок").param("date", "2030-01-03").param("start", "15:30")
                .param("reminder", "AT_START"));
        delivery.deliverDue(LocalDateTime.parse("2030-01-03T15:30"));
    }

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
