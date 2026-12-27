package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Enrollment;
import java.util.*;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByCourseIdAndStudentId(long courseId, long studentId);
    Optional<Enrollment> findByCourseIdAndStudentId(long courseId, long studentId);
    List<Enrollment> findByStudentIdOrderById(long studentId);
    List<Enrollment> findByCourseIdOrderById(long courseId);
}
