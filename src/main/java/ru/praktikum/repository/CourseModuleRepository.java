package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
}
