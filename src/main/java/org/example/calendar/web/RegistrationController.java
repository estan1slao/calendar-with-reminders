package org.example.calendar.web;

import jakarta.validation.Valid;
import org.example.calendar.service.AccountService;
import org.example.calendar.service.RegistrationForm;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

/** Обрабатывает форму создания учётной записи. */
@Controller
public class RegistrationController {
    private final AccountService accounts;

    /** Получает сервис регистрации. */
    public RegistrationController(AccountService accounts) {
        this.accounts = accounts;
    }

    /** Показывает пустую форму. */
    @GetMapping("/register")
    String page(@ModelAttribute("form") RegistrationForm form) {
        return "register";
    }

    /** Проверяет лимит BCrypt в байтах и обрабатывает одновременную регистрацию. */
    @PostMapping("/register")
    String create(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult errors) {
        if (form.password() != null && form.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "length", "Сократите пароль до 72 байт");
        }
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            if (accounts.register(form)) {
                return "redirect:/login?registered";
            }
        } catch (DataIntegrityViolationException conflict) {
            // Уникальное ограничение БД разрешает гонку между двумя запросами.
        }
        errors.reject("duplicate", "Логин или электронная почта уже заняты");
        return "register";
    }
}
