package org.example.calendar.web;

import org.example.calendar.service.InboxService;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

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
    ResponseEntity<List<InboxService.Item>> list(Principal principal) {
        String login = principal.getName();
        return ResponseEntity.ok()
                .header("X-Calendar-User", URLEncoder.encode(login, StandardCharsets.UTF_8))
                .body(service.list(login));
    }

    /** Подтверждает прочтение без перехода на новую страницу. */
    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void read(@PathVariable long id, Principal principal) {
        service.read(id, principal.getName());
    }
}
