package org.example.calendar.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.example.calendar.service.EventService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/** Формирует полные недели месяца и заголовки на русском языке. */
@Controller
public class CalendarController {
    /** Русская локаль для названий месяцев независимо от настроек сервера. */
    private static final Locale RU = Locale.forLanguageTag("ru");
    private final Clock clock;
    private final EventService events;

    /** Использует единые часы с планировщиком. */
    public CalendarController(Clock clock, EventService events) {
        this.events = events;
        this.clock = clock;
    }

    /** Открывает месяц указанного дня или сегодняшнюю дату. */
    @GetMapping("/")
    String calendar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                    Principal principal, Model model) {
        LocalDate today = LocalDate.now(clock);
        LocalDate selected = date == null ? today : date;
        if (selected.getYear() < 1 || selected.getYear() > 9999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        LocalDate month = selected.withDayOfMonth(1);
        LocalDate first = month.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate after = month.plusMonths(1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        List<List<LocalDate>> weeks = new ArrayList<>();
        for (LocalDate day = first; day.isBefore(after); day = day.plusWeeks(1)) {
            weeks.add(day.datesUntil(day.plusWeeks(1)).toList());
        }
        String title = month.format(DateTimeFormatter.ofPattern("LLLL yyyy", RU));
        model.addAttribute("monthTitle", title.substring(0, 1).toUpperCase(RU) + title.substring(1));
        model.addAttribute("dayTitle", selected.format(DateTimeFormatter.ofPattern("d MMMM", RU)));
        model.addAttribute("login", principal.getName());
        model.addAttribute("selected", selected);
        model.addAttribute("today", today);
        model.addAttribute("previous", month.minusMonths(1));
        model.addAttribute("next", month.plusMonths(1));
        model.addAttribute("weeks", weeks);
        var agenda = events.agenda(principal.getName(), first, after, selected);
        model.addAttribute("counts", agenda.counts());
        model.addAttribute("events", agenda.selected());
        return "calendar";
    }
}
