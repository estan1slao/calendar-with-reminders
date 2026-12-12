package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import org.springframework.mock.web.MockHttpSession;

/** Проверка входа, выхода, защиты личной страницы и CSRF. */
class LoginTest extends WebTest {
    @Test
    void guestCannotViewCalendar() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/login")).andExpect(content().string(containsString("Войти")));
        mvc.perform(post("/register")).andExpect(status().isForbidden());
    }

    @Test
    void validLoginCreatesSessionAndLogoutEndsIt() throws Exception {
        register("Ирина", "ira@example.org", "пароль123");
        var result = mvc.perform(post("/login").with(csrf())
                        .param("username", "Ирина").param("password", "пароль123"))
                .andExpect(authenticated().withUsername("ирина")).andExpect(redirectedUrl("/")).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void wrongPasswordDoesNotGrantAccess() throws Exception {
        register("Ирина", "ira@example.org", "пароль123");
        mvc.perform(post("/login").with(csrf()).param("username", "ирина").param("password", "другойпароль"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/login?error")).andExpect(content().string(containsString("Неверный логин или пароль")));
    }
}
