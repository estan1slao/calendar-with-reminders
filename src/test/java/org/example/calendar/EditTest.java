package org.example.calendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Смена даты и защита от подстановки чужого идентификатора. */
class EditTest extends OwnerTest {
    /** Перенос сохраняет идентификатор события. */
    @Test
    void ownerCanMoveAndRename() throws Exception {
        mvc.perform(get("/events/{id}/edit", id).with(user("anna")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Урок")));
        mvc.perform(post("/events/{id}", id).with(user("anna")).with(csrf())
                        .param("title", "Зачёт").param("date", "2030-02-02").param("start", "12:00"))
                .andExpect(redirectedUrl("/?date=2030-02-02"));
        mvc.perform(get("/?date=2030-02-02").with(user("anna"))).andExpect(content().string(containsString("Зачёт")));
        assertThat(db.queryForObject("select id from events", Long.class)).isEqualTo(id);
    }

    /** Чужая запись недоступна по прямой ссылке и при отправке формы. */
    @Test
    void strangerCannotReadOrChange() throws Exception {
        mvc.perform(get("/events/{id}/edit", id).with(user("ivan"))).andExpect(status().isNotFound());
        mvc.perform(post("/events/{id}", id).with(user("ivan")).with(csrf())
                        .param("title", "Подмена").param("date", "2030-01-01").param("start", "10:00"))
                .andExpect(status().isNotFound());
        assertThat(db.queryForObject("select title from events", String.class)).isEqualTo("Урок");
    }
}
