package org.example.calendar.data;

import java.time.LocalDateTime;

/** Интервалы, доступные в форме события. */
public enum ReminderOption {
    /** Не планировать уведомление. */
    NONE("Без напоминания", 0),
    /** Время начала. */
    AT_START("В момент начала", 0),
    /** Пять минут до начала. */
    FIVE("За 5 минут", 5),
    /** Четверть часа до начала. */
    FIFTEEN("За 15 минут", 15),
    /** Час до начала. */
    HOUR("За 1 час", 60),
    /** Предыдущий день в то же время. */
    DAY("За 1 день", 1440);

    private final String label;
    private final int minutes;

    /** Задаёт подпись и смещение в минутах. */
    ReminderOption(String label, int minutes) {
        this.label = label;
        this.minutes = minutes;
    }

    /** Русская подпись в списке. */
    public String getLabel() { return label; }

    /** Рассчитывает момент с учётом перехода через полночь. */
    public LocalDateTime dueAt(LocalDateTime start) {
        return start.minusMinutes(minutes);
    }
}
