package org.example.calendar.web;

import org.example.calendar.service.InboxService;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;

/** Запросы панели уведомлений без перезагрузки календаря. */
@RestController
@RequestMapping("/notifications")
public class InboxController {
    private final InboxService service;

    /** Получает сервис уведомлений. */
    public InboxController(InboxService service) {
        this.service = service;
    }

    /** История текущего пользователя в формате JSON. */
    @GetMapping
    List<InboxService.Item> list(Principal principal) {
        return service.list(principal.getName());
    }

    /** Подтверждает прочтение без перехода на новую страницу. */
    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void read(@PathVariable long id, Principal principal) {
        service.read(id, principal.getName());
    }
}
