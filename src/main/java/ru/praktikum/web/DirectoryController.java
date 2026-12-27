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
public class DirectoryController {
    private final Directory service;

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.Account register(@Valid @RequestBody Forms.Account data) {
        return service.register(data);
    }

    @GetMapping("/users")
    public List<Views.Account> accounts() {
        return service.accounts();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public Views.Ref addCategory(@Valid @RequestBody Forms.Name data) {
        return service.addCategory(data);
    }

    @GetMapping("/categories")
    public List<Views.Ref> categories() {
        return service.categories();
    }
}
