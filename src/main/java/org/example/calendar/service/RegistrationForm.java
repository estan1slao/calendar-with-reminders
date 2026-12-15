package org.example.calendar.service;

import jakarta.validation.constraints.*;

/** Поля регистрации. Допускаются русские и латинские буквы. */
public record RegistrationForm(
        @NotNull(message = "Укажите логин")
        @Pattern(regexp = "[А-Яа-яЁёA-Za-z0-9_.-]{3,32}", message = "Введите от 3 до 32 букв, цифр или знаков _ . -")
        String login,
        @NotBlank(message = "Укажите электронную почту")
        @Email(message = "Проверьте адрес электронной почты")
        @Size(max = 254, message = "Адрес слишком длинный")
        String email,
        @NotBlank(message = "Укажите пароль")
        @Size(min = 8, message = "Нужно хотя бы 8 символов")
        String password) {
    /** Пустая форма для нового пользователя. */
    public RegistrationForm() { this("", "", ""); }
}
