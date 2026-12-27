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
public class CatalogController {
    private final Catalog service;

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.CourseCard create(@Valid @RequestBody Forms.CourseData data) {
        return service.create(data);
    }

    @GetMapping("/courses")
    public List<Views.CourseCard> list() {
        return service.list();
    }

    @GetMapping("/courses/{id}")
    public Views.Syllabus syllabus(@PathVariable long id) {
        return service.syllabus(id);
    }

    @PutMapping("/courses/{id}")
    public Views.CourseCard edit(@PathVariable long id, @Valid @RequestBody Forms.CourseData data) {
        return service.edit(id, data);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }

    @PostMapping("/courses/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.Ref addModule(@PathVariable long id, @Valid @RequestBody Forms.Name data) {
        return service.addModule(id, data);
    }

    @PostMapping("/modules/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.LessonView addLesson(@PathVariable long id, @Valid @RequestBody Forms.LessonData data) {
        return service.addLesson(id, data);
    }

    @PostMapping("/lessons/{id}/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.MaterialView addMaterial(@PathVariable long id, @Valid @RequestBody Forms.Resource data) {
        return service.addMaterial(id, data);
    }
}
