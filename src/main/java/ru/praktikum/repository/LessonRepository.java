package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
}
