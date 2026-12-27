package ru.praktikum.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.praktikum.service.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RegistrationController {
    private final Registration service;

    @PostMapping("/courses/{id}/students/{studentId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.Ref enroll(@PathVariable long id, @PathVariable long studentId) {
        return service.enroll(id, studentId);
    }

    @DeleteMapping("/courses/{id}/students/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable long id, @PathVariable long studentId) {
        service.cancel(id, studentId);
    }

    @GetMapping("/courses/{id}/students")
    public List<Views.Account> students(@PathVariable long id) {
        return service.students(id);
    }

    @GetMapping("/users/{id}/courses")
    public List<Views.CourseCard> courses(@PathVariable long id) {
        return service.courses(id);
    }
}
