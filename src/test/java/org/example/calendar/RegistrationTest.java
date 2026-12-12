package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;

/** Проверка регистрации и ограничений уникальности. */
class RegistrationTest extends WebTest {
    @Test
    void createsAccountWithHashAndRegistrationTime() throws Exception {
        mvc.perform(get("/register")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Регистрация")));
        register("Ирина", "ira@example.org", "пароль123").andExpect(redirectedUrl("/login?registered"));
        var hash = db.queryForObject("select password_hash from accounts where registered_at is not null", String.class);
        assertThat(new BCryptPasswordEncoder().matches("пароль123", hash)).isTrue();
    }

    @Test
    void rejectsDuplicateLoginOrEmailIgnoringCase() throws Exception {
        register("Ирина", "ira@example.org", "пароль123");
        register("ирина", "i@example.org", "пароль123").andExpect(model().attributeHasErrors("form"));
        register("Мария", "IRA@example.org", "пароль123").andExpect(model().attributeHasErrors("form"));
        assertThat(db.queryForObject("select count(*) from accounts", Integer.class)).isOne();
    }

    @Test
    void rejectsInvalidInputAndNeverEchoesPassword() throws Exception {
        register(" ", "почта", "123xyz").andExpect(model().attributeHasFieldErrors("form", "login", "email", "password"))
                .andExpect(content().string(not(containsString("123xyz"))));
        register("Ирина", "ira@example.org", "я".repeat(40)).andExpect(model().attributeHasFieldErrors("form", "password"));
    }
}
