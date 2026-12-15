package org.example.calendar.service;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import org.example.calendar.data.ReminderOption;

/** Изменяемая форма сохраняет корректно заполненные поля при ошибках преобразования дат. */
public class EventForm {
    @NotBlank(message = "Введите название")
    @Size(max = 120, message = "Не более 120 символов")
    private String title;
    @Size(max = 2000, message = "Не более 2000 символов")
    private String description;
    @NotNull(message = "Укажите дату")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;
    @NotNull(message = "Укажите время начала")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime start;
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime end;

    @NotNull(message = "Выберите вариант напоминания")
    private ReminderOption reminder = ReminderOption.NONE;

    /** Вариант напоминания для текущего события. */
    public ReminderOption getReminder() { return reminder; }
    /** Принимает выбранный интервал. */
    public void setReminder(ReminderOption reminder) { this.reminder = reminder; }

    /** Название для отображения в форме. */
    public String getTitle() { return title; }
    /** Принимает значение поля «Название». */
    public void setTitle(String title) { this.title = title; }

    /** Описание для отображения в форме. */
    public String getDescription() { return description; }
    /** Принимает значение поля «Описание». */
    public void setDescription(String description) { this.description = description; }

    /** Дата события для отображения в форме. */
    public LocalDate getDate() { return date; }
    /** Принимает значение поля «Дата события». */
    public void setDate(LocalDate date) { this.date = date; }

    /** Начало для отображения в форме. */
    public LocalTime getStart() { return start; }
    /** Принимает значение поля «Начало». */
    public void setStart(LocalTime start) { this.start = start; }

    /** Окончание для отображения в форме. */
    public LocalTime getEnd() { return end; }
    /** Принимает значение поля «Окончание». */
    public void setEnd(LocalTime end) { this.end = end; }
}
