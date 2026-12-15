package org.example.calendar;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Изменение прочитанности не должно срабатывать от чужого имени. */
class ReadTest extends NotifiedUserTest {
    /** Проверяет права и неизменность первой отметки о прочтении. */
    @Test
    void readIsPrivateAndIdempotent() throws Exception {
        long notification = db.queryForObject("select id from notifications", Long.class);
        var url = "/notifications/" + notification + "/read";
        mvc.perform(post(url).with(user("ivan")).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post(url).with(user("anna"))).andExpect(status().isForbidden());
        mvc.perform(get("/notifications").with(user("anna"))).andExpect(jsonPath("$[0].read").value(false));
        mvc.perform(post(url).with(user("anna")).with(csrf())).andExpect(status().isNoContent());
        var first = db.queryForObject("select read_at from notifications", LocalDateTime.class);
        assertThat(first).isNotNull();
        mvc.perform(post(url).with(user("anna")).with(csrf())).andExpect(status().isNoContent());
        assertThat(db.queryForObject("select read_at from notifications", LocalDateTime.class)).isEqualTo(first);
        mvc.perform(get("/notifications").with(user("anna"))).andExpect(jsonPath("$[0].read").value(true));
    }
}
