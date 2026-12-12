package org.example.calendar.web;

import org.springframework.context.annotation.*;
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

    /** Разрешает гостям только регистрацию и статические ресурсы. */
    @Bean
    SecurityFilterChain access(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/register", "/style.css", "/error").permitAll()
                .anyRequest().authenticated()).build();
    }
}
