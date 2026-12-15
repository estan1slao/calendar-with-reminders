package org.example.calendar.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Страница входа. Отправленную форму проверяет Spring Security. */
@Controller
public class LoginController {
    /** Показывает форму и сообщения о результате входа или выхода. */
    @GetMapping("/login")
    String login() {
        return "login";
    }
}
