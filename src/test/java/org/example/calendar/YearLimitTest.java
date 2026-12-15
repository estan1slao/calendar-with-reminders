package org.example.calendar;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Проверка навигации у границ поддерживаемого диапазона. */
class YearLimitTest extends WebTest {
    /** Проверяет границы календаря с первого по последний год. */
    @Test
    void noLinksOutsideSupportedYears() throws Exception {
        mvc.perform(get("/?date=0001-01-01").with(user("anna")))
                .andExpect(content().string(not(containsString("date=0000-"))));
        mvc.perform(get("/?date=9999-12-01").with(user("anna")))
                .andExpect(content().string(not(containsString("10000-01"))));
    }
}
