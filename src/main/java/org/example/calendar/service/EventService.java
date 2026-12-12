package org.example.calendar.service;

import org.example.calendar.data.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Сохранение и выборка событий текущего пользователя. */
@Service
@Transactional
public class EventService {
    private final EventRepository events;
    private final AccountRepository accounts;

    private final ReminderRepository reminders;

    /** Принимает репозитории календаря. */
    public EventService(EventRepository events, AccountRepository accounts, ReminderRepository reminders) {
        this.reminders = reminders;
        this.events = events;
        this.accounts = accounts;
    }

    /** Создаёт событие для вошедшего пользователя. */
    public void create(String login, EventForm form) {
        Account owner = accounts.findByLogin(login).orElseThrow();
        Event event = events.save(new Event(owner, form.getTitle().strip(), form.getDescription(), form.getDate().atTime(form.getStart()),
                form.getEnd() == null ? null : form.getDate().atTime(form.getEnd())));
        schedule(event, form.getReminder());
    }

    /** Изменяет существующую запись вместо накопления устаревших задач. */
    private void schedule(Event event, ReminderOption choice) {
        var current = reminders.findByEventId(event.getId());
        if (choice == ReminderOption.NONE) {
            current.ifPresent(reminders::delete);
        } else {
            Reminder reminder = current.orElseGet(() -> new Reminder(event));
            reminder.schedule(choice);
            reminders.save(reminder);
        }
        reminders.flush();
    }

    /** Находит запись владельца, не раскрывая существование чужих событий. */
    private Event owned(long id, String login) {
        return events.findByIdAndOwnerLogin(id, login).orElseThrow(MissingEntryException::new);
    }

    /** Заполняет форму текущими данными события. */
    public EventForm edit(long id, String login) {
        Event event = owned(id, login);
        EventForm form = new EventForm();
        form.setDate(event.getStartsAt().toLocalDate());
        form.setStart(event.getStartsAt().toLocalTime());
        form.setEnd(event.getEndsAt() == null ? null : event.getEndsAt().toLocalTime());
        form.setTitle(event.getTitle());
        form.setDescription(event.getDescription());
        reminders.findByEventId(id).ifPresent(r -> form.setReminder(r.getChoice()));
        return form;
    }

    /** Обновляет только разрешённые поля своего события. */
    public void update(long id, String login, EventForm form) {
        Event event = owned(id, login);
        event.change(form.getTitle().strip(), form.getDescription(), form.getDate().atTime(form.getStart()),
                form.getEnd() == null ? null : form.getDate().atTime(form.getEnd()));
        schedule(event, form.getReminder());
        events.flush();
    }

    /** Удаляет событие владельца и возвращает его дату для навигации. */
    public LocalDate delete(long id, String login) {
        Event event = owned(id, login);
        reminders.findByEventId(id).ifPresent(reminders::delete);
        events.delete(event);
        events.flush();
        return event.getStartsAt().toLocalDate();
    }

    /** Сведения для сетки и списка на выделенный день. */
    public record Agenda(Map<LocalDate, Long> counts, List<Event> selected) {}

    /** Одним запросом загружает все видимые недели, включая части соседних месяцев. */
    @Transactional(readOnly = true)
    public Agenda agenda(String login, LocalDate from, LocalDate until, LocalDate selected) {
        var visible = events.findByOwnerLoginAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAscIdAsc(
                login, from.atStartOfDay(), until.atStartOfDay());
        var counts = visible.stream().collect(Collectors.groupingBy(e -> e.getStartsAt().toLocalDate(), Collectors.counting()));
        return new Agenda(counts, visible.stream().filter(e -> e.getStartsAt().toLocalDate().equals(selected)).toList());
    }
}
