package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.CourseReview;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
}
