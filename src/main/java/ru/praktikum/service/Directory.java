package ru.praktikum.service;

import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.praktikum.domain.*;
import ru.praktikum.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class Directory {
    private final UserRepository users;
    private final CategoryRepository categories;
    private final CourseRepository courses;

    public Views.Account register(Forms.Account data) {
        var user = new User().setName(data.name().strip()).setEmail(data.email().strip().toLowerCase(Locale.ROOT)).setRole(data.role());
        return Views.Account.of(users.save(user));
    }

    public List<Views.Account> accounts() { return users.findAll().stream().map(Views.Account::of).toList(); }

    public Views.Ref addCategory(Forms.Name data) {
        var c = categories.save(new Category().setName(data.name().strip()));
        return new Views.Ref(c.getId(), c.getName());
    }

    public List<Views.Ref> categories() {
        return categories.findAll().stream().map(c -> new Views.Ref(c.getId(), c.getName())).toList();
    }

    User user(long id) { return users.findById(id).orElseThrow(Problem::missing); }
    Course course(long id) { return courses.findById(id).orElseThrow(Problem::missing); }
    Category category(long id) { return categories.findById(id).orElseThrow(Problem::missing); }

    User withRole(long id, Role role) {
        var user = user(id);
        if (user.getRole() != role) throw Problem.invalid("Требуется роль " + role);
        return user;
    }
}
