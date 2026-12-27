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
public class ExamsController {
    private final Exams service;

    @PostMapping("/courses/{id}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.Ref create(@PathVariable long id, @Valid @RequestBody Forms.Exam data) {
        return service.create(id, data);
    }

    @GetMapping("/quizzes/{id}")
    public Views.QuizView show(@PathVariable long id) {
        return service.show(id);
    }

    @PostMapping("/quizzes/{id}/results")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.Result take(@PathVariable long id, @Valid @RequestBody Forms.Attempt data) {
        return service.take(id, data);
    }

    @GetMapping("/courses/{id}/results")
    public List<Views.Result> byCourse(@PathVariable long id) {
        return service.byCourse(id);
    }

    @GetMapping("/users/{id}/results")
    public List<Views.Result> byStudent(@PathVariable long id) {
        return service.byStudent(id);
    }

    @GetMapping("/quizzes/{id}/students/{studentId}/results")
    public List<Views.Result> history(@PathVariable long id, @PathVariable long studentId) {
        return service.history(id, studentId);
    }
}
