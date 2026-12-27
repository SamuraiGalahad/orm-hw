package ru.praktikum.service;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class Problem extends RuntimeException {
    private final HttpStatus status;

    public Problem(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static Problem invalid(String message) { return new Problem(HttpStatus.BAD_REQUEST, message); }
    public static Problem missing() { return new Problem(HttpStatus.NOT_FOUND, "Объект не найден"); }
}
