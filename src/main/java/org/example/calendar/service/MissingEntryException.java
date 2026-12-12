package org.example.calendar.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Запись отсутствует в личном календаре пользователя. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class MissingEntryException extends RuntimeException {
}
