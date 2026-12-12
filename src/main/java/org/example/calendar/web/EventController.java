package org.example.calendar.web;

import jakarta.validation.Valid;
import org.example.calendar.data.ReminderOption;
import org.example.calendar.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.*;

/** Отображает и обрабатывает форму события. */
@Controller
@RequestMapping("/events")
public class EventController {
    private final EventService service;
    private final Clock clock;

    /** Принимает сервис и часовой пояс приложения. */
    public EventController(EventService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }

    /** Общие сведения для шапки и подписей времени. */
    @ModelAttribute
    void context(Principal principal, Model model) {
        model.addAttribute("login", principal.getName());
        model.addAttribute("options", ReminderOption.values());
        model.addAttribute("zone", clock.getZone().getId());
    }

    /** Подставляет выбранную в календаре дату. */
    @GetMapping("/new")
    String create(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, Model model) {
        EventForm form = new EventForm();
        form.setDate(date);
        model.addAttribute("form", form);
        return "event";
    }

    /** Открывает событие пользователя для изменения. */
    @GetMapping("/{id}/edit")
    String edit(@PathVariable long id, Principal principal, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("form", service.edit(id, principal.getName()));
        return "event";
    }

    /** После удаления оставляет пользователя на том же дне. */
    @PostMapping("/{id}/delete")
    String delete(@PathVariable long id, Principal principal) {
        return "redirect:/?date=" + service.delete(id, principal.getName());
    }

    /** Проверяет последовательность времени и возвращает к выбранному дню. */
    @PostMapping({"", "/{id}"})
    String save(@Valid @ModelAttribute("form") EventForm form, BindingResult errors,
                @PathVariable(required = false) Long id, Principal principal, Model model) {
        model.addAttribute("id", id);
        if (form.getStart() != null && form.getEnd() != null && !form.getEnd().isAfter(form.getStart())) {
            errors.rejectValue("end", "order", "Окончание должно быть позже начала");
        }
        if (form.getDate() != null && (form.getDate().getYear() < 1 || form.getDate().getYear() > 9999)) {
            errors.rejectValue("date", "range", "Укажите год от 1 до 9999");
        }
        if (errors.hasErrors()) {
            return "event";
        }
        if (id == null) {
            service.create(principal.getName(), form);
        } else {
            service.update(id, principal.getName(), form);
        }
        return "redirect:/?date=" + form.getDate();
    }
}
