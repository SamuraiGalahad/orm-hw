package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Course;
import java.util.*;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findAllByOrderByIdAsc();
}
