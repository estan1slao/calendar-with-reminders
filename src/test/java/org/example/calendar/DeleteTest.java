package org.example.calendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Удаление разрешено только владельцу и требует защитный токен. */
class DeleteTest extends OwnerTest {
    /** Проверяет права и защиту формы перед удалением. */
    @Test
    void onlyOwnerMayDelete() throws Exception {
        mvc.perform(post("/events/{id}/delete", id).with(user("ivan")).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post("/events/{id}/delete", id).with(user("anna"))).andExpect(status().isForbidden());
        assertThat(db.queryForObject("select count(*) from events", Integer.class)).isOne();
        mvc.perform(post("/events/{id}/delete", id).with(user("anna")).with(csrf()))
                .andExpect(redirectedUrl("/?date=2030-01-03"));
        assertThat(db.queryForObject("select count(*) from events", Integer.class)).isZero();
    }
}
