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
public class HomeworkController {
    private final Homework service;

    @PostMapping("/lessons/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.AssignmentView create(@PathVariable long id, @Valid @RequestBody Forms.Task data) {
        return service.create(id, data);
    }

    @PostMapping("/assignments/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.WorkView submit(@PathVariable long id, @Valid @RequestBody Forms.Work data) {
        return service.submit(id, data);
    }

    @PutMapping("/submissions/{id}/grade")
    public Views.WorkView grade(@PathVariable long id, @Valid @RequestBody Forms.Grade data) {
        return service.grade(id, data);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<Views.WorkView> byTask(@PathVariable long id) {
        return service.byTask(id);
    }

    @GetMapping("/users/{id}/submissions")
    public List<Views.WorkView> byStudent(@PathVariable long id) {
        return service.byStudent(id);
    }
}
