package org.example.calendar;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Проверка запуска приложения с изолированной базой данных. */
@SpringBootTest
class ApplicationTest {
    /** Запускает Spring с тестовой конфигурацией. */
    @Test
    void contextLoads() {
        // При ошибке конфигурации Spring не сможет создать контекст теста.
    }
}
