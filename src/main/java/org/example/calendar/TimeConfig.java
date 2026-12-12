package org.example.calendar;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import java.time.Clock;
import java.time.ZoneId;

/** Общий часовой пояс календаря. */
@Configuration
public class TimeConfig {
    /** По умолчанию использует время Екатеринбурга. */
    @Bean
    Clock clock(@Value("${calendar.zone:Asia/Yekaterinburg}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
