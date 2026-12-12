package org.example.calendar.service;

import org.example.calendar.data.Account;
import org.example.calendar.data.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** Регистрирует владельцев календарей без хранения открытых паролей. */
@Service
public class AccountService {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    /** Принимает хранилище пользователей и алгоритм хеширования. */
    public AccountService(AccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    /** Возвращает false, если логин или адрес уже занят. */
    public boolean register(RegistrationForm form) {
        String login = form.login().toLowerCase(Locale.ROOT);
        String email = form.email().toLowerCase(Locale.ROOT);
        if (accounts.existsByLoginOrEmail(login, email)) {
            return false;
        }
        accounts.saveAndFlush(new Account(login, email, encoder.encode(form.password())));
        return true;
    }
}
