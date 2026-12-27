package ru.praktikum;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.praktikum.domain.Role;
import ru.praktikum.repository.UserRepository;
import ru.praktikum.service.*;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {
    private final UserRepository users;
    private final Directory directory;
    private final Catalog catalog;
    private final Homework homework;
    private final Exams exams;

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) return;
        long teacher = directory.register(new Forms.Account("Анна Миронова", "anna@example.org", Role.TEACHER)).id();
        directory.register(new Forms.Account("Илья Волков", "ilya@example.org", Role.STUDENT));
        long category = directory.addCategory(new Forms.Name("Информатика")).id();
        long course = catalog.create(new Forms.CourseData("Моделирование данных",
                "От предметной области до первой реляционной модели.", teacher, category)).id();
        long module = catalog.addModule(course, new Forms.Name("Объекты и связи")).id();
        long lesson = catalog.addLesson(module, new Forms.LessonData("Кардинальность связей",
                "Опишите, сколько записей одной таблицы могут соответствовать записи другой. Например, к одному курсу относятся несколько уроков.")).id();
        catalog.addMaterial(lesson, new Forms.Resource("Руководство PostgreSQL", "https://www.postgresql.org/docs/"));
        homework.create(lesson, new Forms.Task(teacher, "Схема библиотеки",
                "Опишите связь между книгой и её экземплярами. Укажите внешний ключ.", 10));
        exams.create(course, new Forms.Exam("Проверка знаний", List.of(new Forms.Item(
                "Как связаны курс и его уроки?", List.of(new Forms.Option("Один ко многим", true),
                new Forms.Option("Один к одному", false))))));
    }
}
