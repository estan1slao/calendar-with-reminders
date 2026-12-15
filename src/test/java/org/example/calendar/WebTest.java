package org.example.calendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Общие средства проверки настоящей цепочки фильтров, контроллеров и БД. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class WebTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    /** Регистрирует пользователя через публичную форму. */
    ResultActions register(String login, String email, String password) throws Exception {
        return mvc.perform(post("/register").with(csrf())
                .param("login", login).param("email", email).param("password", password));
    }
}
