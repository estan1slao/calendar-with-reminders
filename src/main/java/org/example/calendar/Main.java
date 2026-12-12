package org.example.calendar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка входа веб-приложения. */
@SpringBootApplication
public class Main {
    /** Запускает встроенный сервер и создаёт контекст Spring. */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
