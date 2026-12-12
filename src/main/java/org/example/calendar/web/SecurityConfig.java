package org.example.calendar.web;

import org.example.calendar.data.AccountRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.core.userdetails.*;
import java.util.Locale;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Правила доступа к страницам и обработка паролей. */
@Configuration
public class SecurityConfig {
    /** Хеширует пароль с индивидуальной солью. */
    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    /** Загружает учётную запись без учёта регистра введённого логина. */
    @Bean
    UserDetailsService users(AccountRepository accounts) {
        return name -> accounts.findByLogin(name.strip().toLowerCase(Locale.ROOT))
                .map(account -> User.withUsername(account.getLogin())
                        .password(account.getPasswordHash()).roles("USER").build())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    /** Закрывает личные страницы и использует защищённый POST для выхода. */
    @Bean
    SecurityFilterChain access(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/register", "/style.css", "/error").permitAll()
                .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }
}
